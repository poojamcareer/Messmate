package com.messmate;

import com.messmate.AnnouncementDtos.NotificationResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// The notification bell: for any logged-in user
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final AnnouncementService announcementService;

    public NotificationController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    @GetMapping
    public List<NotificationResponse> list(Authentication authentication) {
        return announcementService.forStudent(authentication.getName());
    }

    @PostMapping("/{id}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markRead(@PathVariable Long id, Authentication authentication) {
        announcementService.markRead(authentication.getName(), id);
    }

    @PostMapping("/read-all")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markAllRead(Authentication authentication) {
        announcementService.markAllRead(authentication.getName());
    }
}
