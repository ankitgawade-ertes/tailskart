package com.tailskart.order.api;

import com.tailskart.catalog.domain.Product;
import com.tailskart.catalog.domain.Variant;
import com.tailskart.catalog.service.StockService;
import com.tailskart.customer.domain.Address;
import com.tailskart.customer.domain.Customer;
import com.tailskart.customer.repository.AddressRepository;
import com.tailskart.customer.service.LoyaltyService;
import com.tailskart.order.domain.Coupon;
import com.tailskart.order.domain.Order;
import com.tailskart.order.domain.OrderEvent;
import com.tailskart.order.domain.OrderItem;
import com.tailskart.order.repository.CouponRepository;
import com.tailskart.order.repository.OrderEventRepository;
import com.tailskart.order.repository.OrderItemRepository;
import com.tailskart.order.repository.OrderRepository;
import com.tailskart.order.service.PaymentService;
import com.tailskart.order.service.PricingService;
import com.tailskart.shared.domain.Enums;
import com.tailskart.shared.exception.ApiException;
import com.tailskart.shared.security.AuthContext;
import com.tailskart.shared.service.SettingsService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/v1")
public class OrderController {
    private final OrderRepository orderRepo;
    private final OrderItemRepository orderItemRepo;
    private final OrderEventRepository orderEventRepo;
    private final AddressRepository addressRepo;
    private final CouponRepository couponRepo;
    private final PricingService pricingService;
    private final StockService stockService;
    private final LoyaltyService loyaltyService;
    private final PaymentService paymentService;
    private final SettingsService settingsService;
    private final AuthContext auth;

    public OrderController(OrderRepository orderRepo, OrderItemRepository orderItemRepo, OrderEventRepository orderEventRepo,
                           AddressRepository addressRepo, CouponRepository couponRepo, PricingService pricingService, StockService stockService,
                           LoyaltyService loyaltyService, PaymentService paymentService, SettingsService settingsService,
                           AuthContext auth) {
        this.orderRepo = orderRepo;
        this.orderItemRepo = orderItemRepo;
        this.orderEventRepo = orderEventRepo;
        this.addressRepo = addressRepo;
        this.couponRepo = couponRepo;
        this.pricingService = pricingService;
        this.stockService = stockService;
        this.loyaltyService = loyaltyService;
        this.paymentService = paymentService;
        this.settingsService = settingsService;
        this.auth = auth;
    }

    public record QuoteRequest(List<PricingService.LineInput> items, String couponCode, Enums.ShippingSpeed shippingSpeed, Integer redeemPoints, String pincode) {}

    public record CreateOrderRequest(
            List<PricingService.LineInput> items,
            String couponCode,
            Enums.ShippingSpeed shippingSpeed,
            Enums.PaymentMethod paymentMethod,
            Integer redeemPoints,
            String addressId,
            Map<String, Object> address,
            String notes,
            String billingGstin,
            String billingCompany
    ) {}

    @PostMapping({"/checkout/quote", "/cart/quote"})
    public Map<String, Object> quote(@RequestBody QuoteRequest body, HttpServletRequest req) {
        String cid = auth.optionalCustomerId(req);
        Customer c = cid != null ? auth.requireCustomer(req) : null;
        Enums.ShippingSpeed speed = body.shippingSpeed() != null ? body.shippingSpeed() : Enums.ShippingSpeed.STANDARD;
        PricingService.PriceResult res = pricingService.priceCart(body.items(), body.couponCode(), speed, body.redeemPoints(), c);
        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("mrpTotal", res.mrpTotal());
        resp.put("subtotal", res.subtotal());
        resp.put("discount", res.discount());
        resp.put("pointsDiscount", res.pointsDiscount());
        resp.put("pointsRedeemed", res.pointsRedeemed());
        resp.put("shippingFee", res.shippingFee());
        resp.put("total", res.total());
        resp.put("couponCode", res.couponCode() != null ? res.couponCode() : "");
        if (res.couponCode() != null) {
            resp.put("coupon", Map.of("code", res.couponCode()));
        }
        resp.put("issues", List.of());
        resp.put("cod", Map.of("available", true));
        boolean serviceable = settingsService.isPincodeServiceable(body.pincode());
        resp.put("delivery", Map.of("serviceable", serviceable, "deliverable", serviceable, "sameDay", false, "etaDays", List.of(2, 4)));
        resp.put("points", Map.of("balance", c != null ? c.getPoints() : 0));
        return resp;
    }

    @GetMapping("/orders")
    public Map<String, Object> listOrders(HttpServletRequest req, @RequestParam(defaultValue = "1") int page) {
        Customer c = auth.requireCustomer(req);
        var res = orderRepo.findByCustomerIdOrderByCreatedAtDesc(c.getId(), PageRequest.of(Math.max(0, page - 1), 20));
        return Map.of("items", res.getContent(), "orders", res.getContent(), "total", res.getTotalElements());
    }

