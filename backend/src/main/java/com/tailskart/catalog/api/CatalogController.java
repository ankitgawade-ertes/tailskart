package com.tailskart.catalog.api;

import com.tailskart.catalog.domain.Breed;
import com.tailskart.catalog.domain.Category;
import com.tailskart.catalog.domain.Product;
import com.tailskart.catalog.domain.Review;
import com.tailskart.catalog.repository.BreedRepository;
import com.tailskart.catalog.repository.CategoryRepository;
import com.tailskart.catalog.repository.ProductRepository;
import com.tailskart.catalog.repository.ReviewRepository;
import com.tailskart.customer.domain.Customer;
import com.tailskart.order.repository.OrderRepository;
import com.tailskart.shared.domain.Enums;
import com.tailskart.shared.exception.ApiException;
import com.tailskart.shared.security.AuthContext;
import jakarta.persistence.criteria.Predicate;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/v1")
public class CatalogController {
    private final CategoryRepository categoryRepo;
    private final BreedRepository breedRepo;
    private final ProductRepository productRepo;
    private final ReviewRepository reviewRepo;
    private final OrderRepository orderRepo;
    private final AuthContext auth;

    public CatalogController(CategoryRepository categoryRepo, BreedRepository breedRepo, ProductRepository productRepo,
                             ReviewRepository reviewRepo, OrderRepository orderRepo, AuthContext auth) {
        this.categoryRepo = categoryRepo;
        this.breedRepo = breedRepo;
        this.productRepo = productRepo;
        this.reviewRepo = reviewRepo;
        this.orderRepo = orderRepo;
        this.auth = auth;
    }

    @GetMapping("/categories")
    public Map<String, Object> listCategories(@RequestParam(required = false) Enums.Pet pet) {
        List<Category> list = pet != null
                ? categoryRepo.findByPetAndIsActiveTrueOrderBySortOrderAsc(pet)
                : categoryRepo.findByIsActiveTrueOrderBySortOrderAsc();
        return Map.of("items", list);
    }

    @GetMapping("/categories/{slug}")
    public Category getCategory(@PathVariable String slug) {
        return categoryRepo.findBySlug(slug)
                .orElseThrow(() -> ApiException.notFound("Category not found."));
    }

    @GetMapping("/breeds")
    public Map<String, Object> listBreeds(@RequestParam(required = false) Enums.Pet pet) {
        List<Breed> list = pet != null
                ? breedRepo.findByPetOrderBySortOrderAsc(pet)
                : breedRepo.findAllByOrderBySortOrderAsc();
        return Map.of("items", list);
    }

