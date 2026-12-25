package com.messmate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface MealLikeRepository extends JpaRepository<MealLike, Long> {

    boolean existsByMeal_IdAndUser_Id(Long mealId, Long userId);

    void deleteByMeal_IdAndUser_Id(Long mealId, Long userId);

    long countByMeal_Id(Long mealId);

    // Used when a meal is deleted from the planner
    void deleteByMeal_Id(Long mealId);

    // Likes for every meal served on one day: [mealId, count]
    @Query("select l.meal.id, count(l) from MealLike l where l.meal.mealDate = :mealDay group by l.meal.id")
    List<Object[]> countByMealForDay(@Param("mealDay") LocalDate mealDay);

    // Likes for every meal between two dates: [mealId, count]
    @Query("select l.meal.id, count(l) from MealLike l "
            + "where l.meal.mealDate between :fromDay and :toDay group by l.meal.id")
    List<Object[]> countByMealBetween(@Param("fromDay") LocalDate fromDay,
                                      @Param("toDay") LocalDate toDay);

    // The meals one student liked on one day
    @Query("select l.meal.id from MealLike l where l.meal.mealDate = :mealDay and l.user.id = :userId")
    List<Long> findLikedMealIds(@Param("mealDay") LocalDate mealDay, @Param("userId") Long userId);
}
