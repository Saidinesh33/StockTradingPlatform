import java.util.Scanner;

/**
 * Main entry point for the Stock Trading Platform simulation.
 * Provides a console menu to view market data, buy/sell stocks,
 * track portfolio performance, and persist data to file.
 */
public class StockTradingPlatform {

    private static final double DEFAULT_STARTING_CASH = 10000.0;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Market market = new Market();

        System.out.println("=================================================");
        System.out.println("         WELCOME TO THE STOCK TRADING PLATFORM");
        System.out.println("=================================================");

        System.out.print("Enter your username: ");
        String username = scanner.nextLine().trim();
        if (username.isEmpty()) {
            username = "guest";
        }

        Portfolio portfolio = FileManager.loadPortfolio(username, DEFAULT_STARTING_CASH);
        User user = new User(username, portfolio);

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    market.displayMarket();
                    break;
                case "2":
                    buyStock(scanner, market, user);
                    break;
                case "3":
                    sellStock(scanner, market, user);
                    break;
                case "4":
                    portfolio.displayPortfolio(market);
                    break;
                case "5":
                    portfolio.displayTransactionHistory();
                    break;
                case "6":
                    market.tick();
                    System.out.println("Market prices updated.");
                    break;
                case "7":
                    FileManager.savePortfolio(user);
                    break;
                case "8":
                    FileManager.savePortfolio(user);
                    running = false;
                    System.out.println("Goodbye, " + user.getUsername() + "! Your portfolio has been saved.");
                    break;
                default:
                    System.out.println("Invalid choice. Please select a valid option (1-8).");
            }
        }

        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n--------------------- MENU ---------------------");
        System.out.println("1. View Market Data");
        System.out.println("2. Buy Stock");
        System.out.println("3. Sell Stock");
        System.out.println("4. View Portfolio Summary");
        System.out.println("5. View Transaction History");
        System.out.println("6. Simulate Market Tick (update prices)");
        System.out.println("7. Save Portfolio");
        System.out.println("8. Save & Exit");
        System.out.print("Enter your choice: ");
    }

    private static void buyStock(Scanner scanner, Market market, User user) {
        market.displayMarket();
        System.out.print("Enter stock symbol to buy: ");
        String symbol = scanner.nextLine().trim().toUpperCase();

        Stock stock = market.getStock(symbol);
        if (stock == null) {
            System.out.println("Stock symbol not found: " + symbol);
            return;
        }

        int quantity = readPositiveInt(scanner, "Enter quantity to buy: ");
        if (quantity <= 0) return;

        double cost = stock.getPrice() * quantity;
        boolean success = user.getPortfolio().buy(stock, quantity);

        if (success) {
            System.out.printf("Bought %d share(s) of %s at $%.2f each (total: $%.2f).%n",
                    quantity, symbol, stock.getPrice(), cost);
        } else {
            System.out.printf("Insufficient cash. Need $%.2f but balance is $%.2f.%n",
                    cost, user.getPortfolio().getCashBalance());
        }
    }

    private static void sellStock(Scanner scanner, Market market, User user) {
        Portfolio portfolio = user.getPortfolio();
        if (portfolio.getHoldings().isEmpty()) {
            System.out.println("You currently hold no stocks to sell.");
            return;
        }

        portfolio.displayPortfolio(market);
        System.out.print("Enter stock symbol to sell: ");
        String symbol = scanner.nextLine().trim().toUpperCase();

        Stock stock = market.getStock(symbol);
        if (stock == null) {
            System.out.println("Stock symbol not found: " + symbol);
            return;
        }

        int owned = portfolio.getQuantity(symbol);
        if (owned == 0) {
            System.out.println("You don't own any shares of " + symbol);
            return;
        }

        System.out.println("You own " + owned + " share(s) of " + symbol);
        int quantity = readPositiveInt(scanner, "Enter quantity to sell: ");
        if (quantity <= 0) return;

        boolean success = portfolio.sell(stock, quantity);
        if (success) {
            double proceeds = stock.getPrice() * quantity;
            System.out.printf("Sold %d share(s) of %s at $%.2f each (total: $%.2f).%n",
                    quantity, symbol, stock.getPrice(), proceeds);
        } else {
            System.out.println("You don't have enough shares to sell that quantity.");
        }
    }

    private static int readPositiveInt(Scanner scanner, String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        try {
            int value = Integer.parseInt(input);
            if (value <= 0) {
                System.out.println("Quantity must be greater than zero.");
                return -1;
            }
            return value;
        } catch (NumberFormatException e) {
            System.out.println("Invalid number entered.");
            return -1;
        }
    }
}
