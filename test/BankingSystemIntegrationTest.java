import app.AppContext;
import controller.*;
import database.*;
import model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class BankingSystemIntegrationTest {

    private AppContext context;
    private LoginController loginController;
    private CustomerController customerController;
    private AccountController accountController;
    private TransactionController transactionController;
    private InterestController interestController;

    @BeforeEach
    public void setUp() throws Exception {
        // Point to an isolated in-memory H2 database so data/bankingdb is untouched
        String dbName = "integration_" + UUID.randomUUID().toString().replace("-", "");
        DatabaseConnection.setUrl("jdbc:h2:mem:" + dbName + ";DB_CLOSE_DELAY=-1");
        context = new AppContext();

        loginController = context.getLoginController();
        customerController = context.getCustomerController();
        accountController = context.getAccountController();
        transactionController = context.getTransactionController();
        interestController = context.getInterestController();
    }

    @Test
    public void it01_loginAndDepositPersistsToDatabase() throws Exception {
        loginController.login("T001", "password123");

        String result = transactionController.initiateDeposit("1000000002", "200");
        assertTrue(result.contains("Deposit successful"));

        // Re-read with fresh DAO instances to verify database persistence
        AccountDAO freshAccountDao = new AccountDAO();
        Account reloaded = freshAccountDao.findById("1000000002");
        assertNotNull(reloaded);
        assertEquals(9700.00, reloaded.getBalance(), 0.001);

        TransactionDAO freshTxDao = new TransactionDAO();
        List<Transaction> history = freshTxDao.findByAccount("1000000002");
        assertFalse(history.isEmpty());
    }

    @Test
    public void it02_invalidLoginAndUnauthenticatedAccessRefused() {
        // Unauthenticated action must throw IllegalStateException ("Please log in first.")
        assertThrows(IllegalStateException.class, () -> {
            transactionController.initiateDeposit("1000000002", "100");
        });

        // Empty credentials
        assertThrows(ValidationException.class, () -> {
            loginController.login("", "password123");
        });

        // Unknown staff ID & wrong password
        assertThrows(AuthenticationException.class, () -> {
            loginController.login("T999", "password123");
        });
        assertThrows(AuthenticationException.class, () -> {
            loginController.login("T001", "wrongpass");
        });
    }

    @Test
    public void it03_registerCustomerAndInvestmentMinimumDeposit() throws Exception {
        loginController.login("T001", "password123");

        IndividualCustomer customer = customerController.registerIndividual(
                "987654321", "Kabo", "Modise",
                LocalDate.of(1995, 5, 15), "Plot 123, Gaborone",
                "Neo Modise", "71234567"
        );
        assertNotNull(customer);

        // Investment with < 500 refused
        assertThrows(ValidationException.class, () -> {
            accountController.openAccount(
                    customer.getCustomerId(), AccountType.INVESTMENT, "Main Branch", "499.99", "", ""
            );
        });

        // Investment with 500 opens ACTIVE with 1 opening transaction
        Account inv = accountController.openAccount(
                customer.getCustomerId(), AccountType.INVESTMENT, "Main Branch", "500.00", "", ""
        );
        assertEquals(AccountStatus.ACTIVE, inv.getStatus());
        assertEquals(500.00, inv.getBalance(), 0.001);

        Account reloaded = new AccountDAO().findById(inv.getAccountNumber());
        assertEquals(AccountStatus.ACTIVE, reloaded.getStatus());
        assertEquals(1, new TransactionDAO().findByAccount(inv.getAccountNumber()).size());
    }

    @Test
    public void it04_chequeValidationAndCompanyRefusal() throws Exception {
        loginController.login("T001", "password123");

        IndividualCustomer indiv = customerController.registerIndividual(
                "112233445", "Lorato", "Tau",
                LocalDate.of(1992, 8, 20), "Block 8, Gaborone",
                "Mpho Tau", "72345678"
        );

        CompanyCustomer comp = customerController.registerCompany(
                "BW00099887", "Pula Tech (Pty) Ltd", "Software",
                "500000", "L. Tau (100%)", "3912345"
        );

        // Cheque missing employer details refused
        assertThrows(ValidationException.class, () -> {
            accountController.openAccount(
                    indiv.getCustomerId(), AccountType.CHEQUE, "Main Branch", "0", "", ""
            );
        });

        // Company refused Cheque account
        assertThrows(ValidationException.class, () -> {
            accountController.openAccount(
                    comp.getCustomerId(), AccountType.CHEQUE, "Main Branch", "0", "Pula Tech", "Plot 50"
            );
        });

        // Valid Cheque with 0 deposit opens PENDING_ACTIVATION
        Account cheque = accountController.openAccount(
                indiv.getCustomerId(), AccountType.CHEQUE, "Main Branch", "0", "Debswana", "Orapa House"
        );
        assertEquals(AccountStatus.PENDING_ACTIVATION, cheque.getStatus());
    }

    @Test
    public void it05_savingsWithdrawalRefusedAndStateUnchanged() throws Exception {
        loginController.login("T001", "password123");

        Account savingsBefore = new AccountDAO().findById("1000000001");
        double initialBalance = savingsBefore.getBalance();
        int initialTxCount = new TransactionDAO().findByAccount("1000000001").size();

        assertThrows(WithdrawalNotAllowedException.class, () -> {
            transactionController.withdraw("1000000001", "50");
        });

        Account savingsAfter = new AccountDAO().findById("1000000001");
        assertEquals(initialBalance, savingsAfter.getBalance(), 0.001);
        assertEquals(initialTxCount, new TransactionDAO().findByAccount("1000000001").size());
    }

    @Test
    public void it06_transferUpdatesBothAccountsAndRefusesSameAccount() throws Exception {
        loginController.login("T001", "password123");

        // Transfer to same account refused
        assertThrows(BankingException.class, () -> {
            transactionController.transfer("1000000002", "1000000002", "100");
        });

        double sourceBefore = new AccountDAO().findById("1000000002").getBalance();
        double targetBefore = new AccountDAO().findById("1000000001").getBalance();

        transactionController.transfer("1000000002", "1000000001", "300");

        assertEquals(sourceBefore - 300.0, new AccountDAO().findById("1000000002").getBalance(), 0.001);
        assertEquals(targetBefore + 300.0, new AccountDAO().findById("1000000001").getBalance(), 0.001);
    }

    @Test
    public void it07_monthlyInterestRatesAndDuplicateMonthRefusal() throws Exception {
        loginController.login("T001", "password123");

        YearMonth currentPeriod = YearMonth.now();
        interestController.payMonthlyInterest(currentPeriod);

        // Paying the same month twice must be refused
        assertThrows(ValidationException.class, () -> {
            interestController.payMonthlyInterest(currentPeriod);
        });

        // Paying a future month must be refused
        YearMonth futurePeriod = YearMonth.now().plusMonths(2);
        assertThrows(ValidationException.class, () -> {
            interestController.payMonthlyInterest(futurePeriod);
        });
    }

    @Test
    public void it08_closedAccountRefusesDeposits() throws Exception {
        loginController.login("T001", "password123");

        accountController.closeAccount("1000000002");

        assertThrows(AccountStateException.class, () -> {
            transactionController.initiateDeposit("1000000002", "100");
        });
    }

    @Test
    public void it09_inputValidationDuplicateIdAndUnderageCustomerRefused() throws Exception {
        loginController.login("T001", "password123");

        // Invalid amounts
        String[] badAmounts = {"", "abc", "-5", "0", "10.999"};
        for (String bad : badAmounts) {
            assertThrows(ValidationException.class, () -> {
                transactionController.initiateDeposit("1000000002", bad);
            });
        }

        // Unknown account
        assertThrows(BankingException.class, () -> {
            transactionController.initiateDeposit("9999999999", "100");
        });

        // Under-18 customer refused
        assertThrows(ValidationException.class, () -> {
            customerController.registerIndividual(
                    "555666777", "Junior", "Khumo",
                    LocalDate.now().minusYears(16), "Gaborone",
                    "Parent Khumo", "73456789"
            );
        });

        // Duplicate ID number refused
        customerController.registerIndividual(
                "444333222", "Ame", "Sebego",
                LocalDate.of(1990, 1, 10), "Gaborone",
                "Boitumelo Sebego", "74567890"
        );
        assertThrows(ValidationException.class, () -> {
            customerController.registerIndividual(
                    "444333222", "Duplicate", "Person",
                    LocalDate.of(1991, 2, 11), "Gaborone",
                    "Someone Else", "75678901"
            );
        });
    }
}

