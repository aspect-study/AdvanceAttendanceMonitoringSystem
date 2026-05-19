package com.attendance.monitoring.model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.attendance.monitoring.config.MySQLDatabaseConnection;
import com.attendance.monitoring.model.AttendeeBean;
import com.attendance.monitoring.view.AdvanceAttendanceView;

public class AdvanceAttendanceDAO {
	
	// Index ng seat ID sa table natin
	private static final int SEAT_ID_TABLE_COLUMN_INDEX = 1;

	// Method para mag-insert ng bagong attendee sa database
	public boolean insertAttendee(AttendeeBean attendee) {
	   // SQL query para sa pag-insert, may mga CASE statements para sa attendance counts
	   String insertQuery = "INSERT INTO attendees (attendee_name, attendee_id, address, " +
	           "date_of_birth, gender, contact, email, attendance_status, last_attendance, " +
	           "total_present, total_absent, total_late) VALUES " +
	           "(?, ?, ?, STR_TO_DATE(?, '%d-%m-%Y'), ?, ?, ?, ?, NOW(), " +
	           "CASE WHEN ? = 'PRESENT' THEN 1 ELSE 0 END, " + 
	           "CASE WHEN ? = 'ABSENT' THEN 1 ELSE 0 END, " +
	           "CASE WHEN ? = 'LATE' THEN 1 ELSE 0 END)";

	   try (Connection connection = MySQLDatabaseConnection.getMySQLConnection();
	        PreparedStatement preparedStatement = connection.prepareStatement(insertQuery)) {
	       
	       // Iset lahat ng values sa prepared statement
	       preparedStatement.setString(1, attendee.getName());
	       preparedStatement.setString(2, attendee.getAttendeeId());
	       preparedStatement.setString(3, attendee.getAddress());
	       preparedStatement.setString(4, attendee.getDateOfBirth());
	       preparedStatement.setString(5, attendee.getGender());
	       preparedStatement.setString(6, attendee.getContact());
	       preparedStatement.setString(7, attendee.getEmail());
	       preparedStatement.setString(8, attendee.getAttendanceStatus());
	       
	       // Need ulitin yung status para sa CASE statements sa query
	       preparedStatement.setString(9, attendee.getAttendanceStatus());
	       preparedStatement.setString(10, attendee.getAttendanceStatus());
	       preparedStatement.setString(11, attendee.getAttendanceStatus());

	       return preparedStatement.executeUpdate() > 0;
	   } catch (SQLException e) {
	       e.printStackTrace();
	       return false;
	   }
	}

	// Method para mag-update ng existing attendee sa database
	public boolean updateAttendee(AttendeeBean attendee, AdvanceAttendanceView attendanceView, int selectedRow) {
	   // SQL query para sa update, kasama na yung increment ng attendance counts
	   String updateQuery = "UPDATE attendees SET " +
	           "attendee_name=?, " +
	           "attendee_id=?, " +
	           "address=?, " +
	           "date_of_birth=STR_TO_DATE(?, '%d-%m-%Y'), " +
	           "gender=?, " +
	           "contact=?, " +
	           "email=?, " +
	           "last_attendance=NOW(), " +
	           "attendance_status=?, " +
	           "total_present = total_present + CASE WHEN ? = 'PRESENT' THEN 1 ELSE 0 END, " +
	           "total_absent = total_absent + CASE WHEN ? = 'ABSENT' THEN 1 ELSE 0 END, " +
	           "total_late = total_late + CASE WHEN ? = 'LATE' THEN 1 ELSE 0 END " +
	           "WHERE id=?";

	   // Kunin muna yung ID nung ie-update na row
	   String id = selectAttendee(String.valueOf(attendanceView.getTableModel().getValueAt(selectedRow, SEAT_ID_TABLE_COLUMN_INDEX)));
	   
	   try(Connection connection = MySQLDatabaseConnection.getMySQLConnection();
	       PreparedStatement preparedStatement = connection.prepareStatement(updateQuery)) {

	       // Iset lahat ng bagong values sa prepared statement
	       preparedStatement.setString(1, attendee.getName());
	       preparedStatement.setString(2, attendee.getAttendeeId());
	       preparedStatement.setString(3, attendee.getAddress());
	       preparedStatement.setString(4, attendee.getDateOfBirth());
	       preparedStatement.setString(5, attendee.getGender());
	       preparedStatement.setString(6, attendee.getContact());
	       preparedStatement.setString(7, attendee.getEmail());
	       preparedStatement.setString(8, attendee.getAttendanceStatus());
	       
	       // Ulitin yung status para sa CASE statements
	       preparedStatement.setString(9, attendee.getAttendanceStatus());
	       preparedStatement.setString(10, attendee.getAttendanceStatus());
	       preparedStatement.setString(11, attendee.getAttendanceStatus());
	       preparedStatement.setString(12, id);

	       return preparedStatement.executeUpdate() > 0;
	   } catch (SQLException e) {
	       e.printStackTrace();
	       return false;
	   }
	}
	
