package ui;

import model.User;
import network.ChatClient;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;

public class ChatPanel extends JPanel {
    private JPanel messagesContainer;
    private JScrollPane scrollPane;
    private JTextField inputField;
    private JButton sendButton;

    private User currentUser;
    private User chatPartner; // Acts as Group if isGroup is true
    private boolean isGroup;
    private ChatClient client;

    public ChatPanel(User currentUser, User chatPartner, boolean isGroup, ChatClient client) {
        this.currentUser = currentUser;
        this.chatPartner = chatPartner;
        this.isGroup = isGroup;
        this.client = client;

        // Register this panel as the active chat listener
        if (this.client != null) {
            this.client.setChatPanel(this);
        }

        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(null);

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(250, 250, 250));
        headerPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 230, 230)));
        headerPanel.setPreferredSize(new Dimension(0, 60));

        JLabel partnerLabel = new JLabel(capitalizeFirst(chatPartner.getUsername()));
        partnerLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        partnerLabel.setBorder(new EmptyBorder(0, 20, 0, 0));
        headerPanel.add(partnerLabel, BorderLayout.WEST);

        add(headerPanel, BorderLayout.NORTH);

        // Chat Area Placeholder (Container for Bubbles)
        messagesContainer = new JPanel();
        messagesContainer.setLayout(new BoxLayout(messagesContainer, BoxLayout.Y_AXIS));
        messagesContainer.setBackground(Color.WHITE);
        messagesContainer.setBorder(new EmptyBorder(10, 15, 10, 15)); // Horizontal padding to align with input field

        scrollPane = new JScrollPane(messagesContainer);
        scrollPane.setBorder(null);
        scrollPane.setViewportBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(6, 0));
        add(scrollPane, BorderLayout.CENTER);

        // Input Panel
        JPanel inputPanel = new JPanel(new BorderLayout(10, 0));
        inputPanel.setBackground(Color.WHITE);
        inputPanel.setBorder(new EmptyBorder(10, 15, 10, 15)); // Added horizontal padding to separate from edges

        inputField = new JTextField("Enter your message here...");
        inputField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        inputField.setForeground(Color.GRAY);
        inputField.setPreferredSize(new Dimension(0, 35)); // Smaller height
        inputField.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(20, new Color(175, 180, 185)), // Soft elegant gray border
                new EmptyBorder(0, 15, 0, 15))); // Padding inside the rounded input field

        inputField.addFocusListener(new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
                if (inputField.getText().equals("Enter your message here...")) {
                    inputField.setText("");
                    inputField.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (inputField.getText().isEmpty()) {
                    inputField.setForeground(Color.GRAY);
                    inputField.setText("Enter your message here...");
                }
            }
        });

        sendButton = new JButton("Send");
        sendButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        sendButton.setPreferredSize(new Dimension(75, 35)); // Smaller button
        sendButton.setBackground(new Color(245, 245, 247));
        sendButton.setForeground(Color.DARK_GRAY);
        sendButton.setFocusPainted(false);
        sendButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Custom UI for button rounded corners (manual approach)
        sendButton.setBorder(new RoundedBorder(20, new Color(175, 180, 185))); // Soft elegant gray border

        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);
        add(inputPanel, BorderLayout.SOUTH);

        // No new ChatClient creation here anymore!

        loadChatHistory();

        sendButton.addActionListener(e -> sendMessage());
        inputField.addActionListener(e -> sendMessage());
    }

    private void loadChatHistory() {
        if (client != null) {
            if (isGroup) {
                client.requestGroupChatHistory(currentUser.getId(), chatPartner.getId());
            } else {
                client.requestChatHistory(currentUser.getId(), chatPartner.getId());
            }
        }
    }

    private void sendMessage() {
        String text = inputField.getText().trim();
        if (!text.isEmpty() && !text.equals("Enter your message here...")) {
            if (client != null) {
                if (isGroup) {
                    client.sendGroupMessage(currentUser.getId(), chatPartner.getId(), text);
                } else {
                    client.sendMessage(currentUser.getId(), chatPartner.getId(), text);
                }
                addMessageBubble(text, true, currentUser.getUsername());
            } else {
                JOptionPane.showMessageDialog(this, "Not connected to chat server!");
            }
            inputField.setText("");
        }
    }

    private void addMessageBubble(String text, boolean isSelf, String senderName) {
        JPanel wrapper = new JPanel(new FlowLayout(isSelf ? FlowLayout.RIGHT : FlowLayout.LEFT));
        wrapper.setOpaque(false);
        wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1000));

        JPanel mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setOpaque(false);

        // Prepend sender name label for group messages from others (outside the bubble)
        if (!isSelf && isGroup && senderName != null) {
            JLabel nameLabel = new JLabel(senderName + ": ");
            nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
            nameLabel.setForeground(new Color(80, 80, 85));
            wrapper.add(nameLabel);
        }

        JPanel bubble = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.dispose();
            }
        };

        bubble.setOpaque(false);
        bubble.setBackground(Color.WHITE);
        bubble.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(20, new Color(215, 215, 220)),
                new EmptyBorder(10, 15, 10, 15)));

        JTextArea textArea = new JTextArea(text);
        textArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        textArea.setForeground(isSelf ? new Color(0, 122, 255) : new Color(60, 60, 65));
        textArea.setEditable(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setBackground(new Color(0, 0, 0, 0));
        textArea.setOpaque(false);

        int maxWidth = 250;
        textArea.setSize(new Dimension(maxWidth, 1000));
        Dimension preferredSize = textArea.getPreferredSize();
        if (preferredSize.width > maxWidth) {
            textArea.setPreferredSize(new Dimension(maxWidth, (int) preferredSize.getHeight()));
        }

        bubble.add(textArea, BorderLayout.CENTER);
        mainContent.add(bubble);
        wrapper.add(mainContent);
        messagesContainer.add(wrapper);
        messagesContainer.add(Box.createVerticalStrut(10));

        messagesContainer.revalidate();
        messagesContainer.repaint();

        // Scroll to bottom
        SwingUtilities.invokeLater(() -> {
            JScrollBar vertical = scrollPane.getVerticalScrollBar();
            vertical.setValue(vertical.getMaximum());
        });
    }

    public void receiveMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            if (message.equals("MESSAGE_SENT") || message.equals("MESSAGE_FAILED"))
                return;

            if (message.startsWith("NEW_MESSAGE ")) {
                String[] parts = message.split(" ", 3);
                if (parts.length >= 3) {
                    try {
                        int senderId = Integer.parseInt(parts[1]);
                        String content = stripTimestamp(parts[2]);
                        if (senderId == chatPartner.getId()) {
                            addMessageBubble(content, false, chatPartner.getUsername());
                        }
                    } catch (NumberFormatException e) {
                        e.printStackTrace();
                    }
                }
            } else if (message.startsWith("NEW_GROUP_MESSAGE ")) {
                String[] parts = message.split(" ", 4);
                if (parts.length >= 4) {
                    try {
                        int senderId = Integer.parseInt(parts[1]);
                        int groupId = Integer.parseInt(parts[2]);
                        String rawContent = parts[3];
                        String content = stripTimestamp(rawContent);

                        // If this message belongs to the current open group chat
                        if (isGroup && groupId == chatPartner.getId()) {
                            if (senderId != currentUser.getId()) {
                                String senderName = network.ChatClient.userCache.getOrDefault(senderId,
                                        "User " + senderId);
                                addMessageBubble(content, false, senderName);
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            } else if (message.startsWith("MSG_HIST ")) {
                String[] parts = message.split(" ", 5);
                if (parts.length >= 5) {
                    try {
                        int senderId = Integer.parseInt(parts[2]);
                        String rawContent = parts[4];
                        String content = parseHistoryContent(rawContent);

                        String senderName = isGroup
                                ? network.ChatClient.userCache.getOrDefault(senderId, "User " + senderId)
                                : chatPartner.getUsername();

                        addMessageBubble(content, senderId == currentUser.getId(), senderName);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        });
    }

    private String stripTimestamp(String text) {
        if (text == null)
            return "";
        // Removes YYYY-MM-DD HH:mm:ss.S at the end of the string
        return text.replaceAll("\\s\\d{4}-\\d{2}-\\d{2}\\s\\d{2}:\\d{2}:\\d{2}\\.\\d+$", "").trim();
    }

    private String parseHistoryContent(String rawContent) {
        if (rawContent == null)
            return "";
        // History might start with time if split incorrectly: "HH:mm:ss.S content"
        String[] parts = rawContent.split(" ", 2);
        if (parts.length == 2 && parts[0].matches("\\d{2}:\\d{2}:\\d{2}\\.\\d+")) {
            return parts[1];
        }
        return stripTimestamp(rawContent);
    }

    private String capitalizeFirst(String name) {
        if (name == null || name.isEmpty())
            return name;
        return name.substring(0, 1).toUpperCase() + name.substring(1).toLowerCase();
    }

    // Helper Border Class (Copy of RoundedBorder from HomeFrame)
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

    private static class ModernScrollBarUI extends javax.swing.plaf.basic.BasicScrollBarUI {
        @Override
        protected JButton createDecreaseButton(int orientation) {
            return createZeroButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return createZeroButton();
        }

        private JButton createZeroButton() {
            JButton button = new JButton();
            button.setPreferredSize(new Dimension(0, 0));
            button.setMinimumSize(new Dimension(0, 0));
            button.setMaximumSize(new Dimension(0, 0));
            return button;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
            // Do not paint track
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(120, 120, 120, 180)); // Even darker and more opaque
            int x = thumbBounds.x + 2;
            int y = thumbBounds.y;
            int w = thumbBounds.width - 4;
            int h = thumbBounds.height;
            g2.fillRoundRect(x, y, w, h, 10, 10);
            g2.dispose();
        }
    }
}