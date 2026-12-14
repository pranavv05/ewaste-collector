package com.ewaste.collector;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import com.ewaste.collector.util.PasswordHasher;

import org.junit.Test;

public class PasswordHasherTest {

    @Test
    public void ut08_hashIsDeterministicForSameSalt() {
        String salt = "00ff00ff";
        assertEquals(PasswordHasher.hash("secret1", salt), PasswordHasher.hash("secret1", salt));
    }

    @Test
    public void ut09_hashIsNotPlainTextAnd64HexChars() {
        String h = PasswordHasher.hash("secret1", "abcd");
        assertNotEquals("secret1", h);
        assertEquals(64, h.length());
        assertTrue(h.matches("[0-9a-f]{64}"));
    }

    @Test
    public void ut10_differentSaltGivesDifferentHash() {
        assertNotEquals(PasswordHasher.hash("secret1", "salt-a"),
                PasswordHasher.hash("secret1", "salt-b"));
    }

    @Test
    public void ut11_verifyAcceptsCorrectAndRejectsWrongPassword() {
        String salt = PasswordHasher.generateSalt();
        String h = PasswordHasher.hash("secret1", salt);
        assertTrue(PasswordHasher.verify("secret1", salt, h));
        assertFalse(PasswordHasher.verify("Secret1", salt, h));
        assertFalse(PasswordHasher.verify(null, salt, h));
    }

    @Test
    public void ut12_generatedSaltsAreUniqueAnd32Hex() {
        String a = PasswordHasher.generateSalt();
        String b = PasswordHasher.generateSalt();
        assertEquals(32, a.length());
        assertNotEquals(a, b);
    }
}
