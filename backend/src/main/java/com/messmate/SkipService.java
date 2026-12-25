package com.messmate;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

// Students tell the mess the day before which meals they will not eat,
// so the kitchen cooks only what is needed.
@Service
public class SkipService {

    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");

    // A meal can be skipped until this hour (24-hour clock) on the PREVIOUS day
    private static final int CUTOFF_HOUR = 21; // 9 PM

    private final MealRepository mealRepository;
    private final MealSkipRepository skipRepository;
    private final UserRepository userRepository;

    public SkipService(MealRepository mealRepository,
                       MealSkipRepository skipRepository,
                       UserRepository userRepository) {
        this.mealRepository = mealRepository;
        this.skipRepository = skipRepository;
        this.userRepository = userRepository;
    }

    public SkipPlanResponse tomorrowPlan(String email) {
        User me = findUser(email);
        LocalDate tomorrow = LocalDate.now(IST).plusDays(1);

        Set<Long> skippedIds = skipRepository
                .findByUser_IdAndMeal_MealDate(me.getId(), tomorrow).stream()
                .map(s -> s.getMeal().getId())
                .collect(Collectors.toSet());

        List<SkipMealResponse> meals = mealRepository.findByMealDateBetween(tomorrow, tomorrow).stream()
                .sorted(Comparator.comparingInt(m -> m.getMealType().ordinal()))
                .map(m -> new SkipMealResponse(
                        m.getId(), m.getMealDate(), m.getMealType(), m.getItems(),
                        m.isSpecial(), skippedIds.contains(m.getId())))
                .toList();

        return new SkipPlanResponse(tomorrow, isOpen(tomorrow), cutoffLabel(), meals);
    }

    @Transactional
    public void skip(String email, Long mealId) {
        User me = findUser(email);
        Meal meal = findOpenMeal(mealId);

        if (!skipRepository.existsByMeal_IdAndUser_Id(mealId, me.getId())) {
            MealSkip skip = new MealSkip();
            skip.setMeal(meal);
            skip.setUser(me);
            skip.setCreatedAt(LocalDateTime.now(IST));
            skipRepository.save(skip);
        }
    }

    @Transactional
    public void undoSkip(String email, Long mealId) {
        User me = findUser(email);
        findOpenMeal(mealId);
        skipRepository.deleteByMeal_IdAndUser_Id(mealId, me.getId());
    }

    /* ---------- Helpers ---------- */

    // True while it is before the cutoff time on the day before the meal
    private boolean isOpen(LocalDate mealDate) {
        LocalDateTime cutoff = mealDate.minusDays(1).atTime(CUTOFF_HOUR, 0);
        return LocalDateTime.now(IST).isBefore(cutoff);
    }

    private String cutoffLabel() {
        String time = LocalTime.of(CUTOFF_HOUR, 0)
                .format(DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH));
        return time + " today";
    }

    private Meal findOpenMeal(Long mealId) {
        Meal meal = mealRepository.findById(mealId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Meal not found."));

        if (!isOpen(meal.getMealDate())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Skipping is closed for this meal. It must be done before " + cutoffLabel().replace(" today", "")
                            + " the day before.");
        }
        return meal;
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in again."));
    }
}
