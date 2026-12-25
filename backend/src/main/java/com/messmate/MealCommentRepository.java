package com.messmate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface MealCommentRepository extends JpaRepository<MealComment, Long> {

    // All comments on the meals of one day, oldest first
    List<MealComment> findByMeal_MealDateOrderByCreatedAtAsc(LocalDate mealDate);

    // Used to stop spam: how many comments did this student write since a time
    long countByAuthor_IdAndCreatedAtAfter(Long userId, LocalDateTime after);

    List<MealComment> findTop10ByOrderByCreatedAtDesc();

    // Used when a meal is deleted from the planner
    void deleteByMeal_Id(Long mealId);

    // Comments for every meal between two dates: [mealId, count]
    @Query("select c.meal.id, count(c) from MealComment c "
            + "where c.meal.mealDate between :fromDay and :toDay group by c.meal.id")
    List<Object[]> countByMealBetween(@Param("fromDay") LocalDate fromDay,
                                      @Param("toDay") LocalDate toDay);
}
