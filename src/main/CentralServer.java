package main;

import java.io.*;
import java.net.*;
import java.util.*;

public class CentralServer {

    private static final int PORT = 9999;

    // רשימת עסקים – נעולה לניהול concurrency
    private static final Map<String, Client> businessesMap =
            Collections.synchronizedMap(new HashMap<>());

    public static void main(String[] args) {
        System.out.println("Server is running on port 9999...");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket socket = serverSocket.accept();
                new ClientHandler(socket).start();
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }

    // ================= Thread לכל לקוח =================
    private static class ClientHandler extends Thread {

        private final Socket socket;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try (
                ObjectOutputStream output = new ObjectOutputStream(socket.getOutputStream());
                ObjectInputStream input = new ObjectInputStream(socket.getInputStream());
            ) {
                output.flush();

                while (true) {
                    String request = (String) input.readObject();

                    if (request.equalsIgnoreCase("DISCONNECT")) {
                        System.out.println("Client disconnected.");
                        break;
                    }

                    String responseCode = processRequest(request);
                    output.writeObject(responseCode);
                    output.flush();
                }

            } catch (IOException | ClassNotFoundException e) {
                System.err.println("Client error: " + e.getMessage());
            } finally {
                try { socket.close(); } catch (IOException ignored) {}
            }
        }

        // ================= לוגיקה עסקית =================
        private String processRequest(String request) {

            // פורמט: businessId,businessName,item,quantity
            String[] data = request.split(",");

            if (data.length != 4) {
                return "200"; // נתונים חסרים
            }

            String businessId = data[0].trim();
            String businessName = data[1].trim();
            String item = data[2].trim().toLowerCase();
            int quantity;

            try {
                quantity = Integer.parseInt(data[3].trim());
            } catch (NumberFormatException e) {
                return "200"; // כמות לא מספרית
            }

            if (quantity <= 0) {
                return "202"; // מקרה קצה: כמות לא חוקית
            }

            // המרה מ־GUI מספרי אם נשלח (1,2,3)
            switch(item) {
                case "1" -> item = "sunglasses";
                case "2" -> item = "belt";
                case "3" -> item = "scarf";
            }

            synchronized (businessesMap) {

                Client business = businessesMap.get(businessId);

                // עסק חדש
                if (business == null) {
                    business = new Client(businessId, businessName);
                    businessesMap.put(businessId, business);
                    System.out.println("Added new business: " + businessName);
                }
                // עסק קיים – בדיקת התאמה
                else if (!business.getBusinessName().equalsIgnoreCase(businessName)) {
                    return "201"; // אי התאמה שם–מספר עסק
                }

                try {
                    business.updateQuantity(item, quantity);
                    System.out.println("Updated " + businessName + ": " + item + " x" + quantity);
                } catch (IllegalArgumentException e) {
                    return "202"; // פריט לא חוקי
                }
            }

            return "100"; // הצלחה
        }
    }
}
