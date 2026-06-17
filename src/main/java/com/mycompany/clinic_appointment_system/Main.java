package com.mycompany.clinic_appointment_system;

import java.sql.Connection;

public class Main {

    public static void main(String args[]) {

        try {
            

            // test DB connection
            Connection conn = DBConnection.connect();

            if (conn != null) {
                System.out.println("DATABASE WORKING");
                conn.close(); // 
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        
       
        // open GUI
        
        java.awt.EventQueue.invokeLater(() -> {
            new SignUpGUI().setVisible(true);
        });
    }
}