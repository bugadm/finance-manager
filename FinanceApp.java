import java.io.*;
import java.util.*;

public class FinanceApp {

    static class User {
        String login;
        String password;
        Wallet wallet;

        public User(String login, String password) {
            this.login = login;
            this.password = password;
            this.wallet = new Wallet();
        }
    }

    static class Wallet {
        double balance = 0.0;
        Map<String, Double> budgets = new HashMap<>();
        List<Transaction> transactions = new ArrayList<>();

        public void addIncome(String category, double amount) {
            balance += amount;
            transactions.add(new Transaction("INCOME", category, amount));
        }

        public void addExpense(String category, double amount) {
            balance -= amount;
            transactions.add(new Transaction("EXPENSE", category, amount));
            checkBudget(category);
        }

        public void setBudget(String category, double limit) {
            budgets.put(category, limit);
        }

        public void checkBudget(String category) {
            if (budgets.containsKey(category)) {
                double limit = budgets.get(category);
                double spent = 0;
                for (Transaction t : transactions) {
                    if (t.type.equals("EXPENSE") && t.category.equals(category)) {
                        spent += t.amount;
                    }
                }
                if (spent > limit) {
                    System.out.println("ВНИМАНИЕ: Превышен бюджет по категории '" + category + "'! Лимит: " + limit + ", Потрачено: " + spent);
                }
            }
        }

        public void printStats() {
            System.out.println("\nСТАТИСТИКА");
            System.out.println("Текущий баланс: " + balance);
            
            double totalIncome = 0;
            double totalExpense = 0;
            Map<String, Double> expensesByCategory = new HashMap<>();

            for (Transaction t : transactions) {
                if (t.type.equals("INCOME")) {
                    totalIncome += t.amount;
                } else {
                    totalExpense += t.amount;
                    expensesByCategory.put(t.category, expensesByCategory.getOrDefault(t.category, 0.0) + t.amount);
                }
            }

            System.out.println("Общий доход: " + totalIncome);
            System.out.println("Общие расходы: " + totalExpense);

            if (totalExpense > totalIncome) {
                System.out.println("ВНИМАНИЕ: Ваши расходы превысили доходы!");
            }

            System.out.println("\nРасходы по категориям:");
            for (Map.Entry<String, Double> entry : expensesByCategory.entrySet()) {
                System.out.println("  " + entry.getKey() + ": " + entry.getValue());
            }

            System.out.println("\nБюджеты:");
            for (Map.Entry<String, Double> entry : budgets.entrySet()) {
                String cat = entry.getKey();
                double limit = entry.getValue();
                double spent = expensesByCategory.getOrDefault(cat, 0.0);
                System.out.println("  " + cat + ": Лимит " + limit + ", Остаток: " + (limit - spent));
            }
        }
    }

    static class Transaction {
        String type;
        String category;
        double amount;

        public Transaction(String type, String category, double amount) {
            this.type = type;
            this.category = category;
            this.amount = amount;
        }
    }

    static Map<String, User> users = new HashMap<>();
    static User currentUser = null;
    static Scanner scanner = new Scanner(System.in);
    static final String DATA_FILE = "finance_data.txt";

    public static void main(String[] args) {
        loadData();

        while (true) {
            if (currentUser == null) {
                if (!showAuthMenu()) return;
            } else {
                if (!showMainMenu()) break;
            }
        }
        saveData();
        System.out.println("Данные сохранены. До свидания!");
    }

    static boolean showAuthMenu() {
        System.out.println("\n1. Войти\n2. Зарегистрироваться\n0. Выйти из приложения");
        System.out.print("Выберите действие: ");
        String choice = scanner.nextLine();

        if (choice.equals("0")) return false;

        if (choice.equals("1") || choice.equals("2")) {
            System.out.print("Логин: ");
            String login = scanner.nextLine();
            System.out.print("Пароль: ");
            String password = scanner.nextLine();

            if (choice.equals("1")) {
                User user = users.get(login);
                if (user != null && user.password.equals(password)) {
                    currentUser = user;
                    System.out.println("Успешный вход!");
                } else {
                    System.out.println("Неверный логин или пароль.");
                }
            } else {
                if (users.containsKey(login)) {
                    System.out.println("Пользователь с таким логином уже существует.");
                } else {
                    currentUser = new User(login, password);
                    users.put(login, currentUser);
                    System.out.println("Регистрация успешна!");
                }
            }
        }
        return true;
    }

