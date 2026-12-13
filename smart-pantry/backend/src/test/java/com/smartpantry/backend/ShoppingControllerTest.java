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
class ShoppingControllerTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void shoppingCrudPurchasedAndCountsWork() throws Exception {
        // 1. Initially empty
        mockMvc.perform(get("/api/shopping"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(0));

        // 2. POST /api/shopping adds two items
        mockMvc.perform(post("/api/shopping")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"Olive Oil","quantity":1,"unit":"litre","purchased":false}
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.name").value("Olive Oil"));

        mockMvc.perform(post("/api/shopping")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"Garlic","quantity":2,"unit":"packets","purchased":false}
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(2));

        // 3. PATCH /api/shopping/{id}/purchased marks item 1 purchased, then unpurchased
        mockMvc.perform(patch("/api/shopping/1/purchased")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"purchased":true}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.purchased").value(true));

        // 4. GET /api/shopping/counts -> total: 2, purchased: 1, pending: 1
        mockMvc.perform(get("/api/shopping/counts"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.total").value(2))
            .andExpect(jsonPath("$.purchased").value(1))
            .andExpect(jsonPath("$.pending").value(1));

        // Toggle back to false with ?purchased=false
        mockMvc.perform(patch("/api/shopping/1/purchased").param("purchased", "false"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.purchased").value(false));

        // 5. PUT /api/shopping/{id} updates item
        mockMvc.perform(put("/api/shopping/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"Extra Virgin Olive Oil","quantity":2,"unit":"litre","purchased":false}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Extra Virgin Olive Oil"))
            .andExpect(jsonPath("$.quantity").value(2.0));

        // 6. DELETE /api/shopping/{id}
        mockMvc.perform(delete("/api/shopping/2"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.message").value("Shopping item deleted successfully."));

        mockMvc.perform(get("/api/shopping/counts"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.total").value(1))
            .andExpect(jsonPath("$.purchased").value(0))
            .andExpect(jsonPath("$.pending").value(1));
    }

    @Test
    void invalidInputAndMissingIdReturnProperStatusCodes() throws Exception {
        mockMvc.perform(post("/api/shopping")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"","quantity":1,"unit":"kg"}
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("Item name cannot be empty."));

        mockMvc.perform(post("/api/shopping")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"Rice","quantity":0,"unit":"kg"}
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("Quantity must be greater than zero."));

        mockMvc.perform(patch("/api/shopping/999/purchased"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.error").value("Shopping item not found with ID: 999"));

        mockMvc.perform(delete("/api/shopping/999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.error").value("Shopping item not found with ID: 999"));
    }
}
