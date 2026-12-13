package com.smartpantry.backend.service;

import com.smartpantry.backend.model.ExpiryStatus;
import com.smartpantry.backend.model.FoodItem;
import com.smartpantry.backend.repository.PantryRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Handles pantry inventory CRUD operations, search/filter, and expiry tracking logic.
 * Delegates database persistence to PantryRepository (JDBC).
 */
@Service
public class PantryService {

    private final PantryRepository pantryRepository;

    public PantryService(PantryRepository pantryRepository) {
        this.pantryRepository = pantryRepository;
    }

    // ---------------------- CRUD OPERATIONS ----------------------

    public FoodItem addFoodItem(FoodItem item) {
        return pantryRepository.save(item);
    }

    public List<FoodItem> getAllFoodItems() {
        return pantryRepository.findAll();
    }

    public FoodItem getFoodItemById(Long id) {
        return pantryRepository.findById(id);
    }

    public FoodItem updateFoodItem(Long id, FoodItem updatedItem) {
        return pantryRepository.update(id, updatedItem);
    }

    public boolean deleteFoodItem(Long id) {
        return pantryRepository.deleteById(id);
    }

    // ---------------------- SEARCH & FILTER ----------------------

    public List<FoodItem> searchByName(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return pantryRepository.findAll();
        }
        return pantryRepository.searchByName(keyword);
    }

    public List<FoodItem> filterByCategory(String category) {
        if (category == null || category.trim().isEmpty() || category.equalsIgnoreCase("all")) {
            return pantryRepository.findAll();
        }
        return pantryRepository.findByCategory(category);
    }

    // ---------------------- EXPIRY TRACKING LOGIC ----------------------

    // Calculates how many days are left from today until the item's expiry date
    public long calculateDaysRemaining(FoodItem item) {
        if (item == null || item.getExpiryDate() == null) {
            return 0;
        }
        return ChronoUnit.DAYS.between(LocalDate.now(), item.getExpiryDate());
    }

    // Determines whether an item is FRESH, EXPIRING_SOON (0-3 days), or EXPIRED
    public ExpiryStatus getExpiryStatus(FoodItem item) {
        long daysRemaining = calculateDaysRemaining(item);
        if (daysRemaining < 0) {
            return ExpiryStatus.EXPIRED;
        }
        if (daysRemaining <= 3) {
            return ExpiryStatus.EXPIRING_SOON;
        }
        return ExpiryStatus.FRESH;
    }

    public List<FoodItem> getFreshItems() {
        List<FoodItem> freshItems = new ArrayList<>();
        for (FoodItem item : pantryRepository.findAll()) {
            if (getExpiryStatus(item) == ExpiryStatus.FRESH) {
                freshItems.add(item);
            }
        }
        return freshItems;
    }

    public List<FoodItem> getExpiringSoonItems() {
        List<FoodItem> expiringSoon = new ArrayList<>();
        for (FoodItem item : pantryRepository.findAll()) {
            if (getExpiryStatus(item) == ExpiryStatus.EXPIRING_SOON) {
                expiringSoon.add(item);
            }
        }
        return expiringSoon;
    }

    public List<FoodItem> getExpiredItems() {
        List<FoodItem> expiredItems = new ArrayList<>();
        for (FoodItem item : pantryRepository.findAll()) {
            if (getExpiryStatus(item) == ExpiryStatus.EXPIRED) {
                expiredItems.add(item);
            }
        }
        return expiredItems;
    }

    // Returns all non-expired items sorted so the nearest expiry date comes first (Use First)
    public List<FoodItem> getUseFirstItems() {
        List<FoodItem> nonExpired = new ArrayList<>();
        for (FoodItem item : pantryRepository.findAll()) {
            if (calculateDaysRemaining(item) >= 0) {
                nonExpired.add(item);
            }
        }
        nonExpired.sort(Comparator.comparing(FoodItem::getExpiryDate));
        return nonExpired;
    }
}
