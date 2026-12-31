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
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import com.marketplace.controller.TransactionController;
import com.marketplace.exception.InsufficientBalanceException;
import com.marketplace.exception.InsufficientPointsException;
import com.marketplace.exception.InvalidInputException;
import com.marketplace.model.MarketplaceItem;
import com.marketplace.model.Transaction;
import com.marketplace.model.User;

// VIEW: the checkout window. Shows the price breakdown, lets the buyer
// type how many points to redeem, recalculates LIVE while typing,
// and confirms the purchase. Also exports the PDF receipt.
public class CheckoutFrame extends JFrame implements ActionListener {

    private User buyer;
    private MarketplaceItem item;    // PARENT type reference (polymorphism)

    private JLabel originalPriceLabel;
    private JLabel balanceLabel;     // shows the buyer's current points
    private JLabel walletLabel;      // shows the buyer's money balance (RM)
    private JTextField pointsField;  // how many points to redeem
    private JLabel discountLabel;    // live-updated discount
    private JLabel finalPriceLabel;  // live-updated final price
    private JLabel earnLabel;        // live-updated points to be earned
    private JButton confirmButton;
    private JButton topUpButton;     // add money to the balance before paying
    private JButton exportButton;    // PDF receipt (enabled after purchase)
    private Transaction lastTransaction; // saved purchase for the receipt

    // Panels kept as fields so the success view can swap/remove them
    private JPanel centerPanel;
    private JPanel buttonPanel;

    private TransactionController transactionController;

    public CheckoutFrame(User buyer, MarketplaceItem item) {
        this.buyer = buyer;
        this.item = item;
        this.transactionController = new TransactionController();
        this.lastTransaction = null;

        setTitle("Checkout - " + item.getTitle());
        setSize(420, 340);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // ---------- TOP: item info ----------
        JPanel infoPanel = new JPanel(new GridLayout(5, 1, 5, 5));
        infoPanel.add(new JLabel("Item: " + item.getTitle() + " (" + item.getCategory()
                + ", " + item.getItemCondition() + ")"));
        originalPriceLabel = new JLabel("Original Price: RM"
                + String.format("%.2f", item.getPrice()));
        infoPanel.add(originalPriceLabel);
        balanceLabel = new JLabel("Your Points Balance: " + buyer.getPointsBalance());
        infoPanel.add(balanceLabel);
        walletLabel = new JLabel("Your Money Balance: RM"
                + String.format("%.2f", buyer.getBalance()));
        infoPanel.add(walletLabel);
        infoPanel.add(new JLabel("(This item gives " + item.calculateRewardPoints()
                + " reward points)"));
        add(infoPanel, BorderLayout.NORTH);

        // ---------- CENTER: redeem input + live calculation ----------
        centerPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        centerPanel.add(new JLabel("Points to redeem:"));
        pointsField = new JTextField("0");
        pointsField.addActionListener(this); // Enter confirms the purchase
        pointsField.getDocument().addDocumentListener(new DocumentListener() {
            // Recalculate on every keystroke so the labels update live
            public void insertUpdate(DocumentEvent e) { updateLiveCalculation(); }
            public void removeUpdate(DocumentEvent e) { updateLiveCalculation(); }
            public void changedUpdate(DocumentEvent e) { updateLiveCalculation(); }
        });
        centerPanel.add(pointsField);

        discountLabel = new JLabel("Discount: RM0.00");
        centerPanel.add(discountLabel);

        finalPriceLabel = new JLabel("Final Price: RM"
                + String.format("%.2f", item.getPrice()));
        centerPanel.add(finalPriceLabel);

        earnLabel = new JLabel("Points you will earn: "
                + item.calculateRewardPoints());
        centerPanel.add(earnLabel);

        centerPanel.add(new JLabel("")); // empty spacer cell
        centerPanel.add(new JLabel("")); // empty spacer cell
        add(centerPanel, BorderLayout.CENTER);

        // ---------- BOTTOM: buttons ----------
        buttonPanel = new JPanel(new FlowLayout());
        confirmButton = new JButton("Confirm Purchase");
        topUpButton = new JButton("Top Up Balance");
        exportButton = new JButton("Export PDF Receipt");
        exportButton.setEnabled(false); // can only export AFTER a purchase
        confirmButton.addActionListener(this);
        topUpButton.addActionListener(this);
        exportButton.addActionListener(this);
        buttonPanel.add(confirmButton);
        buttonPanel.add(topUpButton);
        buttonPanel.add(exportButton);
        add(buttonPanel, BorderLayout.SOUTH);

        // Enter in the points field acts like clicking Confirm Purchase
        getRootPane().setDefaultButton(confirmButton);
    }

