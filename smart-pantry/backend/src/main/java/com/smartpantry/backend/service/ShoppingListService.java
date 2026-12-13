package com.smartpantry.backend.service;

import com.smartpantry.backend.model.ShoppingItem;
import com.smartpantry.backend.repository.ShoppingListRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Handles shopping list CRUD operations, purchase status updates, and item counts.
 * Delegates database persistence to ShoppingListRepository (JDBC).
 */
@Service
public class ShoppingListService {

    private final ShoppingListRepository shoppingListRepository;

    public ShoppingListService(ShoppingListRepository shoppingListRepository) {
        this.shoppingListRepository = shoppingListRepository;
    }

    public ShoppingItem addShoppingItem(ShoppingItem item) {
        return shoppingListRepository.save(item);
    }

    public List<ShoppingItem> getAllShoppingItems() {
        return shoppingListRepository.findAll();
    }

    public ShoppingItem getShoppingItemById(Long id) {
        return shoppingListRepository.findById(id);
    }

    public ShoppingItem updateShoppingItem(Long id, ShoppingItem updatedItem) {
        return shoppingListRepository.update(id, updatedItem);
    }

    public boolean deleteShoppingItem(Long id) {
        return shoppingListRepository.deleteById(id);
    }

    public ShoppingItem markAsPurchased(Long id, boolean purchased) {
        return shoppingListRepository.updatePurchased(id, purchased);
    }

    public ShoppingItem markAsPurchased(Long id) {
        return markAsPurchased(id, true);
    }

    public int getTotalCount() {
        return shoppingListRepository.countAll();
    }

    public int getPendingCount() {
        return shoppingListRepository.countByPurchased(false);
    }

    public int getPurchasedCount() {
        return shoppingListRepository.countByPurchased(true);
    }
}
