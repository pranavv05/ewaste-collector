package com.ewaste.collector;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.ewaste.collector.util.Validator;

import org.junit.Test;

public class ValidatorTest {

    @Test
    public void ut01_validEmailAccepted() {
        assertTrue(Validator.isValidEmail("pranav@example.com"));
        assertTrue(Validator.isValidEmail("  a.b+c@mail.co.in "));
    }

    @Test
    public void ut02_invalidEmailRejected() {
        assertFalse(Validator.isValidEmail("plainaddress"));
        assertFalse(Validator.isValidEmail("a@b"));
        assertFalse(Validator.isValidEmail("@example.com"));
        assertFalse(Validator.isValidEmail(""));
        assertFalse(Validator.isValidEmail(null));
    }

    @Test
    public void ut03_validPhoneAccepted() {
        assertTrue(Validator.isValidPhone("9876543210"));
        assertTrue(Validator.isValidPhone("6000000000"));
    }

    @Test
    public void ut04_invalidPhoneRejected() {
        assertFalse(Validator.isValidPhone("1234567890"));   // starts with 1
        assertFalse(Validator.isValidPhone("98765"));        // too short
        assertFalse(Validator.isValidPhone("98765432101"));  // too long
        assertFalse(Validator.isValidPhone("98765abcde"));
        assertFalse(Validator.isValidPhone(null));
    }

    @Test
    public void ut05_passwordRules() {
        assertTrue(Validator.isValidPassword("abc123"));
        assertFalse(Validator.isValidPassword("abc12"));     // too short
        assertFalse(Validator.isValidPassword("abcdefgh"));  // no digit
        assertFalse(Validator.isValidPassword("12345678"));  // no letter
        assertFalse(Validator.isValidPassword(null));
    }

    @Test
    public void ut06_quantityParsing() {
        assertEquals(1, Validator.parseQuantity("1"));
        assertEquals(100, Validator.parseQuantity(" 100 "));
        assertEquals(-1, Validator.parseQuantity("0"));
        assertEquals(-1, Validator.parseQuantity("101"));
        assertEquals(-1, Validator.parseQuantity("-5"));
        assertEquals(-1, Validator.parseQuantity("abc"));
        assertEquals(-1, Validator.parseQuantity(""));
        assertEquals(-1, Validator.parseQuantity(null));
    }

    @Test
    public void ut07_nameAndAddressRules() {
        assertTrue(Validator.isValidName("Al"));
        assertFalse(Validator.isValidName("A"));
        assertFalse(Validator.isValidName("   "));
        assertTrue(Validator.isValidAddress("12, MG Road, Bengaluru"));
        assertFalse(Validator.isValidAddress("MG Road"));
        assertFalse(Validator.isValidAddress(null));
    }
}
