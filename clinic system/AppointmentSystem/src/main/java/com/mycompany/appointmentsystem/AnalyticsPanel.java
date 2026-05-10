package com.mycompany.appointmentsystem;


import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.geom.*;
import java.text.*;
import java.util.*;
import java.util.List;
import java.util.stream.*;

public class AnalyticsPanel extends JPanel {

    private static final Color C1  = new Color(0x1E, 0x7F, 0x8C);
    private static final Color C2  = new Color(0x63, 0xC9, 0xD6);
    private static final Color C3  = new Color(0xBF, 0xEA, 0xF2);
    private static final Color C4  = new Color(0x20, 0x34, 0x3A);
    private static final Color BG  = new Color(0xEA, 0xF7, 0xFB);
    private static final Color RED   = new Color(220, 70,  70);
    private static final Color GREEN = new Color(50,  160, 90);
    private static final Color AMBER = new Color(230, 150,  30);
    private static final Color GREY  = new Color(120, 120, 120);

    private BarChartPanel   trendChart;
    private BarChartPanel   peakChart;
    private BarChartPanel   monthChart;
    private DoctorPerfPanel doctorPerfPanel;
    private PatientInsightPanel patientInsightPanel;

    private JLabel lblAvgVisits, lblTopPatient, lblThisMonth, lblLastMonth, lblMonthDelta;

    public AnalyticsPanel() {
        setLayout(new BorderLayout());
        setBackground(BG);
        buildUI();
        refresh();
    }

