package com.src.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

import com.src.exception.StudentException;
import com.src.model.Student;

public class StudentDaoImplementation implements StudentDaoInterface {

    private static final String INSERT_SQL = "INSERT INTO student (stdid, stdname, stdmobileno, stdemailid, "
            + "stdm1marks, stdm2marks, stdm3marks, stdtotalmarks, stdpercentage, stdgrade) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String UPDATE_SQL = "UPDATE student SET stdname = ?, stdmobileno = ?, stdemailid = ?, "
            + "stdm1marks = ?, stdm2marks = ?, stdm3marks = ?, stdtotalmarks = ?, stdpercentage = ?, stdgrade = ? "
            + "WHERE stdid = ?";
    private static final String DELETE_SQL = "DELETE FROM student WHERE stdid = ?";
    private static final String SELECT_ONE_SQL = "SELECT * FROM student WHERE stdid = ?";
    private static final String SELECT_ALL_SQL = "SELECT * FROM student ORDER BY stdid";
    private static final String COUNT_SQL = "SELECT COUNT(*) FROM student";

    @Override
    public int add(Student s) throws StudentException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT_SQL)) {
            ps.setInt(1, s.getStdid());
            ps.setString(2, s.getStdname());
            ps.setLong(3, s.getStdmobileno());
            ps.setString(4, s.getStdemailid());
            ps.setInt(5, s.getStdm1marks());
            ps.setInt(6, s.getStdm2marks());
            ps.setInt(7, s.getStdm3marks());
            ps.setInt(8, s.getStdsecuredmarks());
            ps.setDouble(9, s.getStdpercentage());
            ps.setString(10, String.valueOf(s.getStdgrade()));
            return ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new StudentException("A student with this ID, mobile number or email already exists.", e);
        } catch (SQLException e) {
            throw new StudentException("Database error while adding: " + e.getMessage(), e);
        }
    }

    @Override
    public int delete(int stdid) throws StudentException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(DELETE_SQL)) {
            ps.setInt(1, stdid);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new StudentException("Database error while deleting: " + e.getMessage(), e);
        }
    }

    @Override
    public int update(Student s) throws StudentException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(UPDATE_SQL)) {
            ps.setString(1, s.getStdname());
            ps.setLong(2, s.getStdmobileno());
            ps.setString(3, s.getStdemailid());
            ps.setInt(4, s.getStdm1marks());
            ps.setInt(5, s.getStdm2marks());
            ps.setInt(6, s.getStdm3marks());
            ps.setInt(7, s.getStdsecuredmarks());
            ps.setDouble(8, s.getStdpercentage());
            ps.setString(9, String.valueOf(s.getStdgrade()));
            ps.setInt(10, s.getStdid());
            return ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new StudentException("Another student already uses this mobile number or email.", e);
        } catch (SQLException e) {
            throw new StudentException("Database error while updating: " + e.getMessage(), e);
        }
    }

    @Override
    public Student display(int stdid) throws StudentException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_ONE_SQL)) {
            ps.setInt(1, stdid);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new StudentException("Database error while reading: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Student> display() throws StudentException {
        List<Student> students = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                students.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new StudentException("Database error while reading: " + e.getMessage(), e);
        }
        return students;
    }

    @Override
    public int totalNoOfStudents() throws StudentException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(COUNT_SQL);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new StudentException("Database error while counting: " + e.getMessage(), e);
        }
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        return new Student(rs.getInt("stdid"), rs.getString("stdname"), rs.getLong("stdmobileno"),
                rs.getString("stdemailid"), rs.getInt("stdm1marks"), rs.getInt("stdm2marks"),
                rs.getInt("stdm3marks"));
    }
}
