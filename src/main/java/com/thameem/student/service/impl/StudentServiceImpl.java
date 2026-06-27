package com.thameem.student.service.impl;

import com.thameem.student.dao.StudentDAO;
import com.thameem.student.dao.impl.StudentDAOImpl;
import com.thameem.student.exception.StudentNotFoundException;
import com.thameem.student.model.Student;
import com.thameem.student.service.StudentService;
import com.thameem.student.util.InputValidator;

import java.util.List;

/**
 * Business logic layer for Student operations.
 * Validates input, delegates to DAO, handles domain exceptions.
 * Demonstrates separation of business logic from data-access logic (OOP design).
 */
public class StudentServiceImpl implements StudentService {

    private final StudentDAO studentDAO;

    public StudentServiceImpl() {
        this.studentDAO = new StudentDAOImpl();
    }

    // Constructor injection for testability
    public StudentServiceImpl(StudentDAO studentDAO) {
        this.studentDAO = studentDAO;
    }

    @Override
    public Student addStudent(Student student) {
        // Validate before touching the DB
        InputValidator.validateName(student.getName());
        InputValidator.validateEmail(student.getEmail());
        InputValidator.validateRollNumber(student.getRollNumber());
        InputValidator.validateSemester(student.getSemester());
        InputValidator.validateNotEmpty(student.getDepartment(), "Department");

        // Check for duplicates at service layer for better error messages
        studentDAO.findByRollNumber(student.getRollNumber()).ifPresent(existing -> {
            throw new com.thameem.student.exception.ValidationException(
                    "Roll number already exists: " + student.getRollNumber());
        });
        studentDAO.findByEmail(student.getEmail()).ifPresent(existing -> {
            throw new com.thameem.student.exception.ValidationException(
                    "Email already registered: " + student.getEmail());
        });

        studentDAO.insert(student);
        return student;
    }

    @Override
    public Student getStudentById(int id) {
        InputValidator.validatePositiveId(id, "Student");
        return studentDAO.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
    }

    @Override
    public Student getStudentByRollNumber(String rollNumber) {
        InputValidator.validateRollNumber(rollNumber);
        return studentDAO.findByRollNumber(rollNumber)
                .orElseThrow(() -> new StudentNotFoundException("Student not found with roll: " + rollNumber));
    }

    @Override
    public List<Student> getAllStudents() {
        return studentDAO.findAll();
    }

    @Override
    public List<Student> getStudentsByDepartment(String department) {
        InputValidator.validateNotEmpty(department, "Department");
        return studentDAO.findByDepartment(department);
    }

    @Override
    public List<Student> getStudentsBySemester(int semester) {
        InputValidator.validateSemester(semester);
        return studentDAO.findBySemester(semester);
    }

    @Override
    public List<Student> searchStudentsByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new com.thameem.student.exception.ValidationException("Search name cannot be empty");
        }
        return studentDAO.searchByName(name.trim());
    }

    @Override
    public boolean updateStudent(Student student) {
        InputValidator.validatePositiveId(student.getId(), "Student");
        InputValidator.validateName(student.getName());
        InputValidator.validateEmail(student.getEmail());
        InputValidator.validateSemester(student.getSemester());

        // Ensure student exists before updating
        studentDAO.findById(student.getId())
                .orElseThrow(() -> new StudentNotFoundException(student.getId()));

        return studentDAO.update(student);
    }

    @Override
    public boolean deleteStudent(int id) {
        InputValidator.validatePositiveId(id, "Student");
        studentDAO.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
        return studentDAO.deleteById(id);
    }

    @Override
    public int getTotalCount() {
        return studentDAO.count();
    }
}
