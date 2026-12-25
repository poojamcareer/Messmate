package com.messmate;

import java.time.LocalDate;
import java.util.List;

// Tomorrow's meals plus whether skipping is still open
public record SkipPlanResponse(
        LocalDate date,
        boolean open,
        String cutoffLabel,
        List<SkipMealResponse> meals
) { }
