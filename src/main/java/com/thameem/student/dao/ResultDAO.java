package com.thameem.student.dao;

import com.thameem.student.model.Result;
import java.util.List;
import java.util.Optional;

/**
 * DAO interface for Result entity.
 */
public interface ResultDAO {

    int insert(Result result);

    Optional<Result> findById(int id);

    /** All results for one student */
    List<Result> findByStudentId(int studentId);

    /** All results for one student in a specific semester */
    List<Result> findByStudentIdAndSemester(int studentId, int semester);

    /** All results for one subject across all students */
    List<Result> findBySubjectId(int subjectId);

    /** Top N students by marks in a subject */
    List<Result> findTopPerformers(int subjectId, int limit);

    boolean update(Result result);

    boolean deleteById(int id);

    boolean deleteByStudentId(int studentId);
}
