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
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import com.marketplace.controller.AuthController;
import com.marketplace.controller.ItemController;
import com.marketplace.controller.TransactionController;
import com.marketplace.exception.InvalidInputException;
import com.marketplace.model.MarketplaceItem;
import com.marketplace.model.User;
import java.util.ArrayList;

// VIEW: the main marketplace window with two tabs:
// Tab 1 "Marketplace" = search + buy, Tab 2 "My Listings" = add/update/delete.
public class MarketplaceFrame extends JFrame implements ActionListener {

    private User loginUser;   // the logged-in user (kept up to date)

    // ---------- controllers ----------
    private ItemController itemController;
    private TransactionController transactionController;
    private AuthController authController;

    // ---------- Marketplace tab components ----------
    private JTextField searchField;
    private JComboBox<String> categoryCombo;
    private JButton searchButton;
    private JButton buyButton;
    private JButton profileButton;
    private JTable marketTable;
    private DefaultTableModel marketTableModel;
    private JLabel welcomeLabel;  // shows points + balance, refreshed after payments

    // ---------- My Listings tab components ----------
    private JTable myListingsTable;
    private DefaultTableModel myListingsTableModel;
    private ArrayList<MarketplaceItem> myListingsItems; // keeps raw base reward_points for editing
    private JTextField titleField;
    private JComboBox<String> categoryFormCombo;
    private JComboBox<String> conditionCombo;
    private JTextField priceField;
    private JTextField rewardPointsField;  // seller sets how many points the item gives
    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;   // soft delete
    private JButton clearButton;
    private JButton logoutButton;   // back to the login window

    public MarketplaceFrame(User user) {
        this.loginUser = user;
        this.itemController = new ItemController();
        this.transactionController = new TransactionController();
        this.authController = new AuthController();
        this.myListingsItems = new ArrayList<MarketplaceItem>();

        setTitle("Pre-Loved Marketplace - Welcome " + user.getName());
        setSize(800, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // ---------- TOP: welcome bar ----------
        JPanel topPanel = new JPanel(new FlowLayout());
        welcomeLabel = new JLabel("Logged in: " + user.displaySummary());
        topPanel.add(welcomeLabel);
        profileButton = new JButton("My Profile");
        profileButton.addActionListener(this);
        topPanel.add(profileButton);
        logoutButton = new JButton("Logout");
        logoutButton.addActionListener(this);
        topPanel.add(logoutButton);
        add(topPanel, BorderLayout.NORTH);

        // ---------- CENTER: tabs depend on the role ----------
        // The shop (seller) manages inventory: "My Listings" only.
        // Customers (buyer) browse and buy: "Marketplace" only.
        javax.swing.JTabbedPane tabbedPane = new javax.swing.JTabbedPane();
        if (user.getRole().equals("buyer")) {
            tabbedPane.addTab("Marketplace", buildMarketplacePanel());
        } else {
            tabbedPane.addTab("My Listings", buildMyListingsPanel());
        }
        add(tabbedPane, BorderLayout.CENTER);

        // Load data into the visible table on startup
        if (user.getRole().equals("buyer")) {
            refreshMarketTable();
        } else {
            refreshMyListingsTable();
        }
    }

    // Builds the "Marketplace" tab: search bar + JTable + buy button
    private JPanel buildMarketplacePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        // Search row: keyword + category combo + Search button
        JPanel searchPanel = new JPanel(new FlowLayout());
        searchPanel.add(new JLabel("Search:"));
        searchField = new JTextField(15);
        searchPanel.add(searchField);

        String[] filterCategories = { "All Categories", "Electronics", "Clothing", "Books" };
        categoryCombo = new JComboBox<String>(filterCategories);
        searchPanel.add(categoryCombo);

        searchButton = new JButton("Search");
        searchButton.addActionListener(this);
        searchPanel.add(searchButton);

        // Pressing Enter in the search box also triggers the search
        searchField.addActionListener(this);
        panel.add(searchPanel, BorderLayout.NORTH);

        // Item table: active (is_deleted = 0) and available items only
        String[] columns = { "ID", "Title", "Category", "Condition", "Price (RM)", "Reward Points" };
        marketTableModel = new DefaultTableModel(columns, 0) {
            // Cells are read-only in the marketplace view
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        marketTable = new JTable(marketTableModel);
        panel.add(new JScrollPane(marketTable), BorderLayout.CENTER);

        // Bottom: Buy button
        JPanel bottomPanel = new JPanel(new FlowLayout());
        buyButton = new JButton("Buy Selected Item");
        buyButton.addActionListener(this);
        bottomPanel.add(buyButton);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    // Builds the "My Listings" tab: form (GridLayout) + my items table
    private JPanel buildMyListingsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        // ---------- top: input form ----------
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 5, 5));
        formPanel.add(new JLabel("Title:"));
        titleField = new JTextField();
        formPanel.add(titleField);

        formPanel.add(new JLabel("Category:"));
        categoryFormCombo = new JComboBox<String>(ItemController.CATEGORIES);
        formPanel.add(categoryFormCombo);

