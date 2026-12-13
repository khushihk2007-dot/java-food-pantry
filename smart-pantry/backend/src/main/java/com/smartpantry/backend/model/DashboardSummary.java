package com.smartpantry.backend.model;

/**
 * Summary counts returned by GET /api/dashboard.
 */
public class DashboardSummary {

    private int totalItems;
    private int freshItems;
    private int expiringSoonItems;
    private int expiredItems;

    public DashboardSummary(int totalItems, int freshItems, int expiringSoonItems, int expiredItems) {
        this.totalItems = totalItems;
        this.freshItems = freshItems;
        this.expiringSoonItems = expiringSoonItems;
        this.expiredItems = expiredItems;
    }

    public int getTotalItems() {
        return totalItems;
    }

    public int getFreshItems() {
        return freshItems;
    }

    public int getExpiringSoonItems() {
        return expiringSoonItems;
    }

    public int getExpiredItems() {
        return expiredItems;
    }
}
