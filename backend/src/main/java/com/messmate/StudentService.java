package com.messmate;

import com.messmate.StudentDtos.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

// What the mess admin can do with students and beds
@Service
public class StudentService {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final UserRepository userRepository;
    private final RoomRepository roomRepository;
    private final PasswordEncoder passwordEncoder;
    private final ActivationService activationService;

    public StudentService(UserRepository userRepository,
                          RoomRepository roomRepository,
                          PasswordEncoder passwordEncoder,
                          ActivationService activationService) {
        this.userRepository = userRepository;
        this.roomRepository = roomRepository;
        this.passwordEncoder = passwordEncoder;
        this.activationService = activationService;
    }

    public List<StudentRow> list() {
        return userRepository.findByRole(Role.STUDENT).stream()
                .sorted(Comparator
                        .comparing((User u) -> u.getRoom() == null ? "~" : u.getRoom().getRoomNo())
                        .thenComparing(User::getName))
                .map(this::toRow)
                .toList();
    }

    // Every room with its free beds, so the admin can see where there is space
    public HostelSummary hostel() {
        Map<Long, Long> occupiedByRoom = new HashMap<>();
        for (Object[] row : userRepository.countActiveByRoom()) {
            occupiedByRoom.put(((Number) row[0]).longValue(), ((Number) row[1]).longValue());
        }

        List<RoomBeds> rooms = roomRepository.findAll().stream()
                .sorted(Comparator.comparing(Room::getRoomNo))
                .map(r -> {
                    int occupied = occupiedByRoom.getOrDefault(r.getId(), 0L).intValue();
                    return new RoomBeds(r.getRoomNo(), r.getFloor(), r.getCapacity(),
                            occupied, Math.max(0, r.getCapacity() - occupied));
                })
                .toList();

        int totalBeds = rooms.stream().mapToInt(RoomBeds::capacity).sum();
        int occupiedBeds = rooms.stream().mapToInt(RoomBeds::occupied).sum();
        return new HostelSummary(totalBeds, occupiedBeds, totalBeds - occupiedBeds, rooms);
    }

    public CreateStudentResponse create(CreateStudentRequest request) {
        String name = request.name() == null ? "" : request.name().trim();
        if (name.isEmpty()) {
            throw bad("Please enter the student's name.");
        }
        if (name.length() > 60) {
            throw bad("The name can be at most 60 characters.");
        }

        String email = request.email() == null ? "" : request.email().trim().toLowerCase();
        if (email.length() > 120 || !EMAIL.matcher(email).matches()) {
            throw bad("Please enter a valid email address.");
        }
        // Every student needs their own email, because it is the login ID
        if (userRepository.findByEmail(email).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This email is already registered.");
        }

        String phone = request.phone() == null ? "" : request.phone().trim();
        if (!phone.isEmpty()) {
            int digits = phone.replaceAll("\\D", "").length();
            if (digits < 10 || digits > 13) {
                throw bad("Enter a valid phone number (10 to 13 digits), or leave it empty.");
            }
        }

        Room room = findRoom(request.roomNo());
        requireFreeBed(room);

        User student = new User();
        student.setName(name);
        student.setEmail(email);
        student.setPhone(phone.isEmpty() ? null : phone);
        student.setRole(Role.STUDENT);
        student.setRoom(room);
        student.setActive(true);
        student.setPendingActivation(true);
        // An unguessable password, until the student chooses their own
        student.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));

        String code = activationService.issueCode(student);
        User saved = userRepository.save(student);
        return new CreateStudentResponse(toRow(saved), code);
    }

    public StudentRow moveRoom(Long id, RoomRequest request) {
        User student = findStudent(id);
        Room target = findRoom(request.roomNo());

        boolean sameRoom = student.getRoom() != null && student.getRoom().getId().equals(target.getId());
        if (!sameRoom) {
            if (student.isActive()) {
                requireFreeBed(target);
            }
            student.setRoom(target);
            userRepository.save(student);
        }
        return toRow(student);
    }

    // Deactivate a student who left (the bed becomes free), or bring them back
    public StudentRow setActive(Long id, boolean active) {
        User student = findStudent(id);

        if (active && !student.isActive() && student.getRoom() != null) {
            requireFreeBed(student.getRoom());
        }
        student.setActive(active);
        userRepository.save(student);
        return toRow(student);
    }

    // For a lost code, an expired code, or a forgotten password
    public CodeResponse resetCode(Long id) {
        User student = findStudent(id);
        String code = activationService.issueCode(student);
        userRepository.save(student);
        return new CodeResponse(code);
    }

    /* ---------- Helpers ---------- */

    private User findStudent(Long id) {
        return userRepository.findById(id)
                .filter(u -> u.getRole() == Role.STUDENT)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found."));
    }

    private Room findRoom(String roomNo) {
        if (roomNo == null || roomNo.isBlank()) {
            throw bad("Please choose a room.");
        }
        return roomRepository.findByRoomNo(roomNo.trim())
                .orElseThrow(() -> bad("Room not found."));
    }

    private void requireFreeBed(Room room) {
        long occupied = userRepository.countByRoom_IdAndActiveTrue(room.getId());
        if (occupied >= room.getCapacity()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Room " + room.getRoomNo() + " is full. Please choose a room with an empty bed.");
        }
    }

    private StudentRow toRow(User u) {
        String status = !u.isActive() ? "DEACTIVATED" : u.isPendingActivation() ? "INVITED" : "ACTIVE";
        return new StudentRow(u.getId(), u.getName(), u.getEmail(), u.getPhone(),
                u.getRoom() != null ? u.getRoom().getRoomNo() : null, status);
    }

    private static ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
