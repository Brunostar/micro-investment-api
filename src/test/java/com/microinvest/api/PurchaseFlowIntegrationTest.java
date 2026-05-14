package com.microinvest.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers(disabledWithoutDocker = true)
@ActiveProfiles("test")
@Transactional
class PurchaseFlowIntegrationTest {

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Purchase with round-up updates balances, ledger, and history atomically")
    void recordPurchaseEndToEnd() throws Exception {
        String userBody = """
                {"email":"buyer@example.com","name":"Buyer"}
                """;
        String userJson =
                mockMvc.perform(post("/api/v1/users").contentType(MediaType.APPLICATION_JSON).content(userBody))
                        .andExpect(status().isCreated())
                        .andReturn()
                        .getResponse()
                        .getContentAsString();
        long userId = objectMapper.readTree(userJson).path("id").asLong();

        String accountBody = """
                {"name":"Vacation","defaultAccount":true}
                """;
        String accountJson =
                mockMvc.perform(
                                post("/api/v1/users/{userId}/accounts", userId)
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(accountBody))
                        .andExpect(status().isCreated())
                        .andReturn()
                        .getResponse()
                        .getContentAsString();
        long accountId = objectMapper.readTree(accountJson).path("id").asLong();

        String purchaseBody = """
                {"purchaseAmount":3.50,"description":"Coffee"}
                """;
        String purchaseJson =
                mockMvc.perform(
                                post("/api/v1/users/{userId}/purchases", userId)
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(purchaseBody))
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString();

        JsonNode purchase = objectMapper.readTree(purchaseJson);
        assertThat(purchase.path("roundUpAmount").decimalValue()).isEqualByComparingTo("0.5");
        assertThat(purchase.path("newAccountBalance").decimalValue()).isEqualByComparingTo("0.5000");

        String balanceJson =
                mockMvc.perform(get("/api/v1/accounts/{accountId}/balance", accountId))
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString();
        assertThat(objectMapper.readTree(balanceJson).path("balance").decimalValue()).isEqualByComparingTo("0.5");

        String pageJson =
                mockMvc.perform(get("/api/v1/accounts/{accountId}/transactions", accountId).param("size", "10"))
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString();

        JsonNode page = objectMapper.readTree(pageJson);
        assertThat(page.path("totalElements").asInt()).isEqualTo(2);
    }
}
