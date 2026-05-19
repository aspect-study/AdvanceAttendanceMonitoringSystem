package com.attendance.monitoring.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.io.File;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

//Pre, eto yung view para sa login window ng system
public class AdvanceLoginView extends JFrame {

	// Constants at components
	private static final long serialVersionUID = 4628155968467506676L;
	private JTextField usernameField;      // Para sa username
	private JPasswordField passwordField;   // Para sa password
	private JButton loginButton;           // Login button
	private static final Color THEME_COLOR = new Color(51, 122, 183);         // Main theme color
	private static final Color BACKGROUND_COLOR = new Color(211, 232, 241);   // Background color
	private Image backgroundImage;         // Background image sa left side

	// Constructor
	public AdvanceLoginView() {
		setupUI();
	}

	// Main setup ng login window
	private void setupUI() {
		// Basic window properties
		setTitle("Login - Attendance Monitoring System");
		setSize(1000, 800);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);  // Para center sa screen
		setResizable(false);          // Fixed size window

		// Main container na may BorderLayout
		JPanel mainPanel = new JPanel(new BorderLayout());

		// Left panel with background image
		JPanel leftPanel = new JPanel() {
			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				Graphics2D g2d = (Graphics2D) g;
				// Para smooth yung rendering ng image
				g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
				// Draw yung background image kung meron
				g2d.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
			}
		};
		leftPanel.setPreferredSize(new Dimension(500, 800));

		// Right panel para sa login form
		JPanel rightPanel = new JPanel(new GridBagLayout());
		rightPanel.setBackground(BACKGROUND_COLOR);

		// Create at add yung login form
		JPanel loginFormPanel = createLoginFormPanel();
		rightPanel.add(loginFormPanel);

		// Add yung panels sa main container
		mainPanel.add(leftPanel, BorderLayout.WEST);      // Left side yung image
		mainPanel.add(rightPanel, BorderLayout.CENTER);   // Center yung form

		// Add sa frame tapos show
		add(mainPanel);
		setVisible(true);
	}

	// Para mag-set ng background image
	public void setBackgroundImage(String imagePath) {
		try {
			File file = new File(imagePath);
			if (file.exists()) {
				// Load yung image kung existing yung file
				ImageIcon imageIcon = new ImageIcon(imagePath);
				backgroundImage = imageIcon.getImage();
				repaint(); // Refresh para magshow yung image
			} else {
				System.out.println("Background image not found: " + imagePath);
			}
		} catch (Exception e) {
			System.out.println("Error loading background image: " + e.getMessage());
		}
	}

	// Para gumawa ng login form panel
	private JPanel createLoginFormPanel() {
	   // Init yung panel with GridBagLayout
	   JPanel loginPanel = new JPanel(new GridBagLayout());
	   loginPanel.setBackground(BACKGROUND_COLOR);
	   GridBagConstraints gbc = new GridBagConstraints();
	   gbc.insets = new Insets(10, 10, 10, 10);
	   gbc.fill = GridBagConstraints.HORIZONTAL;

	   // Welcome text sa taas
	   JLabel welcomeLabel = new JLabel("Welcome Back!");
	   welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
	   welcomeLabel.setForeground(THEME_COLOR);
	   gbc.gridx = 0;
	   gbc.gridy = 0;
	   gbc.gridwidth = 2;
	   gbc.insets = new Insets(10, 10, 30, 10);
	   loginPanel.add(welcomeLabel, gbc);

	   // Subtitle sa ilalim ng welcome
	   JLabel subtitleLabel = new JLabel("Please login to your account");
	   subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
	   subtitleLabel.setForeground(new Color(100, 100, 100));
	   gbc.gridy = 1;
	   gbc.insets = new Insets(0, 10, 30, 10);
	   loginPanel.add(subtitleLabel, gbc);

	   // Username input section
	   JLabel usernameLabel = new JLabel("Username");
	   usernameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
	   gbc.gridy = 2;
	   gbc.insets = new Insets(5, 10, 5, 10);
	   loginPanel.add(usernameLabel, gbc);

	   usernameField = new JTextField();
	   usernameField.setPreferredSize(new Dimension(300, 40));
	   gbc.gridy = 3;
	   stylizeField(usernameField);
	   loginPanel.add(usernameField, gbc);

	   // Password input section
	   JLabel passwordLabel = new JLabel("Password");
	   passwordLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
	   gbc.gridy = 4;
	   loginPanel.add(passwordLabel, gbc);

	   passwordField = new JPasswordField();
	   passwordField.setPreferredSize(new Dimension(300, 40));
	   gbc.gridy = 5;
	   stylizeField(passwordField);
	   loginPanel.add(passwordField, gbc);

	   // Login button sa baba
	   loginButton = new JButton("Login");
	   loginButton.setPreferredSize(new Dimension(300, 45));
	   gbc.gridy = 6;
	   gbc.insets = new Insets(30, 10, 10, 10);
	   stylizeButton(loginButton);
	   loginPanel.add(loginButton, gbc);

	   // Para gumana yung enter key sa password field
	   passwordField.addActionListener(e -> loginButton.doClick());

	   return loginPanel;
	}

	// Para mag-style ng text fields
	private void stylizeField(JTextField field) {
	   field.setBorder(BorderFactory.createCompoundBorder(
	       BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
	       BorderFactory.createEmptyBorder(5, 15, 5, 15)
	   ));
	   field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
	   field.setBackground(Color.WHITE);
	}

	// Para mag-style ng button
	private void stylizeButton(JButton button) {
	   button.setFont(new Font("Segoe UI", Font.BOLD, 16));
	   button.setBackground(THEME_COLOR);
	   button.setForeground(Color.WHITE);
	   button.setFocusPainted(false);
	   button.setBorderPainted(false);
	   button.setCursor(new Cursor(Cursor.HAND_CURSOR));

	   // Add hover effect sa button
	   button.addMouseListener(new java.awt.event.MouseAdapter() {
	       public void mouseEntered(java.awt.event.MouseEvent evt) {
	           button.setBackground(new Color(41, 112, 173)); // Darker shade
	       }

	       public void mouseExited(java.awt.event.MouseEvent evt) {
	           button.setBackground(THEME_COLOR); // Back to normal
	       }
	   });
	}

	// Getters at utility methods
	public String getUsername() {
	   return usernameField.getText().trim();
	}

	public String getPassword() {
	   return new String(passwordField.getPassword());
	}

	// Para mag-add ng listener sa login button
	public void addLoginListener(ActionListener listener) {
	   loginButton.addActionListener(listener);
	}

	// Para mag-show ng error message
	public void showError(String message) {
	   JOptionPane.showMessageDialog(this, message, "Error",
	           JOptionPane.ERROR_MESSAGE);
	}

	// Para i-clear yung fields
	public void clearFields() {
	   usernameField.setText("");
	   passwordField.setText("");
	   usernameField.requestFocus(); // Focus ulit sa username field
	}
}