package com.tailskart.catalog.repository;

import com.tailskart.catalog.domain.Breed;
import com.tailskart.shared.domain.Enums;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface BreedRepository extends JpaRepository<Breed, String> {
    Optional<Breed> findBySlug(String slug);
    List<Breed> findAllByOrderBySortOrderAsc();
    List<Breed> findByPetOrderBySortOrderAsc(Enums.Pet pet);
}
