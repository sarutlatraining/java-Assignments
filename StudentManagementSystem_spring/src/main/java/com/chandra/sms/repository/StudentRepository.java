package com.chandra.sms.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.chandra.sms.model.Student;

@Repository
public class StudentRepository {

    private static final String INSERT_SQL = "INSERT INTO student (stdid, stdname, stdmobileno, stdemailid, "
            + "stdm1marks, stdm2marks, stdm3marks, stdtotalmarks, stdpercentage, stdgrade) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String UPDATE_SQL = "UPDATE student SET stdname = ?, stdmobileno = ?, stdemailid = ?, "
            + "stdm1marks = ?, stdm2marks = ?, stdm3marks = ?, stdtotalmarks = ?, stdpercentage = ?, stdgrade = ? "
            + "WHERE stdid = ?";
    private static final String DELETE_SQL = "DELETE FROM student WHERE stdid = ?";
    private static final String SELECT_ONE_SQL = "SELECT * FROM student WHERE stdid = ?";
    private static final String SELECT_ALL_SQL = "SELECT * FROM student ORDER BY stdid";
    private static final String EXISTS_SQL = "SELECT COUNT(*) FROM student WHERE stdid = ?";

    private static final RowMapper<Student> ROW_MAPPER = (rs, rowNum) -> new Student(
            rs.getInt("stdid"),
            rs.getString("stdname"),
            rs.getLong("stdmobileno"),
            rs.getString("stdemailid"),
            rs.getInt("stdm1marks"),
            rs.getInt("stdm2marks"),
            rs.getInt("stdm3marks"));

    private final JdbcTemplate jdbcTemplate;

    public StudentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Student> findAll() {
        return jdbcTemplate.query(SELECT_ALL_SQL, ROW_MAPPER);
    }

    public Optional<Student> findById(int stdid) {
        return jdbcTemplate.query(SELECT_ONE_SQL, ROW_MAPPER, stdid).stream().findFirst();
    }

    public boolean existsById(int stdid) {
        Integer count = jdbcTemplate.queryForObject(EXISTS_SQL, Integer.class, stdid);
        return count != null && count > 0;
    }

    public int save(Student s) {
        return jdbcTemplate.update(INSERT_SQL, s.getStdid(), s.getStdname(), s.getStdmobileno(), s.getStdemailid(),
                s.getStdm1marks(), s.getStdm2marks(), s.getStdm3marks(),
                s.getStdtotalmarks(), s.getStdpercentage(), String.valueOf(s.getStdgrade()));
    }

    public int update(Student s) {
        return jdbcTemplate.update(UPDATE_SQL, s.getStdname(), s.getStdmobileno(), s.getStdemailid(),
                s.getStdm1marks(), s.getStdm2marks(), s.getStdm3marks(),
                s.getStdtotalmarks(), s.getStdpercentage(), String.valueOf(s.getStdgrade()), s.getStdid());
    }

    public int deleteById(int stdid) {
        return jdbcTemplate.update(DELETE_SQL, stdid);
    }
}
