
package com.gigledger;

import com.gigledger.model.Transaction;
import com.gigledger.model.TransactionType;
import com.gigledger.repository.InMemoryTransactionRepository;
import com.gigledger.repository.TransactionRepository;
import com.gigledger.service.ReportService;
import com.gigledger.service.TransactionService;
import com.gigledger.storage.TransactionFileStorage;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;

public class Main {

    private final Scanner scanner;

    private final TransactionRepository repository;
    private final TransactionService transactionService;
    private final ReportService reportService;
    private final TransactionFileStorage storage;

    private long nextId;

    public Main() throws IOException {

        scanner = new Scanner(System.in);

        repository = new InMemoryTransactionRepository();

        transactionService = new TransactionService(repository);

        reportService = new ReportService(repository);

        storage = new TransactionFileStorage(
                Path.of("data", "transactions.tsv")
        );

        loadData();
    }

    public static void main(String[] args) {

        try {
            Main application = new Main();
            application.run();

        } catch (IOException e) {
            System.out.println("Application error: " + e.getMessage());
        }
    }

    private void loadData() throws IOException {

        List<Transaction> transactions = storage.loadTransactions();

        for (Transaction transaction : transactions) {
            repository.save(transaction);
        }

        nextId = repository.findAll().stream()
                .mapToLong(Transaction::getId)
                .max()
                .orElse(0) + 1;

        System.out.println("Loaded " + transactions.size() + " transactions.");
    }

    private void run() {

        boolean running = true;

        while (running) {

            displayMenu();

            int choice = readInt("Enter your choice: ");

            switch (choice) {

                case 1 -> addIncome();

                case 2 -> addExpense();

                case 3 -> viewTransactions();

                case 4 -> searchTransaction();

                case 5 -> deleteTransaction();

                case 6 -> showFinancialSummary();

                case 7 -> showCategoryReport();

                case 8 -> sortTransactions();

                case 0 -> {
                    saveData();
                    running = false;
                    System.out.println("Thank you for using GigLedger!");
                }

                default -> System.out.println("Invalid menu choice.");
            }
        }

        scanner.close();
    }

    private void displayMenu() {

        System.out.println("\n========== GIGLEDGER ==========");
        System.out.println("1. Add Income");
        System.out.println("2. Add Expense");
        System.out.println("3. View All Transactions");
        System.out.println("4. Search Transaction");
        System.out.println("5. Delete Transaction");
        System.out.println("6. Financial Summary");
        System.out.println("7. Expenses By Category");
        System.out.println("8. Sort Transactions");
        System.out.println("0. Exit");
        System.out.println("================================");
    }

    private void addIncome() {

        addTransaction(TransactionType.INCOME);
    }

    private void addExpense() {

        addTransaction(TransactionType.EXPENSE);
    }

    private void addTransaction(TransactionType type) {

        try {

            System.out.println("\n--- Add " + type + " ---");

            System.out.print("Amount: ");
            BigDecimal amount = new BigDecimal(scanner.nextLine().trim());

            System.out.print("Category: ");
            String category = scanner.nextLine();

            System.out.print("Description: ");
            String description = scanner.nextLine();

            System.out.print("Date (YYYY-MM-DD): ");
            LocalDate date = LocalDate.parse(scanner.nextLine().trim());

            Transaction transaction = new Transaction(
                    nextId,
                    type,
                    amount,
                    category,
                    description,
                    date
            );

            if (type == TransactionType.INCOME) {
                transactionService.addIncome(transaction);
            } else {
                transactionService.addExpense(transaction);
            }

            nextId++;

            System.out.println("Transaction added successfully!");
            System.out.println("Transaction ID: " + transaction.getId());

        } catch (IllegalArgumentException | DateTimeParseException e) {

            System.out.println("Invalid input: " + e.getMessage());
        }
    }

    private void viewTransactions() {

        List<Transaction> transactions = transactionService.findAll();

        if (transactions.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }

        System.out.println("\n--- ALL TRANSACTIONS ---");

        for (Transaction transaction : transactions) {
            System.out.println(transaction);
        }
    }

    private void searchTransaction() {

        long id = readLong("Enter transaction ID: ");

        Optional<Transaction> result = transactionService.findById(id);

        if (result.isPresent()) {
            System.out.println(result.get());
        } else {
            System.out.println("Transaction not found.");
        }
    }

    private void deleteTransaction() {

        long id = readLong("Enter transaction ID to delete: ");

        boolean deleted = transactionService.deleteById(id);

        if (deleted) {
            System.out.println("Transaction deleted successfully.");
        } else {
            System.out.println("Transaction not found.");
        }
    }

    private void showFinancialSummary() {

        BigDecimal income = reportService.getTotalIncome();

        BigDecimal expenses = reportService.getTotalExpenses();

        BigDecimal balance = reportService.getNetBalance();

        System.out.println("\n--- FINANCIAL SUMMARY ---");

        System.out.println("Total Income   : " + income);
        System.out.println("Total Expenses : " + expenses);
        System.out.println("Net Balance    : " + balance);
    }

    private void showCategoryReport() {

        Map<String, BigDecimal> report =
                reportService.getExpensesByCategory();

        if (report.isEmpty()) {
            System.out.println("No expense records found.");
            return;
        }

        System.out.println("\n--- EXPENSES BY CATEGORY ---");

        report.forEach((category, amount) ->
                System.out.println(category + " : " + amount)
        );
    }

    private void sortTransactions() {

        System.out.println("\n--- SORT TRANSACTIONS ---");
        System.out.println("1. Sort by Date (Newest First)");
        System.out.println("2. Sort by Amount (Highest First)");

        int choice = readInt("Enter your choice: ");

        List<Transaction> transactions;

        switch (choice) {

            case 1 -> transactions = reportService.sortByDate();

            case 2 -> transactions = reportService.sortByAmount();

            default -> {
                System.out.println("Invalid sorting choice.");
                return;
            }
        }

        for (Transaction transaction : transactions) {
            System.out.println(transaction);
        }
    }

    private void saveData() {

        try {

            storage.saveTransactions(repository.findAll());

            System.out.println("Transactions saved successfully.");

        } catch (IOException e) {

            System.out.println("Failed to save transactions: " + e.getMessage());
        }
    }

    private int readInt(String message) {

        System.out.print(message);

        try {
            return Integer.parseInt(scanner.nextLine().trim());

        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private long readLong(String message) {

        System.out.print(message);

        try {
            return Long.parseLong(scanner.nextLine().trim());

        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
