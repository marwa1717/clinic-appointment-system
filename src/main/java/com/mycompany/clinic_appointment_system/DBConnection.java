package com.mycompany.clinic_appointment_system;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
        "jdbc:sqlite:C:/Users/lenovo/OneDrive/Documents/NetBeansProjects/Clinic_Appointment_System_UP6/Clinic_Appointment_System_UP6/Clinic_Appointment_System_UP3/Clinic_Appointment_System_UP3/clinic2.db";

    private static Connection sharedCon = null;

    public static Connection connect() {
        try {
            if (sharedCon == null || sharedCon.isClosed()) {
                sharedCon = DriverManager.getConnection(URL);
                sharedCon.setAutoCommit(true);
                System.out.println("DATABASE WORKING");
            }
            return sharedCon;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}