package com.messmate;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

// A message from the mess to all students (special meal, food over, mess closed...)
@Entity
@Table(name = "announcements")
@Data
public class Announcement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AnnouncementType type;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, length = 500)
    private String message;

    private LocalDateTime createdAt;

    // Name of the admin who posted it, or "System" for automatic ones
    private String postedBy;

    // Set only for the automatic "special meal" announcements made from the weekly planner
    private Long relatedMealId;
}
