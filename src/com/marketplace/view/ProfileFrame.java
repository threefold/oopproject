package com.marketplace.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import com.marketplace.controller.TransactionController;
import com.marketplace.controller.AuthController;
import com.marketplace.exception.InvalidInputException;
import com.marketplace.model.RewardLog;
import com.marketplace.model.Transaction;
import com.marketplace.model.User;
import java.util.ArrayList;
import javax.swing.WindowConstants;

// VIEW: the profile window with two tabs:
// Tab 1 "My Profile" = update info + deactivate account,
// Tab 2 "History" = reward logs + past transactions.
// The MarketplaceFrame passes itself in so that after deactivating
// the account it can close the marketplace and return to the login.
public class ProfileFrame extends JFrame implements ActionListener {

    private User loginUser;
    private MarketplaceFrame ownerFrame;   // closed after deactivation

    private AuthController authController;
    private TransactionController transactionController;

    // ---------- Profile tab ----------
    private JLabel infoLabel;      // shows displaySummary() from the interface
    private JTextField nameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton saveButton;
    private JButton deactivateButton;
    private JButton topUpButton;        // buyers only: add points to the balance
    private JTextField topUpField;      // how much money (RM) to top up
    private JButton topUpBalanceButton; // buyers only: add money to the balance
    private JTextField topUpBalanceField; // how much money (RM) to add

    // ---------- History tab ----------
    private JTable rewardLogTable;
    private DefaultTableModel rewardLogTableModel;
    private JTable transactionTable;
    private DefaultTableModel transactionTableModel;

    public ProfileFrame(User user, MarketplaceFrame ownerFrame) {
        this.loginUser = user;
        this.ownerFrame = ownerFrame;
        this.authController = new AuthController();
        this.transactionController = new TransactionController();

        setTitle("My Profile - " + user.getName());
        setSize(700, 480);
        // Never EXIT on close here: only the login/marketplace window owns the app
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("My Profile", buildProfilePanel());
        tabbedPane.addTab("History", buildHistoryPanel());
        add(tabbedPane, BorderLayout.CENTER);

        refreshHistoryTables();
    }

    // Builds the "My Profile" tab: summary + edit form + buttons
    private JPanel buildProfilePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        // ---------- top: current info via the Rewardable interface ----------
        // displaySummary() comes from the User class implementing Rewardable
        infoLabel = new JLabel(loginUser.displaySummary(), JLabel.CENTER);
        panel.add(infoLabel, BorderLayout.NORTH);

        // ---------- center: edit form ----------
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        formPanel.add(new JLabel("Name:"));
        nameField = new JTextField(loginUser.getName());
        formPanel.add(nameField);

        formPanel.add(new JLabel("Email:"));
        emailField = new JTextField(loginUser.getEmail());
        formPanel.add(emailField);

        formPanel.add(new JLabel("New Password:"));
        passwordField = new JPasswordField(loginUser.getPassword());
        formPanel.add(passwordField);
        panel.add(formPanel, BorderLayout.CENTER);

        // ---------- bottom: action buttons ----------
        JPanel buttonPanel = new JPanel(new FlowLayout());
        saveButton = new JButton("Save Changes");
        deactivateButton = new JButton("Deactivate Account (Soft Delete)");
        saveButton.addActionListener(this);
        deactivateButton.addActionListener(this);
        buttonPanel.add(saveButton);
        buttonPanel.add(deactivateButton);

        // ---------- top-up rows: buyers only (sellers do not use points/balance) ----------
        if (loginUser.getRole().equals("buyer")) {
            JPanel topUpPanel = new JPanel(new FlowLayout());
            topUpPanel.add(new JLabel("Top up points (RM1 = 1 point): RM"));
            topUpField = new JTextField(8);
            topUpPanel.add(topUpField);
            topUpButton = new JButton("Top Up Points");
            topUpButton.addActionListener(this);
            topUpPanel.add(topUpButton);

            JPanel balancePanel = new JPanel(new FlowLayout());
            balancePanel.add(new JLabel("Top up balance (any amount > RM1): RM"));
            topUpBalanceField = new JTextField(8);
            balancePanel.add(topUpBalanceField);
            topUpBalanceButton = new JButton("Top Up Balance");
            topUpBalanceButton.addActionListener(this);
            balancePanel.add(topUpBalanceButton);

            // Three south panels stacked: buttons, points top-up, balance top-up
            JPanel southPanel = new JPanel(new GridLayout(3, 1));
            southPanel.add(buttonPanel);
            southPanel.add(topUpPanel);
            southPanel.add(balancePanel);
            panel.add(southPanel, BorderLayout.SOUTH);
        } else {
            panel.add(buttonPanel, BorderLayout.SOUTH);
        }

