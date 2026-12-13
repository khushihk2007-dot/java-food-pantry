package com.smartpantry.backend;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ValidationAndExceptionTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void pantryValidationRejectsInvalidFieldsAndDates() throws Exception {
        // 1. Empty food item name
        mockMvc.perform(post("/api/pantry")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"  ","category":"Dairy","quantity":1,"unit":"litre","purchaseDate":"2026-12-10","expiryDate":"2026-12-15"}
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("Food item name cannot be empty."));

        // 2. Zero, negative, and missing food quantity
        mockMvc.perform(post("/api/pantry")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"Milk","category":"Dairy","quantity":0,"unit":"litre","purchaseDate":"2026-12-10","expiryDate":"2026-12-15"}
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("Quantity must be greater than zero."));

        mockMvc.perform(post("/api/pantry")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"Milk","category":"Dairy","quantity":-2,"unit":"litre","purchaseDate":"2026-12-10","expiryDate":"2026-12-15"}
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("Quantity must be greater than zero."));

        mockMvc.perform(post("/api/pantry")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"Milk","category":"Dairy","unit":"litre","purchaseDate":"2026-12-10","expiryDate":"2026-12-15"}
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("Quantity must be greater than zero."));

        // 3. Invalid category
        mockMvc.perform(post("/api/pantry")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"Laptop","category":"Electronics","quantity":1,"unit":"pieces","purchaseDate":"2026-12-10","expiryDate":"2026-12-15"}
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("Category must be one of: Dairy, Vegetable, Fruit, Grain, Packaged Food, Other."));

        // 4. Purchase date after expiry date (POST and PUT)
        mockMvc.perform(post("/api/pantry")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"Milk","category":"Dairy","quantity":1,"unit":"litre","purchaseDate":"2026-12-20","expiryDate":"2026-12-15"}
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("Expiry date cannot be earlier than purchase date."));

        mockMvc.perform(put("/api/pantry/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"Milk","category":"Dairy","quantity":1,"unit":"litre","purchaseDate":"2026-12-20","expiryDate":"2026-12-15"}
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("Expiry date cannot be earlier than purchase date."));

        // 5. Invalid LocalDate format
        mockMvc.perform(post("/api/pantry")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"Milk","category":"Dairy","quantity":1,"unit":"litre","purchaseDate":"2026-13-45","expiryDate":"2026-12-15"}
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("Invalid date format. Please use YYYY-MM-DD."));
    }

    @Test
    void shoppingValidationAndNotFoundAndTypeMismatchReturnProperStatusAndJson() throws Exception {
        // 6. Empty shopping item name
        mockMvc.perform(post("/api/shopping")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":" ","quantity":1,"unit":"kg"}
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("Item name cannot be empty."));

        // 7. Negative and missing shopping quantity
        mockMvc.perform(post("/api/shopping")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"Rice","quantity":-1,"unit":"kg"}
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("Quantity must be greater than zero."));

        mockMvc.perform(post("/api/shopping")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"Rice","unit":"kg"}
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("Quantity must be greater than zero."));

        // 8. Nonexistent IDs return HTTP 404 across Pantry and Shopping endpoints
        mockMvc.perform(get("/api/pantry/999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.error").value("Food item not found with ID: 999"));

        mockMvc.perform(put("/api/pantry/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"Milk","category":"Dairy","quantity":1,"unit":"litre","purchaseDate":"2026-12-10","expiryDate":"2026-12-15"}
                    """))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.error").value("Food item not found with ID: 999"));

        mockMvc.perform(delete("/api/pantry/999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.error").value("Food item not found with ID: 999"));

        mockMvc.perform(put("/api/shopping/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"Rice","quantity":1,"unit":"kg"}
                    """))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.error").value("Shopping item not found with ID: 999"));

        mockMvc.perform(delete("/api/shopping/999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.error").value("Shopping item not found with ID: 999"));

        mockMvc.perform(patch("/api/shopping/999/purchased"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.error").value("Shopping item not found with ID: 999"));

        // 9. Invalid path variable type returns clean HTTP 400 JSON without stack trace
        mockMvc.perform(get("/api/pantry/abc"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("Invalid value for parameter 'id'."));

        // 10. Case-insensitive categories normalize to canonical schema values
        mockMvc.perform(post("/api/pantry")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"Olive Oil","category":"other","quantity":1,"unit":"litre","purchaseDate":"2026-12-10","expiryDate":"2026-12-20"}
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.category").value("Other"));

        mockMvc.perform(post("/api/pantry")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"Crackers","category":"packaged food","quantity":2,"unit":"packets","purchaseDate":"2026-12-10","expiryDate":"2026-12-25"}
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.category").value("Packaged Food"));
    }
}
