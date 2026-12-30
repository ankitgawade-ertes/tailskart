package com.tailskart.customer.api;

import com.tailskart.catalog.repository.ProductRepository;
import com.tailskart.customer.domain.Address;
import com.tailskart.customer.domain.Customer;
import com.tailskart.customer.domain.PetProfile;
import com.tailskart.customer.domain.WishlistItem;
import com.tailskart.customer.repository.AddressRepository;
import com.tailskart.customer.repository.CustomerRepository;
import com.tailskart.customer.repository.PetProfileRepository;
import com.tailskart.customer.repository.PointTransactionRepository;
import com.tailskart.customer.repository.WishlistItemRepository;
import com.tailskart.customer.service.OtpService;
import com.tailskart.order.repository.OrderRepository;
import com.tailskart.shared.domain.Enums;
import com.tailskart.shared.exception.ApiException;
import com.tailskart.shared.security.AuthContext;
import com.tailskart.shared.security.JwtService;
import com.tailskart.shared.util.IdUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1")
public class AccountController {
    private final CustomerRepository customerRepo;
    private final AddressRepository addressRepo;
    private final PetProfileRepository petRepo;
    private final WishlistItemRepository wishlistRepo;
    private final ProductRepository productRepo;
    private final PointTransactionRepository pointRepo;
    private final OrderRepository orderRepo;
    private final OtpService otpService;
    private final JwtService jwtService;
    private final AuthContext auth;

    public AccountController(CustomerRepository customerRepo, AddressRepository addressRepo, PetProfileRepository petRepo,
                             WishlistItemRepository wishlistRepo, ProductRepository productRepo, PointTransactionRepository pointRepo,
                             OrderRepository orderRepo, OtpService otpService, JwtService jwtService, AuthContext auth) {
        this.customerRepo = customerRepo;
        this.addressRepo = addressRepo;
        this.petRepo = petRepo;
        this.wishlistRepo = wishlistRepo;
        this.productRepo = productRepo;
        this.pointRepo = pointRepo;
        this.orderRepo = orderRepo;
        this.otpService = otpService;
        this.jwtService = jwtService;
        this.auth = auth;
    }

    @PostMapping({"/auth/otp/send", "/auth/otp/request"})
    public Map<String, Object> sendOtp(@RequestBody Map<String, String> body, HttpServletRequest req) {
        String phone = normalizePhone(body.get("phone"));
        otpService.sendOtp(phone, req.getRemoteAddr());
        return Map.of("ok", true);
    }

    @PostMapping("/auth/otp/verify")
    @Transactional
    public Map<String, Object> verifyOtp(@RequestBody Map<String, String> body, HttpServletResponse res) {
        String phone = normalizePhone(body.get("phone"));
        String code = String.valueOf(body.getOrDefault("code", "")).trim();
        if (code.length() < 4) throw ApiException.badRequest("Invalid OTP code");
        otpService.verifyOtp(phone, code);

        Customer c = customerRepo.findByPhone(phone).orElseGet(() -> {
            Customer nc = new Customer();
            nc.setPhone(phone);
            nc.setReferralCode("TK" + IdUtil.randomCode(6));
            return nc;
        });
        if (Boolean.TRUE.equals(c.getIsBlocked())) {
            throw ApiException.forbidden("Your account has been suspended. Please contact support.");
        }
        c.setLastLoginAt(Instant.now());
        customerRepo.save(c);

        jwtService.issueCustomerSession(res, c.getId());
        List<String> wishlist = wishlistRepo.findByCustomerIdOrderByCreatedAtDesc(c.getId())
                .stream().map(WishlistItem::getProductId).toList();
        return Map.of("customer", c, "wishlist", wishlist);
    }

    @PostMapping("/auth/logout")
    public Map<String, Object> logout(HttpServletResponse res) {
        jwtService.clearSession(res, JwtService.CUSTOMER_COOKIE);
        return Map.of("ok", true);
    }

    @GetMapping({"/me", "/auth/me"})
    public Map<String, Object> me(HttpServletRequest req) {
        try {
            Customer c = auth.requireCustomer(req);
            List<String> wishlist = wishlistRepo.findByCustomerIdOrderByCreatedAtDesc(c.getId())
                    .stream().map(WishlistItem::getProductId).toList();
            return Map.of("customer", c, "wishlist", wishlist);
        } catch (ApiException e) {
            Map<String, Object> res = new java.util.HashMap<>();
            res.put("customer", null);
            res.put("wishlist", List.of());
            return res;
        }
    }

    @GetMapping("/me/summary")
    public Map<String, Object> summary(HttpServletRequest req) {
        Customer c = auth.requireCustomer(req);
        long orders = orderRepo.countByCustomerIdAndStatusNot(c.getId(), Enums.OrderStatus.CANCELLED);
        int wishlist = wishlistRepo.findByCustomerIdOrderByCreatedAtDesc(c.getId()).size();
        int pets = petRepo.findByCustomerIdOrderByCreatedAtAsc(c.getId()).size();
        return Map.of("orders", orders, "wishlist", wishlist, "pets", pets);
    }

