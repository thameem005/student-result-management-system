package com.thameem.student.dao;

import com.thameem.student.model.Student;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface for Student entity.
 * Separates data-access concerns from business logic — core OOP design principle.
 */
public interface StudentDAO {

    /** Insert a new student. Returns the generated ID. */
    int insert(Student student);

    /** Find by primary key */
    Optional<Student> findById(int id);

    /** Find by roll number — unique */
    Optional<Student> findByRollNumber(String rollNumber);

    /** Find by email — unique */
    Optional<Student> findByEmail(String email);

    /** All students */
    List<Student> findAll();

    /** All students in a specific department */
    List<Student> findByDepartment(String department);

    /** All students in a specific semester */
    List<Student> findBySemester(int semester);

    /** Search by partial name match */
    List<Student> searchByName(String name);

    /** Update student details */
    boolean update(Student student);

    /** Delete by primary key */
    boolean deleteById(int id);

    /** Count total students */
    int count();
}
