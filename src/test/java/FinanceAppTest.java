import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class FinanceAppTest {
    private static final double DELTA = 0.000001;
    private PrintStream originalOut;
    private Scanner originalScanner;
    private ByteArrayOutputStream output;

    @BeforeEach
    void setUp() {
        originalOut = System.out;
        originalScanner = FinanceApp.scanner;
        output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
        FinanceApp.users = new HashMap<>();
        FinanceApp.currentUser = null;
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
        if (FinanceApp.scanner != originalScanner) {
            FinanceApp.scanner.close();
        }
        FinanceApp.scanner = originalScanner;
        FinanceApp.users.clear();
        FinanceApp.currentUser = null;
    }

    private void input(String text) {
        if (FinanceApp.scanner != originalScanner) {
            FinanceApp.scanner.close();
        }
        FinanceApp.scanner = new Scanner(text);
    }

    private String messages() {
        return output.toString(StandardCharsets.UTF_8);
    }

    private FinanceApp.User createUser(String login) {
        FinanceApp.User user = new FinanceApp.User(login, "test-password");
        FinanceApp.users.put(login, user);
        return user;
    }

    @Test
    void incomeIncreasesBalanceAndRecordsTransaction() {
        FinanceApp.Wallet wallet = new FinanceApp.Wallet();
        wallet.addIncome("Зарплата", 5000);
        assertEquals(5000, wallet.balance, DELTA);
        assertEquals(1, wallet.transactions.size());
        assertEquals("INCOME", wallet.transactions.get(0).type);
        assertEquals("Зарплата", wallet.transactions.get(0).category);
        assertEquals(5000, wallet.transactions.get(0).amount, DELTA);
    }

    @Test
    void expenseDecreasesBalanceAndRecordsTransaction() {
        FinanceApp.Wallet wallet = new FinanceApp.Wallet();
        wallet.addIncome("Зарплата", 5000);
        wallet.addExpense("Продукты", 1200);
        assertEquals(3800, wallet.balance, DELTA);
        assertEquals(2, wallet.transactions.size());
        assertEquals("EXPENSE", wallet.transactions.get(1).type);
        assertEquals("Продукты", wallet.transactions.get(1).category);
    }

    @Test
    void warnsWhenTotalExpensesExceedCategoryBudget() {
        FinanceApp.Wallet wallet = new FinanceApp.Wallet();
        wallet.addIncome("Зарплата", 5000);
        wallet.setBudget("Продукты", 1000);
        wallet.addExpense("Продукты", 600);
        assertFalse(messages().contains("Превышен бюджет"));
        wallet.addExpense("Продукты", 500);
        assertTrue(messages().contains("Превышен бюджет по категории 'Продукты'"));
        assertEquals(1000, wallet.budgets.get("Продукты"), DELTA);
    }

    @Test
    void transfersMoneyBetweenUsers() {
        FinanceApp.User sender = createUser("alice");
        FinanceApp.User receiver = createUser("bob");
        sender.wallet.addIncome("Зарплата", 1000);
        FinanceApp.currentUser = sender;
        input("5\nbob\n300\n");

        assertTrue(FinanceApp.showMainMenu());
        assertEquals(700, sender.wallet.balance, DELTA);
        assertEquals(300, receiver.wallet.balance, DELTA);
        assertEquals("EXPENSE", sender.wallet.transactions.get(1).type);
        assertEquals("INCOME", receiver.wallet.transactions.get(0).type);
        assertTrue(messages().contains("Перевод успешно выполнен!"));
    }

    @Test
    void rejectsTransferWhenBalanceIsInsufficient() {
        FinanceApp.User sender = createUser("alice");
        FinanceApp.User receiver = createUser("bob");
        sender.wallet.addIncome("Зарплата", 100);
        FinanceApp.currentUser = sender;
        input("5\nbob\n300\n");

        assertTrue(FinanceApp.showMainMenu());
        assertEquals(100, sender.wallet.balance, DELTA);
        assertEquals(0, receiver.wallet.balance, DELTA);
        assertEquals(1, sender.wallet.transactions.size());
        assertTrue(receiver.wallet.transactions.isEmpty());
        assertTrue(messages().contains("Недостаточно средств"));
    }

    @Test
    void rejectsNegativeIncomeAndNonNumericExpense() {
        FinanceApp.currentUser = createUser("alice");
        input("1\nЗарплата\n-100\n2\nПродукты\nabc\n");
        assertTrue(FinanceApp.showMainMenu());
        assertTrue(FinanceApp.showMainMenu());
        assertEquals(0, FinanceApp.currentUser.wallet.balance, DELTA);
        assertTrue(FinanceApp.currentUser.wallet.transactions.isEmpty());
        assertTrue(messages().contains("Сумма должна быть больше нуля"));
        assertTrue(messages().contains("Введите корректное число"));
    }

    @Test
    void registersAndAuthenticatesUser() {
        input("2\nalice\ntest-password\n");
        assertTrue(FinanceApp.showAuthMenu());
        assertNotNull(FinanceApp.currentUser);
        assertSame(FinanceApp.users.get("alice"), FinanceApp.currentUser);

        FinanceApp.currentUser = null;
        input("1\nalice\nwrong-password\n");
        assertTrue(FinanceApp.showAuthMenu());
        assertNull(FinanceApp.currentUser);

        input("1\nalice\ntest-password\n");
        assertTrue(FinanceApp.showAuthMenu());
        assertSame(FinanceApp.users.get("alice"), FinanceApp.currentUser);
    }
}
