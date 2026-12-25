package com.messmate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// The shapes of the data used for likes and comments
public final class ReactionDtos {

    private ReactionDtos() { }

    public record CommentRequest(String text) { }

    // mine = true when the logged-in person wrote it (so the delete button can be shown)
    public record CommentResponse(Long id, String author, String text,
                                  LocalDateTime createdAt, boolean mine) { }

    public record LikeResponse(long likes, boolean likedByMe) { }

    // One of today's meals with its likes and comments
    public record MealSocialResponse(Long id, MealType mealType, String items, boolean special,
                                     long likes, boolean likedByMe, List<CommentResponse> comments) { }

    // For the admin: the most liked meals
    public record TopMeal(LocalDate mealDate, MealType mealType, String items, long likes, long comments) { }

    // For the admin: the latest comments from students
    public record RecentComment(Long id, String author, String room, MealType mealType,
                                LocalDate mealDate, String text, LocalDateTime createdAt) { }
}
