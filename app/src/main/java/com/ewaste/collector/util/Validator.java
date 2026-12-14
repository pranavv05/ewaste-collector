package com.ewaste.collector.util;

import java.util.regex.Pattern;

/** Pure-Java input validation (no Android classes, so it is unit-testable on the JVM). */
public final class Validator {

    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    /** Indian mobile number: 10 digits starting with 6-9. */
    private static final Pattern PHONE = Pattern.compile("^[6-9][0-9]{9}$");

    public static final int MIN_PASSWORD_LENGTH = 6;
    public static final int MIN_ADDRESS_LENGTH = 10;
    public static final int MAX_QUANTITY = 100;

    private Validator() {
    }

    public static boolean isNotBlank(String s) {
        return s != null && !s.trim().isEmpty();
    }

    public static boolean isValidName(String name) {
        return name != null && name.trim().length() >= 2;
    }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && PHONE.matcher(phone.trim()).matches();
    }

    /** At least 6 characters containing at least one letter and one digit. */
    public static boolean isValidPassword(String password) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            return false;
        }
        boolean letter = false;
        boolean digit = false;
        for (char c : password.toCharArray()) {
            if (Character.isLetter(c)) {
                letter = true;
            } else if (Character.isDigit(c)) {
                digit = true;
            }
        }
        return letter && digit;
    }

    public static boolean isValidAddress(String address) {
        return address != null && address.trim().length() >= MIN_ADDRESS_LENGTH;
    }

    /** Parses a quantity; returns -1 when it is not an integer between 1 and 100. */
    public static int parseQuantity(String text) {
        if (text == null) {
            return -1;
        }
        try {
            int q = Integer.parseInt(text.trim());
            return (q >= 1 && q <= MAX_QUANTITY) ? q : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
