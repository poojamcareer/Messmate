package com.messmate;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PasswordPolicyTest {

    @Test
    void acceptsAPasswordWithLettersAndNumbers() {
        assertDoesNotThrow(() -> PasswordPolicy.check("Mess1234"));
    }

    @Test
    void rejectsAPasswordThatIsTooShort() {
        assertThrows(ResponseStatusException.class, () -> PasswordPolicy.check("a1b2c3"));
    }

    @Test
    void rejectsAPasswordWithoutANumber() {
        assertThrows(ResponseStatusException.class, () -> PasswordPolicy.check("onlyletters"));
    }

    @Test
    void rejectsAPasswordWithoutALetter() {
        assertThrows(ResponseStatusException.class, () -> PasswordPolicy.check("12345678"));
    }

    @Test
    void rejectsAMissingPassword() {
        assertThrows(ResponseStatusException.class, () -> PasswordPolicy.check(null));
    }

    @Test
    void rejectsAPasswordLongerThanBcryptAllows() {
        String tooLong = "a1" + "x".repeat(80);
        assertThrows(ResponseStatusException.class, () -> PasswordPolicy.check(tooLong));
    }
}
