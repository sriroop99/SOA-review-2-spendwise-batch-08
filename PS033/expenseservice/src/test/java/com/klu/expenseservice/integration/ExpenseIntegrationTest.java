package com.klu.expenseservice.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.klu.expenseservice.controller.ExpenseController;
import com.klu.expenseservice.entity.Expense;
import com.klu.expenseservice.unit.MockExpenseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * =============================================================================
 * INTEGRATION TESTING (Level 2 Metric)
 * Component: Full Controller Pipeline & JSON Serialization Integration
 * Tests request payload processing, Jackson serialization/deserialization,
 * HTTP status codes, and response headers across the microservice boundary.
 * =============================================================================
 */
@DisplayName("Integration Tests: Expense HTTP Controller Endpoints")
public class ExpenseIntegrationTest {

    private ObjectMapper objectMapper;
    private MockExpenseRepository mockRepo;
    private ExpenseController expenseController;

    private Expense testExpense;

    @BeforeEach
    void setUp() {
        mockRepo = new MockExpenseRepository();
        expenseController = new ExpenseController(mockRepo.createProxy());

        objectMapper = new ObjectMapper();
        objectMapper.findAndRegisterModules();
        objectMapper.disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        testExpense = new Expense();
        testExpense.setUsername("sriroop");
        testExpense.setAmount(3450.00);
        testExpense.setDescription("AWS Production Kubernetes Cluster Hosting Q1");
        testExpense.setCategory("Cloud Infrastructure");
        testExpense.setDate(LocalDate.of(2026, 11, 28));
    }

    @Test
    @DisplayName("Integration Test [POST /expenses]: Submit Claim - Serializes & Returns 200 OK")
    void testPostExpenseEndpoint() throws Exception {
        // 1. Simulate JSON payload received over HTTP
        String jsonPayload = objectMapper.writeValueAsString(testExpense);
        Expense deserializedRequest = objectMapper.readValue(jsonPayload, Expense.class);

        // 2. Invoke controller endpoint
        ResponseEntity<Expense> response = expenseController.addExpense(deserializedRequest);

        // 3. Verify HTTP response code & serialized body
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();

        String responseJson = objectMapper.writeValueAsString(response.getBody());
        JsonNode jsonNode = objectMapper.readTree(responseJson);

        assertThat(jsonNode.get("id").asLong()).isEqualTo(1L);
        assertThat(jsonNode.get("username").asText()).isEqualTo("sriroop");
        assertThat(jsonNode.get("amount").asDouble()).isEqualTo(3450.00);
        assertThat(jsonNode.get("category").asText()).isEqualTo("Cloud Infrastructure");
    }

    @Test
    @DisplayName("Integration Test [GET /expenses]: Fetch All - Returns 200 OK & JSON Array")
    void testGetAllExpensesEndpoint() throws Exception {
        mockRepo.seed(testExpense);

        ResponseEntity<List<Expense>> response = expenseController.getExpenses();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(1);

        String jsonArray = objectMapper.writeValueAsString(response.getBody());
        JsonNode root = objectMapper.readTree(jsonArray);

        assertThat(root.isArray()).isTrue();
        assertThat(root.get(0).get("username").asText()).isEqualTo("sriroop");
    }

    @Test
    @DisplayName("Integration Test [GET /expenses/{id}]: Fetch by ID - Returns 200 OK")
    void testGetExpenseByIdEndpoint() {
        mockRepo.seed(testExpense);

        ResponseEntity<Expense> response = expenseController.getExpenseById(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getDescription()).isEqualTo("AWS Production Kubernetes Cluster Hosting Q1");
    }

    @Test
    @DisplayName("Integration Test [PUT /expenses/{id}]: Modify Claim - Returns 200 OK & Updated Body")
    void testPutExpenseEndpoint() throws Exception {
        mockRepo.seed(testExpense);

        Expense updatePayload = new Expense();
        updatePayload.setUsername("sriroop");
        updatePayload.setAmount(3800.00);
        updatePayload.setDescription("AWS Kubernetes + Datadog Monitoring");
        updatePayload.setCategory("Cloud Infrastructure");
        updatePayload.setDate(LocalDate.of(2026, 11, 28));

        ResponseEntity<Expense> response = expenseController.updateExpense(1L, updatePayload);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getAmount()).isEqualTo(3800.00);
    }

    @Test
    @DisplayName("Integration Test [DELETE /expenses/{id}]: Remove Claim - Returns 200 OK")
    void testDeleteExpenseEndpoint() {
        mockRepo.seed(testExpense);

        ResponseEntity<String> response = expenseController.deleteExpense(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(expenseController.getExpenseById(1L).getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @DisplayName("Integration Test [GET /expenses/loadbalancer-ping]: Ping - Returns Header X-Served-By-Port")
    void testLoadBalancerPingEndpoint() {
        ResponseEntity<Map<String, Object>> response = expenseController.pingLoadBalancer();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getHeaders().getFirst("X-Served-By-Port")).isNotNull();
        assertThat(response.getBody().get("service")).isEqualTo("EXPENSESERVICE");
    }
}
