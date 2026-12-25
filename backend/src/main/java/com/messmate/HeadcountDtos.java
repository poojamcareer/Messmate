package com.messmate;

import java.time.LocalDate;
import java.util.List;

// The shapes of the data used by the admin's Overview and Rooms screens
public final class HeadcountDtos {

    private HeadcountDtos() { }

    // total = students in the hostel, expected = total - skipped
    public record MealHeadcount(MealType mealType, int total, int skipped, int expected, boolean menuAdded) { }

    public record DayHeadcount(LocalDate date, List<MealHeadcount> meals) { }

    // status is ACTIVE, or INVITED if the student has not activated the account yet
    public record RoomMember(Long id, String name, String status, boolean skipped) { }

    public record RoomView(String roomNo, int floor, int capacity, int skipped, List<RoomMember> members) { }

    public record RoomsResponse(LocalDate date, MealType mealType, boolean menuAdded,
                                int total, int skipped, List<RoomView> rooms) { }
}
