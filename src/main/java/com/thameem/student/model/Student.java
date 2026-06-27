package com.thameem.student.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a Student — core domain entity.
 * Demonstrates encapsulation via private fields + public getters/setters.
 */
public class Student {

    private int id;
    private String name;
    private String email;
    private String rollNumber;
    private String department;
    private int semester;
    private LocalDate dateOfBirth;
    private List<Result> results;

    public Student() {
        this.results = new ArrayList<>();
    }

    public Student(String name, String email, String rollNumber, String department, int semester) {
        this.name        = name;
        this.email       = email;
        this.rollNumber  = rollNumber;
        this.department  = department;
        this.semester    = semester;
        this.results     = new ArrayList<>();
    }

    // ─── Derived / business logic ──────────────────────────

    /** Calculates overall GPA from all results */
    public double calculateGPA() {
        if (results == null || results.isEmpty()) return 0.0;
        return results.stream()
                .mapToDouble(Result::getGradePoint)
                .average()
                .orElse(0.0);
    }

    /** Returns true if student has passed all subjects */
    public boolean hasPassedAllSubjects() {
        if (results == null || results.isEmpty()) return false;
        return results.stream().allMatch(Result::isPassed);
    }

    // ─── Getters & Setters ────────────────────────────────

    public int getId()                  { return id; }
    public void setId(int id)          { this.id = id; }

    public String getName()             { return name; }
    public void setName(String name)   { this.name = name; }

    public String getEmail()            { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRollNumber()                   { return rollNumber; }
    public void setRollNumber(String rollNumber)   { this.rollNumber = rollNumber; }

    public String getDepartment()                   { return department; }
    public void setDepartment(String department)   { this.department = department; }

    public int getSemester()                { return semester; }
    public void setSemester(int semester)  { this.semester = semester; }

    public LocalDate getDateOfBirth()                       { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth)      { this.dateOfBirth = dateOfBirth; }

    public List<Result> getResults()                { return results; }
    public void setResults(List<Result> results)   { this.results = results; }

    @Override
    public String toString() {
        return String.format("Student{id=%d, name='%s', roll='%s', dept='%s', sem=%d}",
                id, name, rollNumber, department, semester);
    }
}
