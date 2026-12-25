package com.messmate;

import com.messmate.ReactionDtos.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Only the ADMIN role can reach /api/admin/** (see SecurityConfig)
@RestController
@RequestMapping("/api/admin/reactions")
public class AdminReactionController {

    private final ReactionService reactionService;

    public AdminReactionController(ReactionService reactionService) {
        this.reactionService = reactionService;
    }

    // The most liked meals of the last 7 days (or the number of days you ask for)
    @GetMapping("/top")
    public List<TopMeal> top(@RequestParam(defaultValue = "7") int days) {
        return reactionService.topMeals(days);
    }

    @GetMapping("/comments")
    public List<RecentComment> comments() {
        return reactionService.recentComments();
    }
}
