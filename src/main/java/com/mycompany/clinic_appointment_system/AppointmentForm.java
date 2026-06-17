/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.mycompany.clinic_appointment_system;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import static javax.swing.SwingConstants.CENTER;

public class AppointmentForm extends JFrame {

    JSplitPane splitPane;

    JPanel formPanel = new JPanel();

    JPanel tablePanel = new JPanel();

    DefaultTableModel model =
            new DefaultTableModel();

    JTable table =
            new JTable(model);

    JTextField txtPhone =
            new JTextField(15);

    JLabel patientLabel =
            new JLabel("Patient Name");

    JComboBox<String> doctorBox =
            new JComboBox<>();

    JComboBox<String> slotsBox =
            new JComboBox<>();

    SpinnerDateModel dateModel =
            new SpinnerDateModel();

    JSpinner dateSpinner =
            new JSpinner(dateModel);

    JButton btnPrevDay =
            new JButton("<");

    JButton btnNextDay =
            new JButton(">");

    JButton btnSearch =
            new JButton("Search");

    JButton btnAdd =
            new JButton("Add");

    JButton btnEdit =
            new JButton("Edit");

    JButton btnDelete =
            new JButton("Delete");

    JComboBox<String> statusBox =
            new JComboBox<>(new String[]{"Upcoming", "Completed", "Cancelled"});

    JComboBox<String> filterBox =
            new JComboBox<>(new String[]{"All", "Upcoming", "Completed", "Cancelled"});

    JComboBox<String> doctorFilterBox =
            new JComboBox<>();

    // guard: suppress filterBox events during construction
    private boolean isLoading = true;

    JTextArea txtComment = new JTextArea(3, 20);

    int selectedPatientId = -1;

    int selectedDoctorId = -1;

    int selectedAppointmentId = -1;

