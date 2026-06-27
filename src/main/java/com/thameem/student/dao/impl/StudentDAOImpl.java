package com.thameem.student.dao.impl;

import com.thameem.student.config.DatabaseConfig;
import com.thameem.student.dao.StudentDAO;
import com.thameem.student.exception.DatabaseException;
import com.thameem.student.model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of StudentDAO.
 * All queries use PreparedStatements to prevent SQL injection.
 * All connections closed via try-with-resources.
 */
public class StudentDAOImpl implements StudentDAO {

    private final DatabaseConfig db = DatabaseConfig.getInstance();

    // ─── INSERT ───────────────────────────────────────────

    @Override
    public int insert(Student student) {
        String sql = "INSERT INTO students (name, email, roll_number, department, semester, date_of_birth) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, student.getName());
            ps.setString(2, student.getEmail());
            ps.setString(3, student.getRollNumber());
            ps.setString(4, student.getDepartment());
            ps.setInt(5, student.getSemester());
            ps.setObject(6, student.getDateOfBirth()); // null-safe

            int affected = ps.executeUpdate();
            if (affected == 0) throw new DatabaseException("Insert failed — no rows affected");

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    student.setId(id);
                    return id;
                }
            }
            throw new DatabaseException("Insert failed — no generated key returned");

        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) { // MySQL duplicate entry
                throw new DatabaseException("Duplicate roll number or email: " + e.getMessage());
            }
            throw new DatabaseException("Failed to insert student", e);
        }
    }

    // ─── FIND ─────────────────────────────────────────────

    @Override
    public Optional<Student> findById(int id) {
        String sql = "SELECT * FROM students WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find student by id", e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<Student> findByRollNumber(String rollNumber) {
        String sql = "SELECT * FROM students WHERE roll_number = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rollNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find student by roll number", e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<Student> findByEmail(String email) {
        String sql = "SELECT * FROM students WHERE email = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find student by email", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Student> findAll() {
        String sql = "SELECT * FROM students ORDER BY name";
        List<Student> students = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) students.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch all students", e);
        }
        return students;
    }

    @Override
    public List<Student> findByDepartment(String department) {
        String sql = "SELECT * FROM students WHERE department = ? ORDER BY name";
        List<Student> students = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, department);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) students.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch students by department", e);
        }
        return students;
    }

    @Override
    public List<Student> findBySemester(int semester) {
        String sql = "SELECT * FROM students WHERE semester = ? ORDER BY name";
        List<Student> students = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, semester);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) students.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch students by semester", e);
        }
        return students;
    }

    @Override
    public List<Student> searchByName(String name) {
        String sql = "SELECT * FROM students WHERE name LIKE ? ORDER BY name";
        List<Student> students = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + name + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) students.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to search students by name", e);
        }
        return students;
    }

    // ─── UPDATE ───────────────────────────────────────────

    @Override
    public boolean update(Student student) {
        String sql = "UPDATE students SET name=?, email=?, roll_number=?, department=?, semester=?, date_of_birth=? " +
                     "WHERE id=?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, student.getName());
            ps.setString(2, student.getEmail());
            ps.setString(3, student.getRollNumber());
            ps.setString(4, student.getDepartment());
            ps.setInt(5, student.getSemester());
            ps.setObject(6, student.getDateOfBirth());
            ps.setInt(7, student.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update student", e);
        }
    }

    // ─── DELETE ───────────────────────────────────────────

    @Override
    public boolean deleteById(int id) {
        String sql = "DELETE FROM students WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete student", e);
        }
    }

    @Override
    public int count() {
        String sql = "SELECT COUNT(*) FROM students";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to count students", e);
        }
        return 0;
    }

    // ─── Row mapper ───────────────────────────────────────

    private Student mapRow(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setId(rs.getInt("id"));
        s.setName(rs.getString("name"));
        s.setEmail(rs.getString("email"));
        s.setRollNumber(rs.getString("roll_number"));
        s.setDepartment(rs.getString("department"));
        s.setSemester(rs.getInt("semester"));
        Date dob = rs.getDate("date_of_birth");
        if (dob != null) s.setDateOfBirth(dob.toLocalDate());
        return s;
    }
}
