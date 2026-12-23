package com.marketplace.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import com.marketplace.controller.AuthController;
import com.marketplace.controller.TransactionController;
import com.marketplace.exception.InvalidInputException;
import com.marketplace.model.User;

// VIEW: the login + registration window.
// This is the first screen; after login it opens MarketplaceFrame.
public class LoginFrame extends JFrame implements ActionListener {

    private JTextField emailField;
    private JPasswordField passwordField;
    private JTextField nameField;          // used on the Register side
    private JComboBox<String> roleCombo;   // "buyer" or "seller"
    private JButton loginButton;
    private JButton registerButton;

    private AuthController authController;

    public LoginFrame() {
        this.authController = new AuthController();

        setTitle("Pre-Loved Marketplace - Login");
        setSize(420, 260);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // center on screen

        // ---------- TOP: app title ----------
        JLabel titleLabel = new JLabel("Pre-Loved Marketplace", JLabel.CENTER);
        add(titleLabel, BorderLayout.NORTH);

        // ---------- CENTER: login + register form (GridLayout rows) ----------
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        formPanel.add(new JLabel("Name (register):"));
        nameField = new JTextField();
        formPanel.add(nameField);

        formPanel.add(new JLabel("Email:"));
        emailField = new JTextField();
        formPanel.add(emailField);

        formPanel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        formPanel.add(passwordField);

        formPanel.add(new JLabel("Role (register):"));
        String[] roles = { "buyer", "seller" };
        roleCombo = new JComboBox<String>(roles);
        formPanel.add(roleCombo);

        add(formPanel, BorderLayout.CENTER);

        // ---------- BOTTOM: buttons (FlowLayout) ----------
        JPanel buttonPanel = new JPanel(new FlowLayout());
        loginButton = new JButton("Login");
        registerButton = new JButton("Register");
        loginButton.addActionListener(this);
        registerButton.addActionListener(this);
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    // Button actions: works for BOTH buttons (standard ActionListener pattern)
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == loginButton) {
            doLogin();
        } else if (e.getSource() == registerButton) {
            doRegister();
        }
    }

    // LOGIN button: check email + password, then open the marketplace
    private void doLogin() {
        try {
            String email = emailField.getText();
            String password = new String(passwordField.getPassword());

            // Ask the controller to verify the login
            User user = authController.login(email, password);

            JOptionPane.showMessageDialog(this,
                    "Welcome, " + user.getName() + "! " + user.displaySummary(),
                    "Login Success", JOptionPane.INFORMATION_MESSAGE);

            // Open the main marketplace window and close this one
            new MarketplaceFrame(user).setVisible(true);
            dispose();
        } catch (InvalidInputException ex) {
            // Custom exception caught cleanly with a pop-up
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Login Failed", JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException ex) {
            // Database connection problems land here
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // REGISTER button: create a new account from the form
    private void doRegister() {
        try {
            String name = nameField.getText();
            String email = emailField.getText();
            String password = new String(passwordField.getPassword());
            String role = (String) roleCombo.getSelectedItem();

            // Ask the controller to validate and save the new user
            authController.register(name, email, password, role);

            JOptionPane.showMessageDialog(this,
                    "Registration successful! You can login now.",
                    "Register Success", JOptionPane.INFORMATION_MESSAGE);

            nameField.setText("");
            emailField.setText("");
            passwordField.setText("");
        } catch (InvalidInputException ex) {
            // Custom exception caught cleanly with a pop-up
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Register Failed", JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException ex) {
            // Database connection problems land here
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
