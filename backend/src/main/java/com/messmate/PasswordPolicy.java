package com.messmate;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

// One place for the rule about what a good password is
public final class PasswordPolicy {

    private PasswordPolicy() { }

    // 8 to 72 characters (72 is the limit of BCrypt), with at least one letter and one number
    public static void check(String password) {
        boolean ok = password != null
                && password.length() >= 8
                && password.length() <= 72
                && password.chars().anyMatch(Character::isLetter)
                && password.chars().anyMatch(Character::isDigit);
        if (!ok) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "The password must be 8 to 72 characters and include a letter and a number.");
        }
    }
}
