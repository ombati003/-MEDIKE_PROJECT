package com.pharmacy.dao;

import com.pharmacy.model.Doctor;
import com.pharmacy.util.DbConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DoctorDAOImpl implements DoctorDAO {

    @Override
    public List<Doctor> getAllDoctors() {
        List<Doctor> doctors = new ArrayList<>();
        String sql = "SELECT d.*, u.username FROM doctors d JOIN users u ON d.user_id = u.id";

        try (Connection conn = DbConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                doctors.add(extractDoctorFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return doctors;
    }

    @Override
    public Doctor getDoctorById(int id) {
        String sql = "SELECT d.*, u.username FROM doctors d JOIN users u ON d.user_id = u.id WHERE d.id = ?";

        try (Connection conn = DbConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractDoctorFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Adding a doctor
    @Override
    public void addDoctor(Doctor doctor, String password) {
        Connection conn = null;
        try {
            conn = DbConnection.getConnection();
            conn.setAutoCommit(false);

            // First insert into users table
            String userSql = "INSERT INTO users (username, email, password, role) VALUES (?, ?, ?, 'DOCTOR')";
            PreparedStatement userStmt = conn.prepareStatement(userSql, Statement.RETURN_GENERATED_KEYS);
            userStmt.setString(1, doctor.getUsername());
            userStmt.setString(2, doctor.getEmail());
            userStmt.setString(3, password);

            userStmt.executeUpdate();
            ResultSet rs = userStmt.getGeneratedKeys();

            if (rs.next()) {
                int userId = rs.getInt(1);

                // Then insert into doctors table
                String doctorSql = "INSERT INTO doctors (user_id, first_name, last_name, specialty, contact_number, email) VALUES (?, ?, ?, ?, ?, ?)";
                PreparedStatement doctorStmt = conn.prepareStatement(doctorSql);
                doctorStmt.setInt(1, userId);
                doctorStmt.setString(2, doctor.getFirstName());
                doctorStmt.setString(3, doctor.getLastName());
                doctorStmt.setString(4, doctor.getSpecialty());
                doctorStmt.setString(5, doctor.getContactNumber());
                doctorStmt.setString(6, doctor.getEmail());

                doctorStmt.executeUpdate();
                conn.commit();
            }
        } catch (SQLException e) {
            try {
                if (conn != null)
                    conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // Updating a doctor
    @Override
    public void updateDoctor(Doctor doctor) {
        String sql = "UPDATE doctors SET first_name=?, last_name=?, specialty=?, contact_number=?, email=? WHERE id=?";

        try (Connection conn = DbConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, doctor.getFirstName());
            pstmt.setString(2, doctor.getLastName());
            pstmt.setString(3, doctor.getSpecialty());
            pstmt.setString(4, doctor.getContactNumber());
            pstmt.setString(5, doctor.getEmail());
            pstmt.setInt(6, doctor.getId());

            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Deleting a doctor
    @Override
    public void deleteDoctor(int id) {
        Connection conn = null;
        try {
            conn = DbConnection.getConnection();
            conn.setAutoCommit(false);

            // First get the user_id
            String selectSql = "SELECT user_id FROM doctors WHERE id = ?";
            PreparedStatement selectStmt = conn.prepareStatement(selectSql);
            selectStmt.setInt(1, id);
            ResultSet rs = selectStmt.executeQuery();

            if (rs.next()) {
                int userId = rs.getInt("user_id");

                // Delete from doctors first
                String doctorSql = "DELETE FROM doctors WHERE id = ?";
                PreparedStatement doctorStmt = conn.prepareStatement(doctorSql);
                doctorStmt.setInt(1, id);
                doctorStmt.executeUpdate();

                // Then delete from users
                String userSql = "DELETE FROM users WHERE id = ?";
                PreparedStatement userStmt = conn.prepareStatement(userSql);
                userStmt.setInt(1, userId);
                userStmt.executeUpdate();

                conn.commit();
            }
        } catch (SQLException e) {
            try {
                if (conn != null)
                    conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // Listing doctors

    @Override
    public List<Doctor> searchDoctors(String searchTerm) {
        List<Doctor> doctors = new ArrayList<>();
        String sql = "SELECT d.*, u.username FROM doctors d JOIN users u ON d.user_id = u.id " +
                "WHERE LOWER(d.first_name) LIKE ? OR LOWER(d.last_name) LIKE ? OR LOWER(d.specialty) LIKE ?";

        try (Connection conn = DbConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String term = "%" + searchTerm.toLowerCase() + "%";
            pstmt.setString(1, term);
            pstmt.setString(2, term);
            pstmt.setString(3, term);

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                doctors.add(extractDoctorFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return doctors;
    }

    private Doctor extractDoctorFromResultSet(ResultSet rs) throws SQLException {
        Doctor doctor = new Doctor();
        doctor.setId(rs.getInt("id"));
        doctor.setUserId(rs.getInt("user_id"));
        doctor.setUsername(rs.getString("username"));
        doctor.setFirstName(rs.getString("first_name"));
        doctor.setLastName(rs.getString("last_name"));
        doctor.setSpecialty(rs.getString("specialty"));
        doctor.setContactNumber(rs.getString("contact_number"));
        doctor.setEmail(rs.getString("email"));
        return doctor;
    }
}