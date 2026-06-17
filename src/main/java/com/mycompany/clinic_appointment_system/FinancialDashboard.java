package com.mycompany.clinic_appointment_system;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.sql.*;


public class FinancialDashboard extends JFrame {

    // ── Colors ─────────────────────────────────────────────
    private static final Color BG           = new Color(245, 247, 252);
    private static final Color ACCENT_BLUE  = new Color(102, 126, 234);
    private static final Color ACCENT_GREEN = new Color(76, 175, 80);
    private static final Color LABEL_COLOR  = new Color(130, 140, 160);
    private static final Color CARD_BG      = Color.WHITE;
    private static final Color CARD_BORDER  = new Color(220, 225, 235);
    private static final Color HEADER_BG    = new Color(63, 81, 181);

    // ── Panels ─────────────────────────────────────────────
    private final JPanel formPanel  = new JPanel();
    private final JPanel tablePanel = new JPanel();

    // ── Form Components ───────────────────────────────────
    private final JComboBox<String> doctorBox = new JComboBox<>();
    private final JTextField txtPrice = new JTextField(10);

    private final JLabel lblSpecialty = new JLabel("-");
    private final JLabel lblCurrentPrice = new JLabel("-");

    private int selectedDoctorId = -1;

    // ── Table ──────────────────────────────────────────────
    private final DefaultTableModel tableModel = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };

    private final JTable table = new JTable(tableModel);

    // ── Summary Labels ────────────────────────────────────
    private final JLabel lblTotalRevenue = new JLabel("0 EGP");
    private final JLabel lblTotalPatients = new JLabel("0");
    private final JLabel lblPaidCount = new JLabel("0");
    private final JLabel lblPendingRevenue = new JLabel("0 EGP");

    public FinancialDashboard() {

        setTitle("Financial Dashboard");
        setSize(1400, 820);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        buildHeader();
        buildSummaryBar();
        buildForm();
        buildTable();

        JSplitPane split = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                formPanel,
                tablePanel
        );

        split.setDividerLocation(370);
        split.setDividerSize(3);
        split.setBorder(null);

        add(split, BorderLayout.CENTER);

        loadDoctors();
        loadFinancialTable();

        setVisible(true);
    }

    // ═══════════════════════════════════════════════════════
    // HEADER
    // ═══════════════════════════════════════════════════════
    private void buildHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(ACCENT_BLUE);
        header.setPreferredSize(new Dimension(100, 80));

        JLabel title = new JLabel("  Financial Dashboard");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));

        header.add(title, BorderLayout.WEST);

        JButton btnExport = new JButton("Export to Excel");

        btnExport.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnExport.setBackground(new Color(76, 175, 80));
        btnExport.setForeground(Color.WHITE);
        btnExport.setFocusPainted(false);
        btnExport.setBorderPainted(false);
        btnExport.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnExport.setPreferredSize(new Dimension(190, 42));

        btnExport.addActionListener(e -> exportToExcel());

        JPanel eastPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 18));
        eastPanel.setOpaque(false);

        eastPanel.add(btnExport);

        header.add(eastPanel, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
    }

    // ═══════════════════════════════════════════════════════
    // SUMMARY BAR
    // ═══════════════════════════════════════════════════════
    private void buildSummaryBar() {

        JPanel bar = new JPanel(new GridLayout(1, 4, 12, 0));

        bar.setBackground(BG);

        bar.setBorder(BorderFactory.createEmptyBorder(12, 16, 4, 16));

        bar.add(summaryCard("Total Revenue", lblTotalRevenue,
                new Color(102, 126, 234)));

        bar.add(summaryCard("Total Patients", lblTotalPatients,
                new Color(76, 175, 80)));

        bar.add(summaryCard("Paid Appointments", lblPaidCount,
                new Color(33, 150, 243)));

        bar.add(summaryCard("Pending Revenue", lblPendingRevenue,
                new Color(255, 152, 0)));

        add(bar, BorderLayout.SOUTH);
    }

    private JPanel summaryCard(String title, JLabel valueLabel, Color accent) {

        JPanel card = new JPanel();

        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        card.setBackground(CARD_BG);

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER, 1, true),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));

        JLabel lbl = new JLabel(title);

        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbl.setForeground(LABEL_COLOR);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLabel.setForeground(accent);

        card.add(lbl);
        card.add(Box.createVerticalStrut(6));
        card.add(valueLabel);

        return card;
    }

    // ═══════════════════════════════════════════════════════
    // FORM
    // ═══════════════════════════════════════════════════════
    private void buildForm() {

        formPanel.setPreferredSize(new Dimension(360, 600));

        formPanel.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        formPanel.setBackground(BG);

        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));

        doctorBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        doctorBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        doctorBox.addActionListener(e -> onDoctorSelected());

        lblSpecialty.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblCurrentPrice.setFont(new Font("Segoe UI", Font.BOLD, 18));

        txtPrice.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPrice.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        JButton btnSavePrice = actionBtn("Save Price", ACCENT_BLUE);

        JButton btnRefresh = actionBtn("Refresh Table",
                new Color(33, 150, 243));

        btnSavePrice.addActionListener(e -> savePrice());

        btnRefresh.addActionListener(e -> {
            loadFinancialTable();
            refreshSummary();
        });

        formPanel.add(card("Select Doctor", doctorBox));

        formPanel.add(Box.createVerticalStrut(8));

        formPanel.add(infoCard("Specialty", lblSpecialty));

        formPanel.add(Box.createVerticalStrut(8));

        formPanel.add(infoCard("Current Consultation Price",
                lblCurrentPrice));

        formPanel.add(Box.createVerticalStrut(8));

        formPanel.add(card("New Consultation Price (EGP)", txtPrice));

        formPanel.add(Box.createVerticalStrut(12));

        formPanel.add(btnSavePrice);

        formPanel.add(Box.createVerticalStrut(8));

        formPanel.add(btnRefresh);
    }

    private JPanel card(String title, JComponent input) {

        JPanel c = new JPanel();

        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));

        c.setBackground(CARD_BG);

        c.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER, 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        JLabel lbl = new JLabel(title);

        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));

        c.add(lbl);
        c.add(Box.createVerticalStrut(6));
        c.add(input);

        return c;
    }

    private JPanel infoCard(String title, JLabel value) {

        JPanel c = new JPanel();

        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));

        c.setBackground(CARD_BG);

        c.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER, 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        JLabel lbl = new JLabel(title);

        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));

        c.add(lbl);
        c.add(Box.createVerticalStrut(4));
        c.add(value);

        return c;
    }

    private JButton actionBtn(String text, Color bg) {

        JButton b = new JButton(text);

        b.setBackground(bg);
        b.setForeground(Color.WHITE);

        b.setFocusPainted(false);

        b.setFont(new Font("Segoe UI", Font.BOLD, 14));

        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        return b;
    }

    // ═══════════════════════════════════════════════════════
    // TABLE
    // ═══════════════════════════════════════════════════════
    private void buildTable() {

        tableModel.addColumn("Appointment ID");
        tableModel.addColumn("Patient Name");
        tableModel.addColumn("Doctor");
        tableModel.addColumn("Specialty");
        tableModel.addColumn("Date");
        tableModel.addColumn("Time");
        tableModel.addColumn("Consultation Price");
        tableModel.addColumn("Payment Status");

        table.setRowHeight(35);

        table.getTableHeader().setBackground(HEADER_BG);

        table.getTableHeader().setForeground(Color.WHITE);

        table.getColumnModel().getColumn(6)
                .setCellRenderer(new PriceRenderer());

        table.getColumnModel().getColumn(7)
                .setCellRenderer(new PaymentStatusRenderer());

        JScrollPane scroll = new JScrollPane(table);

        tablePanel.setLayout(new BorderLayout());

        tablePanel.add(scroll, BorderLayout.CENTER);
        
        JButton btnConfirmPayment = new JButton("Confirm Payment");

btnConfirmPayment.setFont(new Font("Segoe UI", Font.BOLD, 14));
btnConfirmPayment.setBackground(new Color(76,175,80));
btnConfirmPayment.setForeground(Color.WHITE);

btnConfirmPayment.addActionListener(e -> confirmPayment());

JPanel bottomPanel = new JPanel();
bottomPanel.add(btnConfirmPayment);

tablePanel.add(bottomPanel, BorderLayout.SOUTH);
    }

    // ═══════════════════════════════════════════════════════
    // LOAD DOCTORS
    // ═══════════════════════════════════════════════════════
    private boolean isLoadingDoctors = false;

