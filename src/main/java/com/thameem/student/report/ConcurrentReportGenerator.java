package com.thameem.student.report;

import com.thameem.student.model.Student;
import com.thameem.student.model.StudentReport;
import com.thameem.student.service.ResultService;
import com.thameem.student.service.StudentService;
import com.thameem.student.util.ConsoleFormatter;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Concurrent bulk report generator using Java's ExecutorService.
 *
 * DESIGN:
 *   - A fixed thread pool (size = CPU cores) processes student records in parallel.
 *   - Each student's report generation is submitted as a Callable<StudentReport>.
 *   - All futures are collected, then results are harvested safely.
 *   - AtomicInteger tracks progress without race conditions.
 *
 * WHY THIS MATTERS:
 *   Sequential generation for N students takes O(N * avg_query_time).
 *   Concurrent generation reduces wall-clock time to ~O(avg_query_time) for I/O-bound DB calls,
 *   bounded by thread pool size.
 */
public class ConcurrentReportGenerator {

    private final StudentService studentService;
    private final ResultService  resultService;
    private final int            threadPoolSize;

    public ConcurrentReportGenerator(StudentService studentService, ResultService resultService) {
        this.studentService = studentService;
        this.resultService  = resultService;
        // Use available processors — optimal for I/O-bound tasks can be higher, but this shows the concept
        this.threadPoolSize = Math.max(2, Runtime.getRuntime().availableProcessors());
    }

    /**
     * Generates reports for ALL students concurrently.
     * @return list of StudentReport objects (order may differ from input)
     */
    public List<StudentReport> generateAllReports() {
        List<Student> students = studentService.getAllStudents();
        return generateReports(students);
    }

    /**
     * Generates reports for a specific list of students concurrently.
     */
    public List<StudentReport> generateReports(List<Student> students) {
        if (students.isEmpty()) {
            ConsoleFormatter.printInfo("No students to generate reports for.");
            return new ArrayList<>();
        }

        ConsoleFormatter.printInfo(String.format(
                "Generating %d reports using %d threads...", students.size(), threadPoolSize));

        long startTime = System.currentTimeMillis();

        // Thread-safe counter for progress tracking
        AtomicInteger completed = new AtomicInteger(0);
        int total = students.size();

        ExecutorService executor = Executors.newFixedThreadPool(threadPoolSize);
        List<Future<StudentReport>> futures = new ArrayList<>();

        // Submit one Callable per student
        for (Student student : students) {
            Callable<StudentReport> task = () -> {
                try {
                    StudentReport report = resultService.generateReport(student.getId());
                    int done = completed.incrementAndGet();
                    // Thread-safe progress print
                    System.out.printf("\r  Progress: %d / %d reports done...   ", done, total);
                    return report;
                } catch (Exception e) {
                    // Don't let one failing student crash the whole batch
                    System.err.println("Failed to generate report for student id=" + student.getId() + ": " + e.getMessage());
                    return null;
                }
            };
            futures.add(executor.submit(task));
        }

        // Collect results
        List<StudentReport> reports = new ArrayList<>();
        for (Future<StudentReport> future : futures) {
            try {
                StudentReport report = future.get(30, TimeUnit.SECONDS); // timeout per task
                if (report != null) reports.add(report);
            } catch (TimeoutException e) {
                System.err.println("Report generation timed out for a student.");
                future.cancel(true);
            } catch (ExecutionException | InterruptedException e) {
                System.err.println("Report generation error: " + e.getMessage());
            }
        }

        // Always shut down the pool
        executor.shutdown();
        try {
            if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }

        long elapsed = System.currentTimeMillis() - startTime;
        System.out.println(); // newline after progress
        ConsoleFormatter.printSuccess(String.format(
                "Generated %d reports in %d ms using %d threads.", reports.size(), elapsed, threadPoolSize));

        return reports;
    }

    /**
     * Prints a summary table of bulk reports to console.
     */
    public void printBulkSummary(List<StudentReport> reports) {
        if (reports.isEmpty()) {
            ConsoleFormatter.printInfo("No reports to display.");
            return;
        }
        ConsoleFormatter.printHeader("BULK REPORT SUMMARY");
        System.out.printf("%-5s %-20s %-12s %-8s %-6s %-8s%n",
                "ID", "Name", "Roll No", "GPA", "Grade", "Result");
        ConsoleFormatter.printDivider();
        for (StudentReport r : reports) {
            Student s = r.getStudent();
            String result = r.isPassedAll()
                    ? ConsoleFormatter.GREEN + "PASS" + ConsoleFormatter.RESET
                    : ConsoleFormatter.RED   + "FAIL" + ConsoleFormatter.RESET;
            System.out.printf("%-5d %-20s %-12s %-8.2f %-6s %s%n",
                    s.getId(),
                    truncate(s.getName(), 18),
                    s.getRollNumber(),
                    r.getGpa(),
                    r.getOverallGrade(),
                    result);
        }
        System.out.println();

        // Stats
        long passed = reports.stream().filter(StudentReport::isPassedAll).count();
        double avgGpa = reports.stream().mapToDouble(StudentReport::getGpa).average().orElse(0.0);
        System.out.printf("  Total Students : %d%n", reports.size());
        System.out.printf("  Passed All     : %d%n", passed);
        System.out.printf("  Failed         : %d%n", reports.size() - passed);
        System.out.printf("  Average GPA    : %.2f%n%n", avgGpa);
    }

    private String truncate(String s, int max) {
        return s != null && s.length() > max ? s.substring(0, max - 2) + ".." : s;
    }
}
