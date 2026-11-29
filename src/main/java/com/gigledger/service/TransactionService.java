package com.gigledger.service;

import com.gigledger.model.Transaction;
import com.gigledger.model.TransactionType;
import com.gigledger.repository.TransactionRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class TransactionService {

    private final TransactionRepository repository;

    public TransactionService(TransactionRepository repository) {

        this.repository = repository;
    }

    public void addIncome(Transaction transaction) {

        Objects.requireNonNull(transaction, "Transaction cannot be null");

        if(transaction.getType() != TransactionType.INCOME) {

            throw new IllegalArgumentException("Transaction type is not income");
        }

        repository.save(transaction);
    }

    public void addExpense(Transaction transaction) {

        Objects.requireNonNull(transaction, "Transaction cannot be null");

        if(transaction.getType() != TransactionType.EXPENSE) {

            throw new IllegalArgumentException("Transaction type is not expense");
        }

        repository.save(transaction);
    }

    public Optional<Transaction> findById(long id) {

        return repository.findById(id);
    }

    public List<Transaction> findAll() {

        return repository.findAll();
    }

    public boolean deleteById(long id) {

        return repository.deleteById(id);
    }
}
