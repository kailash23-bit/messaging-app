package ui;

import utils.ConfigLoader;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.*;
import java.net.Socket;
import java.util.Properties;

public class ServerConfigDialog extends JDialog {
    private JTextField ipField;
    private JTextField portField;

    public ServerConfigDialog(JFrame parent) {
        super(parent, "Server Configuration", true);
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));

        // Create main panel with rounded corners
        ModernPanel panel = new ModernPanel(20, 30);
        panel.setBackground(Color.WHITE);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        // Title
        JLabel title = new JLabel("Server Configuration");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        title.setBorder(new EmptyBorder(0, 0, 20, 0));

        // Server IP
        JLabel ipLabel = new JLabel("Server IP:");
        ipLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        ipLabel.setForeground(Color.GRAY);
        ipLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        ipField = createField();
        ipField.setText(ConfigLoader.getServerIp());

        // Port
        JLabel portLabel = new JLabel("Port:");
        portLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        portLabel.setForeground(Color.GRAY);
        portLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        portField = createField();
        portField.setText(String.valueOf(ConfigLoader.getServerPort()));

        // Test Connection Button
        JButton testBtn = createButton("Test Connection", false);
        testBtn.addActionListener(e -> testConnection());

        // Button panel (Save and Cancel)
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JButton saveBtn = createButton("Save", true);
        saveBtn.addActionListener(e -> saveConfiguration());

        JButton cancelBtn = createButton("Cancel", false);
        cancelBtn.addActionListener(e -> dispose());

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);

        // Add all components
        panel.add(title);
        panel.add(ipLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(ipField);
        panel.add(Box.createVerticalStrut(15));
        panel.add(portLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(portField);
        panel.add(Box.createVerticalStrut(20));
        panel.add(testBtn);
        panel.add(Box.createVerticalStrut(20));
        panel.add(buttonPanel);

        add(panel);
        setSize(400, 350);

        // Don't use setLocationRelativeTo - we'll position manually above login box
        // The login box is centered on the left half of the screen
        // We'll position the dialog just above it
    }

    // Call this method to position dialog above login box
    public void positionAboveLoginBox(JFrame parent) {
        // Position dialog centered on RIGHT panel (where logo is)
        Point parentLocation = parent.getLocationOnScreen();
        int parentWidth = parent.getWidth();
        int parentHeight = parent.getHeight();

        // Get window insets
        Insets insets = parent.getInsets();

        // Right panel starts at half width (GridLayout 1,2)
        int rightPanelStartX = parentWidth / 2;
        int rightPanelWidth = parentWidth / 2;

        // Center dialog horizontally in right panel
        int dialogX = parentLocation.x + rightPanelStartX + (rightPanelWidth - getWidth()) / 2;

        // Center dialog vertically in window
        int contentHeight = parentHeight - insets.top - insets.bottom;
        int dialogY = parentLocation.y + insets.top + (contentHeight - getHeight()) / 2;

        setLocation(dialogX, dialogY);
    }

    private JTextField createField() {
        JTextField f = new JTextField();
        f.setMaximumSize(new Dimension(340, 40));
        f.setPreferredSize(new Dimension(340, 40));
        f.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        f.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(35, new Color(215, 215, 220)),
                new EmptyBorder(0, 15, 0, 15)));
        return f;
    }

    private JButton createButton(String text, boolean fill) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);

        if (fill) {
            b.setPreferredSize(new Dimension(120, 35));
            b.setBackground(new Color(245, 245, 247));
            b.setBorder(new RoundedBorder(35, new Color(215, 215, 220)));
        } else {
            b.setPreferredSize(new Dimension(140, 35));
            b.setMaximumSize(new Dimension(340, 40));
            b.setAlignmentX(Component.LEFT_ALIGNMENT);
            b.setBackground(new Color(245, 245, 247));
            b.setBorder(new RoundedBorder(35, new Color(215, 215, 220)));
        }
        return b;
    }

    private void testConnection() {
        String ip = ipField.getText().trim();
        String portStr = portField.getText().trim();

        if (ip.isEmpty() || portStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both IP and Port!");
            return;
        }

        try {
            int port = Integer.parseInt(portStr);

            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

            new Thread(() -> {
                boolean connected = false;
                try (Socket socket = new Socket()) {
                    socket.connect(new java.net.InetSocketAddress(ip, port), 3000);
                    connected = true;
                } catch (Exception ex) {
                    // Connection failed
                }

                final boolean success = connected;
                SwingUtilities.invokeLater(() -> {
                    setCursor(Cursor.getDefaultCursor());
                    if (success) {
                        JLabel msg = new JLabel("✓ Connection successful!");
                        msg.setForeground(new Color(0, 180, 0));
                        JOptionPane.showMessageDialog(this, msg);
                    } else {
                        JLabel msg = new JLabel("✗ Connection failed!");
                        msg.setForeground(Color.RED);
                        JOptionPane.showMessageDialog(this, msg);
                    }
                });
            }).start();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Port must be a number!");
        }
    }

    private void saveConfiguration() {
        String ip = ipField.getText().trim();
        String portStr = portField.getText().trim();

        if (ip.isEmpty() || portStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both IP and Port!");
            return;
        }

        try {
            int port = Integer.parseInt(portStr);

            // Save to config.properties
            Properties props = new Properties();
            props.setProperty("server.ip", ip);
            props.setProperty("server.port", String.valueOf(port));

            try (FileOutputStream out = new FileOutputStream("config.properties")) {
                props.store(out, "Server Configuration");
                ConfigLoader.reload(); // Reload configuration immediately
                JLabel msg = new JLabel("Configuration saved successfully!");
                msg.setForeground(new Color(0, 122, 255));
                JOptionPane.showMessageDialog(this, msg);
                dispose();
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error saving configuration: " + ex.getMessage());
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Port must be a number!");
        }
    }

    // Modern panel with rounded corners
    private static class ModernPanel extends JPanel {
        private final int radius;

        public ModernPanel(int radius, int padding) {
            this.radius = radius;
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(padding, padding, padding, padding));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.setColor(new Color(215, 215, 220));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Rounded border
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
