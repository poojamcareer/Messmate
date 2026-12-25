package com.messmate;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProfileService {

    private final UserRepository userRepository;

    public ProfileService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserInfo update(String email, ProfileRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in again."));

        // ----- name -----
        String name = request.name() == null ? "" : request.name().trim();
        if (name.isEmpty()) {
            throw bad("Please enter your name.");
        }
        if (name.length() > 60) {
            throw bad("The name can be at most 60 characters.");
        }

        // ----- phone -----
        String phone = request.phone() == null ? "" : request.phone().trim();
        if (!phone.isEmpty()) {
            int digits = phone.replaceAll("\\D", "").length();
            if (digits < 10 || digits > 13 || !phone.matches("^[+0-9 ()-]{10,20}$")) {
                throw bad("Enter a valid phone number (10 to 13 digits).");
            }
        } else if (user.getRole() == Role.STUDENT) {
            throw bad("Please enter your phone number.");
        }

        user.setName(name);
        user.setPhone(phone.isEmpty() ? null : phone);

        // ----- employee ID (admin only) -----
        if (user.getRole() == Role.ADMIN) {
            String employeeId = request.employeeId() == null ? "" : request.employeeId().trim();
            if (employeeId.isEmpty()) {
                throw bad("Employee ID is required for admin accounts.");
            }
            if (employeeId.length() > 30) {
                throw bad("The employee ID can be at most 30 characters.");
            }
            userRepository.findByEmployeeId(employeeId)
                    .filter(other -> !other.getId().equals(user.getId()))
                    .ifPresent(other -> {
                        throw bad("This employee ID is already used by another account.");
                    });
            user.setEmployeeId(employeeId);
        }

        return UserInfo.from(userRepository.save(user));
    }

    private static ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
