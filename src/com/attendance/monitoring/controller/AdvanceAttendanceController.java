package com.attendance.monitoring.controller;

import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.JOptionPane;
import javax.swing.JTextField;

import com.attendance.monitoring.model.AttendeeBean;
import com.attendance.monitoring.model.dao.AdvanceAttendanceDAO;
import com.attendance.monitoring.view.AdvanceAttendanceView;

//Pre, eto yung controller para sa advance attendance system natin
public class AdvanceAttendanceController {

	// Yung mga important objects na need natin
	private AdvanceAttendanceView attendanceView;
	private AdvanceAttendanceDAO attendanceDAO;

	// Column index ng seat ID sa table natin, number 1 siya
	private static final int SEAT_ID_TABLE_COLUMN_INDEX = 1;

	// Constructor pre, dito natin iniinitialize lahat ng components
	public AdvanceAttendanceController(AdvanceAttendanceView attendanceView, AdvanceAttendanceDAO attendanceDAO) {
		this.attendanceView = attendanceView;
		this.attendanceDAO = attendanceDAO;

		// Setup natin lahat ng buttons para may functions sila
		attendanceView.addAddButtonListener(e -> addAttendee());
		attendanceView.addUpdateButtonListener(e -> handleUpdate());
		attendanceView.addResetButtonListener(e -> attendanceView.clearFields());
		attendanceView.addDeleteButtonListener(e -> deleteAttendee());
		attendanceView.addSearchButtonListener(e -> searchAttendee());

		// Para sa pag-mark ng attendance
		attendanceView.addMarkAttendanceButtonListener(e -> markAttendance());

		// Load na natin yung initial data tsaka setup
		attendanceView.setupUpdateFunctionality();
		loadAttendees();
	}

	// Dito yung main function para sa pag-mark ng attendance
	private void markAttendance() {
		int selectedRow = attendanceView.getSelectedRow();
		if (selectedRow >= 0) {
			// Kunin muna yung details nung selected na student
			String attendeeId = String.valueOf(attendanceView.getAttendeeTable()
					.getValueAt(selectedRow, SEAT_ID_TABLE_COLUMN_INDEX));
			String status = attendanceView.getSelectedAttendanceStatus();

			// Check muna kung na-mark na yung attendance for today
			if (attendanceDAO.isAttendanceMarkedToday(attendeeId)) {
				String currentStatus = attendanceDAO.getAttendeeStatus(attendeeId);
				// Tanong muna kung gusto i-update yung status
				int confirm = JOptionPane.showConfirmDialog(
						attendanceView,
						"Attendance was already marked as " + currentStatus + " today.\n" +
								"Do you want to update it to " + status + "?",
								"Attendance Already Marked",
								JOptionPane.YES_NO_OPTION,
								JOptionPane.WARNING_MESSAGE
						);

				if (confirm != JOptionPane.YES_OPTION) {
					return;
				}
			}

			// Try natin i-update yung status
			if (attendanceDAO.updateAttendeeStatus(attendeeId, status)) {
				// Reload yung table para updated
				loadAttendees();

				// Show success message kay user
				attendanceView.showMessage(
						String.format("Attendance marked as %s successfully", status),
						"Success",
						JOptionPane.INFORMATION_MESSAGE
						);

				// Reset lahat after successful update
				attendanceView.resetForm();
				attendanceView.setAttendanceMarkingEnabled(false);
			} else {
				// Pag may error, notify si user
				attendanceView.showMessage(
						"Failed to mark attendance. Please try again.",
						"Error",
						JOptionPane.ERROR_MESSAGE
						);
			}
		} else {
			// Pag walang selected na row
			attendanceView.showMessage(
					"Please select an attendee to mark attendance.",
					"Warning",
					JOptionPane.WARNING_MESSAGE
					);
		}
	}

