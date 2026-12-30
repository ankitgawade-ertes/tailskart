package com.tailskart.shared.security;

import com.tailskart.admin.domain.AdminUser;
import com.tailskart.admin.repository.AdminUserRepository;
import com.tailskart.customer.domain.Customer;
import com.tailskart.customer.repository.CustomerRepository;
import com.tailskart.shared.domain.Enums;
import com.tailskart.shared.exception.ApiException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import java.util.Map;

@Component
public class AuthContext {
    private static final Map<Enums.AdminRole, Integer> RANK = Map.of(
            Enums.AdminRole.STAFF, 1,
            Enums.AdminRole.ADMIN, 2,
            Enums.AdminRole.SUPER_ADMIN, 3
    );

    private final JwtService jwtService;
    private final CustomerRepository customerRepo;
    private final AdminUserRepository adminRepo;

    public AuthContext(JwtService jwtService, CustomerRepository customerRepo, AdminUserRepository adminRepo) {
        this.jwtService = jwtService;
        this.customerRepo = customerRepo;
        this.adminRepo = adminRepo;
    }

    public String optionalCustomerId(HttpServletRequest req) {
        return jwtService.readCustomerId(req);
    }

    public Customer requireCustomer(HttpServletRequest req) {
        String id = jwtService.readCustomerId(req);
        if (id == null) throw ApiException.unauthorized();
        Customer c = customerRepo.findById(id).orElseThrow(ApiException::unauthorized);
        if (Boolean.TRUE.equals(c.getIsBlocked())) {
            throw ApiException.forbidden("Your account has been suspended. Please contact support.");
        }
        return c;
    }

    public AdminUser requireAdmin(HttpServletRequest req, Enums.AdminRole minRole) {
        String id = jwtService.readAdminId(req);
        if (id == null) throw ApiException.unauthorized();
        AdminUser admin = adminRepo.findById(id).orElseThrow(ApiException::unauthorized);
        if (!Boolean.TRUE.equals(admin.getIsActive())) throw ApiException.unauthorized();
        if (RANK.getOrDefault(admin.getRole(), 0) < RANK.getOrDefault(minRole, 1)) {
            throw ApiException.forbidden();
        }
        return admin;
    }

    public AdminUser requireStaff(HttpServletRequest req) {
        return requireAdmin(req, Enums.AdminRole.STAFF);
    }
}