    // Button + Enter-key actions
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == confirmButton || e.getSource() == pointsField) {
            doConfirmPurchase();
        } else if (e.getSource() == topUpButton) {
            doTopUpBalance();
        } else if (e.getSource() == exportButton) {
            doExportReceipt();
        }
    }

    // LIVE CALCULATION: runs every time the points text changes or Enter is pressed.
    // Calls the same formula in TransactionController so the preview always
    // matches what confirmPurchase() will actually charge.
    private void updateLiveCalculation() {
        try {
            int pointsRedeemed = Integer.parseInt(pointsField.getText().trim());

            // Controller returns { discountAmount, finalPrice }
            double[] result = transactionController.previewCheckout(item.getPrice(), pointsRedeemed);

            discountLabel.setText("Discount: RM" + String.format("%.2f", result[0]));
            finalPriceLabel.setText("Final Price: RM" + String.format("%.2f", result[1]));
        } catch (NumberFormatException ex) {
            // Empty or half-typed input: treat as 0 points, no discount
            discountLabel.setText("Discount: RM0.00");
            finalPriceLabel.setText("Final Price: RM"
                    + String.format("%.2f", item.getPrice()));
        } catch (InvalidInputException ex) {
            discountLabel.setText("Discount: -");
            finalPriceLabel.setText("Final Price: -");
        }
    }

    // TOP UP BALANCE button: add money (RM) to the balance before paying.
    // Any amount more than RM1.00 is accepted.
    private void doTopUpBalance() {
        String amountText = JOptionPane.showInputDialog(this,
                "Enter the top-up amount in RM (must be more than RM1.00):",
                "Top Up Balance", JOptionPane.QUESTION_MESSAGE);
        if (amountText == null || amountText.trim().equals("")) {
            return; // user cancelled or typed nothing
        }

        try {
            double newBalance = transactionController.topUpBalance(buyer, amountText);
            walletLabel.setText("Your Money Balance: RM"
                    + String.format("%.2f", newBalance));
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

    // CONFIRM PURCHASE button: runs the full purchase flow
    private void doConfirmPurchase() {
        int pointsRedeemed = 0;
        try {
            pointsRedeemed = Integer.parseInt(pointsField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Points to redeem must be a whole number, for example 50.",
                    "Invalid Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // Controller: validates, calculates, saves transaction, updates points + balance
            Transaction transaction = transactionController.confirmPurchase(buyer, item, pointsRedeemed);
            lastTransaction = transaction;

            // Show the interface method displaySummary() in the success pop-up
            JOptionPane.showMessageDialog(this,
                    "Purchase successful!\n" + transaction.displaySummary(),
                    "Success", JOptionPane.INFORMATION_MESSAGE);

            // Refresh BOTH balances after the payment (points and money)
            balanceLabel.setText("Your Points Balance: " + buyer.getPointsBalance());
            walletLabel.setText("Your Money Balance: RM"
                    + String.format("%.2f", buyer.getBalance()));

            // Swap the window to the success view: mini receipt + export only
            showPurchaseSuccessView();

            earnLabel.setText("Points you will earn: " + transaction.getPointsEarned()
                    + " (earned!)");
        } catch (InsufficientPointsException ex) {
            // Custom exception caught cleanly with a pop-up
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Not Enough Points", JOptionPane.WARNING_MESSAGE);
        } catch (InsufficientBalanceException ex) {
            // Custom exception caught cleanly with a pop-up
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Not Enough Balance", JOptionPane.WARNING_MESSAGE);
        } catch (InvalidInputException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Invalid Input", JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // SUCCESS VIEW: after buying, replace the redeem form with a small
    // on-screen receipt and keep only the Export PDF Receipt button.
    private void showPurchaseSuccessView() {
        // ---------- mini receipt (from the saved Transaction values) ----------
        JPanel receiptPanel = new JPanel(new GridLayout(5, 1, 5, 5));
        receiptPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(
                "PURCHASE SUCCESSFUL"));
        receiptPanel.add(new JLabel("Original Price : RM"
                + String.format("%.2f", lastTransaction.getOriginalPrice())));
        receiptPanel.add(new JLabel("Points Redeemed: "
                + lastTransaction.getPointsRedeemed()));
        receiptPanel.add(new JLabel("Discount       : RM"
                + String.format("%.2f", lastTransaction.getDiscountAmount())));
        JLabel finalPriceLine = new JLabel("Final Price    : RM"
                + String.format("%.2f", lastTransaction.getFinalPrice()));
        finalPriceLine.setFont(finalPriceLine.getFont().deriveFont(java.awt.Font.BOLD));
        receiptPanel.add(finalPriceLine);
        JLabel earnedLine = new JLabel("Points Earned  : "
                + lastTransaction.getPointsEarned());
        earnedLine.setFont(earnedLine.getFont().deriveFont(java.awt.Font.BOLD));
        receiptPanel.add(earnedLine);

        // Wrap the receipt so it stays a neat box at the top, not stretched
        JPanel receiptBox = new JPanel(new BorderLayout());
        receiptBox.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 15, 10, 15));
        receiptBox.add(receiptPanel, BorderLayout.NORTH);

        // Hint telling the buyer where the official receipt comes from
        JLabel hintLabel = new JLabel("You can export the official receipt here \u2193",
                JLabel.CENTER);
        receiptBox.add(hintLabel, BorderLayout.SOUTH);

        // ---------- swap the center panel for the receipt ----------
        remove(centerPanel);
        add(receiptBox, BorderLayout.CENTER);

        // ---------- keep only the Export button at the bottom (centered) ----------
        buttonPanel.remove(confirmButton);
        buttonPanel.remove(topUpButton);

        exportButton.setEnabled(true); // receipt can be exported now

        // Apply the new layout
        revalidate();
        repaint();
    }

    // EXPORT PDF button: writes receipt_<tx_id>.pdf using OpenPDF
    private void doExportReceipt() {
        if (lastTransaction == null) {
            JOptionPane.showMessageDialog(this, "Please confirm the purchase first.",
                    "No Purchase Yet", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String fileName = transactionController.exportReceipt(lastTransaction, buyer.getName());

        if (fileName != null) {
            JOptionPane.showMessageDialog(this,
                    "Receipt saved as " + fileName + " (in the project folder).",
                    "PDF Exported", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Could not create the PDF file.",
                    "Export Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}
