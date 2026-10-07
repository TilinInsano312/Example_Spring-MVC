package com.example.supermarket;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Testcontainers(disabledWithoutDocker = true)
class SupermarketIntegrationTest {
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine");

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("app.jwt.secret", () -> "integration-test-secret-that-is-at-least-32-bytes");
        registry.add("ADMIN_EMAIL", () -> "admin@example.com");
        registry.add("ADMIN_PASSWORD", () -> "admin-password-123");
    }

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired JwtDecoder jwtDecoder;

    @Test
    void customerCanPurchaseAndCannotOversellOrReadOtherOrders() throws Exception {
        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("email", "customer@example.com", "password", "customer-password-123"))))
            .andExpect(status().isCreated());
        String customerToken = login("customer@example.com", "customer-password-123");
        Integer customerId = ((Number) jwtDecoder.decode(customerToken).getClaim("userId")).intValue();
        assertThat(customerId).isPositive();
        String adminToken = login("admin@example.com", "admin-password-123");

        mvc.perform(get("/api/v1/products")).andExpect(status().isOk());
        mvc.perform(get("/api/v1/products").param("size", "0"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("BAD_REQUEST"));
        mvc.perform(get("/api/v1/cart")).andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
        mvc.perform(post("/api/v1/admin/categories").header("Authorization", bearer(customerToken))
                .contentType(MediaType.APPLICATION_JSON).content(body(Map.of("name", "Lácteos"))))
            .andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("FORBIDDEN"));

        String categoryJson = mvc.perform(post("/api/v1/admin/categories").header("Authorization", bearer(adminToken))
                .contentType(MediaType.APPLICATION_JSON).content(body(Map.of("name", "Lácteos"))))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        int categoryId = json.readTree(categoryJson).get("id").asInt();
        mvc.perform(post("/api/v1/admin/products").header("Authorization", bearer(adminToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("categoryId", categoryId, "name", "Sin stock", "price", 2.50))))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        String productJson = mvc.perform(post("/api/v1/admin/products").header("Authorization", bearer(adminToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("categoryId", categoryId, "name", "Leche", "price", 2.50, "stock", 3))))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        int productId = json.readTree(productJson).get("id").asInt();
        mvc.perform(get("/api/v1/products")).andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].id").value(productId))
            .andExpect(jsonPath("$.totalElements").value(1));

        mvc.perform(post("/api/v1/cart/items").header("Authorization", bearer(customerToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("productId", productId, "quantity", 2))))
            .andExpect(status().isOk()).andExpect(jsonPath("$.estimatedTotal").value(5.0));
        String orderJson = mvc.perform(post("/api/v1/orders").header("Authorization", bearer(customerToken)))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.total").value(5.0))
            .andExpect(jsonPath("$.items[0].unitPrice").value(2.5))
            .andReturn().getResponse().getContentAsString();
        int orderId = json.readTree(orderJson).get("id").asInt();
        mvc.perform(get("/api/v1/products/{id}", productId)).andExpect(status().isOk())
            .andExpect(jsonPath("$.stock").value(1));

        mvc.perform(post("/api/v1/cart/items").header("Authorization", bearer(customerToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("productId", productId, "quantity", 2))))
            .andExpect(status().isOk());
        mvc.perform(post("/api/v1/orders").header("Authorization", bearer(customerToken)))
            .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("INSUFFICIENT_STOCK"));
        mvc.perform(get("/api/v1/cart").header("Authorization", bearer(customerToken)))
            .andExpect(jsonPath("$.items[0].quantity").value(2));
        mvc.perform(get("/api/v1/products/{id}", productId)).andExpect(jsonPath("$.stock").value(1));

        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("email", "other@example.com", "password", "other-password-123"))))
            .andExpect(status().isCreated());
        String otherToken = login("other@example.com", "other-password-123");
        mvc.perform(get("/api/v1/orders/{id}", orderId).header("Authorization", bearer(otherToken)))
            .andExpect(status().isNotFound());
        mvc.perform(post("/api/v1/cart/items").header("Authorization", bearer(otherToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("userId", customerId, "productId", productId, "quantity", 1))))
            .andExpect(status().isOk()).andExpect(jsonPath("$.items[0].quantity").value(1));
        mvc.perform(get("/api/v1/cart").header("Authorization", bearer(customerToken)))
            .andExpect(status().isOk()).andExpect(jsonPath("$.items[0].quantity").value(2));
    }

    private String login(String email, String password) throws Exception {
        String response = mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("email", email, "password", password))))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return json.readTree(response).get("accessToken").asText();
    }

    private String body(Object value) throws Exception { return json.writeValueAsString(value); }
    private String bearer(String token) { return "Bearer " + token; }
}
