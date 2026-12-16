package com.tailskart.controller;

import com.tailskart.entity.*;
import com.tailskart.exception.ApiException;
import com.tailskart.repository.*;
import com.tailskart.security.AuthContext;
import com.tailskart.service.StockService;
import com.tailskart.service.StorageService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/v1/admin")
public class AdminCatalogController {
    private final CategoryRepository categoryRepo;
    private final BreedRepository breedRepo;
    private final ProductRepository productRepo;
    private final VariantRepository variantRepo;
    private final StockService stockService;
    private final StorageService storage;
    private final AuthContext auth;

    public AdminCatalogController(CategoryRepository categoryRepo, BreedRepository breedRepo, ProductRepository productRepo,
                                  VariantRepository variantRepo, StockService stockService, StorageService storage, AuthContext auth) {
        this.categoryRepo = categoryRepo;
        this.breedRepo = breedRepo;
        this.productRepo = productRepo;
        this.variantRepo = variantRepo;
        this.stockService = stockService;
        this.storage = storage;
        this.auth = auth;
    }

    @GetMapping("/categories")
    public Map<String, Object> listCategories(HttpServletRequest req) {
        auth.requireStaff(req);
        return Map.of("categories", categoryRepo.findAllByOrderByPetAscSortOrderAsc());
    }

    @PostMapping("/categories")
    public Map<String, Object> createCategory(@RequestBody Category body, HttpServletRequest req) {
        auth.requireAdmin(req, Enums.AdminRole.ADMIN);
        body.setId(null);
        return Map.of("category", categoryRepo.save(body));
    }

    @PatchMapping("/categories/{id}")
    public Map<String, Object> updateCategory(@PathVariable String id, @RequestBody Category body, HttpServletRequest req) {
        auth.requireAdmin(req, Enums.AdminRole.ADMIN);
        Category c = categoryRepo.findById(id).orElseThrow(() -> ApiException.notFound("Category not found"));
        if (body.getName() != null) c.setName(body.getName());
        if (body.getSlug() != null) c.setSlug(body.getSlug());
        if (body.getPet() != null) c.setPet(body.getPet());
        if (body.getGroup() != null) c.setGroup(body.getGroup());
        if (body.getBlurb() != null) c.setBlurb(body.getBlurb());
        if (body.getImageUrl() != null) c.setImageUrl(body.getImageUrl());
        if (body.getSortOrder() != null) c.setSortOrder(body.getSortOrder());
        if (body.getIsActive() != null) c.setIsActive(body.getIsActive());
        return Map.of("category", categoryRepo.save(c));
    }

    @GetMapping("/breeds")
    public Map<String, Object> listBreeds(HttpServletRequest req) {
        auth.requireStaff(req);
        return Map.of("breeds", breedRepo.findAllByOrderBySortOrderAsc());
    }

    @PostMapping("/breeds")
    public Map<String, Object> createBreed(@RequestBody Breed body, HttpServletRequest req) {
        auth.requireAdmin(req, Enums.AdminRole.ADMIN);
        body.setId(null);
        return Map.of("breed", breedRepo.save(body));
    }

    @GetMapping("/products")
    public Map<String, Object> listProducts(HttpServletRequest req, @RequestParam(defaultValue = "1") int page) {
        auth.requireStaff(req);
        var res = productRepo.findAll(PageRequest.of(Math.max(0, page - 1), 30, Sort.by(Sort.Direction.DESC, "createdAt")));
        return Map.of("products", res.getContent(), "total", res.getTotalElements());
    }

    @PostMapping("/products")
    @Transactional
    public Map<String, Object> createProduct(@RequestBody Product body, HttpServletRequest req) {
        auth.requireAdmin(req, Enums.AdminRole.ADMIN);
        body.setId(null);
        Product saved = productRepo.save(body);
        return Map.of("product", saved);
    }

    @PatchMapping("/products/{id}")
    @Transactional
    public Map<String, Object> updateProduct(@PathVariable String id, @RequestBody Product body, HttpServletRequest req) {
        auth.requireAdmin(req, Enums.AdminRole.ADMIN);
        Product p = productRepo.findById(id).orElseThrow(() -> ApiException.notFound("Product not found"));
        if (body.getName() != null) p.setName(body.getName());
        if (body.getBrand() != null) p.setBrand(body.getBrand());
        if (body.getStatus() != null) p.setStatus(body.getStatus());
        if (body.getDescription() != null) p.setDescription(body.getDescription());
        if (body.getCategoryId() != null) p.setCategoryId(body.getCategoryId());
        if (body.getPet() != null) p.setPet(body.getPet());
        if (body.getBadge() != null) p.setBadge(body.getBadge());
        return Map.of("product", productRepo.save(p));
    }

    @DeleteMapping("/products/{id}")
    public Map<String, Object> deleteProduct(@PathVariable String id, HttpServletRequest req) {
        auth.requireAdmin(req, Enums.AdminRole.ADMIN);
        productRepo.deleteById(id);
        return Map.of("ok", true);
    }

    @PostMapping("/variants/{id}/stock")
    public Map<String, Object> adjustStock(@PathVariable String id, @RequestBody Map<String, Object> body, HttpServletRequest req) {
        AdminUser admin = auth.requireStaff(req);
        int delta = ((Number) body.get("delta")).intValue();
        Enums.StockReason reason = Enums.StockReason.valueOf(String.valueOf(body.getOrDefault("reason", "ADJUST")));
        String note = body.get("note") != null ? String.valueOf(body.get("note")) : null;
        Variant v = stockService.adjustStock(id, delta, reason, note, admin.getId());
        return Map.of("variant", v);
    }

    @PostMapping("/upload")
    public Map<String, Object> upload(@RequestParam("file") MultipartFile file, HttpServletRequest req) throws IOException {
        auth.requireStaff(req);
        if (file.isEmpty()) throw ApiException.badRequest("File is required");
        StorageService.StoredFile stored = storage.savePublic(file, "media");
        return Map.of("key", stored.key(), "url", stored.url());
    }
}
