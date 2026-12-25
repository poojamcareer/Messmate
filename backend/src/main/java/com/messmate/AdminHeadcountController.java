package com.messmate;

import com.messmate.HeadcountDtos.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

// Only the ADMIN role can reach /api/admin/** (see SecurityConfig)
@RestController
@RequestMapping("/api/admin")
public class AdminHeadcountController {

    private final HeadcountService headcountService;

    public AdminHeadcountController(HeadcountService headcountService) {
        this.headcountService = headcountService;
    }

    // Example: /api/admin/headcount?from=2026-12-21&to=2026-12-27
    @GetMapping("/headcount")
    public List<DayHeadcount> headcount(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return headcountService.range(from, to);
    }

    // Example: /api/admin/rooms-view?date=2026-12-22&meal=LUNCH
    @GetMapping("/rooms-view")
    public RoomsResponse rooms(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "LUNCH") MealType meal) {
        return headcountService.rooms(date, meal);
    }
}
