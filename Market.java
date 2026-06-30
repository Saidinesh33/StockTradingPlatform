import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Represents the stock market: a collection of Stock objects,
 * with the ability to display live data and look up stocks by symbol.
 */
public class Market {
    private final Map<String, Stock> stocks;

    public Market() {
        stocks = new LinkedHashMap<>();
        seedStocks();
    }

    private void seedStocks() {
        addStock(new Stock("AAPL", "Apple Inc.", 190.50));
        addStock(new Stock("GOOGL", "Alphabet Inc.", 142.30));
        addStock(new Stock("AMZN", "Amazon.com Inc.", 178.20));
        addStock(new Stock("TSLA", "Tesla Inc.", 245.80));
        addStock(new Stock("MSFT", "Microsoft Corp.", 415.60));
        addStock(new Stock("NFLX", "Netflix Inc.", 625.40));
        addStock(new Stock("INFY", "Infosys Ltd.", 18.75));
    }

    public void addStock(Stock stock) {
        stocks.put(stock.getSymbol().toUpperCase(), stock);
    }

    public Stock getStock(String symbol) {
        return stocks.get(symbol.toUpperCase());
    }

    public boolean hasStock(String symbol) {
        return stocks.containsKey(symbol.toUpperCase());
    }

    /** Simulates one "tick" of the market by fluctuating all stock prices. */
    public void tick() {
        for (Stock s : stocks.values()) {
            s.fluctuatePrice();
        }
    }

    public void displayMarket() {
        System.out.println("\n=============== MARKET DATA ===============");
        System.out.printf("%-6s %-22s %-10s%n", "SYM", "COMPANY", "PRICE");
        for (Stock s : stocks.values()) {
            System.out.println(s);
        }
        System.out.println("=============================================");
    }
}
