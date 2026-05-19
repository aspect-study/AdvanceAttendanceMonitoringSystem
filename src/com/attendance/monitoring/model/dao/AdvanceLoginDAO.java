package com.attendance.monitoring.model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.attendance.monitoring.config.MySQLDatabaseConnection;

public class AdvanceLoginDAO {
	
	// Para mag-check kung valid yung login credentials
	public boolean validateLogin(String username, String password) {
	   // Query para check kung may matching user sa database
	   String query = "SELECT * FROM users WHERE username = ? AND password = ?";
	   try (Connection connection = MySQLDatabaseConnection.getMySQLConnection();
	        PreparedStatement stmt = connection.prepareStatement(query)) {
	       
	       // Set yung username at password sa query
	       stmt.setString(1, username);
	       stmt.setString(2, password);

	       try (ResultSet rs = stmt.executeQuery()) {
	           return rs.next(); // True kung may nakita, false kung wala
	       }
	   } catch (SQLException e) {
	       e.printStackTrace();
	       return false; // Return false kung may error
	   }
	}
}
