package com.smartpantry.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Simple database health endpoint to verify PostgreSQL connectivity
 * and confirm required tables exist without exposing credentials.
 */
@RestController
@RequestMapping("/api/db-check")
public class DbCheckController {

    private final DataSource dataSource;

    public DbCheckController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // GET /api/db-check -> runs SELECT 1 and checks food_items & shopping_items in information_schema
    @GetMapping
    public ResponseEntity<Map<String, Object>> checkDatabaseHealth() {
        Map<String, Object> result = new LinkedHashMap<>();

        try (Connection conn = dataSource.getConnection()) {
            // 1. Verify database connection with SELECT 1
            int selectOneValue = 0;
            try (PreparedStatement stmt = conn.prepareStatement("SELECT 1");
                 ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    selectOneValue = rs.getInt(1);
                }
            }

            // 2. Check whether food_items and shopping_items exist in public schema
            Set<String> foundTables = new HashSet<>();
            String tableCheckSql = "SELECT LOWER(table_name) FROM information_schema.tables "
                                 + "WHERE LOWER(table_schema) = 'public' "
                                 + "AND LOWER(table_name) IN ('food_items', 'shopping_items')";

            try (PreparedStatement stmt = conn.prepareStatement(tableCheckSql);
                 ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    foundTables.add(rs.getString(1));
                }
            }

            boolean connected = (selectOneValue == 1);
            boolean foodTableExists = foundTables.contains("food_items");
            boolean shoppingTableExists = foundTables.contains("shopping_items");
            boolean allOk = connected && foodTableExists && shoppingTableExists;

            result.put("databaseConnected", connected);
            result.put("selectOneResult", selectOneValue);
            result.put("foodItemsTableExists", foodTableExists);
            result.put("shoppingItemsTableExists", shoppingTableExists);
            result.put("status", allOk ? "OK" : "TABLES_MISSING");

            return ResponseEntity.status(allOk ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE)
                .body(result);
        } catch (SQLException e) {
            result.put("databaseConnected", false);
            result.put("foodItemsTableExists", false);
            result.put("shoppingItemsTableExists", false);
            result.put("status", "ERROR");
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(result);
        }
    }
}
