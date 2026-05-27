package ui;

import model.User;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginFrame() {
        setTitle("Messaging App - Login");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Main split panel (1 row, 2 columns)
        JPanel splitPanel = new JPanel(new GridLayout(1, 2));

        // --- LEFT SIDE: LOGIN FORM ---
        JPanel leftPanel = new JPanel(new GridBagLayout());
        leftPanel.setBackground(new Color(245, 245, 247)); // Sidebar background

        // Simple login container
        JPanel loginBox = new JPanel();
        loginBox.setLayout(new BoxLayout(loginBox, BoxLayout.Y_AXIS));
        loginBox.setBackground(Color.WHITE);
        loginBox.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(20, new Color(220, 220, 220)),
                new EmptyBorder(40, 45, 40, 45)));
        loginBox.setPreferredSize(new Dimension(400, 450));

        JLabel title = new JLabel("Login");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        title.setBorder(new EmptyBorder(0, 0, 25, 0));

        usernameField = createField();
        passwordField = createPasswordField();

        JButton loginBtn = createButton("Log In", true);
        loginBtn.addActionListener(e -> login());

        JButton registerBtn = createButton("Create Account", false);
        registerBtn.addActionListener(e -> {
            this.dispose();
            new RegisterFrame().setVisible(true);
        });

        loginBox.add(title);
        addLabeledInput(loginBox, "Username", usernameField);
        addLabeledInput(loginBox, "Password", passwordField);
        loginBox.add(Box.createVerticalStrut(25));
        loginBox.add(loginBtn);
        loginBox.add(Box.createVerticalStrut(10));
        loginBox.add(registerBtn);

        leftPanel.add(loginBox);

        // --- RIGHT SIDE: HERO AREA ---
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(Color.WHITE);
        // Vertical line separator
        rightPanel.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, new Color(225, 225, 230)));

        JLabel logoLabel = new JLabel(new AppIcons.LargeAppLogo(400));
        rightPanel.add(logoLabel);

        splitPanel.add(leftPanel);
        splitPanel.add(rightPanel);

        // Use layered pane to add settings icon on top
        JLayeredPane layeredPane = new JLayeredPane();
        layeredPane.setLayout(null);

        splitPanel.setBounds(0, 0, 2000, 2000); // Large bounds for full screen
        layeredPane.add(splitPanel, JLayeredPane.DEFAULT_LAYER);

        // Settings icon button in top-right corner
        JButton settingsBtn = new JButton(new AppIcons.SettingsIcon(35));
        settingsBtn.setPreferredSize(new Dimension(35, 35));
        settingsBtn.setFocusPainted(false);
        settingsBtn.setBorderPainted(false);
        settingsBtn.setContentAreaFilled(false);
        settingsBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        settingsBtn.setToolTipText("Server Settings");
        settingsBtn.addActionListener(e -> {
            ServerConfigDialog dialog = new ServerConfigDialog(this);
            dialog.positionAboveLoginBox(this);
            dialog.setVisible(true);
        });

        // Position in top-right corner (will be adjusted on resize)
        settingsBtn.setBounds(20, 20, 35, 35);
        layeredPane.add(settingsBtn, JLayeredPane.PALETTE_LAYER);

        // Adjust position on resize
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                splitPanel.setBounds(0, 0, getWidth(), getHeight());
                settingsBtn.setBounds(getWidth() - 55, 20, 35, 35);
            }
        });

        add(layeredPane);
    }

    private void addLabeledInput(JPanel p, String text, Component target) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(Color.GRAY);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(l);
        p.add(Box.createVerticalStrut(5));
        p.add(target);
        p.add(Box.createVerticalStrut(15));
    }

    private JTextField createField() {
        JTextField f = new JTextField();
        f.setMaximumSize(new Dimension(310, 40));
        f.setPreferredSize(new Dimension(310, 40));
        f.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        f.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(35, new Color(215, 215, 220)), // Matches search bar
                new EmptyBorder(0, 15, 0, 15)));
        return f;
    }

    private JPasswordField createPasswordField() {
        JPasswordField f = new JPasswordField();
        f.setMaximumSize(new Dimension(310, 40));
        f.setPreferredSize(new Dimension(310, 40));
        f.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        f.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(35, new Color(215, 215, 220)), // Matches search bar
                new EmptyBorder(0, 15, 0, 15)));
        return f;
    }

    private JButton createButton(String text, boolean fill) {
        JButton b = new JButton(text);
        b.setMaximumSize(new Dimension(310, 40));
        b.setPreferredSize(new Dimension(310, 40));
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);

        if (fill) {
            b.setBackground(new Color(245, 245, 247)); // Match sidebar background
            b.setBorder(new RoundedBorder(35, new Color(215, 215, 220)));
        } else {
            b.setContentAreaFilled(false);
            b.setBorder(null);
            b.setForeground(new Color(0, 122, 255));
        }
        return b;
    }

    private void login() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        new Thread(() -> {
            User user = network.ChatClient.login(username, password);
            SwingUtilities.invokeLater(() -> {
                setCursor(Cursor.getDefaultCursor());
                if (user != null) {
                    new HomeFrame(user).setVisible(true);
                    this.dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid credentials or Server error!");
                }
            });
        }).start();
    }

    // Interior Helper Border
    private static class RoundedBorder extends javax.swing.border.AbstractBorder {
        private final int radius;
        private final Color color;

        public RoundedBorder(int radius, Color color) {
            this.radius = radius;
            this.color = color;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2.dispose();
        }
    }
}