    static boolean showMainMenu() {
        System.out.println("\nЛИЧНЫЙ КАБИНЕТ (" + currentUser.login + ") ");
        System.out.println("1. Добавить доход");
        System.out.println("2. Добавить расход");
        System.out.println("3. Установить бюджет на категорию");
        System.out.println("4. Показать статистику");
        System.out.println("5. Перевести деньги другому пользователю");
        System.out.println("6. Выйти из аккаунта");
        System.out.println("0. Завершить программу");
        System.out.print("Выберите действие: ");

        String choice = scanner.nextLine();

        try {
            switch (choice) {
                case "1":
                    System.out.print("Категория дохода: ");
                    String incCat = scanner.nextLine();
                    System.out.print("Сумма: ");
                    double incAmt = Double.parseDouble(scanner.nextLine());
                    if (incAmt <= 0) throw new IllegalArgumentException("Сумма должна быть больше нуля");
                    currentUser.wallet.addIncome(incCat, incAmt);
                    break;
                case "2":
                    System.out.print("Категория расхода: ");
                    String expCat = scanner.nextLine();
                    System.out.print("Сумма: ");
                    double expAmt = Double.parseDouble(scanner.nextLine());
                    if (expAmt <= 0) throw new IllegalArgumentException("Сумма должна быть больше нуля");
                    currentUser.wallet.addExpense(expCat, expAmt);
                    break;
                case "3":
                    System.out.print("Категория: ");
                    String budCat = scanner.nextLine();
                    System.out.print("Лимит: ");
                    double budAmt = Double.parseDouble(scanner.nextLine());
                    currentUser.wallet.setBudget(budCat, budAmt);
                    System.out.println("Бюджет установлен.");
                    break;
                case "4":
                    currentUser.wallet.printStats();
                    break;
                case "5":
                    System.out.print("Введите логин получателя: ");
                    String targetLogin = scanner.nextLine();
                    User targetUser = users.get(targetLogin);
                    if (targetUser == null) {
                        System.out.println("Пользователь не найден.");
                        break;
                    }
                    System.out.print("Сумма перевода: ");
                    double transAmt = Double.parseDouble(scanner.nextLine());
                    if (transAmt <= 0) throw new IllegalArgumentException("Сумма должна быть больше нуля");
                    if (currentUser.wallet.balance < transAmt) {
                        System.out.println("Недостаточно средств на балансе.");
                        break;
                    }
                    currentUser.wallet.addExpense("Перевод", transAmt);
                    targetUser.wallet.addIncome("Перевод от " + currentUser.login, transAmt);
                    System.out.println("Перевод успешно выполнен!");
                    break;
                case "6":
                    currentUser = null;
                    break;
                case "0":
                    return false;
                default:
                    System.out.println("Неверный выбор.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: Введите корректное число.");
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
        return true;
    }

    static void saveData() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_FILE))) {
            for (User u : users.values()) {
                writer.println("USER|" + u.login + "|" + u.password + "|" + u.wallet.balance);
                for (Map.Entry<String, Double> b : u.wallet.budgets.entrySet()) {
                    writer.println("BUDGET|" + u.login + "|" + b.getKey() + "|" + b.getValue());
                }
                for (Transaction t : u.wallet.transactions) {
                    writer.println("TRANS|" + u.login + "|" + t.type + "|" + t.category + "|" + t.amount);
                }
            }
        } catch (IOException e) {
            System.out.println("Ошибка сохранения: " + e.getMessage());
        }
    }

    static void loadData() {
        File file = new File(DATA_FILE);
        if (!file.exists()) return;

        try (Scanner fileScanner = new Scanner(file)) {
            while (fileScanner.hasNextLine()) {
                String[] parts = fileScanner.nextLine().split("\\|");
                if (parts[0].equals("USER")) {
                    User u = new User(parts[1], parts[2]);
                    u.wallet.balance = Double.parseDouble(parts[3]);
                    users.put(u.login, u);
                } else if (parts[0].equals("BUDGET")) {
                    users.get(parts[1]).wallet.budgets.put(parts[2], Double.parseDouble(parts[3]));
                } else if (parts[0].equals("TRANS")) {
                    users.get(parts[1]).wallet.transactions.add(new Transaction(parts[2], parts[3], Double.parseDouble(parts[4])));
                }
            }
        } catch (Exception e) {
            System.out.println("Ошибка загрузки данных: " + e.getMessage());
        }
    }
}