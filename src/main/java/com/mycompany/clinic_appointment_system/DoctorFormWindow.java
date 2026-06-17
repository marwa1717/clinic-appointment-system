/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Other/File.java to edit this template
 */
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Other/File.java to edit this template
 */
package com.mycompany.clinic_appointment_system;

import javax.swing.*;
import java.awt.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;

public class DoctorFormWindow extends JFrame {

    JSplitPane splitPane;

    JPanel formPanel = new JPanel();
    JPanel tablePanel = new JPanel();

    DefaultTableModel model = new DefaultTableModel();

    JTable table = new JTable(model);

    JTextField txtName      = new JTextField(10);
    JTextField txtDOB       = new JTextField(10);
    JTextField txtSpecialty = new JTextField(10);

    JCheckBox sun = new JCheckBox("Sun");
    JCheckBox mon = new JCheckBox("Mon");
    JCheckBox tue = new JCheckBox("Tue");
    JCheckBox wed = new JCheckBox("Wed");
    JCheckBox thu = new JCheckBox("Thu");
    JCheckBox fri = new JCheckBox("Fri");
    JCheckBox sat = new JCheckBox("Sat");

    String[] times = {
            "09:00 AM","09:30 AM",
            "10:00 AM","10:30 AM",
            "11:00 AM","11:30 AM",
            "12:00 PM","12:30 PM",
            "01:00 PM","01:30 PM",
            "02:00 PM","02:30 PM",
            "03:00 PM","03:30 PM",
            "04:00 PM","04:30 PM",
            "05:00 PM","05:30 PM",
            "06:00 PM","06:30 PM",
            "07:00 PM","07:30 PM",
            "08:00 PM","08:30 PM",
            "09:00 PM","09:30 PM",
            "10:00 PM",
    };

    JComboBox<String> startBox = new JComboBox<>(times);
    JComboBox<String> endBox   = new JComboBox<>(times);

    // ── shared colors ──────────────────────────────────────
    private static final Color BG          = new Color(245, 247, 252);
    private static final Color CARD_BG     = Color.WHITE;
    private static final Color CARD_BORDER = new Color(220, 225, 235);
    private static final Color ACCENT_BLUE = new Color(102, 126, 234);
    private static final Color ACCENT_GREEN= new Color( 76, 175,  80);
    private static final Color ACCENT_RED  = new Color(239,  83,  80);
    private static final Color LABEL_COLOR = new Color(130, 140, 160);
    private static final Color TEXT_DARK   = new Color( 40,  50,  70);

