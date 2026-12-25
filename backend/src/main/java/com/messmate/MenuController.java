package com.messmate;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

// Endpoints for students
@RestController
@RequestMapping("/api/menus")
public class MenuController {

    private final MealService mealService;

    public MenuController(MealService mealService) {
        this.mealService = mealService;
    }

    @GetMapping("/today")
    public List<Meal> today() {
        return mealService.getToday();
    }

    @GetMapping("/week")
    public List<Meal> week() {
        return mealService.getThisWeek();
    }

    @GetMapping("/next-week")
    public List<Meal> nextWeek() {
        if (!mealService.isNextWeekPublished()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Next week's menu is published every Saturday at 6 PM.");
        }
        return mealService.getNextWeek();
    }
}
