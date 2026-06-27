package com.thameem.student;

import com.thameem.student.exception.DatabaseException;
import com.thameem.student.exception.StudentNotFoundException;
import com.thameem.student.exception.ValidationException;
import com.thameem.student.model.Result;
import com.thameem.student.model.Student;
import com.thameem.student.model.StudentReport;
import com.thameem.student.report.ConcurrentReportGenerator;
import com.thameem.student.service.ResultService;
import com.thameem.student.service.StudentService;
import com.thameem.student.service.impl.ResultServiceImpl;
import com.thameem.student.service.impl.StudentServiceImpl;
import com.thameem.student.util.ConsoleFormatter;

import java.util.List;
import java.util.Scanner;

/**
 * Entry point — console-based menu interface.
 * Demonstrates the full system end-to-end.
 */
public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final StudentService studentService = new StudentServiceImpl();
    private static final ResultService  resultService  = new ResultServiceImpl();
    private static final ConcurrentReportGenerator reportGenerator =
            new ConcurrentReportGenerator(studentService, resultService);

    public static void main(String[] args) {
        ConsoleFormatter.printHeader("Student Result Management System");
        System.out.println("  Built with Java • JDBC • MySQL • Multithreading");
        System.out.println("  by Mohamed Thameem K\n");

        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readInt("Enter choice: ");
            System.out.println();
            try {
                switch (choice) {
                    case 1  -> handleStudentMenu();
                    case 2  -> handleResultMenu();
                    case 3  -> handleReportMenu();
                    case 0  -> { running = false; ConsoleFormatter.printInfo("Goodbye!"); }
                    default -> ConsoleFormatter.printError("Invalid choice. Please try again.");
                }
            } catch (ValidationException e) {
                ConsoleFormatter.printError("Validation Error: " + e.getMessage());
            } catch (StudentNotFoundException e) {
                ConsoleFormatter.printError("Not Found: " + e.getMessage());
            } catch (DatabaseException e) {
                ConsoleFormatter.printError("Database Error: " + e.getMessage());
            } catch (Exception e) {
                ConsoleFormatter.printError("Unexpected error: " + e.getMessage());
            }
        }
        scanner.close();
    }

    // ─── Menus ────────────────────────────────────────────

    private static void printMainMenu() {
        System.out.println(ConsoleFormatter.BOLD + "\n╔══ MAIN MENU ══════════════╗" + ConsoleFormatter.RESET);
        System.out.println("  1. Student Management");
        System.out.println("  2. Result Management");
        System.out.println("  3. Reports");
        System.out.println("  0. Exit");
        System.out.println(ConsoleFormatter.BOLD + "╚═══════════════════════════╝" + ConsoleFormatter.RESET);
    }

    // ─── STUDENT MENU ─────────────────────────────────────

    private static void handleStudentMenu() {
        ConsoleFormatter.printHeader("STUDENT MANAGEMENT");
        System.out.println("  1. Add Student");
        System.out.println("  2. View All Students");
        System.out.println("  3. Find Student by ID");
        System.out.println("  4. Find by Roll Number");
        System.out.println("  5. Search by Name");
        System.out.println("  6. Filter by Department");
        System.out.println("  7. Filter by Semester");
        System.out.println("  8. Update Student");
        System.out.println("  9. Delete Student");
        System.out.println("  0. Back");
        int choice = readInt("Choice: ");

        switch (choice) {
            case 1 -> addStudent();
            case 2 -> {
                List<Student> all = studentService.getAllStudents();
                ConsoleFormatter.printInfo("Total students: " + all.size());
                ConsoleFormatter.printStudentTable(all);
            }
            case 3 -> {
                int id = readInt("Enter student ID: ");
                Student s = studentService.getStudentById(id);
                ConsoleFormatter.printStudentTable(List.of(s));
            }
            case 4 -> {
                String roll = readString("Enter roll number: ");
                Student s = studentService.getStudentByRollNumber(roll);
                ConsoleFormatter.printStudentTable(List.of(s));
            }
            case 5 -> {
                String name = readString("Enter name to search: ");
                ConsoleFormatter.printStudentTable(studentService.searchStudentsByName(name));
            }
            case 6 -> {
                String dept = readString("Enter department: ");
                ConsoleFormatter.printStudentTable(studentService.getStudentsByDepartment(dept));
            }
            case 7 -> {
                int sem = readInt("Enter semester (1-8): ");
                ConsoleFormatter.printStudentTable(studentService.getStudentsBySemester(sem));
            }
            case 8 -> updateStudent();
            case 9 -> {
                int id = readInt("Enter student ID to delete: ");
                String confirm = readString("Are you sure? (yes/no): ");
                if ("yes".equalsIgnoreCase(confirm)) {
                    studentService.deleteStudent(id);
                    ConsoleFormatter.printSuccess("Student deleted.");
                } else {
                    ConsoleFormatter.printInfo("Delete cancelled.");
                }
            }
            case 0 -> {}
            default -> ConsoleFormatter.printError("Invalid choice.");
        }
    }

    private static void addStudent() {
        ConsoleFormatter.printHeader("ADD STUDENT");
        Student s = new Student();
        s.setName(readString("Name: "));
        s.setEmail(readString("Email: "));
        s.setRollNumber(readString("Roll Number: "));
        s.setDepartment(readString("Department (e.g. CSE, ECE): "));
        s.setSemester(readInt("Semester (1-8): "));
        studentService.addStudent(s);
        ConsoleFormatter.printSuccess("Student added! ID: " + s.getId());
    }

    private static void updateStudent() {
        int id = readInt("Enter student ID to update: ");
        Student existing = studentService.getStudentById(id);
        System.out.println("Current: " + existing);
        System.out.println("(Press Enter to keep current value)");

        String name = readString("New name [" + existing.getName() + "]: ");
        if (!name.isBlank()) existing.setName(name);

        String email = readString("New email [" + existing.getEmail() + "]: ");
        if (!email.isBlank()) existing.setEmail(email);

        String dept = readString("New department [" + existing.getDepartment() + "]: ");
        if (!dept.isBlank()) existing.setDepartment(dept);

        String semStr = readString("New semester [" + existing.getSemester() + "]: ");
        if (!semStr.isBlank()) existing.setSemester(Integer.parseInt(semStr));

        studentService.updateStudent(existing);
        ConsoleFormatter.printSuccess("Student updated.");
    }

    // ─── RESULT MENU ──────────────────────────────────────

    private static void handleResultMenu() {
        ConsoleFormatter.printHeader("RESULT MANAGEMENT");
        System.out.println("  1. Add Result");
        System.out.println("  2. View Results by Student");
        System.out.println("  3. View Results by Student + Semester");
        System.out.println("  4. Update Result");
        System.out.println("  5. Delete Result");
        System.out.println("  0. Back");
        int choice = readInt("Choice: ");

        switch (choice) {
            case 1 -> addResult();
            case 2 -> {
                int id = readInt("Student ID: ");
                List<Result> results = resultService.getResultsByStudent(id);
                ConsoleFormatter.printResultTable(results);
            }
            case 3 -> {
                int id = readInt("Student ID: ");
                int sem = readInt("Semester: ");
                ConsoleFormatter.printResultTable(resultService.getResultsByStudentAndSemester(id, sem));
            }
            case 4 -> {
                int id = readInt("Result ID to update: ");
                int marks = readInt("New marks obtained: ");
                int max   = readInt("Max marks: ");
                Result r = new Result();
                r.setId(id); r.setMarksObtained(marks); r.setMaxMarks(max);
                resultService.updateResult(r);
                ConsoleFormatter.printSuccess("Result updated.");
            }
            case 5 -> {
                int id = readInt("Result ID to delete: ");
                resultService.deleteResult(id);
                ConsoleFormatter.printSuccess("Result deleted.");
            }
            case 0 -> {}
            default -> ConsoleFormatter.printError("Invalid choice.");
        }
    }

    private static void addResult() {
        ConsoleFormatter.printHeader("ADD RESULT");
        Result r = new Result();
        r.setStudentId(readInt("Student ID: "));
        r.setSubjectId(readInt("Subject ID: "));
        r.setMarksObtained(readInt("Marks Obtained: "));
        r.setMaxMarks(readInt("Max Marks: "));
        r.setSemester(readInt("Semester: "));
        r.setExamType(readString("Exam Type (INTERNAL/EXTERNAL/FINAL): "));
        resultService.addResult(r);
        ConsoleFormatter.printSuccess("Result added! ID: " + r.getId());
    }

    // ─── REPORT MENU ──────────────────────────────────────

    private static void handleReportMenu() {
        ConsoleFormatter.printHeader("REPORTS");
        System.out.println("  1. Generate Report for One Student");
        System.out.println("  2. Generate Bulk Report for ALL Students (Concurrent)");
        System.out.println("  0. Back");
        int choice = readInt("Choice: ");

        switch (choice) {
            case 1 -> {
                int id = readInt("Student ID: ");
                StudentReport report = resultService.generateReport(id);
                ConsoleFormatter.printStudentReport(report);
            }
            case 2 -> {
                ConsoleFormatter.printInfo("Starting concurrent report generation...");
                List<StudentReport> reports = reportGenerator.generateAllReports();
                reportGenerator.printBulkSummary(reports);
            }
            case 0 -> {}
            default -> ConsoleFormatter.printError("Invalid choice.");
        }
    }

    // ─── Input helpers ────────────────────────────────────

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                if (line.isEmpty()) return 0;
                ConsoleFormatter.printError("Please enter a valid number.");
            }
        }
    }

    private static String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}
