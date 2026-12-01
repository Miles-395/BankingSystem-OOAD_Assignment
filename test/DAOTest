import database.AccountDAO;
import database.BankTellerDAO;
import database.CustomerDAO;
import database.DatabaseConnection;
import database.DatabaseInitializer;
import database.TransactionDAO;
import model.Account;
import model.AccountStatus;
import model.BankTeller;
import model.ChequeAccount;
import model.CompanyCustomer;
import model.Customer;
import model.IndividualCustomer;
import model.InvestmentAccount;
import model.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests Create, Read, Update and Delete for every DAO */
class DaoCrudTest {
    private static int testNumber = 0;

    private CustomerDAO customerDAO;
    private TransactionDAO transactionDAO;
    private AccountDAO accountDAO;
    private BankTellerDAO tellerDAO;

    @BeforeEach
    void setUp() throws Exception {
        // A new empty database in memory for every test
        testNumber++;
        DatabaseConnection.setUrl("jdbc:h2:mem:daotest" + testNumber + ";DB_CLOSE_DELAY=-1");
        new DatabaseInitializer().setUp();
        customerDAO = new CustomerDAO();
        transactionDAO = new TransactionDAO();
        accountDAO = new AccountDAO();
        tellerDAO = new BankTellerDAO();
    }

    @Test
    void sampleDataHasTenCustomersAndTwoTellers() throws Exception {
        assertEquals(10, customerDAO.findAll().size());
        assertEquals(2, tellerDAO.findAll().size());
        assertEquals(16, accountDAO.findAll().size());
        assertFalse(transactionDAO.findAll().isEmpty());
    }

    @Test
    void customerCrud() throws Exception {
        String id = customerDAO.nextCustomerId();
        assertEquals("C0011", id);
        IndividualCustomer c = new IndividualCustomer(id, "123", "Ann", "Bee", LocalDate.of(1990, 2, 2),
                "Addr", "Kin", "71", LocalDate.now());
        customerDAO.save(c);                                   // Create

        Customer loaded = customerDAO.findById(id);            // Read
        assertTrue(loaded instanceof IndividualCustomer);
        assertEquals("Ann Bee", loaded.getDisplayName());

        c.setAddress("New address");
        c.setContactInfo("72");
        customerDAO.update(c);                                 // Update
        IndividualCustomer updated = (IndividualCustomer) customerDAO.findById(id);
        assertEquals("New address", updated.getAddress());
        assertEquals("72", updated.getContactInfo());

        assertTrue(customerDAO.delete(id));                    // Delete
        assertNull(customerDAO.findById(id));

        assertTrue(customerDAO.idNumberExists("880512001"));
        assertEquals(1, customerDAO.search("kalahari").size());
    }

    @Test
    void companyCustomerIsSavedAndLoaded() throws Exception {
        CompanyCustomer co = new CompanyCustomer("C0099", "REG-9", "Acme", "Mining", 12345.67, "A 100%",
                "390", LocalDate.now());
        customerDAO.save(co);
        CompanyCustomer loaded = (CompanyCustomer) customerDAO.findById("C0099");
        assertEquals(12345.67, loaded.getTurnover(), 0.001);
        assertTrue(customerDAO.registrationNumberExists("reg-9"));
    }

    @Test
    void accountCrudAndTransactions() throws Exception {
        Customer owner = customerDAO.findById("C0001");
        String number = accountDAO.nextAccountNumber();
        assertEquals("1000000017", number);

        Account account = new InvestmentAccount(number, owner, "Main Mall");
        owner.addAccount(account);
        List<Transaction> opening = new ArrayList<>();
        opening.add(account.deposit(800));
        accountDAO.saveNewAccount(account, opening);           // Create

        Account loaded = accountDAO.findById(number);          // Read
        assertTrue(loaded instanceof InvestmentAccount);
        assertEquals(800.0, loaded.getBalance());
        assertEquals(AccountStatus.ACTIVE, loaded.getStatus());
        assertEquals(1, transactionDAO.findByAccount(number).size());

        List<Account> changed = new ArrayList<>();
        changed.add(loaded);
        List<Transaction> newTransactions = new ArrayList<>();
        newTransactions.add(loaded.withdraw(300));
        accountDAO.saveChanges(changed, newTransactions);      // Update
        assertEquals(500.0, accountDAO.findById(number).getBalance());
        assertEquals(2, transactionDAO.findByAccount(number).size());

        assertTrue(accountDAO.delete(number));                 // Delete (its transactions go too)
        assertNull(accountDAO.findById(number));
        assertTrue(transactionDAO.findByAccount(number).isEmpty());
    }

    @Test
    void chequeEmployerIsSaved() throws Exception {
        ChequeAccount cheque = (ChequeAccount) accountDAO.findById("1000000002");
        assertEquals("Debswana", cheque.getEmployerName());
    }

    @Test
    void tellerCrud() throws Exception {
        BankTeller t = new BankTeller("T009", "New Teller", "hash");
        tellerDAO.save(t);
        assertNotNull(tellerDAO.queryUserCredentials("t009"));
        t.setFullName("Renamed");
        tellerDAO.update(t);
        assertEquals("Renamed", tellerDAO.findById("T009").getFullName());
        assertTrue(tellerDAO.delete("T009"));
    }

    @Test
    void failedSaveIsRolledBack() throws Exception {
        Account account = accountDAO.findById("1000000002");
        double before = account.getBalance();
        Transaction t = account.deposit(100);

        // Saving the same transaction twice fails (duplicate id),
        // so the new balance must NOT be saved either.
        List<Account> changed = new ArrayList<>();
        changed.add(account);
        List<Transaction> twice = new ArrayList<>();
        twice.add(t);
        twice.add(t);
        try {
            accountDAO.saveChanges(changed, twice);
            fail("Expected Exception");
        } catch (Exception expected) {
            // expected: the error was thrown
        }
        assertEquals(before, accountDAO.findById("1000000002").getBalance());
    }
}
