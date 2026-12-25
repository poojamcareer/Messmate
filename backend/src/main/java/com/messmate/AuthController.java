package com.messmate;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final ActivationService activationService;

    public AuthController(UserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          JwtService jwtService,
                          ActivationService activationService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.activationService = activationService;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        User user = userRepository.findByEmail(request.email().trim().toLowerCase())
                .filter(User::isActive)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Invalid email or password."));

        // The admin added this email, but the student has not chosen a password yet
        if (user.isPendingActivation()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Your account is not activated yet. Choose \"Activate your account\" "
                            + "and use the code from the mess admin.");
        }

        // The same message for a wrong email and a wrong password
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password.");
        }

        return new LoginResponse(jwtService.generateToken(user), UserInfo.from(user));
    }

    // First time: email + code from the admin + a new password of the student's own
    @PostMapping("/activate")
    public LoginResponse activate(@Valid @RequestBody ActivateRequest request) {
        User user = activationService.activate(request.email(), request.code(), request.password());
        return new LoginResponse(jwtService.generateToken(user), UserInfo.from(user));
    }

    // Who is logged in right now (based on the token)
    @GetMapping("/me")
    public UserInfo me(Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Please log in again."));
        return UserInfo.from(user);
    }
}
