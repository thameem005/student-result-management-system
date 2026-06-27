package com.thameem.student.service;

import com.thameem.student.model.Student;
import java.util.List;

public interface StudentService {
    Student addStudent(Student student);
    Student getStudentById(int id);
    Student getStudentByRollNumber(String rollNumber);
    List<Student> getAllStudents();
    List<Student> getStudentsByDepartment(String department);
    List<Student> getStudentsBySemester(int semester);
    List<Student> searchStudentsByName(String name);
    boolean updateStudent(Student student);
    boolean deleteStudent(int id);
    int getTotalCount();
}
