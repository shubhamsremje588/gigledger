
package com.gigledger;

import com.gigledger.model.Transaction;
import com.gigledger.model.TransactionType;
import com.gigledger.repository.InMemoryTransactionRepository;
import com.gigledger.repository.TransactionRepository;
import com.gigledger.service.ReportService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ReportServiceTest {

    private TransactionRepository repository;
    private ReportService reportService;

    @BeforeEach
    void setUp() {
        repository = new InMemoryTransactionRepository();
        reportService = new ReportService(repository);
    }

    private Transaction createTransaction(
            long id,
            TransactionType type,
            String amount,
            String category,
            LocalDate date
    ) {
        return new Transaction(
                id,
                type,
                new BigDecimal(amount),
                category,
                "Test transaction",
                date
        );
    }

    @Test
    void shouldCalculateTotalIncome() {
        repository.save(createTransaction(
                1, TransactionType.INCOME, "1000", "Salary",
                LocalDate.of(2026, 1, 1)));

        repository.save(createTransaction(
                2, TransactionType.INCOME, "500", "Freelance",
                LocalDate.of(2026, 1, 2)));

        repository.save(createTransaction(
                3, TransactionType.EXPENSE, "200", "Food",
                LocalDate.of(2026, 1, 3)));

        assertEquals(
                new BigDecimal("1500"),
                reportService.getTotalIncome()
        );
    }

    @Test
    void shouldCalculateTotalExpenses() {
        repository.save(createTransaction(
                1, TransactionType.EXPENSE, "200", "Food",
                LocalDate.of(2026, 1, 1)));

        repository.save(createTransaction(
                2, TransactionType.EXPENSE, "300", "Travel",
                LocalDate.of(2026, 1, 2)));

        repository.save(createTransaction(
                3, TransactionType.INCOME, "1000", "Salary",
                LocalDate.of(2026, 1, 3)));

        assertEquals(
                new BigDecimal("500"),
                reportService.getTotalExpenses()
        );
    }

    @Test
    void shouldCalculateNetBalance() {
        repository.save(createTransaction(
                1, TransactionType.INCOME, "1500", "Salary",
                LocalDate.of(2026, 1, 1)));

        repository.save(createTransaction(
                2, TransactionType.EXPENSE, "500", "Food",
                LocalDate.of(2026, 1, 2)));

        assertEquals(
                new BigDecimal("1000"),
                reportService.getNetBalance()
        );
    }

    @Test
    void shouldReturnZeroForEmptyRepository() {
        assertEquals(BigDecimal.ZERO, reportService.getTotalIncome());
        assertEquals(BigDecimal.ZERO, reportService.getTotalExpenses());
        assertEquals(BigDecimal.ZERO, reportService.getNetBalance());

        assertTrue(reportService.getExpensesByCategory().isEmpty());
    }

    @Test
    void shouldGroupExpensesByCategory() {
        repository.save(createTransaction(
                1, TransactionType.EXPENSE, "500", "Food",
                LocalDate.of(2026, 1, 1)));

        repository.save(createTransaction(
                2, TransactionType.EXPENSE, "1000", "Food",
                LocalDate.of(2026, 1, 2)));

        repository.save(createTransaction(
                3, TransactionType.EXPENSE, "1000", "Travel",
                LocalDate.of(2026, 1, 3)));

        repository.save(createTransaction(
                4, TransactionType.EXPENSE, "1000", "Travel",
                LocalDate.of(2026, 1, 4)));

        Map<String, BigDecimal> result =
                reportService.getExpensesByCategory();

        assertEquals(new BigDecimal("1500"), result.get("Food"));
        assertEquals(new BigDecimal("2000"), result.get("Travel"));
        assertEquals(2, result.size());
    }

    @Test
    void shouldExcludeIncomeFromCategoryReport() {
        repository.save(createTransaction(
                1, TransactionType.INCOME, "30000", "Salary",
                LocalDate.of(2026, 1, 1)));

        repository.save(createTransaction(
                2, TransactionType.EXPENSE, "500", "Food",
                LocalDate.of(2026, 1, 2)));

        Map<String, BigDecimal> result =
                reportService.getExpensesByCategory();

        assertFalse(result.containsKey("Salary"));
        assertEquals(new BigDecimal("500"), result.get("Food"));
    }

    @Test
    void shouldSortTransactionsByDateNewestFirst() {
        repository.save(createTransaction(
                1, TransactionType.EXPENSE, "500", "Food",
                LocalDate.of(2026, 1, 1)));

        repository.save(createTransaction(
                2, TransactionType.INCOME, "1000", "Salary",
                LocalDate.of(2026, 1, 3)));

        repository.save(createTransaction(
                3, TransactionType.EXPENSE, "200", "Travel",
                LocalDate.of(2026, 1, 2)));

        List<Transaction> result = reportService.sortByDate();

        assertEquals(
                List.of(2L, 3L, 1L),
                result.stream().map(Transaction::getId).toList()
        );
    }

    @Test
    void shouldSortTransactionsByAmountHighestFirst() {
        repository.save(createTransaction(
                1, TransactionType.EXPENSE, "500", "Food",
                LocalDate.of(2026, 1, 1)));

        repository.save(createTransaction(
                2, TransactionType.INCOME, "2000", "Salary",
                LocalDate.of(2026, 1, 2)));

        repository.save(createTransaction(
                3, TransactionType.EXPENSE, "1000", "Travel",
                LocalDate.of(2026, 1, 3)));

        List<Transaction> result = reportService.sortByAmount();

        assertEquals(
                List.of(2L, 3L, 1L),
                result.stream().map(Transaction::getId).toList()
        );
    }
}
