package com.tailskart.admin.api;

import com.tailskart.admin.domain.AdminUser;
import com.tailskart.catalog.domain.Breed;
import com.tailskart.catalog.domain.Category;
import com.tailskart.catalog.domain.Product;
import com.tailskart.catalog.domain.ProductImage;
import com.tailskart.catalog.domain.Variant;
import com.tailskart.catalog.repository.BreedRepository;
import com.tailskart.catalog.repository.CategoryRepository;
import com.tailskart.catalog.repository.ProductImageRepository;
import com.tailskart.catalog.repository.ProductRepository;
import com.tailskart.catalog.repository.VariantRepository;
import com.tailskart.catalog.service.StockService;
import com.tailskart.shared.domain.Enums;
import com.tailskart.shared.exception.ApiException;
import com.tailskart.shared.security.AuthContext;
import com.tailskart.shared.service.StorageService;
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
    private final ProductImageRepository imageRepo;
    private final VariantRepository variantRepo;
    private final StockService stockService;
    private final StorageService storage;
    private final AuthContext auth;

    public AdminCatalogController(CategoryRepository categoryRepo, BreedRepository breedRepo, ProductRepository productRepo,
                                  ProductImageRepository imageRepo, VariantRepository variantRepo, StockService stockService, StorageService storage, AuthContext auth) {
        this.categoryRepo = categoryRepo;
        this.breedRepo = breedRepo;
        this.productRepo = productRepo;
        this.imageRepo = imageRepo;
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
    public Map<String, Object> listProducts(HttpServletRequest req, @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "500") int limit) {
        auth.requireStaff(req);
        var res = productRepo.findAll(PageRequest.of(Math.max(0, page - 1), Math.min(500, Math.max(1, limit)), Sort.by(Sort.Direction.DESC, "createdAt")));
        return Map.of("items", res.getContent(), "products", res.getContent(), "total", res.getTotalElements());
    }

    @GetMapping("/products/inventory")
    public Map<String, Object> listInventory(HttpServletRequest req) {
        auth.requireStaff(req);
        var all = productRepo.findAll();
        return Map.of("items", all, "products", all);
    }

    @PostMapping("/products")
    @Transactional
    public Map<String, Object> createProduct(@RequestBody Map<String, Object> body, HttpServletRequest req) {
        auth.requireAdmin(req, Enums.AdminRole.ADMIN);
        Product p = new Product();
        applyProductFields(p, body);
        Product saved = productRepo.save(p);
        syncProductImagesAndVariants(saved, body);
        return Map.of("product", productRepo.save(saved));
    }

    @PatchMapping("/products/{id}")
    @Transactional
    public Map<String, Object> updateProduct(@PathVariable String id, @RequestBody Map<String, Object> body, HttpServletRequest req) {
        auth.requireAdmin(req, Enums.AdminRole.ADMIN);
        Product p = productRepo.findById(id).orElseThrow(() -> ApiException.notFound("Product not found"));
        applyProductFields(p, body);
        syncProductImagesAndVariants(p, body);
        return Map.of("product", productRepo.save(p));
    }

    private void applyProductFields(Product p, Map<String, Object> body) {
        if (body.get("name") != null) p.setName(String.valueOf(body.get("name")));
        if (body.get("slug") != null) p.setSlug(String.valueOf(body.get("slug")));
        if (body.get("brand") != null) p.setBrand(String.valueOf(body.get("brand")));
        if (body.get("status") != null) p.setStatus(Enums.ProductStatus.valueOf(String.valueOf(body.get("status")).toUpperCase()));
        if (body.get("description") != null) p.setDescription(String.valueOf(body.get("description")));
        if (body.get("categoryId") != null) p.setCategoryId(String.valueOf(body.get("categoryId")));
        if (body.get("pet") != null) p.setPet(Enums.Pet.valueOf(String.valueOf(body.get("pet")).toUpperCase()));
        if (body.get("badge") != null) p.setBadge(String.valueOf(body.get("badge")));
    }

    @SuppressWarnings("unchecked")
    private void syncProductImagesAndVariants(Product p, Map<String, Object> body) {
        int imgOrder = 0;
        if (body.get("imageUrl") instanceof String imgUrl && !imgUrl.isBlank()) {
            imageRepo.deleteByProductId(p.getId());
            ProductImage pi = new ProductImage();
            pi.setProductId(p.getId());
            pi.setUrl(imgUrl);
            pi.setAlt(p.getName());
            pi.setSortOrder(imgOrder++);
            imageRepo.save(pi);
        }
        if (body.get("variants") instanceof java.util.List<?> list && !list.isEmpty()) {
            int minPrice = Integer.MAX_VALUE;
            int maxDiscount = 0;
            int idx = 0;
            for (Object item : list) {
                if (!(item instanceof Map<?, ?> m)) continue;
                String vid = m.get("id") != null ? String.valueOf(m.get("id")) : null;
                Variant v = (vid != null && !vid.isBlank()) ? variantRepo.findById(vid).orElseGet(Variant::new) : new Variant();
                v.setProductId(p.getId());
                if (m.get("label") != null) v.setLabel(String.valueOf(m.get("label")));
                if (m.get("sku") != null && !String.valueOf(m.get("sku")).isBlank()) v.setSku(String.valueOf(m.get("sku")));
                int price = m.get("price") instanceof Number n ? n.intValue() : 0;
                int mrp = m.get("mrp") instanceof Number n ? n.intValue() : price;
                int stock = m.get("stock") instanceof Number n ? n.intValue() : 0;
                v.setPrice(price);
                v.setMrp(mrp);
                v.setStock(stock);
                v.setSortOrder(idx++);
                v.setIsActive(true);
                if (m.get("imageUrl") != null && !String.valueOf(m.get("imageUrl")).isBlank()) {
                    v.setImageUrl(String.valueOf(m.get("imageUrl")));
                }
                if (m.get("images") instanceof java.util.List<?> vImgs) {
                    try {
                        v.setImages(new tools.jackson.databind.ObjectMapper().writeValueAsString(vImgs));
                    } catch (Exception ignored) {}
                }
                variantRepo.save(v);
                if (price > 0 && price < minPrice) minPrice = price;
                if (mrp > price) maxDiscount = Math.max(maxDiscount, Math.round((mrp - price) * 100f / mrp));
            }
            if (minPrice != Integer.MAX_VALUE) p.setMinPrice(minPrice);
            p.setMaxDiscount(maxDiscount);
        }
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
