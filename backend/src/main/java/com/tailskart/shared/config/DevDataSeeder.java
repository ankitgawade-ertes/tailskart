package com.tailskart.shared.config;

import com.tailskart.admin.domain.AdminUser;
import com.tailskart.admin.repository.AdminUserRepository;
import com.tailskart.catalog.domain.Category;
import com.tailskart.catalog.domain.Product;
import com.tailskart.catalog.domain.Variant;
import com.tailskart.catalog.repository.CategoryRepository;
import com.tailskart.catalog.repository.ProductRepository;
import com.tailskart.catalog.repository.VariantRepository;
import com.tailskart.shared.domain.Enums;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DevDataSeeder implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(DevDataSeeder.class);

    private final AdminUserRepository adminRepo;
    private final CategoryRepository categoryRepo;
    private final ProductRepository productRepo;
    private final VariantRepository variantRepo;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public DevDataSeeder(
            AdminUserRepository adminRepo,
            CategoryRepository categoryRepo,
            ProductRepository productRepo,
            VariantRepository variantRepo) {
        this.adminRepo = adminRepo;
        this.categoryRepo = categoryRepo;
        this.productRepo = productRepo;
        this.variantRepo = variantRepo;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (adminRepo.count() == 0) {
            AdminUser admin = new AdminUser();
            admin.setEmail("admin@tailskart.in");
            admin.setName("Tailskart Admin");
            admin.setPasswordHash(encoder.encode("Admin@2026"));
            admin.setRole(Enums.AdminRole.SUPER_ADMIN);
            adminRepo.save(admin);
            log.info("Seeded default admin user: admin@tailskart.in");
        }

        if (categoryRepo.count() == 0) {
            Category dogDry = saveCategory("dog-dry-food", "Dog Dry Food", Enums.Pet.DOG, "Food", "Complete daily kibble for dogs", 1);
            saveCategory("cat-litter", "Cat Litter", Enums.Pet.CAT, "Hygiene", "Clumping and odor-control litter", 2);
            saveCategory("dog-treats", "Dog Treats", Enums.Pet.DOG, "Treats", "Healthy rewards and chews", 3);
            Category catWet = saveCategory("cat-wet-food", "Cat Wet Food", Enums.Pet.CAT, "Food", "Hydrating gravies and pates for cats", 4);
            log.info("Seeded 4 starter categories");

            if (productRepo.count() == 0) {
                Product p1 = new Product();
                p1.setSlug("royal-canin-maxi-adult-dog-food");
                p1.setName("Royal Canin Maxi Adult Dry Dog Food");
                p1.setBrand("Royal Canin");
                p1.setPet(Enums.Pet.DOG);
                p1.setCategoryId(dogDry.getId());
                p1.setStatus(Enums.ProductStatus.ACTIVE);
                p1.setDescription("Balanced nutrition for large breed adult dogs.");
                p1.setBadge("Bestseller");
                p1.setMinPrice(249900);
                p1.setMaxDiscount(10);
                p1 = productRepo.save(p1);

                Variant v1 = new Variant();
                v1.setProductId(p1.getId());
                v1.setLabel("4 kg");
                v1.setSku("RC-MAXI-4KG");
                v1.setPrice(249900);
                v1.setMrp(279000);
                v1.setGrams(4000);
                v1.setStock(25);
                v1.setSortOrder(1);
                variantRepo.save(v1);

                Product p2 = new Product();
                p2.setSlug("me-o-tuna-adult-cat-wet-food");
                p2.setName("Me-O Tuna in Jelly Adult Cat Wet Food");
                p2.setBrand("Me-O");
                p2.setPet(Enums.Pet.CAT);
                p2.setCategoryId(catWet.getId());
                p2.setStatus(Enums.ProductStatus.ACTIVE);
                p2.setDescription("Delicious tuna pouch enriched with taurine and vitamins.");
                p2.setBadge("Bestseller");
                p2.setMinPrice(4500);
                p2.setMaxDiscount(10);
                p2 = productRepo.save(p2);

                Variant v2 = new Variant();
                v2.setProductId(p2.getId());
                v2.setLabel("80 g");
                v2.setSku("MEO-TUNA-80G");
                v2.setPrice(4500);
                v2.setMrp(5000);
                v2.setGrams(80);
                v2.setStock(60);
                v2.setSortOrder(1);
                variantRepo.save(v2);

                log.info("Seeded 2 starter products with variants");
            }
        }
    }

    private Category saveCategory(String slug, String name, Enums.Pet pet, String group, String blurb, int sortOrder) {
        Category c = new Category();
        c.setSlug(slug);
        c.setName(name);
        c.setPet(pet);
        c.setGroup(group);
        c.setBlurb(blurb);
        c.setSortOrder(sortOrder);
        return categoryRepo.save(c);
    }
}
