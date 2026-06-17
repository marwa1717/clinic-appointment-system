package com.mycompany.clinic_appointment_system;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import javax.swing.table.DefaultTableModel;

public class PatientFormWindow extends JFrame {

    JSplitPane splitPane;

    JPanel formPanel = new JPanel();
    JPanel tablePanel = new JPanel();

    DefaultTableModel model = new DefaultTableModel();

    JTable table = new JTable(model);

    JTextField txtName    = new JTextField(10);
    JTextField txtAge     = new JTextField(10);
    JTextField txtPhone   = new JTextField(10);
    JTextField txtEmail   = new JTextField(10);

    JTextArea txtHealthComment = new JTextArea(4, 20);

    // ── shared colors ──────────────────────────────────────
    private static final Color BG           = new Color(245, 247, 252);
    private static final Color CARD_BG      = Color.WHITE;
    private static final Color CARD_BORDER  = new Color(220, 225, 235);
    private static final Color ACCENT_BLUE  = new Color(102, 126, 234);
    private static final Color ACCENT_GREEN = new Color( 76, 175,  80);
    private static final Color ACCENT_RED   = new Color(239,  83,  80);
    private static final Color LABEL_COLOR  = new Color(130, 140, 160);

    public PatientFormWindow(JFrame parent) {

        setTitle("Patients Dashboard");
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // ── HEADER ─────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(ACCENT_BLUE);
        header.setPreferredSize(new Dimension(100, 70));

        JLabel title = new JLabel("  Patients Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // ── TABLE ──────────────────────────────────────────
        model.addColumn("ID");
        model.addColumn("Name");
        model.addColumn("Age");
        model.addColumn("Phone");
        model.addColumn("Email");
        model.addColumn("Health Comment");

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

        loadPatients();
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

    private JButton createActionButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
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
        styleInput(txtAge);
        styleInput(txtPhone);
        styleInput(txtEmail);

        txtHealthComment.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtHealthComment.setBackground(CARD_BG);
        txtHealthComment.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        txtHealthComment.setLineWrap(true);
        txtHealthComment.setWrapStyleWord(true);
        txtHealthComment.setAlignmentX(Component.LEFT_ALIGNMENT);

        // ─── CARD: Name ───────────────────────────────────
        JPanel nameCard = createCard();
        nameCard.add(createSectionLabel("Full Name"));
        nameCard.add(Box.createVerticalStrut(8));
        nameCard.add(txtName);

        // ─── CARD: Age ────────────────────────────────────
        JPanel ageCard = createCard();
        ageCard.add(createSectionLabel("Age"));
        ageCard.add(Box.createVerticalStrut(8));
        ageCard.add(txtAge);

        // ─── CARD: Phone ──────────────────────────────────
        JPanel phoneCard = createCard();
        phoneCard.add(createSectionLabel("Phone Number"));
        phoneCard.add(Box.createVerticalStrut(8));
        phoneCard.add(txtPhone);

        // ─── CARD: Email ──────────────────────────────────
        JPanel emailCard = createCard();
        emailCard.add(createSectionLabel("Email Address"));
        emailCard.add(Box.createVerticalStrut(8));
        emailCard.add(txtEmail);

        // ─── CARD: Health Comment ─────────────────────────
        JPanel healthCard = createCard();
        healthCard.add(createSectionLabel("Health Comment"));
        healthCard.add(Box.createVerticalStrut(8));

        JScrollPane commentScroll = new JScrollPane(txtHealthComment);
        commentScroll.setBorder(BorderFactory.createLineBorder(CARD_BORDER, 1, true));
        commentScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        commentScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        healthCard.add(commentScroll);

        // ─── ACTION BUTTONS ───────────────────────────────
        JButton addBtn    = createActionButton("Add Patient",    ACCENT_BLUE);
        JButton editBtn   = createActionButton("Edit Patient",   ACCENT_GREEN);
        JButton deleteBtn = createActionButton("Delete Patient", ACCENT_RED);

        JPanel actionsPanel = new JPanel();
        actionsPanel.setLayout(new BoxLayout(actionsPanel, BoxLayout.Y_AXIS));
        actionsPanel.setBackground(BG);
        actionsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        actionsPanel.add(addBtn);
        actionsPanel.add(Box.createVerticalStrut(10));
        actionsPanel.add(editBtn);
        actionsPanel.add(Box.createVerticalStrut(10));
        actionsPanel.add(deleteBtn);

        // ─── ASSEMBLE ─────────────────────────────────────
        for (JPanel card : new JPanel[]{nameCard, ageCard, phoneCard, emailCard, healthCard}) {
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
        addBtn.addActionListener(e -> addPatient());
        editBtn.addActionListener(e -> editPatient());
        deleteBtn.addActionListener(e -> deletePatient());

        table.getSelectionModel().addListSelectionListener(e -> {

            int row = table.getSelectedRow();

            if (row != -1) {
                txtName.setText(model.getValueAt(row, 1).toString());
                txtAge.setText(model.getValueAt(row, 2).toString());
                txtPhone.setText(model.getValueAt(row, 3).toString());
                txtEmail.setText(model.getValueAt(row, 4).toString());
                txtHealthComment.setText(model.getValueAt(row, 5).toString());
            }
        });
    }

    private void addPatient() {

        try {
            String name    = txtName.getText().trim();
            String ageStr  = txtAge.getText().trim();
            String phone   = txtPhone.getText().trim();
            String email   = txtEmail.getText().trim();
            String comment = txtHealthComment.getText().trim();

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "❗ Please enter the patient's full name.");
                txtName.requestFocus();
                return;
            }
            if (ageStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "❗ Please enter the patient's age.");
                txtAge.requestFocus();
                return;
            }
            int age;
            try {
                age = Integer.parseInt(ageStr);
                if (age <= 0 || age > 150) {
                    JOptionPane.showMessageDialog(this, "❗ Please enter a valid age (1-150).");
                    txtAge.requestFocus();
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "❗ Age must be a number.");
                txtAge.requestFocus();
                return;
            }
            if (phone.isEmpty()) {
                JOptionPane.showMessageDialog(this, "❗ Please enter the phone number.");
                txtPhone.requestFocus();
                return;
            }
            if (!phone.matches("\\d{11}")) {
                JOptionPane.showMessageDialog(this, "❗ Phone number must be exactly 11 digits.");
                txtPhone.requestFocus();
                return;
            }
            if (email.isEmpty()) {
                JOptionPane.showMessageDialog(this, "❗ Please enter the email address.");
                txtEmail.requestFocus();
                return;
            }

            Patient p = new Patient(name, age, phone, email);
            p.setHealthComment(comment);

            PatientDAO.addPatient(p);

            JOptionPane.showMessageDialog(this, "Patient Added ✅");

            clearFields();
            loadPatients();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void editPatient() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select Patient First");
            return;
        }

