package com.tailskart.admin.api;

import com.tailskart.admin.domain.AdminUser;
import com.tailskart.admin.repository.AdminUserRepository;
import com.tailskart.catalog.repository.ProductRepository;
import com.tailskart.shared.domain.Enums;
import com.tailskart.shared.exception.ApiException;
import com.tailskart.shared.security.AuthContext;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/v1/admin")
public class AdminToolsController {
    private final AdminUserRepository adminRepo;
    private final ProductRepository productRepo;
    private final AuthContext auth;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AdminToolsController(AdminUserRepository adminRepo, ProductRepository productRepo, AuthContext auth) {
        this.adminRepo = adminRepo;
        this.productRepo = productRepo;
        this.auth = auth;
    }

    @GetMapping("/staff")
    public Map<String, Object> listStaff(HttpServletRequest req) {
        auth.requireAdmin(req, Enums.AdminRole.SUPER_ADMIN);
        var list = adminRepo.findAllByOrderByCreatedAtAsc().stream()
                .map(a -> Map.of("id", a.getId(), "email", a.getEmail(), "name", a.getName(), "role", a.getRole(), "isActive", a.getIsActive()))
                .toList();
        return Map.of("staff", list);
    }

    @PostMapping("/staff")
    public Map<String, Object> createStaff(@RequestBody Map<String, Object> body, HttpServletRequest req) {
        auth.requireAdmin(req, Enums.AdminRole.SUPER_ADMIN);
        AdminUser u = new AdminUser();
        u.setEmail(String.valueOf(body.getOrDefault("email", "")).trim().toLowerCase());
        u.setName(String.valueOf(body.getOrDefault("name", "")).trim());
        u.setPasswordHash(encoder.encode(String.valueOf(body.getOrDefault("password", "staff123"))));
        u.setRole(Enums.AdminRole.valueOf(String.valueOf(body.getOrDefault("role", "STAFF"))));
        adminRepo.save(u);
        return Map.of("staff", Map.of("id", u.getId(), "email", u.getEmail(), "name", u.getName(), "role", u.getRole()));
    }

    @DeleteMapping("/staff/{id}")
    public Map<String, Object> deleteStaff(@PathVariable String id, HttpServletRequest req) {
        AdminUser actor = auth.requireAdmin(req, Enums.AdminRole.ADMIN);
        if (actor.getId().equals(id)) {
            throw ApiException.badRequest("You cannot remove your own account");
        }
        AdminUser target = adminRepo.findById(id).orElseThrow(() -> ApiException.notFound("Staff not found"));
        if (actor.getRole() == Enums.AdminRole.ADMIN && target.getRole() != Enums.AdminRole.STAFF) {
            throw ApiException.forbidden("Admins can only remove STAFF accounts");
        }
        adminRepo.delete(target);
        return Map.of("ok", true);
    }

    @GetMapping("/products/export")
    public Map<String, Object> exportProducts(HttpServletRequest req) {
        auth.requireStaff(req);
        return Map.of("products", productRepo.findAll());
    }
}
