package com.marketplace.model;

// Level 2 of multi-level inheritance: MarketplaceItem -> PhysicalItem -> ElectronicsItem
public class ElectronicsItem extends PhysicalItem {

    public ElectronicsItem() {
        super();
    }

    public ElectronicsItem(int itemId, int sellerId, String title, String category,
                           String itemCondition, double price, String status, int isDeleted) {
        super(itemId, sellerId, title, category, itemCondition, price, status, isDeleted);
    }

    // Overridden from the abstract parent: electronics give double base points
    // (1 point per RM1.00 spent x 2) plus the condition bonus.
    @Override
    public int calculateRewardPoints() {
        // Electronics bonus: 2 points per RM1.00 spent, rounded down
        int basePoints = (int) getPrice() * 2;
        return basePoints + conditionBonus();
    }
}
