
package com.gigledger;

import com.gigledger.model.Transaction;
import com.gigledger.model.TransactionType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class TransactionTest {

    private Transaction createValidTransaction() {
        return new Transaction(
                1,
                TransactionType.INCOME,
                new BigDecimal("1500.50"),
                "Freelancing",
                "Website development payment",
                LocalDate.of(2026, 11, 28)
        );
    }

    @Test
    void shouldCreateTransactionWithValidData() {
        Transaction transaction = createValidTransaction();

        assertNotNull(transaction);
        assertEquals(1, transaction.getId());
        assertEquals(TransactionType.INCOME, transaction.getType());
        assertEquals(new BigDecimal("1500.50"), transaction.getAmount());
        assertEquals("Freelancing", transaction.getCategory());
        assertEquals("Website development payment", transaction.getDescription());
        assertEquals(LocalDate.of(2026, 11, 28), transaction.getDate());
    }

    @Test
    void shouldRejectZeroOrNegativeId() {
        assertThrows(IllegalArgumentException.class, () ->
                new Transaction(0, TransactionType.INCOME,
                        new BigDecimal("100"), "Work", "Payment", LocalDate.now())
        );

        assertThrows(IllegalArgumentException.class, () ->
                new Transaction(-1, TransactionType.INCOME,
                        new BigDecimal("100"), "Work", "Payment", LocalDate.now())
        );
    }

    @Test
    void shouldRejectNullType() {
        assertThrows(NullPointerException.class, () ->
                new Transaction(1, null, new BigDecimal("100"),
                        "Work", "Payment", LocalDate.now())
        );
    }

    @Test
    void shouldRejectNullAmount() {
        assertThrows(NullPointerException.class, () ->
                new Transaction(1, TransactionType.INCOME, null,
                        "Work", "Payment", LocalDate.now())
        );
    }

    @Test
    void shouldRejectZeroOrNegativeAmount() {
        assertThrows(IllegalArgumentException.class, () ->
                new Transaction(1, TransactionType.INCOME, BigDecimal.ZERO,
                        "Work", "Payment", LocalDate.now())
        );

        assertThrows(IllegalArgumentException.class, () ->
                new Transaction(1, TransactionType.INCOME, new BigDecimal("-10"),
                        "Work", "Payment", LocalDate.now())
        );
    }

    @Test
    void shouldRejectNullOrBlankCategory() {
        assertThrows(IllegalArgumentException.class, () ->
                new Transaction(1, TransactionType.INCOME, new BigDecimal("100"),
                        null, "Payment", LocalDate.now())
        );

        assertThrows(IllegalArgumentException.class, () ->
                new Transaction(1, TransactionType.INCOME, new BigDecimal("100"),
                        "   ", "Payment", LocalDate.now())
        );
    }

    @Test
    void shouldRejectNullDescription() {
        assertThrows(IllegalArgumentException.class, () ->
                new Transaction(1, TransactionType.INCOME, new BigDecimal("100"),
                        "Work", null, LocalDate.now())
        );
    }

    @Test
    void shouldAllowEmptyDescription() {
        Transaction transaction = new Transaction(
                1,
                TransactionType.EXPENSE,
                new BigDecimal("50"),
                "Food",
                "",
                LocalDate.now()
        );

        assertEquals("", transaction.getDescription());
    }

    @Test
    void shouldRejectNullDate() {
        assertThrows(NullPointerException.class, () ->
                new Transaction(1, TransactionType.INCOME, new BigDecimal("100"),
                        "Work", "Payment", null)
        );
    }
}
