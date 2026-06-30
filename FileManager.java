import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Map;

/**
 * Handles saving and loading a User's Portfolio data to/from a simple
 * text file, so progress persists between program runs.
 *
 * File format (per user, e.g. "alice_portfolio.txt"):
 *   CASH,<balance>
 *   INVESTMENT,<initialInvestment>
 *   HOLDING,<symbol>,<quantity>,<avgBuyPrice>
 *   TXN,<type>,<symbol>,<quantity>,<price>,<timestamp>
 */
public class FileManager {

    private static String fileNameFor(String username) {
        return username.toLowerCase().replaceAll("\\s+", "_") + "_portfolio.txt";
    }

    public static void savePortfolio(User user) {
        String fileName = fileNameFor(user.getUsername());
        Portfolio p = user.getPortfolio();

        try (FileWriter fw = new FileWriter(fileName)) {
            fw.write("CASH," + p.getCashBalance() + "\n");
            fw.write("INVESTMENT," + p.getInitialInvestment() + "\n");

            for (Map.Entry<String, Integer> entry : p.getHoldings().entrySet()) {
                String sym = entry.getKey();
                int qty = entry.getValue();
                double avg = p.getAvgBuyPrice(sym);
                fw.write("HOLDING," + sym + "," + qty + "," + avg + "\n");
            }

            for (Transaction t : p.getHistory()) {
                fw.write("TXN," + t.toCsv() + "\n");
            }

            System.out.println("Portfolio saved to " + fileName);
        } catch (IOException e) {
            System.out.println("Error saving portfolio: " + e.getMessage());
        }
    }

    /**
     * Loads a saved portfolio for the given username, if one exists on disk.
     * Returns a new default Portfolio (with the given starting cash) if no
     * save file is found.
     */
    public static Portfolio loadPortfolio(String username, double defaultStartingCash) {
        String fileName = fileNameFor(username);
        java.io.File file = new java.io.File(fileName);

        if (!file.exists()) {
            return new Portfolio(defaultStartingCash);
        }

        Portfolio portfolio = new Portfolio(defaultStartingCash);

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] parts = line.split(",", 2);
                String tag = parts[0];

                switch (tag) {
                    case "CASH":
                        portfolio.setCashBalance(Double.parseDouble(parts[1]));
                        break;
                    case "INVESTMENT":
                        portfolio.setInitialInvestment(Double.parseDouble(parts[1]));
                        break;
                    case "HOLDING": {
                        String[] h = parts[1].split(",");
                        String sym = h[0];
                        int qty = Integer.parseInt(h[1]);
                        double avg = Double.parseDouble(h[2]);
                        portfolio.getHoldings().put(sym, qty);
                        // Re-insert avg cost via a direct buy-like adjustment
                        directSetAvgCost(portfolio, sym, avg);
                        break;
                    }
                    case "TXN": {
                        Transaction t = Transaction.fromCsv(parts[1]);
                        portfolio.getHistory().add(t);
                        break;
                    }
                    default:
                        // ignore unknown lines for forward compatibility
                        break;
                }
            }
            System.out.println("Loaded existing portfolio for " + username + " from " + fileName);
        } catch (IOException e) {
            System.out.println("Error loading portfolio: " + e.getMessage());
        }

        return portfolio;
    }

    // Helper to restore avg buy price into the portfolio's internal map on load
    private static void directSetAvgCost(Portfolio portfolio, String symbol, double avg) {
        // Buy 0 shares is a no-op for quantity but we need the avg price map populated.
        // Simplest safe approach: use reflection-free trick via a tiny public setter.
        portfolio.restoreAvgBuyPrice(symbol, avg);
    }
}
