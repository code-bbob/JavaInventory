package ui;

import model.Product;
import javax.swing.*;
import java.awt.*;

/**
 * Purchase/Sales Dialog Window
 * Handles both purchase (increase stock) and sales (decrease stock) operations
 */
public class PurchaseSalesDialog extends JDialog {
    private JLabel productInfoLabel;
    private JLabel currentStockLabel;
    private JSpinner quantitySpinner;
    private String transactionType; // "Purchase" or "Sales"
    private int quantity = 0;
    private boolean confirmed = false;

    public PurchaseSalesDialog(Frame parent, Product product, String type) {
        super(parent, type + " - " + product.getProductName(), true);
        this.transactionType = type;
        initializeUI(product);
    }

    private void initializeUI(Product product) {
        setSize(450, 300);
        setLocationRelativeTo(getParent());
        setResizable(false);

        Color headerColor = transactionType.equals("Purchase") ? new Color(76, 175, 80) : new Color(244, 67, 54);

        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(headerColor);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        JLabel headerLabel = new JLabel(transactionType + " Transaction");
        headerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        headerLabel.setForeground(Color.WHITE);
        headerPanel.add(headerLabel);

        // Product Info Panel
        JPanel infoPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        infoPanel.add(new JLabel("Product ID:"));
        infoPanel.add(new JLabel(String.valueOf(product.getProductId())));

        infoPanel.add(new JLabel("Product Name:"));
        productInfoLabel = new JLabel(product.getProductName());
        productInfoLabel.setFont(new Font("Arial", Font.BOLD, 12));
        infoPanel.add(productInfoLabel);

        infoPanel.add(new JLabel("Current Stock:"));
        currentStockLabel = new JLabel(String.valueOf(product.getQuantity()) + " units");
        currentStockLabel.setFont(new Font("Arial", Font.BOLD, 12));
        currentStockLabel.setForeground(product.getQuantity() > 10 ? new Color(76, 175, 80) : new Color(244, 67, 54));
        infoPanel.add(currentStockLabel);

        // Quantity Selection
        JPanel quantityPanel = new JPanel(new GridLayout(2, 1, 5, 10));
        quantityPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel quantityLabel = new JLabel(transactionType + " Quantity:");
        quantityLabel.setFont(new Font("Arial", Font.BOLD, 12));
        quantityPanel.add(quantityLabel);

        SpinnerModel model = new SpinnerNumberModel(1, 1, 10000, 1);
        quantitySpinner = new JSpinner(model);
        quantitySpinner.setFont(new Font("Arial", Font.PLAIN, 14));
        quantityPanel.add(quantitySpinner);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        JButton confirmButton = new JButton("Confirm " + transactionType);
        JButton cancelButton = new JButton("Cancel");

        confirmButton.setBackground(headerColor);
        confirmButton.setForeground(Color.WHITE);
        confirmButton.setPreferredSize(new Dimension(150, 35));
        confirmButton.addActionListener(e -> {
            quantity = (Integer) quantitySpinner.getValue();
            if (transactionType.equals("Sales") && quantity > product.getQuantity()) {
                JOptionPane.showMessageDialog(this, "Cannot sell more than available stock!", "Insufficient Stock", JOptionPane.WARNING_MESSAGE);
                return;
            }
            confirmed = true;
            dispose();
        });

        cancelButton.setBackground(new Color(200, 200, 200));
        cancelButton.setPreferredSize(new Dimension(100, 35));
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);

        // Main Layout
        setLayout(new BorderLayout());
        add(headerPanel, BorderLayout.NORTH);
        add(infoPanel, BorderLayout.CENTER);
        add(quantityPanel, BorderLayout.WEST);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    public int getQuantity() {
        return quantity;
    }

    public boolean isConfirmed() {
        return confirmed;
    }
}
