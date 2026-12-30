package com.tailskart.engagement.api;

import com.tailskart.engagement.domain.ContactMessage;
import com.tailskart.engagement.domain.NewsletterSubscriber;
import com.tailskart.engagement.repository.ContactMessageRepository;
import com.tailskart.engagement.repository.ContentPageRepository;
import com.tailskart.engagement.repository.NewsletterSubscriberRepository;
import com.tailskart.order.repository.CouponRepository;
import com.tailskart.shared.config.TailskartProperties;
import com.tailskart.shared.exception.ApiException;
import com.tailskart.shared.service.SettingsService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/v1")
public class MiscController {
    private final CouponRepository couponRepo;
    private final ContactMessageRepository contactRepo;
    private final NewsletterSubscriberRepository newsletterRepo;
    private final ContentPageRepository pageRepo;
    private final SettingsService settingsService;
    private final TailskartProperties props;

    public MiscController(CouponRepository couponRepo, ContactMessageRepository contactRepo,
                          NewsletterSubscriberRepository newsletterRepo, ContentPageRepository pageRepo,
                          SettingsService settingsService, TailskartProperties props) {
        this.couponRepo = couponRepo;
        this.contactRepo = contactRepo;
        this.newsletterRepo = newsletterRepo;
        this.pageRepo = pageRepo;
        this.settingsService = settingsService;
        this.props = props;
    }

    @GetMapping("/coupons")
    public Map<String, Object> listCoupons() {
        return Map.of("items", couponRepo.findByIsActiveTrueAndIsPublicTrueOrderByCreatedAtDesc());
    }

    @PostMapping("/contact")
    public Map<String, Object> contact(@RequestBody ContactMessage body) {
        if (body.getName() == null || body.getMessage() == null || body.getTopic() == null) {
            throw ApiException.badRequest("Name, topic, and message are required");
        }
        body.setId(null);
        return Map.of("message", contactRepo.save(body));
    }

    @PostMapping("/newsletter")
    public Map<String, Object> newsletter(@RequestBody Map<String, String> body) {
        String email = String.valueOf(body.getOrDefault("email", "")).trim().toLowerCase();
        if (!email.contains("@")) throw ApiException.badRequest("Valid email is required");
        if (newsletterRepo.findByEmailIgnoreCase(email).isEmpty()) {
            NewsletterSubscriber sub = new NewsletterSubscriber();
            sub.setEmail(email);
            newsletterRepo.save(sub);
        }
        return Map.of("ok", true);
    }

    @GetMapping("/pages/{slug}")
    public Map<String, Object> getPage(@PathVariable String slug) {
        return Map.of("page", pageRepo.findBySlugAndIsPublishedTrue(slug)
                .orElseThrow(() -> ApiException.notFound("Page not found")));
    }

    @GetMapping({"/settings", "/config"})
    public Map<String, Object> getSettings() {
        return settingsService.getStoreSettings();
    }

    @GetMapping("/pincode/{code}")
    public Map<String, Object> checkPincode(@PathVariable String code) {
        if (!code.matches("\\d{6}")) throw ApiException.badRequest("Invalid pincode");
        boolean serviceable = settingsService.isPincodeServiceable(code);
        boolean sameDay = serviceable && props.getSameDayPrefixList().stream().anyMatch(code::startsWith);
        return Map.of("deliverable", serviceable, "serviceable", serviceable, "sameDay", sameDay, "estimatedDays", sameDay ? 1 : 3);
    }

    @GetMapping("/delivery/check")
    public Map<String, Object> checkDelivery(@RequestParam String pincode) {
        return checkPincode(pincode);
    }
}