    public DoctorFormWindow(JFrame parent, int userId) {

        setTitle("Doctors Dashboard");
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ── HEADER ─────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(ACCENT_BLUE);
        header.setPreferredSize(new Dimension(100, 70));

        JLabel title = new JLabel("  Doctors  ");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // ── TABLE ──────────────────────────────────────────
        model.addColumn("ID");
        model.addColumn("Name");
        model.addColumn("DOB");
        model.addColumn("Specialty");
        model.addColumn("Days");
        model.addColumn("Start");
        model.addColumn("End");

        table.setModel(model);
        table.setRowHeight(35);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(220, 230, 255));

        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 15));
        table.getTableHeader().setBackground(new Color(63, 81, 181));
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setPreferredSize(new Dimension(100, 42));

        JScrollPane scroll = new JScrollPane(table);
        tablePanel.setLayout(new BorderLayout());
        tablePanel.setBackground(new Color(245, 247, 250));
        tablePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        tablePanel.add(scroll, BorderLayout.CENTER);

        buildForm();

        splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                formPanel,
                tablePanel
        );
        splitPane.setDividerLocation(360);
        splitPane.setDividerSize(3);
        splitPane.setBorder(null);
        add(splitPane);

        loadDoctors();
        setVisible(true);
    }

    // ── helpers ────────────────────────────────────────────

    private JPanel createCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(CARD_BORDER, 1, true),
            BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        return card;
    }

    private JLabel createSectionLabel(String text) {
        JLabel lbl = new JLabel(text.toUpperCase());
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lbl.setForeground(LABEL_COLOR);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private void styleInput(JTextField tf) {
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tf.setBackground(CARD_BG);
        tf.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        tf.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void styleCombo(JComboBox<String> cb) {
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cb.setBackground(CARD_BG);
        cb.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        cb.setAlignmentX(Component.LEFT_ALIGNMENT);
        startBox.setPreferredSize(new Dimension(150, 50));
        endBox.setPreferredSize(new Dimension(150, 50));
    }

    private JButton createActionButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setPreferredSize(new Dimension(200, 42));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void buildForm() {

        formPanel.setPreferredSize(new Dimension(360, 700));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 18, 20, 18));
        formPanel.setBackground(BG);
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));

        // configure inputs
        styleInput(txtName);
        styleInput(txtDOB);
        styleInput(txtSpecialty);
        styleCombo(startBox);
        styleCombo(endBox);

        // style checkboxes
        Font cbFont = new Font("Segoe UI", Font.BOLD, 13);
        Color cbFg  = TEXT_DARK;
        for (JCheckBox cb : new JCheckBox[]{sun, mon, tue, wed, thu, fri, sat}) {
            cb.setFont(cbFont);
            cb.setForeground(cbFg);
            cb.setBackground(CARD_BG);
            cb.setFocusPainted(false);
        }

        // ─── CARD: Name ───────────────────────────────────
        JPanel nameCard = createCard();
        nameCard.add(createSectionLabel("Doctor Name"));
        nameCard.add(Box.createVerticalStrut(8));
        nameCard.add(txtName);

        // ─── CARD: Date of Birth ──────────────────────────
        JPanel dobCard = createCard();
        dobCard.add(createSectionLabel("Date of Birth  (DD-MM-YYYY)"));
        dobCard.add(Box.createVerticalStrut(8));
        dobCard.add(txtDOB);

        // ─── CARD: Specialty ──────────────────────────────
        JPanel specCard = createCard();
        specCard.add(createSectionLabel("Specialty"));
        specCard.add(Box.createVerticalStrut(8));
        specCard.add(txtSpecialty);

        // ─── CARD: Working Days ───────────────────────────
        JPanel daysCard = createCard();
        daysCard.add(createSectionLabel("Working Days"));
        daysCard.add(Box.createVerticalStrut(8));

        JPanel daysRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        daysRow.setBackground(CARD_BG);
        daysRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (JCheckBox cb : new JCheckBox[]{sun, mon, tue, wed, thu, fri, sat}) {
            daysRow.add(cb);
        }
        daysCard.add(daysRow);

        // ─── CARD: Working Hours ──────────────────────────
        JPanel hoursCard = createCard();
        hoursCard.add(createSectionLabel("Working Hours"));
        hoursCard.add(Box.createVerticalStrut(8));

        JPanel hoursRow = new JPanel(new GridLayout(1, 2, 10, 0));
        hoursRow.setBackground(CARD_BG);
        hoursRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        hoursRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        JPanel startWrap = new JPanel(new BorderLayout(0, 4));
        startWrap.setBackground(CARD_BG);
        JLabel startLbl = new JLabel("From");
        startLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        startLbl.setForeground(LABEL_COLOR);
        startWrap.add(startLbl, BorderLayout.NORTH);
        startWrap.add(startBox, BorderLayout.CENTER);

        JPanel endWrap = new JPanel(new BorderLayout(0, 4));
        endWrap.setBackground(CARD_BG);
        JLabel endLbl = new JLabel("To");
        endLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        endLbl.setForeground(LABEL_COLOR);
        endWrap.add(endLbl, BorderLayout.NORTH);
        endWrap.add(endBox, BorderLayout.CENTER);

        hoursRow.add(startWrap);
        hoursRow.add(endWrap);
        hoursCard.add(hoursRow);

        // ─── ACTION BUTTONS ───────────────────────────────
        JButton btnAdd    = createActionButton("Add Doctor",    ACCENT_BLUE);
        JButton btnEdit   = createActionButton("Edit Doctor",   ACCENT_GREEN);
        JButton btnDelete = createActionButton("Delete Doctor", ACCENT_RED);

        JPanel actionsPanel = new JPanel();
        actionsPanel.setLayout(new BoxLayout(actionsPanel, BoxLayout.Y_AXIS));
        actionsPanel.setBackground(BG);
        actionsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        actionsPanel.add(btnAdd);
        actionsPanel.add(Box.createVerticalStrut(10));
        actionsPanel.add(btnEdit);
        actionsPanel.add(Box.createVerticalStrut(10));
        actionsPanel.add(btnDelete);

        // ─── ASSEMBLE ─────────────────────────────────────
        for (JPanel card : new JPanel[]{nameCard, dobCard, specCard, daysCard, hoursCard}) {
            card.setAlignmentX(Component.LEFT_ALIGNMENT);
            formPanel.add(card);
            formPanel.add(Box.createVerticalStrut(12));
        }

        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setForeground(new Color(210, 215, 230));
        formPanel.add(sep);
        formPanel.add(Box.createVerticalStrut(16));
        formPanel.add(actionsPanel);

        // ─── LISTENERS ────────────────────────────────────
        btnAdd.addActionListener(e -> addDoctor());
        btnDelete.addActionListener(e -> deleteDoctor());
        btnEdit.addActionListener(e -> editDoctor());

        table.getSelectionModel().addListSelectionListener(e -> {

            int row = table.getSelectedRow();

            if (row != -1) {

                txtName.setText(model.getValueAt(row, 1).toString());
                txtDOB.setText(model.getValueAt(row, 2).toString());
                txtSpecialty.setText(model.getValueAt(row, 3).toString());

                String days = model.getValueAt(row, 4).toString();
                clearDays();

                if (days.contains("Sun"))       sun.setSelected(true);
                if (days.contains("Mon"))       mon.setSelected(true);
                if (days.contains("Tue"))       tue.setSelected(true);
                if (days.contains("Wed"))       wed.setSelected(true);
                if (days.contains("Thu"))       thu.setSelected(true);
                if (days.contains("Fri"))       fri.setSelected(true);
                if (days.contains("Sat"))       sat.setSelected(true);

                startBox.setSelectedItem(model.getValueAt(row, 5).toString());
                endBox.setSelectedItem(model.getValueAt(row, 6).toString());
            }
        });
    }

    private void clearDays() {
        sun.setSelected(false);
        mon.setSelected(false);
        tue.setSelected(false);
        wed.setSelected(false);
        thu.setSelected(false);
        fri.setSelected(false);
        sat.setSelected(false);
    }

    private String getSelectedDays() {
        String days = "";
        if (sun.isSelected()) days += "Sunday,";
        if (mon.isSelected()) days += "Monday,";
        if (tue.isSelected()) days += "Tuesday,";
        if (wed.isSelected()) days += "Wednesday,";
        if (thu.isSelected()) days += "Thursday,";
        if (fri.isSelected()) days += "Friday,";
        if (sat.isSelected()) days += "Saturday,";
        return days;
    }

    private void addDoctor() {

        try {
            String name      = txtName.getText().trim();
            String dob       = txtDOB.getText().trim();
            String specialty = txtSpecialty.getText().trim();
            String days      = getSelectedDays();

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "❗ Please enter the doctor's name.");
                txtName.requestFocus();
                return;
            }
            if (dob.isEmpty()) {
                JOptionPane.showMessageDialog(this, "❗ Please enter the date of birth (DD-MM-YYYY).");
                txtDOB.requestFocus();
                return;
            }
            if (!dob.matches("\\d{2}-\\d{2}-\\d{4}")) {
                JOptionPane.showMessageDialog(this, "❗ Date of birth must be in DD-MM-YYYY format.");
                txtDOB.requestFocus();
                return;
            }
            if (specialty.isEmpty()) {
                JOptionPane.showMessageDialog(this, "❗ Please enter the specialty.");
                txtSpecialty.requestFocus();
                return;
            }
            if (days.isEmpty()) {
                JOptionPane.showMessageDialog(this, "❗ Please select at least one working day.");
                return;
            }

            Connection conn = DBConnection.connect();

            String sql =
                "INSERT INTO doctors(Name,DOB,Specialty,working_days,start_time,end_time) " +
                "VALUES(?,?,?,?,?,?)";

            PreparedStatement pst =
                    conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);

            pst.setString(1, name);
            pst.setString(2, dob);
            pst.setString(3, specialty);
            pst.setString(4, days);
            pst.setString(5, startBox.getSelectedItem().toString());
            pst.setString(6, endBox.getSelectedItem().toString());

            pst.executeUpdate();

            ResultSet keys = pst.getGeneratedKeys();
            int newDoctorId = -1;
            if (keys.next()) {
                newDoctorId = keys.getInt(1);
            }

            if (newDoctorId != -1) {
                String userSql =
                    "INSERT INTO users(username, password, role, doctor_id) VALUES(?,?,?,?)";

                PreparedStatement userPst = conn.prepareStatement(userSql);
                userPst.setString(1, name);
                userPst.setString(2, dob);
                userPst.setString(3, "doctor");
                userPst.setInt(4, newDoctorId);
                userPst.executeUpdate();
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Doctor Added ✅\n" +
                    "Username: " + name + "\n" +
                    "Password: " + dob);

            clearFields();
            loadDoctors();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void deleteDoctor() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select Doctor First ❗");
            return;
        }

        int id = (int) model.getValueAt(selectedRow, 0);

        try {
            Connection conn = DBConnection.connect();

            String sql = "DELETE FROM doctors WHERE Doctor_Id=?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setInt(1, id);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Doctor Deleted 🗑️");

            loadDoctors();
            clearFields();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void editDoctor() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select Doctor First");
            return;
        }

        String name      = txtName.getText().trim();
        String dob       = txtDOB.getText().trim();
        String specialty = txtSpecialty.getText().trim();
        String days      = getSelectedDays();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "❗ Please enter the doctor's name.");
            txtName.requestFocus();
            return;
        }
        if (dob.isEmpty()) {
            JOptionPane.showMessageDialog(this, "❗ Please enter the date of birth (DD-MM-YYYY).");
            txtDOB.requestFocus();
            return;
        }
        if (!dob.matches("\\d{2}-\\d{2}-\\d{4}")) {
            JOptionPane.showMessageDialog(this, "❗ Date of birth must be DD-MM-YYYY format.");
            txtDOB.requestFocus();
            return;
        }
        if (specialty.isEmpty()) {
            JOptionPane.showMessageDialog(this, "❗ Please enter the specialty.");
            txtSpecialty.requestFocus();
            return;
        }
        if (days.isEmpty()) {
            JOptionPane.showMessageDialog(this, "❗ Please select at least one working day.");
            return;
        }

        int id = (int) model.getValueAt(selectedRow, 0);

        try {
            Connection conn = DBConnection.connect();

            String sql =
                "UPDATE doctors SET Name=?,DOB=?,Specialty=?,working_days=?,start_time=?,end_time=? WHERE Doctor_Id=?";

            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, name);
            pst.setString(2, dob);
            pst.setString(3, specialty);
            pst.setString(4, days);
            pst.setString(5, startBox.getSelectedItem().toString());
            pst.setString(6, endBox.getSelectedItem().toString());
            pst.setInt(7, id);

            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Doctor Updated ✅");

            loadDoctors();
            clearFields();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void clearFields() {
        txtName.setText("");
        txtDOB.setText("");
        txtSpecialty.setText("");
        clearDays();
        startBox.setSelectedIndex(0);
        endBox.setSelectedIndex(0);
    }

    private void loadDoctors() {

        String sql = "SELECT * FROM doctors";

        try (
            Connection conn  = DBConnection.connect();
            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs     = pst.executeQuery()
        ) {
            model.setRowCount(0);

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("Doctor_Id"),
                    rs.getString("Name"),
                    rs.getString("DOB"),
                    rs.getString("Specialty"),
                    rs.getString("working_days"),
                    rs.getString("start_time"),
                    rs.getString("end_time")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}