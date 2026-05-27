package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class RegisterFrame extends JFrame {
    private JTextField usernameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;

    public RegisterFrame() {
        setTitle("Messaging App - Create Account");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // Main split panel
        JPanel splitPanel = new JPanel(new GridLayout(1, 2));

        // --- LEFT SIDE: FORM ---
        JPanel leftPanel = new JPanel(new GridBagLayout());
        leftPanel.setBackground(new Color(245, 245, 247)); // Sidebar background

        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBackground(Color.WHITE);
        box.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(20, new Color(220, 220, 220)),
                new EmptyBorder(40, 45, 40, 45)));
        box.setPreferredSize(new Dimension(420, 620));

        JLabel title = new JLabel("Create Account");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        title.setBorder(new EmptyBorder(0, 0, 25, 0));

        usernameField = createField();
        emailField = createField();
        passwordField = createPasswordField();
        confirmPasswordField = createPasswordField();

        JButton regBtn = createButton("Register", true);
        regBtn.addActionListener(e -> register());

        JButton loginBtn = createButton("Already have an account? Login", false);
        loginBtn.addActionListener(e -> {
            this.dispose();
            new LoginFrame().setVisible(true);
        });

        box.add(title);
        addLabeledField(box, "Username", usernameField);
        addLabeledField(box, "Email", emailField);
        addLabeledField(box, "Password", passwordField);
        addLabeledField(box, "Confirm Password", confirmPasswordField);

        box.add(Box.createVerticalStrut(20));
        box.add(regBtn);
        box.add(Box.createVerticalStrut(10));
        box.add(loginBtn);

        leftPanel.add(box);

        // --- RIGHT SIDE: HERO ---
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, new Color(225, 225, 230)));

        JLabel logoLabel = new JLabel(new AppIcons.LargeAppLogo(400));
        rightPanel.add(logoLabel);

        splitPanel.add(leftPanel);
        splitPanel.add(rightPanel);
        add(splitPanel);
    }

    private void addLabeledField(JPanel p, String text, Component target) {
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
        f.setMaximumSize(new Dimension(340, 40));
        f.setPreferredSize(new Dimension(340, 40));
        f.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        f.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(35, new Color(215, 215, 220)), // Matches search bar
                new EmptyBorder(0, 15, 0, 15)));
        return f;
    }

    private JPasswordField createPasswordField() {
        JPasswordField f = new JPasswordField();
        f.setMaximumSize(new Dimension(340, 40));
        f.setPreferredSize(new Dimension(340, 40));
        f.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        f.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(35, new Color(215, 215, 220)), // Matches search bar
                new EmptyBorder(0, 15, 0, 15)));
        return f;
    }

    private JButton createButton(String text, boolean fill) {
        JButton b = new JButton(text);
        b.setMaximumSize(new Dimension(340, 40));
        b.setPreferredSize(new Dimension(340, 40));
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

    private void register() {
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required!");
            return;
        }

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match!");
            return;
        }

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        new Thread(() -> {
            boolean success = network.ChatClient.register(username, email, password);
            SwingUtilities.invokeLater(() -> {
                setCursor(Cursor.getDefaultCursor());
                if (success) {
                    JOptionPane.showMessageDialog(this, "Registration successful!");
                    this.dispose();
                    new LoginFrame().setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(this, "Username or Email already exists!");
                }
            });
        }).start();
    }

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
