package com.messmate;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Endpoints for any logged-in user (students and admin)
@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {

    private final ComplaintService complaintService;

    public ComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    @GetMapping
    public List<ComplaintResponse> list(Authentication authentication) {
        return complaintService.list(authentication.getName());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ComplaintResponse create(@Valid @RequestBody ComplaintRequest request,
                                    Authentication authentication) {
        return complaintService.create(authentication.getName(), request);
    }

    @PostMapping("/{id}/agree")
    public ComplaintResponse agree(@PathVariable Long id, Authentication authentication) {
        return complaintService.toggleAgree(authentication.getName(), id);
    }
}
