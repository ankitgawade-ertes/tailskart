package com.tailskart.repository;

import com.tailskart.entity.Category;
import com.tailskart.entity.Enums;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, String> {
    Optional<Category> findBySlug(String slug);
    List<Category> findByIsActiveTrueOrderBySortOrderAsc();
    List<Category> findByPetAndIsActiveTrueOrderBySortOrderAsc(Enums.Pet pet);
    List<Category> findAllByOrderByPetAscSortOrderAsc();
}
