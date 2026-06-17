package com.mycompany.clinic_appointment_system;
import java.sql.*;
import java.util.ArrayList;

public class DoctorsDAO {
    
    // ✅ موجودة بالفعل
    public static ArrayList<Doctor> getAllDoctors() {
        ArrayList<Doctor> list = new ArrayList<>();
        String sql = "SELECT * FROM doctors";
        try (Connection conn = DBConnection.connect();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
               Doctor d = new Doctor(
    rs.getInt("Doctor_Id"),    
    rs.getInt("user_id"),
    rs.getString("Name"),      
    rs.getString("DOB"),       
    rs.getString("Specialty") 
);
                list.add(d);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // ✅ إضافة دكتور
    public static boolean addDoctor(String name, String dob, String specialty) {
        String sql = "INSERT INTO doctors(name, dob, specialty) VALUES(?,?,?)";
        try (Connection conn = DBConnection.connect();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            conn.setAutoCommit(false);
            pst.setString(1, name);
            pst.setString(2, dob);
            pst.setString(3, specialty);
            int rows = pst.executeUpdate();
            conn.commit();
            conn.setAutoCommit(true);
            return rows > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ✅ حذف دكتور
public static boolean deleteDoctor(int id) {
    String sql = "DELETE FROM doctors WHERE Doctor_Id=?"; // ✅ كان id غلط
    try (Connection conn = DBConnection.connect();
         PreparedStatement pst = conn.prepareStatement(sql)) {
        conn.setAutoCommit(false);
        pst.setInt(1, id);
        int rows = pst.executeUpdate();
        conn.commit();
        conn.setAutoCommit(true);
        return rows > 0;
    } catch (Exception e) {
        e.printStackTrace();
        return false;
    }
}
}