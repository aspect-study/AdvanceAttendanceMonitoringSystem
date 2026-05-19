package com.attendance.monitoring.model;

import java.time.LocalDateTime;

//Bean class para sa info ng attendee
public class AttendeeBean {

	// Basic info ng attendee
	private String name;          // Pangalan
	private String attendeeId;    // ID number
	private String address;       // Address
	private String dateOfBirth;   // Birthday
	private String gender;        // Gender
	private String contact;       // Contact number
	private String email;         // Email address

	// Attendance-related info
	private LocalDateTime lastAttendance;  // Last time ng attendance
	private String attendanceStatus;       // Current status (PRESENT/ABSENT/LATE)
	private int totalPresent;             // Total times na present
	private int totalAbsent;              // Total times na absent
	private int totalLate;                // Total times na late
	private LocalDateTime createdAt;       // Kelan ginawa yung record
	private LocalDateTime updatedAt;       // Kelan last na-update

	// Constructor para sa basic info
	public AttendeeBean(String name, String attendeeId, String address, String dateOfBirth,
			String gender, String contact, String email) {
		this.name = name;
		this.attendeeId = attendeeId;
		this.address = address;
		this.dateOfBirth = dateOfBirth;
		this.gender = gender;
		this.contact = contact;
		this.email = email;
	}

	// Getters at Setters para sa lahat ng fields
	// Basic info getters/setters
	public String getName() { return name; }
	public void setName(String name) { this.name = name; }
	public String getAttendeeId() { return attendeeId; }
	public void setAttendeeId(String attendeeId) { this.attendeeId = attendeeId; }
	public String getAddress() { return address; }
	public void setAddress(String address) { this.address = address; }
	public String getDateOfBirth() { return dateOfBirth; }
	public void setDateOfBirth(String dateOfBirth) { this.dateOfBirth = dateOfBirth; }
	public String getGender() { return gender; }
	public void setGender(String gender) { this.gender = gender; }
	public String getContact() { return contact; }
	public void setContact(String contact) { this.contact = contact; }
	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }

	// Attendance info getters/setters
	public LocalDateTime getLastAttendance() { return lastAttendance; }
	public void setLastAttendance(LocalDateTime lastAttendance) { this.lastAttendance = lastAttendance; }

	public String getAttendanceStatus() { return attendanceStatus; }
	public void setAttendanceStatus(String attendanceStatus) { this.attendanceStatus = attendanceStatus; }

	// Attendance counts getters/setters
	public int getTotalPresent() { return totalPresent; }
	public void setTotalPresent(int totalPresent) { this.totalPresent = totalPresent; }

	public int getTotalAbsent() { return totalAbsent; }
	public void setTotalAbsent(int totalAbsent) { this.totalAbsent = totalAbsent; }

	public int getTotalLate() { return totalLate; }
	public void setTotalLate(int totalLate) { this.totalLate = totalLate; }

	// Timestamp getters/setters
	public LocalDateTime getCreatedAt() { return createdAt; }
	public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

	public LocalDateTime getUpdatedAt() { return updatedAt; }
	public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
