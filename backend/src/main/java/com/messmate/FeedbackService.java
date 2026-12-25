package com.messmate;

import com.messmate.FeedbackDtos.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
public class FeedbackService {

    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");
    private static final int MAX_MESSAGE_LENGTH = 1000;
    private static final int DAILY_LIMIT = 3;

    private final FeedbackRepository feedbackRepository;
    private final UserRepository userRepository;

    public FeedbackService(FeedbackRepository feedbackRepository, UserRepository userRepository) {
        this.feedbackRepository = feedbackRepository;
        this.userRepository = userRepository;
    }

    /* ---------- For students ---------- */

    public void submit(String email, FeedbackRequest request) {
        User me = findUser(email);

        Integer rating = request.rating();
        if (rating != null && (rating < 1 || rating > 4)) {
            throw bad("The rating must be between 1 and 4.");
        }

        String message = request.message() == null ? "" : request.message().trim();
        if (message.length() > MAX_MESSAGE_LENGTH) {
            throw bad("The message can be at most " + MAX_MESSAGE_LENGTH + " characters.");
        }
        if (rating == null && message.isEmpty()) {
            throw bad("Please choose a rating or write a message.");
        }

        LocalDateTime startOfToday = LocalDate.now(IST).atStartOfDay();
        if (feedbackRepository.countByAuthor_IdAndCreatedAtAfter(me.getId(), startOfToday) >= DAILY_LIMIT) {
            throw bad("You can send up to " + DAILY_LIMIT + " feedback messages a day. Thank you!");
        }

        Feedback feedback = new Feedback();
        feedback.setAuthor(me);
        feedback.setRating(rating);
        feedback.setMessage(message.isEmpty() ? null : message);
        feedback.setAnonymous(request.anonymous());
        feedback.setReviewed(false);
        feedback.setCreatedAt(LocalDateTime.now(IST));
        feedbackRepository.save(feedback);
    }

    /* ---------- For the admin ---------- */

    public FeedbackOverview overview() {
        long[] counts = new long[4];
        for (Object[] row : feedbackRepository.countByRating()) {
            int rating = ((Number) row[0]).intValue();
            if (rating >= 1 && rating <= 4) {
                counts[rating - 1] = ((Number) row[1]).longValue();
            }
        }

        long total = counts[0] + counts[1] + counts[2] + counts[3];
        double average = 0;
        if (total > 0) {
            long weighted = counts[0] + 2 * counts[1] + 3 * counts[2] + 4 * counts[3];
            average = Math.round(weighted * 10.0 / total) / 10.0;
        }

        List<FeedbackItem> items = feedbackRepository.findTop100ByOrderByCreatedAtDesc().stream()
                .map(this::toItem)
                .toList();

        return new FeedbackOverview(average, total,
                List.of(counts[0], counts[1], counts[2], counts[3]), items);
    }

    public FeedbackItem setReviewed(Long id, boolean reviewed) {
        Feedback feedback = feedbackRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Feedback not found."));
        feedback.setReviewed(reviewed);
        return toItem(feedbackRepository.save(feedback));
    }

    /* ---------- Helpers ---------- */

    private FeedbackItem toItem(Feedback f) {
        boolean hidden = f.isAnonymous();
        User author = f.getAuthor();
        String room = author.getRoom() != null ? author.getRoom().getRoomNo() : "-";
        return new FeedbackItem(f.getId(), f.getRating(), f.getMessage(),
                hidden ? "Anonymous" : author.getName(),
                hidden ? null : room,
                f.getCreatedAt(), f.isReviewed());
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in again."));
    }

    private static ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
