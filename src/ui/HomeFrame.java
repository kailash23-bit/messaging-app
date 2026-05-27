package ui;

import model.User;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class HomeFrame extends JFrame {

    private User currentUser;
    private Component popupAnchor;
    private network.ChatClient chatClient; // Persistent connection

    // Friends View
    private DefaultListModel<User> listModel;
    private JList<User> userList;
    private JScrollPane userScrollPane;
    private List<User> addedUsers;

    // Groups View
    private DefaultListModel<model.Group> groupListModel;
    private JList<model.Group> groupList;
    private JScrollPane groupScrollPane;
    private List<model.Group> myGroups;
    private boolean isShowingGroups = false;

    // UI Components
    private JPanel rightPanel;
    private JLabel placeholderLabel;
    private JLabel friendsHeader;
    private JPanel leftPanel;

    public HomeFrame(User currentUser) {
        this.currentUser = currentUser;
        this.addedUsers = new ArrayList<>();
        this.myGroups = new ArrayList<>();

        // Initialize persistent connection
        try {
            chatClient = new network.ChatClient(utils.ConfigLoader.getServerIp(), utils.ConfigLoader.getServerPort(),
                    currentUser.getId());
            chatClient.setHomeFrame(this);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to connect to server for real-time updates.",
                    "Connection Error", JOptionPane.ERROR_MESSAGE);
        }

        setTitle("Messaging App - " + capitalizeFirst(currentUser.getUsername()));

        // Window Setup
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(screenSize.width, screenSize.height);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // --- 1. Left Sidebar (User/Group List) ---
        leftPanel = new JPanel(new BorderLayout());
        leftPanel.setPreferredSize(new Dimension(320, 0));
        leftPanel.setBackground(new Color(245, 245, 247));
        // The "Straight Line" separator on the right of the sidebar
        leftPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(220, 220, 220)));

        // Header & Search Container
        JPanel leftHeaderPanel = new JPanel();
        leftHeaderPanel.setLayout(new BoxLayout(leftHeaderPanel, BoxLayout.Y_AXIS));
        leftHeaderPanel.setOpaque(false);

        // Header for Sidebar
        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);
        headerRow.setAlignmentX(Component.CENTER_ALIGNMENT);
        headerRow.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        friendsHeader = new JLabel("Friends");
        friendsHeader.setFont(new Font("Segoe UI", Font.BOLD, 22));

        JButton switchBtn = createIconButton(new AppIcons.SwitchIcon(28), "Switch View");
        switchBtn.addActionListener(e -> toggleSidebarView());

        headerRow.add(friendsHeader, BorderLayout.WEST);
        headerRow.add(switchBtn, BorderLayout.EAST);

        leftHeaderPanel.add(headerRow);

        // Search Bar
        JPanel searchContainer = new JPanel(new BorderLayout());
        searchContainer.setOpaque(false);
        searchContainer.setBorder(BorderFactory.createEmptyBorder(0, 20, 15, 20));
        searchContainer.setAlignmentX(Component.CENTER_ALIGNMENT);
        // Force height, let width be flexible/determined by parent
        searchContainer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));
        searchContainer.setPreferredSize(new Dimension(100, 55));

        JPanel searchBar = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 35, 35);

                g2.setColor(new Color(215, 215, 220));
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 35, 35);
                g2.dispose();
            }
        };
        searchBar.setOpaque(false);
        searchBar.setBackground(Color.WHITE);
        searchBar.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        searchBar.setPreferredSize(new Dimension(10, 40)); // Force internal height, width flexible

        JLabel searchIconLabel = new JLabel(new AppIcons.SearchIcon(18));
        JTextField searchField = new JTextField("Search friends...");
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        searchField.setBorder(null);
        searchField.setForeground(Color.GRAY);

        // Placeholder logic
        searchField.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (searchField.getText().equals("Search friends...")) {
                    searchField.setText("");
                    searchField.setForeground(Color.DARK_GRAY);
                }
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (searchField.getText().isEmpty()) {
                    searchField.setForeground(Color.GRAY);
                    searchField.setText("Search friends...");
                }
            }
        });

        // Search filtering logic
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filter();
            }

            private void filter() {
                String text = searchField.getText();
                String query = text.equals("Search friends...") ? "" : text;
                if (isShowingGroups) {
                    filterGroups(query.equals("Search friends...") ? "" : query);
                } else {
                    filterFriends(query.equals("Search friends...") ? "" : query);
                }
            }

        });

        searchBar.add(searchIconLabel, BorderLayout.WEST);
        searchBar.add(searchField, BorderLayout.CENTER);
        searchContainer.add(searchBar, BorderLayout.CENTER);
        leftHeaderPanel.add(searchContainer);

        leftPanel.add(leftHeaderPanel, BorderLayout.NORTH);

        // User List Setup
        listModel = new DefaultListModel<>();
        userList = new JList<>(listModel);
        userList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        userList.setBackground(new Color(245, 245, 247));
        userList.setBorder(null);

        // Directly open chat when a friend is selected
        userList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting())
                openChat();
        });

        // Group List Setup
        groupListModel = new DefaultListModel<>();
        groupList = new JList<>(groupListModel);
        groupList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        groupList.setBackground(new Color(245, 245, 247));
        groupList.setBorder(null);

        groupList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting())
                openChat();
        });

        // Group Cell Renderer
        groupList.setCellRenderer((list, group, index, isSelected, cellHasFocus) -> {
            JPanel p = new JPanel(new BorderLayout(15, 0));
            p.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
            p.setOpaque(true);
            p.setBackground(new Color(245, 245, 247));

            JPanel avatar = new JPanel(new BorderLayout()) {
                private final Icon groupIcon = new AppIcons.CreateGroupIcon(40);

                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    groupIcon.paintIcon(this, g, 0, 0);
                }
            };
            avatar.setPreferredSize(new Dimension(40, 40));
            avatar.setOpaque(false);

            JLabel name = new JLabel(group.getName());
            name.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            name.setForeground(Color.DARK_GRAY);

            p.add(avatar, BorderLayout.WEST);
            p.add(name, BorderLayout.CENTER);
            return p;
        });

        // Custom List Cell Renderer for Premium Feel
        userList.setCellRenderer((list, user, index, isSelected, cellHasFocus) -> {
            JPanel p = new JPanel(new BorderLayout(15, 0));
            p.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
            p.setOpaque(true);
            p.setBackground(new Color(245, 245, 247));

            JPanel avatar = new JPanel(new BorderLayout()) {
                private final Icon profileIcon = new AppIcons.ProfileButtonIcon(40);

                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    profileIcon.paintIcon(this, g, 0, 0);
                }
            };
            avatar.setPreferredSize(new Dimension(40, 40));
            avatar.setOpaque(false);

            JLabel name = new JLabel(capitalizeFirst(user.getUsername()));
            name.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            name.setForeground(Color.DARK_GRAY);

            p.add(avatar, BorderLayout.WEST);
            p.add(name, BorderLayout.CENTER);
            return p;
        });

        userScrollPane = new JScrollPane(userList);
        userScrollPane.setBorder(null);

        groupScrollPane = new JScrollPane(groupList);
        groupScrollPane.setBorder(null);

        leftPanel.add(userScrollPane, BorderLayout.CENTER);

        add(leftPanel, BorderLayout.WEST);

        // --- 2. Center Panel (Chat Area Placeholder) ---
        rightPanel = new JPanel(new BorderLayout(0, 0));
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setBorder(null);

        placeholderLabel = new JLabel("Select a friend to start chatting", SwingConstants.CENTER);
        placeholderLabel.setFont(new Font("Segoe UI", Font.ITALIC, 24));
        placeholderLabel.setForeground(new Color(100, 180, 255));

        rightPanel.add(placeholderLabel, BorderLayout.CENTER);

        add(rightPanel, BorderLayout.CENTER);

        // --- 3. Footer Panel (Sleeker & Minimalist) ---
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(new Color(250, 250, 250));
        footerPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(230, 230, 230)));
        footerPanel.setPreferredSize(new Dimension(0, 60));

        // Navigation Buttons
        JPanel westFooter = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        westFooter.setOpaque(false);

        JButton profileBtn = createIconButton(new AppIcons.ProfileButtonIcon(40), "Profile");
        profileBtn.addActionListener(e -> openProfilePopup(popupAnchor));

        JButton addFriendBtn = createIconButton(new AppIcons.AddContactIcon(40), "Add Friend");
        addFriendBtn.addActionListener(e -> openAddFriendPopup(popupAnchor));

        JButton notificationBtn = createIconButton(new AppIcons.NotificationIcon(40), "Notifications");
        notificationBtn.addActionListener(e -> openNotificationPopup(popupAnchor));

        westFooter.add(profileBtn);
        westFooter.add(addFriendBtn);

        JButton createGroupBtn = createIconButton(new AppIcons.CreateGroupIcon(40), "Create Group");
        createGroupBtn.addActionListener(e -> openCreateGroupPopup(popupAnchor));
        westFooter.add(createGroupBtn);

        westFooter.add(notificationBtn);

        JPanel eastFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));
        eastFooter.setOpaque(false);

        JButton arrowBtn = createIconButton(new AppIcons.ArrowIcon(40), "Open Menu");
        arrowBtn.addActionListener(e -> openPopupFrame((Component) e.getSource()));
        eastFooter.add(arrowBtn);

        footerPanel.add(westFooter, BorderLayout.WEST);
        footerPanel.add(eastFooter, BorderLayout.EAST);
        add(footerPanel, BorderLayout.SOUTH);

        // Use footer as a consistent anchor so Profile/AddFriend/Notifications
        // popups always open at the same place.
        this.popupAnchor = footerPanel;

        // Initialize friends list
        loadFriends();

        // Start polling for updates (friends logic) every 3 seconds
        Timer timer = new Timer(3000, e -> {
            // Refresh friends list
            if (!isShowingGroups) {
                // We need to keep the selection state if possible
                User selected = userList.getSelectedValue();
                loadFriends();
                if (selected != null && listModel.contains(selected)) {
                    userList.setSelectedValue(selected, true);
                }
            }
        });
        timer.start();

        setVisible(true);
    }

    // Create popup positioned over the left sidebar
    private JDialog createLeftSidebarPopup(String title, int width, int height) {
        JDialog popup = new JDialog(this, title, true);
        popup.setUndecorated(true);
        popup.setBackground(new Color(0, 0, 0, 0)); // Transparent background for proper rounding

        // Calculate exact height
        Insets insets = this.getInsets();
        int availableHeight = this.getHeight() - 60 - insets.top - insets.bottom;
        popup.setSize(width, availableHeight);

        // Position over the left sidebar
        Point frameLocation = this.getLocationOnScreen();
        int x = frameLocation.x; // Start at frame's left edge
        int y = frameLocation.y + insets.top; // Account for title bar

        popup.setLocation(x, y);
        return popup;
    }

    // Create popup positioned relative to invoker (for arrow menu)
    private JDialog createAlignedPopup(Component invoker, String title, int width, int height) {
        JDialog popup = new JDialog(this, title, true);
        popup.setUndecorated(true);
        popup.setBackground(new Color(0, 0, 0, 0)); // Transparent background for proper rounding
        popup.setSize(width, height);

        if (invoker != null && invoker.isShowing()) {
            Point loc = invoker.getLocationOnScreen();
            int screenWidth = Toolkit.getDefaultToolkit().getScreenSize().width;

            // Align right edge of popup with right edge of button
            int x = loc.x + invoker.getWidth() - width;
            if (x < 0)
                x = 0;
            if (x + width > screenWidth)
                x = screenWidth - width;

            // Position above the button
            int y = loc.y - height - 10;
            if (y < 0)
                y = 0;

            popup.setLocation(x, y);
        } else {
            popup.setLocationRelativeTo(this);
        }
        return popup;
    }

    private void openPopupFrame(Component invoker) {
        JDialog popup = createAlignedPopup(invoker, "Menu", 400, 500);

        ModernPopupPanel panel = new ModernPopupPanel(20, 15);
        panel.setBackground(Color.WHITE);

        // Content Area (Top/Center) for main menu items
        JPanel menuItemsPanel = new JPanel(new GridLayout(0, 5, 5, 0));
        menuItemsPanel.setOpaque(false);

        // Passwords & Security Button
        JButton passwordsBtn = createMenuButton(new AppIcons.PasswordSecurityIcon(40), "Passwords and Security");
        passwordsBtn.addActionListener(e -> {
            JLabel msg = new JLabel("Passwords and Security clicked");
            msg.setForeground(new Color(0, 122, 255));
            JOptionPane.showMessageDialog(popup, msg);
        });

        // Blocked People Button
        JButton blockedBtn = createMenuButton(new AppIcons.BlockedPeopleIcon(40), "Blocked People");
        blockedBtn.addActionListener(e -> {
            JLabel msg = new JLabel("Blocked People clicked");
            msg.setForeground(new Color(0, 122, 255));
            JOptionPane.showMessageDialog(popup, msg);
        });

        // Add to top panel
        menuItemsPanel.add(passwordsBtn);
        menuItemsPanel.add(blockedBtn);

        panel.add(menuItemsPanel, BorderLayout.NORTH);

        // Center area placeholder
        JPanel contentPanel = new JPanel();
        contentPanel.setOpaque(false);
        panel.add(contentPanel, BorderLayout.CENTER);

        // Bottom Bar for Back and Exit Buttons
        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setOpaque(false);
        bottomBar.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        // Back Button (Left)
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        leftPanel.setOpaque(false);
        JButton backBtn = createMenuButton(new AppIcons.BackIcon(40), "Back");
        backBtn.addActionListener(e -> popup.dispose());
        leftPanel.add(backBtn);

        // Exit Button (Right)
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rightPanel.setOpaque(false);
        JButton exitBtn = createMenuButton(new AppIcons.ExitIcon(40), "Exit");
        exitBtn.addActionListener(e -> System.exit(0));
        rightPanel.add(exitBtn);

        bottomBar.add(leftPanel, BorderLayout.WEST);
        bottomBar.add(rightPanel, BorderLayout.EAST);
        panel.add(bottomBar, BorderLayout.SOUTH);

        popup.add(panel);
        popup.setVisible(true);
    }

    // Helper to create custom icon buttons for the main UI (with hover)
    private JButton createIconButton(Icon icon, String tooltip) {
        JButton btn = new JButton(icon);
        btn.setToolTipText(tooltip);
        btn.setPreferredSize(new Dimension(40, 40));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Add subtle hover effect
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setContentAreaFilled(true);
                btn.setBackground(new Color(240, 240, 245));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setContentAreaFilled(false);
            }
        });
        return btn;
    }

    // Helper to create simple menu buttons (NO hover background)
    private JButton createMenuButton(Icon icon, String tooltip) {
        JButton btn = new JButton(icon);
        btn.setToolTipText(tooltip);
        btn.setPreferredSize(new Dimension(40, 40));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false); // Always transparent
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void openChat() {
        User target = null;
        boolean isGrp = isShowingGroups;

        if (isGrp) {
            model.Group g = groupList.getSelectedValue();
            if (g != null) {
                target = new User(g.getId(), g.getName(), "", "");
            }
        } else {
            target = userList.getSelectedValue();
        }

        if (target != null) {
            rightPanel.removeAll();
            ChatPanel chatPanel = new ChatPanel(currentUser, target, isGrp, chatClient); // Pass persistent client
            rightPanel.add(chatPanel, BorderLayout.CENTER);
            rightPanel.revalidate();
            rightPanel.repaint();
        }
    }

    private void toggleSidebarView() {
        isShowingGroups = !isShowingGroups;
        leftPanel.remove(isShowingGroups ? userScrollPane : groupScrollPane);
        leftPanel.add(isShowingGroups ? groupScrollPane : userScrollPane, BorderLayout.CENTER);
        friendsHeader.setText(isShowingGroups ? "Groups" : "Friends");

        if (isShowingGroups) {
            loadGroups();
        } else {
            // Optional: Reload friends or just keeping logic
            // loadFriends();
        }

        leftPanel.revalidate();
        leftPanel.repaint();
    }

    private void loadGroups() {
        myGroups = network.ChatClient.getGroupsSafely(currentUser.getId());
        filterGroups("");
    }

    private void filterGroups(String query) {
        groupListModel.clear();
        String lowerQuery = query.toLowerCase().trim();
        for (model.Group g : myGroups) {
            if (g.getName().toLowerCase().contains(lowerQuery)) {
                groupListModel.addElement(g);
            }
        }
    }

    public void addUserToList(User user) {
        for (User u : addedUsers) {
            if (u.getId() == user.getId()) {
                JLabel msg = new JLabel("User already added!");
                msg.setForeground(new Color(0, 122, 255));
                JOptionPane.showMessageDialog(this, msg);
                return;
            }
        }
        addedUsers.add(user);
        listModel.addElement(user);
    }

    private String capitalizeFirst(String name) {
        if (name == null || name.isEmpty())
            return name;
        return name.substring(0, 1).toUpperCase() + name.substring(1).toLowerCase();
    }

    private void openProfilePopup(Component invoker) {
        JDialog popup = createLeftSidebarPopup("Profile", 320, 500);
        ModernPopupPanel panel = new ModernPopupPanel(20, 25);
        panel.setBackground(Color.WHITE);
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setOpaque(false);

        JLabel header = new JLabel("Profile Information");
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        infoPanel.add(header);
        infoPanel.add(Box.createVerticalStrut(30));

        // Create a single rounded box containing both username and email
        JPanel infoBox = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

                // Draw rounded background
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 35, 35);

                // Draw rounded border
                g2.setColor(new Color(215, 215, 220));
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 35, 35);
                g2.dispose();
            }
        };
        infoBox.setLayout(new BoxLayout(infoBox, BoxLayout.Y_AXIS));
        infoBox.setOpaque(false);
        infoBox.setBackground(Color.WHITE);
        infoBox.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        infoBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Username field
        JLabel usernameTitleLbl = new JLabel("Username");
        usernameTitleLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        usernameTitleLbl.setForeground(Color.GRAY);
        usernameTitleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel usernameValueLbl = new JLabel(currentUser.getUsername());
        usernameValueLbl.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        usernameValueLbl.setForeground(Color.DARK_GRAY);
        usernameValueLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Email field
        JLabel emailTitleLbl = new JLabel("Email");
        emailTitleLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        emailTitleLbl.setForeground(Color.GRAY);
        emailTitleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel emailValueLbl = new JLabel(currentUser.getEmail());
        emailValueLbl.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        emailValueLbl.setForeground(Color.DARK_GRAY);
        emailValueLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Add all fields to the info box
        infoBox.add(usernameTitleLbl);
        infoBox.add(Box.createVerticalStrut(5));
        infoBox.add(usernameValueLbl);
        infoBox.add(Box.createVerticalStrut(15));
        infoBox.add(emailTitleLbl);
        infoBox.add(Box.createVerticalStrut(5));
        infoBox.add(emailValueLbl);

        infoPanel.add(infoBox);

        panel.add(infoPanel, BorderLayout.CENTER);
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        bottomBar.setOpaque(false);
        JButton backBtn = createMenuButton(new AppIcons.BackIcon(40), "Back");
        backBtn.addActionListener(e -> popup.dispose());
        bottomBar.add(backBtn);
        panel.add(bottomBar, BorderLayout.SOUTH);

        popup.add(panel);
        popup.setVisible(true);
    }

    private void openAddFriendPopup(Component invoker) {
        JDialog popup = createLeftSidebarPopup("Add Friend", 320, 500);
        ModernPopupPanel panel = new ModernPopupPanel(20, 25);
        panel.setBackground(Color.WHITE);
        JLabel header = new JLabel("Add New Friend");
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        panel.add(header, BorderLayout.NORTH);

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setOpaque(false);

        JLabel lbl = new JLabel("Enter Username:");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(Color.GRAY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField usernameField = new JTextField();
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        usernameField.setPreferredSize(new Dimension(310, 40));
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        usernameField.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(35, new Color(215, 215, 220)),
                new EmptyBorder(0, 15, 0, 15)));

        JButton addBtn = new JButton("Send Request");
        addBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        addBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        addBtn.setPreferredSize(new Dimension(310, 40));
        addBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        addBtn.setFocusPainted(false);
        addBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        addBtn.setBackground(new Color(245, 245, 247));
        addBtn.setBorder(new RoundedBorder(35, new Color(215, 215, 220)));

        addBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            if (username.isEmpty()) {
                JOptionPane.showMessageDialog(popup, "Please enter a username!");
                return;
            }
            User foundUser = network.ChatClient.searchUser(username);
            if (foundUser != null) {
                if (foundUser.getId() == currentUser.getId()) {
                    JOptionPane.showMessageDialog(popup, "You cannot add yourself!");
                } else {
                    boolean sent = network.ChatClient.sendFriendRequest(currentUser.getId(), foundUser.getId());
                    if (sent) {
                        JOptionPane.showMessageDialog(popup, "Friend request sent!");
                        popup.dispose();
                    } else {
                        JOptionPane.showMessageDialog(popup, "Failed to send request.");
                    }
                }
            } else {
                JOptionPane.showMessageDialog(popup, "User not found!");
            }
        });

        formPanel.add(lbl);
        formPanel.add(Box.createVerticalStrut(5));
        formPanel.add(usernameField);
        formPanel.add(Box.createVerticalStrut(15));
        formPanel.add(addBtn);

        JPanel centerContainer = new JPanel(new BorderLayout());
        centerContainer.setOpaque(false);
        centerContainer.add(formPanel, BorderLayout.NORTH);
        panel.add(centerContainer, BorderLayout.CENTER);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        bottomBar.setOpaque(false);
        JButton backBtn = createMenuButton(new AppIcons.BackIcon(40), "Back");
        backBtn.addActionListener(e -> popup.dispose());
        bottomBar.add(backBtn);
        panel.add(bottomBar, BorderLayout.SOUTH);

        popup.add(panel);
        popup.setVisible(true);
    }

    private void openNotificationPopup(Component invoker) {
        JDialog popup = createLeftSidebarPopup("Notifications", 320, 500);
        ModernPopupPanel panel = new ModernPopupPanel(20, 25);
        panel.setBackground(Color.WHITE);

        JLabel header = new JLabel("Notifications");
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        panel.add(header, BorderLayout.NORTH);

        JPanel contentArea = new JPanel();
        contentArea.setLayout(new BoxLayout(contentArea, BoxLayout.Y_AXIS));
        contentArea.setOpaque(false);

        JScrollPane scrollPane = new JScrollPane(contentArea);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setOpaque(false);
        // Aggressively hide scrollbars
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(0, 0));
        scrollPane.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 0));
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Fetch Pending Requests
        java.util.List<User> requests = network.ChatClient.getPendingRequestsSafely(currentUser.getId());

        if (requests.isEmpty()) {
            JLabel noNotifs = new JLabel("No new notifications", SwingConstants.CENTER);
            noNotifs.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            noNotifs.setForeground(Color.GRAY);
            noNotifs.setAlignmentX(Component.CENTER_ALIGNMENT);
            contentArea.add(Box.createVerticalStrut(20));
            contentArea.add(noNotifs);
        } else {
            for (User u : requests) {
                JPanel row = new JPanel(new BorderLayout(10, 0));
                row.setOpaque(false);
                row.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

                JLabel nameLbl = new JLabel(u.getUsername());
                nameLbl.setFont(new Font("Segoe UI", Font.PLAIN, 16));

                JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
                actions.setOpaque(false);

                // Accept Button
                JButton acceptBtn = new JButton("Accept");
                acceptBtn.setIcon(null); // Explicitly remove any icon
                acceptBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
                acceptBtn.setForeground(new Color(50, 50, 55));
                acceptBtn.setBackground(Color.WHITE);
                acceptBtn.setBorder(new RoundedBorder(15, new Color(210, 210, 215)));
                acceptBtn.setFocusPainted(false);
                acceptBtn.setPreferredSize(new Dimension(75, 26));
                acceptBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

                acceptBtn.addActionListener(e -> {
                    boolean success = network.ChatClient.respondToRequest(u.getId(), currentUser.getId(), true);
                    if (success) {
                        JOptionPane.showMessageDialog(popup, "Friend request accepted!");
                        contentArea.remove(row);
                        contentArea.revalidate();
                        contentArea.repaint();
                        loadFriends(); // Refresh friend list
                    } else {
                        JOptionPane.showMessageDialog(popup, "Failed to accept request.");
                    }
                });

                // Reject Button
                JButton declineBtn = new JButton("Reject");
                declineBtn.setIcon(null); // Explicitly remove any icon
                declineBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
                declineBtn.setForeground(new Color(50, 50, 55));
                declineBtn.setBackground(new Color(240, 240, 245));
                declineBtn.setBorder(new RoundedBorder(15, new Color(210, 210, 215)));
                declineBtn.setFocusPainted(false);
                declineBtn.setPreferredSize(new Dimension(70, 26));
                declineBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

                declineBtn.addActionListener(e -> {
                    boolean success = network.ChatClient.respondToRequest(u.getId(), currentUser.getId(), false);
                    if (success) {
                        JOptionPane.showMessageDialog(popup, "Friend request declined.");
                        contentArea.remove(row);
                        contentArea.revalidate();
                        contentArea.repaint();
                    } else {
                        JOptionPane.showMessageDialog(popup, "Failed to decline request.");
                    }
                });

                actions.add(acceptBtn);
                actions.add(declineBtn);

                row.add(nameLbl, BorderLayout.CENTER);
                row.add(actions, BorderLayout.EAST);

                contentArea.add(row);
                contentArea.add(Box.createVerticalStrut(5));

                // Divider
                JSeparator sep = new JSeparator();
                sep.setForeground(new Color(230, 230, 230));
                sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
                contentArea.add(sep);
            }
        }

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        bottomBar.setOpaque(false);
        JButton backBtn = createMenuButton(new AppIcons.BackIcon(40), "Back");
        backBtn.addActionListener(e -> popup.dispose());
        bottomBar.add(backBtn);
        panel.add(bottomBar, BorderLayout.SOUTH);

        popup.add(panel);
        popup.setVisible(true);
    }

    private void openCreateGroupPopup(Component invoker) {
        JDialog popup = createLeftSidebarPopup("Create Group", 320, 500);
        ModernPopupPanel panel = new ModernPopupPanel(20, 25);
        panel.setBackground(Color.WHITE);

        JLabel header = new JLabel("Create Group");
        header.setFont(new Font("Segoe UI", Font.BOLD, 22));
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        panel.add(header, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);
        panel.add(contentPanel, BorderLayout.CENTER);

        // Group Name Input
        JLabel nameLbl = new JLabel("Group Name");
        nameLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        nameLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(nameLbl);
        contentPanel.add(Box.createVerticalStrut(5));

        JTextField nameField = new JTextField();
        nameField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        nameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        nameField.setPreferredSize(new Dimension(300, 40));
        nameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        nameField.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(35, new Color(215, 215, 220)),
                new EmptyBorder(0, 15, 0, 15)));
        contentPanel.add(nameField);

        contentPanel.add(Box.createVerticalStrut(20));

        // Friend Selection List
        JLabel membersLbl = new JLabel("Select Members");
        membersLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        membersLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(membersLbl);
        contentPanel.add(Box.createVerticalStrut(5));

        JPanel membersListPanel = new JPanel();
        membersListPanel.setLayout(new BoxLayout(membersListPanel, BoxLayout.Y_AXIS));
        membersListPanel.setOpaque(false);

        JScrollPane scrollPane = new JScrollPane(membersListPanel);
        scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 235))); // Subtle border
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setOpaque(false);
        scrollPane.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200)); // Limit height
        contentPanel.add(scrollPane);

        // Fetch Friends
        java.util.List<User> friends = network.ChatClient.getFriendsSafely(currentUser.getId());
        java.util.Map<Integer, JCheckBox> checkBoxMap = new java.util.HashMap<>();

        if (friends.isEmpty()) {
            JLabel noFriends = new JLabel("No friends to add.", SwingConstants.CENTER);
            noFriends.setFont(new Font("Segoe UI", Font.ITALIC, 13));
            noFriends.setForeground(Color.GRAY);
            membersListPanel.add(Box.createVerticalStrut(10));
            membersListPanel.add(noFriends);
        } else {
            for (User friend : friends) {
                JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
                row.setOpaque(false);
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
                row.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

                JCheckBox checkBox = new JCheckBox();
                checkBox.setOpaque(false);
                checkBoxMap.put(friend.getId(), checkBox);

                JLabel name = new JLabel(friend.getUsername());
                name.setFont(new Font("Segoe UI", Font.PLAIN, 14));

                row.add(checkBox);
                row.add(name);
                membersListPanel.add(row);
            }
        }

        contentPanel.add(Box.createVerticalStrut(20));

        JButton createBtn = new JButton("Create Group");
        createBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        createBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        createBtn.setPreferredSize(new Dimension(310, 40));
        createBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        createBtn.setFocusPainted(false);
        createBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        createBtn.setBackground(new Color(245, 245, 247));
        createBtn.setBorder(new RoundedBorder(35, new Color(215, 215, 220)));

        createBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(popup, "Please enter a group name!");
                return;
            }

            // Collect selected IDs
            java.util.List<Integer> selectedIds = new java.util.ArrayList<>();
            for (java.util.Map.Entry<Integer, JCheckBox> entry : checkBoxMap.entrySet()) {
                if (entry.getValue().isSelected()) {
                    selectedIds.add(entry.getKey());
                }
            }

            // Server call with member list
            boolean success = network.ChatClient.createGroup(name, currentUser.getId(), selectedIds);

            if (success) {
                JOptionPane.showMessageDialog(popup, "Group created successfully!");
                popup.dispose();
                if (!isShowingGroups) {
                    toggleSidebarView();
                } else {
                    loadGroups();
                }
            } else {
                JOptionPane.showMessageDialog(popup, "Failed to create group. Server might be offline.");
            }
        });

        contentPanel.add(createBtn);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        bottomBar.setOpaque(false);
        JButton backBtn = createMenuButton(new AppIcons.BackIcon(40), "Back");
        backBtn.addActionListener(e -> popup.dispose());
        bottomBar.add(backBtn);
        panel.add(bottomBar, BorderLayout.SOUTH);

        popup.add(panel);
        popup.setVisible(true);
    }

    private void loadFriends() {
        addedUsers = network.ChatClient.getFriendsSafely(currentUser.getId());
        filterFriends("");
    }

    private void filterFriends(String query) {
        listModel.clear();
        String lowerQuery = query.toLowerCase().trim();
        for (User u : addedUsers) {
            if (u.getUsername().toLowerCase().contains(lowerQuery)) {
                listModel.addElement(u);
            }
        }
    }

    public void refreshFriendList() {
        loadFriends();
    }

    private static class ModernPopupPanel extends JPanel {
        private final int radius;

        public ModernPopupPanel(int radius, int padding) {
            super(new BorderLayout());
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

    public void handleServerEvent(String message) {
        SwingUtilities.invokeLater(() -> {
            if (message.startsWith("FRIEND_REQUEST_ACCEPTED")) {
                loadFriends();
                // Optional: Show a small toast/notification
            } else if (message.startsWith("NEW_FRIEND_REQUEST")) {
                // Determine if we need to update notification icon
                // For now, no specific UI change requested other than "list update"
                // but checking pending requests wouldn't hurt if we had a persistent count.
            }
        });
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
