package com.tailskart.shared.util;

import java.security.SecureRandom;
import java.util.UUID;

public final class IdUtil {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String ALPHANUM = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private IdUtil() {}

    public static String newId() {
        return "c" + UUID.randomUUID().toString().replace("-", "").substring(0, 24);
    }

    public static String randomCode(int len) {
        StringBuilder sb = new StringBuilder(len);
        for (int i = 0; i < len; i++) {
            sb.append(ALPHANUM.charAt(RANDOM.nextInt(ALPHANUM.length())));
        }
        return sb.toString();
    }

    public static String randomOtp() {
        return String.format("%06d", RANDOM.nextInt(1_000_000));
    }
}