private void loadDoctors() {

    isLoadingDoctors = true;

    try (
            Connection conn = DBConnection.connect();
            PreparedStatement pst =
                    conn.prepareStatement("SELECT * FROM doctors");
            ResultSet rs = pst.executeQuery()
    ) {

        doctorBox.removeAllItems();

        while (rs.next()) {
            doctorBox.addItem(rs.getString("Name"));
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    isLoadingDoctors = false;

    if (doctorBox.getItemCount() > 0) {
        doctorBox.setSelectedIndex(0);
        onDoctorSelected();
    }

}

    private void onDoctorSelected() {
        if (isLoadingDoctors) return;
        if (doctorBox.getSelectedItem() == null) return;

        String name = doctorBox.getSelectedItem().toString();

        try (
                Connection con = DBConnection.connect();

                PreparedStatement pst = con.prepareStatement(
                        "SELECT Doctor_Id, Specialty, Consultation_Price " +
                                "FROM doctors WHERE Name=?")
        ) {

            pst.setString(1, name);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {

                selectedDoctorId = rs.getInt("Doctor_Id");

                lblSpecialty.setText(rs.getString("Specialty"));

                double price = rs.getDouble("Consultation_Price");

                lblCurrentPrice.setText(
                        price > 0 ? price + " EGP" : "Not Set Yet"
                );

                txtPrice.setText(
                        price > 0 ? String.valueOf((int) price) : ""
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ═══════════════════════════════════════════════════════
    // SAVE PRICE
    // ═══════════════════════════════════════════════════════
    private void savePrice() {

        if (selectedDoctorId == -1) {

            JOptionPane.showMessageDialog(this,
                    "Please select a doctor first.");

            return;
        }

        String raw = txtPrice.getText().trim();

        if (raw.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Please enter consultation price.");

            return;
        }

        double price;

        try {

            price = Double.parseDouble(raw);

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(this,
                    "Price must be numeric.");

            return;
        }

        try (
                Connection conn = DBConnection.connect();

                PreparedStatement pst = conn.prepareStatement(
                        "UPDATE doctors " +
                                "SET Consultation_Price=? " +
                                "WHERE Doctor_Id=?")
        ) {

            pst.setDouble(1, price);

            pst.setInt(2, selectedDoctorId);

            pst.executeUpdate();

            JOptionPane.showMessageDialog(this,
                    "Price saved successfully!");

            onDoctorSelected();

            loadFinancialTable();

            refreshSummary();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ═══════════════════════════════════════════════════════
    // LOAD TABLE
    // ═══════════════════════════════════════════════════════
    private void loadFinancialTable() {

        tableModel.setRowCount(0);

       String sql =
    "SELECT a.Appointment_Id, " +
    "p.Name AS PatientName, " +
    "d.Name AS DoctorName, " +
    "d.Specialty, " +
    "a.Date, a.Time, " +
    "d.Consultation_Price, " +
    "a.Payment_Status " +
    "FROM appointments a " +
    "JOIN patient p ON a.Patient_Id = p.Patient_Id " +
    "JOIN doctors d ON a.Doctor_Id = d.Doctor_Id";

        try (
                Connection conn = DBConnection.connect();

                PreparedStatement pst =
                        conn.prepareStatement(sql);

                ResultSet rs = pst.executeQuery()
        ) {

            while (rs.next()) {

                String status = rs.getString("Payment_Status");
if (status == null || status.isEmpty()) status = "Pending";

                tableModel.addRow(new Object[]{

                        rs.getInt("Appointment_Id"),

                        rs.getString("PatientName"),

                        rs.getString("DoctorName"),

                        rs.getString("Specialty"),

                        rs.getString("Date"),

                        rs.getString("Time"),

                        rs.getDouble("Consultation_Price"),

                        status
                });
            }

            refreshSummary();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
  private void confirmPayment() {
    int row = table.getSelectedRow();
    if (row == -1) {
        JOptionPane.showMessageDialog(this, "Please select an appointment.");
        return;
    }

    int appointmentId = (int) tableModel.getValueAt(row, 0);

    try (
        Connection conn = DBConnection.connect();
        PreparedStatement pst = conn.prepareStatement(
            "UPDATE appointments SET Payment_Status='Paid' WHERE Appointment_Id=?")
    ) {
        pst.setInt(1, appointmentId);
        pst.executeUpdate();

        tableModel.setValueAt("Paid", row, 7);
        refreshSummary();
        JOptionPane.showMessageDialog(this, "Payment confirmed successfully!");

    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Failed to save payment: " + e.getMessage());
    }
}

    // ═══════════════════════════════════════════════════════
    // SUMMARY
    // ═══════════════════════════════════════════════════════
    private void refreshSummary() {

    int total = tableModel.getRowCount();

    int paid = 0;

    double revenue = 0;

    double pending = 0;

    for (int r = 0; r < total; r++) {

        double price =
                ((Number) tableModel.getValueAt(r, 6)).doubleValue();

        String status =
                tableModel.getValueAt(r, 7).toString();

        if (status.equals("Paid")) {

            revenue += price;

            paid++;

        } else {

            pending += price;
        }
    }

    lblTotalRevenue.setText(
            String.format("%,.0f EGP", revenue));

    lblTotalPatients.setText(
            String.valueOf(total));

    lblPaidCount.setText(
            String.valueOf(paid));

    lblPendingRevenue.setText(
            String.format("%,.0f EGP", pending));
}
    // ═══════════════════════════════════════════════════════
    // EXPORT
    // ═══════════════════════════════════════════════════════
private void exportToExcel() {

    JFileChooser fc = new JFileChooser();

    fc.setSelectedFile(
            new java.io.File("clinic_financial_report.csv"));

    int res = fc.showSaveDialog(this);

    if (res != JFileChooser.APPROVE_OPTION)
        return;

    java.io.File file = fc.getSelectedFile();

    if (!file.getName().endsWith(".csv")) {

        file = new java.io.File(
                file.getAbsolutePath() + ".csv");
    }

    try (java.io.PrintWriter pw =
                 new java.io.PrintWriter(file)) {

        // Column Names
        for (int c = 0; c < tableModel.getColumnCount(); c++) {

            pw.print(tableModel.getColumnName(c));

            if (c < tableModel.getColumnCount() - 1)
                pw.print(",");
        }

        pw.println();

        // Table Data
        for (int r = 0; r < tableModel.getRowCount(); r++) {

            for (int c = 0; c < tableModel.getColumnCount(); c++) {

                Object value = tableModel.getValueAt(r, c);

                pw.print(value != null ? value.toString() : "");

                if (c < tableModel.getColumnCount() - 1)
                    pw.print(",");
            }

            pw.println();
        }

        JOptionPane.showMessageDialog(this,
                "CSV file exported successfully!");

    } catch (Exception e) {

        e.printStackTrace();

        JOptionPane.showMessageDialog(this,
                "Export failed: " + e.getMessage());
    }
}

    // ═══════════════════════════════════════════════════════
    // RENDERERS
    // ═══════════════════════════════════════════════════════
    static class PriceRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(
                JTable t,
                Object value,
                boolean sel,
                boolean focus,
                int row,
                int col
        ) {

            super.getTableCellRendererComponent(
                    t, value, sel, focus, row, col);

            setHorizontalAlignment(SwingConstants.CENTER);

            if (value instanceof Number) {

                setText(String.format("%,.0f EGP",
                        ((Number) value).doubleValue()));
            }

            return this;
        }
    }
static class PaymentStatusRenderer
        extends DefaultTableCellRenderer {

    @Override
    public Component getTableCellRendererComponent(
            JTable t,
            Object value,
            boolean sel,
            boolean focus,
            int row,
            int col
    ) {

        super.getTableCellRendererComponent(
                t, value, sel, focus, row, col);

        setHorizontalAlignment(SwingConstants.CENTER);

        if ("Paid".equals(value)) {

            setBackground(new Color(220, 240, 220));
            setForeground(new Color(0,100,0));

        } else {

            setBackground(new Color(255, 230, 230));
            setForeground(Color.RED);
        }

        return this;
    }
}

    
}