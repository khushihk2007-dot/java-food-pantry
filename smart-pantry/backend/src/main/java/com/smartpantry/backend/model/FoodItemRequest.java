package com.smartpantry.backend.model;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

/**
 * Request body used by POST and PUT /api/pantry endpoints.
 * Converts incoming JSON into the matching FoodItem subclass.
 */
public class FoodItemRequest {

    @NotBlank(message = "Food item name cannot be empty.")
    private String name;

    @NotBlank(message = "Category is required.")
    @Pattern(
        regexp = "(?i)^\\s*(Dairy|Vegetable|Fruit|Grain|Packaged Food|Other)\\s*$",
        message = "Category must be one of: Dairy, Vegetable, Fruit, Grain, Packaged Food, Other."
    )
    private String category;

    @NotNull(message = "Quantity must be greater than zero.")
    @Positive(message = "Quantity must be greater than zero.")
    private Double quantity;

    @NotBlank(message = "Unit is required.")
    private String unit;

    @NotNull(message = "Purchase date is required.")
    private LocalDate purchaseDate;

    @NotNull(message = "Expiry date is required.")
    private LocalDate expiryDate;

    @AssertTrue(message = "Expiry date cannot be earlier than purchase date.")
    public boolean isExpiryDateValid() {
        if (purchaseDate == null || expiryDate == null) {
            return true;
        }
        return !expiryDate.isBefore(purchaseDate);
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

    public Double getQuantity() {
        return quantity;
    }

    public void setQuantity(Double quantity) {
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
