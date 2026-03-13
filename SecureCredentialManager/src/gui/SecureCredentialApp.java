package gui;

import service.AuthenticationManager;
import service.CredentialManager;
import service.PasswordGenerator;
import db.DatabaseConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class SecureCredentialApp extends JFrame {

    private int loggedInUserId = -1;
    private String loggedInUsername = "";

    private CardLayout cardLayout;
    private JPanel mainPanel;

    public SecureCredentialApp() {
        setTitle("🔐 Secure Credential Manager");
        setSize(1600, 900);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(new Color(245, 245, 250));

        mainPanel.add(loginPanel(), "login");
        mainPanel.add(registerPanel(), "register");
        mainPanel.add(dashboardPanel(), "dashboard");

        add(mainPanel);
        cardLayout.show(mainPanel, "login");
    }

    // =================== LOGIN PANEL ===================
    private JPanel loginPanel() {
        GradientPanel panel = new GradientPanel(new Color(100, 45, 85), new Color(100, 140, 210));
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("🔐 Secure Login", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.WHITE);

        JTextField usernameField = createPlaceholderField("Username");
        JPasswordField passwordField = createPlaceholderPassword("Password");

        RoundedButton loginBtn = new RoundedButton("Login", new Color(0, 180, 80));
        RoundedButton registerBtn = new RoundedButton("Register", new Color(70, 130, 180));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(title, gbc);

        gbc.gridy++;
        gbc.gridwidth = 2;
        panel.add(usernameField, gbc);

        gbc.gridy++;
        panel.add(passwordField, gbc);

        gbc.gridy++;
        gbc.gridwidth = 1;
        panel.add(loginBtn, gbc);

        gbc.gridx = 1;
        panel.add(registerBtn, gbc);

        // Actions
        loginBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();
            if (username.isEmpty() || password.isEmpty()) {
                shakeWindow();
                JOptionPane.showMessageDialog(this, "⚠ Please fill all fields!");
                return;
            }
            int userId = AuthenticationManager.loginUser(username, password);
            if (userId != -1) {
                loggedInUserId = userId;
                loggedInUsername = username;
                fadeTransition("dashboard");
            } else {
                shakeWindow();
                JOptionPane.showMessageDialog(this, "❌ Invalid credentials!");
            }
        });

        registerBtn.addActionListener(e -> fadeTransition("register"));
        return panel;
    }

    // =================== REGISTER PANEL ===================
    private JPanel registerPanel() {
        GradientPanel panel = new GradientPanel(new Color(50, 60, 110), new Color(100, 150, 220));
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("📝 Register Account", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(Color.WHITE);

        JTextField usernameField = createPlaceholderField("Username");
        JPasswordField passwordField = createPlaceholderPassword("Password");
        JTextField emailField = createPlaceholderField("Email");

        RoundedButton registerBtn = new RoundedButton("Register", new Color(0, 180, 80));
        RoundedButton backBtn = new RoundedButton("Back to Login", new Color(200, 60, 60));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(title, gbc);

        gbc.gridy++;
        panel.add(usernameField, gbc);

        gbc.gridy++;
        panel.add(passwordField, gbc);

        gbc.gridy++;
        panel.add(emailField, gbc);

        gbc.gridy++;
        gbc.gridwidth = 1;
        panel.add(registerBtn, gbc);

        gbc.gridx = 1;
        panel.add(backBtn, gbc);

        // Actions
        registerBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();
            String email = emailField.getText().trim();
            if (username.isEmpty() || password.isEmpty() || email.isEmpty()) {
                shakeWindow();
                JOptionPane.showMessageDialog(this, "⚠ Please fill all fields!");
                return;
            }
            if (AuthenticationManager.registerUser(username, password, email)) {
                JOptionPane.showMessageDialog(this, "✅ Registered successfully!");
                fadeTransition("login");
            } else {
                JOptionPane.showMessageDialog(this, "❌ Registration failed!");
            }
        });

        backBtn.addActionListener(e -> fadeTransition("login"));
        return panel;
    }

    // =================== DASHBOARD PANEL ===================
    private JPanel dashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(245, 245, 250));

        JLabel header = new JLabel("", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 22));
        header.setBorder(new EmptyBorder(20, 0, 10, 0));
        header.setText("Welcome, " + loggedInUsername);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabs.setBackground(new Color(245, 245, 250));
        tabs.addTab("➕ Add Credential", addCredentialTab());
        tabs.addTab("📜 View Credentials", viewCredentialTab());
        tabs.addTab("⚙️ Profile", profileTab());

        panel.add(header, BorderLayout.NORTH);
        panel.add(tabs, BorderLayout.CENTER);
        return panel;
    }

    // =================== ADD CREDENTIAL TAB ===================
    private JPanel addCredentialTab() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(245, 245, 250));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField siteField = createPlaceholderField("Site Name");
        JTextField userField = createPlaceholderField("Username");
        JTextField passField = createPlaceholderField("Password");
        JTextArea notesArea = new JTextArea(5, 20);
        notesArea.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
        RoundedButton genBtn = new RoundedButton("Generate Password", new Color(100, 80, 200));
        RoundedButton saveBtn = new RoundedButton("Save Credential", new Color(0, 180, 80));

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Site Name:"), gbc);
        gbc.gridx = 1;
        panel.add(siteField, gbc);

        gbc.gridx = 0; gbc.gridy++;
        panel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        panel.add(userField, gbc);

        gbc.gridx = 0; gbc.gridy++;
        panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        panel.add(passField, gbc);

        gbc.gridx = 1; gbc.gridy++;
        panel.add(genBtn, gbc);

        gbc.gridx = 0; gbc.gridy++;
        panel.add(new JLabel("Notes:"), gbc);
        gbc.gridx = 1;
        panel.add(new JScrollPane(notesArea), gbc);

        gbc.gridx = 1; gbc.gridy++;
        panel.add(saveBtn, gbc);

        genBtn.addActionListener(e -> {
            String genPwd = PasswordGenerator.generatePassword(12);
            passField.setText(genPwd);
            JOptionPane.showMessageDialog(this, "🔑 Generated password: " + genPwd);
        });

        saveBtn.addActionListener(e -> {
            if (CredentialManager.addCredential(
                    loggedInUserId,
                    siteField.getText(),
                    userField.getText(),
                    passField.getText(),
                    notesArea.getText()
            )) {
                JOptionPane.showMessageDialog(this, "✅ Credential saved!");
                siteField.setText("");
                userField.setText("");
                passField.setText("");
                notesArea.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "❌ Failed to save!");
            }
        });

        return panel;
    }

    // =================== VIEW CREDENTIAL TAB ===================
    private JPanel viewCredentialTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(245, 245, 250));

        String[] columns = {"Site", "Username", "Password", "Notes"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.setShowGrid(false);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setSelectionBackground(new Color(100, 180, 250));

        // Center align columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < columns.length; i++) table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);

        JScrollPane scrollPane = new JScrollPane(table);
        RoundedButton refreshBtn = new RoundedButton("🔄 Refresh", new Color(70, 130, 180));

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(refreshBtn, BorderLayout.SOUTH);

        refreshBtn.addActionListener(e -> {
            model.setRowCount(0);
            try (Connection conn = DatabaseConnection.getConnection()) {
                PreparedStatement stmt = conn.prepareStatement("SELECT * FROM credentials WHERE user_id=?");
                stmt.setInt(1, loggedInUserId);
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    String decrypted = service.EncryptionService.decrypt(rs.getString("password_encrypted"));
                    model.addRow(new Object[]{
                            rs.getString("site_name"),
                            rs.getString("username"),
                            decrypted,
                            rs.getString("notes")
                    });
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        return panel;
    }

    // =================== PROFILE TAB ===================
    private JPanel profileTab() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(245, 245, 250));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);

        JLabel label = new JLabel("👤 Logged in as: " + loggedInUsername);
        label.setFont(new Font("Segoe UI", Font.BOLD, 20));

        RoundedButton logoutBtn = new RoundedButton("🚪 Logout", new Color(200, 60, 60));
        logoutBtn.addActionListener(e -> {
            loggedInUserId = -1;
            loggedInUsername = "";
            fadeTransition("login");
        });

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(label, gbc);
        gbc.gridy = 1;
        panel.add(logoutBtn, gbc);

        return panel;
    }

    // =================== ANIMATION & EFFECTS ===================
    private void fadeTransition(String nextCard) {
        cardLayout.show(mainPanel, nextCard);
    }

    private void shakeWindow() {
        Point p = getLocation();
        new Thread(() -> {
            int shake = 8;
            for (int i = 0; i < 6; i++) {
                setLocation(p.x + (i % 2 == 0 ? shake : -shake), p.y);
                try { Thread.sleep(40); } catch (InterruptedException ignored) {}
            }
            setLocation(p);
        }).start();
    }

    // =================== FIELD & BUTTON HELPERS ===================
    private JTextField createPlaceholderField(String placeholder) {
        JTextField field = new JTextField(15);
        field.setForeground(Color.GRAY);
        field.setText(placeholder);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) { if (field.getText().equals(placeholder)) { field.setText(""); field.setForeground(Color.BLACK); } }
            public void focusLost(FocusEvent e) { if (field.getText().isEmpty()) { field.setForeground(Color.GRAY); field.setText(placeholder); } }
        });
        return field;
    }

    private JPasswordField createPlaceholderPassword(String placeholder) {
        JPasswordField field = new JPasswordField(15);
        field.setEchoChar((char) 0);
        field.setText(placeholder);
        field.setForeground(Color.GRAY);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (new String(field.getPassword()).equals(placeholder)) { field.setText(""); field.setEchoChar('•'); field.setForeground(Color.BLACK); }
            }
            public void focusLost(FocusEvent e) {
                if (new String(field.getPassword()).isEmpty()) { field.setText(placeholder); field.setEchoChar((char) 0); field.setForeground(Color.GRAY); }
            }
        });
        return field;
    }

    private static class RoundedButton extends JButton {
        public RoundedButton(String text, Color color) {
            super(text);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setBackground(color);
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setBorder(new LineBorder(new Color(0,0,0,0),0,true));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(140, 35));

            // Hover effect
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) { setBackground(color.brighter()); }
                @Override
                public void mouseExited(MouseEvent e) { setBackground(color); }
            });
        }
    }

    static class GradientPanel extends JPanel {
        private final Color color1, color2;
        public GradientPanel(Color c1, Color c2) { this.color1 = c1; this.color2 = c2; }
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setPaint(new GradientPaint(0, 0, color1, 0, getHeight(), color2));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
        }
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel"); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new SecureCredentialApp().setVisible(true));
    }
}
