package com.smartpantry.backend.model;

import java.time.LocalDate;

/**
 * Represents a grain item such as rice, oats, or wheat flour.
 * Inherits common fields and methods from FoodItem.
 */
public class GrainItem extends FoodItem {

    public GrainItem() {
        super();
        setCategory("Grain");
    }

    public GrainItem(Long id, String name, double quantity, String unit,
                     LocalDate purchaseDate, LocalDate expiryDate) {
        super(id, name, "Grain", quantity, unit, purchaseDate, expiryDate);
    }

    @Override
    public String getStorageTip() {
        return "Store in an airtight container in a cool, dry place away from moisture.";
    }
}
