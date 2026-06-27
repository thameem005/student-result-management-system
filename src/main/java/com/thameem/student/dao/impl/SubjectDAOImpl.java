package com.thameem.student.dao.impl;

import com.thameem.student.config.DatabaseConfig;
import com.thameem.student.dao.SubjectDAO;
import com.thameem.student.exception.DatabaseException;
import com.thameem.student.model.Subject;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SubjectDAOImpl implements SubjectDAO {

    private final DatabaseConfig db = DatabaseConfig.getInstance();

    @Override
    public int insert(Subject subject) {
        String sql = "INSERT INTO subjects (code, name, department, credits, semester) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, subject.getCode());
            ps.setString(2, subject.getName());
            ps.setString(3, subject.getDepartment());
            ps.setInt(4, subject.getCredits());
            ps.setInt(5, subject.getSemester());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) { int id = keys.getInt(1); subject.setId(id); return id; }
            }
            throw new DatabaseException("Insert subject failed");
        } catch (SQLException e) {
            throw new DatabaseException("Failed to insert subject", e);
        }
    }

    @Override
    public Optional<Subject> findById(int id) {
        return query("SELECT * FROM subjects WHERE id = ?", ps -> ps.setInt(1, id));
    }

    @Override
    public Optional<Subject> findByCode(String code) {
        return query("SELECT * FROM subjects WHERE code = ?", ps -> ps.setString(1, code));
    }

    @Override
    public List<Subject> findAll() {
        List<Subject> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM subjects ORDER BY semester, name");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { throw new DatabaseException("Failed to fetch subjects", e); }
        return list;
    }

    @Override
    public List<Subject> findByDepartment(String department) {
        return queryList("SELECT * FROM subjects WHERE department = ? ORDER BY semester, name",
                ps -> ps.setString(1, department));
    }

    @Override
    public List<Subject> findBySemester(int semester) {
        return queryList("SELECT * FROM subjects WHERE semester = ? ORDER BY name",
                ps -> ps.setInt(1, semester));
    }

    @Override
    public boolean update(Subject subject) {
        String sql = "UPDATE subjects SET code=?, name=?, department=?, credits=?, semester=? WHERE id=?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, subject.getCode()); ps.setString(2, subject.getName());
            ps.setString(3, subject.getDepartment()); ps.setInt(4, subject.getCredits());
            ps.setInt(5, subject.getSemester()); ps.setInt(6, subject.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new DatabaseException("Failed to update subject", e); }
    }

    @Override
    public boolean deleteById(int id) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM subjects WHERE id = ?")) {
            ps.setInt(1, id); return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new DatabaseException("Failed to delete subject", e); }
    }

    // ─── Helpers ─────────────────────────────────────────

    @FunctionalInterface interface Setter { void set(PreparedStatement ps) throws SQLException; }

    private Optional<Subject> query(String sql, Setter setter) {
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            setter.set(ps);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return Optional.of(mapRow(rs)); }
        } catch (SQLException e) { throw new DatabaseException("Failed to query subject", e); }
        return Optional.empty();
    }

    private List<Subject> queryList(String sql, Setter setter) {
        List<Subject> list = new ArrayList<>();
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            setter.set(ps);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(mapRow(rs)); }
        } catch (SQLException e) { throw new DatabaseException("Failed to query subjects", e); }
        return list;
    }

    private Subject mapRow(ResultSet rs) throws SQLException {
        Subject s = new Subject();
        s.setId(rs.getInt("id")); s.setCode(rs.getString("code"));
        s.setName(rs.getString("name")); s.setDepartment(rs.getString("department"));
        s.setCredits(rs.getInt("credits")); s.setSemester(rs.getInt("semester"));
        return s;
    }
}
