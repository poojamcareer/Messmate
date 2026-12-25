package com.messmate;

import jakarta.persistence.*;
import lombok.Data;

// One row = one student has read one announcement
@Entity
@Table(name = "announcement_reads",
       uniqueConstraints = @UniqueConstraint(columnNames = {"announcement_id", "user_id"}))
@Data
public class AnnouncementRead {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "announcement_id")
    private Announcement announcement;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;
}
