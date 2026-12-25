package com.messmate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface MealSkipRepository extends JpaRepository<MealSkip, Long> {

    boolean existsByMeal_IdAndUser_Id(Long mealId, Long userId);

    void deleteByMeal_IdAndUser_Id(Long mealId, Long userId);

    // All the meals this student skipped on one day
    List<MealSkip> findByUser_IdAndMeal_MealDate(Long userId, LocalDate mealDate);

    long countByMeal_Id(Long mealId);

    // Used when a meal is deleted from the planner
    void deleteByMeal_Id(Long mealId);

    // Skips of active students for every meal between two dates: [mealDate, mealType, count]
    @Query("select s.meal.mealDate, s.meal.mealType, count(s) from MealSkip s "
            + "where s.meal.mealDate between :fromDay and :toDay and s.user.active = true "
            + "group by s.meal.mealDate, s.meal.mealType")
    List<Object[]> countSkipsBetween(@Param("fromDay") LocalDate fromDay,
                                     @Param("toDay") LocalDate toDay);

    // The ids of the students who skipped one particular meal
    @Query("select s.user.id from MealSkip s "
            + "where s.meal.mealDate = :mealDay and s.meal.mealType = :mealKind and s.user.active = true")
    List<Long> findSkippedUserIds(@Param("mealDay") LocalDate mealDay,
                                  @Param("mealKind") MealType mealKind);
}
