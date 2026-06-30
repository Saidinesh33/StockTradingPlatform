/**
 * Represents a user of the trading platform, with a username
 * and an associated Portfolio.
 */
public class User {
    private final String username;
    private final Portfolio portfolio;

    public User(String username, Portfolio portfolio) {
        this.username = username;
        this.portfolio = portfolio;
    }

    public String getUsername() {
        return username;
    }

    public Portfolio getPortfolio() {
        return portfolio;
    }
}
