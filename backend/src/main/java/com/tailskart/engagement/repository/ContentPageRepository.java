package com.tailskart.engagement.repository;

import com.tailskart.engagement.domain.ContentPage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ContentPageRepository extends JpaRepository<ContentPage, String> {
    List<ContentPage> findAllByOrderBySlugAsc();
    Optional<ContentPage> findBySlugAndIsPublishedTrue(String slug);
}
