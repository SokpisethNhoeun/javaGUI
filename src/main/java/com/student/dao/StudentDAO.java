package com.student.dao;

import com.student.model.Student;
import com.student.util.DatabaseConnection;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    // Get all students
    public List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();
        String query = "SELECT * FROM StudentTbl ORDER BY StudentID";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            System.out.println("Fetching students from SQL Server...");

            while (rs.next()) {
                Timestamp dobTimestamp = rs.getTimestamp("DOB");
                LocalDateTime dob = (dobTimestamp != null) ? dobTimestamp.toLocalDateTime() : null;

                Student student = new Student(
                        rs.getInt("StudentID"),
                        rs.getNString("FirstName"),
                        rs.getNString("LastName"),
                        rs.getString("LatinName"),
                        rs.getNString("Gender"),
                        dob,
                        rs.getNString("POB"),
                        rs.getNString("Address"),
                        rs.getString("Phone"),
                        rs.getString("Email")
                );
                students.add(student);
            }

            System.out.println("Loaded " + students.size() + " students from SQL Server");

        } catch (SQLException e) {
            System.err.println("Error getting students from SQL Server: " + e.getMessage());
            e.printStackTrace();
        }
        return students;
    }

    // Add new student
    public boolean addStudent(Student student) {
        String query = "INSERT INTO StudentTbl (FirstName, LastName, LatinName, Gender, DOB, POB, Address, Phone, Email) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setNString(1, student.getFirstName());
            pstmt.setNString(2, student.getLastName());
            pstmt.setString(3, student.getLatinName());
            pstmt.setNString(4, student.getGender());
            pstmt.setTimestamp(5, Timestamp.valueOf(student.getDob()));
            pstmt.setNString(6, student.getPob());
            pstmt.setNString(7, student.getAddress());
            pstmt.setString(8, student.getPhone());
            pstmt.setString(9, student.getEmail());

            int rowsAffected = pstmt.executeUpdate();
            System.out.println("Student added to SQL Server. Rows affected: " + rowsAffected);

            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Error adding student to SQL Server: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Update student
    public boolean updateStudent(Student student) {
        String query = "UPDATE StudentTbl SET FirstName=?, LastName=?, LatinName=?, Gender=?, " +
                "DOB=?, POB=?, Address=?, Phone=?, Email=? WHERE StudentID=?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setNString(1, student.getFirstName());
            pstmt.setNString(2, student.getLastName());
            pstmt.setString(3, student.getLatinName());
            pstmt.setNString(4, student.getGender());
            pstmt.setTimestamp(5, Timestamp.valueOf(student.getDob()));
            pstmt.setNString(6, student.getPob());
            pstmt.setNString(7, student.getAddress());
            pstmt.setString(8, student.getPhone());
            pstmt.setString(9, student.getEmail());
            pstmt.setInt(10, student.getStudentID());

            int rowsAffected = pstmt.executeUpdate();
            System.out.println("Student updated in SQL Server. Rows affected: " + rowsAffected);

            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Error updating student in SQL Server: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Delete student
    public boolean deleteStudent(int studentID) {
        String query = "DELETE FROM StudentTbl WHERE StudentID=?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, studentID);

            int rowsAffected = pstmt.executeUpdate();
            System.out.println("Student deleted from SQL Server. Rows affected: " + rowsAffected);

            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Error deleting student from SQL Server: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Get student by ID
    public Student getStudentById(int studentID) {
        String query = "SELECT * FROM StudentTbl WHERE StudentID=?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, studentID);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Timestamp dobTimestamp = rs.getTimestamp("DOB");
                LocalDateTime dob = (dobTimestamp != null) ? dobTimestamp.toLocalDateTime() : null;

                return new Student(
                        rs.getInt("StudentID"),
                        rs.getNString("FirstName"),
                        rs.getNString("LastName"),
                        rs.getString("LatinName"),
                        rs.getNString("Gender"),
                        dob,
                        rs.getNString("POB"),
                        rs.getNString("Address"),
                        rs.getString("Phone"),
                        rs.getString("Email")
                );
            }

        } catch (SQLException e) {
            System.err.println("Error getting student by ID from SQL Server: " + e.getMessage());
        }

        return null;
    }

    // Test database connection
    public boolean testDatabaseConnection() {
        return DatabaseConnection.testConnection();
    }
}