    public AppointmentForm() {

        setTitle("Appointments Dashboard");

        setSize(1400,800);

        setLocationRelativeTo(null);

        setDefaultCloseOperation(
                JFrame.DISPOSE_ON_CLOSE);

        setLayout(new BorderLayout());

        // ================= HEADER =================

        JPanel header =
                new JPanel(
                        new BorderLayout());

        header.setBackground(
                new Color(
                        102,
                        126,
                        234));

        header.setPreferredSize(
                new Dimension(
                        100,
                        80));

        JLabel title =
                new JLabel(
                        "  Appointment Dashboard");

        title.setForeground(
                Color.WHITE);

        title.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        28));

        header.add(
                title,
                BorderLayout.WEST);

        add(
                header,
                BorderLayout.NORTH);

        // ================= TABLE =================

        model.addColumn("ID");

        model.addColumn("Patient");

        model.addColumn("Doctor");

        model.addColumn("Date");

        model.addColumn("Time");

        model.addColumn("Status");

        model.addColumn("Comment");

        table.setModel(model);

        table.setRowHeight(35);

        table.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        14));

        table.setShowGrid(false);

        table.setIntercellSpacing(
                new Dimension(0,0));

        table.setSelectionBackground(
                new Color(
                        220,
                        230,
                        255));

        table.getTableHeader().setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        16));

        table.getTableHeader().setBackground(
                new Color(
                        63,
                        81,
                        181));

        table.getTableHeader().setForeground(
                Color.WHITE);

        table.getTableHeader().setPreferredSize(
                new Dimension(
                        100,
                        45));

        JScrollPane scroll =
                new JScrollPane(table);

        tablePanel.setLayout(
                new BorderLayout());

        tablePanel.setBackground(
                new Color(
                        245,
                        247,
                        250));

        tablePanel.setBorder(
                BorderFactory.createEmptyBorder(
                        20,
                        20,
                        20,
                        20));

        tablePanel.add(
                scroll,
                BorderLayout.CENTER);

        // ----- filter bar above table -----
        filterBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        filterBox.addActionListener(e -> {
            if (!isLoading) loadAppointments();
        });

        doctorFilterBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        doctorFilterBox.setBackground(Color.WHITE);
        doctorFilterBox.addActionListener(e -> {
            if (!isLoading) loadAppointments();
        });

        JLabel filterLbl = new JLabel("  Status: ");
        filterLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        filterLbl.setForeground(new Color(80, 90, 120));

        JLabel doctorFilterLbl = new JLabel("  Doctor: ");
        doctorFilterLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        doctorFilterLbl.setForeground(new Color(80, 90, 120));

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 6));
        filterBar.setBackground(new Color(245, 247, 250));
        filterBar.add(filterLbl);
        filterBar.add(filterBox);
        filterBar.add(doctorFilterLbl);
        filterBar.add(doctorFilterBox);

        tablePanel.add(filterBar, BorderLayout.NORTH);

        // ================= BUILD FORM PANEL =================
        buildForm();

        // ================= SPLIT PANE =================
        splitPane = new JSplitPane(

                JSplitPane.HORIZONTAL_SPLIT,

                formPanel,

                tablePanel
        );

        splitPane.setDividerLocation(370);

        splitPane.setDividerSize(3);

        splitPane.setBorder(null);

        add(splitPane);

        // ================= LOAD DATA =================

        loadDoctors();

        // register slot-loading listeners AFTER loadDoctors to avoid premature firing
        doctorBox.addActionListener(e -> {
            if (!isLoading) loadAvailableSlots();
        });

        dateSpinner.addChangeListener(e -> {
            if (!isLoading) loadAvailableSlots();
        });

        loadAvailableSlots();   // initial load now that everything is ready

        loadAppointments();

        // Apply StatusRenderer to Status column (index 5)
        table.getColumnModel()
             .getColumn(5)
             .setCellRenderer(new StatusRenderer());

        // construction complete — allow filter/slot listeners to fire
        isLoading = false;

        btnNextDay.addActionListener(e -> {

            Date current =
                    (Date)
                    dateSpinner.getValue();

            long oneDay =
                    24 * 60 * 60 * 1000;

            dateSpinner.setValue(

                    new Date(
                            current.getTime()
                            + oneDay)
            );
        });

        btnPrevDay.addActionListener(e -> {

            Date current =
                    (Date)
                    dateSpinner.getValue();

            long oneDay =
                    24 * 60 * 60 * 1000;

            dateSpinner.setValue(

                    new Date(
                            current.getTime()
                            - oneDay)
            );
        });

        setVisible(true);
    }

    private void styleButton(
            JButton button,
            Color color){

        button.setBackground(color);

        button.setForeground(
                Color.WHITE);

        button.setFocusPainted(false);

        button.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        16));

        button.setPreferredSize(
        new Dimension(
                200,
                38));

       button.setMaximumSize(
        new Dimension(
                Integer.MAX_VALUE,
                38));
    }

    private JPanel createFieldCard(Color bg) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 225, 235), 1, true),
            BorderFactory.createEmptyBorder(7, 10, 7, 10)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        return card;
    }

    private JLabel createSectionLabel(String text) {
        JLabel lbl = new JLabel(text.toUpperCase());
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lbl.setForeground(new Color(130, 140, 160));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private void buildForm(){

        Color bg = new Color(245, 247, 252);

        formPanel.setPreferredSize(new Dimension(340, 700));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        formPanel.setBackground(bg);
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));

        Font labelFont     = new Font("Segoe UI", Font.BOLD, 13);
        Font inputFont     = new Font("Segoe UI", Font.PLAIN, 14);
        Color inputBg      = Color.WHITE;
        Color accentBlue   = new Color(102, 126, 234);
        Color accentGreen  = new Color(76,  175, 80);
        Color accentRed    = new Color(239, 83,  80);

        // ── configure inputs ────────────────────────────────
        txtPhone.setFont(inputFont);
        txtPhone.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        txtPhone.setBackground(inputBg);
        txtPhone.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtPhone.setAlignmentX(Component.LEFT_ALIGNMENT);

        doctorBox.setFont(inputFont);
        doctorBox.setBackground(inputBg);
        doctorBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        doctorBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        slotsBox.setFont(inputFont);
        slotsBox.setBackground(inputBg);
        slotsBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        slotsBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        dateModel.setCalendarField(java.util.Calendar.DAY_OF_MONTH);
        JSpinner.DateEditor editor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd");
        dateSpinner.setEditor(editor);
        dateSpinner.setFont(inputFont);
        dateSpinner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        ((JSpinner.DefaultEditor) dateSpinner.getEditor()).getTextField().setEditable(false);
        dateSpinner.setValue(new java.util.Date());

        patientLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        patientLabel.setForeground(new Color(60, 70, 100));
        patientLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // ── style nav buttons ────────────────────────────────
        for (JButton b : new JButton[]{btnPrevDay, btnNextDay}) {
            b.setFont(new Font("Segoe UI", Font.BOLD, 14));
            b.setBackground(new Color(230, 235, 250));
            b.setForeground(accentBlue);
            b.setFocusPainted(false);
            b.setBorderPainted(false);
            b.setPreferredSize(new Dimension(36, 36));
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        // ── style action buttons ─────────────────────────────
        styleButton(btnSearch, accentBlue);
        styleButton(btnAdd,    accentBlue);
        styleButton(btnEdit,   accentGreen);
        styleButton(btnDelete, accentRed);

        btnSearch.setPreferredSize(new Dimension(90, 36));
        btnSearch.setMaximumSize(new Dimension(90, 36));
        btnSearch.setFont(new Font("Segoe UI", Font.BOLD, 13));

        // ═══════════════ SECTION: Patient Phone ══════════════
        JPanel phoneCard = createFieldCard(bg);

        JLabel phoneSectionLbl = createSectionLabel("Patient Phone");
        phoneCard.add(phoneSectionLbl);
        phoneCard.add(Box.createVerticalStrut(4));

        JPanel phoneRow = new JPanel(new BorderLayout(8, 0));
        phoneRow.setBackground(Color.WHITE);
        phoneRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        phoneRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        phoneRow.add(txtPhone,   BorderLayout.CENTER);
        phoneRow.add(btnSearch,  BorderLayout.EAST);
        phoneCard.add(phoneRow);

        // ═══════════════ SECTION: Patient Name ═══════════════
        JPanel patientCard = createFieldCard(bg);

        JLabel patientSectionLbl = createSectionLabel("Patient Name");
        patientCard.add(patientSectionLbl);
        patientCard.add(Box.createVerticalStrut(4));
        patientCard.add(patientLabel);

        // ═══════════════ SECTION: Doctor ═════════════════════
        JPanel doctorCard = createFieldCard(bg);

        JLabel doctorSectionLbl = createSectionLabel("Doctor");
        doctorCard.add(doctorSectionLbl);
        doctorCard.add(Box.createVerticalStrut(4));
        doctorCard.add(doctorBox);

        // ═══════════════ SECTION: Date ═══════════════════════
        JPanel dateCard = createFieldCard(bg);

        JLabel dateSectionLbl = createSectionLabel("Appointment Date");
        dateCard.add(dateSectionLbl);
        dateCard.add(Box.createVerticalStrut(4));

        JPanel dateRow = new JPanel(new BorderLayout(6, 0));
        dateRow.setBackground(Color.WHITE);
        dateRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        dateRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        dateRow.add(btnPrevDay,   BorderLayout.WEST);
        dateRow.add(dateSpinner,  BorderLayout.CENTER);
        dateRow.add(btnNextDay,   BorderLayout.EAST);
        dateCard.add(dateRow);

        // ═══════════════ SECTION: Time Slot ══════════════════
        JPanel slotCard = createFieldCard(bg);

        JLabel slotSectionLbl = createSectionLabel("Available Slots");
        slotCard.add(slotSectionLbl);
        slotCard.add(Box.createVerticalStrut(4));
        slotCard.add(slotsBox);

        // ═══════════════ SECTION: Comment ════════════════════
        JPanel commentCard = createFieldCard(bg);
        commentCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 85));

        JLabel commentSectionLbl = createSectionLabel("Comment");
        txtComment.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtComment.setBackground(Color.WHITE);
        txtComment.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 225, 235), 1, true),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        txtComment.setLineWrap(true);
        txtComment.setWrapStyleWord(true);
        txtComment.setRows(2);
        txtComment.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtComment.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));

        commentCard.add(commentSectionLbl);
        commentCard.add(Box.createVerticalStrut(4));
        commentCard.add(txtComment);

        // ═══════════════ SECTION: Status ═════════════════════
        JPanel statusCard = createFieldCard(bg);

        JLabel statusSectionLbl = createSectionLabel("Status");
        statusBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        statusBox.setBackground(Color.WHITE);
        statusBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        statusBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        statusCard.add(statusSectionLbl);
        statusCard.add(Box.createVerticalStrut(4));
        statusCard.add(statusBox);

        // ═══════════════ SECTION: Actions ════════════════════
        JPanel actionsCard = new JPanel();
        actionsCard.setLayout(new BoxLayout(actionsCard, BoxLayout.Y_AXIS));
        actionsCard.setBackground(bg);
        actionsCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        for (JButton b : new JButton[]{btnAdd, btnEdit, btnDelete}) {
            b.setAlignmentX(Component.LEFT_ALIGNMENT);
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        actionsCard.add(btnAdd);
        actionsCard.add(Box.createVerticalStrut(7));
        actionsCard.add(btnEdit);
        actionsCard.add(Box.createVerticalStrut(7));
        actionsCard.add(btnDelete);

        // ═══════════════ ASSEMBLE formPanel ══════════════════
        for (JPanel card : new JPanel[]{phoneCard, patientCard, doctorCard, dateCard, slotCard, commentCard, statusCard}) {
            card.setAlignmentX(Component.LEFT_ALIGNMENT);
            formPanel.add(card);
            formPanel.add(Box.createVerticalStrut(5));
        }

        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setForeground(new Color(210, 215, 230));
        formPanel.add(sep);
        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(actionsCard);

        btnSearch.addActionListener(
                e -> searchPatient());

        btnAdd.addActionListener(
                e -> addAppointment());

        btnEdit.addActionListener(
                e -> editAppointment());

        btnDelete.addActionListener(
                e -> deleteAppointment());

        table.getSelectionModel()
.addListSelectionListener(e -> {

    int row = table.getSelectedRow();

    if(row != -1){

        try{

            selectedAppointmentId =
                    (int) model.getValueAt(row,0);

            String patientName =
                    model.getValueAt(row,1).toString();

            String doctorName =
                    model.getValueAt(row,2).toString();

            String date =
                    model.getValueAt(row,3).toString();

            String time =
                    model.getValueAt(row,4).toString();

            String comment =
                    model.getValueAt(row,6) != null
                    ? model.getValueAt(row,6).toString()
                    : "";

            patientLabel.setText(patientName);

            doctorBox.setSelectedItem(doctorName);

            txtComment.setText(comment);

            // populate status box
            String statusVal = model.getValueAt(row, 5) != null
                    ? model.getValueAt(row, 5).toString() : "Upcoming";
            statusBox.setSelectedItem(statusVal);

            Connection con =
                    DBConnection.connect();

            String patientSql =
            "SELECT * FROM patient WHERE Name=?";

            PreparedStatement pst1 =
                    con.prepareStatement(patientSql);

            pst1.setString(1, patientName);

            ResultSet rs1 =
                    pst1.executeQuery();

            if(rs1.next()){

                selectedPatientId =
                        rs1.getInt("Patient_Id");
            }

            String doctorSql =
            "SELECT * FROM doctors WHERE Name=?";

            PreparedStatement pst2 =
                    con.prepareStatement(doctorSql);

            pst2.setString(1, doctorName);

            ResultSet rs2 =
                    pst2.executeQuery();

            if(rs2.next()){

                selectedDoctorId =
                        rs2.getInt("Doctor_Id");
            }

            SimpleDateFormat sdf =
                    new SimpleDateFormat("yyyy-MM-dd");

            dateSpinner.setValue(
                    sdf.parse(date));

            loadAvailableSlots();

            slotsBox.addItem(time);

            slotsBox.setSelectedItem(time);

        }catch(Exception ex){

            ex.printStackTrace();
        }
    }
});
    }

    private void searchPatient(){

        try{

            Connection con =
                    DBConnection.connect();

            String sql =
            "SELECT * FROM patient WHERE Contact_Number=?";

            PreparedStatement pst =
                    con.prepareStatement(sql);

            pst.setString(
                    1,
                    txtPhone.getText());

            ResultSet rs =
                    pst.executeQuery();

            if(rs.next()){

                selectedPatientId =
                        rs.getInt("Patient_Id");

                patientLabel.setText(
                        rs.getString("Name"));

            }else{

                JOptionPane.showMessageDialog(
                        this,
                        "Patient Not Found");
            }

        }catch(Exception e){

            e.printStackTrace();
        }
    }

    private void loadDoctors(){

        try{

            Connection con =
                    DBConnection.connect();

            String sql =
                    "SELECT * FROM doctors";

            PreparedStatement pst =
                    con.prepareStatement(sql);

            ResultSet rs =
                    pst.executeQuery();

            doctorFilterBox.addItem("All Doctors");

            while(rs.next()){

                String name = rs.getString("Name");

                doctorBox.addItem(name);

                doctorFilterBox.addItem(name);
            }

        }catch(Exception e){

            e.printStackTrace();
        }
    }

    private void loadAvailableSlots(){

        try{

            slotsBox.removeAllItems();

            if (doctorBox.getItemCount() == 0 || doctorBox.getSelectedItem() == null)
                return;

            Connection con =
                    DBConnection.connect();

            String doctorName =
                    doctorBox
                    .getSelectedItem()
                    .toString();

            String sql =
            "SELECT * FROM doctors WHERE Name=?";

            PreparedStatement pst =
                    con.prepareStatement(sql);

            pst.setString(
                    1,
                    doctorName);

            ResultSet rs =
                    pst.executeQuery();

            if(rs.next()){

                selectedDoctorId =
                        rs.getInt("Doctor_Id");

                String workingDays =
                        rs.getString("working_days");

                String start =
                        rs.getString("start_time");

                String end =
                        rs.getString("end_time");

                Date selectedDate =
                        (Date)
                        dateSpinner.getValue();

                SimpleDateFormat dayFormat =
                        new SimpleDateFormat("EEEE");

                String dayName =
                        dayFormat.format(selectedDate);

                if(!workingDays.contains(dayName)){

                    slotsBox.addItem(
                            "Doctor Not Available");

                    return;
                }

                String[] allTimes = {

                        "09:00 AM",
                        "09:30 AM",
                        "10:00 AM",
                        "10:30 AM",
                        "11:00 AM",
                        "11:30 AM",
                        "12:00 PM",
                        "12:30 PM",
                        "01:00 PM",
                        "01:30 PM",
                        "02:00 PM",
                        "02:30 PM",
                        "03:00 PM",
                        "03:30 PM",
                        "04:00 PM",
                        "04:30 PM",
                        "05:00 PM",
                        "05:30 PM",
                        "06:00 PM",
                        "06:30 PM",
                        "07:00 PM",
                        "07:30 PM",
                        "08:00 PM"
                };

                boolean inside = false;

                SimpleDateFormat sdf =
                        new SimpleDateFormat(
                                "yyyy-MM-dd");

                String selectedDateText =
                        sdf.format(selectedDate);

                for(String time : allTimes){

                    if(time.equals(start))
                        inside = true;

                    if(inside){

                        String checkSql =

                        "SELECT * FROM appointments WHERE Doctor_Id=? AND Date=? AND Time=? AND (Status IS NULL OR Status != 'Cancelled')";

                        PreparedStatement checkPst =
                                con.prepareStatement(checkSql);

                        checkPst.setInt(
                                1,
                                selectedDoctorId);

                        checkPst.setString(
                                2,
                                selectedDateText);

                        checkPst.setString(
                                3,
                                time);

                        ResultSet checkRs =
                                checkPst.executeQuery();

                        if(!checkRs.next()){

                            slotsBox.addItem(time);
                        }
                    }

                    if(time.equals(end))
                        break;
                }
            }

        }catch(Exception e){

            e.printStackTrace();
        }
    }

    private void addAppointment(){

        try{

            if(selectedPatientId == -1){

                JOptionPane.showMessageDialog(
                        this,
                        "❗ Please search for a patient by phone first.");

                return;
            }

            if(doctorBox.getItemCount() == 0 || selectedDoctorId == -1){

                JOptionPane.showMessageDialog(
                        this,
                        "❗ Please select a doctor.");

                return;
            }

            if(slotsBox.getItemCount() == 0){

                JOptionPane.showMessageDialog(
                        this,
                        "❗ No available slots for this doctor on the selected date.");

                return;
            }

            String selectedSlot =
                    slotsBox
                    .getSelectedItem()
                    .toString();

            if(selectedSlot.equals(
                    "Doctor Not Available")){

                JOptionPane.showMessageDialog(
                        this,
                        "❗ Doctor is not available on the selected date.");

                return;
            }

            SimpleDateFormat sdf =
                    new SimpleDateFormat(
                            "yyyy-MM-dd");

            String date =
                    sdf.format(
                            (Date)
                            dateSpinner.getValue());

            Connection con =
                    DBConnection.connect();

            String sql =

            "INSERT INTO appointments(Doctor_Id, Patient_Id, Date, Time, Comment, Status) VALUES(?,?,?,?,?,?)";

            PreparedStatement pst =
                    con.prepareStatement(sql);

            pst.setInt(
                    1,
                    selectedDoctorId);

            pst.setInt(
                    2,
                    selectedPatientId);

            pst.setString(
                    3,
                    date);

            pst.setString(
                    4,
                    selectedSlot);

            pst.setString(
                    5,
                    txtComment.getText());

            pst.setString(
                    6,
                    statusBox.getSelectedItem().toString());

            pst.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "Appointment Added ✅");

            loadAppointments();

            loadAvailableSlots();

        }catch(Exception e){

            e.printStackTrace();
        }
    }

    private void editAppointment(){

        try{

            if(selectedAppointmentId == -1){

                JOptionPane.showMessageDialog(
                        this,
                        "❗ Please select an appointment from the table first.");

                return;
            }

            if(selectedPatientId == -1){

                JOptionPane.showMessageDialog(
                        this,
                        "❗ Patient not found. Please search by phone again.");

                return;
            }

            if(slotsBox.getItemCount() == 0){

                JOptionPane.showMessageDialog(
                        this,
                        "❗ No available slots for this doctor on the selected date.");

                return;
            }

            String selectedSlot =
                    slotsBox
                    .getSelectedItem()
                    .toString();

            if(selectedSlot.equals("Doctor Not Available")){

                JOptionPane.showMessageDialog(
                        this,
                        "❗ Doctor is not available on the selected date.");

                return;
            }

            SimpleDateFormat sdf =
                    new SimpleDateFormat(
                            "yyyy-MM-dd");

            String date =
                    sdf.format(
                            (Date)
                            dateSpinner.getValue());

            Connection con =
                    DBConnection.connect();

            String sql =

            "UPDATE appointments SET Doctor_Id=?, Patient_Id=?, Date=?, Time=?, Comment=?, Status=? WHERE Appointment_Id=?";

            PreparedStatement pst =
                    con.prepareStatement(sql);

            pst.setInt(
                    1,
                    selectedDoctorId);

            pst.setInt(
                    2,
                    selectedPatientId);

            pst.setString(
                    3,
                    date);

            pst.setString(
                    4,
                    selectedSlot);

            pst.setString(
                    5,
                    txtComment.getText());

            pst.setString(
                    6,
                    statusBox.getSelectedItem().toString());

            pst.setInt(
                    7,
                    selectedAppointmentId);

            pst.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "Appointment Updated ✅");

            loadAppointments();

            loadAvailableSlots();

        }catch(Exception e){

            e.printStackTrace();
        }
    }

    private void deleteAppointment(){

        if(selectedAppointmentId == -1){

            JOptionPane.showMessageDialog(
                    this,
                    "❗ Please select an appointment from the table first.");

            return;
        }

        try{

            Connection con =
                    DBConnection.connect();

            String sql =

            "DELETE FROM appointments WHERE Appointment_Id=?";

            PreparedStatement pst =
                    con.prepareStatement(sql);

            pst.setInt(
                    1,
                    selectedAppointmentId);

            pst.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "Appointment Deleted 🗑️");

            loadAppointments();

            loadAvailableSlots();

        }catch(Exception e){

            e.printStackTrace();
        }
    }

    private void loadAppointments(){

        try{

            model.setRowCount(0);

            String selectedFilter = filterBox.getSelectedItem().toString();

            Object drFilterObj = doctorFilterBox.getSelectedItem();
            String selectedDoctor = (drFilterObj != null) ? drFilterObj.toString() : "All Doctors";

            Connection con = DBConnection.connect();

            String sql =
            "SELECT appointments.Appointment_Id, " +
            "patient.Name AS PatientName, " +
            "doctors.Name AS DoctorName, " +
            "appointments.Date, " +
            "appointments.Time, " +
            "appointments.Status, " +
            "appointments.Comment " +
            "FROM appointments " +
            "JOIN patient ON appointments.Patient_Id = patient.Patient_Id " +
            "JOIN doctors ON appointments.Doctor_Id = doctors.Doctor_Id";

            PreparedStatement pst = con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
            SimpleDateFormat timeFmt = new SimpleDateFormat("hh:mm a");
            Date now = new Date();

            // prepare update statement for auto-complete
            PreparedStatement updatePst = con.prepareStatement(
                "UPDATE appointments SET Status='Completed' WHERE Appointment_Id=?");

            while(rs.next()){

                int apptId     = rs.getInt("Appointment_Id");
                String dateStr = rs.getString("Date");
                String timeStr = rs.getString("Time");
                String status  = rs.getString("Status");
                String drName  = rs.getString("DoctorName");
                if (status == null || status.isEmpty()) status = "Upcoming";

                // auto-complete: if Upcoming and time has passed → mark Completed in DB
                if ("Upcoming".equals(status)) {
                    boolean hasPassed = false;
                    try {
                        if (dateStr.compareTo(today) < 0) {
    hasPassed = true;
} else if (dateStr.equals(today)) {
   
    SimpleDateFormat fullFmt = new SimpleDateFormat("yyyy-MM-dd hh:mm a");
    Date fullDateTime = fullFmt.parse(dateStr + " " + timeStr);
    if (fullDateTime.before(now)) hasPassed = true;
}
                    } catch (Exception ignore) {}

                    if (hasPassed) {
                        status = "Completed";
                        updatePst.setInt(1, apptId);
                        updatePst.executeUpdate();
                    }
                }

                // apply status filter
                if (!selectedFilter.equals("All") && !selectedFilter.equals(status)) continue;

                // apply doctor filter
                if (!selectedDoctor.equals("All Doctors") && !selectedDoctor.equals(drName)) continue;

                model.addRow(new Object[]{
                    apptId,
                    rs.getString("PatientName"),
                    drName,
                    dateStr,
                    timeStr,
                    status,
                    rs.getString("Comment")
                });
            }

        }catch(Exception e){

            e.printStackTrace();
        }
    }

    public static void main(String[] args) {

        new AppointmentForm();
    }

    // =========================================
    // Status cell renderer (coloured badges)
    // =========================================
    static class StatusRenderer
            extends javax.swing.table.DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(
                JTable t, Object value,
                boolean isSelected, boolean hasFocus,
                int row, int col) {

            super.getTableCellRendererComponent(
                    t, value, isSelected, hasFocus, row, col);

            setHorizontalAlignment(CENTER);

            if (!isSelected) {
                if ("Completed".equals(value)) {
                    setBackground(new Color(220, 240, 220));
                    setForeground(new Color(30, 120, 30));
                } else if ("Cancelled".equals(value)) {
                    setBackground(new Color(255, 220, 220));
                    setForeground(new Color(180, 30, 30));
                } else {
                    setBackground(new Color(255, 243, 200));
                    setForeground(new Color(150, 90, 0));
                }
            } else {
                setBackground(new Color(102, 126, 234));
                setForeground(Color.WHITE);
            }
            return this;
        }
    }
}

