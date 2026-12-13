package com.smartpantry.backend.model;

import java.time.LocalDate;

/**
 * Represents a packaged food item such as canned chickpeas or snacks.
 * Inherits common fields and methods from FoodItem.
 */
public class PackagedFoodItem extends FoodItem {

    public PackagedFoodItem() {
        super();
        setCategory("Packaged Food");
    }

    public PackagedFoodItem(Long id, String name, double quantity, String unit,
                            LocalDate purchaseDate, LocalDate expiryDate) {
        super(id, name, "Packaged Food", quantity, unit, purchaseDate, expiryDate);
    }

    @Override
    public String getStorageTip() {
        return "Keep sealed in a cool, dry pantry and check the best-before date.";
    }
}
