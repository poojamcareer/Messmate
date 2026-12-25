package com.messmate;

import com.messmate.FeedbackDtos.*;
import org.springframework.web.bind.annotation.*;

// Only the ADMIN role can reach /api/admin/** (see SecurityConfig)
@RestController
@RequestMapping("/api/admin/feedback")
public class AdminFeedbackController {

    private final FeedbackService feedbackService;

    public AdminFeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @GetMapping
    public FeedbackOverview overview() {
        return feedbackService.overview();
    }

    @PatchMapping("/{id}/reviewed")
    public FeedbackItem setReviewed(@PathVariable Long id, @RequestBody ReviewedRequest request) {
        return feedbackService.setReviewed(id, request.reviewed());
    }
}
