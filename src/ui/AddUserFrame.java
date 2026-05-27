package ui;

import model.User;

import javax.swing.*;
import java.awt.*;

public class AddUserFrame extends JFrame {

    private JTextField usernameField;
    HomeFrame homeFrame;
    User currentUser;

    public AddUserFrame(User currentUser, HomeFrame homeFrame) {
        this.currentUser = currentUser;
        this.homeFrame = homeFrame;

        setTitle("Add User");
        setSize(300, 150);
        setLayout(new GridLayout(3, 1, 10, 10));
        setLocationRelativeTo(null);

        add(new JLabel("Enter username:", SwingConstants.CENTER));
        usernameField = new JTextField();
        add(usernameField);

        JButton addButton = new JButton("Add");
        add(addButton);

        addButton.addActionListener(e -> {
            String username = usernameField.getText().trim();
            if (username.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a username!");
                return;
            }

            User foundUser = network.ChatClient.searchUser(username);
            if (foundUser != null) {
                if (foundUser.getId() == currentUser.getId()) {
                    JOptionPane.showMessageDialog(this, "You cannot add yourself!");
                } else {
                    boolean sent = network.ChatClient.sendFriendRequest(currentUser.getId(), foundUser.getId());
                    if (sent) {
                        JOptionPane.showMessageDialog(this, "Friend request sent to " + foundUser.getUsername() + "!");
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to send friend request. Maybe already sent?");
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "User not found!");
            }
        });
    }
}
