package com.college.srms.util;

import com.college.srms.model.Result;

import java.util.List;

/**
 * Calculates total marks, percentage, grade and pass/fail status.
 */
public final class GradeCalculator {

    private GradeCalculator() {
    }

    public static int calculateTotalMarks(List<Result> results) {
        int total = 0;
        for (Result result : results) {
            total += result.getMarks();
        }
        return total;
    }

    public static int calculateMaxTotal(List<Result> results) {
        int maxTotal = 0;
        for (Result result : results) {
            maxTotal += result.getMaxMarks();
        }
        return maxTotal;
    }

    public static double calculatePercentage(int totalMarks, int maxTotal) {
        if (maxTotal <= 0) {
            return 0.0;
        }
        return (totalMarks * 100.0) / maxTotal;
    }

    public static String calculateGrade(double percentage) {
        if (percentage >= 90) {
            return "A+";
        }
        if (percentage >= 80) {
            return "A";
        }
        if (percentage >= 70) {
            return "B";
        }
        if (percentage >= 60) {
            return "C";
        }
        if (percentage >= 50) {
            return "D";
        }
        if (percentage >= 40) {
            return "E";
        }
        return "F";
    }

    public static String determinePassFail(List<Result> results) {
        if (results == null || results.isEmpty()) {
            return "N/A";
        }
        for (Result result : results) {
            if (result.getMarks() < 40) {
                return "FAIL";
            }
        }
        return "PASS";
    }
}
