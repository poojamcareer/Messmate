package com.messmate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

// The JSON the admin sends when saving a menu
public record MenuRequest(

        @NotNull(message = "Date is required")
        LocalDate date,

        @NotNull(message = "Meal type is required")
        MealType mealType,

        @NotBlank(message = "Menu items are required")
        @Size(max = 500, message = "Items can be at most 500 characters")
        String items,

        boolean special
) { }
