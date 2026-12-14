package com.scholarbridge.dao;

import com.scholarbridge.model.Scholarship;
import com.scholarbridge.model.Student;
import com.scholarbridge.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** All SQL operations for scholarships and bookmarks. */
public class ScholarshipDAO {
    // These column names intentionally match schema.sql and the supplied MySQL table.
    private Scholarship map(ResultSet rs) throws SQLException {
        return new Scholarship(rs.getInt("scholarship_id"), rs.getString("scholarship_name"),
                rs.getString("provider"), rs.getDouble("min_percentage"),
                rs.getDouble("max_family_income"), rs.getString("course"),
                rs.getDouble("amount"), rs.getString("deadline"));
    }

    public List<Scholarship> all() throws SQLException {
        String sql = "SELECT * FROM scholarships ORDER BY scholarship_id";
        List<Scholarship> rows = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) rows.add(map(rs));
        }
        return rows;
    }

    public List<Scholarship> search(String keyword) throws SQLException {
        String sql = "SELECT * FROM scholarships WHERE scholarship_name LIKE ? "
                + "OR provider LIKE ? OR course LIKE ? ORDER BY scholarship_id";
        List<Scholarship> rows = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            String term = "%" + keyword + "%";
            ps.setString(1, term); ps.setString(2, term); ps.setString(3, term);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) rows.add(map(rs)); }
        }
        return rows;
    }

    public List<Scholarship> eligible(Student student) throws SQLException {
        List<Scholarship> matches = new ArrayList<>();
        for (Scholarship scholarship : all()) if (scholarship.isEligible(student)) matches.add(scholarship);
        return matches;
    }

    public List<Scholarship> saved(String email) throws SQLException {
        String sql = "SELECT s.* FROM scholarships s JOIN saved_scholarships b "
                + "ON b.scholarship_id=s.scholarship_id WHERE b.student_email=? ORDER BY b.saved_id DESC";
        List<Scholarship> rows = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) rows.add(map(rs)); }
        }
        return rows;
    }

    public boolean save(String email, int id) throws SQLException {
        String sql = "INSERT IGNORE INTO saved_scholarships (student_email, scholarship_id) VALUES (?, ?)";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email); ps.setInt(2, id); return ps.executeUpdate() > 0;
        }
    }

    public boolean unsave(String email, int id) throws SQLException {
        String sql = "DELETE FROM saved_scholarships WHERE student_email=? AND scholarship_id=?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email); ps.setInt(2, id); return ps.executeUpdate() > 0;
        }
    }

    public boolean add(Scholarship s) throws SQLException {
        String sql = "INSERT INTO scholarships (scholarship_name, provider, min_percentage, "
                + "max_family_income, course, amount, deadline) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, s.getName()); ps.setString(2, s.getProvider());
            ps.setDouble(3, s.getMinimumMarks()); ps.setDouble(4, s.getMaximumIncome());
            ps.setString(5, s.getEligibleCourse()); ps.setDouble(6, s.getAmount());
            ps.setString(7, s.getDeadline()); return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM scholarships WHERE scholarship_id=?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id); return ps.executeUpdate() > 0;
        }
    }

    public int countSaved(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM saved_scholarships WHERE student_email=?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        }
    }
}
