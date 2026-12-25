package com.messmate;

import jakarta.validation.constraints.NotNull;

// The JSON the admin sends to mark a complaint OPEN or RESOLVED
public record StatusRequest(

        @NotNull(message = "Status is required")
        ComplaintStatus status
) { }
