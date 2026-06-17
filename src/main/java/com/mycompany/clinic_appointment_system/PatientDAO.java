package com.mycompany.clinic_appointment_system;

import java.sql.*;
import java.util.ArrayList;

public class PatientDAO {

    public static ArrayList<Patient> getAllPatients() {

        ArrayList<Patient> list = new ArrayList<>();

        String sql = "SELECT * FROM patient";

        try (

                Connection conn =
                        DBConnection.connect();

                PreparedStatement pst =
                        conn.prepareStatement(sql);

                ResultSet rs =
                        pst.executeQuery()

        ) {

            while (rs.next()) {

                Patient p = new Patient(

                        rs.getString("Name"),

                        rs.getInt("Age"),

                        rs.getString("Contact_Number"),

                        rs.getString("Email")
                );

                p.setPatientId(
                        rs.getInt("Patient_Id"));

                p.setHealthComment(
                        rs.getString(
                                "health_comment"));

                list.add(p);
            }

        } catch (Exception e) {

            e.printStackTrace();
        }

        return list;
    }

    public static void addPatient(Patient p) {

        String sql =
        "INSERT INTO patient(Name, Age, Contact_Number, Email, health_comment) VALUES(?,?,?,?,?)";

        try (

                Connection conn =
                        DBConnection.connect();

                PreparedStatement pst =
                        conn.prepareStatement(sql)

        ) {

            pst.setString(1,
                    p.getName());

            pst.setInt(2,
                    p.getAge());

            pst.setString(3,
                    p.getContact_Info_Number());

            pst.setString(4,
                    p.getContact_Info_Email());

            pst.setString(5,
                    p.getHealthComment());

            pst.executeUpdate();

            System.out.println(
                    "INSERT SUCCESS ✅");

        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    public static void deletePatient(int id) {

        String sql =
        "DELETE FROM patient WHERE Patient_Id=?";

        try (

                Connection conn =
                        DBConnection.connect();

                PreparedStatement pst =
                        conn.prepareStatement(sql)

        ) {

            pst.setInt(1,id);

            pst.executeUpdate();

        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    public static void updatePatient(Patient p) {

        String sql =
        "UPDATE patient SET Name=?, Age=?, Contact_Number=?, Email=?, health_comment=? WHERE Patient_Id=?";

        try (

                Connection conn =
                        DBConnection.connect();

                PreparedStatement pst =
                        conn.prepareStatement(sql)

        ) {

            pst.setString(1,
                    p.getName());

            pst.setInt(2,
                    p.getAge());

            pst.setString(3,
                    p.getContact_Info_Number());

            pst.setString(4,
                    p.getContact_Info_Email());

            pst.setString(5,
                    p.getHealthComment());

            pst.setInt(6,
                    p.getPatientId());

            pst.executeUpdate();

            System.out.println(
                    "UPDATE SUCCESS ✅");

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}