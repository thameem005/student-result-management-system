package com.thameem.student.dao;

import com.thameem.student.model.Subject;
import java.util.List;
import java.util.Optional;

public interface SubjectDAO {
    int insert(Subject subject);
    Optional<Subject> findById(int id);
    Optional<Subject> findByCode(String code);
    List<Subject> findAll();
    List<Subject> findByDepartment(String department);
    List<Subject> findBySemester(int semester);
    boolean update(Subject subject);
    boolean deleteById(int id);
}
