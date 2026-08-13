package com.college.srms.util;

import java.util.regex.Pattern;

/**
 * Simple input validation helpers used by servlets.
 */
public final class ValidationUtil {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    private ValidationUtil() {
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        return !isBlank(email) && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidSemester(String semesterText) {
        if (isBlank(semesterText)) {
            return true;
        }
        try {
            int semester = Integer.parseInt(semesterText.trim());
            return semester >= 1 && semester <= 12;
        } catch (NumberFormatException ex) {
            return false;
        }
    }

    public static boolean isValidMarks(String marksText, int maxMarks) {
        if (isBlank(marksText)) {
            return false;
        }
        try {
            int marks = Integer.parseInt(marksText.trim());
            return marks >= 0 && marks <= maxMarks;
        } catch (NumberFormatException ex) {
            return false;
        }
    }
}
