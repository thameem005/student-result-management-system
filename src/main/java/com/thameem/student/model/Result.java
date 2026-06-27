package com.thameem.student.model;

/**
 * Represents a student's result for one subject.
 * Demonstrates polymorphism via grading strategy and encapsulation.
 */
public class Result {

    private int id;
    private int studentId;
    private int subjectId;
    private String subjectName;   // denormalized for display
    private String subjectCode;
    private int marksObtained;
    private int maxMarks;
    private int semester;
    private String examType;      // INTERNAL / EXTERNAL / FINAL

    public Result() {}

    public Result(int studentId, int subjectId, int marksObtained, int maxMarks, int semester, String examType) {
        this.studentId     = studentId;
        this.subjectId     = subjectId;
        this.marksObtained = marksObtained;
        this.maxMarks      = maxMarks;
        this.semester      = semester;
        this.examType      = examType;
    }

    // ─── Business logic ───────────────────────────────────

    public double getPercentage() {
        if (maxMarks == 0) return 0.0;
        return (marksObtained * 100.0) / maxMarks;
    }

    public String getGrade() {
        double pct = getPercentage();
        if (pct >= 90) return "O";   // Outstanding
        if (pct >= 80) return "A+";
        if (pct >= 70) return "A";
        if (pct >= 60) return "B+";
        if (pct >= 50) return "B";
        if (pct >= 40) return "C";
        return "F";
    }

    public double getGradePoint() {
        double pct = getPercentage();
        if (pct >= 90) return 10.0;
        if (pct >= 80) return 9.0;
        if (pct >= 70) return 8.0;
        if (pct >= 60) return 7.0;
        if (pct >= 50) return 6.0;
        if (pct >= 40) return 5.0;
        return 0.0;
    }

    public boolean isPassed() {
        return getPercentage() >= 40.0;
    }

    public String getStatus() {
        return isPassed() ? "PASS" : "FAIL";
    }

    // ─── Getters & Setters ────────────────────────────────

    public int getId()                         { return id; }
    public void setId(int id)                 { this.id = id; }

    public int getStudentId()                  { return studentId; }
    public void setStudentId(int studentId)   { this.studentId = studentId; }

    public int getSubjectId()                  { return subjectId; }
    public void setSubjectId(int subjectId)   { this.subjectId = subjectId; }

    public String getSubjectName()                      { return subjectName; }
    public void setSubjectName(String subjectName)     { this.subjectName = subjectName; }

    public String getSubjectCode()                      { return subjectCode; }
    public void setSubjectCode(String subjectCode)     { this.subjectCode = subjectCode; }

    public int getMarksObtained()                       { return marksObtained; }
    public void setMarksObtained(int marksObtained)   { this.marksObtained = marksObtained; }

    public int getMaxMarks()                    { return maxMarks; }
    public void setMaxMarks(int maxMarks)      { this.maxMarks = maxMarks; }

    public int getSemester()                    { return semester; }
    public void setSemester(int semester)      { this.semester = semester; }

    public String getExamType()                     { return examType; }
    public void setExamType(String examType)       { this.examType = examType; }

    @Override
    public String toString() {
        return String.format("Result{subject='%s', marks=%d/%d, grade=%s, status=%s}",
                subjectName, marksObtained, maxMarks, getGrade(), getStatus());
    }
}
