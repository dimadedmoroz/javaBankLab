import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Account {
    private final int id;
    private long balance;
    private final Lock lock = new ReentrantLock();

    public Account(int id, long initialBalance) {
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Начальный баланс не может быть отрицательным");
        }
        this.id = id;
        this.balance = initialBalance;
    }

    public int getId() {
        return id;
    }

    public long getBalance() {
        return balance;
    }

    public Lock getLock() {
        return lock;
    }

    public void deposit(long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Сумма пополнения должна быть больше нуля");
        }
        balance += amount;
    }

    public boolean withdraw(long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Сумма снятия должна быть больше нуля");
        }
        if (balance < amount) {
            return false; // Недостаточно средств
        }
        balance -= amount;
        return true;
    }
}