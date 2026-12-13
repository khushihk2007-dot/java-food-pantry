package com.smartpantry.backend.model;

import java.time.LocalDate;

/**
 * Abstract base class representing a food item stored in the pantry.
 * Demonstrates:
 * - Abstraction: cannot be instantiated directly and declares abstract getStorageTip().
 * - Encapsulation: all fields are private and accessed through getters and setters.
 */
public abstract class FoodItem {

    private Long id;
    private String name;
    private String category;
    private double quantity;
    private String unit;
    private LocalDate purchaseDate;
    private LocalDate expiryDate;

    // Default constructor
    public FoodItem() {
    }

    // Parameterized constructor
    public FoodItem(Long id, String name, String category, double quantity, String unit,
                    LocalDate purchaseDate, LocalDate expiryDate) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.unit = unit;
        this.purchaseDate = purchaseDate;
        this.expiryDate = expiryDate;
    }

    // Abstract method that each subclass must implement with its own storage advice
    public abstract String getStorageTip();

    // Getters and Setters (Encapsulation)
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

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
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

    public LocalDate getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(LocalDate purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }
}
