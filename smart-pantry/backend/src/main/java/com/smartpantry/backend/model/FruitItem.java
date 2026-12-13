package com.smartpantry.backend.model;

import java.time.LocalDate;

/**
 * Represents a fruit item such as apples or bananas.
 * Inherits common fields and methods from FoodItem.
 */
public class FruitItem extends FoodItem {

    public FruitItem() {
        super();
        setCategory("Fruit");
    }

    public FruitItem(Long id, String name, double quantity, String unit,
                     LocalDate purchaseDate, LocalDate expiryDate) {
        super(id, name, "Fruit", quantity, unit, purchaseDate, expiryDate);
    }

    @Override
    public String getStorageTip() {
        return "Store ripe fruit in the fridge and keep unripe fruit at room temperature.";
    }
}
