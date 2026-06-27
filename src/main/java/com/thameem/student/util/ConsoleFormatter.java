package com.thameem.student.util;

import com.thameem.student.model.Result;
import com.thameem.student.model.Student;
import com.thameem.student.model.StudentReport;

import java.util.List;

/**
 * Utility for formatted console output — tables, borders, result cards.
 */
public class ConsoleFormatter {

    private ConsoleFormatter() {}

    // ANSI color codes
    public static final String RESET  = "\u001B[0m";
    public static final String GREEN  = "\u001B[32m";
    public static final String RED    = "\u001B[31m";
    public static final String YELLOW = "\u001B[33m";
    public static final String CYAN   = "\u001B[36m";
    public static final String BOLD   = "\u001B[1m";

    public static void printHeader(String title) {
        int width = 60;
        String border = "═".repeat(width);
        System.out.println("\n" + CYAN + "╔" + border + "╗" + RESET);
        System.out.printf(CYAN + "║" + BOLD + " %-58s " + RESET + CYAN + "║%n" + RESET, title);
        System.out.println(CYAN + "╚" + border + "╝" + RESET);
    }

    public static void printSuccess(String message) {
        System.out.println(GREEN + "✔  " + message + RESET);
    }

    public static void printError(String message) {
        System.out.println(RED + "✘  " + message + RESET);
    }

    public static void printInfo(String message) {
        System.out.println(YELLOW + "ℹ  " + message + RESET);
    }

    public static void printDivider() {
        System.out.println("─".repeat(62));
    }

    public static void printStudentTable(List<Student> students) {
        if (students.isEmpty()) {
            printInfo("No students found.");
            return;
        }
        System.out.printf("%n%-5s %-20s %-15s %-12s %-6s%n",
                "ID", "Name", "Roll No", "Department", "Sem");
        printDivider();
        for (Student s : students) {
            System.out.printf("%-5d %-20s %-15s %-12s %-6d%n",
                    s.getId(), truncate(s.getName(), 18),
                    s.getRollNumber(), s.getDepartment(), s.getSemester());
        }
        System.out.println();
    }

    public static void printResultTable(List<Result> results) {
        if (results.isEmpty()) {
            printInfo("No results found.");
            return;
        }
        System.out.printf("%n%-6s %-22s %-10s %-8s %-6s %-6s%n",
                "Code", "Subject", "Marks", "Max", "Grade", "Status");
        printDivider();
        for (Result r : results) {
            String status = r.isPassed()
                    ? GREEN + "PASS" + RESET
                    : RED   + "FAIL" + RESET;
            System.out.printf("%-6s %-22s %-10d %-8d %-6s %s%n",
                    r.getSubjectCode(), truncate(r.getSubjectName(), 20),
                    r.getMarksObtained(), r.getMaxMarks(), r.getGrade(), status);
        }
        System.out.println();
    }

    public static void printStudentReport(StudentReport report) {
        Student s = report.getStudent();
        printHeader("STUDENT RESULT REPORT");
        System.out.printf("  Name       : %s%n", s.getName());
        System.out.printf("  Roll No    : %s%n", s.getRollNumber());
        System.out.printf("  Department : %s%n", s.getDepartment());
        System.out.printf("  Semester   : %d%n", s.getSemester());
        printDivider();
        printResultTable(report.getResults());
        printDivider();
        System.out.printf("  GPA              : %.2f / 10.0%n", report.getGpa());
        System.out.printf("  Overall %%        : %.1f%%%n", report.getTotalPercentage());
        System.out.printf("  Overall Grade    : %s%n", report.getOverallGrade());
        String verdict = report.isPassedAll()
                ? GREEN + "ALL SUBJECTS PASSED" + RESET
                : RED   + "FAILED IN ONE OR MORE SUBJECTS" + RESET;
        System.out.printf("  Result           : %s%n%n", verdict);
    }

    private static String truncate(String str, int max) {
        if (str == null) return "";
        return str.length() > max ? str.substring(0, max - 2) + ".." : str;
    }
}
