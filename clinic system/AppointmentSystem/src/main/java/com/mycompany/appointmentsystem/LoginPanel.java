package com.mycompany.appointmentsystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;

public class LoginPanel extends JFrame {

    private boolean loginSuccessful = false;
    private Runnable onLoginSuccess;

    private JTextField     txtLoginUsername;
    private JPasswordField txtLoginPassword;

    private JTextField     txtSignupUsername;
    private JPasswordField txtSignupPassword;
    private JPasswordField txtSignupConfirm;
    private JTextField     txtSignupFullName;

    private static final String USERS_FILE   = "users.csv";
    private static final String USERS_HEADER = "username,password,fullname";

    private static final Color TEAL_DARK  = new Color(0x1E, 0x7F, 0x8C);
    private static final Color TEAL_MID   = new Color(0x63, 0xC9, 0xD6);
    private static final Color TEAL_LIGHT = new Color(0xBF, 0xEA, 0xF2);

    public LoginPanel(JFrame parent) {
        super("Clinic System - Login");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { System.exit(0); }
        });
        try {
            java.net.URL iconUrl = getClass().getResource("/com/mycompany/appointmentsystem/clinic.png");
            if (iconUrl != null) setIconImage(new javax.swing.ImageIcon(iconUrl).getImage());
        } catch (Exception ignored) {}
        initComponents();
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(screen.width, screen.height);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }

    public void setOnLoginSuccess(Runnable callback) {
        this.onLoginSuccess = callback;
    }

    public boolean isLoginSuccessful() {
        return loginSuccessful;
    }

    private static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(password.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            return password;
        }
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        JSplitPane split = new JSplitPane(
            JSplitPane.HORIZONTAL_SPLIT,
            buildLeftPanel(),
            buildRightPanel()
        );
        split.setDividerSize(0);
        split.setResizeWeight(0.45);
        split.setBorder(null);

        root.add(split, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel buildLeftPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(TEAL_DARK);

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(TEAL_DARK);
        inner.setBorder(BorderFactory.createEmptyBorder(0, 60, 0, 60));

        JLabel icon = new JLabel("🏥");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 80));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);
        inner.add(icon);

        inner.add(Box.createRigidArea(new Dimension(0, 24)));

        JLabel title1 = new JLabel("Clinic Management");
        title1.setFont(new Font("Segoe UI", Font.BOLD, 36));
        title1.setForeground(Color.WHITE);
        title1.setAlignmentX(Component.CENTER_ALIGNMENT);
        inner.add(title1);

        JLabel title2 = new JLabel("System");
        title2.setFont(new Font("Segoe UI", Font.BOLD, 36));
        title2.setForeground(TEAL_LIGHT);
        title2.setAlignmentX(Component.CENTER_ALIGNMENT);
        inner.add(title2);

        inner.add(Box.createRigidArea(new Dimension(0, 18)));

        JPanel divider = new JPanel();
        divider.setBackground(TEAL_MID);
        divider.setMaximumSize(new Dimension(90, 4));
        divider.setPreferredSize(new Dimension(90, 4));
        divider.setAlignmentX(Component.CENTER_ALIGNMENT);
        inner.add(divider);

        inner.add(Box.createRigidArea(new Dimension(0, 24)));

        for (String f : new String[]{
                "✓  Patient Management",
                "✓  Appointment Scheduling",
                "✓  Doctor Profiles",
                "✓  Analytics & Insights",
                "✓  History & Reports"}) {
            JLabel lbl = new JLabel(f);
            lbl.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            lbl.setForeground(TEAL_LIGHT);
            lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
            lbl.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
            inner.add(lbl);
        }

        inner.add(Box.createRigidArea(new Dimension(0, 40)));

        JLabel copy = new JLabel("© 2026 Clinic System");
        copy.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        copy.setForeground(new Color(150, 210, 220));
        copy.setAlignmentX(Component.CENTER_ALIGNMENT);
        inner.add(copy);

        panel.add(inner);
        return panel;
    }

    private JPanel buildRightPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(Color.WHITE);
        inner.setMaximumSize(new Dimension(440, Integer.MAX_VALUE));

        JLabel welcome = new JLabel("Welcome Back");
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 32));
        welcome.setForeground(TEAL_DARK);
        welcome.setAlignmentX(Component.CENTER_ALIGNMENT);
        inner.add(welcome);

        JLabel sub = new JLabel("Sign in to your account");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        sub.setForeground(Color.GRAY);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        inner.add(sub);

        inner.add(Box.createRigidArea(new Dimension(0, 32)));

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabs.setBackground(Color.WHITE);
        tabs.addTab("  Login  ",   buildLoginTab());
        tabs.addTab("  Sign Up  ", buildSignupTab());
        tabs.setMaximumSize(new Dimension(440, 420));
        tabs.setAlignmentX(Component.CENTER_ALIGNMENT);
        inner.add(tabs);

        panel.add(inner);
        return panel;
    }

    private JPanel buildLoginTab() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(30, 36, 30, 36));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets    = new Insets(8, 0, 8, 0);
        gc.fill      = GridBagConstraints.HORIZONTAL;
        gc.gridwidth = 2;
        gc.weightx   = 1.0;

        gc.gridy = 0; panel.add(makeLabel("Username"), gc);
        gc.gridy = 1; txtLoginUsername = makeField(); panel.add(txtLoginUsername, gc);
        gc.gridy = 2; panel.add(makeLabel("Password"), gc);
        gc.gridy = 3; txtLoginPassword = makePassField(); panel.add(txtLoginPassword, gc);

        gc.gridy = 4;
        gc.insets = new Insets(22, 0, 8, 0);
        JButton btnLogin = makePrimaryBtn("Login", TEAL_DARK);
        btnLogin.addActionListener(e -> doLogin());
        panel.add(btnLogin, gc);

        txtLoginPassword.addActionListener(e -> doLogin());
        txtLoginUsername.addActionListener(e -> txtLoginPassword.requestFocus());

        return panel;
    }

    private JPanel buildSignupTab() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 36, 20, 36));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets    = new Insets(6, 0, 6, 0);
        gc.fill      = GridBagConstraints.HORIZONTAL;
        gc.gridwidth = 2;
        gc.weightx   = 1.0;

        gc.gridy = 0; panel.add(makeLabel("Full Name"), gc);
        gc.gridy = 1; txtSignupFullName = makeField(); panel.add(txtSignupFullName, gc);
        gc.gridy = 2; panel.add(makeLabel("Username"), gc);
        gc.gridy = 3; txtSignupUsername = makeField(); panel.add(txtSignupUsername, gc);
        gc.gridy = 4; panel.add(makeLabel("Password"), gc);
        gc.gridy = 5; txtSignupPassword = makePassField(); panel.add(txtSignupPassword, gc);
        gc.gridy = 6; panel.add(makeLabel("Confirm Password"), gc);
        gc.gridy = 7; txtSignupConfirm  = makePassField(); panel.add(txtSignupConfirm, gc);

        gc.gridy  = 8;
        gc.insets = new Insets(20, 0, 8, 0);
        JButton btnSignup = makePrimaryBtn("Create Account", new Color(46, 160, 90));
        btnSignup.addActionListener(e -> doSignup());
        panel.add(btnSignup, gc);

        return panel;
    }

    private void doLogin() {
        String username = txtLoginUsername.getText().trim();
        String password = new String(txtLoginPassword.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter username and password.");
            return;
        }

        String hashed = hashPassword(password);
        List<String[]> users = FileManager.loadCSV(USERS_FILE);

        for (String[] user : users) {
            if (user.length >= 2
                    && user[0].trim().equalsIgnoreCase(username)
                    && user[1].trim().equals(hashed)) {
                loginSuccessful = true;
                if (onLoginSuccess != null) onLoginSuccess.run();
                return;
            }
        }

        for (String[] user : users) {
            if (user.length >= 2
                    && user[0].trim().equalsIgnoreCase(username)
                    && user[1].trim().equals(password)) {
                user[1] = hashed;
                FileManager.saveCSV(USERS_FILE, USERS_HEADER, users);
                loginSuccessful = true;
                if (onLoginSuccess != null) onLoginSuccess.run();
                return;
            }
        }

        showError("Invalid username or password.");
    }

    private void doSignup() {
        String fullName = txtSignupFullName.getText().trim();
        String username = txtSignupUsername.getText().trim();
        String password = new String(txtSignupPassword.getPassword()).trim();
        String confirm  = new String(txtSignupConfirm.getPassword()).trim();

        if (fullName.isEmpty() || username.isEmpty() || password.isEmpty()) {
            showError("All fields are required."); return;
        }
        if (!password.equals(confirm)) {
            showError("Passwords do not match."); return;
        }
        if (password.length() < 4) {
            showError("Password must be at least 4 characters."); return;
        }

        List<String[]> users = FileManager.loadCSV(USERS_FILE);
        for (String[] user : users) {
            if (user.length >= 1 && user[0].trim().equalsIgnoreCase(username)) {
                showError("Username already exists. Please choose another."); return;
            }
        }

        users.add(new String[]{username, hashPassword(password), fullName});
        FileManager.saveCSV(USERS_FILE, USERS_HEADER, users);

        JOptionPane.showMessageDialog(this,
            "Account created successfully!\nYou can now log in.",
            "Success", JOptionPane.INFORMATION_MESSAGE);

        txtSignupFullName.setText("");
        txtSignupUsername.setText("");
        txtSignupPassword.setText("");
        txtSignupConfirm.setText("");
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private JLabel makeLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(new Color(55, 55, 75));
        return lbl;
    }

    private JTextField makeField() {
        JTextField f = new JTextField();
        styleField(f);
        return f;
    }

    private JPasswordField makePassField() {
        JPasswordField f = new JPasswordField();
        styleField(f);
        return f;
    }

    private void styleField(JTextField f) {
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        f.setPreferredSize(new Dimension(360, 42));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 210, 220), 1, true),
            BorderFactory.createEmptyBorder(6, 12, 6, 12)));
    }

    private JButton makePrimaryBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 15));
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setPreferredSize(new Dimension(360, 46));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { b.setBackground(bg.darker()); }
            public void mouseExited(java.awt.event.MouseEvent  e) { b.setBackground(bg); }
        });
        return b;
    }
}
