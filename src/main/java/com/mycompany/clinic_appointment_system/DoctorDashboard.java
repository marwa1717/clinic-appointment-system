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
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import static javax.swing.SwingConstants.CENTER;

public class DoctorDashboard extends JFrame {

    
    private int    doctorId;
    private String doctorName;

    // ===== Table =====
    private DefaultTableModel model =
        new DefaultTableModel() {
            @Override
            public boolean isCellEditable(
                    int row, int col) {
                return false;
            }
        };

    private JTable table = new JTable(model);

    // ===== Header labels =====
    private JLabel lblWelcome   = new JLabel();
    private JLabel lblDate      = new JLabel();
    private JLabel lblTotal     = new JLabel();

    // ===== Filter =====
    private JComboBox<String> filterBox =
        new JComboBox<>(new String[]{"All", "Upcoming", "Completed", "Cancelled"});

    // ===== Phone Search =====
    private JTextField txtPhone = new JTextField(16);

    // ===== Selected row =====
    private int selectedAppointmentId = -1;

    // ===== Appointment Comment Editor =====
    private JTextArea txtAppointmentComment = new JTextArea(2, 30);
    private JLabel    lblCommentPatient     = new JLabel("Select an appointment to view/edit its comment");

    // =========================================
    // Constructor
    // =========================================
   public DoctorDashboard(int doctorId) {

    this.doctorId = doctorId;

    setTitle("Doctor Dashboard");

    setSize(1050, 650);
    setLocationRelativeTo(null);
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    setLayout(new BorderLayout(0, 0));

    getContentPane().setBackground(
            new Color(245, 247, 250));

    add(buildHeader(), BorderLayout.NORTH);
    add(buildTablePanel(), BorderLayout.CENTER);
    add(buildBottomPanel(), BorderLayout.SOUTH);

    loadDoctorInfo();   
    loadTodayAppointments();

    setVisible(true);
}
   private void loadDoctorInfo() {

    try (Connection conn = DBConnection.connect()) {

        String sql =
            "SELECT Name FROM doctors WHERE Doctor_Id=?";

        PreparedStatement pst =
                conn.prepareStatement(sql);

        pst.setInt(1, doctorId);

        ResultSet rs = pst.executeQuery();

        if (rs.next()) {

            doctorName = rs.getString("Name");

            lblWelcome.setText(
                    "Welcome, "+doctorName
            );
        }

    } catch (Exception e) {
        e.printStackTrace();
    }
}

    // =========================================
    // Header
    // =========================================
    private JPanel buildHeader() {

        JPanel header =
                new JPanel(new BorderLayout(10, 4));
        header.setBackground(
                new Color(102, 126, 234));
        header.setBorder(
                BorderFactory.createEmptyBorder(
                        14, 20, 14, 20));

        lblWelcome.setText(
                "👨‍⚕️  Welcome, Dr. " + doctorName);
        lblWelcome.setFont(
                new Font("Segoe UI", Font.BOLD, 20));
        lblWelcome.setForeground(Color.WHITE);

        SimpleDateFormat sdf =
                new SimpleDateFormat(
                        "EEEE, dd MMMM yyyy");
        lblDate.setText(
                sdf.format(new Date()));
        lblDate.setFont(
                new Font("Segoe UI", Font.PLAIN, 13));
        lblDate.setForeground(
                new Color(210, 220, 255));

        lblTotal.setFont(
                new Font("Segoe UI", Font.BOLD, 14));
        lblTotal.setForeground(
                new Color(210, 220, 255));
        lblTotal.setHorizontalAlignment(
                SwingConstants.RIGHT);

        JPanel left =
                new JPanel(new GridLayout(2, 1, 0, 2));
        left.setOpaque(false);
        left.add(lblWelcome);
        left.add(lblDate);

        header.add(left,      BorderLayout.WEST);
        header.add(lblTotal,  BorderLayout.EAST);

        return header;
    }

