package com.gigledger.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public class Transaction {

    private final long id;
    private final TransactionType type;
    private final BigDecimal amount;
    private final String category;
    private final String description;
    private final LocalDate date;

    public Transaction(
            long id,
            TransactionType type,
            BigDecimal amount,
            String category,
            String description,
            LocalDate date
    ) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be greater than zero");
        }
        this.id = id;

        Objects.requireNonNull(type, "Transaction type cannot be null");
        this.type = type;

        if (Objects.requireNonNull(amount, "Amount cannot be null").compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        this.amount = amount;

        if(category == null || category.isBlank()) {
            throw new IllegalArgumentException("Invalid category input");
        }
        this.category = category;

        if (description == null) {
            throw new IllegalArgumentException("Description cannot be null");
        }
        this.description = description;

        Objects.requireNonNull(date, "Date cannot be null");
        this.date = date;
    }

    public long getId() {
        return id;
    }

    public TransactionType getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getDate() {
        return date;
    }

    @Override
    public String toString() {
        return "Transaction ->\n" +
                "ID : " + id + "\n" +
                "Transaction Type : " + type + "\n" +
                "Amount : " + amount + "\n" +
                "Category : " + category + "\n" +
                "Description : " + description + "\n" +
                "Date : " + date + "\n";

    }
}
