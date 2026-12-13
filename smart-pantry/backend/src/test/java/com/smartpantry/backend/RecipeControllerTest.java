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
class RecipeControllerTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void getAllRecipesReturnsPredefinedRecipes() throws Exception {
        mockMvc.perform(get("/api/recipes"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(6))
            .andExpect(jsonPath("$[0].name").value("Vegetable Fried Rice"))
            .andExpect(jsonPath("$[0].requiredIngredients.length()").value(4))
            .andExpect(jsonPath("$[0].instructions.length()").value(4));
    }

    @Test
    void getRecipeSuggestionsMatchesCurrentPantryItems() throws Exception {
        LocalDate today = LocalDate.now();
        String[] items = {
            """
            {"name":"Banana","category":"Fruit","quantity":4,"unit":"pieces","purchaseDate":"%s","expiryDate":"%s"}
            """.formatted(today, today.plusDays(4)),
            """
            {"name":"Whole Milk","category":"Dairy","quantity":1,"unit":"litre","purchaseDate":"%s","expiryDate":"%s"}
            """.formatted(today, today.plusDays(2)),
            """
            {"name":"Greek Yogurt","category":"Dairy","quantity":1,"unit":"packets","purchaseDate":"%s","expiryDate":"%s"}
            """.formatted(today, today.plusDays(3))
        };

        for (String payload : items) {
            mockMvc.perform(post("/api/pantry")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(payload))
                .andExpect(status().isCreated());
        }

        mockMvc.perform(get("/api/recipes/suggestions"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(6))
            .andExpect(jsonPath("$[0].recipe.name").value("Banana Smoothie"))
            .andExpect(jsonPath("$[0].matchingPercentage").value(75))
            .andExpect(jsonPath("$[0].recipe.requiredIngredients.length()").value(4))
            .andExpect(jsonPath("$[0].availableIngredients.length()").value(3))
            .andExpect(jsonPath("$[0].missingIngredients[0]").value("Honey"));
    }
}
