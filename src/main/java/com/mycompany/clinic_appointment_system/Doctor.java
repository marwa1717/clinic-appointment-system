package com.mycompany.clinic_appointment_system;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Other/File.java to edit this template
 */

/**
 *
 * @author NADEEN
 */

// ==========================
// Doctor Class 
// ==========================
import java.util.ArrayList;
public class Doctor {

     /*private String name;
    private String specialty;

    private static ArrayList<Doctor> doctorList = new ArrayList<Doctor>();

    public Doctor(String name, String specialty) {
        this.name = name;
        this.specialty = specialty;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }

    public static boolean addDoctor(String name, String specialty) {
        if (name == null || name.trim().isEmpty()) return false;
        if (specialty == null || specialty.trim().isEmpty()) return false;
        doctorList.add(new Doctor(name.trim(), specialty.trim()));
        return true;
    }

    public static ArrayList<Doctor> getAllDoctors() {
        return doctorList;
    }

    public static ArrayList<Doctor> searchByName(String keyword) {
        ArrayList<Doctor> results = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty()) return results;
        String lower = keyword.toLowerCase().trim();
        for (Doctor d : doctorList) {
            if (d.getName().toLowerCase().contains(lower)) results.add(d);
        }
        return results;
    }

    public static ArrayList<Doctor> searchBySpecialty(String specialty) {
        ArrayList<Doctor> results = new ArrayList<>();
        if (specialty == null || specialty.trim().isEmpty()) return results;
        String lower = specialty.toLowerCase().trim();
        for (Doctor d : doctorList) {
            if (d.getSpecialty().toLowerCase().contains(lower)) results.add(d);
        }
        return results;
    }

    public static boolean removeDoctor(int index) {
        if (index < 0 || index >= doctorList.size()) return false;
        doctorList.remove(index);
        return true;
    }

    public static int getTotalDoctors() {
        return doctorList.size();
    }

    public static void loadSampleData() {
        addDoctor("Dr. Ahmed Hassan",  "Cardiology");
        addDoctor("Dr. Sara Mohamed",  "Neurology");
        addDoctor("Dr. Omar Khaled",   "Orthopedics");
        addDoctor("Dr. Nour El-Din",   "Pediatrics");
        addDoctor("Dr. Hana Mahmoud",  "Dermatology");
        addDoctor("Dr. Youssef Ali",   "General Surgery");
        addDoctor("Dr. Rana Ibrahim",  "Gynecology");
        addDoctor("Dr. Tarek Mostafa", "Ophthalmology");
    }

    @Override
    public String toString() {
        return name + " - " + specialty;
    }*/


    private int id;
    private int userId;
    private String dob;
    private String name;
    private String specialty;

    public Doctor(int id, int userId, String name, String dob, String specialty) {
    this.id = id;
    this.userId = userId;
    this.name = name;
    this.dob = dob;
    this.specialty = specialty;
}

    public int getId() { return id; }

    public String getName() { return name; }

    public int getUserId() {
        return userId;
    }

    public String getDob() {
        return dob;
    }

    public String getSpecialty() { return specialty; }

    public ArrayList<Appointment> getAppointments() {
        return AppointmentDAO.getAppointmentsByDoctor(this.id);
    }
    
    /*public void addAppointment(String date, String time, String patientName) {
        Appointment a = new Appointment(this.id, date, time, patientName);
        AppointmentDAO.addAppointment(a);
    }*/

    @Override
    public String toString() {
        return name + " - " + specialty;
    }
}

