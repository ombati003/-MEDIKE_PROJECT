package com.pharmacy.dao.admin;

import com.pharmacy.model.admin.DashboardSummary;
import com.pharmacy.util.DbConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DashboardDAOImpl implements DashboardDAO {
    @Override
    public DashboardSummary getDashboardSummary() throws SQLException {
        String doctorsQuery = "SELECT COUNT(*) FROM doctors";
        String patientsQuery = "SELECT COUNT(*) FROM patients";
        String medicinesQuery = "SELECT COUNT(*) FROM medicines";
        String ordersQuery = "SELECT COUNT(*) FROM orders";
        String chatsQuery = "SELECT COUNT(*) FROM chat_logs";

        try (Connection conn = DbConnection.getConnection()) {
            int totalDoctors = getCount(conn, doctorsQuery);
            int totalPatients = getCount(conn, patientsQuery);
            int totalMedicines = getCount(conn, medicinesQuery);
            int totalOrders = getCount(conn, ordersQuery);
            int totalChats = getCount(conn, chatsQuery);

            return new DashboardSummary(totalDoctors, totalPatients, totalMedicines, totalOrders, totalChats);
        }
    }

    private int getCount(Connection conn, String query) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }
}