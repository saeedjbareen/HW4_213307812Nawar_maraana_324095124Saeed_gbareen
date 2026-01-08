package main;

import java.awt.GridLayout;
import java.io.*;
import java.net.Socket;
import javax.swing.*;

public class GUIClient {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 9999;
    private Socket socket;
    private ObjectOutputStream output;
    private ObjectInputStream input;

    private JFrame frame;
    private JButton disconnectButton;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(GUIClient::new);
    }

    public GUIClient() {
        setupConnection();
        setupGUI();
    }

    private void setupConnection() {
        try {
            socket = new Socket(SERVER_HOST, SERVER_PORT);
            output = new ObjectOutputStream(socket.getOutputStream());
            output.flush();
            input = new ObjectInputStream(socket.getInputStream());
        } catch (IOException e) {
            showError("Could not connect to server.");
        }
    }

    private void setupGUI() {
        frame = new JFrame("Business Client");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 300);

        JPanel panel = new JPanel(new GridLayout(6, 2));
        JTextField businessIdField = new JTextField();
        JTextField businessNameField = new JTextField();
        JComboBox<String> itemBox = new JComboBox<>(new String[]{"Sunglasses", "Belt", "Scarf"});
        JTextField quantityField = new JTextField();
        JButton sendButton = new JButton("Send");
        disconnectButton = new JButton("Disconnect");
        disconnectButton.setVisible(false); // יופיע רק אחרי קוד 100

        panel.add(new JLabel("Business ID (min 5 digits):"));
        panel.add(businessIdField);
        panel.add(new JLabel("Business Name:"));
        panel.add(businessNameField);
        panel.add(new JLabel("Item:"));
        panel.add(itemBox);
        panel.add(new JLabel("Quantity:"));
        panel.add(quantityField);
        panel.add(sendButton);
        panel.add(disconnectButton);

        frame.add(panel);
        frame.setVisible(true);

        sendButton.addActionListener(e -> sendData(
                businessIdField.getText(),
                businessNameField.getText(),
                (String) itemBox.getSelectedItem(),
                quantityField.getText()
        ));

        disconnectButton.addActionListener(e -> disconnect());
    }

    private void sendData(String businessId, String businessName, String item, String quantityStr) {
        try {
            if (businessId.isEmpty() || !businessId.matches("\\d{5,}")) {
                showError("Business ID must be at least 5 digits.");
                return;
            }
            if (businessName.isEmpty()) {
                showError("Business Name cannot be empty.");
                return;
            }
            int quantity = Integer.parseInt(quantityStr);
            if (quantity <= 0) {
                showError("Quantity must be positive.");
                return;
            }

            // המרת פריטים ל־lowercase
            item = switch(item) {
                case "Sunglasses" -> "sunglasses";
                case "Belt" -> "belt";
                case "Scarf" -> "scarf";
                default -> "unknown";
            };

            String request = businessId + "," + businessName + "," + item + "," + quantity;
            output.writeObject(request);
            output.flush();

            String response = (String) input.readObject();
            handleResponse(response);

        } catch (NumberFormatException e) {
            showError("Quantity must be a number.");
        } catch (Exception e) {
            showError("Error sending data: " + e.getMessage());
        }
    }

    private void handleResponse(String response) {
        switch (response) {
            case "100" -> {
                showMessage("Success! You can continue or disconnect.");
                disconnectButton.setVisible(true);
            }
            case "200" -> showMessage("Error: Missing or invalid value in the request.");
            case "201" -> showMessage("Error: Business exists but the name is incorrect.");
            case "202" -> showMessage("Error: Invalid item type or another issue occurred.");
            default -> showMessage("Error: Unknown response from the server.");
        }
    }

    private void disconnect() {
        try {
            output.writeObject("DISCONNECT");
            output.flush();
            socket.close();
            System.exit(0);
        } catch (IOException e) {
            showError("Error disconnecting: " + e.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(frame, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(frame, message, "Message", JOptionPane.INFORMATION_MESSAGE);
    }
}
