package com.messmate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ActivationServiceTest {

    private static final String EMAIL = "new@college.edu";

    @Mock
    private UserRepository userRepository;

    private final PasswordEncoder encoder = new BCryptPasswordEncoder();
    private ActivationService service;

    @BeforeEach
    void setUp() {
        service = new ActivationService(userRepository, encoder);
    }

    private User invitedStudent() {
        User user = new User();
        user.setEmail(EMAIL);
        user.setRole(Role.STUDENT);
        user.setActive(true);
        user.setPendingActivation(true);
        user.setPassword("unusable");
        return user;
    }

    @Test
    void theRightCodeLetsTheStudentChooseAPassword() {
        User user = invitedStudent();
        String code = service.issueCode(user);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(call -> call.getArgument(0));

        User result = service.activate("  NEW@college.edu ", code, "Secret123");

        assertTrue(encoder.matches("Secret123", result.getPassword()));
        assertFalse(result.isPendingActivation());
        assertNull(result.getActivationCodeHash());
    }

    @Test
    void aWrongCodeIsRefusedAndCounted() {
        User user = invitedStudent();
        service.issueCode(user);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(call -> call.getArgument(0));

        assertThrows(ResponseStatusException.class,
                () -> service.activate(EMAIL, "WRONGCODE", "Secret123"));

        assertEquals(1, user.getFailedActivations());
    }

    @Test
    void theCodeIsLockedAfterFiveWrongTries() {
        User user = invitedStudent();
        String code = service.issueCode(user);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(call -> call.getArgument(0));

        for (int i = 0; i < 5; i++) {
            assertThrows(ResponseStatusException.class,
                    () -> service.activate(EMAIL, "WRONGCODE", "Secret123"));
        }

        // Even the correct code is refused now
        assertThrows(ResponseStatusException.class,
                () -> service.activate(EMAIL, code, "Secret123"));
    }

    @Test
    void anExpiredCodeIsRefused() {
        User user = invitedStudent();
        String code = service.issueCode(user);
        user.setActivationExpiresAt(LocalDateTime.now().minusDays(1));
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

        assertThrows(ResponseStatusException.class,
                () -> service.activate(EMAIL, code, "Secret123"));
    }

    @Test
    void anEmailThatWasNeverAddedIsRefused() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class,
                () -> service.activate(EMAIL, "ABCDEFGH", "Secret123"));
    }

    @Test
    void aWeakPasswordIsRefused() {
        User user = invitedStudent();
        String code = service.issueCode(user);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

        assertThrows(ResponseStatusException.class,
                () -> service.activate(EMAIL, code, "short"));
    }
}
