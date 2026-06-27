package com.thameem.student.model;

import java.util.List;

/**
 * Aggregated report for one student — used by the concurrent report generator.
 */
public class StudentReport {

    private Student student;
    private List<Result> results;
    private double gpa;
    private double totalPercentage;
    private boolean passedAll;
    private String overallGrade;
    private long generatedAtMs;  // timestamp for performance tracking

    public StudentReport() {}

    public StudentReport(Student student, List<Result> results) {
        this.student          = student;
        this.results          = results;
        this.gpa              = student.calculateGPA();
        this.totalPercentage  = results.stream().mapToDouble(Result::getPercentage).average().orElse(0.0);
        this.passedAll        = student.hasPassedAllSubjects();
        this.overallGrade     = computeOverallGrade();
        this.generatedAtMs    = System.currentTimeMillis();
    }

    private String computeOverallGrade() {
        if (gpa >= 9.0) return "O";
        if (gpa >= 8.0) return "A+";
        if (gpa >= 7.0) return "A";
        if (gpa >= 6.0) return "B+";
        if (gpa >= 5.0) return "B";
        if (gpa >= 4.0) return "C";
        return "F";
    }

    // ─── Getters & Setters ────────────────────────────────

    public Student getStudent()             { return student; }
    public void setStudent(Student s)      { this.student = s; }

    public List<Result> getResults()                { return results; }
    public void setResults(List<Result> r)         { this.results = r; }

    public double getGpa()                  { return gpa; }
    public void setGpa(double gpa)         { this.gpa = gpa; }

    public double getTotalPercentage()                          { return totalPercentage; }
    public void setTotalPercentage(double totalPercentage)     { this.totalPercentage = totalPercentage; }

    public boolean isPassedAll()                { return passedAll; }
    public void setPassedAll(boolean passedAll){ this.passedAll = passedAll; }

    public String getOverallGrade()                     { return overallGrade; }
    public void setOverallGrade(String overallGrade)   { this.overallGrade = overallGrade; }

    public long getGeneratedAtMs()                          { return generatedAtMs; }
    public void setGeneratedAtMs(long generatedAtMs)       { this.generatedAtMs = generatedAtMs; }
}
