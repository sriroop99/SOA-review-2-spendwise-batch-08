package com.klu.expenseservice.unit;

import com.klu.expenseservice.entity.Expense;
import com.klu.expenseservice.repository.ExpenseRepository;

import java.lang.reflect.Proxy;
import java.util.*;

/**
 * Clean In-Memory Dynamic Proxy Stub for ExpenseRepository.
 * Provides isolated, lightning-fast CRUD data persistence for Unit, Integration,
 * and Contract tests without external agent attachments or database dependencies.
 */
public class MockExpenseRepository {

    private final Map<Long, Expense> storage = new LinkedHashMap<>();
    private long sequence = 1L;

    public ExpenseRepository createProxy() {
        return (ExpenseRepository) Proxy.newProxyInstance(
                ExpenseRepository.class.getClassLoader(),
                new Class<?>[]{ExpenseRepository.class},
                (proxy, method, args) -> {
                    String name = method.getName();
                    if ("save".equals(name)) {
                        Expense exp = (Expense) args[0];
                        if (exp.getId() == null) {
                            exp.setId(sequence++);
                        }
                        storage.put(exp.getId(), exp);
                        return exp;
                    } else if ("findAll".equals(name)) {
                        return new ArrayList<>(storage.values());
                    } else if ("findById".equals(name)) {
                        Long id = (Long) args[0];
                        return Optional.ofNullable(storage.get(id));
                    } else if ("existsById".equals(name)) {
                        Long id = (Long) args[0];
                        return storage.containsKey(id);
                    } else if ("deleteById".equals(name)) {
                        Long id = (Long) args[0];
                        storage.remove(id);
                        return null;
                    }
                    return null;
                }
        );
    }

    public void clear() {
        storage.clear();
        sequence = 1L;
    }

    public void seed(Expense expense) {
        if (expense.getId() == null) {
            expense.setId(sequence++);
        }
        storage.put(expense.getId(), expense);
    }
}
