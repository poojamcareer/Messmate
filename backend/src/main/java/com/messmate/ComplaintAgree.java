package com.messmate;

import jakarta.persistence.*;
import lombok.Data;

// One row = one student pressed "Me too" on one complaint
@Entity
@Table(name = "complaint_agrees",
       uniqueConstraints = @UniqueConstraint(columnNames = {"complaint_id", "user_id"}))
@Data
public class ComplaintAgree {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "complaint_id")
    private Complaint complaint;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;
}
