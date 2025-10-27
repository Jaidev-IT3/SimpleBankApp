import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.Headers;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.util.HashMap;

public class SimpleBankServer {
    private static final HashMap<String, Double> accounts = new HashMap<>();
    private static final HashMap<String, String> passwords = new HashMap<>();

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/register", SimpleBankServer::handleRegister);
        server.createContext("/login", SimpleBankServer::handleLogin);
        server.createContext("/deposit", SimpleBankServer::handleDeposit);
        server.createContext("/withdraw", SimpleBankServer::handleWithdraw);
        server.createContext("/balance", SimpleBankServer::handleBalance);

        server.setExecutor(null);
        System.out.println("✅ Java Bank Server started at http://localhost:8080");
        server.start();
    }

    // -------- Handlers --------
    private static void handleRegister(HttpExchange exchange) throws IOException {
        String query = exchange.getRequestURI().getQuery();
        String username = getParam(query, "username");
        String password = getParam(query, "password");

        if (username == null || password == null) {
            sendResponse(exchange, "❌ Missing username or password");
            return;
        }

        if (accounts.containsKey(username)) {
            sendResponse(exchange, "⚠️ Account already exists!");
            return;
        }

        accounts.put(username, 0.0);
        passwords.put(username, password);
        sendResponse(exchange, "✅ Account created for " + username);
    }

    private static void handleLogin(HttpExchange exchange) throws IOException {
        String query = exchange.getRequestURI().getQuery();
        String username = getParam(query, "username");
        String password = getParam(query, "password");

        if (!accounts.containsKey(username)) {
            sendResponse(exchange, "❌ Account not found");
            return;
        }

        if (!passwords.get(username).equals(password)) {
            sendResponse(exchange, "❌ Incorrect password");
            return;
        }

        sendResponse(exchange, "✅ Login successful! Welcome, " + username);
    }

    private static void handleDeposit(HttpExchange exchange) throws IOException {
        String query = exchange.getRequestURI().getQuery();
        String username = getParam(query, "username");
        String amountStr = getParam(query, "amount");

        if (!accounts.containsKey(username)) {
            sendResponse(exchange, "❌ Account not found");
            return;
        }

        try {
            double amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                sendResponse(exchange, "⚠️ Invalid amount");
                return;
            }
            accounts.put(username, accounts.get(username) + amount);
            sendResponse(exchange, "💰 Deposited ₹" + amount + ". New balance: ₹" + accounts.get(username));
        } catch (Exception e) {
            sendResponse(exchange, "⚠️ Invalid amount format");
        }
    }

    private static void handleWithdraw(HttpExchange exchange) throws IOException {
        String query = exchange.getRequestURI().getQuery();
        String username = getParam(query, "username");
        String amountStr = getParam(query, "amount");

        if (!accounts.containsKey(username)) {
            sendResponse(exchange, "❌ Account not found");
            return;
        }

        try {
            double amount = Double.parseDouble(amountStr);
            double balance = accounts.get(username);

            if (amount <= 0) {
                sendResponse(exchange, "⚠️ Invalid amount");
                return;
            }

            if (amount > balance) {
                sendResponse(exchange, "❌ Insufficient balance");
                return;
            }

            accounts.put(username, balance - amount);
            sendResponse(exchange, "💸 Withdrawn ₹" + amount + ". New balance: ₹" + accounts.get(username));
        } catch (Exception e) {
            sendResponse(exchange, "⚠️ Invalid amount format");
        }
    }

    private static void handleBalance(HttpExchange exchange) throws IOException {
        String query = exchange.getRequestURI().getQuery();
        String username = getParam(query, "username");

        if (!accounts.containsKey(username)) {
            sendResponse(exchange, "❌ Account not found");
            return;
        }

        sendResponse(exchange, "💼 Current balance for " + username + ": ₹" + accounts.get(username));
    }

    // -------- Helper Functions --------
    private static String getParam(String query, String key) {
        if (query == null) return null;
        for (String pair : query.split("&")) {
            String[] parts = pair.split("=");
            if (parts.length == 2 && parts[0].equals(key)) {
                return parts[1];
            }
        }
        return null;
    }

    private static void sendResponse(HttpExchange exchange, String response) throws IOException {
        Headers headers = exchange.getResponseHeaders();
        headers.add("Content-Type", "text/plain; charset=UTF-8");
        headers.add("Access-Control-Allow-Origin", "*"); // ✅ CORS enabled for browser

        exchange.sendResponseHeaders(200, response.getBytes().length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(response.getBytes());
        }
    }
}
