package com.messmate;

import java.time.LocalDateTime;
import java.util.List;

// The shapes of the data used for feedback
public final class FeedbackDtos {

    private FeedbackDtos() { }

    // What the student sends
    public record FeedbackRequest(Integer rating, String message, boolean anonymous) { }

    // author and room are empty when the student chose to stay anonymous
    public record FeedbackItem(Long id, Integer rating, String message, String author, String room,
                               LocalDateTime createdAt, boolean reviewed) { }

    // ratingCounts has 4 numbers: how many gave rating 1, 2, 3 and 4
    public record FeedbackOverview(double average, long totalRatings, List<Long> ratingCounts,
                                   List<FeedbackItem> items) { }

    public record ReviewedRequest(boolean reviewed) { }
}
