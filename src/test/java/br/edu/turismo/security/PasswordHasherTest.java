package br.edu.turismo.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordHasherTest {
    @Test
    void hashesPasswordsAndVerifiesOnlyTheMatchingPassword() {
        PasswordHasher hasher = new PasswordHasher();

        String hash = hasher.hash("senha segura 123");

        assertTrue(hasher.isHashed(hash));
        assertTrue(hasher.verify("senha segura 123", hash));
        assertFalse(hasher.verify("outra senha", hash));
        assertNotEquals(hash, hasher.hash("senha segura 123"));
    }
}
