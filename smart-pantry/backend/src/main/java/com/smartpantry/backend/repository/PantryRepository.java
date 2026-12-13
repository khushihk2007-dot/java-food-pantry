package com.smartpantry.backend.repository;

import com.smartpantry.backend.model.DairyItem;
import com.smartpantry.backend.model.FoodItem;
import com.smartpantry.backend.model.FruitItem;
import com.smartpantry.backend.model.GrainItem;
import com.smartpantry.backend.model.PackagedFoodItem;
import com.smartpantry.backend.model.VegetableItem;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC repository for storing and retrieving food items from PostgreSQL (Supabase).
 * Uses standard Connection, PreparedStatement, and ResultSet objects.
 */
@Repository
public class PantryRepository {

    private final DataSource dataSource;

    public PantryRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public FoodItem save(FoodItem item) {
        String sql = "INSERT INTO food_items (name, category, quantity, unit, purchase_date, expiry_date) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, new String[]{"id"})) {

            stmt.setString(1, item.getName());
            stmt.setString(2, item.getCategory());
            stmt.setDouble(3, item.getQuantity());
            stmt.setString(4, item.getUnit());
            stmt.setDate(5, Date.valueOf(item.getPurchaseDate()));
            stmt.setDate(6, Date.valueOf(item.getExpiryDate()));

            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    item.setId(keys.getLong(1));
                }
            }
            return item;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save food item to database.", e);
        }
    }

    public List<FoodItem> findAll() {
        String sql = "SELECT id, name, category, quantity, unit, purchase_date, expiry_date "
                   + "FROM food_items ORDER BY id";
        List<FoodItem> items = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                items.add(mapRow(rs));
            }
            return items;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load food items from database.", e);
        }
    }

    public FoodItem findById(Long id) {
        String sql = "SELECT id, name, category, quantity, unit, purchase_date, expiry_date "
                   + "FROM food_items WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find food item by ID: " + id, e);
        }
    }

    public FoodItem update(Long id, FoodItem updatedItem) {
        String sql = "UPDATE food_items "
                   + "SET name = ?, category = ?, quantity = ?, unit = ?, purchase_date = ?, expiry_date = ? "
                   + "WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, updatedItem.getName());
            stmt.setString(2, updatedItem.getCategory());
            stmt.setDouble(3, updatedItem.getQuantity());
            stmt.setString(4, updatedItem.getUnit());
            stmt.setDate(5, Date.valueOf(updatedItem.getPurchaseDate()));
            stmt.setDate(6, Date.valueOf(updatedItem.getExpiryDate()));
            stmt.setLong(7, id);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                return null;
            }
            return findById(id);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update food item with ID: " + id, e);
        }
    }

    public boolean deleteById(Long id) {
        String sql = "DELETE FROM food_items WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete food item with ID: " + id, e);
        }
    }

    public List<FoodItem> searchByName(String keyword) {
        String sql = "SELECT id, name, category, quantity, unit, purchase_date, expiry_date "
                   + "FROM food_items WHERE LOWER(name) LIKE ? ORDER BY id";
        List<FoodItem> items = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + keyword.trim().toLowerCase() + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    items.add(mapRow(rs));
                }
            }
            return items;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to search food items by name.", e);
        }
    }

    public List<FoodItem> findByCategory(String category) {
        String sql = "SELECT id, name, category, quantity, unit, purchase_date, expiry_date "
                   + "FROM food_items WHERE LOWER(category) = LOWER(?) ORDER BY id";
        List<FoodItem> items = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, category.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    items.add(mapRow(rs));
                }
            }
            return items;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to filter food items by category.", e);
        }
    }

    // Converts one database row into the matching FoodItem OOP subclass
    private FoodItem mapRow(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        String name = rs.getString("name");
        String category = rs.getString("category");
        double quantity = rs.getDouble("quantity");
        String unit = rs.getString("unit");
        LocalDate purchaseDate = rs.getDate("purchase_date").toLocalDate();
        LocalDate expiryDate = rs.getDate("expiry_date").toLocalDate();

        FoodItem item;
        switch (category.toLowerCase()) {
            case "dairy":
                item = new DairyItem(id, name, quantity, unit, purchaseDate, expiryDate);
                break;
            case "vegetable":
                item = new VegetableItem(id, name, quantity, unit, purchaseDate, expiryDate);
                break;
            case "fruit":
                item = new FruitItem(id, name, quantity, unit, purchaseDate, expiryDate);
                break;
            case "grain":
                item = new GrainItem(id, name, quantity, unit, purchaseDate, expiryDate);
                break;
            default:
                item = new PackagedFoodItem(id, name, quantity, unit, purchaseDate, expiryDate);
                item.setCategory(category);
                break;
        }
        return item;
    }
}
