package com.tailskart.shared.service;

import com.tailskart.shared.config.TailskartProperties;
import com.tailskart.shared.domain.Setting;
import com.tailskart.shared.repository.SettingRepository;
import org.springframework.stereotype.Service;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class SettingsService {
    private final SettingRepository settingRepo;
    private final TailskartProperties props;

    public SettingsService(SettingRepository settingRepo, TailskartProperties props) {
        this.settingRepo = settingRepo;
        this.props = props;
    }

    public Map<String, Object> getStoreSettings() {
        Map<String, Object> store = new LinkedHashMap<>();
        store.put("name", "Tailskart");

        Map<String, Object> shipping = new LinkedHashMap<>();
        shipping.put("freeShippingMin", props.getFreeShippingMin());
        shipping.put("shippingFee", props.getShippingFee());
        shipping.put("expressFee", props.getExpressFee());
        shipping.put("codMin", props.getCodMin());
        shipping.put("codMax", props.getCodMax());
        shipping.put("codEnabled", props.isCodEnabled());
        shipping.put("serviceablePincodes", "");

        Map<String, Object> cod = new LinkedHashMap<>();
        cod.put("min", props.getCodMin());
        cod.put("max", props.getCodMax());
        cod.put("enabled", props.isCodEnabled());

        Map<String, Object> social = new LinkedHashMap<>();
        social.put("instagram", "");
        social.put("facebook", "");
        social.put("youtube", "");
        social.put("x", "");

        Map<String, Object> loyalty = new LinkedHashMap<>();
        loyalty.put("enabled", true);
        loyalty.put("earnRate", 1);
        loyalty.put("redeemValue", 100);
        loyalty.put("referralBonusPoints", 100);

        Map<String, Object> payments = new LinkedHashMap<>();
        payments.put("provider", props.getPaymentProvider());

        Map<String, Object> defaults = new LinkedHashMap<>();
        defaults.put("store", store);
        defaults.put("shipping", shipping);
        defaults.put("cod", cod);
        defaults.put("social", social);
        defaults.put("announcements", java.util.List.of());
        defaults.put("loyalty", loyalty);
        defaults.put("payments", payments);
        defaults.put("freeShippingMin", props.getFreeShippingMin());
        defaults.put("shippingFee", props.getShippingFee());
        defaults.put("expressFee", props.getExpressFee());
        defaults.put("codMin", props.getCodMin());
        defaults.put("codMax", props.getCodMax());
        defaults.put("codEnabled", props.isCodEnabled());
        defaults.put("serviceablePincodes", "");
        defaults.put("loyaltyRedeemValue", 100);

        settingRepo.findById("store").ifPresent(s -> {
            try {
                if (s.getValue() != null && !s.getValue().isBlank()) {
                    Map<?, ?> m = new tools.jackson.databind.ObjectMapper().readValue(s.getValue(), Map.class);
                    m.forEach((k, v) -> defaults.put(String.valueOf(k), v));
                }
            } catch (Exception ignored) {}
        });
        return defaults;
    }

    public Map<String, Object> updateStoreSettings(Map<String, Object> patch, String adminId) {
        Map<String, Object> current = getStoreSettings();
        current.putAll(patch);
        Setting s = settingRepo.findById("store").orElseGet(() -> {
            Setting ns = new Setting();
            ns.setKey("store");
            return ns;
        });
        try {
            s.setValue(new tools.jackson.databind.ObjectMapper().writeValueAsString(current));
        } catch (Exception e) {
            s.setValue("{}");
        }
        s.setUpdatedBy(adminId);
        settingRepo.save(s);
        return current;
    }

    public boolean isPincodeServiceable(String pincode) {
        if (pincode == null || pincode.isBlank()) return true;
        Map<String, Object> s = getStoreSettings();
        String raw = null;
        if (s.get("shipping") instanceof Map<?, ?> sh && sh.get("serviceablePincodes") != null) {
            raw = String.valueOf(sh.get("serviceablePincodes"));
        } else if (s.get("serviceablePincodes") != null) {
            raw = String.valueOf(s.get("serviceablePincodes"));
        }
        if (raw == null || raw.isBlank()) return true;
        String trimmed = pincode.trim();
        for (String p : raw.split(",")) {
            if (p.trim().equals(trimmed)) return true;
        }
        return false;
    }
}
