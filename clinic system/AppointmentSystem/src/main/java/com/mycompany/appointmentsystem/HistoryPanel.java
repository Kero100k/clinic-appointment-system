package com.mycompany.appointmentsystem;


import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class HistoryPanel extends JPanel {

    private JTextField txtSearch;
    private JTable tblHistory;
    private DefaultTableModel tableModel;

    public HistoryPanel() {
        initComponents();
        loadTable("");
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(new Color(0xEA, 0xF7, 0xFB));

        JLabel title = new JLabel("Patient History", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(new Color(180, 100, 20));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        add(title, BorderLayout.NORTH);

        JPanel searchPanel = new JPanel(new BorderLayout(8, 0));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 215, 225)),
            BorderFactory.createEmptyBorder(12, 15, 12, 15)));

        JLabel searchLbl = new JLabel("Search Patient: ");
        searchLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        searchPanel.add(searchLbl, BorderLayout.WEST);

        txtSearch = new JTextField();
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 200)),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        txtSearch.addActionListener(e -> loadTable(txtSearch.getText().trim()));

        JButton btnSearch = new JButton("Search");
        btnSearch.setBackground(new Color(0x1E, 0x7F, 0x8C));
        btnSearch.setForeground(Color.WHITE);
        btnSearch.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSearch.setFocusPainted(false);
        btnSearch.setOpaque(true);
        btnSearch.setBorderPainted(false);
        btnSearch.setPreferredSize(new Dimension(150, 35));
        btnSearch.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSearch.setFocusPainted(false);
        btnSearch.setOpaque(true);
        btnSearch.setBorderPainted(false);
        btnSearch.setForeground(Color.WHITE);
        btnSearch.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnSearch.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnSearch.addActionListener(e -> loadTable(txtSearch.getText().trim()));

        JButton btnClear = new JButton("Show All");
        btnClear.setBackground(new Color(120, 120, 120));
        btnClear.setForeground(Color.WHITE);
        btnClear.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnClear.setFocusPainted(false);
        btnClear.setOpaque(true);
        btnClear.setBorderPainted(false);
        btnClear.setPreferredSize(new Dimension(150, 35));
        btnClear.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnClear.setFocusPainted(false);
        btnClear.setOpaque(true);
        btnClear.setBorderPainted(false);
        btnClear.setForeground(Color.WHITE);
        btnClear.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnClear.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnClear.addActionListener(e -> { txtSearch.setText(""); loadTable(""); });

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 8, 0));
        btnRow.setBackground(Color.WHITE);
        btnRow.add(btnSearch);
        btnRow.add(btnClear);

        searchPanel.add(txtSearch, BorderLayout.CENTER);
        searchPanel.add(btnRow, BorderLayout.EAST);
        add(searchPanel, BorderLayout.NORTH);

        String[] cols = {"Date", "Patient Name", "Doctor", "Time", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblHistory = new JTable(tableModel);
        styleTable(tblHistory);

        tblHistory.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (!sel) {
                    String status = (String) t.getValueAt(row, 4);
                    if      ("Cancelled".equals(status))   c.setBackground(new Color(255, 205, 205));
                    else if ("Scheduled".equals(status))   c.setBackground(new Color(205, 240, 215));
                    else if ("Confirmed".equals(status))   c.setBackground(new Color(205, 225, 255));
                    else if ("Rescheduled".equals(status)) c.setBackground(new Color(255, 240, 190));
                    else c.setBackground(Color.WHITE);
                }
                return c;
            }
        });

        JScrollPane scroll = new JScrollPane(tblHistory);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(210, 215, 225)));
        add(scroll, BorderLayout.CENTER);
    }

    public void loadTable(String filter) {
        tableModel.setRowCount(0);
        List<String[]> rows = FileManager.loadCSV("appointments.csv");
        for (String[] row : rows) {
            if (row.length < 6) continue;

            String patientName = row[1];
            if (!filter.isEmpty() && !patientName.toLowerCase().contains(filter.toLowerCase())) continue;
            tableModel.addRow(new String[]{row[3], patientName, row[2], row[4], row[5]});
        }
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
