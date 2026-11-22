package database;

import controller.PasswordHasher;
import model.Account;
import model.AccountFactory;
import model.AccountType;
import model.BankTeller;
import model.BankingException;
import model.ChequeAccount;
import model.CompanyCustomer;
import model.Customer;
import model.IndividualCustomer;
import model.Transaction;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Sets up the database:
 * 1. creates the tables from schema.sql
 * 2. the first time only, adds 2 bank tellers and 10 sample customers with their accounts
 *    (the assignment asks for 10 sample records).
 */
public class DatabaseInitializer {
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final AccountDAO accountDAO = new AccountDAO();
    private final BankTellerDAO tellerDAO = new BankTellerDAO();

    public void setUp() throws SQLException, BankingException {
        createTables();
        if (tellerDAO.findAll().isEmpty()) {
            addTellers();
        }
        if (customerDAO.count() == 0) {
            addSampleCustomers();
        }
    }

    /** Runs the SQL in resources/schema.sql (H2's RUNSCRIPT command reads the file for us). */
    private void createTables() throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement statement = conn.createStatement()) {
            statement.execute("RUNSCRIPT FROM 'classpath:/schema.sql'");
        }
    }

    private void addTellers() throws SQLException {
        tellerDAO.save(new BankTeller("T001", "Bank Teller One", PasswordHasher.hash("password123")));
        tellerDAO.save(new BankTeller("T002", "Branch Supervisor", PasswordHasher.hash("admin123")));
    }

    private void addSampleCustomers() throws SQLException, BankingException {
        IndividualCustomer kagiso = individual("C0001", "880512001", "Kagiso", "Molefe", "1988-05-12",
                "Plot 1234, Block 6, Gaborone", "Naledi Molefe", "71 234 567 / kagiso@mail.co.bw", "2021-03-02");
        IndividualCustomer neo = individual("C0002", "920317002", "Neo", "Seretse", "1992-03-17",
                "Plot 88, Extension 9, Gaborone", "Tebogo Seretse", "72 345 678", "2022-01-15");
        IndividualCustomer thato = individual("C0003", "850923003", "Thato", "Kgosi", "1985-09-23",
                "Ward 4, Serowe", "Mpho Kgosi", "73 456 789", "2019-07-08");
        IndividualCustomer lesego = individual("C0004", "990101004", "Lesego", "Dube", "1999-01-01",
                "Plot 501, Francistown", "Sipho Dube", "74 567 890", "2023-05-20");
        IndividualCustomer boitumelo = individual("C0005", "780630005", "Boitumelo", "Tau", "1978-06-30",
                "Plot 77, Maun", "Kabo Tau", "75 678 901", "2018-11-11");
        IndividualCustomer mpho = individual("C0006", "010415006", "Mpho", "Sebina", "2001-04-15",
                "Plot 9, Palapye", "Gape Sebina", "76 789 012", "2024-02-29");
        IndividualCustomer onalenna = individual("C0007", "950808007", "Onalenna", "Phiri", "1995-08-08",
                "Plot 3021, Lobatse", "Kefilwe Phiri", "77 890 123", "2020-09-01");
        CompanyCustomer kalahari = new CompanyCustomer("C0008", "BW00001234", "Kalahari Logistics (Pty) Ltd",
                "Transport and logistics", 2_500_000, "K. Molefe 60%, T. Kgosi 40%",
                "390 1234 / info@kalaharilogistics.co.bw", LocalDate.parse("2017-04-03"));
        CompanyCustomer okavango = new CompanyCustomer("C0009", "BW00005678", "Okavango Tech Solutions",
                "Software development", 1_200_000, "N. Seretse 100%",
                "391 5678 / hello@okavangotech.co.bw", LocalDate.parse("2022-08-16"));
        CompanyCustomer chobe = new CompanyCustomer("C0010", "BW00009012", "Chobe Agro Supplies",
                "Agricultural supplies", 850_000, "B. Tau 50%, O. Phiri 50%",
                "625 9012 / sales@chobeagro.co.bw", LocalDate.parse("2020-02-10"));

        int n = 1;
        seedAccount(kagiso, AccountType.SAVINGS, n++, "Main Mall", null, 3500);
        seedAccount(kagiso, AccountType.CHEQUE, n++, "Main Mall", "Debswana", 12000, 2500.0);
        seedAccount(neo, AccountType.INVESTMENT, n++, "Game City", null, 10000);
        seedAccount(neo, AccountType.CHEQUE, n++, "Game City", "Botswana Power Corporation", 8500);
        seedAccount(thato, AccountType.SAVINGS, n++, "Serowe", null, 1200);
        seedAccount(thato, AccountType.INVESTMENT, n++, "Serowe", null, 5000);
        seedAccount(thato, AccountType.CHEQUE, n++, "Serowe", "Ministry of Education", 9800, 1500.0);
        seedAccount(lesego, AccountType.SAVINGS, n++, "Francistown", null, 650);
        seedAccount(boitumelo, AccountType.INVESTMENT, n++, "Maun", null, 25000);
        seedAccount(boitumelo, AccountType.SAVINGS, n++, "Maun", null, 4300);
        seedAccount(mpho, AccountType.SAVINGS, n++, "Palapye", null, 300);
        seedAccount(onalenna, AccountType.CHEQUE, n++, "Lobatse", "Botswana Meat Commission", 7200, 800.0);
        seedAccount(kalahari, AccountType.INVESTMENT, n++, "Main Mall", null, 150000);
        seedAccount(kalahari, AccountType.SAVINGS, n++, "Main Mall", null, 60000);
        seedAccount(okavango, AccountType.INVESTMENT, n++, "Game City", null, 45000);
        seedAccount(chobe, AccountType.SAVINGS, n, "Kasane", null, 18000);
    }

    private IndividualCustomer individual(String id, String idNumber, String first, String last, String dob,
                                          String address, String kin, String contact, String joined) {
        return new IndividualCustomer(id, idNumber, first, last, LocalDate.parse(dob), address, kin, contact,
                LocalDate.parse(joined));
    }

    /** OVERLOADED: adds a sample account with just an opening deposit (no withdrawal). */
    private void seedAccount(Customer owner, AccountType type, int number, String branch, String employer,
                             double openingDeposit) throws SQLException, BankingException {
        seedAccount(owner, type, number, branch, employer, openingDeposit, 0);
    }

    /** Adds a sample account with an opening deposit and, if withdrawal is more than 0, a withdrawal. */
    private void seedAccount(Customer owner, AccountType type, int number, String branch, String employer,
                             double openingDeposit, double withdrawal) throws SQLException, BankingException {
        // Save the customer the first time we give them an account
        if (customerDAO.findById(owner.getCustomerId()) == null) {
            customerDAO.save(owner);
        }
        String accountNumber = String.valueOf(1000000000L + number);
        String employerAddress = (employer == null) ? null : "Gaborone, Botswana";
        Account account = AccountFactory.create(type, accountNumber, owner, branch, employer, employerAddress);
        owner.addAccount(account);

        List<Transaction> transactions = new ArrayList<>();
        if (account instanceof ChequeAccount) {
            transactions.add(((ChequeAccount) account).depositSalary(openingDeposit));
        } else {
            transactions.add(account.deposit(openingDeposit, "Opening deposit"));
        }
        if (withdrawal > 0) {
            transactions.add(account.withdraw(withdrawal));
        }
        accountDAO.saveNewAccount(account, transactions);
    }
}

