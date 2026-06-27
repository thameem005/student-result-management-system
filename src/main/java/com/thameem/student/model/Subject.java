package com.thameem.student.model;

/**
 * Represents a Subject — demonstrates OOP encapsulation.
 */
public class Subject {

    private int id;
    private String code;
    private String name;
    private String department;
    private int credits;
    private int semester;

    public Subject() {}

    public Subject(String code, String name, String department, int credits, int semester) {
        this.code       = code;
        this.name       = name;
        this.department = department;
        this.credits    = credits;
        this.semester   = semester;
    }

    // ─── Getters & Setters ────────────────────────────────

    public int getId()                  { return id; }
    public void setId(int id)          { this.id = id; }

    public String getCode()             { return code; }
    public void setCode(String code)   { this.code = code; }

    public String getName()             { return name; }
    public void setName(String name)   { this.name = name; }

    public String getDepartment()                   { return department; }
    public void setDepartment(String department)   { this.department = department; }

    public int getCredits()                 { return credits; }
    public void setCredits(int credits)    { this.credits = credits; }

    public int getSemester()                { return semester; }
    public void setSemester(int semester)  { this.semester = semester; }

    @Override
    public String toString() {
        return String.format("Subject{code='%s', name='%s', credits=%d}", code, name, credits);
    }
}
