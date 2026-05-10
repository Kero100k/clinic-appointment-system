package com.mycompany.appointmentsystem;

import javax.swing.*;
import java.awt.*;

public class Main extends JFrame {

    private JPanel           mainContainer;
    private CardLayout       cardLayout;
    private DashboardPanel   dashboardPanel;
    private PatientPanel     patientPanel;
    private DoctorPanel      doctorPanel;
    private AppointmentPanel appointmentPanel;
    private HistoryPanel     historyPanel;
    private SchedulePanel    schedulePanel;
    private AnalyticsPanel   analyticsPanel;

    public Main() {
        setTitle("Clinic System");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        try {
            java.net.URL iconUrl = getClass().getResource("/com/mycompany/appointmentsystem/clinic.png");
            if (iconUrl != null) setIconImage(new ImageIcon(iconUrl).getImage());
        } catch (Exception ignored) {}

        dashboardPanel   = new DashboardPanel();
        patientPanel     = new PatientPanel();
        doctorPanel      = new DoctorPanel();
        appointmentPanel = new AppointmentPanel();
        historyPanel     = new HistoryPanel();
        schedulePanel    = new SchedulePanel();
        analyticsPanel   = new AnalyticsPanel();

        doctorPanel.setAppointmentPanel(appointmentPanel);
        patientPanel.setDashboardPanel(dashboardPanel);
        doctorPanel.setDashboardPanel(dashboardPanel);
        appointmentPanel.setSchedulePanel(schedulePanel);
        appointmentPanel.setDashboardPanel(dashboardPanel);
        appointmentPanel.setAnalyticsPanel(analyticsPanel);
        appointmentPanel.autoCompletePastAppointments();

        cardLayout    = new CardLayout();
        mainContainer = new JPanel(cardLayout);

        mainContainer.add(buildHomePanel(),                        "Home");
        mainContainer.add(wrapWithHome(dashboardPanel),            "Dashboard");
        mainContainer.add(wrapWithHome(patientPanel),              "Patients");
        mainContainer.add(wrapWithHome(appointmentPanel),          "Appointments");
        mainContainer.add(wrapWithHome(doctorPanel),               "Doctors");
        mainContainer.add(wrapWithHome(schedulePanel),             "Schedules");
        mainContainer.add(wrapWithHome(analyticsPanel),            "Analytics");
        mainContainer.add(wrapWithHome(historyPanel),              "History");

        add(mainContainer);
        showCard("Home");
    }

    public void showCard(String name) {
        switch (name) {
            case "Dashboard":    dashboardPanel.refresh(); break;
            case "Appointments":
                appointmentPanel.loadPatientDropdown();
                appointmentPanel.loadDoctorDropdown();
                appointmentPanel.loadTable();
                break;
            case "Schedules":   schedulePanel.refresh(); break;
            case "Analytics":   analyticsPanel.refresh(); break;
            case "History":     historyPanel.loadTable(""); break;
        }
        cardLayout.show(mainContainer, name);
    }

    private JPanel wrapWithHome(JPanel inner) {
        JPanel wrapper = new JPanel(new BorderLayout());

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        topBar.setBackground(new Color(0xEA, 0xF7, 0xFB));

        JButton homeBtn = new JButton("Home");
        homeBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        homeBtn.setBackground(Color.WHITE);
        homeBtn.setForeground(new Color(0x20, 0x34, 0x3A));
        homeBtn.setFocusPainted(false);
        homeBtn.setOpaque(true);
        homeBtn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0x63, 0xC9, 0xD6), 1, true),
            BorderFactory.createEmptyBorder(5, 16, 5, 16)
        ));
        homeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        homeBtn.addActionListener(e -> showCard("Home"));

        topBar.add(homeBtn);
        wrapper.add(topBar, BorderLayout.NORTH);
        wrapper.add(inner,  BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel buildHomePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(0xEA, 0xF7, 0xFB));

        JLabel title = new JLabel("Clinic System", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(new Color(0x20, 0x34, 0x3A));
        title.setBorder(BorderFactory.createEmptyBorder(50, 0, 30, 0));
        panel.add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 3, 30, 30));
        grid.setBackground(new Color(0xEA, 0xF7, 0xFB));
        grid.setBorder(BorderFactory.createEmptyBorder(20, 120, 20, 120));

        grid.add(makeDashCard("Dashboard",    "Live Stats & Insights",  new Color(0x63, 0xC9, 0xD6), "Dashboard"));
        grid.add(makeDashCard("Patients",     "Manage Patients",        new Color(0x1E, 0x7F, 0x8C), "Patients"));
        grid.add(makeDashCard("Appointments", "Schedule Appointments",  new Color(0x63, 0xC9, 0xD6), "Appointments"));
        grid.add(makeDashCard("Doctors",      "Doctor Information",     new Color(0x20, 0x34, 0x3A), "Doctors"));
        grid.add(makeDashCard("Schedules",    "View Doctor Schedules",  new Color(0xBF, 0xEA, 0xF2), "Schedules"));
        grid.add(makeDashCard("Analytics",    "Charts & Insights",      new Color(0x1E, 0x7F, 0x8C), "Analytics"));

        panel.add(grid, BorderLayout.CENTER);

        JButton btnExit = new JButton("Exit");
        btnExit.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnExit.setBackground(new Color(180, 50, 50));
        btnExit.setForeground(Color.WHITE);
        btnExit.setFocusPainted(false);
        btnExit.setOpaque(true);
        btnExit.setBorderPainted(false);
        btnExit.setPreferredSize(new Dimension(120, 38));
        btnExit.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnExit.addActionListener(e -> System.exit(0));

        JPanel south = new JPanel();
        south.setBackground(new Color(0xEA, 0xF7, 0xFB));
        south.setBorder(BorderFactory.createEmptyBorder(10, 0, 40, 0));
        south.add(btnExit);
        panel.add(south, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel makeDashCard(String label, String sub, Color color, String cardName) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xBF, 0xEA, 0xF2), 1, true),
            BorderFactory.createEmptyBorder(30, 20, 30, 20)
        ));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel nameLbl = new JLabel(label, SwingConstants.CENTER);
        nameLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        nameLbl.setForeground(color);
        nameLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subLbl = new JLabel(sub, SwingConstants.CENTER);
        subLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subLbl.setForeground(Color.GRAY);
        subLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel bar = new JPanel();
        bar.setBackground(color);
        bar.setPreferredSize(new Dimension(60, 5));
        bar.setMaximumSize(new Dimension(60, 5));
        bar.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(Box.createVerticalGlue());
        card.add(bar);
        card.add(Box.createRigidArea(new Dimension(0, 18)));
        card.add(nameLbl);
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        card.add(subLbl);
        card.add(Box.createVerticalGlue());

        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                card.setBackground(new Color(0xBF, 0xEA, 0xF2));
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(color, 2, true),
                    BorderFactory.createEmptyBorder(29, 19, 29, 19)
                ));
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                card.setBackground(Color.WHITE);
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(0xBF, 0xEA, 0xF2), 1, true),
                    BorderFactory.createEmptyBorder(30, 20, 30, 20)
                ));
            }
            public void mouseClicked(java.awt.event.MouseEvent e) {
                showCard(cardName);
            }
        });

        return card;
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            LoginPanel login = new LoginPanel(null);
            login.setOnLoginSuccess(() -> {
                login.dispose();
                new Main().setVisible(true);
            });
            login.setVisible(true);
        });
    }
}
