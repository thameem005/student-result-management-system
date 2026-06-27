package com.thameem.student.dao.impl;

import com.thameem.student.config.DatabaseConfig;
import com.thameem.student.dao.ResultDAO;
import com.thameem.student.exception.DatabaseException;
import com.thameem.student.model.Result;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ResultDAOImpl implements ResultDAO {

    private final DatabaseConfig db = DatabaseConfig.getInstance();

    @Override
    public int insert(Result result) {
        String sql = "INSERT INTO results (student_id, subject_id, marks_obtained, max_marks, semester, exam_type) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, result.getStudentId());
            ps.setInt(2, result.getSubjectId());
            ps.setInt(3, result.getMarksObtained());
            ps.setInt(4, result.getMaxMarks());
            ps.setInt(5, result.getSemester());
            ps.setString(6, result.getExamType());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    result.setId(id);
                    return id;
                }
            }
            throw new DatabaseException("Insert result failed — no generated key");
        } catch (SQLException e) {
            throw new DatabaseException("Failed to insert result", e);
        }
    }

    @Override
    public Optional<Result> findById(int id) {
        String sql = "SELECT r.*, s.name AS subject_name, s.code AS subject_code " +
                     "FROM results r JOIN subjects s ON r.subject_id = s.id WHERE r.id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find result by id", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Result> findByStudentId(int studentId) {
        String sql = "SELECT r.*, s.name AS subject_name, s.code AS subject_code " +
                     "FROM results r JOIN subjects s ON r.subject_id = s.id " +
                     "WHERE r.student_id = ? ORDER BY r.semester, s.name";
        return queryList(sql, ps -> ps.setInt(1, studentId));
    }

    @Override
    public List<Result> findByStudentIdAndSemester(int studentId, int semester) {
        String sql = "SELECT r.*, s.name AS subject_name, s.code AS subject_code " +
                     "FROM results r JOIN subjects s ON r.subject_id = s.id " +
                     "WHERE r.student_id = ? AND r.semester = ? ORDER BY s.name";
        return queryList(sql, ps -> {
            ps.setInt(1, studentId);
            ps.setInt(2, semester);
        });
    }

    @Override
    public List<Result> findBySubjectId(int subjectId) {
        String sql = "SELECT r.*, s.name AS subject_name, s.code AS subject_code " +
                     "FROM results r JOIN subjects s ON r.subject_id = s.id " +
                     "WHERE r.subject_id = ? ORDER BY r.marks_obtained DESC";
        return queryList(sql, ps -> ps.setInt(1, subjectId));
    }

    @Override
    public List<Result> findTopPerformers(int subjectId, int limit) {
        String sql = "SELECT r.*, s.name AS subject_name, s.code AS subject_code " +
                     "FROM results r JOIN subjects s ON r.subject_id = s.id " +
                     "WHERE r.subject_id = ? ORDER BY r.marks_obtained DESC LIMIT ?";
        return queryList(sql, ps -> {
            ps.setInt(1, subjectId);
            ps.setInt(2, limit);
        });
    }

    @Override
    public boolean update(Result result) {
        String sql = "UPDATE results SET marks_obtained=?, max_marks=?, exam_type=? WHERE id=?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, result.getMarksObtained());
            ps.setInt(2, result.getMaxMarks());
            ps.setString(3, result.getExamType());
            ps.setInt(4, result.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update result", e);
        }
    }

    @Override
    public boolean deleteById(int id) {
        String sql = "DELETE FROM results WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete result", e);
        }
    }

    @Override
    public boolean deleteByStudentId(int studentId) {
        String sql = "DELETE FROM results WHERE student_id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete results for student", e);
        }
    }

    // ─── Helpers ─────────────────────────────────────────

    @FunctionalInterface
    interface PreparedStatementSetter {
        void set(PreparedStatement ps) throws SQLException;
    }

    private List<Result> queryList(String sql, PreparedStatementSetter setter) {
        List<Result> results = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setter.set(ps);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) results.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to query results", e);
        }
        return results;
    }

    private Result mapRow(ResultSet rs) throws SQLException {
        Result r = new Result();
        r.setId(rs.getInt("id"));
        r.setStudentId(rs.getInt("student_id"));
        r.setSubjectId(rs.getInt("subject_id"));
        r.setSubjectName(rs.getString("subject_name"));
        r.setSubjectCode(rs.getString("subject_code"));
        r.setMarksObtained(rs.getInt("marks_obtained"));
        r.setMaxMarks(rs.getInt("max_marks"));
        r.setSemester(rs.getInt("semester"));
        r.setExamType(rs.getString("exam_type"));
        return r;
    }
}
