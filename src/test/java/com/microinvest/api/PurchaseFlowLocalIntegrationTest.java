package com.microinvest.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.microinvest.api.support.LocalPostgresAvailability;
import com.microinvest.api.support.PurchaseFlowScenarios;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIf;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration test against Docker Compose Postgres (no Testcontainers / docker.sock required).
 * Start the database first: {@code docker compose up -d}
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"test", "integration-local"})
@Transactional
@EnabledIf("com.microinvest.api.support.LocalPostgresAvailability#isAvailable")
class PurchaseFlowLocalIntegrationTest {

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", LocalPostgresAvailability::jdbcUrl);
        registry.add("spring.datasource.username", LocalPostgresAvailability::username);
        registry.add("spring.datasource.password", LocalPostgresAvailability::password);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Purchase with round-up (Compose Postgres on localhost:15432)")
    void recordPurchaseEndToEnd() throws Exception {
        PurchaseFlowScenarios.recordPurchaseEndToEnd(mockMvc, objectMapper);
    }
}
