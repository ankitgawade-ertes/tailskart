package com.tailskart.order.service;

import com.tailskart.catalog.domain.Category;
import com.tailskart.catalog.domain.Product;
import com.tailskart.catalog.domain.Variant;
import com.tailskart.catalog.repository.VariantRepository;
import com.tailskart.customer.domain.Customer;
import com.tailskart.order.domain.Coupon;
import com.tailskart.order.domain.Order;
import com.tailskart.order.repository.CouponRepository;
import com.tailskart.order.repository.OrderRepository;
import com.tailskart.shared.domain.Enums;
import com.tailskart.shared.exception.ApiException;
import com.tailskart.shared.service.SettingsService;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.*;

@Service
public class PricingService {
    private final VariantRepository variantRepo;
    private final CouponRepository couponRepo;
    private final OrderRepository orderRepo;
    private final SettingsService settingsService;

    public PricingService(VariantRepository variantRepo, CouponRepository couponRepo, OrderRepository orderRepo, SettingsService settingsService) {
        this.variantRepo = variantRepo;
        this.couponRepo = couponRepo;
        this.orderRepo = orderRepo;
        this.settingsService = settingsService;
    }

    public record LineInput(String variantId, int qty) {}

    public record PricedLine(Variant variant, Product product, int qty, int lineTotal, int lineMrp) {}

    public record PriceResult(
            List<PricedLine> lines,
            int mrpTotal,
            int subtotal,
            int discount,
            int pointsDiscount,
            int pointsRedeemed,
            int shippingFee,
            int total,
            String couponCode
    ) {}

    public PriceResult priceCart(List<LineInput> inputs, String couponCode, Enums.ShippingSpeed speed, Integer redeemPoints, Customer customer) {
        if (inputs == null || inputs.isEmpty()) {
            throw ApiException.badRequest("Cart is empty");
        }
        List<String> ids = inputs.stream().map(LineInput::variantId).distinct().toList();
        Map<String, Variant> variantMap = new HashMap<>();
        for (Variant v : variantRepo.findByIdIn(ids)) {
            variantMap.put(v.getId(), v);
        }

        List<PricedLine> lines = new ArrayList<>();
        int mrpTotal = 0;
        int subtotal = 0;

        for (LineInput in : inputs) {
            if (in.qty() <= 0) throw ApiException.badRequest("Quantity must be positive");
            Variant v = variantMap.get(in.variantId());
            if (v == null || !Boolean.TRUE.equals(v.getIsActive())) {
                throw ApiException.badRequest("Product variant is unavailable");
            }
            Product p = v.getProduct();
            if (p == null || p.getStatus() != Enums.ProductStatus.ACTIVE) {
                throw ApiException.badRequest("Product is unavailable");
            }
            if (v.getStock() < in.qty()) {
                throw ApiException.badRequest("Only " + v.getStock() + " left for " + p.getName() + " (" + v.getLabel() + ")");
            }
            int lt = v.getPrice() * in.qty();
            int lm = v.getMrp() * in.qty();
            mrpTotal += lm;
            subtotal += lt;
            lines.add(new PricedLine(v, p, in.qty(), lt, lm));
        }

        int discount = 0;
        String appliedCode = null;
        if (couponCode != null && !couponCode.isBlank()) {
            Coupon c = couponRepo.findByCodeIgnoreCase(couponCode.trim())
                    .orElseThrow(() -> ApiException.badRequest("Invalid coupon code"));
            discount = computeCouponDiscount(c, lines, subtotal, customer);
            appliedCode = c.getCode();
        }

        Map<String, Object> settings = settingsService.getStoreSettings();
        int freeMin = ((Number) settings.getOrDefault("freeShippingMin", 49900)).intValue();
        int stdFee = ((Number) settings.getOrDefault("shippingFee", 4900)).intValue();
        int expFee = ((Number) settings.getOrDefault("expressFee", 4900)).intValue();

        int afterDiscount = Math.max(0, subtotal - discount);
        int shippingFee = afterDiscount >= freeMin ? 0 : stdFee;
        if (speed == Enums.ShippingSpeed.EXPRESS) {
            shippingFee += expFee;
        }

        int ptsUsed = 0;
        int ptsDiscount = 0;
        if (redeemPoints != null && redeemPoints > 0 && customer != null) {
            int available = customer.getPoints();
            int redeemVal = ((Number) settings.getOrDefault("loyaltyRedeemValue", 100)).intValue();
            int maxPtsForOrder = afterDiscount / Math.max(1, redeemVal);
            ptsUsed = Math.min(redeemPoints, Math.min(available, maxPtsForOrder));
            ptsDiscount = ptsUsed * redeemVal;
        }

        int total = Math.max(0, afterDiscount - ptsDiscount + shippingFee);
        return new PriceResult(lines, mrpTotal, subtotal, discount, ptsDiscount, ptsUsed, shippingFee, total, appliedCode);
    }

