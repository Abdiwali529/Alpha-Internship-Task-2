
package stocktrading;

import java.util.*;
import java.io.*;
import java.text.SimpleDateFormat;

/**
 * CodeAlpha Java Internship - Task 2: Stock Trading Platform
 * Simulates a basic stock trading environment with buy/sell operations.
 */
public class StockTradingPlatform {

    // ---- Stock class ----
    static class Stock {
        String symbol;
        String companyName;
        double price;
        double change; // % change today

        Stock(String symbol, String companyName, double price, double change) {
            this.symbol = symbol;
            this.companyName = companyName;
            this.price = price;
            this.change = change;
        }

        void updatePrice() {
            // Simulate random price movement (-5% to +5%)
            Random rand = new Random();
            double changePercent = (rand.nextDouble() * 10) - 5;
            price = Math.round((price * (1 + changePercent / 100)) * 100.0) / 100.0;
            change = Math.round(changePercent * 100.0) / 100.0;
        }
    }

    // ---- Transaction class ----
    static class Transaction {
        String type;       // BUY or SELL
        String symbol;
        int quantity;
        double priceAtTime;
        String date;

        Transaction(String type, String symbol, int qty, double price) {
            this.type = type;
            this.symbol = symbol;
            this.quantity = qty;
            this.priceAtTime = price;
            this.date = new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date());
        }
    }

    // ---- Portfolio class ----
    static class Portfolio {
        String ownerName;
        double balance;
        Map<String, Integer> holdings; // symbol -> quantity
        List<Transaction> transactions;

        Portfolio(String name, double initialBalance) {
            this.ownerName = name;
            this.balance = initialBalance;
            this.holdings = new HashMap<>();
            this.transactions = new ArrayList<>();
        }

        boolean buyStock(Stock stock, int qty) {
            double totalCost = stock.price * qty;
            if (balance < totalCost) {
                System.out.println("  ⚠  Insufficient funds! Required: $" + String.format("%.2f", totalCost)
                        + "  Your balance: $" + String.format("%.2f", balance));
                return false;
            }
            balance -= totalCost;
            holdings.merge(stock.symbol, qty, Integer::sum);
            transactions.add(new Transaction("BUY", stock.symbol, qty, stock.price));
            System.out.printf("  ✓  You bought %d share(s) of %s @ $%.2f%n", qty, stock.symbol, stock.price);
            return true;
        }

        boolean sellStock(Stock stock, int qty) {
            int owned = holdings.getOrDefault(stock.symbol, 0);
            if (owned < qty) {
                System.out.println("  ⚠  Not enough shares! You own: " + owned);
                return false;
            }
            balance += stock.price * qty;
            holdings.put(stock.symbol, owned - qty);
            if (holdings.get(stock.symbol) == 0) holdings.remove(stock.symbol);
            transactions.add(new Transaction("SELL", stock.symbol, qty, stock.price));
            System.out.printf("  ✓  You sold %d share(s) of %s @ $%.2f%n", qty, stock.symbol, stock.price);
            return true;
        }

        double getTotalPortfolioValue(Map<String, Stock> market) {
            double total = balance;
            for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
                Stock s = market.get(entry.getKey());
                if (s != null) total += s.price * entry.getValue();
            }
            return total;
        }
    }

    // ---- Market setup ----
    static Map<String, Stock> initMarket() {
        Map<String, Stock> market = new LinkedHashMap<>();
        market.put("AAPL", new Stock("AAPL", "Apple Inc.",          182.50,  1.2));
        market.put("GOOG", new Stock("GOOG", "Alphabet Inc.",       140.30, -0.8));
        market.put("MSFT", new Stock("MSFT", "Microsoft Corp.",     415.60,  2.1));
        market.put("TSLA", new Stock("TSLA", "Tesla Inc.",          175.20, -1.5));
        market.put("AMZN", new Stock("AMZN", "Amazon.com Inc.",     188.40,  0.5));
        market.put("META", new Stock("META", "Meta Platforms",      520.10,  3.2));
        market.put("NVDA", new Stock("NVDA", "NVIDIA Corp.",        875.30,  4.1));
        return market;
    }

    // ---- Main program ----
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Map<String, Stock> market = initMarket();

        printBanner();

        System.out.print("  Enter your name: ");
        String name = sc.nextLine().trim();
        System.out.print("  Starting balance ($): ");
        double startBalance = 10000;
        try {
            startBalance = Double.parseDouble(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("  Using default balance of $10,000.");
        }

        Portfolio portfolio = new Portfolio(name, startBalance);
        System.out.println("\n  Welcome " + name + "! Your balance: $" + String.format("%.2f", startBalance));

        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("  Enter your choice: ");
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1": showMarket(market); break;
                case "2": buyStock(sc, market, portfolio); break;
                case "3": sellStock(sc, market, portfolio); break;
                case "4": showPortfolio(portfolio, market); break;
                case "5": showHistory(portfolio); break;
                case "6": updatePrices(market); break;
                case "7": running = false;
                          System.out.println("\n  Thank you " + name + "! Good luck!\n"); break;
                default:  System.out.println("  ⚠  Please enter a valid choice (1-7).");
            }
        }
        sc.close();
    }

    static void printBanner() {
        System.out.println("╔══════════════════════════════════════════════════╗");
        System.out.println("║       STOCK TRADING PLATFORM — CodeAlpha         ║");
        System.out.println("╚══════════════════════════════════════════════════╝");
    }

    static void printMenu() {
        System.out.println("\n┌─── MENU ──────────────────────────────────┐");
        System.out.println("│  1. View Market (Market Data)             │");
        System.out.println("│  2. Buy Stock                             │");
        System.out.println("│  3. Sell Stock                            │");
        System.out.println("│  4. My Portfolio                          │");
        System.out.println("│  5. Transaction History                   │");
        System.out.println("│  6. Refresh Prices                        │");
        System.out.println("│  7. Exit                                  │");
        System.out.println("└───────────────────────────────────────────┘");
    }

    static void showMarket(Map<String, Stock> market) {
        System.out.println("\n╔═══════╦══════════════════════╦══════════╦═════════╗");
        System.out.println("║ Symbol║ Company              ║ Price    ║ Change  ║");
        System.out.println("╠═══════╬══════════════════════╬══════════╬═════════╣");
        for (Stock s : market.values()) {
            String trend = s.change >= 0 ? "▲" : "▼";
            System.out.printf("║ %-5s ║ %-20s ║ $%7.2f ║ %s%5.2f%% ║%n",
                    s.symbol, s.companyName, s.price, trend, Math.abs(s.change));
        }
        System.out.println("╚═══════╩══════════════════════╩══════════╩═════════╝");
    }

    static void buyStock(Scanner sc, Map<String, Stock> market, Portfolio p) {
        showMarket(market);
        System.out.print("  Enter symbol (e.g. AAPL): ");
        String sym = sc.nextLine().trim().toUpperCase();
        Stock stock = market.get(sym);
        if (stock == null) { System.out.println("  ⚠  Symbol not found."); return; }
        System.out.print("  How many shares? ");
        try {
            int qty = Integer.parseInt(sc.nextLine().trim());
            if (qty <= 0) { System.out.println("  ⚠  Quantity must be greater than 0."); return; }
            p.buyStock(stock, qty);
            System.out.printf("  💰 Remaining balance: $%.2f%n", p.balance);
        } catch (NumberFormatException e) {
            System.out.println("  ⚠  Please enter a valid number.");
        }
    }

    static void sellStock(Scanner sc, Map<String, Stock> market, Portfolio p) {
        if (p.holdings.isEmpty()) { System.out.println("  ⚠  You don't own any shares."); return; }
        System.out.print("  Enter symbol: ");
        String sym = sc.nextLine().trim().toUpperCase();
        Stock stock = market.get(sym);
        if (stock == null) { System.out.println("  ⚠  Symbol not found."); return; }
        System.out.print("  How many shares? ");
        try {
            int qty = Integer.parseInt(sc.nextLine().trim());
            if (qty <= 0) { System.out.println("  ⚠  Quantity must be greater than 0."); return; }
            p.sellStock(stock, qty);
            System.out.printf("  💰 Remaining balance: $%.2f%n", p.balance);
        } catch (NumberFormatException e) {
            System.out.println("  ⚠  Please enter a valid number.");
        }
    }

    static void showPortfolio(Portfolio p, Map<String, Stock> market) {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.printf( "║  Name: %-42s║%n", p.ownerName);
        System.out.printf( "║  Cash Balance: $%-33.2f║%n", p.balance);
        System.out.println("╠═══════╦════════╦══════════╦═════════════════════╣");
        System.out.println("║ Symbol║ Shares ║  Price   ║  Total Value        ║");
        System.out.println("╠═══════╬════════╬══════════╬═════════════════════╣");
        if (p.holdings.isEmpty()) {
            System.out.println("║  You don't own any shares yet                   ║");
        } else {
            for (Map.Entry<String, Integer> e : p.holdings.entrySet()) {
                Stock s = market.get(e.getKey());
                double total = s != null ? s.price * e.getValue() : 0;
                System.out.printf("║ %-5s ║ %6d ║ $%7.2f ║ $%-19.2f║%n",
                        e.getKey(), e.getValue(), s != null ? s.price : 0, total);
            }
        }
        System.out.println("╠═══════╩════════╩══════════╩═════════════════════╣");
        System.out.printf( "║  TOTAL VALUE: $%-34.2f║%n", p.getTotalPortfolioValue(market));
        System.out.println("╚══════════════════════════════════════════════════╝");
    }

    static void showHistory(Portfolio p) {
        if (p.transactions.isEmpty()) {
            System.out.println("  ⚠  No transactions yet.");
            return;
        }
        System.out.println("\n  ╔══ TRANSACTION HISTORY ═════════════════════════════════════╗");
        System.out.println("  ║ Date              │ Type  │ Symbol │ Qty  │ Price/Share   ║");
        System.out.println("  ╠═══════════════════╪═══════╪════════╪══════╪═══════════════╣");
        for (Transaction t : p.transactions) {
            System.out.printf("  ║ %-17s │ %-5s │ %-6s │ %4d │ $%-13.2f║%n",
                    t.date, t.type, t.symbol, t.quantity, t.priceAtTime);
        }
        System.out.println("  ╚═══════════════════╧═══════╧════════╧══════╧═══════════════╝");
    }

    static void updatePrices(Map<String, Stock> market) {
        for (Stock s : market.values()) s.updatePrice();
        System.out.println("  ✓  Prices have been refreshed successfully.");
        showMarket(market);
    }
}