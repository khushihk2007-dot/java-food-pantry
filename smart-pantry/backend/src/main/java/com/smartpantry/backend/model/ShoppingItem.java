package com.smartpantry.backend.model;

/**
 * Represents an item on the user's shopping list.
 * Demonstrates encapsulation using private fields with getters and setters.
 */
public class ShoppingItem {

    private Long id;
    private String name;
    private double quantity;
    private String unit;
    private boolean purchased;

    // Default constructor
    public ShoppingItem() {
    }

    // Parameterized constructor
    public ShoppingItem(Long id, String name, double quantity, String unit, boolean purchased) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
        this.purchased = purchased;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public boolean isPurchased() {
        return purchased;
    }

    public void setPurchased(boolean purchased) {
        this.purchased = purchased;
    }
}