        formPanel.add(new JLabel("Condition:"));
        conditionCombo = new JComboBox<String>(ItemController.CONDITIONS);
        formPanel.add(conditionCombo);

        formPanel.add(new JLabel("Price (RM):"));
        priceField = new JTextField();
        formPanel.add(priceField);

        formPanel.add(new JLabel("Base Reward Points (blank = RM1 = 1pt):"));
        rewardPointsField = new JTextField();
        formPanel.add(rewardPointsField);
        panel.add(formPanel, BorderLayout.NORTH);

        // Enter in any listing text field acts like clicking Add Listing
        titleField.addActionListener(this);
        priceField.addActionListener(this);
        rewardPointsField.addActionListener(this);

        // ---------- middle: my items table ----------
        String[] columns = { "ID", "Title", "Category", "Condition", "Price (RM)",
                "Base Points", "Total Points", "Status" };
        myListingsTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        myListingsTable = new JTable(myListingsTableModel);
        panel.add(new JScrollPane(myListingsTable), BorderLayout.CENTER);

        // ---------- bottom: action buttons ----------
        JPanel bottomPanel = new JPanel(new FlowLayout());
        addButton = new JButton("Add Listing");
        updateButton = new JButton("Update Selected");
        deleteButton = new JButton("Soft Delete Selected");
        clearButton = new JButton("Clear Form");
        addButton.addActionListener(this);
        updateButton.addActionListener(this);
        deleteButton.addActionListener(this);
        clearButton.addActionListener(this);
        bottomPanel.add(addButton);
        bottomPanel.add(updateButton);
        bottomPanel.add(deleteButton);
        bottomPanel.add(clearButton);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        // Clicking (or double-clicking) a row loads it into the form for updating
        myListingsTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                loadSelectedIntoForm();
            }
        });

        return panel;
    }

    // Button actions for ALL buttons in this frame
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == searchButton || e.getSource() == searchField) {
            refreshMarketTable();
        } else if (e.getSource() == buyButton) {
            doBuy();
        } else if (e.getSource() == profileButton) {
            // Open the profile window (user object may have new points)
            refreshLoginUser();
            ProfileFrame profile = new ProfileFrame(loginUser, this);
            // When the profile window closes, refresh the top bar: the buyer
            // may have topped up the balance or saved profile changes
            profile.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosed(java.awt.event.WindowEvent e) {
                    refreshWelcomeBar();
                }
            });
            profile.setVisible(true);
            refreshWelcomeBar();
        } else if (e.getSource() == addButton || e.getSource() == titleField
                || e.getSource() == priceField || e.getSource() == rewardPointsField) {
            doAddListing();
        } else if (e.getSource() == updateButton) {
            doUpdateListing();
        } else if (e.getSource() == deleteButton) {
            doSoftDeleteListing();
        } else if (e.getSource() == clearButton) {
            clearForm();
        } else if (e.getSource() == logoutButton) {
            doLogout();
        }
    }

    // ---------- MARKETPLACE ACTIONS ----------

    // Reload the login user from the database so points/balance are current
    private void refreshLoginUser() {
        User fresh = authController.findUserById(loginUser.getUserId());
        if (fresh != null) {
            loginUser = fresh;
        }
    }

    // Re-render the welcome bar with the user's latest points + balance
    private void refreshWelcomeBar() {
        refreshLoginUser();
        welcomeLabel.setText("Logged in: " + loginUser.displaySummary());
    }

    // Fills the marketplace table using the current keyword + category filter.
    // All rows come from searchItems() which already hides is_deleted = 1.
    // No-op for sellers: their window has no marketplace tab.
    // Public so ProfileFrame can refresh it after a restore.
    public void refreshMarketTable() {
        if (marketTable == null) {
            return;
        }
        marketTableModel.setRowCount(0); // clear old rows

        String keyword = searchField.getText();
        String category = (String) categoryCombo.getSelectedItem();

        // polymorphism: ArrayList of the PARENT type MarketplaceItem
        ArrayList<MarketplaceItem> itemList = itemController.searchItems(keyword, category);

        // loop + fill the JTable rows
        for (int i = 0; i < itemList.size(); i++) {
            MarketplaceItem item = itemList.get(i);
            Object[] row = { item.getItemId(), item.getTitle(), item.getCategory(),
                    item.getItemCondition(), String.format("%.2f", item.getPrice()),
                    item.calculateRewardPoints() };
            marketTableModel.addRow(row);
        }
    }

    // BUY button: open the checkout window for the selected row
    private void doBuy() {
        int selectedRow = marketTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an item to buy first.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int itemId = (int) marketTableModel.getValueAt(selectedRow, 0);

        // Reload the item from the database (fresh price and status)
        MarketplaceItem item = itemController.getItem(itemId);
        if (item == null || !item.getStatus().equals("available")) {
            JOptionPane.showMessageDialog(this, "This item is no longer available.",
                    "Item Unavailable", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Open checkout; pass a refreshed copy of the login user (points may have changed)
        refreshLoginUser();
        CheckoutFrame checkout = new CheckoutFrame(loginUser, item);
        // When checkout closes, refresh the top bar: the purchase may have
        // changed the buyer's points and money balance
        checkout.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                refreshWelcomeBar();
                refreshMarketTable();
            }
        });
        checkout.setVisible(true);
        refreshMarketTable(); // hide the sold item right away
    }

    // ---------- MY LISTINGS ACTIONS ----------

    // ADD LISTING button: validate + insert a new item row
    private void doAddListing() {
        try {
            String title = titleField.getText();
            String category = (String) categoryFormCombo.getSelectedItem();
            String condition = (String) conditionCombo.getSelectedItem();
            String priceText = priceField.getText();
            String rewardPointsText = rewardPointsField.getText();

            // Controller validates input and does the INSERT
            boolean success = itemController.addItem(loginUser.getUserId(), title,
                    category, condition, priceText, rewardPointsText);

            if (success) {
                JOptionPane.showMessageDialog(this, "Listing added successfully!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                refreshMyListingsTable();
                refreshMarketTable();
            } else {
                JOptionPane.showMessageDialog(this, "Add listing failed.",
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

    // UPDATE LISTING button: needs a selected row in the table first
    private void doUpdateListing() {
        int selectedRow = myListingsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select an item in the table (or double-click it to load the form).",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int itemId = (int) myListingsTableModel.getValueAt(selectedRow, 0);
            String title = titleField.getText();
            String category = (String) categoryFormCombo.getSelectedItem();
            String condition = (String) conditionCombo.getSelectedItem();
            String priceText = priceField.getText();
            String rewardPointsText = rewardPointsField.getText();

            // Controller validates input and does the UPDATE
            boolean success = itemController.updateItem(itemId, title, category,
                    condition, priceText, rewardPointsText);

            if (success) {
                JOptionPane.showMessageDialog(this, "Listing updated successfully!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                refreshMyListingsTable();
                refreshMarketTable();
            } else {
                JOptionPane.showMessageDialog(this, "Update listing failed.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (InvalidInputException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Invalid Input", JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // SOFT DELETE button: sets is_deleted = 1 (row is never removed)
    private void doSoftDeleteListing() {
        int selectedRow = myListingsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an item to delete first.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int itemId = (int) myListingsTableModel.getValueAt(selectedRow, 0);

        // Confirm before soft deleting
        int confirm = JOptionPane.showConfirmDialog(this,
                "Soft delete this listing? It will be hidden, not removed from the database.",
                "Confirm Soft Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        // Controller does: UPDATE items SET is_deleted = 1
        boolean success = itemController.softDeleteItem(itemId);
        if (success) {
            JOptionPane.showMessageDialog(this,
                    "Listing soft-deleted (is_deleted = 1 in the database).",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            refreshMyListingsTable();
            refreshMarketTable();
        } else {
            JOptionPane.showMessageDialog(this, "Soft delete failed.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Clicking a row loads its values into the update form (autofill)
    private void loadSelectedIntoForm() {
        int selectedRow = myListingsTable.getSelectedRow();
        if (selectedRow == -1) {
            return;
        }

        int modelRow = myListingsTable.convertRowIndexToModel(selectedRow);
        if (modelRow < 0 || modelRow >= myListingsItems.size()) {
            return;
        }

        // Read directly from the model object so rewardPointsField receives the
        // raw seller-set base points (not calculateRewardPoints() with conditionBonus),
        // preventing repeated +15/+10 bonus stacking on updates.
        MarketplaceItem selectedItem = myListingsItems.get(modelRow);

        titleField.setText(selectedItem.getTitle());
        categoryFormCombo.setSelectedItem(selectedItem.getCategory());
        conditionCombo.setSelectedItem(selectedItem.getItemCondition());
        priceField.setText(String.format("%.2f", selectedItem.getPrice()));
        rewardPointsField.setText(String.valueOf(selectedItem.getRewardPoints()));
    }

    // Clears the listing form
    private void clearForm() {
        titleField.setText("");
        priceField.setText("");
        rewardPointsField.setText("");
        categoryFormCombo.setSelectedIndex(0);
        conditionCombo.setSelectedIndex(0);
    }

    // Fills the "My Listings" table (own items only).
    // No-op for buyers: their window has no listings tab.
    // Public so ProfileFrame can refresh it after a restore.
    public void refreshMyListingsTable() {
        if (myListingsTable == null) {
            return;
        }
        myListingsTableModel.setRowCount(0);

        myListingsItems = itemController.getMyItems(loginUser.getUserId());

        for (int i = 0; i < myListingsItems.size(); i++) {
            MarketplaceItem item = myListingsItems.get(i);
            Object[] row = { item.getItemId(), item.getTitle(), item.getCategory(),
                    item.getItemCondition(), String.format("%.2f", item.getPrice()),
                    item.getRewardPoints(), item.calculateRewardPoints(), item.getStatus() };
            myListingsTableModel.addRow(row);
        }
    }

    // LOGOUT button: close the marketplace and go back to the login window
    private void doLogout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Log out and return to the login screen?",
                "Confirm Logout", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        dispose();
        new LoginFrame().setVisible(true);
    }
}
