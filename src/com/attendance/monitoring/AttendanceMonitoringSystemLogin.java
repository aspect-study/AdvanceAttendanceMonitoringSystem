package com.attendance.monitoring;

import javax.swing.SwingUtilities;

import com.attendance.monitoring.controller.AdvanceLoginController;
import com.attendance.monitoring.model.dao.AdvanceLoginDAO;
import com.attendance.monitoring.view.AdvanceLoginView;

//Main class para sa Attendance Monitoring System
public class AttendanceMonitoringSystemLogin {

	// Main method - dito mag-start yung program
	public static void main(String[] args) {
		// Gumamit ng SwingUtilities.invokeLater para safe ang UI thread
		SwingUtilities.invokeLater(() -> {
			// Create yung login window
			AdvanceLoginView loginView = new AdvanceLoginView();
			// Set yung background image
			loginView.setBackgroundImage("src/images/background.jpg");

			// Initialize yung DAO para sa database operations
			AdvanceLoginDAO loginDAO = new AdvanceLoginDAO();

			// Connect yung view at DAO gamit ang controller
			new AdvanceLoginController(loginView, loginDAO);
		});
	}
}
