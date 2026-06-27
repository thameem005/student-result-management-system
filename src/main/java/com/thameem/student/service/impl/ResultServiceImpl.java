package com.thameem.student.service.impl;

import com.thameem.student.dao.ResultDAO;
import com.thameem.student.dao.impl.ResultDAOImpl;
import com.thameem.student.exception.StudentNotFoundException;
import com.thameem.student.model.Result;
import com.thameem.student.model.Student;
import com.thameem.student.model.StudentReport;
import com.thameem.student.service.ResultService;
import com.thameem.student.service.StudentService;
import com.thameem.student.util.InputValidator;

import java.util.List;

public class ResultServiceImpl implements ResultService {

    private final ResultDAO resultDAO;
    private final StudentService studentService;

    public ResultServiceImpl() {
        this.resultDAO      = new ResultDAOImpl();
        this.studentService = new StudentServiceImpl();
    }

    public ResultServiceImpl(ResultDAO resultDAO, StudentService studentService) {
        this.resultDAO      = resultDAO;
        this.studentService = studentService;
    }

    @Override
    public Result addResult(Result result) {
        InputValidator.validatePositiveId(result.getStudentId(), "Student");
        InputValidator.validatePositiveId(result.getSubjectId(), "Subject");
        InputValidator.validateMarks(result.getMarksObtained(), result.getMaxMarks());
        InputValidator.validateSemester(result.getSemester());

        // Ensure student exists
        studentService.getStudentById(result.getStudentId());

        resultDAO.insert(result);
        return result;
    }

    @Override
    public List<Result> getResultsByStudent(int studentId) {
        InputValidator.validatePositiveId(studentId, "Student");
        studentService.getStudentById(studentId); // throws if not found
        return resultDAO.findByStudentId(studentId);
    }

    @Override
    public List<Result> getResultsByStudentAndSemester(int studentId, int semester) {
        InputValidator.validatePositiveId(studentId, "Student");
        InputValidator.validateSemester(semester);
        return resultDAO.findByStudentIdAndSemester(studentId, semester);
    }

    @Override
    public StudentReport generateReport(int studentId) {
        Student student = studentService.getStudentById(studentId);
        List<Result> results = resultDAO.findByStudentId(studentId);
        student.setResults(results);
        return new StudentReport(student, results);
    }

    @Override
    public boolean updateResult(Result result) {
        InputValidator.validatePositiveId(result.getId(), "Result");
        InputValidator.validateMarks(result.getMarksObtained(), result.getMaxMarks());
        return resultDAO.update(result);
    }

    @Override
    public boolean deleteResult(int id) {
        InputValidator.validatePositiveId(id, "Result");
        return resultDAO.deleteById(id);
    }
}
