
package com.mycompany.clinic_appointment_system;

import javax.swing.*;
import java.awt.*;
import java.time.*;
import java.util.ArrayList;
import java.util.Random;
import java.util.HashSet;
// ==========================
// Main Class
// ==========================
/*
public class ClinicAppointmentBooking {

    // list to store all appointments
    //static ArrayList<Appointment> list = new ArrayList<>();

    public static void main(String[] args) {

        // sample patients 
        Patient p1 = new Patient("Ali", 23, "010", "ali@mail.com");
        Patient p2 = new Patient("Mona", 25, "011", "mona@mail.com");

        // sample doctors
        Doctor d1 = new Doctor(1, 1, "Dr.Sara", "1990-01-01", "Cardiology");
        Doctor d2 = new Doctor(2, 2, "Dr.Ahmed", "1988-05-10", "Dermatology");

        // ---------------- GUI ----------------
        JFrame f = new JFrame("Clinic Booking System");
        f.setSize(350, 250);
        f.setLayout(new GridLayout(6, 2));

        JComboBox<Patient> pBox = new JComboBox<>(new Patient[]{p1, p2});
        JComboBox<Doctor> dBox = new JComboBox<>(new Doctor[]{d1, d2});

        JTextField dateField = new JTextField();
        JTextField timeField = new JTextField();
        JButton btn = new JButton("Book Appointment");

        // UI layout
        f.add(new JLabel("Patient")); f.add(pBox);
        f.add(new JLabel("Doctor")); f.add(dBox);
        f.add(new JLabel("Date (YYYY-MM-DD)")); f.add(dateField);
        f.add(new JLabel("Time (HH:MM)")); f.add(timeField);
        f.add(new JLabel(""));
        f.add(btn);

        // booking action
        btn.addActionListener(e -> {

            try {
                Patient p = (Patient) pBox.getSelectedItem();
                Doctor d = (Doctor) dBox.getSelectedItem();

                LocalDate date = LocalDate.parse(dateField.getText());
                LocalTime time = LocalTime.parse(timeField.getText());

                // check if date is in past
                if (date.isBefore(LocalDate.now())) {
                    JOptionPane.showMessageDialog(f, "Invalid Date!");
                    return;
                }

                boolean available = true;

                // check if doctor already booked
                for (Appointment a : list) {
                    if (a.getDoctor().equals(d) &&
                        a.getDate().equals(date) &&
                        a.getTime().equals(time) &&
                        a.getStatus().equals("Scheduled")) {

                        available = false;
                        break;
                    }
                }

                // result
                if (available) {
                    list.add(new Appointment(p, d, date, time));
                    JOptionPane.showMessageDialog(f, "Booked Successfully ✅");
                } else {
                    JOptionPane.showMessageDialog(f, "Time already taken ❌");
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(f, "Invalid input!");
            }
        });

        f.setVisible(true);
        f.setLocationRelativeTo(null);
    }
}

// ==========================
// Patient Class 
// ==========================
class Patient {

    private String Name;
    private int Age;
    private String Contact_Info_Number;
    private String Contact_Info_Email;
    private int patientId;

    public Patient(String Name, int Age, String Contact_Info_Number, String Contact_Info_Email) {
        this.Name = Name;
        this.Age = Age;
        this.Contact_Info_Number = Contact_Info_Number;
        this.Contact_Info_Email = Contact_Info_Email;
        this.patientId = generateRandomId();
    }

    // generate random 8-digit ID
    private int generateRandomId() {
        Random rand = new Random();
        return rand.nextInt(90000000) + 10000000;
    }

    // getters
    public String getName() { return Name; }

    // show only name in ComboBox
    public String toString() {
        return Name;
    }
}


// ==========================
// Doctor Class 
// ==========================
class Doctor {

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

    public String getSpecialty() { return specialty; }

    public ArrayList<Appointment> getAppointments() {
        return AppointmentDAO.getAppointmentsByDoctor(this.id);
    }
    
    public void addAppointment(String date, String time, String patientName) {
        Appointment a = new Appointment(this.id, date, time, patientName);
        AppointmentDAO.addAppointment(a);
    }

    @Override
    public String toString() {
        return name + " - " + specialty;
    }
}





// ==========================
// Appointment Class
// ==========================
class Appointment {
    private int doctorId;
    private String date;
    private String time;
    private String patientName;

    public Appointment(int doctorId, String date, String time, String patientName) {
        this.doctorId = doctorId;
        this.date = date;
        this.time = time;
        this.patientName = patientName;
    }

    public int getDoctorId() { return doctorId; }
    public String getDate() { return date; }
    public String getTime() { return time; }
    public String getPatientName() { return patientName; }
}
    }
*/
    


public class ClinicAppointmentBooking {

    static ArrayList<Appointment> list =
            new ArrayList<>();

    public static void main(String[] args) {

        Patient p1 =
                new Patient(
                        "Ali",
                        23,
                        "010",
                        "ali@mail.com"
                );

        Doctor d1 =
                new Doctor(
                        1,
                        1,
                        "Dr. Sara",
                        "1990-01-01",
                        "Cardiology"
                );

        JFrame f =
                new JFrame(
                        "Clinic Booking System");

        f.setSize(500,300);

        f.setLayout(
                new GridLayout(6,2));

        JComboBox<Patient> pBox =
                new JComboBox<>(
                        new Patient[]{p1});

        JComboBox<Doctor> dBox =
                new JComboBox<>(
                        new Doctor[]{d1});

        JTextField dateField =
                new JTextField();

        JTextField timeField =
                new JTextField();

        JButton btn =
                new JButton(
                        "Book Appointment");

        f.add(new JLabel("Patient"));
        f.add(pBox);

        f.add(new JLabel("Doctor"));
        f.add(dBox);

        f.add(new JLabel("Date"));
        f.add(dateField);

        f.add(new JLabel("Time"));
        f.add(timeField);

        f.add(new JLabel(""));
        f.add(btn);

        btn.addActionListener(e -> {

            try {

                Patient p =
                        (Patient)
                        pBox.getSelectedItem();

                Doctor d =
                        (Doctor)
                        dBox.getSelectedItem();

                boolean available = true;

                for (Appointment a : list) {

                    if (

                        a.getDoctorId()
                        == d.getId()

                        &&

                        a.getDate().equals(
                                dateField.getText())

                        &&

                        a.getTime().equals(
                                timeField.getText())
                    ) {

                        available = false;

                        break;
                    }
                }

                if (available) {

                    Appointment newApp =
                    new Appointment(

                            d.getId(),

                            p.getPatientId(),

                            dateField.getText(),

                            timeField.getText()
                    );

                    list.add(newApp);

                    JOptionPane.showMessageDialog(
                            f,
                            "Booked Successfully ✅");

                } else {

                    JOptionPane.showMessageDialog(
                            f,
                            "Time already taken ❌");
                }

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                        f,
                        "Invalid Input ❌");
            }
        });

        f.setLocationRelativeTo(null);

        f.setVisible(true);
    }
}