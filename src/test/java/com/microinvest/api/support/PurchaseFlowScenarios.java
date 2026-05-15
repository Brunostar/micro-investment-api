package com.microinvest.api.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public final class PurchaseFlowScenarios {

    private PurchaseFlowScenarios() {}

    public static void recordPurchaseEndToEnd(MockMvc mockMvc, ObjectMapper objectMapper) throws Exception {
        String email = "buyer-" + UUID.randomUUID() + "@example.com";
        String userBody = """
                {"email":"%s","name":"Buyer"}
                """.formatted(email);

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
