
package com.gigledger;

import com.gigledger.model.Transaction;
import com.gigledger.model.TransactionType;
import com.gigledger.repository.InMemoryTransactionRepository;
import com.gigledger.repository.TransactionRepository;
import com.gigledger.service.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class TransactionServiceTest {

    private TransactionRepository repository;
    private TransactionService service;

    @BeforeEach
    void setUp() {
        repository = new InMemoryTransactionRepository();
        service = new TransactionService(repository);
    }

    private Transaction createTransaction(long id, TransactionType type) {
        return new Transaction(
                id,
                type,
                new BigDecimal("1500.00"),
                "Freelancing",
                "Website development",
                LocalDate.of(2026, 11, 29)
        );
    }

    @Test
    void shouldAddIncome() {
        Transaction transaction = createTransaction(1, TransactionType.INCOME);

        service.addIncome(transaction);

        assertEquals(Optional.of(transaction), service.findById(1));
    }

    @Test
    void shouldAddExpense() {
        Transaction transaction = createTransaction(2, TransactionType.EXPENSE);

        service.addExpense(transaction);

        assertEquals(Optional.of(transaction), service.findById(2));
    }

    @Test
    void shouldRejectExpenseInAddIncome() {
        Transaction transaction = createTransaction(1, TransactionType.EXPENSE);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.addIncome(transaction)
        );
    }

    @Test
    void shouldRejectIncomeInAddExpense() {
        Transaction transaction = createTransaction(1, TransactionType.INCOME);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.addExpense(transaction)
        );
    }

    @Test
    void shouldRejectNullIncome() {
        assertThrows(
                NullPointerException.class,
                () -> service.addIncome(null)
        );
    }

    @Test
    void shouldRejectNullExpense() {
        assertThrows(
                NullPointerException.class,
                () -> service.addExpense(null)
        );
    }

    @Test
    void shouldFindTransactionById() {
        Transaction transaction = createTransaction(1, TransactionType.INCOME);
        service.addIncome(transaction);

        assertEquals(Optional.of(transaction), service.findById(1));
    }

    @Test
    void shouldRetrieveAllTransactions() {
        service.addIncome(createTransaction(1, TransactionType.INCOME));
        service.addExpense(createTransaction(2, TransactionType.EXPENSE));

        assertEquals(2, service.findAll().size());
    }

    @Test
    void shouldDeleteExistingTransaction() {
        service.addIncome(createTransaction(1, TransactionType.INCOME));

        assertTrue(service.deleteById(1));
        assertTrue(service.findById(1).isEmpty());
    }

    @Test
    void shouldReturnFalseWhenDeletingMissingTransaction() {
        assertFalse(service.deleteById(999));
    }
}
