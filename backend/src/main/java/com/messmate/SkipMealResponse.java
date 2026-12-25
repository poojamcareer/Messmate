package com.messmate;

import java.time.LocalDate;

// One of tomorrow's meals, and whether this student has skipped it
public record SkipMealResponse(
        Long id,
        LocalDate mealDate,
        MealType mealType,
        String items,
        boolean special,
        boolean skipped
) { }
