package com.smartpantry.backend;

import com.smartpantry.backend.model.DairyItem;
import com.smartpantry.backend.model.ExpiryStatus;
import com.smartpantry.backend.model.FoodItem;
import com.smartpantry.backend.model.FruitItem;
import com.smartpantry.backend.model.GrainItem;
import com.smartpantry.backend.model.PackagedFoodItem;
import com.smartpantry.backend.model.ShoppingItem;
import com.smartpantry.backend.model.VegetableItem;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Modifier;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OopModelsTest {

    @Test
    void foodItemIsAbstractAndDemonstratesPolymorphism() {
        assertTrue(Modifier.isAbstract(FoodItem.class.getModifiers()));

        LocalDate today = LocalDate.now();
        FoodItem[] items = {
            new DairyItem(1L, "Whole Milk", 1.0, "litre", today, today.plusDays(3)),
            new VegetableItem(2L, "Fresh Spinach", 1.0, "packets", today, today.plusDays(2)),
            new FruitItem(3L, "Ripe Apples", 6.0, "pieces", today, today.plusDays(7)),
            new GrainItem(4L, "Brown Rice", 2.0, "kg", today, today.plusDays(30)),
            new PackagedFoodItem(5L, "Canned Chickpeas", 3.0, "packets", today, today.plusDays(90))
        };

        for (FoodItem item : items) {
            assertInstanceOf(FoodItem.class, item);
            assertFalse(item.getStorageTip().isBlank());
        }

        assertEquals("Keep refrigerated at 2°C–4°C and seal tightly after opening.", items[0].getStorageTip());
        assertEquals("Store in the refrigerator crisper drawer to keep fresh longer.", items[1].getStorageTip());
        assertEquals("Store ripe fruit in the fridge and keep unripe fruit at room temperature.", items[2].getStorageTip());
        assertEquals("Store in an airtight container in a cool, dry place away from moisture.", items[3].getStorageTip());
        assertEquals("Keep sealed in a cool, dry pantry and check the best-before date.", items[4].getStorageTip());
    }

    @Test
    void shoppingItemAndExpiryStatusWorkProperly() {
        ShoppingItem item = new ShoppingItem(1L, "Butter", 200.0, "g", false);
        assertEquals("Butter", item.getName());
        assertFalse(item.isPurchased());

        item.setPurchased(true);
        item.setQuantity(250.0);
        assertTrue(item.isPurchased());
        assertEquals(250.0, item.getQuantity());

        assertEquals(3, ExpiryStatus.values().length);
        assertEquals(ExpiryStatus.FRESH, ExpiryStatus.valueOf("FRESH"));
        assertEquals(ExpiryStatus.EXPIRING_SOON, ExpiryStatus.valueOf("EXPIRING_SOON"));
        assertEquals(ExpiryStatus.EXPIRED, ExpiryStatus.valueOf("EXPIRED"));
    }
}
