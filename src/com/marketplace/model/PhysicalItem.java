package com.marketplace.model;

// Level 1 of multi-level inheritance: MarketplaceItem -> PhysicalItem
// PhysicalItem is still abstract, so it cannot be created directly.
public abstract class PhysicalItem extends MarketplaceItem {

    public PhysicalItem() {
        super(); // calls MarketplaceItem() no-arg constructor
    }

    public PhysicalItem(int itemId, int sellerId, String title, String category,
                        String itemCondition, double price, int rewardPoints,
                        String status, int isDeleted) {
        super(itemId, sellerId, title, category, itemCondition, price, rewardPoints,
                status, isDeleted);
    }

    // Shared behaviour for all physical items: a condition-based bonus.
    // "Like New" gets 10 bonus points, "New" gets 15, others get 0.
    protected int conditionBonus() {
        if (getItemCondition().equals("New")) {
            return 15;
        } else if (getItemCondition().equals("Like New")) {
            return 10;
        } else {
            return 0;
        }
    }
}
