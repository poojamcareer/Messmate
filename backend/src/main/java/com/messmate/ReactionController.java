package com.messmate;

import com.messmate.ReactionDtos.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Likes and comments for any logged-in user
@RestController
@RequestMapping("/api/reactions")
public class ReactionController {

    private final ReactionService reactionService;

    public ReactionController(ReactionService reactionService) {
        this.reactionService = reactionService;
    }

    @GetMapping("/today")
    public List<MealSocialResponse> today(Authentication authentication) {
        return reactionService.today(authentication.getName());
    }

    @PostMapping("/meals/{mealId}/like")
    public LikeResponse like(@PathVariable Long mealId, Authentication authentication) {
        return reactionService.toggleLike(authentication.getName(), mealId);
    }

    @PostMapping("/meals/{mealId}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse comment(@PathVariable Long mealId,
                                   @RequestBody CommentRequest request,
                                   Authentication authentication) {
        return reactionService.addComment(authentication.getName(), mealId, request.text());
    }

    @DeleteMapping("/comments/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteComment(@PathVariable Long commentId, Authentication authentication) {
        reactionService.deleteComment(authentication.getName(), commentId);
    }
}
