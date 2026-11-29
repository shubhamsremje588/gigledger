
package com.gigledger.storage;

import com.gigledger.model.Transaction;
import com.gigledger.model.TransactionType;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Objects;

public class TransactionFileStorage {

    private final Path filePath;

    public TransactionFileStorage(Path filePath) {
        this.filePath = Objects.requireNonNull(
                filePath, "File path cannot be null"
        );
    }

    public void saveTransactions(List<Transaction> transactions)
            throws IOException {

        Objects.requireNonNull(
                transactions, "Transactions cannot be null"
        );

        Path parent = filePath.getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        List<String> lines = transactions.stream()
                .map(this::toTsvLine)
                .toList();

        Files.write(
                filePath,
                lines,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING
        );
    }

    public List<Transaction> loadTransactions() throws IOException {

        if (!Files.exists(filePath)) {
            return new ArrayList<>();
        }

        List<String> lines = Files.readAllLines(
                filePath, StandardCharsets.UTF_8
        );

        List<Transaction> transactions = new ArrayList<>();

        for (String line : lines) {

            if (line.isBlank()) {
                continue;
            }

            String[] fields = line.split("\t", -1);

            if (fields.length != 6) {
                throw new IOException("Invalid transaction record");
            }

            try {
                long id = Long.parseLong(fields[0]);

                TransactionType type =
                        TransactionType.valueOf(fields[1]);

                BigDecimal amount =
                        new BigDecimal(fields[2]);

                String category = new String(
                        Base64.getDecoder().decode(fields[3]),
                        StandardCharsets.UTF_8
                );

                String description = new String(
                        Base64.getDecoder().decode(fields[4]),
                        StandardCharsets.UTF_8
                );

                LocalDate date = LocalDate.parse(fields[5]);

                Transaction transaction = new Transaction(
                        id, type, amount, category, description, date
                );

                transactions.add(transaction);

            } catch (IllegalArgumentException e) {
                throw new IOException(
                        "Invalid transaction data: " + line, e
                );
            }
        }

        return transactions;
    }

    private String toTsvLine(Transaction transaction) {

        return transaction.getId() + "\t" +
                transaction.getType() + "\t" +
                transaction.getAmount() + "\t" +
                Base64.getEncoder().encodeToString(
                        transaction.getCategory().getBytes(StandardCharsets.UTF_8)
                ) + "\t" +
                Base64.getEncoder().encodeToString(
                        transaction.getDescription().getBytes(StandardCharsets.UTF_8)
                ) + "\t" +
                transaction.getDate();
    }
}
