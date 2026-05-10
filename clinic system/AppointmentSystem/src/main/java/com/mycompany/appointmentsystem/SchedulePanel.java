package com.mycompany.appointmentsystem;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.text.*;
import java.util.*;

public class SchedulePanel extends JPanel {

    private JComboBox<String> cmbDoctor;
    private JTable            tblSchedule;
    private DefaultTableModel tableModel;
    private JLabel            lblWeek;
    private Calendar          currentWeekMonday;

    private static final String[] DAY_NAMES = {
        "Monday","Tuesday","Wednesday","Thursday","Friday","Saturday","Sunday"
    };

    private static final String[] TIME_SLOTS = {
        "08:00 AM","08:15 AM","08:30 AM","08:45 AM",
        "09:00 AM","09:15 AM","09:30 AM","09:45 AM",
        "10:00 AM","10:15 AM","10:30 AM","10:45 AM",
        "11:00 AM","11:15 AM","11:30 AM","11:45 AM",
        "12:00 PM","12:15 PM","12:30 PM","12:45 PM",
        "01:00 PM","01:15 PM","01:30 PM","01:45 PM",
        "02:00 PM","02:15 PM","02:30 PM","02:45 PM",
        "03:00 PM","03:15 PM","03:30 PM","03:45 PM",
        "04:00 PM","04:15 PM","04:30 PM","04:45 PM",
        "05:00 PM"
    };

    private static final String[] TIME_LABELS = {
        "8:00 AM", "8:15 AM", "8:30 AM", "8:45 AM",
        "9:00 AM", "9:15 AM", "9:30 AM", "9:45 AM",
        "10:00 AM","10:15 AM","10:30 AM","10:45 AM",
        "11:00 AM","11:15 AM","11:30 AM","11:45 AM",
        "12:00 PM","12:15 PM","12:30 PM","12:45 PM",
        "1:00 PM", "1:15 PM", "1:30 PM", "1:45 PM",
        "2:00 PM", "2:15 PM", "2:30 PM", "2:45 PM",
        "3:00 PM", "3:15 PM", "3:30 PM", "3:45 PM",
        "4:00 PM", "4:15 PM", "4:30 PM", "4:45 PM",
        "5:00 PM"
    };

