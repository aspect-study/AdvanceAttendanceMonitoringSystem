package com.attendance.monitoring.view;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import com.attendance.monitoring.controller.DashboardController;
import com.attendance.monitoring.view.menu.DashboardView;

//Pre, eto yung main view class para sa Attendance Monitoring System
public class AdvanceAttendanceView extends JFrame {

	// Constants para sa UI
	private static final String SYSTEM_LABEL = "AMS";    // Title ng system
	private static final long serialVersionUID = 475936636281155931L;

	// Colors na gagamitin sa buong system
	private static final Color THEME_COLOR = new Color(51, 122, 183);           // Main theme color
	private static final Color BACKGROUND_COLOR = new Color(211, 232, 241);     // Background
	private static final Color PANEL_BACKGROUND_COLOR = new Color(222, 238, 244);// Panel background

	// Fonts para sa different parts ng UI
	private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 28);   // Para sa main title
	private static final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 14);  // Para sa labels
	private static final Font FIELD_FONT = new Font("Segoe UI", Font.PLAIN, 14);  // Para sa text fields

	// Components para sa form
	private JLabel titleLabel;        // Main title ng window
	private JTextField nameField;     // Para sa name
	private JTextField idField;       // Para sa ID
	private JTextField addressField;  // Para sa address
	private JTextField dobField;      // Para sa date of birth
	private JTextField contactField;  // Para sa contact number
	private JTextField emailField;    // Para sa email
	private JTextField searchField;   // Para sa searching

	// Radio buttons para sa gender
	private JRadioButton maleRadio;
	private JRadioButton femaleRadio;
	private ButtonGroup genderGroup;  // Group para sa radio buttons

	// Buttons para sa actions
	private JButton addButton;        // Para mag-add ng attendee
	private JButton updateButton;     // Para mag-update
	private JButton resetButton;      // Para i-clear yung form
	private JButton deleteButton;     // Para mag-delete
	private JButton searchButton;     // Para mag-search

	// Components para sa table at panels
	private JTable attendeeTable;             // Main table para sa attendees
	private DefaultTableModel tableModel;     // Model ng table
	private JPanel rightPanel;                // Right side panel
	private JPanel contentPanel;              // Main content panel
	private DashboardView dashboardView;      // Dashboard view
	private JButton selectedMenuItem;         // Currently selected menu item
	private JLabel selectedLabel;             // Label ng selected menu

	// Components para sa attendance marking
	private JComboBox<String> attendanceStatusCombo;  // Dropdown para sa status
	private JButton markAttendanceButton;             // Button para i-mark yung attendance

	// Constructor para sa main window
	public AdvanceAttendanceView() {
		setupUI(); // Initialize lahat ng UI components
	}

	// Main setup ng buong UI ng system
	private void setupUI() {
		// Basic window properties
		setTitle("Attendance Monitoring System");
		setLayout(null);
		setSize(1217, 800);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setResizable(false);  // Para di ma-resize yung window
		getContentPane().setBackground(BACKGROUND_COLOR);

		// Main container panel para sa lahat ng components
		JPanel mainContainer = new JPanel(null);
		mainContainer.setBounds(0, 0, 1200, 800);
		mainContainer.setBackground(BACKGROUND_COLOR);
		add(mainContainer);

		// Left side menu panel
		JPanel menuPanel = createMenuPanel();
		menuPanel.setBounds(0, 0, 200, 800);
		mainContainer.add(menuPanel);

		// Right side panel para sa main content
		rightPanel = new JPanel(null);
		rightPanel.setBounds(200, 0, 1000, 800);
		rightPanel.setBackground(BACKGROUND_COLOR);
		mainContainer.add(rightPanel);

		// Title panel sa taas
		JPanel titlePanel = new JPanel();
		titlePanel.setBounds(0, 0, 1000, 70);
		titlePanel.setBackground(THEME_COLOR);

		// Main title ng system
		titleLabel = new JLabel("ATTENDANCE MONITORING SYSTEM");
		titleLabel.setFont(TITLE_FONT);
		titleLabel.setForeground(Color.WHITE);
		titlePanel.add(titleLabel);
		rightPanel.add(titlePanel);

		// Content panel para sa table at forms
		contentPanel = new JPanel(null);
		contentPanel.setBounds(0, 70, 1000, 700);
		contentPanel.setBackground(BACKGROUND_COLOR);

		// Setup yung main components
		setupTable(contentPanel);      // Para sa table ng attendees
		setupFormFields(contentPanel); // Para sa input forms
		setupTableMouseListener();     // Para makick-in yung table selection

		// By default, dashboard muna yung ipapakita
		showDashboardView();

		// Center yung window sa screen
		setLocationRelativeTo(null);
		setVisible(true);
	}

	// Para sa attendance controls sa form
	private void addAttendanceControls(JPanel formPanel) {
		// Dropdown para sa attendance status
		JLabel statusLabel = createStyledLabel("Attendance Status");
		statusLabel.setBounds(550, 240, 150, 25);
		formPanel.add(statusLabel);

		// Combo box para sa status choices
		attendanceStatusCombo = new JComboBox<>(new String[]{"PRESENT", "ABSENT", "LATE"});
		attendanceStatusCombo.setBounds(550, 270, 300, 30);
		attendanceStatusCombo.setFont(FIELD_FONT);
		formPanel.add(attendanceStatusCombo);

		// Button para sa pag-mark ng attendance
		markAttendanceButton = createStyledButton("Mark Attendance", new Color(0, 150, 136));
		markAttendanceButton.setBounds(550, 305, 300, 30);
		markAttendanceButton.setEnabled(false); // Disabled by default
		formPanel.add(markAttendanceButton);
	}

	// Getter para sa selected attendance status
	public String getSelectedAttendanceStatus() {
		return (String) attendanceStatusCombo.getSelectedItem();
	}

	// Para i-enable/disable yung attendance marking
	public void setAttendanceMarkingEnabled(boolean enabled) {
		markAttendanceButton.setEnabled(enabled);
	}

	// Para mag-add ng listener sa attendance button
	public void addMarkAttendanceButtonListener(ActionListener listener) {
		markAttendanceButton.addActionListener(listener);
	}

	// Para gumawa ng left side menu panel
	private JPanel createMenuPanel() {
		// Initialize yung main menu panel
		JPanel menuPanel = new JPanel(null);
		menuPanel.setBackground(Color.GRAY);
		menuPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Color.BLUE)); // Border sa right side

		// Add yung system label/logo sa taas
		JLabel systemLabel = new JLabel(SYSTEM_LABEL);
		systemLabel.setHorizontalAlignment(JLabel.CENTER);
		systemLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
		systemLabel.setForeground(Color.WHITE);
		systemLabel.setBounds(0, 20, 200, 40);
		menuPanel.add(systemLabel);

		// List ng menu items natin
		String[] menuItems = {
				"Dashboard",
				"Attendance"
				// "Reports",     // Para sa future features
				// "Statistics",
				// "Settings"
		};

		// Create yung menu items with proper spacing
		int y_offset = 100;
		for (String item : menuItems) {
			JButton menuItem = createMenuItem(item);
			menuItem.setBounds(0, y_offset, 200, 45);
			menuPanel.add(menuItem);
			y_offset += 50;
		}

		return menuPanel;
	}

	// Para i-reset yung attendance status sa dropdown
	public void resetAttendanceStatus(String status) {
		attendanceStatusCombo.setSelectedItem(status);
	}

	// Helper method para gumawa ng menu item button
	private JButton createMenuItem(String text) {
		// Initialize yung button
		JButton menuItem = new JButton();
		menuItem.setLayout(null);
		menuItem.setCursor(new Cursor(Cursor.HAND_CURSOR)); // Para mag-hand cursor pag hover

		// Add label sa button
		JLabel label = new JLabel(text);
		label.setFont(new Font("Segoe UI", Font.BOLD, 14));
		label.setBounds(50, 12, 140, 20);
		menuItem.add(label);

		// Set initial state - Dashboard is selected by default
		if (text.equals("Dashboard")) {
			menuItem.setBackground(PANEL_BACKGROUND_COLOR);
			label.setForeground(Color.BLACK);
			selectedMenuItem = menuItem;
			selectedLabel = label;
		} else {
			menuItem.setBackground(Color.DARK_GRAY);
			label.setForeground(Color.WHITE);
		}

		// Add mouse listener para sa hover effects at click handling
		menuItem.addMouseListener(new MouseListener() {
			@Override
			public void mouseExited(MouseEvent e) {
				// Balik sa original color pag hindi selected
				if (menuItem != selectedMenuItem) {
					menuItem.setBackground(Color.DARK_GRAY);
					label.setForeground(Color.WHITE);
				}
			}

			@Override
			public void mouseEntered(MouseEvent e) {
				// Highlight pag hover pero hindi selected
				if (menuItem != selectedMenuItem) {
					menuItem.setBackground(PANEL_BACKGROUND_COLOR);
					label.setForeground(Color.BLACK);
				}
			}

			@Override
			public void mouseClicked(MouseEvent e) {
				// Reset yung dating selected
				if (selectedMenuItem != null) {
					selectedMenuItem.setBackground(Color.DARK_GRAY);
					selectedLabel.setForeground(Color.WHITE);
				}

				// Set yung bagong selected
				selectedMenuItem = menuItem;
				selectedLabel = label;

				// Update yung appearance
				menuItem.setBackground(PANEL_BACKGROUND_COLOR);
				label.setForeground(Color.BLACK);

				// Process yung click
				handleMouseClick(text);
			}

			@Override
			public void mouseReleased(MouseEvent e) {}

			@Override
			public void mousePressed(MouseEvent e) {}
		});

		return menuItem;
	}

	// Para ipakita yung dashboard view
	private void showDashboardView() {
		rightPanel.removeAll(); // Clear muna lahat

		// Create new dashboard kung wala pa
		if (dashboardView == null) {
			dashboardView = new DashboardView();
			// Initialize din yung controller nito
			new DashboardController(dashboardView, null);
		}
		dashboardView.setBounds(0, 0, 1000, 800);
		rightPanel.add(dashboardView);

		// Refresh yung panel
		rightPanel.revalidate();
		rightPanel.repaint();
	}

	// Para ipakita yung attendance view
	private void showAttendanceView() {
		rightPanel.removeAll(); // Clear muna

		// Add ulit yung title panel
		JPanel titlePanel = new JPanel();
		titlePanel.setBounds(0, 0, 1000, 70);
		titlePanel.setBackground(THEME_COLOR);
		titleLabel = new JLabel("ATTENDANCE MONITORING SYSTEM");
		titleLabel.setFont(TITLE_FONT);
		titleLabel.setForeground(Color.WHITE);
		titlePanel.add(titleLabel);

		// Add yung panels
		rightPanel.add(titlePanel);
		rightPanel.add(contentPanel);

		// Refresh din
		rightPanel.revalidate();
		rightPanel.repaint();
	}

	// Handle yung clicks sa menu items
	private void handleMouseClick(String menuItem) {
		switch (menuItem) {
		case "Dashboard": 
			showDashboardView();
			break;
		case "Attendance": 
			showAttendanceView();
			break;
		case "Reports": 
			showMessage(menuItem + " coming soon!", menuItem, JOptionPane.INFORMATION_MESSAGE);
			break;
		case "Statistics": 
			showMessage(menuItem + " coming soon!", menuItem, JOptionPane.INFORMATION_MESSAGE);
			break;
		case "Settings": 
			showMessage(menuItem + " coming soon!", menuItem, JOptionPane.INFORMATION_MESSAGE);
			break;
		default:
			throw new IllegalArgumentException("Unexpected value: " + menuItem);
		}
	}

	// Setup lahat ng fields sa form
	private void setupFormFields(JPanel contentPanel) {
		// Constants para sa layout
		final int LEFT_MARGIN = 50;
		final int FIELD_X = 200;
		final int START_Y = 5;
		final int SPACING = 50;

		// Main form panel
		JPanel formPanel = new JPanel(null);
		formPanel.setBounds(LEFT_MARGIN, START_Y, 900, 340);
		formPanel.setBackground(PANEL_BACKGROUND_COLOR);
		formPanel.setBorder(BorderFactory.createCompoundBorder(
				new LineBorder(new Color(200, 200, 200), 0),
				new EmptyBorder(20, 20, 20, 20)
				));

		// Labels para sa fields
		String[] labels = {
				"Attendee Name", 
				"Seat ID", 
				"Address", 
				"Date of Birth", 
				"Gender", 
				"Contact #", 
				"Email"
		};

		// Create lahat ng labels
		for (int i = 0; i < labels.length; i++) { 
			JLabel label = createStyledLabel(labels[i]);
			if (i == 0) {
				label.setBounds(20, 5, 150, 30);    
			}
			else {
				label.setBounds(20, i * SPACING, 150, 30);    
			}
			formPanel.add(label);
		}

		// Initialize lahat ng text fields
		nameField = createStyledTextField(FIELD_X - 50, 5);
		idField = createStyledTextField(FIELD_X - 50, SPACING);
		addressField = createStyledTextField(FIELD_X - 50, SPACING * 2);
		dobField = createStyledTextField(FIELD_X - 50, SPACING * 3);
		dobField.setText("dd-MM-yyyy");  // Placeholder
		dobField.setForeground(Color.GRAY);
		contactField = createStyledTextField(FIELD_X - 50, SPACING * 5);
		emailField = createStyledTextField(FIELD_X - 50, SPACING * 6);

		// Setup ng gender radio buttons
		maleRadio = new JRadioButton("Male");
		femaleRadio = new JRadioButton("Female");
		styleRadioButton(maleRadio);
		styleRadioButton(femaleRadio);

		maleRadio.setBounds(FIELD_X - 50, SPACING * 4, 80, 30);
		maleRadio.setBackground(PANEL_BACKGROUND_COLOR);
		femaleRadio.setBounds(FIELD_X + 40, SPACING * 4, 100, 30);
		femaleRadio.setBackground(PANEL_BACKGROUND_COLOR);

		// Group yung radio buttons
		genderGroup = new ButtonGroup();
		genderGroup.add(maleRadio);
		genderGroup.add(femaleRadio);

		formPanel.add(maleRadio);
		formPanel.add(femaleRadio);

		// Add lahat ng fields sa form
		formPanel.add(nameField);
		formPanel.add(idField);
		formPanel.add(addressField);
		formPanel.add(dobField);
		formPanel.add(contactField);
		formPanel.add(emailField);

		// Setup ng buttons panel
		JPanel buttonPanel = new JPanel();
		buttonPanel.setBounds(550, 30, 300, 200);
		buttonPanel.setLayout(new GridLayout(4, 1, 0, 8));
		buttonPanel.setBackground(PANEL_BACKGROUND_COLOR);

		// Create buttons with colors
		addButton = createStyledButton("Add Attendee", new Color(8, 186, 95));
		updateButton = createStyledButton("Update Attendee", new Color(245, 169, 38)); 
		resetButton = createStyledButton("Reset", new Color(77, 159, 244));
		deleteButton = createStyledButton("Delete Record", new Color(159, 42, 70));

		// Add buttons sa panel
		buttonPanel.add(addButton);
		buttonPanel.add(updateButton);
		buttonPanel.add(resetButton);
		buttonPanel.add(deleteButton);
		formPanel.add(buttonPanel);

		// Add attendance controls
		addAttendanceControls(formPanel);

		// Setup ng search panel
		JPanel searchPanel = new JPanel(null);
		searchPanel.setBounds(LEFT_MARGIN, 360, 900, 50);
		searchPanel.setBackground(Color.WHITE);
		searchPanel.setBorder(new LineBorder(new Color(200, 200, 200), 1));

		// Create search components
		searchField = createStyledTextField(10, 10);
		searchField.setPreferredSize(new Dimension(300, 30));
		searchButton = createStyledButton("Search by Seat ID", THEME_COLOR);

		searchField.setBounds(10, 10, 300, 30);
		searchButton.setBounds(320, 10, 200, 30);

		searchPanel.add(searchField);
		searchPanel.add(searchButton);

		// Add sa main panel
		contentPanel.add(formPanel);
		contentPanel.add(searchPanel);
	}

	// Para mag-setup ng mouse listener sa table
	private void setupTableMouseListener() {
		attendeeTable.addMouseListener(new MouseAdapter() {
			public void mouseClicked(MouseEvent evt) {
				// Pag may clinick na row, i-populate yung fields
				populateTextFiledsFromTableSelectedRow();
			}
		});
	}

	// Para kunin yung data ng selected row
	public String[] getSelectedRowData() {
		int row = attendeeTable.getSelectedRow();
		if (row != -1) { // Check kung may selected row
			String[] data = new String[tableModel.getColumnCount()];
			// Get lahat ng values sa row
			for (int i = 0; i < tableModel.getColumnCount(); i++) {
				Object value = tableModel.getValueAt(row, i);
				data[i] = value != null ? value.toString() : "";
			}
			return data;
		}
		return null;
	}

	// Para i-populate yung text fields base sa selected row
	private void populateTextFiledsFromTableSelectedRow() {
		String[] rowData = getSelectedRowData();
		if (rowData != null) {
			// Fill up lahat ng fields
			nameField.setText(rowData[0]);     // Name
			idField.setText(rowData[1]);       // Seat ID
			addressField.setText(rowData[2]);   // Address
			dobField.setText(rowData[3]);       // Date of Birth

			// Set yung gender radio button
			String gender = rowData[4];
			if (gender.equals("Male")) {
				maleRadio.setSelected(true);
			} else {
				femaleRadio.setSelected(true);
			}

			contactField.setText(rowData[5]);   // Contact
			emailField.setText(rowData[6]);     // Email

			// Set yung attendance status sa combo box
			String status = rowData[8];
			attendanceStatusCombo.setSelectedItem(status != null && !status.isEmpty() ?
					status : "PRESENT");

			// Update yung state ng buttons
			addButton.setEnabled(false);
			updateButton.setEnabled(true);
			deleteButton.setEnabled(true);
			setAttendanceMarkingEnabled(true);
		}
	}

	// Para i-reset yung form
	public void resetForm() {
		clearFields();
		addButton.setEnabled(true);
		updateButton.setEnabled(false);
		deleteButton.setEnabled(false);
		attendeeTable.clearSelection();
	}

	// Para mag-add ng listener sa update button
	public void addUpdateButtonListener(ActionListener listener) {
		updateButton.addActionListener(listener);
	}

	// Check kung nasa update mode
	public boolean isUpdateMode() {
		return !addButton.isEnabled() && updateButton.isEnabled();
	}

	// Set yung form sa update mode
	public void setUpdateMode(boolean updateMode) {
		addButton.setEnabled(!updateMode);
		updateButton.setEnabled(updateMode);
		deleteButton.setEnabled(updateMode);
		idField.setEditable(!updateMode); // Para di ma-edit yung ID pag nag-update
	}

	// Check kung may selected row
	public boolean isRowSelected() {
		return attendeeTable.getSelectedRow() != -1;
	}

	// Validate yung inputs bago mag-update
	public boolean validateInputsForUpdate() {
		if (getAtendeeName().isEmpty() || getAttendeeId().isEmpty() ||
				getAddress().isEmpty() || getDateOfBirth().isEmpty() ||
				getContact().isEmpty() || getEmail().isEmpty()) {
			showMessage("Please fill in all fields.", "Validation Error", JOptionPane.ERROR_MESSAGE);
			return false;
		}
		return true;
	}

	// Para i-handle yung error sa update
	public void handleUpdateError() {
		showMessage("Failed to update record", "Error", JOptionPane.ERROR_MESSAGE);
		resetForm();
	}

	// Para i-handle yung successful update
	public void handleUpdateSuccess() {
		showMessage("Record updated successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
		resetForm();
	}

	// Para i-setup yung functionality ng update
	public void setupUpdateFunctionality() {
		// Disable muna yung update at delete buttons
		updateButton.setEnabled(false);
		deleteButton.setEnabled(false);

		// Add listener para sa table selection
		attendeeTable.getSelectionModel().addListSelectionListener(e -> {
			if (!e.getValueIsAdjusting()) {
				boolean rowSelected = attendeeTable.getSelectedRow() != -1;
				// Enable/disable buttons base sa selection
				updateButton.setEnabled(rowSelected);
				deleteButton.setEnabled(rowSelected);
				addButton.setEnabled(!rowSelected);
			}
		});
	}

	// Setup ng main table
	private void setupTable(JPanel contentPanel) {
		// Columns ng table natin
		String[] columnNames = {
				"Attendee Name", "Seat ID", "Address", "Date of Birth", "Gender", 
				"Contact Name", "Email", "Last Attendance", "Status", 
				"Total Present", "Total Absent", "Total Late"
		};
		tableModel = new DefaultTableModel(columnNames, 0);
		attendeeTable = new JTable(tableModel);

		// Styling ng table
		attendeeTable.setFont(FIELD_FONT);
		attendeeTable.setRowHeight(25);
		attendeeTable.setGridColor(new Color(230, 230, 30));

		// Styling ng header
		JTableHeader header = attendeeTable.getTableHeader();
		header.setFont(new Font("Segoe UI", Font.BOLD, 12));
		header.setBackground(THEME_COLOR);
		header.setForeground(Color.WHITE);

		// Add sa scroll pane
		JScrollPane scrollPane = new JScrollPane(attendeeTable);
		scrollPane.setBounds(50, 420, 900, 250);
		scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

		contentPanel.add(scrollPane);
	}

	// Helper methods para sa UI components

	// Para gumawa ng styled label
	private JLabel createStyledLabel(String text) {
		JLabel label = new JLabel(text);
		label.setFont(LABEL_FONT);
		label.setForeground(new Color(70, 70, 70));
		return label;
	}

	// Para gumawa ng styled text field
	private JTextField createStyledTextField(int x, int y) {
		JTextField field = new JTextField();
		field.setBounds(x, y, 200, 30);
		field.setFont(FIELD_FONT);
		field.setBorder(BorderFactory.createCompoundBorder(
				new LineBorder(Color.LIGHT_GRAY, 1),
				new EmptyBorder(2, 5, 2, 5)
				));
		return field;
	}

	// Para gumawa ng styled button
	private JButton createStyledButton(String text, Color backgroundColor) {
		JButton button = new JButton(text);
		button.setFont(new Font("Segoe UI", Font.BOLD, 12));
		button.setForeground(Color.WHITE);
		button.setBackground(backgroundColor);
		button.setFocusPainted(false);
		button.setBorderPainted(false);
		button.setOpaque(true);
		button.setCursor(new Cursor(Cursor.HAND_CURSOR));
		button.setPreferredSize(new Dimension(300, 35));
		return button;
	}

	// Para i-style yung radio button
	private void styleRadioButton(JRadioButton radio) {
		radio.setFont(FIELD_FONT);
		radio.setForeground(Color.DARK_GRAY);
		radio.setBackground(Color.WHITE);
	}

	// Getters para sa form fields
	public String getAtendeeName() { return nameField.getText(); }
	public String getAttendeeId() { return idField.getText(); }
	public String getAddress() { return addressField.getText(); }
	public String getDateOfBirth() { return dobField.getText(); }
	public String getGender() { return maleRadio.isSelected() ? "Male" : "Female"; }
	public String getContact() { return contactField.getText(); }
	public String getEmail() { return emailField.getText(); }
	public String getSearchText() { return searchField.getText(); }
	public int getSelectedRow() { return attendeeTable.getSelectedRow(); }

	// Methods para sa form manipulation
	public void clearFields() {
		nameField.setText("");
		idField.setText("");
		addressField.setText("");
		dobField.setText("");
		genderGroup.clearSelection();
		contactField.setText("");
		emailField.setText("");
		searchField.setText("");
		attendanceStatusCombo.setSelectedItem("PRESENT");
	}

	// Methods para sa table manipulation
	public void addTableRow(String[] data) {
		tableModel.addRow(data);
	}

	public void removeTableRow(int row) {
		tableModel.removeRow(row);
	}

	public void clearTable() {
		tableModel.setRowCount(0);
	}

	public void highlightRow(int row) {
		attendeeTable.setRowSelectionInterval(row, row);
		attendeeTable.setSelectionBackground(Color.YELLOW);
		attendeeTable.setSelectionForeground(Color.BLACK);
	}

	// Getters para sa table components
	public JTable getAttendeeTable() {
		return attendeeTable;
	}

	public DefaultTableModel getTableModel() {
		return tableModel;
	}

	// Methods para mag-add ng listeners sa buttons
	public void addAddButtonListener(ActionListener listener) {
		addButton.addActionListener(listener);
	}

	public void addResetButtonListener(ActionListener listener) {
		resetButton.addActionListener(listener);
	}

	public void addDeleteButtonListener(ActionListener listener) {
		deleteButton.addActionListener(listener);
	}

	public void addSearchButtonListener(ActionListener listener) {
		searchButton.addActionListener(listener);
	}

	// Para magshow ng message dialogs
	public void showMessage(String message, String title, int messageType) {
		JOptionPane.showMessageDialog(this, message, title, messageType);
	}

}
