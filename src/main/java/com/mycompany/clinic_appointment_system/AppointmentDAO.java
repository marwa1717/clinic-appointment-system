/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.clinic_appointment_system;

import java.sql.*;
import java.util.ArrayList;

public class AppointmentDAO {

    public static void addAppointment(
            Appointment a) {

        try {

            Connection conn =
                    DBConnection.connect();

            String sql =
            "INSERT INTO appointments(Doctor_Id, Patient_Id, Date, Time) VALUES(?,?,?,?)";

            PreparedStatement pst =
                    conn.prepareStatement(sql);

            pst.setInt(1,
                    a.getDoctorId());

            pst.setInt(2,
                    a.getPatientId());

            pst.setString(3,
                    a.getDate());

            pst.setString(4,
                    a.getTime());

            pst.executeUpdate();

        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    public static boolean isBooked(
            int doctorId,
            String date,
            String time) {

        try {

            Connection conn =
                    DBConnection.connect();

            String sql =
            "SELECT * FROM appointments WHERE Doctor_Id=? AND Date=? AND Time=?";

            PreparedStatement pst =
                    conn.prepareStatement(sql);

            pst.setInt(1,doctorId);

            pst.setString(2,date);

            pst.setString(3,time);

            ResultSet rs =
                    pst.executeQuery();

            return rs.next();

        } catch (Exception e) {

            e.printStackTrace();
        }

        return false;
    }

    public static ArrayList<Appointment>
    getAppointmentsByDoctor(int doctorId) {

        ArrayList<Appointment> list =
                new ArrayList<>();

        try {

            Connection conn =
                    DBConnection.connect();

            String sql =
            "SELECT * FROM appointments WHERE Doctor_Id=?";

            PreparedStatement pst =
                    conn.prepareStatement(sql);

            pst.setInt(1,doctorId);

            ResultSet rs =
                    pst.executeQuery();

            while (rs.next()) {

                list.add(

                    new Appointment(

                        rs.getInt("Doctor_Id"),

                        rs.getInt("Patient_Id"),

                        rs.getString("Date"),

                        rs.getString("Time")
                    )
                );
            }

        } catch (Exception e) {

            e.printStackTrace();
        }

        return list;
    }
}