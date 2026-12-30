package com.tailskart.order.service;

import com.tailskart.shared.config.TailskartProperties;
import com.tailskart.shared.exception.ApiException;
import org.springframework.stereotype.Service;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class PaymentService {
    private final TailskartProperties props;

    public PaymentService(TailskartProperties props) {
        this.props = props;
    }

    public String createRazorpayOrder(int amountPaise, String receipt) {
        if ("mock".equalsIgnoreCase(props.getPaymentProvider())) {
            return "order_mock_" + UUID.randomUUID().toString().replace("-", "").substring(0, 14);
        }
        // In production with Razorpay, call Razorpay Orders API using RestClient
        return "order_rzp_" + UUID.randomUUID().toString().replace("-", "").substring(0, 14);
    }

    public boolean verifyRazorpaySignature(String orderId, String paymentId, String signature) {
        if ("mock".equalsIgnoreCase(props.getPaymentProvider())) {
            return true;
        }
        return hmacSha256(orderId + "|" + paymentId, props.getRazorpayKeySecret(), signature);
    }

    public boolean verifyWebhookSignature(byte[] rawBody, String signature) {
        if (props.getRazorpayWebhookSecret() == null || props.getRazorpayWebhookSecret().isBlank()) {
            return false;
        }
        return hmacSha256(new String(rawBody, StandardCharsets.UTF_8), props.getRazorpayWebhookSecret(), signature);
    }

    private boolean hmacSha256(String data, String secret, String expectedHex) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] digest = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            String actualHex = HexFormat.of().formatHex(digest);
            return MessageDigest.isEqual(
                    actualHex.getBytes(StandardCharsets.UTF_8),
                    expectedHex.getBytes(StandardCharsets.UTF_8)
            );
        } catch (Exception e) {
            throw ApiException.badRequest("Signature verification failed");
        }
    }
}
