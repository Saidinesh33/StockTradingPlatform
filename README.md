# CodeAlpha_StockTradingPlatform

A console-based stock trading simulation built in Java, demonstrating Object-Oriented Programming (OOP), with file I/O for persisting portfolio data between sessions. Built as part of the CodeAlpha Internship.

## Features
- **Live market data simulation** — view a list of stocks with prices that fluctuate on each "market tick"
- **Buy / Sell operations** — purchase or sell shares, with validation for insufficient funds or insufficient holdings
- **Portfolio tracking** — cash balance, current holdings, average cost basis, current value, and overall profit/loss (in $ and %)
- **Transaction history** — a full log of every buy/sell with timestamps
- **File persistence** — your portfolio (cash, holdings, transaction history) is saved to a text file per username and reloaded automatically the next time you run the program

## OOP Design

| Class | Responsibility |
|---|---|
| `Stock` | Represents a single stock (symbol, company, price) and simulates price fluctuation |
| `Market` | Holds the collection of all `Stock` objects, displays market data, advances the simulation |
| `Transaction` | Represents a single buy/sell event, with CSV serialization for storage |
| `Portfolio` | Manages a user's cash, holdings, transaction history, and performance calculations |
| `User` | Wraps a username with their `Portfolio` |
| `FileManager` | Handles saving/loading a `Portfolio` to/from a `.txt` file |
| `StockTradingPlatform` | Main class — console menu and program flow |

## How to Run

1. Make sure you have Java (JDK 8+) installed.
2. Compile all files:
   ```bash
   javac *.java
   ```
3. Run the program:
   ```bash
   java StockTradingPlatform
   ```
4. Enter a username — if you've used the platform before, your saved portfolio loads automatically. New users start with $10,000 virtual cash.

## Sample Menu

```
--------------------- MENU ---------------------
1. View Market Data
2. Buy Stock
3. Sell Stock
4. View Portfolio Summary
5. View Transaction History
6. Simulate Market Tick (update prices)
7. Save Portfolio
8. Save & Exit
```

## Data Persistence

Each user's portfolio is saved as `<username>_portfolio.txt` in the project directory, storing:
- Cash balance
- Initial investment (for P/L calculation)
- Current holdings with average buy price
- Full transaction history

This file is automatically created on first save and reloaded on the next run.

## Tech Stack
- Java (core, no external libraries)
- Console-based I/O using `Scanner`
- OOP principles: encapsulation, separation of concerns across classes
- File I/O using `FileWriter` / `BufferedReader` for persistence

## Project Structure
```
CodeAlpha_StockTradingPlatform/
├── Stock.java
├── Market.java
├── Transaction.java
├── Portfolio.java
├── User.java
├── FileManager.java
├── StockTradingPlatform.java
└── README.md
```

## Author
Built as part of the CodeAlpha Internship Program (Java Development domain).
