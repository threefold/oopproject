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
import com.marketplace.exception.InvalidInputException;
import com.marketplace.model.User;

// VIEW: the login + registration window.
// Opened from LaunchFrame with a mode: "login" shows only the login
// fields, "register" shows the full registration form.
public class LoginFrame extends JFrame implements ActionListener {

    private JTextField emailField;
    private JPasswordField passwordField;
    private JTextField nameField;          // used on the Register side
    private JComboBox<String> roleCombo;   // "buyer" or "seller"
    private JButton loginButton;
    private JButton registerButton;
    private JButton backButton;            // back to the launcher screen

    private AuthController authController;
    private String mode;                   // "login" or "register"

    // Open in login or register mode (called from LaunchFrame)
    public LoginFrame(String mode) {
        this.mode = mode;
        buildWindow();
    }

    // Kept for backwards compatibility: default is the login mode
    public LoginFrame() {
        this.mode = "login";
        buildWindow();
    }

    private void buildWindow() {
        this.authController = new AuthController();

        boolean registerMode = mode.equals("register");

        setTitle("Pre-Loved Marketplace - " + (registerMode ? "Register" : "Login"));
        setSize(420, registerMode ? 300 : 220);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // center on screen

        // ---------- TOP: app title ----------
        JLabel titleLabel = new JLabel(
                registerMode ? "Create a New Account" : "Welcome Back", JLabel.CENTER);
        add(titleLabel, BorderLayout.NORTH);

        // ---------- CENTER: form (fields depend on the mode) ----------
        int rows = registerMode ? 4 : 2;
        JPanel formPanel = new JPanel(new GridLayout(rows, 2, 5, 5));

        if (registerMode) {
            formPanel.add(new JLabel("Name:"));
            nameField = new JTextField();
            formPanel.add(nameField);
        }

        formPanel.add(new JLabel("Email:"));
        emailField = new JTextField();
        formPanel.add(emailField);

        formPanel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        formPanel.add(passwordField);

        if (registerMode) {
            formPanel.add(new JLabel("Role:"));
            String[] roles = { "buyer", "seller" };
            roleCombo = new JComboBox<String>(roles);
            formPanel.add(roleCombo);
        }

        add(formPanel, BorderLayout.CENTER);

        // ---------- BOTTOM: buttons (FlowLayout) ----------
        JPanel buttonPanel = new JPanel(new FlowLayout());
        if (registerMode) {
            registerButton = new JButton("Register");
            registerButton.addActionListener(this);
            buttonPanel.add(registerButton);
        } else {
            loginButton = new JButton("Login");
            loginButton.addActionListener(this);
            buttonPanel.add(loginButton);
        }
        backButton = new JButton("Back");
        backButton.addActionListener(this);
        buttonPanel.add(backButton);
        add(buttonPanel, BorderLayout.SOUTH);

        // Enter in any field triggers the primary action (login or register)
        getRootPane().setDefaultButton(registerMode ? registerButton : loginButton);
    }

    // Button actions: works for ALL buttons (standard ActionListener pattern)
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == loginButton) {
            doLogin();
        } else if (e.getSource() == registerButton) {
            doRegister();
        } else if (e.getSource() == backButton) {
            // Back to the launcher (choose login or register again)
            new LaunchFrame().setVisible(true);
            dispose();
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
            // (the controller also rejects duplicate emails)
            authController.register(name, email, password, role);

            JOptionPane.showMessageDialog(this,
                    "Registration successful! Please login.",
                    "Register Success", JOptionPane.INFORMATION_MESSAGE);

            // Switch to the login screen with the email pre-filled
            new LoginFrame("login").setVisible(true);
            dispose();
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
