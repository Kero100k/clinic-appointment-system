package com.mycompany.appointmentsystem;


import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.io.File;

public class DoctorPanel extends JPanel {
    private DashboardPanel dashboardPanel;
    public void setDashboardPanel(DashboardPanel dp) { this.dashboardPanel = dp; }
    private void refreshDashboard() { if (dashboardPanel != null) dashboardPanel.refresh(); }

    private JTextField txtName, txtContact;
    private JComboBox<String> cmbSpecialty;
    private JTable tblDoctors;
    private DefaultTableModel tableModel;

    private AppointmentPanel appointmentPanel;

    public DoctorPanel() {
        initComponents();
        loadTable();
    }

    public void setAppointmentPanel(AppointmentPanel ap) {
        this.appointmentPanel = ap;
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(new Color(0xEA, 0xF7, 0xFB));

        JLabel title = new JLabel("Doctor Manager", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(new Color(100, 60, 160));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        add(title, BorderLayout.NORTH);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 215, 225)),
            BorderFactory.createEmptyBorder(20, 25, 20, 25)));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(7, 8, 7, 8);
        gc.anchor = GridBagConstraints.WEST;
        gc.fill   = GridBagConstraints.HORIZONTAL;

        addRow(card, gc, 0, "Name",         txtName      = makeField());

        gc.gridx = 0; gc.gridy = 1; gc.weightx = 0;
        card.add(makeLabel("Specialty"), gc);
        gc.gridx = 1; gc.weightx = 1.0;
        cmbSpecialty = new JComboBox<>(new String[]{
            "General Practice",
            "Cardiology",
            "Dermatology",
            "Orthopedics",
            "Neurology",
            "Pediatrics",
            "Psychiatry",
            "Surgery",
            "Oncology",
            "Ophthalmology",
            "Dentistry"
        });
        cmbSpecialty.setEditable(false);
        cmbSpecialty.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbSpecialty.setPreferredSize(new Dimension(280, 30));
        card.add(cmbSpecialty, gc);

        addRow(card, gc, 2, "Contact Info", txtContact   = makeField());

        JPanel btnPanel = new JPanel(new GridLayout(4, 1, 5, 10));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0));

        JButton btnAdd    = makeBtn("Add Doctor",    new Color(0x1E, 0x7F, 0x8C), Color.WHITE);
        JButton btnUpdate = makeBtn("Update Doctor", new Color(0x1E, 0x7F, 0x8C), Color.WHITE);
        JButton btnDelete = makeBtn("Delete Doctor", new Color(180, 50, 70),  Color.WHITE);
        JButton btnClear  = makeBtn("Clear",         new Color(120, 120, 120), Color.WHITE);

        btnAdd.addActionListener(e -> addDoctor());
        btnUpdate.addActionListener(e -> updateDoctor());
        btnDelete.addActionListener(e -> deleteDoctor());
        btnClear.addActionListener(e -> clearSelection());

        btnPanel.add(btnAdd); btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete); btnPanel.add(btnClear);

        JPanel formArea = new JPanel(new BorderLayout());
        formArea.setBackground(Color.WHITE);
        formArea.add(card, BorderLayout.CENTER);
        formArea.add(btnPanel, BorderLayout.EAST);
        add(formArea, BorderLayout.CENTER);

        String[] cols = {"ID", "Name", "Specialty", "Contact"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblDoctors = new JTable(tableModel);
        styleTable(tblDoctors);
        tblDoctors.getSelectionModel().addListSelectionListener(e -> fillFields());

        JScrollPane scroll = new JScrollPane(tblDoctors);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(210, 215, 225)));
        scroll.setPreferredSize(new Dimension(0, 220));
        add(scroll, BorderLayout.SOUTH);
    }

    private void addRow(JPanel p, GridBagConstraints gc, int row, String label, JTextField field) {
        gc.gridx = 0; gc.gridy = row; gc.weightx = 0;
        p.add(makeLabel(label), gc);
        gc.gridx = 1; gc.weightx = 1.0;
        p.add(field, gc);
    }

    public void loadTable() {
        tableModel.setRowCount(0);

        File f = new File("data/doctors.csv");
        if (!f.exists()) {

            return;
        }

        List<String[]> rows = FileManager.loadCSV("doctors.csv");
        if (rows.isEmpty()) {

            return;
        }

        for (String[] row : rows) {
            if (row.length >= 4) tableModel.addRow(row);
        }
    }

    private void fillFields() {
        int row = tblDoctors.getSelectedRow();
        if (row == -1) return;
        txtName.setText((String) tableModel.getValueAt(row, 1));
        cmbSpecialty.setSelectedItem((String) tableModel.getValueAt(row, 2));
        txtContact.setText((String) tableModel.getValueAt(row, 3));
    }

    private void addDoctor() {
        String name = txtName.getText().trim();
        if (name.isEmpty()) { JOptionPane.showMessageDialog(this, "Name is required!"); return; }

        if (name.contains(",") || txtContact.getText().contains(",")) {
            JOptionPane.showMessageDialog(this, "Fields cannot contain commas (,).");
            return;
        }

        File f = new File("data/doctors.csv");
        if (tableModel.getRowCount() > 0 && !f.exists()) {
            JOptionPane.showMessageDialog(this,
                "Warning: doctors.csv was deleted or moved.\nYour previous data has been lost.\nSaving new entry now.",
                "Data Loss Warning", JOptionPane.WARNING_MESSAGE);
        }

        List<String[]> rows = FileManager.loadCSV("doctors.csv");
        rows.add(new String[]{
            String.valueOf(FileManager.getNextId("doctors.csv")),
            name, (String)cmbSpecialty.getSelectedItem(), txtContact.getText().trim()
        });
        FileManager.saveCSV("doctors.csv", "id,name,specialty,contact", rows);
        loadTable(); clearFields();

        if (appointmentPanel != null) appointmentPanel.loadDoctorDropdown();

        JOptionPane.showMessageDialog(this, "Doctor added!");
    }

    private void updateDoctor() {
        int row = tblDoctors.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a doctor first!"); return; }

        String currentName = (String) tableModel.getValueAt(row, 1);
        String currentSpecialty = (String) tableModel.getValueAt(row, 2);
        String currentContact = (String) tableModel.getValueAt(row, 3);

        String newName = txtName.getText().trim();
        String newSpecialty = (String) cmbSpecialty.getSelectedItem();
        String newContact = txtContact.getText().trim();

        if (currentName.equals(newName) && currentSpecialty.equals(newSpecialty) &&
            currentContact.equals(newContact)) {
            JOptionPane.showMessageDialog(this, "No changes detected. Please modify at least one field.",
                "No Changes", JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<String[]> rows = FileManager.loadCSV("doctors.csv");
        if (row >= rows.size()) return;
        rows.get(row)[1] = newName;
        rows.get(row)[2] = newSpecialty;
        rows.get(row)[3] = newContact;
        FileManager.saveCSV("doctors.csv", "id,name,specialty,contact", rows);
        loadTable(); clearFields();

        if (appointmentPanel != null) appointmentPanel.loadDoctorDropdown();

        JOptionPane.showMessageDialog(this, "Doctor updated!");
    }

    private void deleteDoctor() {
        int row = tblDoctors.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a doctor first!"); return; }
        if (JOptionPane.showConfirmDialog(this, "Delete this doctor?", "Confirm",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        List<String[]> rows = FileManager.loadCSV("doctors.csv");
        rows.remove(row);
        FileManager.saveCSV("doctors.csv", "id,name,specialty,contact", rows);
        loadTable(); clearFields();

        if (appointmentPanel != null) appointmentPanel.loadDoctorDropdown();
    }

    private void clearSelection() {
        tableModel.setRowCount(0);
    }

    private void clearFields() {
        txtName.setText("");
        cmbSpecialty.setSelectedIndex(0);
        txtContact.setText("");
        tblDoctors.clearSelection();
    }

    private JTextField makeField() {
        JTextField f = new JTextField();
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setPreferredSize(new Dimension(280, 30));
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 200)),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        return f;
    }

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        l.setPreferredSize(new Dimension(120, 24));
        return l;
    }

    private JButton makeBtn(String text, Color bg, Color fg) {
        JButton b = new JButton(text);
        b.setBackground(bg); b.setForeground(fg);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setFocusPainted(false); b.setOpaque(true); b.setBorderPainted(false);
        b.setPreferredSize(new Dimension(150, 35));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void styleTable(JTable t) {
        t.setRowHeight(26);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setSelectionBackground(new Color(0xBF, 0xEA, 0xF2));
        t.setGridColor(new Color(220, 225, 235));
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setShowGrid(true);

        javax.swing.table.DefaultTableCellRenderer headerRenderer =
            new javax.swing.table.DefaultTableCellRenderer() {
                @Override
                public java.awt.Component getTableCellRendererComponent(
                        JTable table, Object value, boolean isSelected,
                        boolean hasFocus, int row, int col) {
                    super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                    setBackground(new Color(0x1E, 0x7F, 0x8C));
                    setForeground(Color.WHITE);
                    setFont(new Font("Segoe UI", Font.BOLD, 13));
                    setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(0x63, 0xC9, 0xD6)),
                        BorderFactory.createEmptyBorder(4, 8, 4, 8)
                    ));
                    setHorizontalAlignment(SwingConstants.LEFT);
                    setOpaque(true);
                    return this;
                }
            };
        for (int i = 0; i < t.getColumnCount(); i++) {
            t.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
        }
        t.getTableHeader().setPreferredSize(new Dimension(0, 36));
        t.getTableHeader().setReorderingAllowed(false);
    }
}
