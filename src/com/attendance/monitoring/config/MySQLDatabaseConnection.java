package com.attendance.monitoring.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

//Pre dito yung connection sa MySQL database natin
public class MySQLDatabaseConnection {

	// Eto yung URL ng database, need yang mga parameters na yan para gumana ng maayos
	private static final String URL =
			"jdbc:mysql://localhost:3307/attendance_monitoring_db";

	// Default username lang, pwede mo palitan kung meron kang sariling credentials
	private static final String USERNAME = "root";

	// Default password din to, palitan mo na lang kung need
	private static final String PASSWORD = "root";

	// Dito natin store yung connection para di na need gumawa ng bago kada access
	private static Connection connection = null;

	// Method para makuha yung connection sa database
	public static Connection getMySQLConnection() {
		try {
			// Check muna kung wala pang connection or naclose na
			if (connection == null || connection.isClosed()) {
				// Load muna yung MySQL driver, need to promise
				Class.forName("com.mysql.cj.jdbc.Driver");

				// Tapos connect na gamit yung credentials natin
				connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
			}
		} catch (SQLException | ClassNotFoundException e) {
			// Pag may error, print na lang muna natin para makita kung ano problema
			e.printStackTrace();
		}
		// Return yung connection para magamit sa ibang parts ng system
		return connection;
	}
}
