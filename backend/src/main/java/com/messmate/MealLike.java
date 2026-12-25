package com.messmate;

import jakarta.persistence.*;
import lombok.Data;

// One row = one student liked one meal (a student can like a meal only once)
@Entity
@Table(name = "meal_likes",
       uniqueConstraints = @UniqueConstraint(columnNames = {"meal_id", "user_id"}))
@Data
public class MealLike {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "meal_id")
    private Meal meal;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;
}
