package com.messmate;

import java.util.List;

// The shapes of the data used by the admin's Students screen
public final class StudentDtos {

    private StudentDtos() { }

    // status is INVITED, ACTIVE or DEACTIVATED
    public record StudentRow(Long id, String name, String email, String phone,
                             String roomNo, String status) { }

    public record CreateStudentRequest(String name, String email, String phone, String roomNo) { }

    // The activation code is shown to the admin only once
    public record CreateStudentResponse(StudentRow student, String activationCode) { }

    public record RoomRequest(String roomNo) { }

    public record ActiveRequest(boolean active) { }

    public record CodeResponse(String activationCode) { }

    public record RoomBeds(String roomNo, int floor, int capacity, int occupied, int emptyBeds) { }

    public record HostelSummary(int totalBeds, int occupiedBeds, int emptyBeds, List<RoomBeds> rooms) { }
}
