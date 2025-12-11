package com.example.zipkin.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import org.junit.jupiter.api.Assertions;
import tools.jackson.databind.JsonNode;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class CurrencyControllerIT {

    @Autowired
    private MockMvc mockMvc;

    private final tools.jackson.databind.ObjectMapper objectMapper = new tools.jackson.databind.ObjectMapper();

    @BeforeEach
    void setUp() {
    }

    @Test
    void shouldReturnListOfCurrencies() throws Exception {
        mockMvc.perform(get("/api/v1/currency").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(12)));
    }

    @Test
    void shouldReturnCurrencyByCode() throws Exception {
        mockMvc.perform(get("/api/v1/currency/USD").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is("USD")));
    }

    @Test
    void shouldCreateCurrency() throws Exception {
        String json = "{ \"code\": \"COD\", \"name\": \"Test Currency\", \"symbol\": \"T\" }";

        mockMvc.perform(post("/api/v1/currency")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is("COD")))
                .andExpect(jsonPath("$.name", is("Test Currency")));
    }

    @Test
    void shouldUpdateCurrency() throws Exception {
        // Create a new currency first
        String jsonCreate = "{ \"code\": \"UPD\", \"name\": \"UpdateMe\", \"symbol\": \"U\" }";

        String response = mockMvc.perform(post("/api/v1/currency")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonCreate))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        JsonNode node = objectMapper.readTree(response);
        Assertions.assertNotNull(node.get("id"), "Response must contain id");
        Long id = node.get("id").asLong();

        // Build update JSON with id
        String jsonUpdate = String.format("{ \"id\": %d, \"code\": \"UPD\", \"name\": \"UpdatedName\", \"symbol\": \"U\" }", id);

        mockMvc.perform(put("/api/v1/currency")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonUpdate))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(id.intValue())))
                .andExpect(jsonPath("$.name", is("UpdatedName")));
    }
}
