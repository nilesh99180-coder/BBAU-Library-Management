package com.library.dao;

import com.library.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.library.interfaces.StudentOperations;
import com.library.model.Student;

public class StudentDAO implements StudentOperations {

    @Override
    public List<Student> getAllStudents() throws SQLException {

        List<Student> students = new ArrayList<>();

        String sql = "SELECT student_id, name, email, roll_number, phone "
                   + "FROM students ORDER BY student_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Student student = new Student(
                        rs.getInt("student_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("roll_number"),
                        rs.getString("phone")
                );

                students.add(student);
            }
        }

        return students;
    }
    @Override
    public boolean addStudent(Student student, String hashedPassword)
            throws SQLException {

        String sql = "INSERT INTO students "
                + "(name, roll_number, email, phone, password_hash) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, student.getName());
            ps.setString(2, student.getRollNumber());
            ps.setString(3, student.getEmail());
            ps.setString(4, student.getPhone());
            ps.setString(5, hashedPassword);

            return ps.executeUpdate() > 0;
        }
    }
    @Override
    public Student getStudentByRollNumber(String rollNumber)
            throws SQLException {

        String sql = "SELECT student_id, name, email, roll_number "
                + "FROM students WHERE roll_number = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, rollNumber);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new Student(
                        rs.getInt("student_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("roll_number")
                    );
                }
            }
        }

        return null;
    }
    public String getPasswordHashByRollNumber(String rollNumber)
            throws SQLException {

        String sql = "SELECT password_hash FROM students WHERE roll_number = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, rollNumber);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("password_hash");
                }
            }
        }

        return null;
    }
}