package com.messmate;

import com.messmate.HeadcountDtos.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

// Turns the students and their skips into the numbers the kitchen needs
@Service
public class HeadcountService {

    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");
    private static final int MAX_DAYS = 31;

    private final UserRepository userRepository;
    private final RoomRepository roomRepository;
    private final MealRepository mealRepository;
    private final MealSkipRepository skipRepository;

    public HeadcountService(UserRepository userRepository,
                            RoomRepository roomRepository,
                            MealRepository mealRepository,
                            MealSkipRepository skipRepository) {
        this.userRepository = userRepository;
        this.roomRepository = roomRepository;
        this.mealRepository = mealRepository;
        this.skipRepository = skipRepository;
    }

    // Expected number of students for every meal, for every day in the range
    public List<DayHeadcount> range(LocalDate from, LocalDate to) {
        LocalDate start = (from != null) ? from : LocalDate.now(IST);
        LocalDate end = (to != null) ? to : start;
        if (end.isBefore(start) || start.plusDays(MAX_DAYS).isBefore(end)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Please choose a date range of at most " + MAX_DAYS + " days.");
        }

        int total = (int) userRepository.countByRoleAndActiveTrue(Role.STUDENT);

        Map<String, Integer> skips = new HashMap<>();
        for (Object[] row : skipRepository.countSkipsBetween(start, end)) {
            skips.put(row[0] + "|" + row[1], ((Number) row[2]).intValue());
        }

        Set<String> menus = mealRepository.findByMealDateBetween(start, end).stream()
                .map(m -> m.getMealDate() + "|" + m.getMealType())
                .collect(Collectors.toSet());

        List<DayHeadcount> days = new ArrayList<>();
        for (LocalDate day = start; !day.isAfter(end); day = day.plusDays(1)) {
            List<MealHeadcount> meals = new ArrayList<>();
            for (MealType type : MealType.values()) {
                String key = day + "|" + type;
                int skipped = skips.getOrDefault(key, 0);
                meals.add(new MealHeadcount(type, total, skipped, total - skipped, menus.contains(key)));
            }
            days.add(new DayHeadcount(day, meals));
        }
        return days;
    }

    // Every room, who lives there, and who has skipped one particular meal
    public RoomsResponse rooms(LocalDate date, MealType mealType) {
        LocalDate day = (date != null) ? date : LocalDate.now(IST);

        Set<Long> skippedIds = new HashSet<>(skipRepository.findSkippedUserIds(day, mealType));
        boolean menuAdded = mealRepository.findByMealDateAndMealType(day, mealType).isPresent();

        Map<Long, List<User>> studentsByRoom = userRepository.findByRole(Role.STUDENT).stream()
                .filter(User::isActive)
                .filter(u -> u.getRoom() != null)
                .collect(Collectors.groupingBy(u -> u.getRoom().getId()));

        List<RoomView> rooms = roomRepository.findAll().stream()
                .sorted(Comparator.comparing(Room::getRoomNo))
                .map(room -> {
                    List<RoomMember> members = studentsByRoom.getOrDefault(room.getId(), List.of()).stream()
                            .sorted(Comparator.comparing(User::getName))
                            .map(u -> new RoomMember(
                                    u.getId(),
                                    u.getName(),
                                    u.isPendingActivation() ? "INVITED" : "ACTIVE",
                                    skippedIds.contains(u.getId())))
                            .toList();
                    int skipped = (int) members.stream().filter(RoomMember::skipped).count();
                    return new RoomView(room.getRoomNo(), room.getFloor(), room.getCapacity(), skipped, members);
                })
                .toList();

        int total = rooms.stream().mapToInt(r -> r.members().size()).sum();
        int skipped = rooms.stream().mapToInt(RoomView::skipped).sum();
        return new RoomsResponse(day, mealType, menuAdded, total, skipped, rooms);
    }
}