    @GetMapping("/products")
    public Map<String, Object> listProducts(
            @RequestParam(required = false) Enums.Pet pet,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Integer minPrice,
            @RequestParam(required = false) Integer maxPrice,
            @RequestParam(required = false) String sort,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "24") int limit
    ) {
        int safePage = Math.max(1, page);
        int safeLimit = Math.min(60, Math.max(1, limit));

        Sort s = switch (sort == null ? "" : sort) {
            case "price_asc" -> Sort.by(Sort.Direction.ASC, "minPrice");
            case "price_desc" -> Sort.by(Sort.Direction.DESC, "minPrice");
            case "rating" -> Sort.by(Sort.Direction.DESC, "rating");
            case "discount" -> Sort.by(Sort.Direction.DESC, "maxDiscount");
            default -> Sort.by(Sort.Direction.DESC, "createdAt");
        };

        Specification<Product> spec = (root, query, cb) -> {
            List<Predicate> preds = new ArrayList<>();
            preds.add(cb.equal(root.get("status"), Enums.ProductStatus.ACTIVE));
            if (pet != null) preds.add(cb.equal(root.get("pet"), pet));
            if (category != null && !category.isBlank()) {
                categoryRepo.findBySlug(category).ifPresent(c -> preds.add(cb.equal(root.get("categoryId"), c.getId())));
            }
            if (brand != null && !brand.isBlank()) {
                preds.add(cb.equal(cb.lower(root.get("brand")), brand.toLowerCase()));
            }
            if (q != null && !q.isBlank()) {
                String like = "%" + q.trim().toLowerCase() + "%";
                preds.add(cb.or(
                        cb.like(cb.lower(root.get("name")), like),
                        cb.like(cb.lower(root.get("brand")), like)
                ));
            }
            if (minPrice != null) preds.add(cb.greaterThanOrEqualTo(root.get("minPrice"), minPrice));
            if (maxPrice != null) preds.add(cb.lessThanOrEqualTo(root.get("minPrice"), maxPrice));
            return cb.and(preds.toArray(Predicate[]::new));
        };

        Page<Product> res = productRepo.findAll(spec, PageRequest.of(safePage - 1, safeLimit, s));
        return Map.of(
                "items", res.getContent(),
                "total", res.getTotalElements(),
                "page", safePage,
                "limit", safeLimit,
                "pages", res.getTotalPages()
        );
    }

    @GetMapping("/products/{slug}")
    public Map<String, Object> getProduct(@PathVariable String slug) {
        Product p = productRepo.findBySlug(slug)
                .filter(pr -> pr.getStatus() == Enums.ProductStatus.ACTIVE)
                .orElseThrow(() -> ApiException.notFound("Product not found"));
        List<Product> related = productRepo.findByStatusOrderByCreatedAtDesc(Enums.ProductStatus.ACTIVE).stream()
                .filter(pr -> !pr.getId().equals(p.getId()) && pr.getPet() == p.getPet())
                .limit(4)
                .toList();
        return Map.of("product", p, "related", related, "more", related);
    }

    @GetMapping("/products/{slug}/reviews")
    public Map<String, Object> listReviews(
            @PathVariable String slug,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit
    ) {
        Product p = productRepo.findBySlug(slug).orElseThrow(() -> ApiException.notFound("Product not found"));
        Page<Review> res = reviewRepo.findByProductIdAndStatusOrderByCreatedAtDesc(
                p.getId(), Enums.ReviewStatus.APPROVED, PageRequest.of(Math.max(0, page - 1), Math.min(50, Math.max(1, limit)))
        );
        int[] dist = new int[5];
        for (Review r : reviewRepo.findByProductIdAndStatus(p.getId(), Enums.ReviewStatus.APPROVED)) {
            int idx = Math.max(0, Math.min(4, 5 - r.getRating()));
            dist[idx]++;
        }
        return Map.of("items", res.getContent(), "reviews", res.getContent(), "total", res.getTotalElements(), "distribution", dist);
    }

    @PostMapping("/products/{slug}/reviews")
    public Map<String, Object> createReview(@PathVariable String slug, @RequestBody Map<String, Object> body, HttpServletRequest req) {
        Customer c = auth.requireCustomer(req);
        Product p = productRepo.findBySlug(slug).orElseThrow(() -> ApiException.notFound("Product not found"));
        int rating = ((Number) body.getOrDefault("rating", 5)).intValue();
        if (rating < 1 || rating > 5) throw ApiException.badRequest("Rating must be between 1 and 5");
        String title = String.valueOf(body.getOrDefault("title", "")).trim();
        String text = String.valueOf(body.getOrDefault("body", "")).trim();
        if (title.isEmpty() || text.isEmpty()) throw ApiException.badRequest("Title and body are required");

        Review r = reviewRepo.findByProductIdAndCustomerId(p.getId(), c.getId()).orElseGet(Review::new);
        r.setProductId(p.getId());
        r.setCustomerId(c.getId());
        r.setRating(rating);
        r.setTitle(title);
        r.setBody(text);
        r.setStatus(Enums.ReviewStatus.PENDING);
        r.setVerified(orderRepo.countByCustomerIdAndStatusNot(c.getId(), Enums.OrderStatus.CANCELLED) > 0);
        reviewRepo.save(r);
        return Map.of("review", r);
    }
}