    @PatchMapping("/me")
    public Map<String, Object> updateMe(@RequestBody Map<String, String> body, HttpServletRequest req) {
        Customer c = auth.requireCustomer(req);
        if (body.containsKey("name")) c.setName(body.get("name"));
        if (body.containsKey("email")) c.setEmail(body.get("email"));
        if (body.containsKey("companyName")) c.setCompanyName(body.get("companyName"));
        if (body.containsKey("gstin")) c.setGstin(body.get("gstin"));
        if (body.containsKey("pan")) c.setPan(body.get("pan"));
        customerRepo.save(c);
        return Map.of("customer", c);
    }

    @GetMapping("/me/addresses")
    public Map<String, Object> listAddresses(HttpServletRequest req) {
        Customer c = auth.requireCustomer(req);
        return Map.of("items", addressRepo.findByCustomerIdOrderByIsDefaultDescCreatedAtDesc(c.getId()));
    }

    @PostMapping("/me/addresses")
    @Transactional
    public Address createAddress(@RequestBody Address body, HttpServletRequest req) {
        Customer c = auth.requireCustomer(req);
        body.setId(null);
        body.setCustomerId(c.getId());
        if (Boolean.TRUE.equals(body.getIsDefault())) {
            addressRepo.findByCustomerIdOrderByIsDefaultDescCreatedAtDesc(c.getId())
                    .forEach(a -> { a.setIsDefault(false); addressRepo.save(a); });
        }
        return addressRepo.save(body);
    }

    @DeleteMapping("/me/addresses/{id}")
    public Map<String, Object> deleteAddress(@PathVariable String id, HttpServletRequest req) {
        Customer c = auth.requireCustomer(req);
        Address a = addressRepo.findByIdAndCustomerId(id, c.getId()).orElseThrow(() -> ApiException.notFound("Address not found"));
        addressRepo.delete(a);
        return Map.of("ok", true);
    }

    @GetMapping("/me/pets")
    public Map<String, Object> listPets(HttpServletRequest req) {
        Customer c = auth.requireCustomer(req);
        return Map.of("pets", petRepo.findByCustomerIdOrderByCreatedAtAsc(c.getId()));
    }

    @PostMapping("/me/pets")
    public Map<String, Object> createPet(@RequestBody PetProfile body, HttpServletRequest req) {
        Customer c = auth.requireCustomer(req);
        body.setId(null);
        body.setCustomerId(c.getId());
        return Map.of("pet", petRepo.save(body));
    }

    @DeleteMapping("/me/pets/{id}")
    public Map<String, Object> deletePet(@PathVariable String id, HttpServletRequest req) {
        Customer c = auth.requireCustomer(req);
        PetProfile p = petRepo.findByIdAndCustomerId(id, c.getId()).orElseThrow(() -> ApiException.notFound("Pet not found"));
        petRepo.delete(p);
        return Map.of("ok", true);
    }

    @GetMapping("/me/wishlist")
    public Map<String, Object> listWishlist(HttpServletRequest req) {
        Customer c = auth.requireCustomer(req);
        List<String> productIds = wishlistRepo.findByCustomerIdOrderByCreatedAtDesc(c.getId())
                .stream().map(WishlistItem::getProductId).toList();
        return Map.of("items", productRepo.findAllById(productIds));
    }

    @RequestMapping(value = "/me/wishlist/{productId}", method = {RequestMethod.PUT, RequestMethod.POST})
    public Map<String, Object> addWishlist(@PathVariable String productId, HttpServletRequest req) {
        Customer c = auth.requireCustomer(req);
        WishlistItem item = new WishlistItem();
        item.setCustomerId(c.getId());
        item.setProductId(productId);
        wishlistRepo.save(item);
        return Map.of("ok", true);
    }

    @DeleteMapping("/me/wishlist/{productId}")
    @Transactional
    public Map<String, Object> removeWishlist(@PathVariable String productId, HttpServletRequest req) {
        Customer c = auth.requireCustomer(req);
        wishlistRepo.deleteByCustomerIdAndProductId(c.getId(), productId);
        return Map.of("ok", true);
    }

    @GetMapping("/me/points")
    public Map<String, Object> listPoints(HttpServletRequest req, @RequestParam(defaultValue = "1") int page) {
        Customer c = auth.requireCustomer(req);
        var txns = pointRepo.findByCustomerIdOrderByCreatedAtDesc(c.getId(), PageRequest.of(Math.max(0, page - 1), 20));
        return Map.of("points", c.getPoints(), "lifetimePoints", c.getLifetimePoints(), "transactions", txns.getContent());
    }

    private String normalizePhone(String phone) {
        if (phone == null) throw ApiException.badRequest("Phone is required");
        String digits = phone.replaceAll("\\D", "");
        if (digits.length() == 10) return "+91" + digits;
        if (digits.length() == 12 && digits.startsWith("91")) return "+" + digits;
        if (phone.startsWith("+") && digits.length() >= 10) return "+" + digits;
        throw ApiException.badRequest("Invalid phone number");
    }
}
