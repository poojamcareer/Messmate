package com.messmate;

import java.time.LocalDateTime;

// What the browser receives for each complaint
public record ComplaintResponse(
        Long id,
        String author,
        String room,
        String category,
        String text,
        LocalDateTime createdAt,
        ComplaintStatus status,
        long agrees,
        boolean agreedByMe
) { }
