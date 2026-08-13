package com.college.srms.dao;

import com.college.srms.model.Result;
import com.college.srms.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ResultDAO {

    public boolean addResult(Result result) throws SQLException {
        String sql = "INSERT INTO result (student_id, subject_id, marks, exam_type) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, result.getStudentId());
            ps.setInt(2, result.getSubjectId());
            ps.setInt(3, result.getMarks());
            ps.setString(4, result.getExamType());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateResult(Result result) throws SQLException {
        String sql = "UPDATE result SET student_id = ?, subject_id = ?, marks = ?, exam_type = ? WHERE result_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, result.getStudentId());
            ps.setInt(2, result.getSubjectId());
            ps.setInt(3, result.getMarks());
            ps.setString(4, result.getExamType());
            ps.setInt(5, result.getResultId());
            return ps.executeUpdate() > 0;
        }
    }

    public Result getResultById(int resultId) throws SQLException {
        String sql = "SELECT r.result_id, r.student_id, r.subject_id, r.marks, r.exam_type, "
                + "s.subject_code, s.subject_name, s.max_marks, st.name AS student_name, st.roll_no "
                + "FROM result r "
                + "JOIN subject s ON r.subject_id = s.subject_id "
                + "JOIN student st ON r.student_id = st.student_id "
                + "WHERE r.result_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, resultId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Result> getResultsByStudentId(int studentId) throws SQLException {
        String sql = "SELECT r.result_id, r.student_id, r.subject_id, r.marks, r.exam_type, "
                + "s.subject_code, s.subject_name, s.max_marks, st.name AS student_name, st.roll_no "
                + "FROM result r "
                + "JOIN subject s ON r.subject_id = s.subject_id "
                + "JOIN student st ON r.student_id = st.student_id "
                + "WHERE r.student_id = ? "
                + "ORDER BY s.subject_code";

        List<Result> results = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }
        }
        return results;
    }

    public boolean deleteResult(int resultId) throws SQLException {
        String sql = "DELETE FROM result WHERE result_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, resultId);
            return ps.executeUpdate() > 0;
        }
    }

    public int countResults() throws SQLException {
        String sql = "SELECT COUNT(*) FROM result";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    public List<Result> getAllResultsWithDetails() throws SQLException {
        String sql = "SELECT r.result_id, r.student_id, r.subject_id, r.marks, r.exam_type, "
                + "s.subject_code, s.subject_name, s.max_marks, st.name AS student_name, st.roll_no "
                + "FROM result r "
                + "JOIN student st ON r.student_id = st.student_id "
                + "JOIN subject s ON r.subject_id = s.subject_id "
                + "ORDER BY st.roll_no, s.subject_code";

        List<Result> results = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                results.add(mapRow(rs));
            }
        }
        return results;
    }

    public boolean resultExists(int studentId, int subjectId, String examType, int excludeResultId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM result WHERE student_id = ? AND subject_id = ? AND exam_type = ? AND result_id <> ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ps.setInt(2, subjectId);
            ps.setString(3, examType.trim());
            ps.setInt(4, excludeResultId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    private Result mapRow(ResultSet rs) throws SQLException {
        Result result = new Result();
        result.setResultId(rs.getInt("result_id"));
        result.setStudentId(rs.getInt("student_id"));
        result.setSubjectId(rs.getInt("subject_id"));
        result.setMarks(rs.getInt("marks"));
        result.setExamType(rs.getString("exam_type"));
        result.setSubjectCode(rs.getString("subject_code"));
        result.setSubjectName(rs.getString("subject_name"));
        result.setMaxMarks(rs.getInt("max_marks"));
        result.setStudentName(rs.getString("student_name"));
        result.setRollNo(rs.getString("roll_no"));
        return result;
    }
}
