package com.messmate;

import com.messmate.PasswordDtos.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class PasswordController {

    private final PasswordService passwordService;

    public PasswordController(PasswordService passwordService) {
        this.passwordService = passwordService;
    }

    // For any logged-in user (see SecurityConfig: only login and activate are open to everyone)
    @PostMapping("/change-password")
    public TokenResponse changePassword(@RequestBody ChangePasswordRequest request,
                                        Authentication authentication) {
        String token = passwordService.change(
                authentication.getName(), request.currentPassword(), request.newPassword());
        return new TokenResponse(token);
    }
}
