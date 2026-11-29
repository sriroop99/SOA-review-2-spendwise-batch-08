package com.klu.expenseservice;

import com.klu.expenseservice.contract.ExpenseContractTest;
import com.klu.expenseservice.integration.ExpenseIntegrationTest;
import com.klu.expenseservice.unit.ExpenseServiceUnitTest;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * =============================================================================
 * SpendWise PS033 - Automated Test Suite Runner (Review 2 Evaluation)
 * Evaluates Level 1, Level 2, and Level 3 testing metrics according to
 * the course rubric: Unit Testing, Integration Testing, and Contract Testing.
 * =============================================================================
 */
public class SpendWiseTestSuiteRunner {

    private static int totalPassed = 0;
    private static int totalFailed = 0;
    private static final List<String> failures = new ArrayList<>();

    public static void main(String[] args) {
        System.out.println("===============================================================================");
        System.out.println("   SpendWise PS033 - Microservice Testing Suite (Review 2 Evaluation)");
        System.out.println("   Course: 24SDCS03R - SOA Programming & Microservices");
        System.out.println("   Target Metric: Level 1 (Unit, Integration and Contract Testing Completed)");
        System.out.println("===============================================================================\n");

        long suiteStart = System.currentTimeMillis();

        // 1. RUN LEVEL 3: UNIT TESTING
        System.out.println(">> [LEVEL 3] UNIT TESTING (Isolated Business Logic & Mocks):");
        runTestGroup(ExpenseServiceUnitTest.class);
        runTestGroup(com.klu.expenseservice.unit.JwtFilterUnitTest.class);

        // 2. RUN LEVEL 2: INTEGRATION TESTING
        System.out.println("\n>> [LEVEL 2] INTEGRATION TESTING (Spring MVC HTTP Pipeline & MockMvc):");
        runTestGroup(ExpenseIntegrationTest.class);

        // 3. RUN LEVEL 1: CONTRACT TESTING
        System.out.println("\n>> [LEVEL 1] CONTRACT TESTING (Inter-Service Producer-Consumer API Contracts):");
        runTestGroup(ExpenseContractTest.class);

        long suiteEnd = System.currentTimeMillis();

        System.out.println("\n===============================================================================");
        System.out.printf("  RESULTS:  Total: %d  |  Passed: %d  |  Failed: %d  |  Duration: %d ms%n",
                totalPassed + totalFailed, totalPassed, totalFailed, suiteEnd - suiteStart);
        System.out.println("===============================================================================");

        if (totalFailed == 0) {
            System.out.println("  *** EVALUATION RESULT: LEVEL 1 ACHIEVED (100% SUCCESS) ***");
            System.out.println("  - Unit Testing:        COMPLETE [PASS]");
            System.out.println("  - Integration Testing: COMPLETE [PASS]");
            System.out.println("  - Contract Testing:    COMPLETE [PASS]");
        } else {
            System.out.println("  *** TEST FAILURES DETECTED: ***");
            failures.forEach(f -> System.out.println("  - " + f));
        }
        System.out.println("===============================================================================\n");
    }

    private static void runTestGroup(Class<?> testClass) {
        Method[] methods = testClass.getDeclaredMethods();
        for (Method method : methods) {
            if (method.isAnnotationPresent(org.junit.jupiter.api.Test.class)) {
                long start = System.currentTimeMillis();
                try {
                    Object testInstance = testClass.getDeclaredConstructor().newInstance();

                    // Run @BeforeEach setup if present
                    for (Method m : testClass.getDeclaredMethods()) {
                        if (m.isAnnotationPresent(org.junit.jupiter.api.BeforeEach.class)) {
                            m.setAccessible(true);
                            m.invoke(testInstance);
                        }
                    }

                    method.setAccessible(true);
                    method.invoke(testInstance);

                    long duration = System.currentTimeMillis() - start;
                    System.out.printf("    [PASS] %-42s (%d ms)%n", method.getName(), duration);
                    totalPassed++;
                } catch (Exception e) {
                    long duration = System.currentTimeMillis() - start;
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    System.out.printf("    [FAIL] %-42s (%d ms) -> %s%n", method.getName(), duration, cause.getMessage());
                    failures.add(testClass.getSimpleName() + "." + method.getName() + ": " + cause.getMessage());
                    totalFailed++;
                }
            }
        }
    }
}
