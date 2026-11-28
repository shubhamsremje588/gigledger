package com.gigledger.repository;

import com.gigledger.model.Transaction;

import java.util.*;

public class InMemoryTransactionRepository implements  TransactionRepository {

    private final Map<Long, Transaction> transactions = new HashMap<>();

    @Override
    public void save(Transaction transaction) {

        Objects.requireNonNull(transaction, "Transaction cannot be null");
        Transaction newTransaction = transactions.putIfAbsent(transaction.getId(), transaction);

        if (newTransaction != null) {
            throw new IllegalArgumentException("Transaction ID already exists");
        }
    }

    @Override
    public Optional<Transaction> findById(long id) {

        return Optional.ofNullable(transactions.get(id));
    }

    @Override
    public List<Transaction> findAll() {

        return new ArrayList<>(transactions.values());
    }

    @Override
    public boolean deleteById(long id) {
        Transaction result = transactions.remove(id);
        return result != null;
    }
}
