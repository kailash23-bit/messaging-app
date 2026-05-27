package ui;

import model.User;

import javax.swing.*;
import java.awt.*;

public class ProfileFrame extends JFrame {
    private User user;

    public ProfileFrame(User loggedInUser) {
        this.user = loggedInUser;

        setTitle("User Profile");
        setSize(300, 200);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(4, 1, 5, 5));

        // panel.add(new JLabel("User ID: " + user.getId()));
        JLabel usernameLbl = new JLabel("Username: " + user.getUsername());
        usernameLbl.setForeground(new Color(0, 122, 255));
        panel.add(usernameLbl);

        JLabel emailLbl = new JLabel("Email: " + user.getEmail());
        emailLbl.setForeground(new Color(0, 122, 255));
        panel.add(emailLbl);

        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> this.dispose());
        panel.add(closeBtn);

        add(panel);
    }
}
