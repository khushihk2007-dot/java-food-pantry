package com.smartpantry.backend.repository;

import com.smartpantry.backend.model.ShoppingItem;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC repository for storing and retrieving shopping list items from PostgreSQL (Supabase).
 */
@Repository
public class ShoppingListRepository {

    private final DataSource dataSource;

    public ShoppingListRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public ShoppingItem save(ShoppingItem item) {
        String sql = "INSERT INTO shopping_items (name, quantity, unit, purchased) VALUES (?, ?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, new String[]{"id"})) {

            stmt.setString(1, item.getName());
            stmt.setDouble(2, item.getQuantity());
            stmt.setString(3, item.getUnit());
            stmt.setBoolean(4, item.isPurchased());

            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    item.setId(keys.getLong(1));
                }
            }
            return item;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save shopping item to database.", e);
        }
    }

    public List<ShoppingItem> findAll() {
        String sql = "SELECT id, name, quantity, unit, purchased FROM shopping_items ORDER BY id";
        List<ShoppingItem> items = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                items.add(mapRow(rs));
            }
            return items;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load shopping items from database.", e);
        }
    }

    public ShoppingItem findById(Long id) {
        String sql = "SELECT id, name, quantity, unit, purchased FROM shopping_items WHERE id = ?";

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
            throw new RuntimeException("Failed to find shopping item with ID: " + id, e);
        }
    }

    public ShoppingItem update(Long id, ShoppingItem updatedItem) {
        String sql = "UPDATE shopping_items SET name = ?, quantity = ?, unit = ?, purchased = ? WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, updatedItem.getName());
            stmt.setDouble(2, updatedItem.getQuantity());
            stmt.setString(3, updatedItem.getUnit());
            stmt.setBoolean(4, updatedItem.isPurchased());
            stmt.setLong(5, id);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                return null;
            }
            return findById(id);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update shopping item with ID: " + id, e);
        }
    }

    public boolean deleteById(Long id) {
        String sql = "DELETE FROM shopping_items WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete shopping item with ID: " + id, e);
        }
    }

    public ShoppingItem updatePurchased(Long id, boolean purchased) {
        String sql = "UPDATE shopping_items SET purchased = ? WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setBoolean(1, purchased);
            stmt.setLong(2, id);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                return null;
            }
            return findById(id);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update purchased status for ID: " + id, e);
        }
    }

    public int countAll() {
        String sql = "SELECT COUNT(*) FROM shopping_items";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to count shopping items.", e);
        }
    }

    public int countByPurchased(boolean purchased) {
        String sql = "SELECT COUNT(*) FROM shopping_items WHERE purchased = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBoolean(1, purchased);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to count shopping items by status.", e);
        }
    }

    private ShoppingItem mapRow(ResultSet rs) throws SQLException {
        return new ShoppingItem(
            rs.getLong("id"),
            rs.getString("name"),
            rs.getDouble("quantity"),
            rs.getString("unit"),
            rs.getBoolean("purchased")
        );
    }
}
