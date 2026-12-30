package com.tailskart.admin.api;

import com.tailskart.admin.domain.AdminUser;
import com.tailskart.admin.repository.AdminUserRepository;
import com.tailskart.care.repository.AppointmentRequestRepository;
import com.tailskart.care.repository.PrescriptionRequestRepository;
import com.tailskart.catalog.domain.Review;
import com.tailskart.catalog.repository.ProductRepository;
import com.tailskart.catalog.repository.ReviewRepository;
import com.tailskart.customer.domain.Customer;
import com.tailskart.customer.repository.CustomerRepository;
import com.tailskart.customer.service.LoyaltyService;
import com.tailskart.engagement.domain.ContactMessage;
import com.tailskart.engagement.domain.ContentPage;
import com.tailskart.engagement.repository.ContactMessageRepository;
import com.tailskart.engagement.repository.ContentPageRepository;
import com.tailskart.order.domain.Coupon;
import com.tailskart.order.domain.Order;
import com.tailskart.order.domain.OrderEvent;
import com.tailskart.order.repository.CouponRepository;
import com.tailskart.order.repository.OrderEventRepository;
import com.tailskart.order.repository.OrderRepository;
import com.tailskart.shared.domain.Enums;
import com.tailskart.shared.exception.ApiException;
import com.tailskart.shared.security.AuthContext;
import com.tailskart.shared.service.SettingsService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/admin")
public class AdminOpsController {
    private final OrderRepository orderRepo;
    private final OrderEventRepository orderEventRepo;
    private final CustomerRepository customerRepo;
    private final CouponRepository couponRepo;
    private final ReviewRepository reviewRepo;
    private final ProductRepository productRepo;
    private final ContactMessageRepository contactRepo;
    private final ContentPageRepository pageRepo;
    private final AppointmentRequestRepository apptRepo;
    private final PrescriptionRequestRepository rxRepo;
    private final AdminUserRepository adminRepo;
    private final SettingsService settingsService;
    private final LoyaltyService loyaltyService;
    private final AuthContext auth;

    public AdminOpsController(OrderRepository orderRepo, OrderEventRepository orderEventRepo, CustomerRepository customerRepo,
                              CouponRepository couponRepo, ReviewRepository reviewRepo, ProductRepository productRepo,
                              ContactMessageRepository contactRepo, ContentPageRepository pageRepo,
                              AppointmentRequestRepository apptRepo, PrescriptionRequestRepository rxRepo,
                              AdminUserRepository adminRepo, SettingsService settingsService,
                              LoyaltyService loyaltyService, AuthContext auth) {
        this.orderRepo = orderRepo;
        this.orderEventRepo = orderEventRepo;
        this.customerRepo = customerRepo;
        this.couponRepo = couponRepo;
        this.reviewRepo = reviewRepo;
        this.productRepo = productRepo;
        this.contactRepo = contactRepo;
        this.pageRepo = pageRepo;
        this.apptRepo = apptRepo;
        this.rxRepo = rxRepo;
        this.adminRepo = adminRepo;
        this.settingsService = settingsService;
        this.loyaltyService = loyaltyService;
        this.auth = auth;
    }

    @GetMapping("/orders")
    public Map<String, Object> listOrders(HttpServletRequest req, @RequestParam(defaultValue = "1") int page) {
        auth.requireStaff(req);
        Page<Order> res = orderRepo.findAll(PageRequest.of(Math.max(0, page - 1), 30, Sort.by(Sort.Direction.DESC, "createdAt")));
        return Map.of("orders", res.getContent(), "total", res.getTotalElements());
    }

    @PatchMapping("/orders/{id}")
    @Transactional
    public Map<String, Object> updateOrder(@PathVariable String id, @RequestBody Map<String, String> body, HttpServletRequest req) {
        AdminUser admin = auth.requireStaff(req);
        Order o = orderRepo.findById(id).orElseThrow(() -> ApiException.notFound("Order not found"));
        if (body.containsKey("status")) {
            Enums.OrderStatus st = Enums.OrderStatus.valueOf(body.get("status"));
            o.setStatus(st);
            OrderEvent ev = new OrderEvent();
            ev.setOrderId(o.getId());
            ev.setStatus(st);
            ev.setNote(body.getOrDefault("note", "Updated by " + admin.getName()));
            ev.setActor(admin.getId());
            orderEventRepo.save(ev);
        }
        if (body.containsKey("paymentStatus")) {
            o.setPaymentStatus(Enums.PaymentStatus.valueOf(body.get("paymentStatus")));
        }
        orderRepo.save(o);
        return Map.of("order", o);
    }

