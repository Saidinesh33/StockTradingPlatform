import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a single buy or sell transaction made by a user.
 */
public class Transaction {
    public enum Type { BUY, SELL }

    private final Type type;
    private final String symbol;
    private final int quantity;
    private final double pricePerShare;
    private final LocalDateTime timestamp;

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Transaction(Type type, String symbol, int quantity, double pricePerShare) {
        this.type = type;
        this.symbol = symbol;
        this.quantity = quantity;
        this.pricePerShare = pricePerShare;
        this.timestamp = LocalDateTime.now();
    }

    // Constructor used when loading transactions back from file
    public Transaction(Type type, String symbol, int quantity, double pricePerShare, LocalDateTime timestamp) {
        this.type = type;
        this.symbol = symbol;
        this.quantity = quantity;
        this.pricePerShare = pricePerShare;
        this.timestamp = timestamp;
    }

    public Type getType() {
        return type;
    }

    public String getSymbol() {
        return symbol;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getPricePerShare() {
        return pricePerShare;
    }

    public double getTotalValue() {
        return quantity * pricePerShare;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    /** Serializes this transaction into a single CSV line for file storage. */
    public String toCsv() {
        return type + "," + symbol + "," + quantity + "," + pricePerShare + "," + timestamp.format(FORMATTER);
    }

    /** Parses a CSV line back into a Transaction object. */
    public static Transaction fromCsv(String line) {
        String[] parts = line.split(",");
        Type t = Type.valueOf(parts[0]);
        String sym = parts[1];
        int qty = Integer.parseInt(parts[2]);
        double price = Double.parseDouble(parts[3]);
        LocalDateTime time = LocalDateTime.parse(parts[4], FORMATTER);
        return new Transaction(t, sym, qty, price, time);
    }

    @Override
    public String toString() {
        return String.format("%-19s %-5s %-6s qty:%-5d @ $%-8.2f total: $%.2f",
                timestamp.format(FORMATTER), type, symbol, quantity, pricePerShare, getTotalValue());
    }
}
