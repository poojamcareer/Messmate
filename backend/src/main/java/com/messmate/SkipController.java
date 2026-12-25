package com.messmate;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/skips")
public class SkipController {

    private final SkipService skipService;

    public SkipController(SkipService skipService) {
        this.skipService = skipService;
    }

    // Tomorrow's meals with this student's skip choices
    @GetMapping("/tomorrow")
    public SkipPlanResponse tomorrow(Authentication authentication) {
        return skipService.tomorrowPlan(authentication.getName());
    }

    // "I will not eat this meal"
    @PostMapping("/{mealId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void skip(@PathVariable Long mealId, Authentication authentication) {
        skipService.skip(authentication.getName(), mealId);
    }

    // "I changed my mind, I will eat it"
    @DeleteMapping("/{mealId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void undo(@PathVariable Long mealId, Authentication authentication) {
        skipService.undoSkip(authentication.getName(), mealId);
    }
}
