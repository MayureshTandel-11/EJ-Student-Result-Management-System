package com.college.srms.dao;

import com.college.srms.model.Subject;
import com.college.srms.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SubjectDAO {

    public boolean addSubject(Subject subject) throws SQLException {
        String sql = "INSERT INTO subject (subject_code, subject_name, max_marks) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, subject.getSubjectCode());
            ps.setString(2, subject.getSubjectName());
            ps.setInt(3, subject.getMaxMarks());
            return ps.executeUpdate() > 0;
        }
    }

    public List<Subject> getAllSubjects() throws SQLException {
        String sql = "SELECT subject_id, subject_code, subject_name, max_marks FROM subject ORDER BY subject_code";

        List<Subject> subjects = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                subjects.add(mapRow(rs));
            }
        }
        return subjects;
    }

    public List<Subject> getAllSubjectsOrderByName() throws SQLException {
        String sql = "SELECT subject_id, subject_code, subject_name, max_marks FROM subject ORDER BY subject_name";

        List<Subject> subjects = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                subjects.add(mapRow(rs));
            }
        }
        return subjects;
    }

    public Subject getSubjectById(int subjectId) throws SQLException {
        String sql = "SELECT subject_id, subject_code, subject_name, max_marks FROM subject WHERE subject_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, subjectId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public boolean updateSubject(Subject subject) throws SQLException {
        String sql = "UPDATE subject SET subject_code = ?, subject_name = ?, max_marks = ? WHERE subject_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, subject.getSubjectCode());
            ps.setString(2, subject.getSubjectName());
            ps.setInt(3, subject.getMaxMarks());
            ps.setInt(4, subject.getSubjectId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteSubject(int subjectId) throws SQLException {
        String sql = "DELETE FROM subject WHERE subject_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, subjectId);
            return ps.executeUpdate() > 0;
        }
    }

    public int countSubjects() throws SQLException {
        String sql = "SELECT COUNT(*) FROM subject";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    public boolean subjectCodeExists(String subjectCode) throws SQLException {
        return subjectCodeExists(subjectCode, 0);
    }

    public boolean subjectCodeExists(String subjectCode, int excludeSubjectId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM subject WHERE subject_code = ? AND subject_id <> ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, subjectCode.trim());
            ps.setInt(2, excludeSubjectId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    private Subject mapRow(ResultSet rs) throws SQLException {
        Subject subject = new Subject();
        subject.setSubjectId(rs.getInt("subject_id"));
        subject.setSubjectCode(rs.getString("subject_code"));
        subject.setSubjectName(rs.getString("subject_name"));
        subject.setMaxMarks(rs.getInt("max_marks"));
        return subject;
    }
}
