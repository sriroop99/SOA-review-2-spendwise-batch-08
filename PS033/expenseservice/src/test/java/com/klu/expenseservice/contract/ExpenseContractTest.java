package com.klu.expenseservice.contract;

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
 * CONTRACT TESTING (Level 1 Metric - Highest Distinction)
 * Component: Inter-Service API Schema Contract Verification
 * Validates Producer-Consumer API contracts between ExpenseService (Producer)
 * and ReportService / API Gateway (Consumers). Ensures strict adherence to
 * JSON field schemas, data types, header contracts, and status code specifications.
 * =============================================================================
 */
@DisplayName("Contract Tests: Producer-Consumer API Schema Contracts")
public class ExpenseContractTest {

    private ObjectMapper objectMapper;
    private MockExpenseRepository mockRepo;
    private ExpenseController expenseController;

    private Expense contractExpense;

    @BeforeEach
    void setUp() {
        mockRepo = new MockExpenseRepository();
        expenseController = new ExpenseController(mockRepo.createProxy());

        objectMapper = new ObjectMapper();
        objectMapper.findAndRegisterModules();
        objectMapper.disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        contractExpense = new Expense();
        contractExpense.setUsername("sriroop");
        contractExpense.setAmount(3450.00);
        contractExpense.setDescription("AWS Production Kubernetes Cluster Hosting Q1");
        contractExpense.setCategory("Cloud Infrastructure");
        contractExpense.setDate(LocalDate.of(2026, 11, 28));
    }

    @Test
    @DisplayName("Contract Test 1: GET /expenses matches ReportService Consumer JSON Schema Contract")
    void testExpenseConsumerContract_AllRequiredFieldsPresentWithCorrectTypes() throws Exception {
        mockRepo.seed(contractExpense);

        ResponseEntity<List<Expense>> response = expenseController.getExpenses();
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

        String responseBody = objectMapper.writeValueAsString(response.getBody());
        JsonNode rootNode = objectMapper.readTree(responseBody);

        assertThat(rootNode.isArray()).isTrue();
        assertThat(rootNode.size()).isGreaterThanOrEqualTo(1);

        JsonNode firstElement = rootNode.get(0);

        // Contract Schema Field 1: 'id' must exist and be numeric integer/long
        assertThat(firstElement.hasNonNull("id"))
                .as("Contract Violation: 'id' field is required by ReportService").isTrue();
        assertThat(firstElement.get("id").isNumber()).isTrue();

        // Contract Schema Field 2: 'username' must exist and be text
        assertThat(firstElement.hasNonNull("username"))
                .as("Contract Violation: 'username' field is required").isTrue();
        assertThat(firstElement.get("username").isTextual()).isTrue();

        // Contract Schema Field 3: 'amount' must exist and be a floating-point/double number
        assertThat(firstElement.hasNonNull("amount"))
                .as("Contract Violation: 'amount' field is required for financial calculations").isTrue();
        assertThat(firstElement.get("amount").isDouble() || firstElement.get("amount").isNumber()).isTrue();

        // Contract Schema Field 4: 'category' must exist and be text
        assertThat(firstElement.hasNonNull("category"))
                .as("Contract Violation: 'category' field is required for categorization").isTrue();
        assertThat(firstElement.get("category").isTextual()).isTrue();

        // Contract Schema Field 5: 'date' must exist and follow ISO-8601 date format (YYYY-MM-DD)
        assertThat(firstElement.hasNonNull("date"))
                .as("Contract Violation: 'date' field is required for reconciliation").isTrue();
        assertThat(firstElement.get("date").asText()).matches("^\\d{4}-\\d{2}-\\d{2}$");
    }

    @Test
    @DisplayName("Contract Test 2: HTTP Headers Contract - Produces valid diagnostic port header")
    void testExpenseContract_HttpHeadersContract() {
        ResponseEntity<Map<String, Object>> response = expenseController.pingLoadBalancer();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getHeaders().getFirst("X-Served-By-Port")).isNotNull();
    }

    @Test
    @DisplayName("Contract Test 3: Load Balancing Diagnostic Header Contract")
    void testExpenseContract_LoadBalancerDiagnosticHeaderContract() {
        ResponseEntity<Map<String, Object>> response = expenseController.pingLoadBalancer();

        assertThat(response.getBody().containsKey("service")).isTrue();
        assertThat(response.getBody().get("service")).isEqualTo("EXPENSESERVICE");
        assertThat(response.getBody().containsKey("loadBalancerRoute")).isTrue();
        assertThat(response.getBody().get("loadBalancerRoute")).isEqualTo("lb://EXPENSESERVICE");
    }

    @Test
    @DisplayName("Contract Test 4: Resource Not Found Protocol Contract - Returns 404 for missing IDs")
    void testExpenseContract_NotFoundProtocolContract() {
        ResponseEntity<Expense> response = expenseController.getExpenseById(9999L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
