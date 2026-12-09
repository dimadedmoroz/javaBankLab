import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class Bank {
    private final Map<Integer, Account> accounts = new HashMap<>();
    private final Queue<TransactionRecord> journal = new ConcurrentLinkedQueue<>();

    public Account createAccount(int id, long initialBalance) {
        if (accounts.containsKey(id)) {
            throw new IllegalArgumentException("Счет с ID " + id + " уже существует");
        }
        Account acc = new Account(id, initialBalance);
        accounts.put(id, acc);
        return acc;
    }

    public void deposit(int accountId, long amount) {
        Account acc = accounts.get(accountId);
        if (acc == null) return;

        acc.getLock().lock();
        try {
            acc.deposit(amount);
            journal.add(new TransactionRecord("ПОПОЛНЕНИЕ", accountId, -1, amount, true));
        } finally {
            acc.getLock().unlock();
        }
    }

    public boolean withdraw(int accountId, long amount) {
        Account acc = accounts.get(accountId);
        if (acc == null) return false;

        acc.getLock().lock();
        try {
            boolean result = acc.withdraw(amount);
            journal.add(new TransactionRecord("СНЯТИЕ", accountId, -1, amount, result));
            return result;
        } finally {
            acc.getLock().unlock();
        }
    }

    public boolean transfer(int fromId, int toId, long amount) {
        if (fromId == toId) return false;

        Account from = accounts.get(fromId);
        Account to = accounts.get(toId);
        if (from == null || to == null) return false;

        // Всегда блокируем сначала счет с меньшим ID, чтобы избежать Deadlock
        Account firstLock = from.getId() < to.getId() ? from : to;
        Account secondLock = from.getId() < to.getId() ? to : from;

        firstLock.getLock().lock();
        secondLock.getLock().lock();
        try {
            if (from.withdraw(amount)) {
                to.deposit(amount);
                journal.add(new TransactionRecord("ПЕРЕВОД", fromId, toId, amount, true));
                return true;
            } else {
                journal.add(new TransactionRecord("ПЕРЕВОД", fromId, toId, amount, false));
                return false;
            }
        } finally {
            secondLock.getLock().unlock();
            firstLock.getLock().unlock();
        }
    }

    public long getTotalBalance() {
        long total = 0;
        for (Account acc : accounts.values()) {
            acc.getLock().lock();
            try {
                total += acc.getBalance();
            } finally {
                acc.getLock().unlock();
            }
        }
        return total;
    }

    public List<TransactionRecord> getJournal() {
        return new ArrayList<>(journal);
    }

    public void printAccountsState() {
        for (Account acc : accounts.values()) {
            System.out.println("Счет #" + acc.getId() + ": " + acc.getBalance() + " руб.");
        }
    }
}