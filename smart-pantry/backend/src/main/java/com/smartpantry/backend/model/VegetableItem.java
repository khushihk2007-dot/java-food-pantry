package com.smartpantry.backend.model;

import java.time.LocalDate;

/**
 * Represents a vegetable item such as spinach, tomatoes, or potatoes.
 * Inherits common fields and methods from FoodItem.
 */
public class VegetableItem extends FoodItem {

    public VegetableItem() {
        super();
        setCategory("Vegetable");
    }

    public VegetableItem(Long id, String name, double quantity, String unit,
                         LocalDate purchaseDate, LocalDate expiryDate) {
        super(id, name, "Vegetable", quantity, unit, purchaseDate, expiryDate);
    }

    @Override
    public String getStorageTip() {
        return "Store in the refrigerator crisper drawer to keep fresh longer.";
    }
}
