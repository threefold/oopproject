package com.marketplace.model;

// Level 2 of multi-level inheritance: MarketplaceItem -> PhysicalItem -> ClothingItem
public class ClothingItem extends PhysicalItem {

    public ClothingItem() {
        super();
    }

    public ClothingItem(int itemId, int sellerId, String title, String category,
                        String itemCondition, double price, int rewardPoints,
                        String status, int isDeleted) {
        super(itemId, sellerId, title, category, itemCondition, price, rewardPoints,
                status, isDeleted);
    }

    // Overridden from the abstract parent: the seller sets the reward points
    // (base rule RM1 = 1 point), clothing adds the condition bonus on top.
    @Override
    public int calculateRewardPoints() {
        return getRewardPoints() + conditionBonus();
    }
}
