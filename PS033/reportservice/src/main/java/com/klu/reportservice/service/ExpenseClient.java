package com.klu.reportservice.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class ExpenseClient {

    private final WebClient webClient;

    @Value("${expense.service.url:http://localhost:8082/expenses}")
    private String expenseServiceUrl;

    public ExpenseClient(WebClient webClient) {
        this.webClient = webClient;
    }

    public List<Map> getExpenses(String token) {
        try {
            return webClient.get()
                    .uri(expenseServiceUrl)
                    .headers(headers -> {
                        if (token != null && !token.isBlank()) {
                            headers.set("Authorization", token);
                        }
                    })
                    .retrieve()
                    .bodyToFlux(Map.class)
                    .collectList()
                    .block();
        } catch (Exception e) {
            System.err.println("[ExpenseClient Error] Failed to fetch expenses from Expense Service: " + e.getMessage());
            return Collections.emptyList();
        }
    }
}