	// Para kunin yung current attendance status ng isang attendee
	public String getCurrentAttendanceStatus(String attendeeId) {
	   // Query para kunin yung status base sa ID
	   String query = "SELECT attendance_status FROM attendees WHERE attendee_id = ?";
	   try (Connection connection = MySQLDatabaseConnection.getMySQLConnection();
	        PreparedStatement stmt = connection.prepareStatement(query)) {

	       stmt.setString(1, attendeeId);
	       try (ResultSet rs = stmt.executeQuery()) {
	           // Check kung may result
	           if (rs.next()) {
	               return rs.getString("attendance_status");
	           }
	       }
	   } catch (SQLException e) {
	       e.printStackTrace();
	   }
	   // Pag walang nakita or may error, default to PRESENT
	   return "PRESENT";
	}

	// Para i-update yung attendance status at stats ng attendee
	public boolean updateAttendeeStatus(String attendeeId, String status) {
	   // Query para i-update yung status at increment yung tamang counter
	   String updateQuery = "UPDATE attendees SET " +
	           "last_attendance = NOW(), " +  // Update yung last attendance time
	           "attendance_status = ?, " +     // Set yung new status
	           // Increment lang yung counter kung match yung status
	           "total_present = CASE WHEN ? = 'PRESENT' THEN total_present + 1 ELSE total_present END, " +
	           "total_absent = CASE WHEN ? = 'ABSENT' THEN total_absent + 1 ELSE total_absent END, " +
	           "total_late = CASE WHEN ? = 'LATE' THEN total_late + 1 ELSE total_late END " +
	           "WHERE attendee_id = ?";

	   try (Connection connection = MySQLDatabaseConnection.getMySQLConnection();
	        PreparedStatement preparedStatement = connection.prepareStatement(updateQuery)) {

	       // Set yung status parameter para sa lahat ng CASE conditions
	       preparedStatement.setString(1, status);
	       preparedStatement.setString(2, status);
	       preparedStatement.setString(3, status);
	       preparedStatement.setString(4, status);
	       preparedStatement.setString(5, attendeeId);

	       return preparedStatement.executeUpdate() > 0;
	   } catch (SQLException e) {
	       e.printStackTrace();
	       return false;
	   }
	}
	
	// Para kunin yung attendance status ng attendee para sa araw na to
	public String getAttendeeStatus(String attendeeId) {
	   // Query para sa status, check lang yung for today
	   String query = "SELECT attendance_status FROM attendees " +
	                 "WHERE attendee_id = ? AND DATE(last_attendance) = CURDATE()";

	   try (Connection connection = MySQLDatabaseConnection.getMySQLConnection();
	        PreparedStatement preparedStatement = connection.prepareStatement(query)) {

	       preparedStatement.setString(1, attendeeId);

	       try (ResultSet rs = preparedStatement.executeQuery()) {
	           if (rs.next()) {
	               return rs.getString("attendance_status");
	           }
	       }
	   } catch (SQLException e) {
	       e.printStackTrace();
	   }
	   return null; // Pag walang attendance for today
	}

	// Check kung may na-record nang attendance for today
	public boolean isAttendanceMarkedToday(String attendeeId) {
	   // Simple query lang para check kung may record today
	   String query = "SELECT 1 FROM attendees " +
	                 "WHERE attendee_id = ? AND DATE(last_attendance) = CURDATE()";

	   try (Connection connection = MySQLDatabaseConnection.getMySQLConnection();
	        PreparedStatement preparedStatement = connection.prepareStatement(query)) {

	       preparedStatement.setString(1, attendeeId);

	       try (ResultSet rs = preparedStatement.executeQuery()) {
	           return rs.next(); // True kung may record, false kung wala
	       }
	   } catch (SQLException e) {
	       e.printStackTrace();
	       return false;
	   }
	}

