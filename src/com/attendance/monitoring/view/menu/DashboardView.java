package com.attendance.monitoring.view.menu;

import java.awt.Color;
import java.awt.Font;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

//Pre, eto yung View class para sa Dashboard ng system natin
public class DashboardView extends JPanel {

	// Constants para sa design
	private static final long serialVersionUID = -5171220336373822100L;
	private static final Color THEME_COLOR = new Color(51, 122, 183);      // Main color ng app
	private static final Color BACKGROUND_COLOR = new Color(211, 232, 241); // Background color
	private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 24);  // Font para sa title
	private static final Font CARD_FONT = new Font("Segoe UI", Font.BOLD, 18);   // Font sa cards
	private static final Font VALUE_FONT = new Font("Segoe UI", Font.BOLD, 28);  // Font para sa numbers

	// Components para sa statistics
	private JLabel totalAttendeesValue;  // Total number ng attendees
	private JLabel presentTodayValue;    // Ilang present today
	private JLabel absentTodayValue;     // Ilang absent today
	private JLabel lateTodayValue;       // Ilang late today
	private JPanel activityPanel;        // Panel para sa recent activities

	// Constructor
	public DashboardView() {
		setupUI();
	}

	// Main setup ng buong UI
	private void setupUI() {
		setLayout(null);
		setBackground(BACKGROUND_COLOR);

		setupTitlePanel();      // Setup ng header
		setupDashboardCards();  // Setup ng stat cards
		setupActivityPanel();   // Setup ng activity panel
	}

	// Para sa header ng dashboard
	private void setupTitlePanel() {
		JPanel titlePanel = new JPanel();
		titlePanel.setBounds(0, 0, 1000, 70);
		titlePanel.setBackground(THEME_COLOR);

		JLabel titleLabel = new JLabel("DASHBOARD");
		titleLabel.setFont(TITLE_FONT);
		titleLabel.setForeground(Color.WHITE);
		titlePanel.add(titleLabel);
		add(titlePanel);
	}

	// Setup ng 4 na stat cards
	private void setupDashboardCards() {
		// Initialize muna yung labels para sa values
		totalAttendeesValue = new JLabel("0");
		presentTodayValue = new JLabel("0");
		absentTodayValue = new JLabel("0");
		lateTodayValue = new JLabel("0");

		// Gawa ng cards with different colors
		createDashboardCard("Total Attendees", totalAttendeesValue, new Color(41, 128, 185), 50, 100);
		createDashboardCard("Present Today", presentTodayValue, new Color(39, 174, 96), 290, 100);
		createDashboardCard("Absent Today", absentTodayValue, new Color(192, 57, 43), 530, 100);
		createDashboardCard("Late Arrivals", lateTodayValue, new Color(243, 156, 18), 770, 100);
	}

	// Setup ng panel para sa recent activities
	private void setupActivityPanel() {
		activityPanel = new JPanel();
		activityPanel.setLayout(null);
		activityPanel.setBounds(50, 250, 920, 400);
		activityPanel.setBackground(Color.WHITE);
		activityPanel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

		JLabel activityTitle = new JLabel("Recent Activity");
		activityTitle.setFont(CARD_FONT);
		activityTitle.setBounds(20, 20, 200, 30);
		activityPanel.add(activityTitle);

		add(activityPanel);
	}

	// Helper method para gumawa ng stat card
	private void createDashboardCard(String title, JLabel valueLabel, Color color, int x, int y) {
		JPanel card = new JPanel();
		card.setLayout(null);
		card.setBounds(x, y, 200, 120);
		card.setBackground(color);

		// Add title sa card
		JLabel titleLabel = new JLabel(title);
		titleLabel.setFont(CARD_FONT);
		titleLabel.setForeground(Color.WHITE);
		titleLabel.setBounds(20, 20, 160, 30);
		card.add(titleLabel);

		// Add value sa card
		valueLabel.setFont(VALUE_FONT);
		valueLabel.setForeground(Color.WHITE);
		valueLabel.setBounds(20, 60, 160, 40);
		card.add(valueLabel);

		add(card);
	}

	// Para i-update yung numbers sa cards
	public void updateStatistics(int totalAttendees, int presentToday, int absentToday, int lateToday) {
		totalAttendeesValue.setText(String.valueOf(totalAttendees));
		presentTodayValue.setText(String.valueOf(presentToday));
		absentTodayValue.setText(String.valueOf(absentToday));
		lateTodayValue.setText(String.valueOf(lateToday));
	}

	// Para i-update yung recent activities
	public void updateRecentActivity(List<Map<String, String>> activities) {
		activityPanel.removeAll(); // Clear muna lahat

		// Add ulit yung title
		JLabel activityTitle = new JLabel("Recent Activity");
		activityTitle.setFont(CARD_FONT);
		activityTitle.setBounds(20, 20, 200, 30);
		activityPanel.add(activityTitle);

		// Add yung new activities
		int yOffset = 70;
		for (Map<String, String> activity : activities) {
			String status = activity.get("status");
			Color statusColor = getStatusColor(status);

			JLabel activityLabel = new JLabel(String.format("%s - %s at %s", 
					activity.get("name"), status, activity.get("timestamp")));
			activityLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
			activityLabel.setForeground(statusColor);
			activityLabel.setBounds(20, yOffset, 500, 30);
			activityPanel.add(activityLabel);
			yOffset += 40;
		}

		// Refresh yung panel
		activityPanel.revalidate();
		activityPanel.repaint();
	}

	// Helper para kunin yung color base sa status
	private Color getStatusColor(String status) {
		switch (status) {
		case "PRESENT":
			return new Color(39, 174, 96);  // Green
		case "ABSENT":
			return new Color(192, 57, 43);  // Red
		case "LATE":
			return new Color(243, 156, 18); // Orange
		default:
			return Color.BLACK;
		}
	}
}
