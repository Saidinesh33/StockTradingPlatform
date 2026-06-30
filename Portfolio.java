import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Tracks a user's cash balance, stock holdings, and full transaction history.
 * Also calculates portfolio performance (gain/loss) over time.
 */
public class Portfolio {
    private double cashBalance;
    private double initialInvestment;
    private final Map<String, Integer> holdings; // symbol -> quantity owned
    private final Map<String, Double> avgBuyPrice; // symbol -> average cost basis
    private final List<Transaction> history;

    public Portfolio(double startingCash) {
        this.cashBalance = startingCash;
        this.initialInvestment = startingCash;
        this.holdings = new LinkedHashMap<>();
        this.avgBuyPrice = new LinkedHashMap<>();
        this.history = new ArrayList<>();
    }

    public double getCashBalance() {
        return cashBalance;
    }

    public void setCashBalance(double cashBalance) {
        this.cashBalance = cashBalance;
    }

    public double getInitialInvestment() {
        return initialInvestment;
    }

    public void setInitialInvestment(double initialInvestment) {
        this.initialInvestment = initialInvestment;
    }

    public Map<String, Integer> getHoldings() {
        return holdings;
    }

    public List<Transaction> getHistory() {
        return history;
    }

    public int getQuantity(String symbol) {
        return holdings.getOrDefault(symbol.toUpperCase(), 0);
    }

    /** Attempts to buy shares; returns true if successful. */
    public boolean buy(Stock stock, int quantity) {
        double cost = stock.getPrice() * quantity;
        if (cost > cashBalance) {
            return false;
        }
        String sym = stock.getSymbol().toUpperCase();
        int currentQty = holdings.getOrDefault(sym, 0);
        double currentAvg = avgBuyPrice.getOrDefault(sym, 0.0);

        double newAvg = ((currentAvg * currentQty) + cost) / (currentQty + quantity);
        avgBuyPrice.put(sym, newAvg);
        holdings.put(sym, currentQty + quantity);

        cashBalance -= cost;
        history.add(new Transaction(Transaction.Type.BUY, sym, quantity, stock.getPrice()));
        return true;
    }

    /** Attempts to sell shares; returns true if successful. */
    public boolean sell(Stock stock, int quantity) {
        String sym = stock.getSymbol().toUpperCase();
        int currentQty = holdings.getOrDefault(sym, 0);
        if (quantity > currentQty) {
            return false;
        }
        double proceeds = stock.getPrice() * quantity;
        cashBalance += proceeds;

        int remaining = currentQty - quantity;
        if (remaining == 0) {
            holdings.remove(sym);
            avgBuyPrice.remove(sym);
        } else {
            holdings.put(sym, remaining);
        }

        history.add(new Transaction(Transaction.Type.SELL, sym, quantity, stock.getPrice()));
        return true;
    }

    /** Computes the current market value of all held stocks. */
    public double getHoldingsValue(Market market) {
        double total = 0;
        for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
            Stock s = market.getStock(entry.getKey());
            if (s != null) {
                total += s.getPrice() * entry.getValue();
            }
        }
        return total;
    }

    public double getTotalNetWorth(Market market) {
        return cashBalance + getHoldingsValue(market);
    }

    public double getProfitOrLoss(Market market) {
        return getTotalNetWorth(market) - initialInvestment;
    }

    public double getProfitOrLossPercent(Market market) {
        if (initialInvestment == 0) return 0;
        return (getProfitOrLoss(market) / initialInvestment) * 100.0;
    }

    public double getAvgBuyPrice(String symbol) {
        return avgBuyPrice.getOrDefault(symbol.toUpperCase(), 0.0);
    }

    /**
     * Used only by FileManager when reloading a saved portfolio from disk,
     * to restore the average cost basis for a holding without re-running buy().
     */
    public void restoreAvgBuyPrice(String symbol, double avg) {
        avgBuyPrice.put(symbol.toUpperCase(), avg);
    }

    public void displayPortfolio(Market market) {
        System.out.println("\n============= PORTFOLIO SUMMARY =============");
        System.out.printf("Cash Balance     : $%.2f%n", cashBalance);

        if (holdings.isEmpty()) {
            System.out.println("Holdings         : None");
        } else {
            System.out.println("Holdings:");
            System.out.printf("  %-6s %-8s %-12s %-12s %-10s%n", "SYM", "QTY", "AVG COST", "CUR PRICE", "P/L");
            for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
                String sym = entry.getKey();
                int qty = entry.getValue();
                double avgCost = avgBuyPrice.getOrDefault(sym, 0.0);
                Stock s = market.getStock(sym);
                double curPrice = (s != null) ? s.getPrice() : 0.0;
                double pl = (curPrice - avgCost) * qty;
                System.out.printf("  %-6s %-8d $%-11.2f $%-11.2f $%-9.2f%n", sym, qty, avgCost, curPrice, pl);
            }
        }

        double netWorth = getTotalNetWorth(market);
        double profitLoss = getProfitOrLoss(market);
        double profitLossPercent = getProfitOrLossPercent(market);

        System.out.printf("Holdings Value   : $%.2f%n", getHoldingsValue(market));
        System.out.printf("Total Net Worth  : $%.2f%n", netWorth);
        System.out.printf("Initial Investment: $%.2f%n", initialInvestment);
        System.out.printf("Overall P/L      : $%.2f (%.2f%%)%n", profitLoss, profitLossPercent);
        System.out.println("===============================================");
    }

    public void displayTransactionHistory() {
        System.out.println("\n============= TRANSACTION HISTORY =============");
        if (history.isEmpty()) {
            System.out.println("No transactions yet.");
        } else {
            for (Transaction t : history) {
                System.out.println(t);
            }
        }
        System.out.println("=================================================");
    }
}
