package com.messmate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// The JSON a student sends when posting a complaint
public record ComplaintRequest(

        @NotBlank(message = "Please choose a category")
        String category,

        @NotBlank(message = "Please write your complaint")
        @Size(max = 1000, message = "A complaint can be at most 1000 characters")
        String text
) { }
