package com.tailskart.catalog.repository;

import com.tailskart.catalog.domain.Category;
import com.tailskart.shared.domain.Enums;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, String> {
    Optional<Category> findBySlug(String slug);
    List<Category> findByIsActiveTrueOrderBySortOrderAsc();
    List<Category> findByPetAndIsActiveTrueOrderBySortOrderAsc(Enums.Pet pet);
    List<Category> findAllByOrderByPetAscSortOrderAsc();
}
