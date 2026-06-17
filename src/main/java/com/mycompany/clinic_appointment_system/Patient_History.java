package com.mycompany.clinic_appointment_system;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Patient_History extends JFrame {

    private DefaultTableModel model =
        new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

    private JTable table = new JTable(model);

    private JTextField txtPhone = new JTextField(20);
    private JButton    btnSearch = new JButton("Search");

    private JComboBox<String> filterBox =
        new JComboBox<>(new String[]{"All", "Upcoming", "Completed", "Cancelled"});

    private JLabel lblName       = new JLabel("—");
    private JLabel lblPhone      = new JLabel("—");
    private JLabel lblTotal      = new JLabel("—");
    private JLabel lblUpcoming   = new JLabel("—");
    private JLabel lblDone       = new JLabel("—");
    private JLabel lblCancelled  = new JLabel("—");

    // store current patientId for re-filtering
    private int currentPatientId = -1;

    // =========================================
    // Constructor
    // =========================================
    public Patient_History() {

        setTitle("Patient History");
        setSize(1000, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(new Color(245, 247, 250));

        add(buildTopBar(),    BorderLayout.NORTH);
        add(buildCenter(),    BorderLayout.CENTER);

        setVisible(true);
    }

    // =========================================
    // Top bar — search
    // =========================================
    private JPanel buildTopBar() {

        JPanel bar = new JPanel(new BorderLayout(12, 0));
        bar.setBackground(new Color(102, 126, 234));
        bar.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JLabel title = new JLabel("🗂️  Patient History");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(Color.WHITE);

        txtPhone.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPhone.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 190, 240)),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));

        styleBtn(btnSearch, new Color(255, 255, 255), new Color(60, 80, 180));

        txtPhone.addActionListener(e -> searchPatient());
        btnSearch.addActionListener(e -> searchPatient());
        filterBox.addActionListener(e -> {
            if (currentPatientId != -1) loadHistory(currentPatientId);
        });

        filterBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        filterBox.setBackground(Color.WHITE);
        filterBox.setPreferredSize(new Dimension(120, 30));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        right.add(new JLabel("Filter:") {{
            setForeground(new Color(210, 220, 255));
            setFont(new Font("Segoe UI", Font.BOLD, 13));
        }});
        right.add(filterBox);
        right.add(new JLabel("  📞") {{
            setForeground(new Color(210, 220, 255));
        }});
        right.add(txtPhone);
        right.add(btnSearch);

        bar.add(title, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);

        return bar;
    }

    // =========================================
    // Center — info cards + table
    // =========================================
    private JPanel buildCenter() {

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setBackground(new Color(245, 247, 250));
        center.setBorder(BorderFactory.createEmptyBorder(12, 15, 10, 15));

        center.add(buildInfoCards(), BorderLayout.NORTH);
        center.add(buildTablePanel(), BorderLayout.CENTER);

        return center;
    }

    // =========================================
    // Info cards row
    // =========================================
    private JPanel buildInfoCards() {

        JPanel row = new JPanel(new GridLayout(1, 6, 10, 0));
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(0, 72));

        row.add(buildCard("Patient",    lblName,      new Color(102, 126, 234)));
        row.add(buildCard("Phone",      lblPhone,     new Color(76,  175,  80)));
        row.add(buildCard("Total",      lblTotal,     new Color(33,  150, 243)));
        row.add(buildCard("Completed",  lblDone,      new Color(76,  175,  80)));
        row.add(buildCard("Upcoming",   lblUpcoming,  new Color(255, 152,   0)));
        row.add(buildCard("Cancelled",  lblCancelled, new Color(220,  53,  69)));

        return row;
    }

    private JPanel buildCard(String title, JLabel valueLabel, Color accent) {

        JPanel card = new JPanel(new GridLayout(2, 1, 0, 2));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 235)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));

        JLabel lTitle = new JLabel(title);
        lTitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lTitle.setForeground(new Color(120, 130, 150));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        valueLabel.setForeground(accent);

        card.add(lTitle);
        card.add(valueLabel);

        return card;
    }

    // =========================================
    // Table panel
    // =========================================
    private JPanel buildTablePanel() {

        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setOpaque(false);

        // ----- columns -----
        model.addColumn("#");
        model.addColumn("Doctor");
        model.addColumn("Specialty");
        model.addColumn("Date");
        model.addColumn("Time");
        model.addColumn("Status");

        // ----- table style -----
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setGridColor(new Color(220, 225, 235));
        table.setSelectionBackground(new Color(102, 126, 234));
        table.setSelectionForeground(Color.WHITE);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));

        // ----- header style -----
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(60, 80, 180));
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setPreferredSize(new Dimension(0, 33));

        // ----- column widths -----
        int[] widths = {35, 200, 160, 110, 100, 100};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        // ----- center cols -----
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        for (int col : new int[]{0, 3, 4}) {
            table.getColumnModel().getColumn(col).setCellRenderer(center);
        }

        // ----- status renderer -----
        table.getColumnModel().getColumn(5).setCellRenderer(new StatusRenderer());

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(200, 210, 230)));

        JLabel lbl = new JLabel("Appointment History");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(new Color(60, 80, 160));

        panel.add(lbl,    BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    // =========================================
    // Search patient by phone
    // =========================================
    private void searchPatient() {

        String phone = txtPhone.getText().trim();

        if (phone.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "⚠️  Please enter a phone number.",
                    "Empty Field",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // ----- 1. get patient info -----
        String patientSql =
            "SELECT Patient_Id, Name, Contact_Number " +
            "FROM patient " +
            "WHERE Contact_Number = ?";

        int patientId = -1;

        try (Connection con = DBConnection.connect();
             PreparedStatement pst = con.prepareStatement(patientSql)) {

            pst.setString(1, phone);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                patientId = rs.getInt("Patient_Id");
                currentPatientId = patientId;
                lblName.setText(rs.getString("Name"));
                lblPhone.setText(rs.getString("Contact_Number"));
            } else {
                JOptionPane.showMessageDialog(this,
                        "❌  No patient found with this phone number.",
                        "Not Found",
                        JOptionPane.WARNING_MESSAGE);
                clearAll();
                return;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return;
        }

        // ----- 2. load appointments -----
        loadHistory(patientId);
    }

    // =========================================
    // Load all appointments for patient
    // =========================================
    private void loadHistory(int patientId) {

        model.setRowCount(0);

        String selectedFilter = filterBox.getSelectedItem().toString();

        String sql =
            "SELECT " +
            "    a.Appointment_Id, " +
            "    a.Date, " +
            "    a.Time, " +
            "    a.Status, " +
            "    d.Name       AS DoctorName, " +
            "    d.Specialty  AS Specialty " +
            "FROM appointments a " +
            "JOIN doctors d ON a.Doctor_Id = d.Doctor_Id " +
            "WHERE a.Patient_Id = ? " +
            "ORDER BY a.Date DESC, a.Time DESC";

        int total = 0, done = 0, upcoming = 0, cancelled = 0;

        try (Connection con = DBConnection.connect();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, patientId);
            ResultSet rs = pst.executeQuery();

            String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
            SimpleDateFormat timeFmt = new SimpleDateFormat("hh:mm a");
            Date now = new Date();

            PreparedStatement updatePst = con.prepareStatement(
                "UPDATE appointments SET Status='Completed' WHERE Appointment_Id=?");

            int rowNum = 1;

            while (rs.next()) {

                String dateStr    = rs.getString("Date");
                String timeStr    = rs.getString("Time");
                String doctorName = rs.getString("DoctorName");
                String specialty  = rs.getString("Specialty");
                String status     = rs.getString("Status");
                if (status == null || status.isEmpty()) status = "Upcoming";

                // auto-complete if Upcoming and time has passed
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

                // count all statuses regardless of filter
                total++;
                if ("Completed".equals(status))       done++;
                else if ("Cancelled".equals(status))  cancelled++;
                else                                  upcoming++;

                // apply filter
                if (!selectedFilter.equals("All") && !selectedFilter.equals(status)) continue;

                model.addRow(new Object[]{
                    rowNum++,
                    doctorName,
                    specialty  != null ? specialty : "—",
                    dateStr,
                    timeStr,
                    status
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error loading history:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // ----- update cards -----
        lblTotal.setText(String.valueOf(total));
        lblDone.setText(String.valueOf(done));
        lblUpcoming.setText(String.valueOf(upcoming));
        lblCancelled.setText(String.valueOf(cancelled));
    }

    // =========================================
    // Clear all on no result
    // =========================================
    private void clearAll() {
        model.setRowCount(0);
        currentPatientId = -1;
        lblName.setText("—");
        lblPhone.setText("—");
        lblTotal.setText("—");
        lblDone.setText("—");
        lblUpcoming.setText("—");
        lblCancelled.setText("—");
    }

    // =========================================
    // Button style
    // =========================================
    private void styleBtn(JButton btn, Color fg, Color bg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(7, 16, 7, 16));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    // =========================================
    // Status renderer
    // =========================================
    static class StatusRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value,
                boolean isSelected, boolean hasFocus,
                int row, int col) {

            super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, col);

            setHorizontalAlignment(SwingConstants.CENTER);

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