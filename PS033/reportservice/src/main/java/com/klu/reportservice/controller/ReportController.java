package com.klu.reportservice.controller;

import com.klu.reportservice.entity.Report;
import com.klu.reportservice.repository.ReportRepository;
import com.klu.reportservice.service.ExpenseClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/reports")
public class ReportController {

    private final ReportRepository reportRepository;
    private final ExpenseClient expenseClient;

    public ReportController(ReportRepository reportRepository, ExpenseClient expenseClient) {
        this.reportRepository = reportRepository;
        this.expenseClient = expenseClient;
    }

    @PostMapping
    public Report addReport(@RequestBody Report report) {
        return reportRepository.save(report);
    }

    @GetMapping
    public List<Report> getReports() {
        return reportRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Report> getReportById(@PathVariable Long id) {
        return reportRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Inter-Service Communication Endpoint:
     * Discovers and retrieves live expenses from Expense Service,
     * computes total spend, count, and category analytics,
     * and persists the aggregated report.
     */
    @GetMapping("/analytics")
    public ResponseEntity<Map<String, Object>> generateAnalyticsReport(
            @RequestHeader(value = "Authorization", required = false) String token) {

        List<Map> expenses = expenseClient.getExpenses(token);

        double totalAmount = 0.0;
        int totalExpenses = expenses != null ? expenses.size() : 0;
        Map<String, Double> categoryBreakdown = new HashMap<>();

        if (expenses != null) {
            for (Map exp : expenses) {
                Object amtObj = exp.get("amount");
                if (amtObj instanceof Number) {
                    double amt = ((Number) amtObj).doubleValue();
                    totalAmount += amt;

                    String cat = exp.get("category") != null ? exp.get("category").toString() : "Uncategorized";
                    categoryBreakdown.put(cat, categoryBreakdown.getOrDefault(cat, 0.0) + amt);
                }
            }
        }

        // Save snapshot to Report database
        Report reportSnapshot = new Report();
        reportSnapshot.setUsername("SYSTEM_ANALYTICS");
        reportSnapshot.setTotalAmount(totalAmount);
        reportSnapshot.setTotalExpenses(totalExpenses);
        Report saved = reportRepository.save(reportSnapshot);

        Map<String, Object> response = new HashMap<>();
        response.put("reportId", saved.getId());
        response.put("service", "reportservice");
        response.put("dataSource", "expenseservice (Inter-service HTTP/Eureka call)");
        response.put("totalAmount", totalAmount);
        response.put("totalExpenses", totalExpenses);
        response.put("categoryBreakdown", categoryBreakdown);
        response.put("generatedAt", new Date());

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteReport(@PathVariable Long id) {
        if (!reportRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        reportRepository.deleteById(id);
        return ResponseEntity.ok("Report deleted successfully");
    }
}
