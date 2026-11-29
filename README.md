# GigLedger

**A Personal Income & Expense Management System built with Java.**

GigLedger is a console-based financial management application that allows users to record income and expenses, manage transactions, and generate financial summaries.

## Features

- Add income and expense transactions
- View all transactions
- Search transactions by ID
- Delete transactions
- Calculate total income, total expenses, and net balance
- Generate expense reports by category
- Sort transactions by date or amount
- Automatically save and load transaction data using file storage
- Validate user input

## Tech Stack

- **Language:** Java 21
- **Build Tool:** Maven
- **Testing:** JUnit 5
- **Collections:** HashMap, ArrayList
- **Stream API:** Filtering, mapping, reducing, grouping, and sorting
- **File Handling:** Java NIO
- **Date Handling:** LocalDate
- **Money Handling:** BigDecimal

## Project Structure

```text
com.gigledger
├── Main.java
├── model
│   ├── Transaction.java
│   └── TransactionType.java
├── repository
│   ├── TransactionRepository.java
│   └── InMemoryTransactionRepository.java
├── service
│   ├── TransactionService.java
│   └── ReportService.java
└── storage
    └── TransactionFileStorage.java
```

## Architecture

GigLedger follows a layered architecture:

- **Model:** Represents financial transactions and transaction types.
- **Repository:** Manages transaction data in memory.
- **Service:** Handles transaction operations and financial calculations.
- **Storage:** Saves and loads transaction records from a TSV file.
- **Main:** Provides the console interface and connects the application components.

## Requirements

- Java 21 or later
- Maven
- IntelliJ IDEA or another Java IDE (optional)

## Running the Application

1. Clone the repository:

```bash
git clone https://github.com/shubhamsremje588/gigledger.git
```

2. Open the project in your IDE.

3. Build the project:

```bash
mvn clean package
```

4. Run `Main.java` from your IDE.

Transaction data is automatically saved to:

```text
data/transactions.tsv
```

## Running Tests

Execute the JUnit test suite using:

```bash
mvn test
```

## Data Persistence

GigLedger uses a TSV (Tab-Separated Values) file to persist transaction records.

Transaction data is loaded when the application starts and saved when the user exits.

The generated `data/` directory is excluded from version control.

## Learning Objectives

This project demonstrates practical Java programming concepts, including:

- Object-oriented programming
- Interfaces and dependency injection
- Java Collections Framework
- Generics and Optional
- Stream API and Lambda Expressions
- Comparator and sorting
- Exception handling
- Java NIO file operations
- Unit testing with JUnit 5

## License

This project is open source and available for educational and personal use.