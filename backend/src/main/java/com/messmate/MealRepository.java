package com.messmate;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MealRepository extends JpaRepository<Meal, Long> {

    List<Meal> findByMealDateBetween(LocalDate from, LocalDate to);

    Optional<Meal> findByMealDateAndMealType(LocalDate mealDate, MealType mealType);
}