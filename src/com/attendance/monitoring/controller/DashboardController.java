package com.attendance.monitoring.controller;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Map;

import javax.swing.Timer;

import com.attendance.monitoring.model.dao.DashboardDAO;
import com.attendance.monitoring.view.menu.DashboardView;

public class DashboardController {
    
    private DashboardView dashboardView;
    private DashboardDAO dashboardDAO;
    private Timer refreshTimer;
    private static final int REFRESH_INTERVAL = 3000; // 3 seconds
    
    public DashboardController(DashboardView dashboardView, DashboardDAO dashboardDAO) {
        this.dashboardView = dashboardView;
        this.dashboardDAO = new DashboardDAO();
        
        initializeTimer();
        updateDashboard();
    }
    
    private void initializeTimer() {
        ActionListener refreshAction = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateDashboard();
            }
        };
        refreshTimer = new Timer(REFRESH_INTERVAL, refreshAction);
        refreshTimer.start();
    }
    
    public void updateDashboard() {
        // Update statistics
        Map<String, Integer> stats = dashboardDAO.getDashboardStats();
        dashboardView.updateStatistics(
            stats.get("totalAttendees"),
            stats.get("presentToday"),
            stats.get("absentToday"),
            stats.get("lateToday")
        );
        
        // Update recent activity
        List<Map<String, String>> recentActivities = dashboardDAO.getRecentActivity(5);
        dashboardView.updateRecentActivity(recentActivities);
    }
    
    public void cleanup() {
        if (refreshTimer != null && refreshTimer.isRunning()) {
            refreshTimer.stop();
        }
    }
}