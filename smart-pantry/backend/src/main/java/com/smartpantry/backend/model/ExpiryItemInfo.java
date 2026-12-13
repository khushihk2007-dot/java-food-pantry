package com.smartpantry.backend.model;

import java.time.LocalDate;

/**
 * Response object returned by GET /api/expiry containing item details,
 * days remaining, and calculated ExpiryStatus.
 */
public class ExpiryItemInfo {

    private Long id;
    private String name;
    private String category;
    private double quantity;
    private String unit;
    private LocalDate expiryDate;
    private long daysRemaining;
    private ExpiryStatus status;

    public ExpiryItemInfo(FoodItem item, long daysRemaining, ExpiryStatus status) {
        this.id = item.getId();
        this.name = item.getName();
        this.category = item.getCategory();
        this.quantity = item.getQuantity();
        this.unit = item.getUnit();
        this.expiryDate = item.getExpiryDate();
        this.daysRemaining = daysRemaining;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getQuantity() {
        return quantity;
    }

    public String getUnit() {
        return unit;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public long getDaysRemaining() {
        return daysRemaining;
    }

    public ExpiryStatus getStatus() {
        return status;
    }
}
