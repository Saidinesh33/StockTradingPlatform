import java.util.Random;

/**
 * Represents a single stock in the market with a ticker symbol,
 * company name, and a price that fluctuates to simulate live market data.
 */
public class Stock {
    private final String symbol;
    private final String companyName;
    private double price;
    private static final Random RANDOM = new Random();

    public Stock(String symbol, String companyName, double initialPrice) {
        this.symbol = symbol;
        this.companyName = companyName;
        this.price = initialPrice;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getCompanyName() {
        return companyName;
    }

    public double getPrice() {
        return price;
    }

    /**
     * Simulates market fluctuation by randomly adjusting the price
     * up or down by a small percentage (-3% to +3%).
     */
    public void fluctuatePrice() {
        double changePercent = (RANDOM.nextDouble() * 6.0 - 3.0) / 100.0; // -3% to +3%
        price = price * (1 + changePercent);
        if (price < 1.0) {
            price = 1.0; // floor so prices never crash to zero/negative
        }
        price = Math.round(price * 100.0) / 100.0;
    }

    @Override
    public String toString() {
        return String.format("%-6s %-22s $%.2f", symbol, companyName, price);
    }
}
