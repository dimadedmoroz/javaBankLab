import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class TransactionRecord {
    private final String time;
    private final String type;
    private final int fromId;
    private final int toId;
    private final long amount;
    private final boolean success;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    public TransactionRecord(String type, int fromId, int toId, long amount, boolean success) {
        this.time = LocalTime.now().format(FORMATTER);
        this.type = type;
        this.fromId = fromId;
        this.toId = toId;
        this.amount = amount;
        this.success = success;
    }

    @Override
    public String toString() {
        String status = success ? "УСПЕШНО" : "ОТКАЗ (нет средств)";
        if (type.equals("ПЕРЕВОД")) {
            return String.format("[%s] %s: со счета #%d на счет #%d | Сумма: %d | %s",
                    time, type, fromId, toId, amount, status);
        } else {
            return String.format("[%s] %s: счет #%d | Сумма: %d | %s",
                    time, type, fromId, amount, status);
        }
    }
}