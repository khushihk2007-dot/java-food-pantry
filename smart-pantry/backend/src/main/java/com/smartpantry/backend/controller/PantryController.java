package com.smartpantry.backend.controller;

import com.smartpantry.backend.model.DairyItem;
import com.smartpantry.backend.model.FoodItem;
import com.smartpantry.backend.model.FoodItemRequest;
import com.smartpantry.backend.model.FruitItem;
import com.smartpantry.backend.model.GrainItem;
import com.smartpantry.backend.model.PackagedFoodItem;
import com.smartpantry.backend.model.VegetableItem;
import com.smartpantry.backend.service.PantryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Exposes HTTP endpoints for pantry operations using PantryService.
 */
@RestController
@RequestMapping("/api/pantry")
public class PantryController {

    private final PantryService pantryService;

    public PantryController(PantryService pantryService) {
        this.pantryService = pantryService;
    }

    // GET /api/pantry -> returns all food items stored in PantryService
    @GetMapping
    public List<FoodItem> getAllPantryItems() {
        return pantryService.getAllFoodItems();
    }

    // GET /api/pantry/{id} -> returns one food item by ID or 404 if missing
    @GetMapping("/{id}")
    public ResponseEntity<?> getPantryItemById(@PathVariable Long id) {
        FoodItem item = pantryService.getFoodItemById(id);
        if (item == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Food item not found with ID: " + id));
        }
        return ResponseEntity.ok(item);
    }

    // POST /api/pantry -> validates input, creates the matching FoodItem subclass, and saves it
    @PostMapping
    public ResponseEntity<?> addPantryItem(@Valid @RequestBody FoodItemRequest request) {
        FoodItem newItem = createFoodItem(request);
        FoodItem savedItem = pantryService.addFoodItem(newItem);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedItem);
    }

    // PUT /api/pantry/{id} -> updates an existing pantry item or returns 404 if missing
    @PutMapping("/{id}")
    public ResponseEntity<?> updatePantryItem(@PathVariable Long id,
                                              @Valid @RequestBody FoodItemRequest request) {
        FoodItem updatedData = createFoodItem(request);
        FoodItem updatedItem = pantryService.updateFoodItem(id, updatedData);
        if (updatedItem == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Food item not found with ID: " + id));
        }
        return ResponseEntity.ok(updatedItem);
    }

    // DELETE /api/pantry/{id} -> deletes an item or returns 404 if missing
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deletePantryItem(@PathVariable Long id) {
        boolean deleted = pantryService.deleteFoodItem(id);
        if (!deleted) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Food item not found with ID: " + id));
        }
        return ResponseEntity.ok(Map.of("message", "Food item deleted successfully."));
    }

    // GET /api/pantry/search?name=milk -> searches pantry items by name
    @GetMapping("/search")
    public List<FoodItem> searchPantryItems(@RequestParam(defaultValue = "") String name) {
        return pantryService.searchByName(name);
    }

    // GET /api/pantry/expiry/fresh -> returns items with more than 3 days remaining
    @GetMapping("/expiry/fresh")
    public List<FoodItem> getFreshItems() {
        return pantryService.getFreshItems();
    }

    // GET /api/pantry/expiry/expiring-soon -> returns items expiring within 0–3 days
    @GetMapping("/expiry/expiring-soon")
    public List<FoodItem> getExpiringSoonItems() {
        return pantryService.getExpiringSoonItems();
    }

    // GET /api/pantry/expiry/expired -> returns items whose expiry date is before today
    @GetMapping("/expiry/expired")
    public List<FoodItem> getExpiredItems() {
        return pantryService.getExpiredItems();
    }

    // GET /api/pantry/expiry/use-first -> returns non-expired items sorted nearest expiry first
    @GetMapping("/expiry/use-first")
    public List<FoodItem> getUseFirstItems() {
        return pantryService.getUseFirstItems();
    }

    // Helper method that creates the right FoodItem subclass based on category
    private FoodItem createFoodItem(FoodItemRequest request) {
        String category = request.getCategory().trim();
        FoodItem item;

        switch (category.toLowerCase()) {
            case "dairy":
                item = new DairyItem(null, request.getName().trim(), request.getQuantity(),
                    request.getUnit().trim(), request.getPurchaseDate(), request.getExpiryDate());
                break;
            case "vegetable":
                item = new VegetableItem(null, request.getName().trim(), request.getQuantity(),
                    request.getUnit().trim(), request.getPurchaseDate(), request.getExpiryDate());
                break;
            case "fruit":
                item = new FruitItem(null, request.getName().trim(), request.getQuantity(),
                    request.getUnit().trim(), request.getPurchaseDate(), request.getExpiryDate());
                break;
            case "grain":
                item = new GrainItem(null, request.getName().trim(), request.getQuantity(),
                    request.getUnit().trim(), request.getPurchaseDate(), request.getExpiryDate());
                break;
            case "packaged food":
                item = new PackagedFoodItem(null, request.getName().trim(), request.getQuantity(),
                    request.getUnit().trim(), request.getPurchaseDate(), request.getExpiryDate());
                break;
            default:
                item = new PackagedFoodItem(null, request.getName().trim(), request.getQuantity(),
                    request.getUnit().trim(), request.getPurchaseDate(), request.getExpiryDate());
                item.setCategory("Other");
                break;
        }
        return item;
    }
}
