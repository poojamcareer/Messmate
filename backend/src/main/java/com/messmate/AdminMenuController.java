package com.messmate;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

// Endpoints for the mess admin.
// NOTE: these are not protected yet. In the login step we lock /api/admin/** to the ADMIN role.
@RestController
@RequestMapping("/api/admin/menus")
public class AdminMenuController {

    private final MealService mealService;

    public AdminMenuController(MealService mealService) {
        this.mealService = mealService;
    }

    // Example: /api/admin/menus?from=2026-12-01&to=2026-12-14
    @GetMapping
    public List<Meal> list(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return mealService.getRange(from, to);
    }

    @PostMapping
    public Meal save(@Valid @RequestBody MenuRequest request) {
        return mealService.save(request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        mealService.delete(id);
    }
}
