package com.messmate;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Table(name = "meals",
       uniqueConstraints = @UniqueConstraint(columnNames = {"meal_date", "meal_type"}))
@Data
public class Meal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate mealDate;

    @Enumerated(EnumType.STRING)
    private MealType mealType;

    @Column(length = 500)
    private String items;

    private boolean special;
}
