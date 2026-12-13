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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class PantryControllerTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void pantryCrudAndSearchEndpointsWork() throws Exception {
        // 1. Initially empty
        mockMvc.perform(get("/api/pantry"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(0));

        // 2. POST /api/pantry creates Whole Milk
        String milkJson = """
            {
              "name": "Whole Milk",
              "category": "Dairy",
              "quantity": 1,
              "unit": "litre",
              "purchaseDate": "2026-12-10",
              "expiryDate": "2026-12-13"
            }
            """;

        mockMvc.perform(post("/api/pantry")
                .contentType(MediaType.APPLICATION_JSON)
                .content(milkJson))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.name").value("Whole Milk"))
            .andExpect(jsonPath("$.category").value("Dairy"))
            .andExpect(jsonPath("$.storageTip").exists());

        // 3. GET /api/pantry/{id}
        mockMvc.perform(get("/api/pantry/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Whole Milk"));

        // 4. GET /api/pantry/search?name=milk
        mockMvc.perform(get("/api/pantry/search").param("name", "milk"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].name").value("Whole Milk"));

        // 5. PUT /api/pantry/{id}
        String updatedJson = """
            {
              "name": "Low-Fat Milk",
              "category": "Dairy",
              "quantity": 2,
              "unit": "litre",
              "purchaseDate": "2026-12-10",
              "expiryDate": "2026-12-15"
            }
            """;

        mockMvc.perform(put("/api/pantry/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(updatedJson))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Low-Fat Milk"))
            .andExpect(jsonPath("$.quantity").value(2.0));

        // 6. DELETE /api/pantry/{id}
        mockMvc.perform(delete("/api/pantry/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.message").value("Food item deleted successfully."));

        // 7. Missing item returns 404
        mockMvc.perform(get("/api/pantry/1"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.error").value("Food item not found with ID: 1"));
    }

    @Test
    void invalidInputsReturnBadRequest() throws Exception {
        String emptyNameJson = """
            {
              "name": "",
              "category": "Dairy",
              "quantity": 1,
              "unit": "litre",
              "purchaseDate": "2026-12-10",
              "expiryDate": "2026-12-13"
            }
            """;

        mockMvc.perform(post("/api/pantry")
                .contentType(MediaType.APPLICATION_JSON)
                .content(emptyNameJson))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("Food item name cannot be empty."));

        String badDatesJson = """
            {
              "name": "Milk",
              "category": "Dairy",
              "quantity": 1,
              "unit": "litre",
              "purchaseDate": "2026-12-15",
              "expiryDate": "2026-12-10"
            }
            """;

        mockMvc.perform(post("/api/pantry")
                .contentType(MediaType.APPLICATION_JSON)
                .content(badDatesJson))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("Expiry date cannot be earlier than purchase date."));
    }

    @Test
    void expiryEndpointsReturnFreshExpiringSoonExpiredAndUseFirstItems() throws Exception {
        LocalDate today = LocalDate.now();

        String expiredItem = """
            {
              "name": "Old Yogurt",
              "category": "Dairy",
              "quantity": 1,
              "unit": "packets",
              "purchaseDate": "%s",
              "expiryDate": "%s"
            }
            """.formatted(today.minusDays(10), today.minusDays(2));

        String expiringTodayItem = """
            {
              "name": "Bread",
              "category": "Other",
              "quantity": 1,
              "unit": "packets",
              "purchaseDate": "%s",
              "expiryDate": "%s"
            }
            """.formatted(today.minusDays(3), today);

        String expiringSoonItem = """
            {
              "name": "Fresh Milk",
              "category": "Dairy",
              "quantity": 1,
              "unit": "litre",
              "purchaseDate": "%s",
              "expiryDate": "%s"
            }
            """.formatted(today, today.plusDays(2));

        String freshItem = """
            {
              "name": "Brown Rice",
              "category": "Grain",
              "quantity": 2,
              "unit": "kg",
              "purchaseDate": "%s",
              "expiryDate": "%s"
            }
            """.formatted(today, today.plusDays(10));

        for (String payload : new String[]{expiredItem, expiringTodayItem, expiringSoonItem, freshItem}) {
            mockMvc.perform(post("/api/pantry")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(payload))
                .andExpect(status().isCreated());
        }

        // 1. Fresh items (> 3 days remaining) -> Brown Rice
        mockMvc.perform(get("/api/pantry/expiry/fresh"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].name").value("Brown Rice"));

        // 2. Expiring soon items (0-3 days remaining) -> Bread, Fresh Milk
        mockMvc.perform(get("/api/pantry/expiry/expiring-soon"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2));

        // 3. Expired items (< 0 days remaining) -> Old Yogurt
        mockMvc.perform(get("/api/pantry/expiry/expired"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].name").value("Old Yogurt"));

        // 4. Use First -> non-expired sorted nearest expiry first: Bread, Fresh Milk, Brown Rice
        mockMvc.perform(get("/api/pantry/expiry/use-first"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(3))
            .andExpect(jsonPath("$[0].name").value("Bread"))
            .andExpect(jsonPath("$[1].name").value("Fresh Milk"))
            .andExpect(jsonPath("$[2].name").value("Brown Rice"));
    }
}