    // =========================================
    // Table Panel
    // =========================================
    private JPanel buildTablePanel() {

        JPanel panel =
                new JPanel(new BorderLayout(0, 6));
        panel.setBackground(
                new Color(245, 247, 250));
        panel.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 15, 5, 15));

        // ----- columns -----
        model.addColumn("#");
        model.addColumn("Patient Name");
        model.addColumn("Phone");
        model.addColumn("Date");
        model.addColumn("Time");
        model.addColumn("Status");
        model.addColumn("Health Comment");
        model.addColumn("Appt. Comment");

        // ----- table style -----
        table.setRowHeight(30);
        table.setFont(
                new Font("Segoe UI", Font.PLAIN, 13));
        table.setGridColor(
                new Color(220, 225, 235));
        table.setSelectionBackground(
                new Color(102, 126, 234));
        table.setSelectionForeground(Color.WHITE);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(
                new Dimension(0, 1));

        // ----- header style -----
        table.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(
                new Color(60, 80, 180));
        table.getTableHeader().setForeground(
                Color.WHITE);
        table.getTableHeader().setPreferredSize(
                new Dimension(0, 33));

        // ----- column widths -----
        int[] widths = {35, 160, 110, 95, 80, 80, 160, 150};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel()
                 .getColumn(i)
                 .setPreferredWidth(widths[i]);
        }

        // ----- center renderer -----
        DefaultTableCellRenderer center =
                new DefaultTableCellRenderer();
        center.setHorizontalAlignment(
                SwingConstants.CENTER);
        for (int col : new int[]{0, 3, 4}) {
            table.getColumnModel()
                 .getColumn(col)
                 .setCellRenderer(center);
        }

        // ----- status renderer -----
        table.getColumnModel()
             .getColumn(5)
             .setCellRenderer(new StatusRenderer());

        // ----- selection listener -----
        table.getSelectionModel()
             .addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                selectedAppointmentId = getAppointmentId(row);
                String patientName = model.getValueAt(row, 1).toString();
                Object commentVal  = model.getValueAt(row, 7);
                String comment     = commentVal != null ? commentVal.toString() : "";
                lblCommentPatient.setText("Comment for: " + patientName);
                txtAppointmentComment.setText(comment);
            }
        });

        JScrollPane scroll =
                new JScrollPane(table);
        scroll.setBorder(
                BorderFactory.createLineBorder(
                        new Color(200, 210, 230)));

        // ----- title + search + filter bar above table -----
        JLabel title =
                new JLabel(
                "ALL Appointments");
        title.setFont(
                new Font("Segoe UI", Font.BOLD, 15));
        title.setForeground(
                new Color(60, 80, 160));

        // Phone search field
        txtPhone.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtPhone.setToolTipText("Search by patient phone number (partial match)");

        JButton btnSearch = new JButton("Search");
        styleBtn(btnSearch, new Color(102, 126, 234));

        JButton btnClearSearch = new JButton("clear");
        styleBtn(btnClearSearch, new Color(150, 155, 165));

        // Status filter
        filterBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        filterBox.addActionListener(e -> loadTodayAppointments());

        JLabel filterLbl = new JLabel("  Filter: ");
        filterLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        filterLbl.setForeground(new Color(80, 90, 120));

        JLabel phoneLbl = new JLabel("Phone: ");
        phoneLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        phoneLbl.setForeground(new Color(80, 90, 120));

        JPanel topBar = new JPanel(new BorderLayout(8, 0));
        topBar.setOpaque(false);
        topBar.add(title, BorderLayout.WEST);

        JPanel controlsRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        controlsRight.setOpaque(false);
        controlsRight.add(phoneLbl);
        controlsRight.add(txtPhone);
        controlsRight.add(btnSearch);
        controlsRight.add(btnClearSearch);
        controlsRight.add(filterLbl);
        controlsRight.add(filterBox);
        topBar.add(controlsRight, BorderLayout.EAST);

        // Listeners
        btnSearch.addActionListener(e -> loadTodayAppointments());
        txtPhone.addActionListener(e -> loadTodayAppointments());  // Enter key triggers search
        btnClearSearch.addActionListener(e -> {
            txtPhone.setText("");
            filterBox.setSelectedIndex(0);
            loadTodayAppointments();
        });

        panel.add(topBar,  BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    // =========================================
    // Bottom Panel — Comment editor + buttons
    // =========================================
    private JPanel buildBottomPanel() {

        JPanel outer = new JPanel(new BorderLayout(0, 0));
        outer.setBackground(new Color(245, 247, 250));
        outer.setBorder(BorderFactory.createEmptyBorder(0, 15, 10, 15));

        // ── Comment editor card ──────────────────────────────
        JPanel commentCard = new JPanel();
        commentCard.setLayout(new BorderLayout(8, 4));
        commentCard.setBackground(Color.WHITE);
        commentCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 225, 235), 1, true),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        lblCommentPatient.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblCommentPatient.setForeground(new Color(130, 140, 160));

        txtAppointmentComment.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtAppointmentComment.setBackground(new Color(248, 249, 252));
        txtAppointmentComment.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 215, 230), 1, true),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        txtAppointmentComment.setLineWrap(true);
        txtAppointmentComment.setWrapStyleWord(true);
        txtAppointmentComment.setRows(2);

        JButton btnSaveComment = new JButton("Save Comment");
        styleBtn(btnSaveComment, new Color(102, 126, 234));
        btnSaveComment.addActionListener(e -> saveAppointmentComment());

        commentCard.add(lblCommentPatient,         BorderLayout.NORTH);
        commentCard.add(txtAppointmentComment,     BorderLayout.CENTER);
        commentCard.add(btnSaveComment,            BorderLayout.EAST);

        // ── Action buttons row ───────────────────────────────
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 6));
        btnRow.setBackground(new Color(245, 247, 250));

        JButton btnRefresh   = new JButton("Refresh");
        JButton btnCompleted = new JButton("Mark Completed");
        JButton btnCancel    = new JButton("Cancel Appointment");

        styleBtn(btnRefresh,   new Color(76, 175, 80));
        styleBtn(btnCompleted, new Color(33, 150, 243));
        styleBtn(btnCancel,    new Color(220, 53, 69));

        btnRefresh.addActionListener(e   -> loadTodayAppointments());
        btnCompleted.addActionListener(e -> markCompleted());
        btnCancel.addActionListener(e    -> cancelAppointment());

        btnRow.add(btnRefresh);
        btnRow.add(btnCompleted);
        btnRow.add(btnCancel);

        outer.add(commentCard, BorderLayout.CENTER);
        outer.add(btnRow,      BorderLayout.SOUTH);

        return outer;
    }

    // =========================================
    // Save appointment comment to DB
    // =========================================
    private void saveAppointmentComment() {

        if (selectedAppointmentId == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "⚠️  Please select an appointment first.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql = "UPDATE appointments SET Comment=? WHERE Appointment_Id=?";

        try (Connection con = DBConnection.connect();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, txtAppointmentComment.getText());
            pst.setInt(2, selectedAppointmentId);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(
                    this, "✅  Comment saved.",
                    "Done", JOptionPane.INFORMATION_MESSAGE);

            loadTodayAppointments();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

   
    private void loadTodayAppointments() {

    model.setRowCount(0);
    selectedAppointmentId = -1;
    txtAppointmentComment.setText("");
    lblCommentPatient.setText("Select an appointment to view/edit its comment");

    String selectedFilter = filterBox.getSelectedItem().toString();
    String phoneFilter    = txtPhone.getText().trim();
    boolean filterByPhone = !phoneFilter.isEmpty();

    // Build SQL dynamically – add phone LIKE clause only when needed
    StringBuilder sqlBuilder = new StringBuilder(
        "SELECT " +
        "    a.Appointment_Id, " +
        "    p.Name            AS PatientName, " +
        "    p.Contact_Number  AS Phone, " +
        "    p.Health_Comment  AS HealthComment, " +
        "    a.Comment         AS ApptComment, " +
        "    a.Status, " +
        "    a.Date, " +
        "    a.Time " +
        "FROM appointments a " +
        "JOIN patient p " +
        "    ON a.Patient_Id = p.Patient_Id " +
        "WHERE a.Doctor_Id = ? "
    );

    if (filterByPhone) {
        sqlBuilder.append("AND p.Contact_Number LIKE ? ");
    }

    sqlBuilder.append("ORDER BY a.Date ASC, a.Time ASC");

    try (Connection con = DBConnection.connect();
         PreparedStatement pst =
                 con.prepareStatement(sqlBuilder.toString())) {

        int idx = 1;
        pst.setInt(idx++, doctorId);

        if (filterByPhone) {
            pst.setString(idx, "%" + phoneFilter + "%");
        }

        ResultSet rs = pst.executeQuery();

        String today =
                new SimpleDateFormat("dd-MM-yyyy")
                .format(new Date());
        SimpleDateFormat timeFmt = new SimpleDateFormat("hh:mm a");
        Date now = new Date();

        // auto-complete: update Upcoming → Completed in DB when time has passed
        PreparedStatement updatePst = con.prepareStatement(
            "UPDATE appointments SET Status='Completed' WHERE Appointment_Id=?");

        int rowNum = 1;
        int displayCount = 0;

        while (rs.next()) {

            String dateStr = rs.getString("Date");
            String timeStr = rs.getString("Time");
            String status  = rs.getString("Status");
            if (status == null || status.isEmpty()) status = "Upcoming";

            if ("Upcoming".equals(status)) {
                boolean hasPassed = false;
                try {
                    if (dateStr.compareTo(today) < 0) {
                        hasPassed = true;
                    } else if (dateStr.equals(today)) {
                        Date t = timeFmt.parse(timeStr);
                        if (t.before(now)) hasPassed = true;
                    }
                } catch (Exception ignore) {}

                if (hasPassed) {
                    status = "Completed";
                    updatePst.setInt(1, rs.getInt("Appointment_Id"));
                    updatePst.executeUpdate();
                }
            }

            // apply status filter
            if (!selectedFilter.equals("All") && !selectedFilter.equals(status)) continue;

            String phone = rs.getString("Phone");
            String healthComment = rs.getString("HealthComment");
            String apptComment   = rs.getString("ApptComment");

            model.addRow(new Object[]{
                rowNum++,
                rs.getString("PatientName"),
                phone != null ? phone : "—",
                dateStr,
                timeStr,
                status,
                healthComment != null ? healthComment : "—",
                apptComment   != null ? apptComment   : ""
            });
            displayCount++;
        }

        lblTotal.setText(
            "Showing: " + displayCount
            + " appointment"
            + (displayCount != 1 ? "s" : "")
            + "   ");

    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(
                this,
                "Error loading appointments:\n"
                + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }
}

    // =========================================
    // Mark selected appointment as Completed
    // =========================================
    private void markCompleted() {

        if (selectedAppointmentId == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "⚠️  Please select an appointment first.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql =
            "UPDATE appointments SET Status='Completed' " +
            "WHERE Appointment_Id = ?";

        try (Connection con = DBConnection.connect();
             PreparedStatement pst =
                     con.prepareStatement(sql)) {

            pst.setInt(1, selectedAppointmentId);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "✅  Appointment marked as Completed.",
                    "Done",
                    JOptionPane.INFORMATION_MESSAGE);

            loadTodayAppointments();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    this, "Error: " + e.getMessage());
        }
    }

    // =========================================
    // Cancel selected appointment
    // =========================================
    private void cancelAppointment() {

        if (selectedAppointmentId == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "⚠️  Please select an appointment first.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Mark this appointment as Cancelled?",
                "Confirm",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION)
            return;

        String sql =
            "UPDATE appointments SET Status='Cancelled' " +
            "WHERE Appointment_Id = ?";

        try (Connection con = DBConnection.connect();
             PreparedStatement pst =
                     con.prepareStatement(sql)) {

            pst.setInt(1, selectedAppointmentId);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "Appointment marked as Cancelled.",
                    "Done",
                    JOptionPane.INFORMATION_MESSAGE);

            loadTodayAppointments();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    this, "Error: " + e.getMessage());
        }
    }

    // =========================================
    // Get real Appointment_Id for selected row
    // =========================================
    private int getAppointmentId(int row) {

    String dateStr =
            model.getValueAt(row, 3).toString();  
    String patientName =
            model.getValueAt(row, 1).toString();
    String time =
            model.getValueAt(row, 4).toString();

    String sql =
        "SELECT a.Appointment_Id " +
        "FROM appointments a " +
        "JOIN patient p " +
        "    ON a.Patient_Id = p.Patient_Id " +
        "WHERE a.Doctor_Id = ? " +
        "  AND a.Date      = ? " +
        "  AND a.Time      = ? " +
        "  AND p.Name      = ?";

    try (Connection con = DBConnection.connect();
         PreparedStatement pst =
                 con.prepareStatement(sql)) {

        pst.setInt(1, doctorId);
        pst.setString(2, dateStr);           
        pst.setString(3, time);
        pst.setString(4, patientName);

        ResultSet rs = pst.executeQuery();
        if (rs.next())
            return rs.getInt("Appointment_Id");

    } catch (Exception e) {
        e.printStackTrace();
    }

    return -1;
}
    // =========================================
    // Button style helper
    // =========================================
    private void styleBtn(JButton btn, Color bg) {
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(
                new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorder(
                BorderFactory.createEmptyBorder(
                        8, 18, 8, 18));
        btn.setCursor(Cursor.getPredefinedCursor(
                Cursor.HAND_CURSOR));
    }

    // =========================================
    // Status cell renderer
    // =========================================
    static class StatusRenderer
            extends DefaultTableCellRenderer {

        @Override
        public Component
        getTableCellRendererComponent(
                JTable table, Object value,
                boolean isSelected,
                boolean hasFocus,
                int row, int col) {

            super.getTableCellRendererComponent(
                    table, value,
                    isSelected, hasFocus,
                    row, col);

            setHorizontalAlignment(CENTER);

            if (!isSelected) {
                if ("Completed".equals(value)) {
                    setBackground(
                            new Color(220, 240, 220));
                    setForeground(
                            new Color(30, 120, 30));
                } else if ("Cancelled".equals(value)) {
                    setBackground(
                            new Color(255, 220, 220));
                    setForeground(
                            new Color(180, 30, 30));
                } else {
                    setBackground(
                            new Color(255, 243, 200));
                    setForeground(
                            new Color(150, 90, 0));
                }
            } else {
                setBackground(
                        new Color(102, 126, 234));
                setForeground(Color.WHITE);
            }

            return this;
        }
    }
}