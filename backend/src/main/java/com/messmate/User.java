package com.messmate;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    // The login ID. It must be different for every person.
    @Column(unique = true, nullable = false)
    private String email;

    // Stores a BCrypt hash, never the plain password
    @Column(nullable = false)
    private String password;

    private String phone;

    // Only for admin accounts (the staff member's employee number)
    @Column(unique = true)
    private String employeeId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    // Many students live in one room (the admin has no room)
    @ManyToOne
    @JoinColumn(name = "room_id")
    private Room room;

    // false = the student has left or was deactivated by the admin
    private boolean active = true;

    // true = the admin added this email, but the student has not chosen a password yet
    private boolean pendingActivation = false;

    // A hash of the one-time code the admin gives to the student
    private String activationCodeHash;
    private LocalDateTime activationExpiresAt;
    private int failedActivations;

    // Login tokens created before this moment stop working (set when the password changes)
    private LocalDateTime passwordChangedAt;
}