    private int computeCouponDiscount(Coupon c, List<PricedLine> lines, int subtotal, Customer customer) {
        if (!Boolean.TRUE.equals(c.getIsActive())) throw ApiException.badRequest("Coupon is inactive");
        Instant now = Instant.now();
        if (c.getStartsAt() != null && now.isBefore(c.getStartsAt())) throw ApiException.badRequest("Coupon is not active yet");
        if (c.getEndsAt() != null && now.isAfter(c.getEndsAt())) throw ApiException.badRequest("Coupon has expired");
        if (c.getUsageLimit() != null && c.getUsedCount() >= c.getUsageLimit()) throw ApiException.badRequest("Coupon usage limit reached");

        if (customer != null) {
            if (Boolean.TRUE.equals(c.getFirstOrderOnly())) {
                long prior = orderRepo.countByCustomerIdAndStatusNot(customer.getId(), Enums.OrderStatus.CANCELLED);
                if (prior > 0) throw ApiException.badRequest("Coupon is valid on first order only");
            }
            if (c.getPerCustomerLimit() != null) {
                long used = orderRepo.countByCustomerIdAndCouponCodeAndStatusNot(customer.getId(), c.getCode(), Enums.OrderStatus.CANCELLED);
                if (used >= c.getPerCustomerLimit()) throw ApiException.badRequest("You have already used this coupon");
            }
        }

        List<PricedLine> eligible = lines.stream().filter(l -> isLineEligible(c, l)).toList();
        int eligibleSubtotal = eligible.stream().mapToInt(PricedLine::lineTotal).sum();
        int eligibleQty = eligible.stream().mapToInt(PricedLine::qty).sum();

        if (eligibleSubtotal < c.getMinOrder()) {
            throw ApiException.badRequest("Minimum order of ₹" + (c.getMinOrder() / 100) + " required for this coupon");
        }
        if (eligibleQty < c.getMinQty()) {
            throw ApiException.badRequest("Minimum " + c.getMinQty() + " eligible items required");
        }

        int discount = switch (c.getType()) {
            case PERCENT -> (eligibleSubtotal * Math.min(100, Math.max(0, c.getValue()))) / 100;
            case FLAT -> Math.min(c.getValue(), eligibleSubtotal);
            case BXGY -> {
                int buy = c.getBuyQty() != null ? c.getBuyQty() : 1;
                int get = c.getGetQty() != null ? c.getGetQty() : 1;
                int group = buy + get;
                if (group <= 0 || eligibleQty < group) yield 0;
                List<Integer> unitPrices = new ArrayList<>();
                for (PricedLine l : eligible) {
                    for (int i = 0; i < l.qty(); i++) unitPrices.add(l.variant().getPrice());
                }
                Collections.sort(unitPrices);
                int freeCount = (eligibleQty / group) * get;
                int sum = 0;
                for (int i = 0; i < freeCount && i < unitPrices.size(); i++) sum += unitPrices.get(i);
                yield sum;
            }
        };

        if (c.getMaxDiscount() != null && discount > c.getMaxDiscount()) {
            discount = c.getMaxDiscount();
        }
        return Math.min(discount, subtotal);
    }

    private boolean isLineEligible(Coupon c, PricedLine l) {
        if ("ALL".equalsIgnoreCase(c.getScope()) || c.getScopeIds() == null || c.getScopeIds().isEmpty()) {
            return true;
        }
        return switch (c.getScope().toUpperCase()) {
            case "CATEGORY" -> c.getScopeIds().contains(l.product().getCategoryId());
            case "BRAND" -> c.getScopeIds().stream().anyMatch(b -> b.equalsIgnoreCase(l.product().getBrand()));
            case "PRODUCT" -> c.getScopeIds().contains(l.product().getId());
            default -> true;
        };
    }
}
