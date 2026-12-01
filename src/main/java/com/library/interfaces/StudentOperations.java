package com.library.interfaces;

import java.sql.SQLException;
import java.util.List;
import com.library.model.Student;

public interface StudentOperations {

    List<Student> getAllStudents() throws SQLException;
    
    boolean addStudent(Student student, String hashedPassword)
            throws SQLException;

    Student getStudentByRollNumber(String rollNumber)
            throws SQLException;
}