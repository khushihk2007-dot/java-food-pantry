package com.smartpantry.backend.model;

import java.time.LocalDate;

/**
 * Represents a dairy product such as milk, yogurt, or paneer.
 * Inherits common fields and methods from FoodItem.
 */
public class DairyItem extends FoodItem {

    public DairyItem() {
        super();
        setCategory("Dairy");
    }

    public DairyItem(Long id, String name, double quantity, String unit,
                     LocalDate purchaseDate, LocalDate expiryDate) {
        super(id, name, "Dairy", quantity, unit, purchaseDate, expiryDate);
    }

    @Override
    public String getStorageTip() {
        return "Keep refrigerated at 2°C–4°C and seal tightly after opening.";
    }
}
