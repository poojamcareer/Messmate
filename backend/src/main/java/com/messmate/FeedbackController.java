package com.messmate;

import com.messmate.FeedbackDtos.FeedbackRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

// Students send feedback here
@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void submit(@RequestBody FeedbackRequest request, Authentication authentication) {
        feedbackService.submit(authentication.getName(), request);
    }
}
