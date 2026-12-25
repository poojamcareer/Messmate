package com.messmate;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {

    // Newest first
    List<Announcement> findByCreatedAtAfterOrderByCreatedAtDesc(LocalDateTime after);

    List<Announcement> findTop50ByOrderByCreatedAtDesc();

    Optional<Announcement> findByRelatedMealId(Long mealId);
}
