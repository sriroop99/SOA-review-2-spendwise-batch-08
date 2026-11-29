package com.klu.expenseservice.unit;

import com.klu.expenseservice.controller.ExpenseController;
import com.klu.expenseservice.entity.Expense;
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
 * UNIT TESTING (Level 3 Metric)
 * Component: ExpenseController & Repository Mocking
 * Tests business logic and CRUD methods in complete isolation.
 * =============================================================================
 */
@DisplayName("Unit Tests: Expense Service Business Logic")
public class ExpenseServiceUnitTest {

    private MockExpenseRepository mockRepo;
    private ExpenseController expenseController;

    private Expense sampleExpense1;
    private Expense sampleExpense2;

    @BeforeEach
    void setUp() {
        mockRepo = new MockExpenseRepository();
        expenseController = new ExpenseController(mockRepo.createProxy());

        sampleExpense1 = new Expense();
        sampleExpense1.setUsername("sriroop");
        sampleExpense1.setAmount(3450.00);
        sampleExpense1.setDescription("AWS Kubernetes Cluster Hosting Q1");
        sampleExpense1.setCategory("Cloud Infrastructure");
        sampleExpense1.setDate(LocalDate.of(2026, 11, 28));

        sampleExpense2 = new Expense();
        sampleExpense2.setUsername("employee1");
        sampleExpense2.setAmount(850.50);
        sampleExpense2.setDescription("Flight to Bangalore Tech Summit");
        sampleExpense2.setCategory("Travel & Accommodation");
        sampleExpense2.setDate(LocalDate.of(2026, 11, 25));
    }

    @Test
    @DisplayName("Unit Test [C]: Create Expense - Successfully saves and returns entity")
    void testCreateExpense_Success() {
        ResponseEntity<Expense> response = expenseController.addExpense(sampleExpense1);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo(1L);
        assertThat(response.getBody().getUsername()).isEqualTo("sriroop");
        assertThat(response.getBody().getAmount()).isEqualTo(3450.00);
    }

    @Test
    @DisplayName("Unit Test [R]: Read All Expenses - Returns complete list of claims")
    void testGetAllExpenses_Success() {
        mockRepo.seed(sampleExpense1);
        mockRepo.seed(sampleExpense2);

        ResponseEntity<List<Expense>> response = expenseController.getExpenses();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(2);
        assertThat(response.getBody().get(0).getUsername()).isEqualTo("sriroop");
        assertThat(response.getBody().get(1).getUsername()).isEqualTo("employee1");
    }

    @Test
    @DisplayName("Unit Test [R]: Read Expense by ID - Found returns 200 OK")
    void testGetExpenseById_Found() {
        mockRepo.seed(sampleExpense1);

        ResponseEntity<Expense> response = expenseController.getExpenseById(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getDescription()).isEqualTo("AWS Kubernetes Cluster Hosting Q1");
    }

    @Test
    @DisplayName("Unit Test [R]: Read Expense by ID - Not Found returns 404 NOT_FOUND")
    void testGetExpenseById_NotFound() {
        ResponseEntity<Expense> response = expenseController.getExpenseById(999L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @DisplayName("Unit Test [U]: Update Expense - Successfully updates fields")
    void testUpdateExpense_Success() {
        mockRepo.seed(sampleExpense1);

        Expense updatedDetails = new Expense();
        updatedDetails.setUsername("sriroop");
        updatedDetails.setAmount(3800.00);
        updatedDetails.setDescription("AWS Kubernetes + Datadog Monitoring");
        updatedDetails.setCategory("Cloud Infrastructure");
        updatedDetails.setDate(LocalDate.of(2026, 11, 28));

        ResponseEntity<Expense> response = expenseController.updateExpense(1L, updatedDetails);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getAmount()).isEqualTo(3800.00);
        assertThat(response.getBody().getDescription()).isEqualTo("AWS Kubernetes + Datadog Monitoring");
    }

    @Test
    @DisplayName("Unit Test [D]: Delete Expense - Deletes by ID when present")
    void testDeleteExpense_Success() {
        mockRepo.seed(sampleExpense1);

        ResponseEntity<String> response = expenseController.deleteExpense(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(expenseController.getExpenseById(1L).getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @DisplayName("Unit Test [D]: Delete Expense - Returns 404 when ID does not exist")
    void testDeleteExpense_NotFound() {
        ResponseEntity<String> response = expenseController.deleteExpense(999L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @DisplayName("Unit Test: Load Balancer Ping - Returns port metadata header")
    void testLoadBalancerPing() {
        ResponseEntity<Map<String, Object>> response = expenseController.pingLoadBalancer();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("service")).isEqualTo("EXPENSESERVICE");
        assertThat(response.getHeaders().getFirst("X-Served-By-Port")).isNotNull();
    }
}