	// Para kunin lahat ng attendees sa database
	public List<AttendeeBean> getAllAttendees() {
	   List<AttendeeBean> attendees = new ArrayList<>();
	   
	   // Complete query para sa lahat ng details ng attendee
	   String selectQuery = "SELECT " +
	           "attendee_name, " +
	           "attendee_id, " +
	           "address, " +
	           "DATE_FORMAT(date_of_birth, '%d-%m-%Y') as dob, " + // Format birth date
	           "gender, " +
	           "contact, " +
	           "email, " +
	           "DATE_FORMAT(last_attendance, '%Y-%m-%d %H:%i:%s') as last_attendance, " + // Format attendance time
	           "attendance_status, " +
	           "COALESCE(total_present, 0) as total_present, " + // Default to 0 kung null
	           "COALESCE(total_absent, 0) as total_absent, " +
	           "COALESCE(total_late, 0) as total_late " +
	           "FROM attendees " +
	           "ORDER BY attendee_name";

	   try (Connection connection = MySQLDatabaseConnection.getMySQLConnection();
	        PreparedStatement preparedStatement = connection.prepareStatement(selectQuery);
	        ResultSet resultSet = preparedStatement.executeQuery()) {

	       while (resultSet.next()) {
	           // Create new AttendeeBean for each row
	           AttendeeBean attendee = new AttendeeBean(
	                   resultSet.getString("attendee_name"),
	                   resultSet.getString("attendee_id"),
	                   resultSet.getString("address"),
	                   resultSet.getString("dob"),
	                   resultSet.getString("gender"),
	                   resultSet.getString("contact"),
	                   resultSet.getString("email")
	           );

	           // I-parse yung last attendance date kung may value
	           String lastAttendanceStr = resultSet.getString("last_attendance");
	           if (lastAttendanceStr != null) {
	               attendee.setLastAttendance(LocalDateTime.parse(
	                       lastAttendanceStr,
	                       DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
	               ));
	           }

	           // Set yung attendance details
	           attendee.setAttendanceStatus(resultSet.getString("attendance_status"));
	           attendee.setTotalPresent(resultSet.getInt("total_present"));
	           attendee.setTotalAbsent(resultSet.getInt("total_absent"));
	           attendee.setTotalLate(resultSet.getInt("total_late"));

	           attendees.add(attendee);
	       }
	   } catch (SQLException e) {
	       e.printStackTrace();
	   }
	   return attendees;
	}
	
	// Para makuha yung summary ng attendance stats ng lahat ng attendees
	public Map<String, Integer> getAttendanceStats() {
	   Map<String, Integer> stats = new HashMap<>();
	   
	   // Query para sa total count at breakdown ng attendance status
	   String query = "SELECT " +
	           "COUNT(*) as total, " +  // Total attendees
	           "SUM(CASE WHEN attendance_status = 'PRESENT' THEN 1 ELSE 0 END) as present, " +  // Total present
	           "SUM(CASE WHEN attendance_status = 'ABSENT' THEN 1 ELSE 0 END) as absent, " +    // Total absent
	           "SUM(CASE WHEN attendance_status = 'LATE' THEN 1 ELSE 0 END) as late " +         // Total late
	           "FROM attendees";

	   try (Connection connection = MySQLDatabaseConnection.getMySQLConnection();
	        PreparedStatement stmt = connection.prepareStatement(query);
	        ResultSet rs = stmt.executeQuery()) {

	       // Istore lahat ng counts sa map
	       if (rs.next()) {
	           stats.put("total", rs.getInt("total"));
	           stats.put("present", rs.getInt("present"));
	           stats.put("absent", rs.getInt("absent"));
	           stats.put("late", rs.getInt("late"));
	       }
	   } catch (SQLException e) {
	       e.printStackTrace();
	   }
	   return stats;
	}

	// Para mag-delete ng attendee sa database
	public boolean deleteAttendee(String attendeeId) {
	   // Simple delete query lang
	   String deleteQuery = "DELETE FROM attendees WHERE attendee_id = ?";
	   try(Connection connection = MySQLDatabaseConnection.getMySQLConnection();
	       PreparedStatement preparedStatement = connection.prepareStatement(deleteQuery)) {
	       
	       preparedStatement.setString(1, attendeeId);
	       return preparedStatement.executeUpdate() > 0; // True kung may na-delete
	   } catch (SQLException e) {
	       e.printStackTrace();
	       return false;
	   }
	}

	// Para kunin yung internal ID ng attendee base sa attendee_id
	public String selectAttendee(String attendeeId) {
	   String id = null;
	   // Query para kunin yung internal ID
	   String selectQuery = "SELECT id FROM attendees WHERE attendee_id = ?";
	   
	   try(Connection connection = MySQLDatabaseConnection.getMySQLConnection();
	       PreparedStatement preparedStatement = connection.prepareStatement(selectQuery)) {
	       
	       preparedStatement.setString(1, attendeeId);

	       try (ResultSet resultSet = preparedStatement.executeQuery()) {
	           // Kunin yung ID kung may nakita
	           if (resultSet.next()) {
	               id = resultSet.getString("id");
	           }
	       } catch (SQLException e) {
	           e.printStackTrace();
	       }
	   } catch (SQLException e) {
	       e.printStackTrace();
	   }
	   // Return blank string kung walang nakita
	   return id != null ? id : "";
	}
}
