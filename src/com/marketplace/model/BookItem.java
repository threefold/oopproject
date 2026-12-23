package com.marketplace.model;

// Level 2 of multi-level inheritance: MarketplaceItem -> PhysicalItem -> BookItem
public class BookItem extends PhysicalItem {

    public BookItem() {
        super();
    }

    public BookItem(int itemId, int sellerId, String title, String category,
                    String itemCondition, double price, String status, int isDeleted) {
        super(itemId, sellerId, title, category, itemCondition, price, status, isDeleted);
    }

    // Overridden from the abstract parent: books give 1 point per RM1.00
    // plus a flat 20 bonus points (the "education" bonus).
    @Override
    public int calculateRewardPoints() {
        // Book bonus: 1 point per RM1.00 spent + flat 20 points
        int basePoints = (int) getPrice();
        return basePoints + 20 + conditionBonus();
    }
}
