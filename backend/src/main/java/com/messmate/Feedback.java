package com.messmate;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

// A student's feedback about the mess: a rating (1 to 4), a message, or both
@Entity
@Table(name = "feedback")
@Data
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Always saved (to stop abuse), but hidden from the admin when "anonymous" is true
    @ManyToOne(optional = false)
    @JoinColumn(name = "author_id")
    private User author;

    // 1 = unhappy ... 4 = very happy. Can be empty if the student only wrote a message.
    private Integer rating;

    @Column(length = 1000)
    private String message;

    private boolean anonymous;

    // The admin ticks this after reading it
    private boolean reviewed;

    private LocalDateTime createdAt;
}
