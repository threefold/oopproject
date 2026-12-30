package com.marketplace.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

// VIEW: the launcher window (the very first screen).
// The user picks whether they want to LOGIN or REGISTER,
// then the matching LoginFrame mode opens.
public class LaunchFrame extends JFrame implements ActionListener {

    private JButton loginButton;
    private JButton registerButton;

    public LaunchFrame() {
        setTitle("Pre-Loved Marketplace");
        setSize(380, 220);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // center on screen

        // ---------- TOP: app title ----------
        JLabel titleLabel = new JLabel("Pre-Loved Marketplace", JLabel.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        add(titleLabel, BorderLayout.NORTH);

        JLabel subtitleLabel = new JLabel("Buy and sell pre-loved items with reward points", JLabel.CENTER);
        add(subtitleLabel, BorderLayout.CENTER);

        // ---------- BOTTOM: pick Login or Register ----------
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        loginButton = new JButton("Login");
        registerButton = new JButton("Register");
        loginButton.addActionListener(this);
        registerButton.addActionListener(this);
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);

        JPanel bottomPanel = new JPanel(new FlowLayout());
        bottomPanel.add(buttonPanel);
        add(bottomPanel, BorderLayout.SOUTH);

        // Enter acts like clicking the Login button
        getRootPane().setDefaultButton(loginButton);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == loginButton) {
            new LoginFrame("login").setVisible(true);
            dispose();
        } else if (e.getSource() == registerButton) {
            new LoginFrame("register").setVisible(true);
            dispose();
        }
    }
}
