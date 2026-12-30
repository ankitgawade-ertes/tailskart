package com.tailskart.engagement.repository;

import com.tailskart.engagement.domain.NewsletterSubscriber;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface NewsletterSubscriberRepository extends JpaRepository<NewsletterSubscriber, String> {
    Optional<NewsletterSubscriber> findByEmailIgnoreCase(String email);
}
