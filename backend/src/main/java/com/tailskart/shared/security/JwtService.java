package com.tailskart.shared.security;

import com.tailskart.customer.domain.Customer;
import com.tailskart.shared.config.TailskartProperties;
import com.tailskart.shared.domain.Enums;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;

@Service
public class JwtService {
    public static final String CUSTOMER_COOKIE = "tk_session";
    public static final String ADMIN_COOKIE = "tk_admin";
    private static final long CUSTOMER_TTL_DAYS = 30;
    private static final long ADMIN_TTL_HOURS = 12;

    private final TailskartProperties props;

    public JwtService(TailskartProperties props) {
        this.props = props;
    }

    private SecretKey customerKey() {
        return Keys.hmacShaKeyFor(props.getJwtSecret().getBytes(StandardCharsets.UTF_8));
    }

    private SecretKey adminKey() {
        return Keys.hmacShaKeyFor(props.getAdminJwtSecret().getBytes(StandardCharsets.UTF_8));
    }

    public void issueCustomerSession(HttpServletResponse res, String customerId) {
        long maxAgeMs = CUSTOMER_TTL_DAYS * 86_400_000L;
        String token = Jwts.builder()
                .subject(customerId)
                .claim("typ", "customer")
                .audience().add("tailskart-store").and()
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + maxAgeMs))
                .signWith(customerKey())
                .compact();
        addCookie(res, CUSTOMER_COOKIE, token, Duration.ofDays(CUSTOMER_TTL_DAYS));
    }

    public void issueAdminSession(HttpServletResponse res, String adminId, Enums.AdminRole role) {
        long maxAgeMs = ADMIN_TTL_HOURS * 3_600_000L;
        String token = Jwts.builder()
                .subject(adminId)
                .claim("typ", "admin")
                .claim("role", role.name())
                .audience().add("tailskart-admin").and()
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + maxAgeMs))
                .signWith(adminKey())
                .compact();
        addCookie(res, ADMIN_COOKIE, token, Duration.ofHours(ADMIN_TTL_HOURS));
    }

    public void clearSession(HttpServletResponse res, String name) {
        ResponseCookie.ResponseCookieBuilder b = ResponseCookie.from(name, "")
                .httpOnly(true)
                .secure(props.isProd())
                .sameSite("Lax")
                .path("/")
                .maxAge(0);
        if (props.getCookieDomain() != null && !props.getCookieDomain().isBlank()) {
            b.domain(props.getCookieDomain());
        }
        res.addHeader("Set-Cookie", b.build().toString());
    }

    private void addCookie(HttpServletResponse res, String name, String value, Duration maxAge) {
        ResponseCookie.ResponseCookieBuilder b = ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(props.isProd())
                .sameSite("Lax")
                .path("/")
                .maxAge(maxAge);
        if (props.getCookieDomain() != null && !props.getCookieDomain().isBlank()) {
            b.domain(props.getCookieDomain());
        }
        res.addHeader("Set-Cookie", b.build().toString());
    }

    public String readCustomerId(HttpServletRequest req) {
        String token = getCookie(req, CUSTOMER_COOKIE);
        if (token == null) return null;
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(customerKey())
                    .requireAudience("tailskart-store")
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return "customer".equals(claims.get("typ", String.class)) ? claims.getSubject() : null;
        } catch (Exception e) {
            return null;
        }
    }

    public String readAdminId(HttpServletRequest req) {
        String token = getCookie(req, ADMIN_COOKIE);
        if (token == null) return null;
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(adminKey())
                    .requireAudience("tailskart-admin")
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return "admin".equals(claims.get("typ", String.class)) ? claims.getSubject() : null;
        } catch (Exception e) {
            return null;
        }
    }

    private String getCookie(HttpServletRequest req, String name) {
        Cookie[] cookies = req.getCookies();
        if (cookies == null) return null;
        for (Cookie c : cookies) {
            if (name.equals(c.getName())) return c.getValue();
        }
        return null;
    }
}
