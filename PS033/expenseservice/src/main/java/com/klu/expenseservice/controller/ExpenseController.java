package com.klu.expenseservice.controller;

import com.klu.expenseservice.entity.Expense;
import com.klu.expenseservice.repository.ExpenseRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/expenses")
public class ExpenseController {

    private final ExpenseRepository expenseRepository;

    @Value("${server.port:8082}")
    private String serverPort = "8082";

    public ExpenseController(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    /**
     * Load Balancer Verification Endpoint
     * Demonstrates Section 3 Assessment Criteria: Verifies which Expense Service instance handled the request.
     */
    @GetMapping("/loadbalancer-ping")
    public ResponseEntity<Map<String, Object>> pingLoadBalancer() {
        Map<String, Object> info = new HashMap<>();
        info.put("service", "EXPENSESERVICE");
        info.put("instancePort", serverPort);
        info.put("loadBalancerRoute", "lb://EXPENSESERVICE");
        info.put("algorithm", "Spring Cloud LoadBalancer (Round-Robin)");
        info.put("status", "ACTIVE_HEALTHY");
        info.put("timestamp", System.currentTimeMillis());

        return ResponseEntity.ok()
                .header("X-Served-By-Port", serverPort)
                .body(info);
    }

    // 1. CREATE: Add new expense claim
    @PostMapping
    public ResponseEntity<Expense> addExpense(@RequestBody Expense expense) {
        Expense saved = expenseRepository.save(expense);
        return ResponseEntity.ok()
                .header("X-Served-By-Port", serverPort)
                .body(saved);
    }

    // 2. READ ALL: Fetch all expense claims
    @GetMapping
    public ResponseEntity<List<Expense>> getExpenses() {
        List<Expense> list = expenseRepository.findAll();
        return ResponseEntity.ok()
                .header("X-Served-By-Port", serverPort)
                .body(list);
    }

    // 3. READ ONE: Fetch single expense claim by ID
    @GetMapping("/{id}")
    public ResponseEntity<Expense> getExpenseById(@PathVariable Long id) {
        return expenseRepository.findById(id)
                .map(exp -> ResponseEntity.ok()
                        .header("X-Served-By-Port", serverPort)
                        .body(exp))
                .orElse(ResponseEntity.notFound().build());
    }

    // 4. UPDATE: Modify existing expense claim details
    @PutMapping("/{id}")
    public ResponseEntity<Expense> updateExpense(@PathVariable Long id, @RequestBody Expense updatedExpense) {
        return expenseRepository.findById(id)
                .map(existing -> {
                    existing.setAmount(updatedExpense.getAmount());
                    existing.setDescription(updatedExpense.getDescription());
                    existing.setCategory(updatedExpense.getCategory());
                    if (updatedExpense.getDate() != null) {
                        existing.setDate(updatedExpense.getDate());
                    }
                    if (updatedExpense.getUsername() != null) {
                        existing.setUsername(updatedExpense.getUsername());
                    }
                    Expense saved = expenseRepository.save(existing);
                    return ResponseEntity.ok()
                            .header("X-Served-By-Port", serverPort)
                            .body(saved);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // 5. DELETE: Remove expense claim by ID
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteExpense(@PathVariable Long id) {
        if (!expenseRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        expenseRepository.deleteById(id);
        return ResponseEntity.ok()
                .header("X-Served-By-Port", serverPort)
                .body("Expense deleted successfully");
    }
}
