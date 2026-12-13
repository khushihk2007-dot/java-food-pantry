package com.smartpantry.backend;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class DbCheckControllerTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void dbCheckVerifiesSelectOneAndBothTablesWithoutExposingCredentials() throws Exception {
        mockMvc.perform(get("/api/db-check"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.databaseConnected").value(true))
            .andExpect(jsonPath("$.selectOneResult").value(1))
            .andExpect(jsonPath("$.foodItemsTableExists").value(true))
            .andExpect(jsonPath("$.shoppingItemsTableExists").value(true))
            .andExpect(jsonPath("$.status").value("OK"))
            .andExpect(content().string(not(containsString("jdbc:"))))
            .andExpect(content().string(not(containsString("password"))));
    }
}
