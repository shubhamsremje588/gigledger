
package com.gigledger;

import com.gigledger.model.Transaction;
import com.gigledger.model.TransactionType;
import com.gigledger.repository.InMemoryTransactionRepository;
import com.gigledger.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class TransactionRepositoryTest {

    private TransactionRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryTransactionRepository();
    }

    private Transaction createTransaction(long id) {
        return new Transaction(
                id,
                TransactionType.INCOME,
                new BigDecimal("1500.00"),
                "Freelancing",
                "Website development",
                LocalDate.of(2026, 11, 28)
        );
    }

    @Test
    void shouldSaveTransaction() {
        Transaction transaction = createTransaction(1);

        repository.save(transaction);

        assertEquals(Optional.of(transaction), repository.findById(1));
    }

    @Test
    void shouldRejectNullTransaction() {
        assertThrows(
                NullPointerException.class,
                () -> repository.save(null)
        );
    }

    @Test
    void shouldRejectDuplicateTransactionId() {
        repository.save(createTransaction(1));

        assertThrows(
                IllegalArgumentException.class,
                () -> repository.save(createTransaction(1))
        );
    }

    @Test
    void shouldFindTransactionById() {
        Transaction transaction = createTransaction(1);
        repository.save(transaction);

        Optional<Transaction> result = repository.findById(1);

        assertTrue(result.isPresent());
        assertEquals(transaction, result.get());
    }

    @Test
    void shouldReturnEmptyWhenTransactionDoesNotExist() {
        Optional<Transaction> result = repository.findById(999);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnAllTransactions() {
        Transaction first = createTransaction(1);
        Transaction second = createTransaction(2);

        repository.save(first);
        repository.save(second);

        List<Transaction> result = repository.findAll();

        assertEquals(2, result.size());
        assertTrue(result.contains(first));
        assertTrue(result.contains(second));
    }

    @Test
    void shouldReturnEmptyListWhenNoTransactionsExist() {
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void shouldReturnDefensiveCopyFromFindAll() {
        repository.save(createTransaction(1));

        List<Transaction> result = repository.findAll();
        result.clear();

        assertEquals(1, repository.findAll().size());
    }

    @Test
    void shouldDeleteExistingTransaction() {
        repository.save(createTransaction(1));

        boolean result = repository.deleteById(1);

        assertTrue(result);
        assertTrue(repository.findById(1).isEmpty());
    }

    @Test
    void shouldReturnFalseWhenDeletingNonExistingTransaction() {
        boolean result = repository.deleteById(999);

        assertFalse(result);
    }
}
