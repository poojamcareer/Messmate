package com.messmate;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.ZoneId;

// The admin adds a student's email and gets a one-time activation code.
// The student uses that email + code to choose their own password.
// The code makes sure only the real student can claim the account.
@Service
public class ActivationService {

    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");

    // No 0/O or 1/I, so the code is easy to read out loud
    private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int CODE_LENGTH = 8;
    private static final int VALID_DAYS = 7;
    private static final int MAX_WRONG_ATTEMPTS = 5;

    private static final String GENERIC_ERROR =
            "The email or activation code is not correct, or the code has expired. "
                    + "Please check it or ask the mess admin for a new code.";

    private final SecureRandom random = new SecureRandom();
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public ActivationService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Puts a new code (stored only as a hash) on the user and returns the plain code.
    // The caller must save the user. The plain code is shown to the admin only once.
    public String issueCode(User user) {
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        user.setActivationCodeHash(passwordEncoder.encode(code.toString()));
        user.setActivationExpiresAt(LocalDateTime.now(IST).plusDays(VALID_DAYS));
        user.setFailedActivations(0);
        return code.toString();
    }

    public User activate(String email, String code, String newPassword) {
        User user = userRepository.findByEmail(email.trim().toLowerCase())
                .filter(u -> u.getRole() == Role.STUDENT && u.isActive())
                .orElseThrow(() -> bad(GENERIC_ERROR));

        boolean codeUsable = user.getActivationCodeHash() != null
                && user.getActivationExpiresAt() != null
                && LocalDateTime.now(IST).isBefore(user.getActivationExpiresAt())
                && user.getFailedActivations() < MAX_WRONG_ATTEMPTS;
        if (!codeUsable) {
            throw bad(GENERIC_ERROR);
        }

        if (!passwordEncoder.matches(code.trim().toUpperCase(), user.getActivationCodeHash())) {
            user.setFailedActivations(user.getFailedActivations() + 1);
            userRepository.save(user);
            throw bad(GENERIC_ERROR);
        }

        PasswordPolicy.check(newPassword);

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setPendingActivation(false);
        user.setActivationCodeHash(null);
        user.setActivationExpiresAt(null);
        user.setFailedActivations(0);
        return userRepository.save(user);
    }

    private static ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
