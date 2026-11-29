
package com.gigledger;

import com.gigledger.model.Transaction;
import com.gigledger.model.TransactionType;
import com.gigledger.storage.TransactionFileStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TransactionFileStorageTest {

    @TempDir
    Path tempDir;

    private Path filePath;
    private TransactionFileStorage storage;

    @BeforeEach
    void setUp() {
        filePath = tempDir.resolve("transactions.tsv");
        storage = new TransactionFileStorage(filePath);
    }

    private Transaction createTransaction(
            long id,
            TransactionType type,
            String amount,
            String category,
            String description,
            LocalDate date
    ) {
        return new Transaction(
                id,
                type,
                new BigDecimal(amount),
                category,
                description,
                date
        );
    }

    @Test
    void shouldSaveTransactionsToFile() throws IOException {
        List<Transaction> transactions = List.of(
                createTransaction(
                        1, TransactionType.INCOME, "50000.00",
                        "Salary", "Monthly salary",
                        LocalDate.of(2026, 11, 1)
                )
        );

        storage.saveTransactions(transactions);

        assertTrue(Files.exists(filePath));
        assertFalse(Files.readAllLines(filePath).isEmpty());
    }

    @Test
    void shouldLoadSavedTransactions() throws IOException {
        List<Transaction> original = List.of(
                createTransaction(
                        1, TransactionType.INCOME, "50000.00",
                        "Salary", "Monthly salary",
                        LocalDate.of(2026, 11, 1)
                ),
                createTransaction(
                        2, TransactionType.EXPENSE, "500.00",
                        "Food", "Groceries",
                        LocalDate.of(2026, 11, 2)
                )
        );

        storage.saveTransactions(original);

        List<Transaction> loaded = storage.loadTransactions();

        assertEquals(2, loaded.size());
        assertEquals(original.get(0).getId(), loaded.get(0).getId());
        assertEquals(original.get(0).getType(), loaded.get(0).getType());
        assertEquals(original.get(0).getAmount(), loaded.get(0).getAmount());
        assertEquals(original.get(0).getCategory(), loaded.get(0).getCategory());
        assertEquals(original.get(0).getDescription(), loaded.get(0).getDescription());
        assertEquals(original.get(0).getDate(), loaded.get(0).getDate());
    }

    @Test
    void shouldPreserveAllTransactionFields() throws IOException {
        Transaction original = createTransaction(
                10,
                TransactionType.EXPENSE,
                "1250.75",
                "Travel",
                "Train ticket",
                LocalDate.of(2026, 10, 15)
        );

        storage.saveTransactions(List.of(original));

        Transaction loaded = storage.loadTransactions().get(0);

        assertEquals(original.getId(), loaded.getId());
        assertEquals(original.getType(), loaded.getType());
        assertEquals(original.getAmount(), loaded.getAmount());
        assertEquals(original.getCategory(), loaded.getCategory());
        assertEquals(original.getDescription(), loaded.getDescription());
        assertEquals(original.getDate(), loaded.getDate());
    }

    @Test
    void shouldReturnEmptyListWhenFileDoesNotExist() throws IOException {
        List<Transaction> result = storage.loadTransactions();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnEmptyListWhenFileIsEmpty() throws IOException {
        Files.createFile(filePath);

        List<Transaction> result = storage.loadTransactions();

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldCreateParentDirectoriesWhenSaving() throws IOException {
        Path nestedFile = tempDir
                .resolve("data")
                .resolve("backup")
                .resolve("transactions.tsv");

        TransactionFileStorage nestedStorage =
                new TransactionFileStorage(nestedFile);

        nestedStorage.saveTransactions(List.of(
                createTransaction(
                        1, TransactionType.INCOME, "1000",
                        "Salary", "Test",
                        LocalDate.of(2026, 11, 1)
                )
        ));

        assertTrue(Files.exists(nestedFile));
    }

    @Test
    void shouldPreserveSpecialCharacters() throws IOException {
        Transaction original = createTransaction(
                1,
                TransactionType.EXPENSE,
                "750.00",
                "Food\t& Café",
                "Bought groceries\nand vegetables",
                LocalDate.of(2026, 11, 5)
        );

        storage.saveTransactions(List.of(original));

        Transaction loaded = storage.loadTransactions().get(0);

        assertEquals(original.getCategory(), loaded.getCategory());
        assertEquals(original.getDescription(), loaded.getDescription());
    }

    @Test
    void shouldThrowIOExceptionForInvalidTransactionData() throws IOException {
        Files.writeString(
                filePath,
                "invalid\tdata\there\n"
        );

        assertThrows(
                IOException.class,
                () -> storage.loadTransactions()
        );
    }

    @Test
    void shouldOverwritePreviousFileContents() throws IOException {
        Transaction first = createTransaction(
                1, TransactionType.INCOME, "1000",
                "Salary", "First",
                LocalDate.of(2026, 11, 1)
        );

        Transaction second = createTransaction(
                2, TransactionType.EXPENSE, "500",
                "Food", "Second",
                LocalDate.of(2026, 11, 2)
        );

        storage.saveTransactions(List.of(first));
        storage.saveTransactions(List.of(second));

        List<Transaction> loaded = storage.loadTransactions();

        assertEquals(1, loaded.size());
        assertEquals(2L, loaded.get(0).getId());
    }
}