    public SchedulePanel() {
        currentWeekMonday = getWeekMonday(Calendar.getInstance());
        initComponents();
        loadDoctorDropdown();
        loadTable();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(new Color(0xEA, 0xF7, 0xFB));

        JLabel title = new JLabel("Doctor Schedule", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(new Color(0x1E, 0x7F, 0x8C));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
        add(title, BorderLayout.NORTH);

        JPanel controls = new JPanel(new BorderLayout(10, 0));
        controls.setBackground(Color.WHITE);
        controls.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xBF, 0xEA, 0xF2)),
            BorderFactory.createEmptyBorder(8, 16, 8, 16)));

        JPanel doctorSide = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        doctorSide.setBackground(Color.WHITE);
        JLabel lblDoctor = new JLabel("Doctor:");
        lblDoctor.setFont(new Font("Segoe UI", Font.BOLD, 14));
        doctorSide.add(lblDoctor);
        cmbDoctor = new JComboBox<>();
        cmbDoctor.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbDoctor.setPreferredSize(new Dimension(200, 30));
        cmbDoctor.addActionListener(e -> loadTable());
        doctorSide.add(cmbDoctor);
        controls.add(doctorSide, BorderLayout.WEST);

        JPanel weekNav = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        weekNav.setBackground(Color.WHITE);
        JButton btnPrev = makeBtn("◀ Prev Week", new Color(0x1E, 0x7F, 0x8C));
        btnPrev.addActionListener(e -> { currentWeekMonday.add(Calendar.WEEK_OF_YEAR, -1); loadTable(); });
        lblWeek = new JLabel("", SwingConstants.CENTER);
        lblWeek.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblWeek.setForeground(new Color(0x1E, 0x7F, 0x8C));
        lblWeek.setPreferredSize(new Dimension(220, 28));
        JButton btnNext = makeBtn("Next Week ▶", new Color(0x1E, 0x7F, 0x8C));
        btnNext.addActionListener(e -> { currentWeekMonday.add(Calendar.WEEK_OF_YEAR, 1); loadTable(); });
        JButton btnToday = makeBtn("Today", new Color(120, 120, 120));
        btnToday.addActionListener(e -> { currentWeekMonday = getWeekMonday(Calendar.getInstance()); loadTable(); });
        weekNav.add(btnPrev); weekNav.add(lblWeek); weekNav.add(btnNext); weekNav.add(btnToday);
        controls.add(weekNav, BorderLayout.CENTER);

        JPanel rightSide = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightSide.setBackground(Color.WHITE);
        JButton btnRefresh = makeBtn("⟳ Refresh", new Color(120, 120, 120));
        btnRefresh.addActionListener(e -> refresh());
        rightSide.add(btnRefresh);
        controls.add(rightSide, BorderLayout.EAST);

        add(controls, BorderLayout.CENTER);

        tableModel = new DefaultTableModel(
            new String[]{"Time","Mon","Tue","Wed","Thu","Fri","Sat","Sun"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblSchedule = new JTable(tableModel);
        styleTable(tblSchedule);

        JScrollPane scroll = new JScrollPane(tblSchedule);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(0xBF, 0xEA, 0xF2)));
        add(scroll, BorderLayout.SOUTH);
    }

    public void refresh() {
        loadDoctorDropdown();
        loadTable();
    }

    public void navigateToDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) { refresh(); return; }
        try {
            Date d = new SimpleDateFormat("MM/dd/yyyy").parse(dateStr);
            Calendar cal = Calendar.getInstance();
            cal.setTime(d);
            currentWeekMonday = getWeekMonday(cal);
        } catch (ParseException ignored) {}
        loadDoctorDropdown();
        loadTable();
    }

    public void loadDoctorDropdown() {
        String current = (String) cmbDoctor.getSelectedItem();
        cmbDoctor.removeAllItems();
        cmbDoctor.addItem("All Doctors");
        for (String[] d : FileManager.loadCSV("doctors.csv"))
            if (d.length >= 2) cmbDoctor.addItem(d[1].trim());
        if (current != null)
            for (int i = 0; i < cmbDoctor.getItemCount(); i++)
                if (cmbDoctor.getItemAt(i).equals(current)) { cmbDoctor.setSelectedIndex(i); break; }
    }

    public void loadTable() {
        tableModel.setRowCount(0);
        String selectedDoctor = (String) cmbDoctor.getSelectedItem();
        if (selectedDoctor == null) return;

        SimpleDateFormat dateFmt = new SimpleDateFormat("MM/dd/yyyy");
        String todayStr = dateFmt.format(Calendar.getInstance().getTime());

        String[] colDates   = new String[7];
        String[] colHeaders = new String[7];
        for (int i = 0; i < 7; i++) {
            Calendar day = (Calendar) currentWeekMonday.clone();
            day.add(Calendar.DAY_OF_MONTH, i);
            colDates[i]   = dateFmt.format(day.getTime());
            colHeaders[i] = DAY_NAMES[i] + "\n" + new SimpleDateFormat("MM/dd").format(day.getTime());
        }

        tblSchedule.getColumnModel().getColumn(0).setHeaderValue("Time");
        for (int i = 0; i < 7; i++)
            tblSchedule.getColumnModel().getColumn(i + 1).setHeaderValue(colHeaders[i]);
        tblSchedule.getTableHeader().repaint();

        String weekStart = new SimpleDateFormat("MMM d").format(currentWeekMonday.getTime());
        Calendar weekEndCal = (Calendar) currentWeekMonday.clone();
        weekEndCal.add(Calendar.DAY_OF_MONTH, 6);
        lblWeek.setText(weekStart + " – " + new SimpleDateFormat("MMM d, yyyy").format(weekEndCal.getTime()));

        String[][] grid = new String[TIME_SLOTS.length][7];
        for (String[] row : grid) Arrays.fill(row, "");

        for (String[] appt : FileManager.loadCSV("appointments.csv")) {
            if (appt.length < 6) continue;
            String doctorName = appt[2].trim();
            String status     = appt[5].trim();

            if (!"All Doctors".equals(selectedDoctor) &&
                !doctorName.equalsIgnoreCase(selectedDoctor)) continue;
            if ("Cancelled".equalsIgnoreCase(status)) continue;

            String apptDate = appt[3].trim();
            int dayIdx = -1;
            for (int i = 0; i < 7; i++)
                if (colDates[i].equals(apptDate)) { dayIdx = i; break; }
            if (dayIdx < 0) continue;

            String apptTime = appt[4].trim();
            int slotIdx = findSlotIndex(apptTime);
            if (slotIdx < 0) continue;

            String cell = "P. " + appt[1].trim() + "\nDr. " + doctorName;
            grid[slotIdx][dayIdx] = grid[slotIdx][dayIdx].isEmpty()
                ? cell : grid[slotIdx][dayIdx] + "\n— — —\n" + cell;
        }

        for (int s = 0; s < TIME_SLOTS.length; s++) {
            Object[] row = new Object[8];
            row[0] = TIME_LABELS[s];
            for (int d = 0; d < 7; d++) row[d + 1] = grid[s][d];
            tableModel.addRow(row);
        }

        int todayCol = -1;
        for (int i = 0; i < 7; i++) if (colDates[i].equals(todayStr)) { todayCol = i + 1; break; }
        final int tc = todayCol;

        for (int r = 0; r < tblSchedule.getRowCount(); r++) {
            int maxLines = 1;
            for (int c = 1; c < 8; c++) {
                Object v = tableModel.getValueAt(r, c);
                if (v != null && !v.toString().isEmpty())
                    maxLines = Math.max(maxLines, v.toString().split("\n").length);
            }
            tblSchedule.setRowHeight(r, Math.max(40, maxLines * 18 + 8));
        }
        tblSchedule.setDefaultRenderer(Object.class, new MultiLineCellRenderer(tc));
    }

    private int findSlotIndex(String rawTime) {
        if (rawTime == null || rawTime.isEmpty()) return -1;

        String upper = rawTime.toUpperCase().trim();
        for (int i = 0; i < TIME_SLOTS.length; i++)
            if (TIME_SLOTS[i].equals(upper)) return i;

        Date apptTime = parseTime(rawTime);
        if (apptTime == null) return -1;

        int best = 0;
        long bestDiff = Long.MAX_VALUE;
        for (int i = 0; i < TIME_SLOTS.length; i++) {
            Date slotTime = parseTime(TIME_SLOTS[i]);
            if (slotTime == null) continue;
            long diff = Math.abs(apptTime.getTime() - slotTime.getTime());
            if (diff < bestDiff) { bestDiff = diff; best = i; }
        }
        return best;
    }

    private Date parseTime(String s) {
        for (String fmt : new String[]{"hh:mm a", "h:mm a", "HH:mm"}) {
            try { return new SimpleDateFormat(fmt, Locale.ENGLISH).parse(s.toUpperCase().trim()); }
            catch (ParseException ignored) {}
        }
        return null;
    }

    private Calendar getWeekMonday(Calendar date) {
        Calendar c = (Calendar) date.clone();
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        int dow = c.get(Calendar.DAY_OF_WEEK);
        int daysBack = (dow == Calendar.SUNDAY) ? 6 : (dow - Calendar.MONDAY);
        c.add(Calendar.DAY_OF_MONTH, -daysBack);
        return c;
    }

    private JButton makeBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg); b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setFocusPainted(false); b.setOpaque(true); b.setBorderPainted(false);
        b.setPreferredSize(new Dimension(140, 32));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void styleTable(JTable t) {
        t.setRowHeight(40);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        t.setShowGrid(true);
        t.setGridColor(new Color(0xBF, 0xEA, 0xF2));
        t.setSelectionBackground(new Color(0xBF, 0xEA, 0xF2));
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setIntercellSpacing(new Dimension(1, 1));

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                setBackground(new Color(0x1E, 0x7F, 0x8C));
                setForeground(Color.WHITE);
                setFont(new Font("Segoe UI", Font.BOLD, 12));
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(0x63, 0xC9, 0xD6)),
                    BorderFactory.createEmptyBorder(4, 6, 4, 6)));
                setOpaque(true);
                return this;
            }
        };
        for (int i = 0; i < t.getColumnCount(); i++)
            t.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
        t.getTableHeader().setPreferredSize(new Dimension(0, 36));
        t.getTableHeader().setReorderingAllowed(false);

        TableColumnModel cm = t.getColumnModel();
        cm.getColumn(0).setPreferredWidth(75);
        cm.getColumn(0).setMinWidth(65);
        cm.getColumn(0).setMaxWidth(90);
        for (int i = 1; i <= 7; i++) cm.getColumn(i).setPreferredWidth(130);

        t.setDefaultRenderer(Object.class, new MultiLineCellRenderer(-1));
    }

    static class MultiLineCellRenderer extends JTextArea implements TableCellRenderer {
        private final int todayCol;
        MultiLineCellRenderer(int todayCol) {
            this.todayCol = todayCol;
            setLineWrap(true); setWrapStyleWord(true); setOpaque(true);
        }
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int col) {
            setText(value == null ? "" : value.toString());
            boolean hasContent = value != null && !value.toString().isEmpty();
            boolean isToday    = (col == todayCol);
            boolean isTimeCol  = (col == 0);

            if (isTimeCol) {
                setBackground(new Color(0xBF, 0xEA, 0xF2));
                setForeground(new Color(0x1E, 0x7F, 0x8C));
                setFont(new Font("Segoe UI", Font.BOLD, 11));
            } else if (isSelected) {
                setBackground(new Color(0x63, 0xC9, 0xD6));
                setForeground(Color.BLACK);
                setFont(new Font("Segoe UI", Font.PLAIN, 12));
            } else if (hasContent) {
                setBackground(isToday ? new Color(200, 235, 255) : new Color(215, 245, 220));
                setForeground(new Color(20, 70, 30));
                setFont(new Font("Segoe UI", Font.PLAIN, 12));
            } else {
                setBackground(isToday
                    ? new Color(235, 248, 255)
                    : (row % 2 == 0 ? Color.WHITE : new Color(0xF4, 0xFB, 0xFD)));
                setForeground(Color.DARK_GRAY);
                setFont(new Font("Segoe UI", Font.PLAIN, 12));
            }
            setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
            return this;
        }
    }
}
