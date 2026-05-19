package com.attendance.monitoring.controller;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import com.attendance.monitoring.config.MySQLDatabaseConnection;
import com.attendance.monitoring.model.dao.AdvanceAttendanceDAO;
import com.attendance.monitoring.model.dao.AdvanceLoginDAO;
import com.attendance.monitoring.view.AdvanceAttendanceView;
import com.attendance.monitoring.view.AdvanceLoginView;

//Pre, eto yung controller para sa login system natin
public class AdvanceLoginController {

	// Yung dalawang main components natin - view para sa UI, model para sa database stuff
	private AdvanceLoginView view;
	private AdvanceLoginDAO model;

	// Constructor - dito natin icoconnect yung view at model
	public AdvanceLoginController(AdvanceLoginView view, AdvanceLoginDAO model) {
		this.view = view;
		this.model = model;
		// Add listener sa login button para mag-trigger yung handleLogin()
		view.addLoginListener(e -> handleLogin());
	}

	// Main method para sa login process
	private void handleLogin() {
		// Kunin muna yung username at password na in-enter
		String username = view.getUsername();
		String password = view.getPassword();

		// Check kung may blank fields
		if (username.isEmpty() || password.isEmpty()) {
			view.showError("Please enter both username and password");
			return;
		}

		// Check kung valid yung credentials sa database
		if (model.validateLogin(username, password)) {
			view.dispose(); // Close muna yung login window
			launchAttendanceSystem(); // Then launch yung main system
		} else {
			// Pag invalid, show error tapos clear fields
			view.showError("Invalid username or password");
			view.clearFields();
		}
	}

	// Para mag-launch ng main attendance system after successful login
	private void launchAttendanceSystem() {
		SwingUtilities.invokeLater(() -> {
			try {
				// Gawa ng new instance ng attendance system
				SwingUtilities.invokeLater(() -> {
					new AdvanceAttendanceController(new AdvanceAttendanceView(), new AdvanceAttendanceDAO());
				});
			} catch (Exception e) {
				// Pag may error sa pag-launch, show error message
				e.printStackTrace();
				JOptionPane.showMessageDialog(null,
						"Error launching system: " + e.getMessage(),
						"Error",
						JOptionPane.ERROR_MESSAGE);
			}
		});
	}
}
