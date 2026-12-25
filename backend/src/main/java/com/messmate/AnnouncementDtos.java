package com.messmate;

import java.time.LocalDateTime;

// The shapes of the data used for announcements and notifications
public final class AnnouncementDtos {

    private AnnouncementDtos() { }

    // What the admin sends
    public record AnnouncementRequest(AnnouncementType type, String title, String message) { }

    // What a student sees in the notification bell
    public record NotificationResponse(Long id, AnnouncementType type, String title, String message,
                                       LocalDateTime createdAt, boolean read) { }

    // What the admin sees in the history list
    public record AdminAnnouncementResponse(Long id, AnnouncementType type, String title, String message,
                                            LocalDateTime createdAt, String postedBy, boolean automatic,
                                            long readCount, long totalStudents) { }
}
