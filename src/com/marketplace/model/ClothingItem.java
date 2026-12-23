package com.marketplace.model;

// Level 2 of multi-level inheritance: MarketplaceItem -> PhysicalItem -> ClothingItem
public class ClothingItem extends PhysicalItem {

    public ClothingItem() {
        super();
    }

    public ClothingItem(int itemId, int sellerId, String title, String category,
                        String itemCondition, double price, String status, int isDeleted) {
        super(itemId, sellerId, title, category, itemCondition, price, status, isDeleted);
    }

    // Overridden from the abstract parent: clothing gives 1 point per RM1.00
    // plus a flat 5 bonus points for any clothing purchase.
    @Override
    public int calculateRewardPoints() {
        // Clothing bonus: 1 point per RM1.00 spent + flat 5 points
        int basePoints = (int) getPrice();
        return basePoints + 5 + conditionBonus();
    }
}
