package com.messmate;

import com.messmate.ReactionDtos.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

// Likes and comments on the meals of the day
@Service
public class ReactionService {

    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");
    private static final int MAX_COMMENT_LENGTH = 300;
    private static final int DAILY_COMMENT_LIMIT = 10;

    private final MealRepository mealRepository;
    private final MealLikeRepository likeRepository;
    private final MealCommentRepository commentRepository;
    private final UserRepository userRepository;

    public ReactionService(MealRepository mealRepository,
                           MealLikeRepository likeRepository,
                           MealCommentRepository commentRepository,
                           UserRepository userRepository) {
        this.mealRepository = mealRepository;
        this.likeRepository = likeRepository;
        this.commentRepository = commentRepository;
        this.userRepository = userRepository;
    }

    /* ---------- For students ---------- */

    // Today's meals with likes and comments, in one go
    public List<MealSocialResponse> today(String email) {
        User me = findUser(email);
        LocalDate today = LocalDate.now(IST);

        Map<Long, Long> likeCounts = toCountMap(likeRepository.countByMealForDay(today));
        Set<Long> likedByMe = new HashSet<>(likeRepository.findLikedMealIds(today, me.getId()));

        Map<Long, List<MealComment>> commentsByMeal = commentRepository
                .findByMeal_MealDateOrderByCreatedAtAsc(today).stream()
                .collect(Collectors.groupingBy(c -> c.getMeal().getId()));

        return mealRepository.findByMealDateBetween(today, today).stream()
                .sorted(Comparator.comparingInt(m -> m.getMealType().ordinal()))
                .map(m -> new MealSocialResponse(
                        m.getId(), m.getMealType(), m.getItems(), m.isSpecial(),
                        likeCounts.getOrDefault(m.getId(), 0L),
                        likedByMe.contains(m.getId()),
                        commentsByMeal.getOrDefault(m.getId(), List.of()).stream()
                                .map(c -> toComment(c, me))
                                .toList()))
                .toList();
    }

    // Press once to like, press again to take the like back
    @Transactional
    public LikeResponse toggleLike(String email, Long mealId) {
        User me = findUser(email);
        Meal meal = findReactableMeal(mealId);

        if (likeRepository.existsByMeal_IdAndUser_Id(mealId, me.getId())) {
            likeRepository.deleteByMeal_IdAndUser_Id(mealId, me.getId());
        } else {
            MealLike like = new MealLike();
            like.setMeal(meal);
            like.setUser(me);
            likeRepository.save(like);
        }

        return new LikeResponse(
                likeRepository.countByMeal_Id(mealId),
                likeRepository.existsByMeal_IdAndUser_Id(mealId, me.getId()));
    }

    public CommentResponse addComment(String email, Long mealId, String text) {
        User me = findUser(email);
        Meal meal = findReactableMeal(mealId);

        String body = text == null ? "" : text.trim();
        if (body.isEmpty()) {
            throw bad("Please write a comment.");
        }
        if (body.length() > MAX_COMMENT_LENGTH) {
            throw bad("A comment can be at most " + MAX_COMMENT_LENGTH + " characters.");
        }

        // A simple guard against spam
        LocalDateTime startOfToday = LocalDate.now(IST).atStartOfDay();
        if (commentRepository.countByAuthor_IdAndCreatedAtAfter(me.getId(), startOfToday) >= DAILY_COMMENT_LIMIT) {
            throw bad("You have reached today's limit of " + DAILY_COMMENT_LIMIT + " comments.");
        }

        MealComment comment = new MealComment();
        comment.setMeal(meal);
        comment.setAuthor(me);
        comment.setBody(body);
        comment.setCreatedAt(LocalDateTime.now(IST));
        return toComment(commentRepository.save(comment), me);
    }

    // The writer can delete their own comment. The admin can delete any comment.
    public void deleteComment(String email, Long commentId) {
        User me = findUser(email);
        MealComment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Comment not found."));

        boolean allowed = me.getRole() == Role.ADMIN || comment.getAuthor().getId().equals(me.getId());
        if (!allowed) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only delete your own comments.");
        }
        commentRepository.deleteById(commentId);
    }

    /* ---------- For the admin ---------- */

    // The most liked meals of the last few days
    public List<TopMeal> topMeals(int days) {
        int span = Math.min(Math.max(days, 1), 31);
        LocalDate to = LocalDate.now(IST);
        LocalDate from = to.minusDays(span - 1);

        Map<Long, Long> likeCounts = toCountMap(likeRepository.countByMealBetween(from, to));
        Map<Long, Long> commentCounts = toCountMap(commentRepository.countByMealBetween(from, to));

        return mealRepository.findByMealDateBetween(from, to).stream()
                .map(m -> new TopMeal(m.getMealDate(), m.getMealType(), m.getItems(),
                        likeCounts.getOrDefault(m.getId(), 0L),
                        commentCounts.getOrDefault(m.getId(), 0L)))
                .filter(t -> t.likes() > 0 || t.comments() > 0)
                .sorted((a, b) -> {
                    int byLikes = Long.compare(b.likes(), a.likes());
                    return byLikes != 0 ? byLikes : b.mealDate().compareTo(a.mealDate());
                })
                .limit(5)
                .toList();
    }

    public List<RecentComment> recentComments() {
        return commentRepository.findTop10ByOrderByCreatedAtDesc().stream()
                .map(c -> new RecentComment(
                        c.getId(),
                        c.getAuthor().getName(),
                        c.getAuthor().getRoom() != null ? c.getAuthor().getRoom().getRoomNo() : "-",
                        c.getMeal().getMealType(),
                        c.getMeal().getMealDate(),
                        c.getBody(),
                        c.getCreatedAt()))
                .toList();
    }

    /* ---------- Helpers ---------- */

    // People can react to a meal on the day it is served (not before)
    private Meal findReactableMeal(Long mealId) {
        Meal meal = mealRepository.findById(mealId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Meal not found."));
        if (meal.getMealDate().isAfter(LocalDate.now(IST))) {
            throw bad("You can like or comment on a meal on the day it is served.");
        }
        return meal;
    }

    private CommentResponse toComment(MealComment c, User me) {
        return new CommentResponse(c.getId(), c.getAuthor().getName(), c.getBody(),
                c.getCreatedAt(), c.getAuthor().getId().equals(me.getId()));
    }

    private Map<Long, Long> toCountMap(List<Object[]> rows) {
        Map<Long, Long> map = new HashMap<>();
        for (Object[] row : rows) {
            map.put(((Number) row[0]).longValue(), ((Number) row[1]).longValue());
        }
        return map;
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in again."));
    }

    private static ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
