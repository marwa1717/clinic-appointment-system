/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.clinic_appointment_system;

/**
 *
 * @author ASUS
 */

public class Appointment {

    private int doctorId;

    private int patientId;

    private String date;

    private String time;

    public Appointment(
            int doctorId,
            int patientId,
            String date,
            String time) {

        this.doctorId = doctorId;

        this.patientId = patientId;

        this.date = date;

        this.time = time;
    }

    public int getDoctorId() {

        return doctorId;
    }

    public int getPatientId() {

        return patientId;
    }

    public String getDate() {

        return date;
    }

    public String getTime() {

        return time;
    }
}