        return panel;
    }

    // Builds the "History" tab: reward log table + transaction table
    private JPanel buildHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        // Reward logs table (1 user -> many reward logs)
        JPanel logPanel = new JPanel(new BorderLayout(5, 5));
        logPanel.add(new JLabel("Points History (reward_logs):"), BorderLayout.NORTH);
        String[] logColumns = { "Log ID", "Tx ID", "Change", "Reason", "Date" };
        rewardLogTableModel = new DefaultTableModel(logColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        rewardLogTable = new JTable(rewardLogTableModel);
        logPanel.add(new JScrollPane(rewardLogTable), BorderLayout.CENTER);
        panel.add(logPanel, BorderLayout.NORTH);

        // Past transactions table
        JPanel txPanel = new JPanel(new BorderLayout(5, 5));
        txPanel.add(new JLabel("My Purchases (transactions):"), BorderLayout.NORTH);
        String[] txColumns = { "Tx ID", "Item", "Original (RM)", "Points Redeemed",
                "Discount (RM)", "Final (RM)", "Points Earned", "Date" };
        transactionTableModel = new DefaultTableModel(txColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        transactionTable = new JTable(transactionTableModel);
        txPanel.add(new JScrollPane(transactionTable), BorderLayout.CENTER);
        panel.add(txPanel, BorderLayout.CENTER);

        return panel;
    }

    // Button actions
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == saveButton) {
            doSaveProfile();
        } else if (e.getSource() == deactivateButton) {
            doDeactivate();
        } else if (e.getSource() == topUpButton) {
            doTopUp();
        } else if (e.getSource() == topUpBalanceButton) {
            doTopUpBalance();
        }
    }

    // TOP UP button: add points to the buyer's balance (RM1 = 1 point)
    private void doTopUp() {
        try {
            int newBalance = transactionController.topUpPoints(loginUser, topUpField.getText());

            loginUser.setPointsBalance(newBalance);
            infoLabel.setText(loginUser.displaySummary());
            topUpField.setText("");

            JOptionPane.showMessageDialog(this,
                    "Top-up successful! Your new balance is " + newBalance + " points.",
                    "Top Up Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (InvalidInputException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Invalid Input", JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // TOP UP BALANCE button: add money to the buyer's balance (any amount > RM1)
    private void doTopUpBalance() {
        try {
            double newBalance = transactionController.topUpBalance(loginUser,
                    topUpBalanceField.getText());

            infoLabel.setText(loginUser.displaySummary());
            topUpBalanceField.setText("");

            JOptionPane.showMessageDialog(this,
                    "Top-up successful! Your new balance is RM"
                    + String.format("%.2f", newBalance) + ".",
                    "Top Up Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (InvalidInputException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Invalid Input", JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // SAVE button: update name / email / password in the users table
    private void doSaveProfile() {
        try {
            String name = nameField.getText();
            String email = emailField.getText();
            String password = new String(passwordField.getPassword());

            // Controller validates and does the UPDATE
            User updated = authController.updateProfile(loginUser, name, email, password);

            if (updated != null) {
                loginUser = updated;
                infoLabel.setText(loginUser.displaySummary());
                JOptionPane.showMessageDialog(this, "Profile updated successfully!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Profile update failed.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (InvalidInputException ex) {
            // Custom exception caught cleanly with a pop-up
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Invalid Input", JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // DEACTIVATE button: soft delete (is_deleted = 1), then back to login
    private void doDeactivate() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Deactivate your account? Your data stays in the database but you cannot login anymore.",
                "Confirm Deactivation", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        // Controller does: UPDATE users SET is_deleted = 1
        boolean success = authController.softDeleteUser(loginUser.getUserId());
        if (success) {
            JOptionPane.showMessageDialog(this,
                    "Account deactivated (is_deleted = 1). Goodbye!",
                    "Deactivated", JOptionPane.INFORMATION_MESSAGE);
            dispose(); // close this profile window
            // Close the marketplace window and go back to the login screen
            if (ownerFrame != null) {
                ownerFrame.dispose();
            }
            new LoginFrame().setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Deactivation failed.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Fills both history tables with the user's data
    private void refreshHistoryTables() {
        // ---------- reward logs ----------
        rewardLogTableModel.setRowCount(0);
        ArrayList<RewardLog> logs = transactionController.getRewardLogs(loginUser.getUserId());
        for (int i = 0; i < logs.size(); i++) {
            RewardLog log = logs.get(i);
            Object[] row = { log.getLogId(), log.getTxId(), log.getChangeAmount(),
                    log.getReason(), log.getCreatedAt() };
            rewardLogTableModel.addRow(row);
        }

        // ---------- transactions ----------
        transactionTableModel.setRowCount(0);
        ArrayList<Transaction> transactions =
                transactionController.getMyTransactions(loginUser.getUserId());
        for (int i = 0; i < transactions.size(); i++) {
            Transaction tx = transactions.get(i);
            Object[] row = { tx.getTxId(), tx.getTxTitle(),
                    String.format("%.2f", tx.getOriginalPrice()), tx.getPointsRedeemed(),
                    String.format("%.2f", tx.getDiscountAmount()),
                    String.format("%.2f", tx.getFinalPrice()),
                    tx.getPointsEarned(), tx.getTxDate() };
            transactionTableModel.addRow(row);
        }
    }
}
