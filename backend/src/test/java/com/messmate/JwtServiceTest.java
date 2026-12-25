package com.messmate;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class JwtServiceTest {

    private static final String SECRET = "test-secret-key-that-is-at-least-32-bytes-long-123456";

    private User student() {
        User user = new User();
        user.setEmail("anitha@college.edu");
        user.setRole(Role.STUDENT);
        return user;
    }

    @Test
    void aTokenCarriesTheEmailAndTheRole() {
        JwtService service = new JwtService(SECRET, 8);

        Claims claims = service.parseClaims(service.generateToken(student()));

        assertNotNull(claims);
        assertEquals("anitha@college.edu", claims.getSubject());
        assertEquals("STUDENT", claims.get("role", String.class));
    }

    @Test
    void aTokenMadeWithAnotherSecretIsRejected() {
        JwtService other = new JwtService("a-completely-different-secret-key-with-32-plus-bytes", 8);
        String token = other.generateToken(student());

        assertNull(new JwtService(SECRET, 8).parseClaims(token));
    }

    @Test
    void aTokenThatWasChangedIsRejected() {
        JwtService service = new JwtService(SECRET, 8);
        String token = service.generateToken(student());

        int middle = token.length() / 2;
        char replacement = token.charAt(middle) == 'a' ? 'b' : 'a';
        String changed = token.substring(0, middle) + replacement + token.substring(middle + 1);

        assertNull(service.parseClaims(changed));
    }

    @Test
    void anExpiredTokenIsRejected() {
        JwtService service = new JwtService(SECRET, -1); // already expired one hour ago

        assertNull(service.parseClaims(service.generateToken(student())));
    }

    @Test
    void textThatIsNotATokenIsRejected() {
        assertNull(new JwtService(SECRET, 8).parseClaims("not-a-token"));
    }
}
