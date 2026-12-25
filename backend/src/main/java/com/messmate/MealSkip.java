package com.messmate;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

// One row = one student will NOT eat one meal
@Entity
@Table(name = "meal_skips",
       uniqueConstraints = @UniqueConstraint(columnNames = {"meal_id", "user_id"}))
@Data
public class MealSkip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "meal_id")
    private Meal meal;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    private LocalDateTime createdAt;
}