    @GetMapping("/orders/{id}")
    public Order getOrder(@PathVariable String id, HttpServletRequest req) {
        Customer c = auth.requireCustomer(req);
        if (id.startsWith("TK-")) {
            try {
                int seq = Integer.parseInt(id.substring(3));
                return orderRepo.findBySeqAndCustomerId(seq, c.getId()).orElseThrow(() -> ApiException.notFound("Order not found"));
            } catch (NumberFormatException ignored) {}
        }
        return orderRepo.findByIdAndCustomerId(id, c.getId()).orElseThrow(() -> ApiException.notFound("Order not found"));
    }

    @PostMapping("/orders")
    @Transactional
    public Map<String, Object> createOrder(@RequestBody CreateOrderRequest body, HttpServletRequest req) {
        Customer c = auth.requireCustomer(req);
        Enums.ShippingSpeed speed = body.shippingSpeed() != null ? body.shippingSpeed() : Enums.ShippingSpeed.STANDARD;
        Enums.PaymentMethod pm = body.paymentMethod() != null ? body.paymentMethod() : Enums.PaymentMethod.COD;

        PricingService.PriceResult priced = pricingService.priceCart(body.items(), body.couponCode(), speed, body.redeemPoints(), c);

        if (pm == Enums.PaymentMethod.COD) {
            Map<String, Object> settings = settingsService.getStoreSettings();
            boolean codEnabled = Boolean.TRUE.equals(settings.get("codEnabled"));
            int codMin = ((Number) settings.getOrDefault("codMin", 29900)).intValue();
            int codMax = ((Number) settings.getOrDefault("codMax", 500000)).intValue();
            if (!codEnabled) throw ApiException.badRequest("Cash on Delivery is currently unavailable");
            if (priced.total() < codMin || priced.total() > codMax) {
                throw ApiException.badRequest("COD is available for orders between ₹" + (codMin / 100) + " and ₹" + (codMax / 100));
            }
        }

        Order o = new Order();
        o.setCustomerId(c.getId());
        o.setPaymentMethod(pm);
        o.setShippingSpeed(speed);
        o.setMrpTotal(priced.mrpTotal());
        o.setSubtotal(priced.subtotal());
        o.setDiscount(priced.discount() + priced.pointsDiscount());
        o.setShippingFee(priced.shippingFee());
        o.setTotal(priced.total());
        o.setCouponCode(priced.couponCode());
        o.setPointsRedeemed(priced.pointsRedeemed());
        try {
            Object addrObj = body.address();
            if (addrObj == null && body.addressId() != null) {
                addrObj = addressRepo.findByIdAndCustomerId(body.addressId(), c.getId()).orElse(null);
            }
            o.setAddress(addrObj != null ? new tools.jackson.databind.ObjectMapper().writeValueAsString(addrObj) : "{}");
        } catch (Exception e) {
            o.setAddress("{}");
        }
        o.setNotes(body.notes());
        o.setBillingGstin(body.billingGstin());
        o.setBillingCompany(body.billingCompany());

        if (pm == Enums.PaymentMethod.COD || pm == Enums.PaymentMethod.MOCK) {
            o.setStatus(Enums.OrderStatus.PLACED);
            o.setPaymentStatus(pm == Enums.PaymentMethod.MOCK ? Enums.PaymentStatus.PAID : Enums.PaymentStatus.PENDING);
            o.setPlacedAt(Instant.now());
        } else {
            o.setStatus(Enums.OrderStatus.PENDING_PAYMENT);
            o.setPaymentStatus(Enums.PaymentStatus.PENDING);
            o.setRazorpayOrderId(paymentService.createRazorpayOrder(priced.total(), "tk_" + System.currentTimeMillis()));
        }

        o = orderRepo.save(o);

        for (PricingService.PricedLine line : priced.lines()) {
            stockService.adjustStock(line.variant().getId(), -line.qty(), Enums.StockReason.ORDER, "Order " + o.getId(), c.getId());
            OrderItem item = new OrderItem();
            item.setOrderId(o.getId());
            item.setProductId(line.product().getId());
            item.setVariantId(line.variant().getId());
            item.setSlug(line.product().getSlug());
            item.setName(line.product().getName());
            item.setBrand(line.product().getBrand());
            item.setVariantLabel(line.variant().getLabel());
            item.setSku(line.variant().getSku());
            item.setImage(line.variant().getImageUrl());
            item.setArtKind(line.product().getArtKind());
            item.setTint(line.product().getTint());
            item.setPrice(line.variant().getPrice());
            item.setMrp(line.variant().getMrp());
            item.setQty(line.qty());
            item.setHsn(line.product().getHsn());
            item.setGstRate(line.product().getGstRate());
            orderItemRepo.save(item);
        }

        if (priced.pointsRedeemed() > 0) {
            loyaltyService.deductPoints(c.getId(), priced.pointsRedeemed(), Enums.PointReason.REDEEM, "Redeemed on order", o.getId(), c.getId());
        }
        Map<String, Object> storeSettings = settingsService.getStoreSettings();
        int earnRate = ((Number) storeSettings.getOrDefault("loyaltyEarnRate", 1)).intValue();
        int earned = (priced.total() / 10000) * Math.max(0, earnRate);
        if (earned > 0) {
            o.setPointsEarned(earned);
            orderRepo.save(o);
            loyaltyService.awardPoints(c.getId(), earned, Enums.PointReason.ORDER, "Earned on order " + o.getNumber(), o.getId(), null, c.getId());
        }
        if (priced.couponCode() != null) {
            couponRepo.findByCodeIgnoreCase(priced.couponCode()).ifPresent(cp -> {
                cp.setUsedCount(cp.getUsedCount() + 1);
                couponRepo.save(cp);
            });
        }

        OrderEvent ev = new OrderEvent();
        ev.setOrderId(o.getId());
        ev.setStatus(o.getStatus());
        ev.setNote("Order created");
        ev.setActor(c.getId());
        orderEventRepo.save(ev);

        return Map.of("order", o);
    }