    private void buildUI() {

        JPanel titleBar = new JPanel(new BorderLayout());
        titleBar.setBackground(BG);
        titleBar.setBorder(BorderFactory.createEmptyBorder(18, 30, 6, 30));

        JLabel title = new JLabel("📊  Analytics & Insights");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(C4);
        titleBar.add(title, BorderLayout.WEST);

        JButton btnRefresh = styledBtn("⟳  Refresh", GREY);
        btnRefresh.addActionListener(e -> refresh());
        titleBar.add(btnRefresh, BorderLayout.EAST);
        add(titleBar, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(BG);
        body.setBorder(BorderFactory.createEmptyBorder(0, 24, 30, 24));

        JPanel row1 = evenRow(2);
        trendChart = new BarChartPanel("📈  Appointments by Day of Week",
            new String[]{"Mon","Tue","Wed","Thu","Fri","Sat","Sun"},
            new int[7], C1);
        peakChart = new BarChartPanel("🕐  Peak Booking Hours",
            new String[0], new int[0], C2);
        row1.add(card(trendChart));
        row1.add(card(peakChart));
        body.add(row1);
        body.add(gap());

        JPanel row2 = evenRow(1);
        monthChart = new BarChartPanel("📅  Monthly Appointment Comparison",
            new String[0], new int[0], new Color(90, 160, 220));
        monthChart.setPreferredSize(new Dimension(0, 200));
        row2.add(card(monthChart));
        body.add(row2);
        body.add(gap());

        JPanel row3 = evenRow(1);
        doctorPerfPanel = new DoctorPerfPanel();
        row3.add(card(doctorPerfPanel));
        body.add(row3);
        body.add(gap());

        JPanel row4 = evenRow(1);
        patientInsightPanel = new PatientInsightPanel();
        row4.add(card(patientInsightPanel));
        body.add(row4);

        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    public void refresh() {
        List<String[]> appts = FileManager.loadCSV("appointments.csv");

        refreshTrends(appts);
        refreshPeakHours(appts);
        refreshMonthly(appts);
        refreshDoctorPerf(appts);
        refreshPatientInsights(appts);

        revalidate();
        repaint();
    }

    private void refreshTrends(List<String[]> appts) {
        int[] counts = new int[7];
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");
        for (String[] a : appts) {
            if (a.length < 4) continue;
            if (isCancelled(a)) continue;
            try {
                Calendar cal = Calendar.getInstance();
                cal.setTime(sdf.parse(a[3].trim()));
                int dow = cal.get(Calendar.DAY_OF_WEEK);
                int idx = (dow == Calendar.SUNDAY) ? 6 : dow - Calendar.MONDAY;
                counts[idx]++;
            } catch (ParseException ignored) {}
        }
        trendChart.setData(new String[]{"Mon","Tue","Wed","Thu","Fri","Sat","Sun"}, counts);
    }

    private void refreshPeakHours(List<String[]> appts) {

        String[] labels = {"8AM","9AM","10AM","11AM","12PM","1PM","2PM","3PM","4PM","5PM"};
        int[] counts = new int[10];
        for (String[] a : appts) {
            if (a.length < 5) continue;
            if (isCancelled(a)) continue;
            try {
                Date t = parseTime(a[4].trim());
                if (t == null) continue;
                Calendar tc = Calendar.getInstance();
                tc.setTime(t);
                int h = tc.get(Calendar.HOUR_OF_DAY);
                if (h >= 8 && h <= 17) counts[h - 8]++;
            } catch (Exception ignored) {}
        }
        peakChart.setData(labels, counts);
    }

    private void refreshMonthly(List<String[]> appts) {
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");
        Calendar now = Calendar.getInstance();
        int thisYear  = now.get(Calendar.YEAR);
        int thisMonth = now.get(Calendar.MONTH);

        String[] labels = new String[6];
        int[] counts = new int[6];
        SimpleDateFormat labelFmt = new SimpleDateFormat("MMM yy");

        for (int i = 5; i >= 0; i--) {
            Calendar mc = Calendar.getInstance();
            mc.add(Calendar.MONTH, -i);
            labels[5 - i] = labelFmt.format(mc.getTime());
            counts[5 - i] = 0;
        }

        for (String[] a : appts) {
            if (a.length < 4) continue;
            try {
                Calendar ac = Calendar.getInstance();
                ac.setTime(sdf.parse(a[3].trim()));
                int monthsAgo = (thisYear - ac.get(Calendar.YEAR)) * 12
                    + (thisMonth - ac.get(Calendar.MONTH));
                if (monthsAgo >= 0 && monthsAgo < 6)
                    counts[5 - monthsAgo]++;
            } catch (ParseException ignored) {}
        }

        monthChart.setData(labels, counts);
    }

    private void refreshDoctorPerf(List<String[]> appts) {

        Map<String, int[]> map = new LinkedHashMap<>();
        for (String[] a : appts) {
            if (a.length < 6) continue;
            String doc    = a[2].trim();
            String status = a[5].trim().toLowerCase();
            map.computeIfAbsent(doc, k -> new int[3]);
            map.get(doc)[0]++;
            if (status.equals("completed"))  map.get(doc)[1]++;
            if (status.equals("cancelled"))  map.get(doc)[2]++;
        }
        doctorPerfPanel.setData(map);
    }

    private void refreshPatientInsights(List<String[]> appts) {
        Map<String, Integer> visits = new LinkedHashMap<>();
        for (String[] a : appts) {
            if (a.length < 2) continue;
            String p = a[1].trim();
            visits.merge(p, 1, Integer::sum);
        }
        patientInsightPanel.setData(visits);
    }

    static class BarChartPanel extends JPanel {
        private String   chartTitle;
        private String[] labels = {};
        private int[]    values = {};
        private Color    barColor;

        BarChartPanel(String title, String[] labels, int[] values, Color barColor) {
            this.chartTitle = title;
            this.labels     = labels;
            this.values     = values;
            this.barColor   = barColor;
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(0, 230));
        }

        void setData(String[] labels, int[] values) {
            this.labels = labels;
            this.values = values;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int W = getWidth(), H = getHeight();
            int PAD_L = 42, PAD_R = 16, PAD_T = 36, PAD_B = 36;
            int chartW = W - PAD_L - PAD_R;
            int chartH = H - PAD_T - PAD_B;

            g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
            g2.setColor(new Color(0x20, 0x34, 0x3A));
            g2.drawString(chartTitle, PAD_L, 20);

            if (labels == null || labels.length == 0) {
                g2.setColor(Color.GRAY);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                g2.drawString("No data yet", W / 2 - 35, H / 2);
                return;
            }

            int max = Arrays.stream(values).max().orElse(1);
            if (max == 0) max = 1;

            int n = labels.length;
            int barW = Math.max(4, (chartW - (n + 1) * 6) / n);
            int gap  = (chartW - n * barW) / (n + 1);

            g2.setColor(new Color(230, 235, 240));
            for (int i = 1; i <= 4; i++) {
                int y = PAD_T + chartH - (int)((double) i / 4 * chartH);
                g2.drawLine(PAD_L, y, PAD_L + chartW, y);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 9));
                g2.setColor(GREY);
                g2.drawString(String.valueOf((int)((double) i / 4 * max)), 2, y + 4);
                g2.setColor(new Color(230, 235, 240));
            }

            for (int i = 0; i < n; i++) {
                int x = PAD_L + gap + i * (barW + gap);
                int bh = (int)((double) values[i] / max * chartH);
                int y  = PAD_T + chartH - bh;

                GradientPaint gp = new GradientPaint(
                    x, y, barColor.brighter(),
                    x, PAD_T + chartH, barColor.darker());
                g2.setPaint(gp);
                g2.fillRoundRect(x, y, barW, bh, 5, 5);

                if (values[i] > 0) {
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                    g2.setColor(new Color(0x20, 0x34, 0x3A));
                    String val = String.valueOf(values[i]);
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(val, x + (barW - fm.stringWidth(val)) / 2, y - 3);
                }

                g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                g2.setColor(GREY);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(labels[i], x + (barW - fm.stringWidth(labels[i])) / 2,
                    PAD_T + chartH + 14);
            }

            g2.setColor(new Color(200, 210, 220));
            g2.drawLine(PAD_L, PAD_T, PAD_L, PAD_T + chartH);
            g2.drawLine(PAD_L, PAD_T + chartH, PAD_L + chartW, PAD_T + chartH);
        }
    }

    static class DoctorPerfPanel extends JPanel {
        private final DefaultTableModel model;
        private final JTable table;

        DoctorPerfPanel() {
            setLayout(new BorderLayout(0, 8));
            setBackground(Color.WHITE);

            JLabel hdr = new JLabel("👨‍⚕️  Doctor Performance  —  Completion & Cancellation Rates");
            hdr.setFont(new Font("Segoe UI", Font.BOLD, 13));
            hdr.setForeground(new Color(0x20, 0x34, 0x3A));
            add(hdr, BorderLayout.NORTH);

            model = new DefaultTableModel(
                new String[]{"Doctor","Total","Completed","Cancelled","Completion %","Cancellation %"}, 0) {
                public boolean isCellEditable(int r, int c) { return false; }
            };
            table = new JTable(model);
            styleTable(table);

            table.getColumnModel().getColumn(4).setCellRenderer(new PctBarRenderer(GREEN));
            table.getColumnModel().getColumn(5).setCellRenderer(new PctBarRenderer(RED));

            JScrollPane scroll = new JScrollPane(table);
            scroll.setBorder(BorderFactory.createLineBorder(new Color(0xBF, 0xEA, 0xF2)));
            scroll.setPreferredSize(new Dimension(0, 200));
            add(scroll, BorderLayout.CENTER);
        }

        void setData(Map<String, int[]> map) {
            model.setRowCount(0);
            map.entrySet().stream()
                .sorted((a, b) -> b.getValue()[0] - a.getValue()[0])
                .forEach(e -> {
                    int total = e.getValue()[0];
                    int comp  = e.getValue()[1];
                    int canc  = e.getValue()[2];
                    int compPct = total == 0 ? 0 : (int) Math.round(100.0 * comp / total);
                    int cancPct = total == 0 ? 0 : (int) Math.round(100.0 * canc / total);
                    model.addRow(new Object[]{
                        e.getKey(), total, comp, canc,
                        compPct, cancPct
                    });
                });
            if (map.isEmpty()) model.addRow(new Object[]{"No data","","","","",""});
        }
    }

    static class PatientInsightPanel extends JPanel {
        private final DefaultTableModel model;

        PatientInsightPanel() {
            setLayout(new BorderLayout(0, 8));
            setBackground(Color.WHITE);

            JLabel hdr = new JLabel("🏥  Patient Insights  —  Most Frequent Visitors");
            hdr.setFont(new Font("Segoe UI", Font.BOLD, 13));
            hdr.setForeground(new Color(0x20, 0x34, 0x3A));
            add(hdr, BorderLayout.NORTH);

            JPanel summary = new JPanel(new FlowLayout(FlowLayout.LEFT, 24, 4));
            summary.setBackground(new Color(0xEA, 0xF7, 0xFB));
            summary.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));

            model = new DefaultTableModel(
                new String[]{"Rank","Patient","Total Visits","Share %"}, 0) {
                public boolean isCellEditable(int r, int c) { return false; }
            };
            JTable table = new JTable(model);
            styleTable(table);
            table.getColumnModel().getColumn(3).setCellRenderer(new PctBarRenderer(new Color(0x1E, 0x7F, 0x8C)));

            JScrollPane scroll = new JScrollPane(table);
            scroll.setBorder(BorderFactory.createLineBorder(new Color(0xBF, 0xEA, 0xF2)));
            scroll.setPreferredSize(new Dimension(0, 200));

            add(summary, BorderLayout.CENTER);
            add(scroll, BorderLayout.SOUTH);
        }

        void setData(Map<String, Integer> visits) {
            model.setRowCount(0);
            int total = visits.values().stream().mapToInt(i -> i).sum();
            if (total == 0) { model.addRow(new Object[]{"","No data","",""}); return; }

            int[] rank = {1};
            visits.entrySet().stream()
                .sorted(Map.Entry.<String,Integer>comparingByValue().reversed())
                .limit(10)
                .forEach(e -> {
                    int pct = (int) Math.round(100.0 * e.getValue() / total);
                    model.addRow(new Object[]{rank[0]++, e.getKey(), e.getValue(), pct});
                });
        }
    }

    static class PctBarRenderer extends DefaultTableCellRenderer {
        private final Color barColor;
        PctBarRenderer(Color c) { this.barColor = c; }

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int col) {

            int pct = 0;
            try { pct = Integer.parseInt(value.toString()); } catch (Exception ignored) {}
            final int p = pct;

            return new JPanel() {
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    setBackground(isSelected ? new Color(0xBF, 0xEA, 0xF2) : Color.WHITE);
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    int bw = (int)((getWidth() - 50) * p / 100.0);
                    g2.setColor(barColor.brighter());
                    g2.fillRoundRect(4, 5, Math.max(bw, 0), getHeight() - 10, 6, 6);
                    g2.setColor(new Color(0x20, 0x34, 0x3A));
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                    String txt = p + "%";
                    g2.drawString(txt, getWidth() - 36, getHeight() / 2 + 5);
                }
            };
        }
    }

    private boolean isCancelled(String[] a) {
        return a.length >= 6 && "cancelled".equalsIgnoreCase(a[5].trim());
    }

    private Date parseTime(String s) {
        for (String fmt : new String[]{"hh:mm a","h:mm a","HH:mm"}) {
            try { return new SimpleDateFormat(fmt, Locale.ENGLISH).parse(s.toUpperCase()); }
            catch (ParseException ignored) {}
        }
        return null;
    }

    private JPanel evenRow(int cols) {
        JPanel p = new JPanel(new GridLayout(1, cols, 18, 0));
        p.setBackground(BG);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));
        return p;
    }

    private JPanel card(JComponent content) {
        JPanel c = new JPanel(new BorderLayout());
        c.setBackground(Color.WHITE);
        c.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(C3, 1, true),
            BorderFactory.createEmptyBorder(14, 14, 14, 14)));
        c.add(content, BorderLayout.CENTER);
        return c;
    }

    private Component gap() {
        return Box.createRigidArea(new Dimension(0, 18));
    }

    private JButton styledBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg); b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setFocusPainted(false); b.setOpaque(true); b.setBorderPainted(false);
        b.setPreferredSize(new Dimension(150, 35));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private static void styleTable(JTable t) {
        t.setRowHeight(28);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        t.setSelectionBackground(new Color(0xBF, 0xEA, 0xF2));
        t.setGridColor(new Color(230, 235, 240));
        t.setShowGrid(true);
        t.setFillsViewportHeight(true);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setPreferredSize(new Dimension(0, 32));

        DefaultTableCellRenderer hr = new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(table, value, sel, foc, r, c);
                setBackground(new Color(0x1E, 0x7F, 0x8C));
                setForeground(Color.WHITE);
                setFont(new Font("Segoe UI", Font.BOLD, 12));
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0,0,2,0, new Color(0x63,0xC9,0xD6)),
                    BorderFactory.createEmptyBorder(4,8,4,8)));
                setOpaque(true);
                return this;
            }
        };
        for (int i = 0; i < t.getColumnCount(); i++)
            t.getColumnModel().getColumn(i).setHeaderRenderer(hr);
    }
}
