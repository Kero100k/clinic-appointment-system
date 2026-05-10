package com.mycompany.appointmentsystem;


import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.geom.*;
import java.text.*;
import java.util.*;
import java.util.List;

public class DashboardPanel extends JPanel {

    private JLabel valPatients, valDoctors, valTodayAppts, valWeekAppts;
    private JLabel valBooked, valCancelled, valCompleted;

    private DefaultTableModel todayModel;
    private JTable todayTable;

    private DefaultTableModel busyModel;
    private JTable busyTable;

    private PieChartPanel pieChart;

    private JPanel alertsPanel;

    private static final Color C1 = new Color(0x1E, 0x7F, 0x8C);
    private static final Color C2 = new Color(0x63, 0xC9, 0xD6);
    private static final Color C3 = new Color(0xBF, 0xEA, 0xF2);
    private static final Color C4 = new Color(0x20, 0x34, 0x3A);
    private static final Color BG = new Color(0xEA, 0xF7, 0xFB);
    private static final Color RED   = new Color(180, 50,  70);
    private static final Color GREY  = new Color(120, 120, 120);
    private static final Color GREEN = new Color(60,  160, 90);

    public DashboardPanel() {
        setLayout(new BorderLayout());
        setBackground(BG);

        JPanel titleBar = new JPanel(new BorderLayout());
        titleBar.setBackground(BG);
        titleBar.setBorder(BorderFactory.createEmptyBorder(18, 30, 6, 30));

        JLabel title = new JLabel("Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(C4);
        titleBar.add(title, BorderLayout.WEST);

        JButton btnRefresh = new JButton("⟳  Refresh");
        btnRefresh.setBackground(GREY);
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnRefresh.setFocusPainted(false);
        btnRefresh.setOpaque(true);
        btnRefresh.setBorderPainted(false);
        btnRefresh.setPreferredSize(new Dimension(150, 35));
        btnRefresh.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnRefresh.addActionListener(e -> refresh());
        titleBar.add(btnRefresh, BorderLayout.EAST);

        add(titleBar, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(BG);
        body.setBorder(BorderFactory.createEmptyBorder(0, 24, 24, 24));

        body.add(buildStatRow());
        body.add(Box.createRigidArea(new Dimension(0, 18)));

        JPanel row2 = new JPanel(new GridLayout(1, 2, 18, 0));
        row2.setBackground(BG);
        row2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));
        row2.add(buildTodayCard());
        row2.add(buildAlertsCard());
        body.add(row2);
        body.add(Box.createRigidArea(new Dimension(0, 18)));

        JPanel row3 = new JPanel(new GridLayout(1, 2, 18, 0));
        row3.setBackground(BG);
        row3.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));
        row3.add(buildBusyDoctorsCard());
        row3.add(buildStatusChartCard());
        body.add(row3);

        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG);
        add(scroll, BorderLayout.CENTER);

        refresh();
    }

    public void refresh() {
        List<String[]> appointments = FileManager.loadCSV("appointments.csv");
        List<String[]> patients     = FileManager.loadCSV("patients.csv");
        List<String[]> doctors      = FileManager.loadCSV("doctors.csv");

        String todayStr = new SimpleDateFormat("MM/dd/yyyy").format(new Date());
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        String weekStart = new SimpleDateFormat("MM/dd/yyyy").format(cal.getTime());
        cal.add(Calendar.DAY_OF_WEEK, 6);
        String weekEnd = new SimpleDateFormat("MM/dd/yyyy").format(cal.getTime());

        int totalPatients  = patients.size();
        int totalDoctors   = doctors.size();
        int todayCount     = 0;
        int weekCount      = 0;
        int bookedCount    = 0;
        int cancelledCount = 0;
        int completedCount = 0;

        List<String[]> todayAppts = new ArrayList<>();

        Map<String, Integer> doctorLoad = new LinkedHashMap<>();

        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");

        for (String[] row : appointments) {
            if (row.length < 6) continue;
            String date   = row[3].trim();
            String status = row[5].trim();

            if (date.equals(todayStr)) {
                todayCount++;
                todayAppts.add(row);
            }

            try {
                Date d = sdf.parse(date);
                Date ws = sdf.parse(weekStart);
                Date we = sdf.parse(weekEnd);
                if (!d.before(ws) && !d.after(we)) weekCount++;
            } catch (ParseException ignored) {}

            switch (status.toLowerCase()) {
                case "scheduled": case "booked":   bookedCount++;    break;
                case "cancelled":                  cancelledCount++; break;
                case "completed":                  completedCount++; break;
            }

            try {
                Date d = sdf.parse(date);
                Date ws = sdf.parse(weekStart);
                Date we = sdf.parse(weekEnd);
                if (!d.before(ws) && !d.after(we) && !status.equalsIgnoreCase("cancelled")) {
                    String doc = row[2].trim();
                    doctorLoad.merge(doc, 1, Integer::sum);
                }
            } catch (ParseException ignored) {}
        }

        valPatients.setText(String.valueOf(totalPatients));
        valDoctors.setText(String.valueOf(totalDoctors));
        valTodayAppts.setText(String.valueOf(todayCount));
        valWeekAppts.setText(String.valueOf(weekCount));
        valBooked.setText(String.valueOf(bookedCount));
        valCancelled.setText(String.valueOf(cancelledCount));
        valCompleted.setText(String.valueOf(completedCount));

        todayModel.setRowCount(0);
        todayAppts.sort(Comparator.comparing(r -> r[4]));
        for (String[] r : todayAppts) {
            todayModel.addRow(new Object[]{r[1], r[2], r[4], r[5]});
        }
        if (todayAppts.isEmpty()) {
            todayModel.addRow(new Object[]{"No appointments today", "", "", ""});
        }

        busyModel.setRowCount(0);
        doctorLoad.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(5)
            .forEach(e -> busyModel.addRow(new Object[]{e.getKey(), e.getValue()}));
        if (doctorLoad.isEmpty()) {
            busyModel.addRow(new Object[]{"No data this week", ""});
        }

        pieChart.setData(bookedCount, cancelledCount, completedCount);

        rebuildAlerts(appointments, todayStr);

        revalidate();
        repaint();

        saveDashboardStats(totalPatients, totalDoctors, todayCount, weekCount,
                           bookedCount, cancelledCount, completedCount);
    }

    private JPanel buildStatRow() {
        JPanel row = new JPanel(new GridLayout(1, 7, 12, 0));
        row.setBackground(BG);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        valPatients  = new JLabel("0"); valDoctors    = new JLabel("0");
        valTodayAppts = new JLabel("0"); valWeekAppts  = new JLabel("0");
        valBooked    = new JLabel("0"); valCancelled  = new JLabel("0");
        valCompleted = new JLabel("0");

        row.add(statCard("Patients",        valPatients,   C1,    "👥"));
        row.add(statCard("Doctors",         valDoctors,    C4,    "🩺"));
        row.add(statCard("Today",           valTodayAppts, C2,    "📅"));
        row.add(statCard("This Week",       valWeekAppts,  C1,    "📆"));
        row.add(statCard("Scheduled",       valBooked,     GREEN, "✅"));
        row.add(statCard("Cancelled",       valCancelled,  RED,   "❌"));
        row.add(statCard("Completed",       valCompleted,  GREY,  "☑"));

        return row;
    }

    private JPanel statCard(String label, JLabel valLbl, Color accent, String icon) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(C3, 1, true),
            BorderFactory.createEmptyBorder(12, 10, 12, 10)
        ));

        JLabel iconLbl = new JLabel(icon, SwingConstants.CENTER);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        iconLbl.setAlignmentX(CENTER_ALIGNMENT);

        valLbl.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valLbl.setForeground(accent);
        valLbl.setAlignmentX(CENTER_ALIGNMENT);

        JLabel lbl = new JLabel(label, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lbl.setForeground(GREY);
        lbl.setAlignmentX(CENTER_ALIGNMENT);

        JPanel bar = new JPanel();
        bar.setBackground(accent);
        bar.setMaximumSize(new Dimension(40, 3));
        bar.setAlignmentX(CENTER_ALIGNMENT);

        card.add(iconLbl);
        card.add(Box.createRigidArea(new Dimension(0, 4)));
        card.add(valLbl);
        card.add(Box.createRigidArea(new Dimension(0, 4)));
        card.add(lbl);
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(bar);

        return card;
    }

    private JPanel buildTodayCard() {
        JPanel card = whiteCard("📅  Today's Appointments");

        todayModel = new DefaultTableModel(
            new String[]{"Patient", "Doctor", "Time", "Status"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        todayTable = new JTable(todayModel);
        styleTable(todayTable);

        JScrollPane scroll = new JScrollPane(todayTable);
        scroll.setBorder(BorderFactory.createLineBorder(C3));
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildAlertsCard() {
        JPanel card = whiteCard("⚠️  Alerts");
        alertsPanel = new JPanel();
        alertsPanel.setLayout(new BoxLayout(alertsPanel, BoxLayout.Y_AXIS));
        alertsPanel.setBackground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(alertsPanel);
        scroll.setBorder(BorderFactory.createLineBorder(C3));
        scroll.getViewport().setBackground(Color.WHITE);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private void rebuildAlerts(List<String[]> appointments, String todayStr) {
        alertsPanel.removeAll();
        boolean any = false;

        SimpleDateFormat sdf  = new SimpleDateFormat("MM/dd/yyyy");
        SimpleDateFormat tFmt = new SimpleDateFormat("hh:mm a");
        Date now = new Date();

        for (String[] row : appointments) {
            if (row.length < 6) continue;
            String date   = row[3].trim();
            String time   = row[4].trim();
            String status = row[5].trim();

            if (date.equals(todayStr) && status.equalsIgnoreCase("Scheduled")) {
                try {
                    Date apptTime = tFmt.parse(time);
                    Calendar apptCal = Calendar.getInstance();
                    apptCal.setTime(apptTime);
                    Calendar nowCal = Calendar.getInstance();
                    apptCal.set(Calendar.YEAR,  nowCal.get(Calendar.YEAR));
                    apptCal.set(Calendar.MONTH, nowCal.get(Calendar.MONTH));
                    apptCal.set(Calendar.DAY_OF_MONTH, nowCal.get(Calendar.DAY_OF_MONTH));
                    long diff = apptCal.getTimeInMillis() - now.getTime();
                    if (diff > 0 && diff <= 2 * 60 * 60 * 1000) {
                        long mins = diff / 60000;
                        addAlert(alertsPanel,
                            "🕐 " + row[1] + " with Dr. " + row[2] + " in " + mins + " min",
                            new Color(255, 243, 205));
                        any = true;
                    }
                } catch (ParseException ignored) {}
            }

            if (status.equalsIgnoreCase("Scheduled")) {
                try {
                    Date apptDate = sdf.parse(date);
                    Date today    = sdf.parse(todayStr);
                    if (apptDate.before(today)) {
                        addAlert(alertsPanel,
                            "📌 Overdue: " + row[1] + " — " + date,
                            new Color(255, 220, 220));
                        any = true;
                    }
                } catch (ParseException ignored) {}
            }
        }

        if (!any) {
            addAlert(alertsPanel, "✅ No alerts — everything looks good!", new Color(220, 245, 220));
        }

        alertsPanel.revalidate();
        alertsPanel.repaint();
    }

    private void addAlert(JPanel panel, String msg, Color bg) {
        JLabel lbl = new JLabel("<html><body style='padding:4px'>" + msg + "</body></html>");
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setOpaque(true);
        lbl.setBackground(bg);
        lbl.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 3, 0, 0, C1),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
        lbl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(lbl);
        panel.add(Box.createRigidArea(new Dimension(0, 4)));
    }

    private JPanel buildBusyDoctorsCard() {
        JPanel card = whiteCard("👨‍⚕️  Busiest Doctors This Week");

        busyModel = new DefaultTableModel(new String[]{"Doctor", "Appointments"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        busyTable = new JTable(busyModel);
        styleTable(busyTable);

        busyTable.getColumnModel().getColumn(1).setCellRenderer(new BarCellRenderer());

        JScrollPane scroll = new JScrollPane(busyTable);
        scroll.setBorder(BorderFactory.createLineBorder(C3));
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildStatusChartCard() {
        JPanel card = whiteCard("📊  Appointment Status");
        pieChart = new PieChartPanel();
        card.add(pieChart, BorderLayout.CENTER);
        return card;
    }

    private void saveDashboardStats(int patients, int doctors, int today,
                                    int week, int booked, int cancelled, int completed) {
        String timestamp = new SimpleDateFormat("MM/dd/yyyy HH:mm").format(new Date());
        List<String[]> rows = FileManager.loadCSV("dashboard_stats.csv");

        if (rows.size() >= 100) rows = rows.subList(rows.size() - 99, rows.size());

        rows.add(new String[]{
            timestamp,
            String.valueOf(patients),
            String.valueOf(doctors),
            String.valueOf(today),
            String.valueOf(week),
            String.valueOf(booked),
            String.valueOf(cancelled),
            String.valueOf(completed)
        });

        FileManager.saveCSV("dashboard_stats.csv",
            "timestamp,patients,doctors,todayAppts,weekAppts,booked,cancelled,completed",
            rows);
    }

    private JPanel whiteCard(String headerText) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(C3, 1, true),
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JLabel hdr = new JLabel(headerText);
        hdr.setFont(new Font("Segoe UI", Font.BOLD, 13));
        hdr.setForeground(C4);
        hdr.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        card.add(hdr, BorderLayout.NORTH);
        return card;
    }

    private void styleTable(JTable t) {
        t.setRowHeight(26);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        t.setSelectionBackground(C3);
        t.setGridColor(new Color(230, 235, 240));
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setShowGrid(true);
        t.setFillsViewportHeight(true);

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                setBackground(C1);
                setForeground(Color.WHITE);
                setFont(new Font("Segoe UI", Font.BOLD, 12));
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 2, 0, C2),
                    BorderFactory.createEmptyBorder(4, 8, 4, 8)
                ));
                setOpaque(true);
                return this;
            }
        };
        for (int i = 0; i < t.getColumnCount(); i++) {
            t.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
        }
        t.getTableHeader().setPreferredSize(new Dimension(0, 32));
        t.getTableHeader().setReorderingAllowed(false);
    }

    private static class BarCellRenderer extends DefaultTableCellRenderer {
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int col) {

            int val = 0;
            try { val = Integer.parseInt(value.toString()); } catch (Exception ignored) {}
            final int v = val;

            int max = 1;
            for (int r = 0; r < table.getRowCount(); r++) {
                try {
                    int n = Integer.parseInt(table.getValueAt(r, col).toString());
                    if (n > max) max = n;
                } catch (Exception ignored) {}
            }
            final int mx = max;

            return new JPanel() {
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    int w = (int) ((getWidth() - 50) * ((double) v / mx));
                    g2.setColor(new Color(0x1E, 0x7F, 0x8C));
                    g2.fillRoundRect(4, 6, Math.max(w, 0), getHeight() - 12, 6, 6);
                    g2.setColor(new Color(0x20, 0x34, 0x3A));
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                    g2.drawString(String.valueOf(v), getWidth() - 42, getHeight() / 2 + 5);
                }
            };
        }
    }

    private static class PieChartPanel extends JPanel {
        private int booked, cancelled, completed;
        private static final Color[] COLORS = {
            new Color(0x1E, 0x7F, 0x8C),
            new Color(180, 50, 70),
            new Color(60, 160, 90)
        };
        private static final String[] LABELS = {"Scheduled", "Cancelled", "Completed"};

        PieChartPanel() {
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(300, 220));
        }

        void setData(int booked, int cancelled, int completed) {
            this.booked = booked;
            this.cancelled = cancelled;
            this.completed = completed;
            repaint();
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int total = booked + cancelled + completed;
            if (total == 0) {
                g2.setColor(Color.GRAY);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                g2.drawString("No data yet", getWidth() / 2 - 35, getHeight() / 2);
                return;
            }

            int[] vals = {booked, cancelled, completed};
            int size = Math.min(getWidth() / 2 - 20, getHeight() - 60);
            int x = 20, y = (getHeight() - size) / 2;

            double start = -90;
            for (int i = 0; i < 3; i++) {
                double sweep = 360.0 * vals[i] / total;
                g2.setColor(COLORS[i]);
                g2.fill(new Arc2D.Double(x, y, size, size, start, sweep, Arc2D.PIE));
                start += sweep;
            }

            g2.setColor(Color.WHITE);
            int hole = size / 3;
            g2.fillOval(x + size / 2 - hole / 2, y + size / 2 - hole / 2, hole, hole);

            g2.setColor(new Color(0x20, 0x34, 0x3A));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
            String tot = String.valueOf(total);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(tot, x + size / 2 - fm.stringWidth(tot) / 2,
                          y + size / 2 + fm.getAscent() / 2 - 2);

            int lx = x + size + 20, ly = y + 20;
            for (int i = 0; i < 3; i++) {
                g2.setColor(COLORS[i]);
                g2.fillRoundRect(lx, ly, 14, 14, 4, 4);
                g2.setColor(new Color(0x20, 0x34, 0x3A));
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                int pct = (int) Math.round(100.0 * vals[i] / total);
                g2.drawString(LABELS[i] + " (" + pct + "%)", lx + 20, ly + 12);
                ly += 28;
            }
        }
    }
}
