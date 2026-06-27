package com.thameem.student.service;

import com.thameem.student.model.Result;
import com.thameem.student.model.StudentReport;
import java.util.List;

public interface ResultService {
    Result addResult(Result result);
    List<Result> getResultsByStudent(int studentId);
    List<Result> getResultsByStudentAndSemester(int studentId, int semester);
    StudentReport generateReport(int studentId);
    boolean updateResult(Result result);
    boolean deleteResult(int id);
}
