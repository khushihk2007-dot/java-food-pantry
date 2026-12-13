package com.smartpantry.backend.controller;

import com.smartpantry.backend.model.ShoppingItem;
import com.smartpantry.backend.service.ShoppingListService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Exposes HTTP endpoints for managing shopping list items and item counts.
 */
@RestController
@RequestMapping("/api/shopping")
public class ShoppingController {

    private final ShoppingListService shoppingListService;

    public ShoppingController(ShoppingListService shoppingListService) {
        this.shoppingListService = shoppingListService;
    }

    // GET /api/shopping -> returns all shopping-list items
    @GetMapping
    public List<ShoppingItem> getAllShoppingItems() {
        return shoppingListService.getAllShoppingItems();
    }

    // POST /api/shopping -> validates and adds a new shopping-list item
    @PostMapping
    public ResponseEntity<?> addShoppingItem(@Valid @RequestBody ShoppingItemRequest request) {
        ShoppingItem item = toShoppingItem(request);
        ShoppingItem saved = shoppingListService.addShoppingItem(item);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // PUT /api/shopping/{id} -> updates an existing shopping item or returns 404
    @PutMapping("/{id}")
    public ResponseEntity<?> updateShoppingItem(@PathVariable Long id,
                                                @Valid @RequestBody ShoppingItemRequest request) {
        ShoppingItem updated = shoppingListService.updateShoppingItem(id, toShoppingItem(request));
        if (updated == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Shopping item not found with ID: " + id));
        }
        return ResponseEntity.ok(updated);
    }

    // DELETE /api/shopping/{id} -> deletes a shopping item or returns 404
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteShoppingItem(@PathVariable Long id) {
        boolean deleted = shoppingListService.deleteShoppingItem(id);
        if (!deleted) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Shopping item not found with ID: " + id));
        }
        return ResponseEntity.ok(Map.of("message", "Shopping item deleted successfully."));
    }

    // PATCH /api/shopping/{id}/purchased -> sets or toggles purchased status
    @PatchMapping("/{id}/purchased")
    public ResponseEntity<?> updatePurchasedStatus(@PathVariable Long id,
                                                   @RequestParam(required = false) Boolean purchased,
                                                   @RequestBody(required = false) Map<String, Boolean> body) {
        ShoppingItem existing = shoppingListService.getShoppingItemById(id);
        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Shopping item not found with ID: " + id));
        }

        boolean newStatus;
        if (purchased != null) {
            newStatus = purchased;
        } else if (body != null && body.get("purchased") != null) {
            newStatus = body.get("purchased");
        } else {
            newStatus = !existing.isPurchased();
        }

        ShoppingItem updated = shoppingListService.markAsPurchased(id, newStatus);
        return ResponseEntity.ok(updated);
    }

    // GET /api/shopping/counts -> returns total, purchased, and pending item counts
    @GetMapping("/counts")
    public Map<String, Integer> getShoppingCounts() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        counts.put("total", shoppingListService.getTotalCount());
        counts.put("purchased", shoppingListService.getPurchasedCount());
        counts.put("pending", shoppingListService.getPendingCount());
        return counts;
    }

    private ShoppingItem toShoppingItem(ShoppingItemRequest request) {
        String cleanName = request.getName().trim();
        String cleanUnit = (request.getUnit() == null || request.getUnit().trim().isEmpty())
            ? "pieces"
            : request.getUnit().trim();
        boolean isPurchased = Boolean.TRUE.equals(request.getPurchased());
        return new ShoppingItem(null, cleanName, request.getQuantity(), cleanUnit, isPurchased);
    }

    // Simple request body class validated via @Valid + GlobalExceptionHandler
    public static class ShoppingItemRequest {
        @NotBlank(message = "Item name cannot be empty.")
        private String name;

        @NotNull(message = "Quantity must be greater than zero.")
        @Positive(message = "Quantity must be greater than zero.")
        private Double quantity;

        private String unit;
        private Boolean purchased;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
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

        public Boolean getPurchased() {
            return purchased;
        }

        public void setPurchased(Boolean purchased) {
            this.purchased = purchased;
        }
    }
}
