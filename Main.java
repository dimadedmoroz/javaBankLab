import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        Bank bank = new Bank();
        int accountsCount = 10;
        long initialMoneyPerAccount = 10_000;

        // Создаем счета
        for (int i = 1; i <= accountsCount; i++) {
            bank.createAccount(i, initialMoneyPerAccount);
        }

        bank.deposit(1, 5000);
        bank.withdraw(2, 2000);

        long totalBefore = bank.getTotalBalance();
        System.out.println("=== Начальное состояние ===");
        bank.printAccountsState();
        System.out.println("Общая сумма в банке ДО переводов: " + totalBefore + " руб.\n");

        int threadsCount = 20;
        int totalTransfers = 5000;
        ExecutorService executor = Executors.newFixedThreadPool(threadsCount);
        Random random = new Random();

        for (int i = 0; i < totalTransfers; i++) {
            executor.submit(() -> {
                int from = random.nextInt(accountsCount) + 1;
                int to = random.nextInt(accountsCount) + 1;
                long amount = random.nextInt(1500) + 1; // от 1 до 1500 руб.

                bank.transfer(from, to, amount);
            });
        }

        executor.shutdown();
        executor.awaitTermination(1, TimeUnit.MINUTES);

        long totalAfter = bank.getTotalBalance();
        System.out.println("=== Итоговое состояние ===");
        bank.printAccountsState();
        System.out.println("Общая сумма в банке ПОСЛЕ переводов: " + totalAfter + " руб.");

        if (totalBefore == totalAfter) {
            System.out.println("Проверка пройдена: деньги не потерялись и не появились из ниоткуда.");
        } else {
            System.out.println("ОШИБКА: нарушение баланса!");
        }

        List<TransactionRecord> logs = bank.getJournal();
        System.out.println("\nВсего записей в журнале: " + logs.size());
        System.out.println("Последние 10 операций:");
        int start = Math.max(0, logs.size() - 10);
        for (int i = start; i < logs.size(); i++) {
            System.out.println(logs.get(i));
        }
    }
}