    @PostMapping("/orders/{id}/verify")
    @Transactional
    public Map<String, Object> verifyPayment(@PathVariable String id, @RequestBody Map<String, String> body, HttpServletRequest req) {
        Customer c = auth.requireCustomer(req);
        Order o = orderRepo.findByIdAndCustomerId(id, c.getId()).orElseThrow(() -> ApiException.notFound("Order not found"));
        String rzpOrderId = body.getOrDefault("razorpay_order_id", o.getRazorpayOrderId());
        String rzpPaymentId = body.get("razorpay_payment_id");
        String sig = body.get("razorpay_signature");

        if (!paymentService.verifyRazorpaySignature(rzpOrderId, rzpPaymentId, sig)) {
            throw ApiException.badRequest("Invalid payment signature");
        }

        o.setPaymentStatus(Enums.PaymentStatus.PAID);
        o.setRazorpayPaymentId(rzpPaymentId);
        if (o.getStatus() == Enums.OrderStatus.PENDING_PAYMENT) {
            o.setStatus(Enums.OrderStatus.PLACED);
            o.setPlacedAt(Instant.now());
        }
        orderRepo.save(o);

        OrderEvent ev = new OrderEvent();
        ev.setOrderId(o.getId());
        ev.setStatus(o.getStatus());
        ev.setNote("Payment verified");
        ev.setActor(c.getId());
        orderEventRepo.save(ev);

        return Map.of("order", o);
    }

    @PostMapping("/orders/{id}/cancel")
    @Transactional
    public Map<String, Object> cancelOrder(@PathVariable String id, HttpServletRequest req) {
        Customer c = auth.requireCustomer(req);
        Order o = orderRepo.findByIdAndCustomerId(id, c.getId()).orElseThrow(() -> ApiException.notFound("Order not found"));
        if (o.getStatus() != Enums.OrderStatus.PENDING_PAYMENT && o.getStatus() != Enums.OrderStatus.PLACED) {
            throw ApiException.badRequest("Order can no longer be cancelled");
        }
        o.setStatus(Enums.OrderStatus.CANCELLED);
        orderRepo.save(o);

        for (OrderItem item : orderItemRepo.findByOrderId(o.getId())) {
            if (item.getVariantId() != null) {
                stockService.adjustStock(item.getVariantId(), item.getQty(), Enums.StockReason.CANCEL, "Order cancelled", c.getId());
            }
        }
        if (o.getPointsRedeemed() > 0) {
            loyaltyService.awardPoints(c.getId(), o.getPointsRedeemed(), Enums.PointReason.REVERSAL, "Order cancelled", o.getId(), null, c.getId());
        }

        OrderEvent ev = new OrderEvent();
        ev.setOrderId(o.getId());
        ev.setStatus(Enums.OrderStatus.CANCELLED);
        ev.setNote("Cancelled by customer");
        ev.setActor(c.getId());
        orderEventRepo.save(ev);

        return Map.of("order", o);
    }

    @PostMapping("/webhooks/razorpay")
    public Map<String, Object> razorpayWebhook(@RequestBody byte[] rawBody, @RequestHeader(value = "x-razorpay-signature", required = false) String sig) {
        if (sig == null || !paymentService.verifyWebhookSignature(rawBody, sig)) {
            throw ApiException.badRequest("Invalid webhook signature");
        }
        return Map.of("ok", true);
    }
}