    @GetMapping("/customers")
    public Map<String, Object> listCustomers(HttpServletRequest req, @RequestParam(required = false) String q, @RequestParam(defaultValue = "1") int page) {
        auth.requireStaff(req);
        PageRequest pr = PageRequest.of(Math.max(0, page - 1), 30, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Customer> res = (q != null && !q.isBlank())
                ? customerRepo.findByNameContainingIgnoreCaseOrPhoneContaining(q, q, pr)
                : customerRepo.findAll(pr);
        return Map.of("customers", res.getContent(), "total", res.getTotalElements());
    }

    @PatchMapping("/customers/{id}")
    public Map<String, Object> updateCustomer(@PathVariable String id, @RequestBody Map<String, Object> body, HttpServletRequest req) {
        AdminUser admin = auth.requireStaff(req);
        Customer c = customerRepo.findById(id).orElseThrow(() -> ApiException.notFound("Customer not found"));
        if (body.containsKey("isBlocked")) c.setIsBlocked(Boolean.TRUE.equals(body.get("isBlocked")));
        if (body.containsKey("notes")) c.setNotes(String.valueOf(body.get("notes")));
        if (body.containsKey("pointsDelta")) {
            int delta = ((Number) body.get("pointsDelta")).intValue();
            if (delta > 0) loyaltyService.awardPoints(c.getId(), delta, Enums.PointReason.ADMIN, "Admin adjustment", null, null, admin.getId());
            else if (delta < 0) loyaltyService.deductPoints(c.getId(), -delta, Enums.PointReason.ADMIN, "Admin adjustment", null, admin.getId());
        }
        return Map.of("customer", customerRepo.save(c));
    }

    @GetMapping("/coupons")
    public Map<String, Object> listCoupons(HttpServletRequest req) {
        auth.requireStaff(req);
        return Map.of("coupons", couponRepo.findAllByOrderByCreatedAtDesc());
    }

    @GetMapping("/coupons/shipping-config")
    public Map<String, Object> getShippingConfig(HttpServletRequest req) {
        auth.requireStaff(req);
        return settingsService.getStoreSettings();
    }

    @GetMapping("/analytics/traffic")
    public Map<String, Object> getTraffic(HttpServletRequest req, @RequestParam(defaultValue = "7") int days) {
        auth.requireStaff(req);
        return Map.of("days", days, "visits", 0, "orders", orderRepo.count(), "series", List.of());
    }

    private void validateCoupon(Coupon c) {
        if (c.getType() == Enums.CouponType.PERCENT) {
            if (c.getValue() == null || c.getValue() < 1 || c.getValue() > 100) {
                throw ApiException.badRequest("Percentage discount must be between 1 and 100");
            }
        } else if (c.getType() == Enums.CouponType.FLAT) {
            if (c.getValue() == null || c.getValue() < 1) {
                throw ApiException.badRequest("Flat discount must be at least 1");
            }
        }
        if (c.getMinOrder() != null && c.getMinOrder() < 0) {
            throw ApiException.badRequest("Minimum order cannot be negative");
        }
    }

    @PostMapping("/coupons")
    public Map<String, Object> createCoupon(@RequestBody Coupon body, HttpServletRequest req) {
        auth.requireAdmin(req, Enums.AdminRole.ADMIN);
        body.setId(null);
        body.setCode(body.getCode().trim().toUpperCase());
        validateCoupon(body);
        return Map.of("coupon", couponRepo.save(body));
    }

    @PatchMapping("/coupons/{id}")
    public Map<String, Object> updateCoupon(@PathVariable String id, @RequestBody Coupon body, HttpServletRequest req) {
        auth.requireAdmin(req, Enums.AdminRole.ADMIN);
        Coupon c = couponRepo.findById(id).orElseThrow(() -> ApiException.notFound("Coupon not found"));
        if (body.getCode() != null) c.setCode(body.getCode().trim().toUpperCase());
        if (body.getType() != null) c.setType(body.getType());
        if (body.getValue() != null) c.setValue(body.getValue());
        c.setBuyQty(body.getBuyQty());
        c.setGetQty(body.getGetQty());
        if (body.getScope() != null) c.setScope(body.getScope());
        if (body.getScopeIds() != null) c.setScopeIds(body.getScopeIds());
        if (body.getFirstOrderOnly() != null) c.setFirstOrderOnly(body.getFirstOrderOnly());
        c.setBadgeText(body.getBadgeText());
        validateCoupon(c);
        return Map.of("coupon", couponRepo.save(c));
    }

    @DeleteMapping("/coupons/{id}")
    public Map<String, Object> deleteCoupon(@PathVariable String id, HttpServletRequest req) {
        auth.requireAdmin(req, Enums.AdminRole.ADMIN);
        couponRepo.deleteById(id);
        return Map.of("ok", true);
    }

    @GetMapping("/reviews")
    public Map<String, Object> listReviews(HttpServletRequest req, @RequestParam(defaultValue = "1") int page) {
        auth.requireStaff(req);
        return Map.of("reviews", reviewRepo.findAllByOrderByCreatedAtDesc(PageRequest.of(Math.max(0, page - 1), 30)).getContent());
    }

    @PatchMapping("/reviews/{id}")
    @Transactional
    public Map<String, Object> updateReview(@PathVariable String id, @RequestBody Map<String, String> body, HttpServletRequest req) {
        auth.requireStaff(req);
        Review r = reviewRepo.findById(id).orElseThrow(() -> ApiException.notFound("Review not found"));
        r.setStatus(Enums.ReviewStatus.valueOf(body.get("status")));
        reviewRepo.save(r);

        List<Review> approved = reviewRepo.findByProductIdAndStatus(r.getProductId(), Enums.ReviewStatus.APPROVED);
        double avg = approved.stream().mapToInt(Review::getRating).average().orElse(0.0);
        productRepo.findById(r.getProductId()).ifPresent(p -> {
            p.setRating(Math.round(avg * 10.0) / 10.0);
            p.setReviewCount(approved.size());
            productRepo.save(p);
        });
        return Map.of("review", r);
    }

    @GetMapping("/messages")
    public Map<String, Object> listMessages(HttpServletRequest req, @RequestParam(defaultValue = "1") int page) {
        auth.requireStaff(req);
        return Map.of("messages", contactRepo.findAllByOrderByCreatedAtDesc(PageRequest.of(Math.max(0, page - 1), 30)).getContent());
    }

    @PatchMapping("/messages/{id}")
    public Map<String, Object> resolveMessage(@PathVariable String id, @RequestBody Map<String, String> body, HttpServletRequest req) {
        auth.requireStaff(req);
        ContactMessage m = contactRepo.findById(id).orElseThrow(() -> ApiException.notFound("Message not found"));
        m.setStatus(Enums.MessageStatus.valueOf(body.getOrDefault("status", "RESOLVED")));
        return Map.of("message", contactRepo.save(m));
    }

    @GetMapping("/settings")
    public Map<String, Object> getSettings(HttpServletRequest req) {
        auth.requireStaff(req);
        return Map.of("settings", settingsService.getStoreSettings());
    }

    @RequestMapping(value = "/settings", method = {RequestMethod.PATCH, RequestMethod.PUT})
    public Map<String, Object> updateSettings(@RequestBody Map<String, Object> body, HttpServletRequest req) {
        AdminUser admin = auth.requireAdmin(req, Enums.AdminRole.ADMIN);
        return Map.of("settings", settingsService.updateStoreSettings(body, admin.getId()));
    }

    @GetMapping("/pages")
    public Map<String, Object> listPages(HttpServletRequest req) {
        auth.requireStaff(req);
        return Map.of("pages", pageRepo.findAllByOrderBySlugAsc());
    }

    @PutMapping("/pages/{slug}")
    public Map<String, Object> upsertPage(@PathVariable String slug, @RequestBody ContentPage body, HttpServletRequest req) {
        AdminUser admin = auth.requireAdmin(req, Enums.AdminRole.ADMIN);
        ContentPage p = pageRepo.findById(slug).orElseGet(() -> {
            ContentPage np = new ContentPage();
            np.setSlug(slug);
            return np;
        });
        p.setTitle(body.getTitle());
        p.setBody(body.getBody());
        if (body.getIsPublished() != null) p.setIsPublished(body.getIsPublished());
        p.setUpdatedBy(admin.getId());
        return Map.of("page", pageRepo.save(p));
    }

    @GetMapping("/notifications")
    public Map<String, Object> notifications(HttpServletRequest req) {
        AdminUser admin = auth.requireStaff(req);
        Instant since = admin.getNotificationsSeenAt() != null ? admin.getNotificationsSeenAt() : Instant.EPOCH;
        long orders = orderRepo.countByStatusInAndCreatedAtAfter(List.of(Enums.OrderStatus.PLACED), since);
        long reviews = reviewRepo.countByStatusAndCreatedAtAfter(Enums.ReviewStatus.PENDING, since);
        long messages = contactRepo.countByStatusAndCreatedAtAfter(Enums.MessageStatus.NEW, since);
        long appts = apptRepo.countByStatusAndCreatedAtAfter(Enums.AppointmentStatus.REQUESTED, since);
        long rx = rxRepo.countByStatusInAndCreatedAtAfter(List.of(Enums.PrescriptionStatus.RECEIVED), since);
        return Map.of("orders", orders, "reviews", reviews, "messages", messages, "appointments", appts, "prescriptions", rx);
    }

    @PostMapping("/notifications/seen")
    public Map<String, Object> markSeen(HttpServletRequest req) {
        AdminUser admin = auth.requireStaff(req);
        admin.setNotificationsSeenAt(Instant.now());
        adminRepo.save(admin);
        return Map.of("ok", true);
    }
}
