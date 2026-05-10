package com.mycompany.appointmentsystem;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

public class AppointmentPanel extends JPanel {

    private JComboBox<String> cmbPatient, cmbDoctor, cmbTime;
    private JTextField txtDate;
    private JTable tblAppointments;
    private DefaultTableModel tableModel;
    private boolean clearing = false;

    private SchedulePanel schedulePanel;
    private DashboardPanel dashboardPanel;
    private AnalyticsPanel analyticsPanel;

    public void setSchedulePanel(SchedulePanel sp) { this.schedulePanel = sp; }
    public void setDashboardPanel(DashboardPanel dp) { this.dashboardPanel = dp; }
    public void setAnalyticsPanel(AnalyticsPanel ap) { this.analyticsPanel = ap; }

    private void refreshSchedule() {
        if (schedulePanel  != null) schedulePanel.refresh();
        if (dashboardPanel != null) dashboardPanel.refresh();
        if (analyticsPanel != null) analyticsPanel.refresh();
    }

    private void refreshScheduleToDate(String date) {
        if (schedulePanel  != null) schedulePanel.navigateToDate(date);
        if (dashboardPanel != null) dashboardPanel.refresh();
        if (analyticsPanel != null) analyticsPanel.refresh();
    }

    public AppointmentPanel() {
        initComponents();
        loadPatientDropdown();
        loadDoctorDropdown();
        loadTable();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(new Color(0xEA, 0xF7, 0xFB));

        JLabel title = new JLabel("Appointment Manager", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(new Color(0x1E, 0x7F, 0x8C));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        add(title, BorderLayout.NORTH);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xBF, 0xEA, 0xF2)),
            BorderFactory.createEmptyBorder(20, 25, 20, 25)));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(7, 8, 7, 8);
        gc.anchor = GridBagConstraints.WEST;
        gc.fill   = GridBagConstraints.HORIZONTAL;

        gc.gridx = 0; gc.gridy = 0; gc.weightx = 0;
        card.add(makeLabel("Appointment ID (Auto)"), gc);
        gc.gridx = 1; gc.weightx = 1.0;
        JTextField txtId = new JTextField("Auto");
        txtId.setEditable(false);
        txtId.setBackground(new Color(245, 245, 245));
        txtId.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtId.setPreferredSize(new Dimension(280, 30));
        txtId.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 200)),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        card.add(txtId, gc);

        gc.gridx = 0; gc.gridy = 1; gc.weightx = 0;
        card.add(makeLabel("Patient"), gc);
        gc.gridx = 1; gc.weightx = 1.0;
        cmbPatient = new JComboBox<>();
        styleCombo(cmbPatient);
        card.add(cmbPatient, gc);

        gc.gridx = 0; gc.gridy = 2; gc.weightx = 0;
        card.add(makeLabel("Doctor"), gc);
        gc.gridx = 1; gc.weightx = 1.0;
        cmbDoctor = new JComboBox<>();
        styleCombo(cmbDoctor);
        card.add(cmbDoctor, gc);

        gc.gridx = 0; gc.gridy = 3; gc.weightx = 0;
        card.add(makeLabel("Date"), gc);
        gc.gridx = 1; gc.weightx = 1.0;
        txtDate = new JTextField(new SimpleDateFormat("MM/dd/yyyy").format(new Date()));
        txtDate.setEditable(false);
        txtDate.setBackground(Color.WHITE);
        txtDate.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtDate.setPreferredSize(new Dimension(240, 30));
        txtDate.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 200)),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        JButton btnCalendar = new JButton("📅");
        btnCalendar.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        btnCalendar.setPreferredSize(new Dimension(38, 30));
        btnCalendar.setFocusPainted(false);
        btnCalendar.setBackground(new Color(0x1E, 0x7F, 0x8C));
        btnCalendar.setForeground(Color.WHITE);
        btnCalendar.setOpaque(true);
        btnCalendar.setBorderPainted(false);
        btnCalendar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnCalendar.addActionListener(e -> showCalendarPicker());
        JPanel datePanel = new JPanel(new BorderLayout(4, 0));
        datePanel.setBackground(Color.WHITE);
        datePanel.add(txtDate, BorderLayout.CENTER);
        datePanel.add(btnCalendar, BorderLayout.EAST);
        card.add(datePanel, gc);

        gc.gridx = 0; gc.gridy = 4; gc.weightx = 0;
        card.add(makeLabel("Time"), gc);
        gc.gridx = 1; gc.weightx = 1.0;
        cmbTime = new JComboBox<>(generateTimeSlots());
        cmbTime.setSelectedItem(getCurrentTimeSlot());
        styleCombo(cmbTime);
        card.add(cmbTime, gc);

        JPanel btnPanel = new JPanel(new GridLayout(5, 1, 5, 10));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0));

        JButton btnBook       = makeBtn("Book",        new Color(0x1E, 0x7F, 0x8C), Color.WHITE);
        JButton btnReschedule = makeBtn("Reschedule",  new Color(0x1E, 0x7F, 0x8C), Color.WHITE);
        JButton btnCancel     = makeBtn("Cancel Appt", new Color(180, 50, 70),       Color.WHITE);
        JButton btnComplete = new JButton("✓ Complete") {
            @Override protected void paintComponent(Graphics g) {

                g.setColor(isEnabled() ? new Color(60, 160, 90) : new Color(100, 160, 110));
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(Color.WHITE);
                FontMetrics fm = g.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g.drawString(getText(), x, y);
            }
        };
        btnComplete.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnComplete.setFocusPainted(false);
        btnComplete.setOpaque(false);
        btnComplete.setContentAreaFilled(false);
        btnComplete.setBorderPainted(false);
        btnComplete.setPreferredSize(new Dimension(150, 35));
        btnComplete.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        JButton btnClear      = makeBtn("Clear",       new Color(120, 120, 120),     Color.WHITE);

        btnComplete.setEnabled(false);

        btnBook.addActionListener(e -> bookAppointment());
        btnReschedule.addActionListener(e -> rescheduleAppointment());
        btnCancel.addActionListener(e -> cancelAppointment());
        btnComplete.addActionListener(e -> completeAppointment());
        btnClear.addActionListener(e -> clearForm());

        btnPanel.add(btnBook);
        btnPanel.add(btnReschedule);
        btnPanel.add(btnCancel);
        btnPanel.add(btnComplete);
        btnPanel.add(btnClear);

        JPanel formArea = new JPanel(new BorderLayout());
        formArea.setBackground(Color.WHITE);
        formArea.add(card, BorderLayout.CENTER);
        formArea.add(btnPanel, BorderLayout.EAST);
        add(formArea, BorderLayout.CENTER);

        String[] cols = {"ID", "Patient Name", "Doctor", "Date", "Time", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblAppointments = new JTable(tableModel);
        styleTable(tblAppointments);

        tblAppointments.getSelectionModel().addListSelectionListener(ev -> {
            int sel = tblAppointments.getSelectedRow();
            if (sel >= 0 && tableModel.getRowCount() > sel) {
                Object status = tableModel.getValueAt(sel, 5);
                btnComplete.setEnabled(status != null &&
                    status.toString().equalsIgnoreCase("Scheduled"));
            } else {
                btnComplete.setEnabled(false);
            }
        });

        tblAppointments.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (!sel) {
                    Object statusObj = t.getValueAt(row, 5);
                    String status = statusObj == null ? "" : statusObj.toString();
                    if      ("Cancelled".equals(status))   c.setBackground(new Color(255, 205, 205));
                    else if ("Scheduled".equals(status))   c.setBackground(new Color(205, 240, 215));
                    else if ("Confirmed".equals(status))   c.setBackground(new Color(205, 225, 255));
                    else if ("Rescheduled".equals(status)) c.setBackground(new Color(255, 240, 190));
                    else if ("Completed".equals(status))    c.setBackground(new Color(220, 240, 255));
                    else                                   c.setBackground(Color.WHITE);
                }
                return c;
            }
        });

        tblAppointments.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                String status = v == null ? "" : v.toString();
                switch (status) {
                    case "Scheduled":   lbl.setForeground(new Color(30, 140, 60));  break;
                    case "Confirmed":   lbl.setForeground(new Color(30, 80, 200));  break;
                    case "Rescheduled": lbl.setForeground(new Color(180, 120, 0));  break;
                    case "Cancelled":   lbl.setForeground(new Color(180, 30, 30));  break;
                    case "Completed":   lbl.setForeground(new Color(30, 100, 200));   break;
                    default:            lbl.setForeground(Color.BLACK);
                }
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                if (!sel) {
                    Object statusObj = t.getValueAt(row, 5);
                    String s = statusObj == null ? "" : statusObj.toString();
                    if      ("Cancelled".equals(s))   lbl.setBackground(new Color(255, 205, 205));
                    else if ("Scheduled".equals(s))   lbl.setBackground(new Color(205, 240, 215));
                    else if ("Confirmed".equals(s))   lbl.setBackground(new Color(205, 225, 255));
                    else if ("Rescheduled".equals(s)) lbl.setBackground(new Color(255, 240, 190));
                    else                              lbl.setBackground(Color.WHITE);
                }
                return lbl;
            }
        });

        tblAppointments.getSelectionModel().addListSelectionListener(e -> fillFromTable());

        JScrollPane scroll = new JScrollPane(tblAppointments);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(0xBF, 0xEA, 0xF2)));
        scroll.setPreferredSize(new Dimension(0, 220));
        add(scroll, BorderLayout.SOUTH);
    }

    private void clearForm() {

        clearing = true;
        try {
            tblAppointments.clearSelection();
            tableModel.setRowCount(0);
            txtDate.setText(new SimpleDateFormat("MM/dd/yyyy").format(new Date()));
            cmbTime.setSelectedItem(getCurrentTimeSlot());
            if (cmbPatient.getItemCount() > 0) cmbPatient.setSelectedIndex(0);
            if (cmbDoctor.getItemCount()  > 0) cmbDoctor.setSelectedIndex(0);
        } finally {
            clearing = false;
        }
    }

    private void fillFromTable() {
        if (clearing) return;
        int row = tblAppointments.getSelectedRow();
        if (row == -1) return;

        String patientName = (String) tableModel.getValueAt(row, 1);
        for (int i = 0; i < cmbPatient.getItemCount(); i++) {
            if (cmbPatient.getItemAt(i).contains(patientName)) {
                cmbPatient.setSelectedIndex(i); break;
            }
        }
        String doctorName = (String) tableModel.getValueAt(row, 2);
        for (int i = 0; i < cmbDoctor.getItemCount(); i++) {
            if (cmbDoctor.getItemAt(i).contains(doctorName)) {
                cmbDoctor.setSelectedIndex(i); break;
            }
        }
        Object dateVal = tableModel.getValueAt(row, 3);
        if (dateVal != null) txtDate.setText(dateVal.toString());
        Object timeVal = tableModel.getValueAt(row, 4);
        if (timeVal != null) cmbTime.setSelectedItem(timeVal.toString());
    }

    public void loadPatientDropdown() {
        cmbPatient.removeAllItems();
        for (String[] row : FileManager.loadCSV("patients.csv")) {
            if (row.length >= 2) cmbPatient.addItem(row[0] + " - " + row[1]);
        }
        if (cmbPatient.getItemCount() == 0) cmbPatient.addItem("No patients yet");
    }

    public void loadDoctorDropdown() {
        cmbDoctor.removeAllItems();
        for (String[] row : FileManager.loadCSV("doctors.csv")) {
            if (row.length >= 2) cmbDoctor.addItem(row[0] + " - " + row[1]);
        }
        if (cmbDoctor.getItemCount() == 0) cmbDoctor.addItem("No doctors yet");
    }

    public void loadTable() {
        autoCompletePastAppointments();
        if (tableModel == null) return;
        tableModel.setRowCount(0);
        for (String[] row : FileManager.loadCSV("appointments.csv")) {
            if (row.length >= 6) tableModel.addRow(row);
        }
    }

    public void autoCompletePastAppointments() {
        List<String[]> rows = FileManager.loadCSV("appointments.csv");
        boolean changed = false;
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");
        java.util.Calendar todayCal = java.util.Calendar.getInstance();
        todayCal.set(java.util.Calendar.HOUR_OF_DAY, 0);
        todayCal.set(java.util.Calendar.MINUTE, 0);
        todayCal.set(java.util.Calendar.SECOND, 0);
        todayCal.set(java.util.Calendar.MILLISECOND, 0);
        for (String[] row : rows) {
            if (row.length < 6) continue;
            if (!row[5].trim().equalsIgnoreCase("Scheduled")) continue;
            try {
                java.util.Date apptDate = sdf.parse(row[3].trim());
                java.util.Calendar apptCal = java.util.Calendar.getInstance();
                apptCal.setTime(apptDate);
                apptCal.set(java.util.Calendar.HOUR_OF_DAY, 0);
                apptCal.set(java.util.Calendar.MINUTE, 0);
                apptCal.set(java.util.Calendar.SECOND, 0);
                apptCal.set(java.util.Calendar.MILLISECOND, 0);
                if (apptCal.before(todayCal)) {
                    row[5] = "Completed";
                    changed = true;
                }
            } catch (java.text.ParseException ignored) {}
        }
        if (changed) {
            FileManager.saveCSV("appointments.csv",
                "id,patientName,doctor,date,time,status", rows);
        }
    }

    private boolean validateDate() {
        return validateDate(false);
    }

    private boolean validateDate(boolean allowPast) {
        String dateStr = txtDate.getText().trim();
        if (dateStr.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please select a date using the calendar button.",
                "No Date Selected", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");
        sdf.setLenient(false);
        try {
            java.util.Date parsed = sdf.parse(dateStr);
            Calendar cal = Calendar.getInstance();
            cal.setTime(parsed);
            int year = cal.get(Calendar.YEAR);
            if (year < 2000 || year > 2100) {
                JOptionPane.showMessageDialog(this,
                    "Year \"" + year + "\" is not valid.\nPlease enter a year between 2000 and 2100.",
                    "Invalid Date", JOptionPane.ERROR_MESSAGE);
                txtDate.selectAll();
                txtDate.requestFocus();
                return false;
            }

            if (!allowPast) {
                Calendar today = Calendar.getInstance();
                today.set(Calendar.HOUR_OF_DAY, 0);
                today.set(Calendar.MINUTE, 0);
                today.set(Calendar.SECOND, 0);
                today.set(Calendar.MILLISECOND, 0);
                cal.set(Calendar.HOUR_OF_DAY, 0);
                cal.set(Calendar.MINUTE, 0);
                cal.set(Calendar.SECOND, 0);
                cal.set(Calendar.MILLISECOND, 0);
                if (cal.before(today)) {
                    JOptionPane.showMessageDialog(this,
                        "\"" + dateStr + "\" is in the past.\nPlease select today or a future date.",
                        "Past Date Not Allowed", JOptionPane.ERROR_MESSAGE);
                    return false;
                }
            }
            return true;
        } catch (ParseException ex) {
            JOptionPane.showMessageDialog(this,
                "\"" + dateStr + "\" is not a valid date.\n"
                + "Format: MM/dd/yyyy  (e.g. 05/20/2026)\n"
                + "Check that month is 01-12 and day is correct for that month.",
                "Invalid Date", JOptionPane.ERROR_MESSAGE);
            txtDate.selectAll();
            txtDate.requestFocus();
            return false;
        }
    }

    private String getTime() {
        return (String) cmbTime.getSelectedItem();
    }

    private String checkOverlap(String doctorName, String patientName,
                                String date, String time, int skipRowIndex) {
        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a");
        Date newTimeParsed;
        try {
            newTimeParsed = sdf.parse(time);
        } catch (ParseException e) {
            return null;
        }

        List<String[]> rows = FileManager.loadCSV("appointments.csv");
        for (int i = 0; i < rows.size(); i++) {
            if (i == skipRowIndex) continue;
            String[] r = rows.get(i);
            if (r.length < 6) continue;

            String status = r[5];
            if ("Cancelled".equalsIgnoreCase(status)) continue;

            String existingDate    = r[3];
            String existingTime    = r[4];
            String existingDoctor  = r[2];
            String existingPatient = r[1];

            if (!existingDate.equals(date)) continue;

            Date exTimeParsed;
            try {
                exTimeParsed = sdf.parse(existingTime);
            } catch (ParseException e) {
                continue;
            }

            long diffMinutes = Math.abs(newTimeParsed.getTime() - exTimeParsed.getTime()) / (1000 * 60);
            if (diffMinutes < 30) {
                if (existingDoctor.equalsIgnoreCase(doctorName)) {
                    return "Doctor conflict!\nDr. " + doctorName +
                           " already has an appointment at " + existingTime +
                           " on " + date + " (within 30 minutes).\n\nPlease choose a different time.";
                }
                if (existingPatient.equalsIgnoreCase(patientName)) {
                    return "Patient conflict!\n" + patientName +
                           " already has an appointment at " + existingTime +
                           " on " + date + " (within 30 minutes).\n\nPlease choose a different time.";
                }
            }
        }
        return null;
    }

    private void bookAppointment() {
        String patientEntry = (String) cmbPatient.getSelectedItem();
        String doctorEntry  = (String) cmbDoctor.getSelectedItem();

        if (patientEntry == null || patientEntry.startsWith("No")) {
            JOptionPane.showMessageDialog(this, "Please add a patient first!",
                "No Patient", JOptionPane.WARNING_MESSAGE); return;
        }
        if (doctorEntry == null || doctorEntry.startsWith("No")) {
            JOptionPane.showMessageDialog(this, "Please add a doctor first!",
                "No Doctor", JOptionPane.WARNING_MESSAGE); return;
        }
        if (!validateDate()) return;

        String patientName = patientEntry.split(" - ", 2)[1];
        String doctorName  = doctorEntry.split(" - ", 2)[1];
        String date        = txtDate.getText().trim();
        String time        = getTime();

        String conflict = checkOverlap(doctorName, patientName, date, time, -1);
        if (conflict != null) {
            JOptionPane.showMessageDialog(this, conflict,
                "Scheduling Conflict", JOptionPane.ERROR_MESSAGE);
            return;
        }

        List<String[]> rows = FileManager.loadCSV("appointments.csv");
        rows.add(new String[]{String.valueOf(FileManager.getNextId("appointments.csv")),
            patientName, doctorName, date, time, "Scheduled"});
        FileManager.saveCSV("appointments.csv", "id,patientName,doctor,date,time,status", rows);
        loadTable();
        refreshScheduleToDate(date);
        JOptionPane.showMessageDialog(this, "Appointment booked successfully!");
    }

    private void rescheduleAppointment() {
        int row = tblAppointments.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an appointment to reschedule first!",
                "No Selection", JOptionPane.WARNING_MESSAGE); return;
        }
        if (!validateDate()) return;

        String newDate = txtDate.getText().trim();
        String newTime = getTime();

        List<String[]> rows = FileManager.loadCSV("appointments.csv");
        if (row >= rows.size()) return;

        String oldDate = rows.get(row)[3];
        String oldTime = rows.get(row)[4];
        if (newDate.equals(oldDate) && newTime.equals(oldTime)) {
            JOptionPane.showMessageDialog(this,
                "No changes detected.\nPlease change the date or time before rescheduling.",
                "Nothing Changed", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String doctorName  = rows.get(row)[2];
        String patientName = rows.get(row)[1];
        String conflict = checkOverlap(doctorName, patientName, newDate, newTime, row);
        if (conflict != null) {
            JOptionPane.showMessageDialog(this, conflict,
                "Scheduling Conflict", JOptionPane.ERROR_MESSAGE);
            return;
        }

        rows.get(row)[3] = newDate;
        rows.get(row)[4] = newTime;
        rows.get(row)[5] = "Rescheduled";
        FileManager.saveCSV("appointments.csv", "id,patientName,doctor,date,time,status", rows);
        loadTable();
        refreshScheduleToDate(newDate);
        JOptionPane.showMessageDialog(this, "Appointment rescheduled!");
    }

    private void cancelAppointment() {
        int row = tblAppointments.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an appointment to cancel first!",
                "No Selection", JOptionPane.WARNING_MESSAGE); return;
        }
        if (JOptionPane.showConfirmDialog(this, "Cancel this appointment?", "Confirm",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        List<String[]> rows = FileManager.loadCSV("appointments.csv");
        if (row >= rows.size()) return;
        String cancelDate = rows.get(row)[3];
        rows.get(row)[5] = "Cancelled";
        FileManager.saveCSV("appointments.csv", "id,patientName,doctor,date,time,status", rows);
        loadTable();
        refreshScheduleToDate(cancelDate);
    }

    private void completeAppointment() {
        int row = tblAppointments.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an appointment to mark as complete!",
                "No Selection", JOptionPane.WARNING_MESSAGE); return;
        }
        if (JOptionPane.showConfirmDialog(this,
                "Mark this appointment as Completed?", "Confirm",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        List<String[]> rows = FileManager.loadCSV("appointments.csv");
        if (row >= rows.size()) return;
        String apptDate = rows.get(row)[3];
        rows.get(row)[5] = "Completed";
        FileManager.saveCSV("appointments.csv", "id,patientName,doctor,date,time,status", rows);
        loadTable();
        refreshScheduleToDate(apptDate);
        JOptionPane.showMessageDialog(this, "Appointment marked as Completed.");
    }

    private void showCalendarPicker() {
        JDialog dialog = new JDialog((java.awt.Frame) SwingUtilities.getWindowAncestor(this),
            "Select Date", true);
        dialog.setLayout(new BorderLayout(8, 8));
        dialog.setResizable(false);

        Calendar cal = Calendar.getInstance();
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");
            cal.setTime(sdf.parse(txtDate.getText().trim()));
        } catch (ParseException ignored) {}

        final int[] viewYear  = {cal.get(Calendar.YEAR)};
        final int[] viewMonth = {cal.get(Calendar.MONTH)};
        final int[] selDay    = {cal.get(Calendar.DAY_OF_MONTH)};
        final int[] selMonth  = {cal.get(Calendar.MONTH)};
        final int[] selYear   = {cal.get(Calendar.YEAR)};

        JPanel header = new JPanel(new BorderLayout(6, 0));
        header.setBackground(new Color(0x1E, 0x7F, 0x8C));
        header.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        JButton btnPrev = makeNavBtn("<");
        JButton btnNext = makeNavBtn(">");
        JLabel lblMonthYear = new JLabel("", SwingConstants.CENTER);
        lblMonthYear.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblMonthYear.setForeground(Color.WHITE);

        header.add(btnPrev, BorderLayout.WEST);
        header.add(lblMonthYear, BorderLayout.CENTER);
        header.add(btnNext, BorderLayout.EAST);

        JPanel gridPanel = new JPanel(new GridLayout(7, 7, 4, 4));
        gridPanel.setBackground(Color.WHITE);
        gridPanel.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        JButton btnOk = new JButton("Confirm");
        btnOk.setBackground(new Color(0x1E, 0x7F, 0x8C));
        btnOk.setForeground(Color.WHITE);
        btnOk.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnOk.setFocusPainted(false);
        btnOk.setOpaque(true);
        btnOk.setBorderPainted(false);
        btnOk.setEnabled(false);

        JPanel footer = new JPanel();
        footer.setBackground(Color.WHITE);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        footer.add(btnOk);

        Runnable[] rebuild = {null};
        rebuild[0] = () -> {
            gridPanel.removeAll();
            String[] dayNames = {"Sun","Mon","Tue","Wed","Thu","Fri","Sat"};
            for (String d : dayNames) {
                JLabel lbl = new JLabel(d, SwingConstants.CENTER);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
                lbl.setForeground(new Color(100, 100, 120));
                gridPanel.add(lbl);
            }
            Calendar tmp = Calendar.getInstance();
            tmp.set(viewYear[0], viewMonth[0], 1);
            lblMonthYear.setText(new SimpleDateFormat("MMMM yyyy").format(tmp.getTime()));
            int firstDow = tmp.get(Calendar.DAY_OF_WEEK) - 1;
            int daysInMonth = tmp.getActualMaximum(Calendar.DAY_OF_MONTH);

            Calendar todayMidnight = Calendar.getInstance();
            todayMidnight.set(Calendar.HOUR_OF_DAY, 0);
            todayMidnight.set(Calendar.MINUTE, 0);
            todayMidnight.set(Calendar.SECOND, 0);
            todayMidnight.set(Calendar.MILLISECOND, 0);
            for (int i = 0; i < firstDow; i++) gridPanel.add(new JLabel(""));
            for (int day = 1; day <= daysInMonth; day++) {
                final int d = day;
                Calendar thisDayCal = Calendar.getInstance();
                thisDayCal.set(viewYear[0], viewMonth[0], d, 0, 0, 0);
                thisDayCal.set(Calendar.MILLISECOND, 0);
                final boolean isPast = thisDayCal.before(todayMidnight);
                boolean isSelected = (d == selDay[0] && viewMonth[0] == selMonth[0] && viewYear[0] == selYear[0]);
                JButton btn = new JButton(String.valueOf(d));
                btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                btn.setFocusPainted(false);
                btn.setOpaque(true);
                btn.setBorderPainted(false);
                if (isPast) {
                    btn.setBackground(new Color(235, 235, 235));
                    btn.setForeground(new Color(185, 185, 185));
                    btn.setEnabled(false);
                    btn.setCursor(Cursor.getDefaultCursor());
                } else if (isSelected) {
                    btn.setBackground(new Color(0x1E, 0x7F, 0x8C));
                    btn.setForeground(Color.WHITE);
                    btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
                    btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                } else {
                    btn.setBackground(new Color(245, 247, 252));
                    btn.setForeground(new Color(40, 40, 60));
                    btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    btn.addMouseListener(new java.awt.event.MouseAdapter() {
                        public void mouseEntered(java.awt.event.MouseEvent e) {
                            btn.setBackground(new Color(200, 220, 245));
                        }
                        public void mouseExited(java.awt.event.MouseEvent e) {
                            if (!(d == selDay[0] && viewMonth[0] == selMonth[0] && viewYear[0] == selYear[0]))
                                btn.setBackground(new Color(245, 247, 252));
                        }
                    });
                }
                if (!isPast) {
                    btn.addActionListener(e -> {
                        selDay[0]   = d;
                        selMonth[0] = viewMonth[0];
                        selYear[0]  = viewYear[0];
                        btnOk.setEnabled(true);
                        rebuild[0].run();
                    });
                }
                gridPanel.add(btn);
            }
            gridPanel.revalidate();
            gridPanel.repaint();
        };

        btnPrev.addActionListener(e -> {
            viewMonth[0]--;
            if (viewMonth[0] < 0) { viewMonth[0] = 11; viewYear[0]--; }
            rebuild[0].run();
        });
        btnNext.addActionListener(e -> {
            viewMonth[0]++;
            if (viewMonth[0] > 11) { viewMonth[0] = 0; viewYear[0]++; }
            rebuild[0].run();
        });

        btnOk.addActionListener(e -> {
            Calendar chosen = Calendar.getInstance();
            chosen.set(selYear[0], selMonth[0], selDay[0]);
            txtDate.setText(new SimpleDateFormat("MM/dd/yyyy").format(chosen.getTime()));
            dialog.dispose();
        });

        rebuild[0].run();

        dialog.add(header, BorderLayout.NORTH);
        dialog.add(gridPanel, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private JButton makeNavBtn(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setForeground(Color.WHITE);
        b.setBackground(new Color(0x1E, 0x7F, 0x8C));
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setPreferredSize(new Dimension(32, 28));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private String[] generateTimeSlots() {
        List<String> slots = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a");
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 8);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);

        for (int i = 0; i <= 36; i++) {
            slots.add(sdf.format(cal.getTime()));
            cal.add(Calendar.MINUTE, 15);
        }
        return slots.toArray(new String[0]);
    }

    private String getCurrentTimeSlot() {
        Calendar cal = Calendar.getInstance();
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        int min  = cal.get(Calendar.MINUTE);

        if (hour < 8)  { cal.set(Calendar.HOUR_OF_DAY, 8);  cal.set(Calendar.MINUTE, 0); }
        if (hour >= 17){ cal.set(Calendar.HOUR_OF_DAY, 17); cal.set(Calendar.MINUTE, 0); }
        else           { cal.set(Calendar.MINUTE, (min / 15) * 15); }
        cal.set(Calendar.SECOND, 0);
        return new SimpleDateFormat("hh:mm a").format(cal.getTime());
    }

    private void styleCombo(JComboBox<String> c) {
        c.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        c.setPreferredSize(new Dimension(280, 30));
        c.setBackground(Color.WHITE);
    }

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        l.setPreferredSize(new Dimension(170, 24));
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