	// Para sa pag-load ng lahat ng attendees sa table
	private void loadAttendees() {
		// Clear muna yung table bago mag-load ng new data
		attendanceView.clearTable();
		List<AttendeeBean> attendees = attendanceDAO.getAllAttendees();

		// Loop through each attendee para ilagay sa table
		for (AttendeeBean attendee : attendees) {
			// 12 columns tayo pre, kaya array size is 12
			String[] data = new String[12];

			// Lagay na natin yung basic info
			data[0] = attendee.getName();
			data[1] = attendee.getAttendeeId();
			data[2] = attendee.getAddress();
			data[3] = attendee.getDateOfBirth();
			data[4] = attendee.getGender();
			data[5] = attendee.getContact();
			data[6] = attendee.getEmail();

			// Tapos yung attendance info naman
			data[7] = attendee.getLastAttendance() != null ?
					attendee.getLastAttendance().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) :
						"";
			data[8] = attendee.getAttendanceStatus() != null ?
					attendee.getAttendanceStatus() :
						"";
			data[9] = String.valueOf(attendee.getTotalPresent());
			data[10] = String.valueOf(attendee.getTotalAbsent());
			data[11] = String.valueOf(attendee.getTotalLate());

			// Add na sa table yung row
			attendanceView.addTableRow(data);
		}
	}

	// Method para mag-add ng bagong attendee sa system
	private void addAttendee() {
	    // Check muna kung valid lahat ng input fields
	    if (validateInput()) {
	        // Gawa tayo ng bagong AttendeeBean object na may info galing sa view
	        AttendeeBean attendee = new AttendeeBean(
	            attendanceView.getAtendeeName(),
	            attendanceView.getAttendeeId(),
	            attendanceView.getAddress(),
	            attendanceView.getDateOfBirth(),
	            attendanceView.getGender(),
	            attendanceView.getContact(),
	            attendanceView.getEmail()
	        );

	        // Kunin yung status sa combo box tapos iset sa attendee
	        attendee.setAttendanceStatus(attendanceView.getSelectedAttendanceStatus());

	        // Try natin i-insert sa database
	        if (attendanceDAO.insertAttendee(attendee)) {
	            loadAttendees(); // I-refresh yung table para makita yung bagong entry
	            attendanceView.clearFields(); // Clear lahat ng fields
	            attendanceView.showMessage(
	                "Attendee added successfully",
	                "Success",
	                JOptionPane.INFORMATION_MESSAGE
	            );
	        } else {
	            // Pag may existing na with same ID, error message
	            attendanceView.showMessage(
	                "An attendee with this ID already exists.\nPlease use a different ID or update the existing record.",
	                "Error",
	                JOptionPane.ERROR_MESSAGE
	            );
	        }
	    }
	}

	// Method para mag-update ng existing attendee
	private void handleUpdate() {
	    // Check muna kung valid yung inputs for update
	    if (!attendanceView.validateInputsForUpdate()) {
	        return;
	    }

	    // Kunin yung selected row sa table
	    int selectedRow = attendanceView.getSelectedRow();
	    if (selectedRow != -1) {
	        // Kunin yung details ng attendee na i-update
	        String attendeeId = String.valueOf(attendanceView.getTableModel().getValueAt(selectedRow, SEAT_ID_TABLE_COLUMN_INDEX));
	        String newStatus = attendanceView.getSelectedAttendanceStatus();
	        String currentStatus = attendanceDAO.getCurrentAttendanceStatus(attendeeId);

	        // Pag iba yung new status sa current status, mag-confirm muna
	        if (!newStatus.equals(currentStatus)) {
	            int confirm = JOptionPane.showConfirmDialog(
	                attendanceView,
	                "Are you sure you want to change the attendance status from " +
	                currentStatus + " to " + newStatus + "?",
	                "Confirm Status Change",
	                JOptionPane.YES_NO_OPTION,
	                JOptionPane.WARNING_MESSAGE
	            );

	            // Pag hindi nag-yes, ibalik sa dating status
	            if (confirm != JOptionPane.YES_OPTION) {
	                attendanceView.resetAttendanceStatus(currentStatus);
	                return;
	            }
	        }

	        // Gawa ng updated AttendeeBean with new info
	        AttendeeBean attendee = new AttendeeBean(
	            attendanceView.getAtendeeName(),
	            attendanceView.getAttendeeId(),
	            attendanceView.getAddress(),
	            attendanceView.getDateOfBirth(),
	            attendanceView.getGender(),
	            attendanceView.getContact(),
	            attendanceView.getEmail()
	        );

	        // Iset yung bagong status
	        attendee.setAttendanceStatus(newStatus);

	        // I-update na sa database
	        if (attendanceDAO.updateAttendee(attendee, attendanceView, selectedRow)) {
	            loadAttendees(); // Refresh table para makita changes
	            attendanceView.handleUpdateSuccess(); // Clear forms at reset
	        } else {
	            attendanceView.handleUpdateError(); // Show error message
	        }
	    }
	}

	// Para mag-delete ng attendee sa system
	private void deleteAttendee() {
	   // Check muna kung may selected row
	   int selectedRow = attendanceView.getSelectedRow();
	   if (selectedRow >= 0) {
	       // Kunin yung ID nung ide-delete
	       String attendeeId = String.valueOf(attendanceView.getAttendeeTable().getValueAt(selectedRow, SEAT_ID_TABLE_COLUMN_INDEX));
	       // Try i-delete sa database
	       if (attendanceDAO.deleteAttendee(attendeeId)) {
	           attendanceView.removeTableRow(selectedRow);
	           attendanceView.showMessage("Attendee deleted successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
	       } else {
	           // Pag may error sa delete
	           attendanceView.showMessage("Failed to delete attendee.", "Error", JOptionPane.ERROR_MESSAGE);
	       }
	   }
	}

	// Para mag-search ng attendee gamit ID
	private void searchAttendee() {
	   String searchId = attendanceView.getSearchText();
	   // Loop through table rows para hanapin yung match
	   for (int row = 0; row < attendanceView.getTableModel().getRowCount(); row++) {
	       if ((searchId).equals(attendanceView.getTableModel().getValueAt(row, SEAT_ID_TABLE_COLUMN_INDEX))) {
	           attendanceView.highlightRow(row); // Highlight yung nakitang row
	           break;
	       }
	   }
	}

	// Check kung valid lahat ng input fields
	private boolean validateInput() {
	   // Kunin lahat ng values sa form
	   String name = attendanceView.getAtendeeName();
	   String attendeeId = attendanceView.getAttendeeId();
	   String address = attendanceView.getAddress();
	   String dateOfBirth = attendanceView.getDateOfBirth();
	   String contact = attendanceView.getContact();
	   String email = attendanceView.getEmail();

	   // Check kung may blank fields
	   if (name.isEmpty() || attendeeId.isEmpty() || address.isEmpty() ||
	           dateOfBirth.isEmpty() || contact.isEmpty() || email.isEmpty()) {
	       attendanceView.showMessage("Please fill in all fields.", "Error", JOptionPane.ERROR_MESSAGE);
	       return false;
	   }

	   // Check kung valid yung email format
	   if (!isValidEmail(email)) {
	       attendanceView.showMessage("Invalid email address.", "Error", JOptionPane.ERROR_MESSAGE);
	       return false;
	   }

	   // Check kung tama yung date format
	   if (!isValidDate(dateOfBirth)) {
	       attendanceView.showMessage("Invalid date of birth. Use the format 'dd-MM-yyyy'.",
	               "Error", JOptionPane.ERROR_MESSAGE);
	       return false;
	   }

	   // Check kung number lang yung contact
	   if (!isNumeric(contact)) {
	       attendanceView.showMessage("Invalid contact number. It should be numeric.",
	               "Error", JOptionPane.ERROR_MESSAGE);
	       return false;
	   }

	   return true;
	}

	// Helper method para check kung valid yung email format
	private boolean isValidEmail(String email) {
	   // Basic email validation gamit regex
	   return email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
	}

	// Helper method para check kung valid yung date format
	private boolean isValidDate(String date) {
	   try {
	       // Try i-parse yung date kung valid ba
	       SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
	       sdf.setLenient(false);
	       sdf.parse(date);
	       return true;
	   } catch (ParseException e) {
	       return false;
	   }
	}

	// Helper method para check kung number yung input
	private boolean isNumeric(String str) {
	   try {
	       // Try i-convert sa number
	       Double.parseDouble(str);
	       return true;
	   } catch (NumberFormatException e) {
	       return false;
	   }
	}
}
