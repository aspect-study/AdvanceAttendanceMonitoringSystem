package com.attendance.monitoring.model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.attendance.monitoring.config.MySQLDatabaseConnection;

public class DashboardDAO {

	public Map<String, Integer> getDashboardStats() {
		Map<String, Integer> stats = new HashMap<>();
		String query = "SELECT " +
				"(SELECT COUNT(*) FROM attendees) as total_attendees, " +
				"(SELECT COUNT(*) FROM attendees WHERE DATE(last_attendance) = CURDATE() " +
				"AND attendance_status = 'PRESENT') as present_today, " +
				"(SELECT COUNT(*) FROM attendees WHERE DATE(last_attendance) = CURDATE() " +
				"AND attendance_status = 'ABSENT') as absent_today, " +
				"(SELECT COUNT(*) FROM attendees WHERE DATE(last_attendance) = CURDATE() " +
				"AND attendance_status = 'LATE') as late_today";

		try (Connection connection = MySQLDatabaseConnection.getMySQLConnection();
				PreparedStatement stmt = connection.prepareStatement(query);
				ResultSet rs = stmt.executeQuery()) {

			if (rs.next()) {
				stats.put("totalAttendees", rs.getInt("total_attendees"));
				stats.put("presentToday", rs.getInt("present_today"));
				stats.put("absentToday", rs.getInt("absent_today"));
				stats.put("lateToday", rs.getInt("late_today"));
			}
		} catch (SQLException e) {
			e.printStackTrace();
			// Initialize with zeros in case of error
			stats.put("totalAttendees", 0);
			stats.put("presentToday", 0);
			stats.put("absentToday", 0);
			stats.put("lateToday", 0);
		}
		return stats;
	}

	public List<Map<String, String>> getRecentActivity(int limit) {
		List<Map<String, String>> activities = new ArrayList<>();
		String query = "SELECT a.attendee_name, a.attendance_status, a.last_attendance " +
				"FROM attendees a " +
				"WHERE a.last_attendance IS NOT NULL " +
				"ORDER BY a.last_attendance DESC LIMIT ?";

		try (Connection connection = MySQLDatabaseConnection.getMySQLConnection();
				PreparedStatement stmt = connection.prepareStatement(query)) {

			stmt.setInt(1, limit);

			try (ResultSet rs = stmt.executeQuery()) {
				DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
				while (rs.next()) {
					Map<String, String> activity = new HashMap<>();
					activity.put("name", rs.getString("attendee_name"));
					activity.put("status", rs.getString("attendance_status"));
					Timestamp timestamp = rs.getTimestamp("last_attendance");
					activity.put("timestamp", timestamp != null ? 
							timestamp.toLocalDateTime().format(formatter) : "N/A");
					activities.add(activity);
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return activities;
	}
}
