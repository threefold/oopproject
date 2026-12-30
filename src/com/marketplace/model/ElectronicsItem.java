package com.marketplace.model;

// Level 2 of multi-level inheritance: MarketplaceItem -> PhysicalItem -> ElectronicsItem
public class ElectronicsItem extends PhysicalItem {

    public ElectronicsItem() {
        super();
    }

    public ElectronicsItem(int itemId, int sellerId, String title, String category,
                           String itemCondition, double price, int rewardPoints,
                           String status, int isDeleted) {
        super(itemId, sellerId, title, category, itemCondition, price, rewardPoints,
                status, isDeleted);
    }

    // Overridden from the abstract parent: the seller sets the reward points
    // (base rule RM1 = 1 point), electronics add the condition bonus on top.
    @Override
    public int calculateRewardPoints() {
        return getRewardPoints() + conditionBonus();
    }
}
