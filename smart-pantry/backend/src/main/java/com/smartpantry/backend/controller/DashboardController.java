package com.smartpantry.backend.controller;

import com.smartpantry.backend.service.PantryService;
import com.smartpantry.backend.service.ShoppingListService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Exposes the dashboard summary endpoint combining pantry and shopping list counts.
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final PantryService pantryService;
    private final ShoppingListService shoppingListService;

    public DashboardController(PantryService pantryService,
                               ShoppingListService shoppingListService) {
        this.pantryService = pantryService;
        this.shoppingListService = shoppingListService;
    }

    // GET /api/dashboard -> returns summary counts for pantry and shopping items
    @GetMapping
    public Map<String, Integer> getDashboardSummary() {
        Map<String, Integer> summary = new LinkedHashMap<>();
        summary.put("totalPantryItems", pantryService.getAllFoodItems().size());
        summary.put("freshItems", pantryService.getFreshItems().size());
        summary.put("expiringSoonItems", pantryService.getExpiringSoonItems().size());
        summary.put("expiredItems", pantryService.getExpiredItems().size());
        summary.put("totalShoppingItems", shoppingListService.getTotalCount());
        summary.put("purchasedShoppingItems", shoppingListService.getPurchasedCount());
        summary.put("pendingShoppingItems", shoppingListService.getPendingCount());
        return summary;
    }
}
