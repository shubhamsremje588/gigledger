package com.gigledger.service;

import com.gigledger.model.Transaction;
import com.gigledger.model.TransactionType;
import com.gigledger.repository.TransactionRepository;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ReportService {

    private final TransactionRepository repository;

    public ReportService(TransactionRepository repository) {

        this.repository = repository;
    }

    public BigDecimal getTotalIncome() {
        return repository.findAll().stream()
                .filter(transaction -> transaction.getType() == TransactionType.INCOME)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getTotalExpenses() {
        return repository.findAll().stream()
                .filter(transaction -> transaction.getType() == TransactionType.EXPENSE)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getNetBalance() {

        return getTotalIncome().subtract(getTotalExpenses());
    }

    public Map<String, BigDecimal> getExpensesByCategory() {

        return repository.findAll().stream()
                .filter(transaction -> transaction.getType() == TransactionType.EXPENSE)
                .collect(Collectors.groupingBy(Transaction::getCategory,
                        Collectors.reducing(BigDecimal.ZERO,
                                Transaction::getAmount,
                                BigDecimal::add)));
    }

    public List<Transaction> sortByDate() {

        return repository.findAll().stream()
                .sorted(Comparator.comparing(Transaction::getDate).reversed())
                .toList();
    }

    public List<Transaction> sortByAmount() {

        return repository.findAll().stream()
                .sorted(Comparator.comparing(Transaction::getAmount).reversed())
                .toList();
    }
}
