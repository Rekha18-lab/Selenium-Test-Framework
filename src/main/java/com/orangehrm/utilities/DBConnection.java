package com.orangehrm.utilities;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Map;

public class DBConnection {
	
	private static final String DB_URL= "jdbc:mysql://localhost/3306/orangehrm";
	public static final String DB_USERNAME= "root";
	public static final String DB_PASSWORD= " ";
	
	public static Connection getDBConnection() {
		try {
			System.out.println("Stating DB Connection............");
			Connection conn= DriverManager.getConnection(DB_URL,DB_USERNAME,DB_PASSWORD);
			System.out.println("DB Connection successful....");
			return conn;
		} catch (SQLException e) {
			System.out.println("Error while establishing DB Connection");
			e.printStackTrace();
			return null;
		}
		
	}

	//public static Map<String, String> getEmployeeDetails(String employee_id){
		//String query= "SELECT emp_firstname, emp_middle_name,emp_lastname FROM hs_hr_employee WHERE emp_id="+employee_id;
		//resume 8:08:00 video from Automation testing insider
		
	}
//}
