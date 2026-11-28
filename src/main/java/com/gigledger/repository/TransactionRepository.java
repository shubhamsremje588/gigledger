package com.gigledger.repository;

import com.gigledger.model.Transaction;

import java.util.List;
import java.util.Optional;

public interface TransactionRepository {

    void save(Transaction transaction);

    Optional<Transaction> findById(long id);

    List<Transaction> findAll();

    boolean deleteById(long id);
}