        try {
            String name   = txtName.getText().trim();
            String ageStr = txtAge.getText().trim();
            String phone  = txtPhone.getText().trim();
            String email  = txtEmail.getText().trim();

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "❗ Please enter the patient's full name.");
                txtName.requestFocus();
                return;
            }
            if (ageStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "❗ Please enter the patient's age.");
                txtAge.requestFocus();
                return;
            }
            int age;
            try {
                age = Integer.parseInt(ageStr);
                if (age <= 0 || age > 150) {
                    JOptionPane.showMessageDialog(this, "❗ Please enter a valid age (1-150).");
                    txtAge.requestFocus();
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "❗ Age must be a number.");
                txtAge.requestFocus();
                return;
            }
            if (phone.isEmpty()) {
                JOptionPane.showMessageDialog(this, "❗ Please enter the phone number.");
                txtPhone.requestFocus();
                return;
            }
            if (!phone.matches("\\d{11}")) {
                JOptionPane.showMessageDialog(this, "❗ Phone number must be exactly 11 digits.");
                txtPhone.requestFocus();
                return;
            }
            if (email.isEmpty()) {
                JOptionPane.showMessageDialog(this, "❗ Please enter the email address.");
                txtEmail.requestFocus();
                return;
            }

            int id = (int) model.getValueAt(row, 0);

            Patient p = new Patient(name, age, phone, email);
            p.setPatientId(id);
            p.setHealthComment(txtHealthComment.getText());

            PatientDAO.updatePatient(p);

            JOptionPane.showMessageDialog(this, "Patient Updated ✅");

            loadPatients();
            clearFields();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void deletePatient() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select Patient First");
            return;
        }

        int id = (int) model.getValueAt(row, 0);

        PatientDAO.deletePatient(id);

        JOptionPane.showMessageDialog(this, "Patient Deleted 🗑️");

        loadPatients();
        clearFields();
    }

    private void loadPatients() {

        model.setRowCount(0);

        ArrayList<Patient> list = PatientDAO.getAllPatients();

        for (Patient p : list) {
            model.addRow(new Object[]{
                p.getPatientId(),
                p.getName(),
                p.getAge(),
                p.getContact_Info_Number(),
                p.getContact_Info_Email(),
                p.getHealthComment()
            });
        }
    }

    private void clearFields() {
        txtName.setText("");
        txtAge.setText("");
        txtPhone.setText("");
        txtEmail.setText("");
        txtHealthComment.setText("");
    }
}