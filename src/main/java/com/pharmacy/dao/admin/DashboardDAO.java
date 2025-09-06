package com.pharmacy.dao.admin;

import java.sql.SQLException;

import com.pharmacy.model.admin.DashboardSummary;

public interface DashboardDAO {
    DashboardSummary getDashboardSummary() throws SQLException;
}


