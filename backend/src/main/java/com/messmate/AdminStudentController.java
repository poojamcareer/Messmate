package com.messmate;

import com.messmate.StudentDtos.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Only the ADMIN role can reach /api/admin/** (see SecurityConfig)
@RestController
@RequestMapping("/api/admin")
public class AdminStudentController {

    private final StudentService studentService;

    public AdminStudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/students")
    public List<StudentRow> list() {
        return studentService.list();
    }

    // Beds in every room: how many are used and how many are free
    @GetMapping("/hostel")
    public HostelSummary hostel() {
        return studentService.hostel();
    }

    @PostMapping("/students")
    @ResponseStatus(HttpStatus.CREATED)
    public CreateStudentResponse create(@RequestBody CreateStudentRequest request) {
        return studentService.create(request);
    }

    @PutMapping("/students/{id}/room")
    public StudentRow moveRoom(@PathVariable Long id, @RequestBody RoomRequest request) {
        return studentService.moveRoom(id, request);
    }

    @PatchMapping("/students/{id}/active")
    public StudentRow setActive(@PathVariable Long id, @RequestBody ActiveRequest request) {
        return studentService.setActive(id, request.active());
    }

    @PostMapping("/students/{id}/reset-code")
    public CodeResponse resetCode(@PathVariable Long id) {
        return studentService.resetCode(id);
    }
}
