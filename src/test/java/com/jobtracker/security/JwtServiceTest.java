package com.jobtracker.security;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Base64;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    private static final String SECRET = key(1);
    private static final String OTHER_SECRET = key(2);

    private final JwtService service = new JwtService(SECRET, 60);

    private static String key(int fill) {
        byte[] bytes = new byte[32];
        Arrays.fill(bytes, (byte) fill);
        return Base64.getEncoder().encodeToString(bytes);
    }

    @Test
    void generatedToken_returnsTheSameUsername() {
        String token = service.generateToken("testUser");

        assertEquals(Optional.of("testUser"), service.extractUsername(token));
    }

    @Test
    void garbageToken_isRejected() {
        assertTrue(service.extractUsername("not-a-token").isEmpty());
    }

    @Test
    void emptyToken_isRejected() {
        assertTrue(service.extractUsername("").isEmpty());
    }

    @Test
    void tamperedSignature_isRejected() {
        String[] parts = service.generateToken("testUser").split("\\.");
        String signature = parts[2];
        char original = signature.charAt(5);
        String forgedSignature = signature.substring(0, 5)
                + (original == 'A' ? 'B' : 'A')
                + signature.substring(6);

        String forged = parts[0] + "." + parts[1] + "." + forgedSignature;

        assertTrue(service.extractUsername(forged).isEmpty());
    }

    @Test
    void expiredToken_isRejected() {
        JwtService alreadyExpired = new JwtService(SECRET, -1);

        String token = alreadyExpired.generateToken("testUser");

        assertTrue(alreadyExpired.extractUsername(token).isEmpty());
    }

    @Test
    void tokenSignedWithAnotherKey_isRejected() {
        String foreignToken = new JwtService(OTHER_SECRET, 60).generateToken("testUser");

        assertTrue(service.extractUsername(foreignToken).isEmpty());
    }
}