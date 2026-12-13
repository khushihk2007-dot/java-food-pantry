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

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class DashboardControllerTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void getDashboardReturnsAllPantryAndShoppingCounts() throws Exception {
        LocalDate today = LocalDate.now();

        // Add 1 fresh, 1 expiring soon, and 1 expired pantry item
        String[] pantryPayloads = {
            """
            {"name":"Brown Rice","category":"Grain","quantity":2,"unit":"kg","purchaseDate":"%s","expiryDate":"%s"}
            """.formatted(today, today.plusDays(15)),
            """
            {"name":"Whole Milk","category":"Dairy","quantity":1,"unit":"litre","purchaseDate":"%s","expiryDate":"%s"}
            """.formatted(today, today.plusDays(2)),
            """
            {"name":"Old Yogurt","category":"Dairy","quantity":1,"unit":"packets","purchaseDate":"%s","expiryDate":"%s"}
            """.formatted(today.minusDays(10), today.minusDays(1))
        };

        for (String payload : pantryPayloads) {
            mockMvc.perform(post("/api/pantry")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(payload))
                .andExpect(status().isCreated());
        }

        // Add 1 purchased and 2 pending shopping items
        String[] shoppingPayloads = {
            """
            {"name":"Butter","quantity":200,"unit":"g","purchased":true}
            """,
            """
            {"name":"Garlic","quantity":1,"unit":"packets","purchased":false}
            """,
            """
            {"name":"Olive Oil","quantity":1,"unit":"litre"}
            """
        };

        for (String payload : shoppingPayloads) {
            mockMvc.perform(post("/api/shopping")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(payload))
                .andExpect(status().isCreated());
        }

        mockMvc.perform(get("/api/dashboard"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalPantryItems").value(3))
            .andExpect(jsonPath("$.freshItems").value(1))
            .andExpect(jsonPath("$.expiringSoonItems").value(1))
            .andExpect(jsonPath("$.expiredItems").value(1))
            .andExpect(jsonPath("$.totalShoppingItems").value(3))
            .andExpect(jsonPath("$.purchasedShoppingItems").value(1))
            .andExpect(jsonPath("$.pendingShoppingItems").value(2));
    }
}
