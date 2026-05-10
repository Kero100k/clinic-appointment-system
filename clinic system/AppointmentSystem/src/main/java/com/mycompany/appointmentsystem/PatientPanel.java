package com.mycompany.appointmentsystem;


import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.io.File;
import java.util.*;
import java.util.List;

public class PatientPanel extends JPanel {
    private DashboardPanel dashboardPanel;
    public void setDashboardPanel(DashboardPanel dp) { this.dashboardPanel = dp; }
    private void refreshDashboard() { if (dashboardPanel != null) dashboardPanel.refresh(); }

    private JTextField txtName, txtAge, txtContact, txtAddress;
    private JTextField txtSearch;
    private JTable tblPatients;
    private DefaultTableModel tableModel;

    public PatientPanel() {
        initComponents();
        loadTable("");
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(new Color(0xEA, 0xF7, 0xFB));

        JLabel title = new JLabel("Patient Manager", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(new Color(40, 80, 140));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        add(title, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 10));
        centerPanel.setBackground(new Color(0xEA, 0xF7, 0xFB));

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 215, 225)),
            BorderFactory.createEmptyBorder(20, 25, 20, 25)
        ));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(7, 8, 7, 8);
        gc.anchor = GridBagConstraints.WEST;
        gc.fill   = GridBagConstraints.HORIZONTAL;

        addFormRow(card, gc, 0, "Name",           txtName    = makeField());
        addFormRow(card, gc, 1, "Age",             txtAge     = makeField());
        addFormRow(card, gc, 2, "Contact Number",  txtContact = makeField());
        addFormRow(card, gc, 3, "Address",         txtAddress = makeField());

        txtAge.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isDigit(c) && c != java.awt.event.KeyEvent.VK_BACK_SPACE) {
                    e.consume();
                }
            }
        });

        JPanel btnPanel = new JPanel(new GridLayout(4, 1, 5, 10));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0));

        JButton btnAdd    = makeBtn("Add New Patient", new Color(0x1E, 0x7F, 0x8C), Color.WHITE);
        JButton btnUpdate = makeBtn("Update Patient",  new Color(0x1E, 0x7F, 0x8C), Color.WHITE);
        JButton btnDelete = makeBtn("Delete Patient",  new Color(180, 50, 70),  Color.WHITE);
        JButton btnClear  = makeBtn("Clear",           new Color(120, 120, 120), Color.WHITE);

        btnAdd.addActionListener(e -> addPatient());
        btnUpdate.addActionListener(e -> updatePatient());
        btnDelete.addActionListener(e -> deletePatient());
        btnClear.addActionListener(e -> clearSelection());

        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);

        JPanel formArea = new JPanel(new BorderLayout());
        formArea.setBackground(Color.WHITE);
        formArea.add(card, BorderLayout.CENTER);
        formArea.add(btnPanel, BorderLayout.EAST);

        JPanel searchPanel = new JPanel(new BorderLayout(8, 0));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 215, 225)),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)));

        JLabel searchLbl = new JLabel("Search Patient: ");
        searchLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        searchPanel.add(searchLbl, BorderLayout.WEST);

        txtSearch = new JTextField();
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 200)),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        txtSearch.addActionListener(e -> loadTable(txtSearch.getText().trim()));

        JButton btnSearch = makeSmallBtn("Search", new Color(0x1E, 0x7F, 0x8C));
        JButton btnShowAll = makeSmallBtn("Show All", new Color(100, 100, 100));
        btnSearch.addActionListener(e -> loadTable(txtSearch.getText().trim()));
        btnShowAll.addActionListener(e -> { txtSearch.setText(""); loadTable(""); });

        JPanel searchBtns = new JPanel(new GridLayout(1, 2, 8, 0));
        searchBtns.setBackground(Color.WHITE);
        searchBtns.add(btnSearch);
        searchBtns.add(btnShowAll);

        searchPanel.add(txtSearch, BorderLayout.CENTER);
        searchPanel.add(searchBtns, BorderLayout.EAST);

        centerPanel.add(formArea, BorderLayout.NORTH);
        centerPanel.add(searchPanel, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);

        String[] cols = {"ID", "Name", "Age", "Contact", "Address"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblPatients = new JTable(tableModel);
        styleTable(tblPatients);
        tblPatients.getSelectionModel().addListSelectionListener(e -> fillFields());

        JScrollPane scroll = new JScrollPane(tblPatients);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(210, 215, 225)));
        scroll.setPreferredSize(new Dimension(0, 220));
        add(scroll, BorderLayout.SOUTH);
    }

    private void addFormRow(JPanel p, GridBagConstraints gc, int row, String label, JTextField field) {
        gc.gridx = 0; gc.gridy = row; gc.weightx = 0;
        p.add(makeLabel(label), gc);
        gc.gridx = 1; gc.weightx = 1.0;
        p.add(field, gc);
    }

    public void loadTable(String filter) {

        int prevCount = tableModel.getRowCount();
        tableModel.setRowCount(0);

        File f = new File("data/patients.csv");
        if (!f.exists() && prevCount > 0) {
            JOptionPane.showMessageDialog(this,
                "Warning: patients.csv was deleted or moved.\nPatient data has been lost.",
                "Data Loss Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        for (String[] row : FileManager.loadCSV("patients.csv")) {
            if (row.length >= 4) {
                String name = row[1];
                if (!filter.isEmpty() && !name.toLowerCase().contains(filter.toLowerCase())) continue;
                String addr = row.length >= 5 ? row[4] : "";
                tableModel.addRow(new String[]{row[0], name, row[2], row[3], addr});
            }
        }
    }

    private void fillFields() {
        int row = tblPatients.getSelectedRow();
        if (row == -1) return;
        txtName.setText((String) tableModel.getValueAt(row, 1));
        txtAge.setText((String) tableModel.getValueAt(row, 2));
        txtContact.setText((String) tableModel.getValueAt(row, 3));
        String addr = (String) tableModel.getValueAt(row, 4);
        txtAddress.setText(addr == null ? "" : addr);
    }

    private void addPatient() {
        String name    = txtName.getText().trim();
        String age     = txtAge.getText().trim();
        String contact = txtContact.getText().trim();
        String address = txtAddress.getText().trim();

        if (name.isEmpty()) { JOptionPane.showMessageDialog(this, "Name is required!"); return; }

        if (name.contains(",") || txtContact.getText().contains(",") || txtAddress.getText().contains(",")) {
            JOptionPane.showMessageDialog(this, "Fields cannot contain commas (,).");
            return;
        }

        if (!age.isEmpty()) {
            try {
                int ageVal = Integer.parseInt(age);
                if (ageVal <= 0 || ageVal > 150) {
                    JOptionPane.showMessageDialog(this, "Age must be a number between 1 and 150.");
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Age must be a valid number.");
                return;
            }
        }

        List<String[]> rows = FileManager.loadCSV("patients.csv");
        rows.add(new String[]{
            String.valueOf(FileManager.getNextId("patients.csv")),
            name, age, contact, address
        });
        FileManager.saveCSV("patients.csv", "id,name,age,contact,address", rows);
        loadTable("");
        clearFields();
        JOptionPane.showMessageDialog(this, "Patient added successfully!");
        refreshDashboard();
    }

    private void updatePatient() {
        int row = tblPatients.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a patient first!"); return; }

        String age = txtAge.getText().trim();
        if (!age.isEmpty()) {
            try {
                int ageVal = Integer.parseInt(age);
                if (ageVal <= 0 || ageVal > 150) {
                    JOptionPane.showMessageDialog(this, "Age must be a number between 1 and 150.");
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Age must be a valid number.");
                return;
            }
        }

        String currentName = (String) tableModel.getValueAt(row, 1);
        String currentAge = (String) tableModel.getValueAt(row, 2);
        String currentContact = (String) tableModel.getValueAt(row, 3);
        String currentAddress = (String) tableModel.getValueAt(row, 4);

        String newName = txtName.getText().trim();
        String newAge = age;
        String newContact = txtContact.getText().trim();
        String newAddress = txtAddress.getText().trim();

        if (currentName.equals(newName) && currentAge.equals(newAge) &&
            currentContact.equals(newContact) && currentAddress.equals(newAddress)) {
            JOptionPane.showMessageDialog(this, "No changes detected. Please modify at least one field.",
                "No Changes", JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<String[]> rows = FileManager.loadCSV("patients.csv");
        if (row >= rows.size()) return;
        String[] r = rows.get(row);
        if (r.length < 5) r = Arrays.copyOf(r, 5);
        r[1] = newName;
        r[2] = newAge;
        r[3] = newContact;
        r[4] = newAddress;
        rows.set(row, r);
        FileManager.saveCSV("patients.csv", "id,name,age,contact,address", rows);
        loadTable(""); clearFields();
        JOptionPane.showMessageDialog(this, "Patient updated!");
    }

    private void deletePatient() {
        int row = tblPatients.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a patient first!"); return; }
        if (JOptionPane.showConfirmDialog(this, "Delete this patient?", "Confirm",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        List<String[]> rows = FileManager.loadCSV("patients.csv");
        rows.remove(row);
        FileManager.saveCSV("patients.csv", "id,name,age,contact,address", rows);
        loadTable(""); clearFields();
    }

    private void clearSelection() {
        tableModel.setRowCount(0);
    }

    private void clearFields() {
        txtName.setText(""); txtAge.setText("");
        txtContact.setText(""); txtAddress.setText("");
        tblPatients.clearSelection();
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

    private JButton makeSmallBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg); b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setFocusPainted(false); b.setOpaque(true); b.setBorderPainted(false);
        b.setPreferredSize(new Dimension(90, 30));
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
