package com.tailskart.customer.service;

import com.tailskart.customer.domain.OtpCode;
import com.tailskart.customer.repository.OtpCodeRepository;
import com.tailskart.shared.config.TailskartProperties;
import com.tailskart.shared.exception.ApiException;
import com.tailskart.shared.util.IdUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.PublishRequest;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class OtpService {
    private static final Logger log = LoggerFactory.getLogger(OtpService.class);
    private final OtpCodeRepository otpRepo;
    private final TailskartProperties props;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(8);

    public OtpService(OtpCodeRepository otpRepo, TailskartProperties props) {
        this.otpRepo = otpRepo;
        this.props = props;
    }

    public String sendOtp(String phone, String ip) {
        Instant hourAgo = Instant.now().minus(1, ChronoUnit.HOURS);
        long count = otpRepo.countByPhoneAndCreatedAtAfter(phone, hourAgo);
        if (count >= props.getOtpMaxPerHour()) {
            throw ApiException.badRequest("Too many OTP requests. Please try again later.");
        }

        String code = "test".equalsIgnoreCase(props.getOtpProvider()) ? "123456" : IdUtil.randomOtp();
        OtpCode otp = new OtpCode();
        otp.setPhone(phone);
        otp.setCodeHash(encoder.encode(code));
        otp.setExpiresAt(Instant.now().plusSeconds(props.getOtpTtlSeconds()));
        otp.setIp(ip);
        otpRepo.save(otp);

        if ("sns".equalsIgnoreCase(props.getOtpProvider())) {
            try (SnsClient sns = SnsClient.builder().region(Region.of(props.getAwsRegion())).build()) {
                sns.publish(PublishRequest.builder()
                        .phoneNumber(phone)
                        .message("Your Tailskart verification code is " + code + ". Valid for 5 minutes.")
                        .build());
            }
        } else if ("console".equalsIgnoreCase(props.getOtpProvider())) {
            log.info("[OTP] {} -> {}", phone, code);
        }
        return code;
    }

    public void verifyOtp(String phone, String code) {
        OtpCode otp = otpRepo.findFirstByPhoneAndConsumedAtIsNullOrderByCreatedAtDesc(phone)
                .orElseThrow(() -> ApiException.badRequest("No active OTP found. Please request a new one."));

        if (Instant.now().isAfter(otp.getExpiresAt())) {
            throw ApiException.badRequest("OTP has expired. Please request a new one.");
        }
        if (otp.getAttempts() >= 5) {
            throw ApiException.badRequest("Too many failed attempts. Please request a new OTP.");
        }

        if (!encoder.matches(code, otp.getCodeHash())) {
            otp.setAttempts(otp.getAttempts() + 1);
            otpRepo.save(otp);
            throw ApiException.badRequest("Invalid OTP code.");
        }

        otp.setConsumedAt(Instant.now());
        otpRepo.save(otp);
    }
}
