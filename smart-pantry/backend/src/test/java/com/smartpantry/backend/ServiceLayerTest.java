package com.smartpantry.backend;

import com.smartpantry.backend.model.DairyItem;
import com.smartpantry.backend.model.ExpiryStatus;
import com.smartpantry.backend.model.FoodItem;
import com.smartpantry.backend.model.FruitItem;
import com.smartpantry.backend.model.GrainItem;
import com.smartpantry.backend.model.RecipeSuggestion;
import com.smartpantry.backend.model.ShoppingItem;
import com.smartpantry.backend.model.VegetableItem;
import com.smartpantry.backend.service.PantryService;
import com.smartpantry.backend.service.RecipeService;
import com.smartpantry.backend.service.ShoppingListService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ServiceLayerTest {

    @Autowired
    private PantryService pantryService;

    @Autowired
    private ShoppingListService shoppingService;

    @Autowired
    private RecipeService recipeService;

    @Test
    void pantryServiceHandlesCrudSearchFilterAndExpiryLogic() {
        LocalDate today = LocalDate.now();

        FoodItem milk = pantryService.addFoodItem(
            new DairyItem(null, "Whole Milk", 1.0, "litre", today.minusDays(2), today.plusDays(2))
        );
        FoodItem yogurt = pantryService.addFoodItem(
            new DairyItem(null, "Greek Yogurt", 2.0, "packets", today.minusDays(8), today.minusDays(1))
        );
        FoodItem rice = pantryService.addFoodItem(
            new GrainItem(null, "Brown Rice", 2.0, "kg", today.minusDays(5), today.plusDays(20))
        );
        FoodItem spinach = pantryService.addFoodItem(
            new VegetableItem(null, "Fresh Spinach", 1.0, "packets", today.minusDays(1), today)
        );

        assertEquals(4, pantryService.getAllFoodItems().size());
        assertNotNull(pantryService.getFoodItemById(milk.getId()));

        // Search and filter
        assertEquals(1, pantryService.searchByName("spinach").size());
        assertEquals(2, pantryService.filterByCategory("Dairy").size());

        // Expiry status & days remaining
        assertEquals(ExpiryStatus.EXPIRING_SOON, pantryService.getExpiryStatus(milk));
        assertEquals(ExpiryStatus.EXPIRED, pantryService.getExpiryStatus(yogurt));
        assertEquals(ExpiryStatus.FRESH, pantryService.getExpiryStatus(rice));
        assertEquals(0, pantryService.calculateDaysRemaining(spinach));

        assertEquals(1, pantryService.getFreshItems().size());
        assertEquals(2, pantryService.getExpiringSoonItems().size());
        assertEquals(1, pantryService.getExpiredItems().size());

        // Use First: non-expired sorted nearest expiry first (spinach [0], milk [2], rice [20])
        List<FoodItem> useFirst = pantryService.getUseFirstItems();
        assertEquals(3, useFirst.size());
        assertEquals("Fresh Spinach", useFirst.get(0).getName());
        assertEquals("Whole Milk", useFirst.get(1).getName());
        assertEquals("Brown Rice", useFirst.get(2).getName());

        // Update and delete
        FoodItem updatedMilk = new DairyItem(null, "Low-Fat Milk", 2.0, "litre", today, today.plusDays(5));
        FoodItem savedUpdate = pantryService.updateFoodItem(milk.getId(), updatedMilk);
        assertEquals("Low-Fat Milk", savedUpdate.getName());
        assertEquals(ExpiryStatus.FRESH, pantryService.getExpiryStatus(savedUpdate));

        assertTrue(pantryService.deleteFoodItem(yogurt.getId()));
        assertNull(pantryService.getFoodItemById(yogurt.getId()));
        assertEquals(3, pantryService.getAllFoodItems().size());
    }

    @Test
    void shoppingListServiceHandlesCrudPurchasedAndCounts() {
        ShoppingItem butter = shoppingService.addShoppingItem(new ShoppingItem(null, "Butter", 200.0, "g", false));
        ShoppingItem garlic = shoppingService.addShoppingItem(new ShoppingItem(null, "Garlic", 1.0, "packets", false));

        assertEquals(2, shoppingService.getTotalCount());
        assertEquals(2, shoppingService.getPendingCount());
        assertEquals(0, shoppingService.getPurchasedCount());

        // Mark purchased
        shoppingService.markAsPurchased(butter.getId());
        assertTrue(shoppingService.getShoppingItemById(butter.getId()).isPurchased());
        assertEquals(1, shoppingService.getPendingCount());
        assertEquals(1, shoppingService.getPurchasedCount());

        // Update item
        shoppingService.updateShoppingItem(garlic.getId(), new ShoppingItem(null, "Fresh Garlic", 2.0, "packets", false));
        assertEquals("Fresh Garlic", shoppingService.getShoppingItemById(garlic.getId()).getName());
        assertEquals(2.0, shoppingService.getShoppingItemById(garlic.getId()).getQuantity());

        // Delete item
        assertTrue(shoppingService.deleteShoppingItem(butter.getId()));
        assertFalse(shoppingService.deleteShoppingItem(999L));
        assertEquals(1, shoppingService.getTotalCount());
    }

    @Test
    void recipeServiceCalculatesMatchesAndPercentages() {
        LocalDate today = LocalDate.now();

        // Empty pantry gives 0% match for all predefined recipes
        List<RecipeSuggestion> emptyPantryMatches = recipeService.getRecipeSuggestions();
        assertEquals(6, emptyPantryMatches.size());
        assertEquals(0, emptyPantryMatches.get(0).getMatchingPercentage());

        // Add 3 ingredients of Banana Smoothie (Banana, Milk, Yogurt) -> 3/4 = 75%
        pantryService.addFoodItem(new FruitItem(null, "Banana", 4.0, "pieces", today, today.plusDays(4)));
        pantryService.addFoodItem(new DairyItem(null, "Whole Milk", 1.0, "litre", today, today.plusDays(2)));
        pantryService.addFoodItem(new DairyItem(null, "Greek Yogurt", 1.0, "packets", today, today.plusDays(3)));

        RecipeSuggestion smoothie = recipeService.getRecipeSuggestionById(2L);
        assertNotNull(smoothie);
        assertEquals("Banana Smoothie", smoothie.getRecipe().getName());
        assertEquals(75, smoothie.getMatchingPercentage());
        assertEquals(List.of("Banana", "Milk", "Yogurt"), smoothie.getAvailableIngredients());
        assertEquals(List.of("Honey"), smoothie.getMissingIngredients());

        // Top suggestion should be Banana Smoothie (75%)
        assertEquals("Banana Smoothie", recipeService.getRecipeSuggestions().get(0).getRecipe().getName());
    }
}
