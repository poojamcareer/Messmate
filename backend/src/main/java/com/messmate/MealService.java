package com.messmate;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.Comparator;
import java.util.List;

@Service
public class MealService {

    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");

    private final MealRepository mealRepository;
    private final MealSkipRepository skipRepository;
    private final MealLikeRepository likeRepository;
    private final MealCommentRepository commentRepository;
    private final AnnouncementService announcementService;

    public MealService(MealRepository mealRepository,
                       MealSkipRepository skipRepository,
                       MealLikeRepository likeRepository,
                       MealCommentRepository commentRepository,
                       AnnouncementService announcementService) {
        this.mealRepository = mealRepository;
        this.skipRepository = skipRepository;
        this.likeRepository = likeRepository;
        this.commentRepository = commentRepository;
        this.announcementService = announcementService;
    }

    /* ---------- For students ---------- */

    public List<Meal> getToday() {
        LocalDate today = LocalDate.now(IST);
        return between(today, today);
    }

    // Monday to Sunday of the current week
    public List<Meal> getThisWeek() {
        LocalDate monday = LocalDate.now(IST).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        return between(monday, monday.plusDays(6));
    }

    // Next week's chart is published every Saturday at 6 PM (and stays visible on Sunday)
    public boolean isNextWeekPublished() {
        LocalDateTime now = LocalDateTime.now(IST);
        DayOfWeek day = now.getDayOfWeek();
        return day == DayOfWeek.SUNDAY || (day == DayOfWeek.SATURDAY && now.getHour() >= 18);
    }

    public List<Meal> getNextWeek() {
        LocalDate nextMonday = LocalDate.now(IST).with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        return between(nextMonday, nextMonday.plusDays(6));
    }

    /* ---------- For the admin ---------- */

    public List<Meal> getRange(LocalDate from, LocalDate to) {
        LocalDate start = (from != null) ? from : LocalDate.now(IST);
        LocalDate end = (to != null) ? to : start.plusDays(13);
        return between(start, end);
    }

    // Creates the menu, or updates it if that date and meal already exist.
    // A special meal also sends an announcement to the students.
    @Transactional
    public Meal save(MenuRequest request) {
        Meal meal = mealRepository
                .findByMealDateAndMealType(request.date(), request.mealType())
                .orElseGet(Meal::new);

        meal.setMealDate(request.date());
        meal.setMealType(request.mealType());
        meal.setItems(request.items().trim());
        meal.setSpecial(request.special());

        Meal saved = mealRepository.save(meal);
        announcementService.syncSpecialMeal(saved);
        return saved;
    }

    // Deleting a meal also removes what depends on it: skips, likes, comments and its announcement
    @Transactional
    public void delete(Long id) {
        if (!mealRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Menu not found");
        }
        skipRepository.deleteByMeal_Id(id);
        likeRepository.deleteByMeal_Id(id);
        commentRepository.deleteByMeal_Id(id);
        announcementService.removeForMeal(id);
        mealRepository.deleteById(id);
    }

    /* ---------- Helper ---------- */

    // Sorted by date, then breakfast, lunch, dinner
    private List<Meal> between(LocalDate from, LocalDate to) {
        return mealRepository.findByMealDateBetween(from, to).stream()
                .sorted(Comparator.comparing(Meal::getMealDate)
                        .thenComparing(m -> m.getMealType().ordinal()))
                .toList();
    }
}
