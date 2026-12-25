package com.messmate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    List<Feedback> findTop100ByOrderByCreatedAtDesc();

    // Used to stop spam: how many feedback messages this student sent since a time
    long countByAuthor_IdAndCreatedAtAfter(Long userId, LocalDateTime after);

    // How many students gave each rating: [rating, count]
    @Query("select f.rating, count(f) from Feedback f where f.rating is not null group by f.rating")
    List<Object[]> countByRating();
}
