package com.pharmacy.service.admin;

import com.pharmacy.dao.admin.DashboardDAO;
import com.pharmacy.dao.admin.DashboardDAOImpl;
import com.pharmacy.model.admin.DashboardSummary;

import java.sql.SQLException;

public class DashboardService {
    private final DashboardDAO dashboardDAO;

    public DashboardService() {
        this.dashboardDAO = new DashboardDAOImpl();
    }

    public DashboardSummary getDashboardSummary() throws SQLException {
        return dashboardDAO.getDashboardSummary();
    }
}