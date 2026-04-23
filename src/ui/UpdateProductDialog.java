package ui;

import model.Product;
import javax.swing.*;
import java.awt.*;

/**
 * Update Product Dialog Window
 * Provides a dedicated popup window for updating existing products
 */
public class UpdateProductDialog extends JDialog {
    private JTextField productIdField;
    private JTextField productNameField;
    private JTextField categoryField;
    private JTextField quantityField;
    private JTextField costPriceField;
    private JTextField sellingPriceField;
    private JTextField supplierField;
    private boolean confirmed = false;

    public UpdateProductDialog(Frame parent, Product product) {
        super(parent, "Update Product", true);
        initializeUI(product);
    }

    private void initializeUI(Product product) {
        setSize(520, 470);
        setLocationRelativeTo(getParent());
        setResizable(false);

        Font labelFont = new Font("Arial", Font.BOLD, 16);
        Font fieldFont = new Font("Arial", Font.PLAIN, 16);

        JPanel mainPanel = new JPanel(new GridLayout(8, 2, 12, 12));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Product ID (read-only)
        JLabel productIdLabel = new JLabel("Product ID:");
        productIdLabel.setFont(labelFont);
        mainPanel.add(productIdLabel);
        productIdField = new JTextField(String.valueOf(product.getProductId()));
        productIdField.setFont(fieldFont);
        productIdField.setEditable(false);
        mainPanel.add(productIdField);

        // Product Name
        JLabel productNameLabel = new JLabel("Product Name:");
        productNameLabel.setFont(labelFont);
        mainPanel.add(productNameLabel);
        productNameField = new JTextField(product.getProductName());
        productNameField.setFont(fieldFont);
        mainPanel.add(productNameField);

        // Category
        JLabel categoryLabel = new JLabel("Category:");
        categoryLabel.setFont(labelFont);
        mainPanel.add(categoryLabel);
        categoryField = new JTextField(product.getCategory());
        categoryField.setFont(fieldFont);
        mainPanel.add(categoryField);

        // Quantity
        JLabel quantityLabel = new JLabel("Current Qty (Use Purchase/Sales):");
        quantityLabel.setFont(labelFont);
        mainPanel.add(quantityLabel);
        quantityField = new JTextField(String.valueOf(product.getQuantity()));
        quantityField.setFont(fieldFont);
        quantityField.setEditable(false);
        quantityField.setBackground(new Color(245, 245, 245));
        mainPanel.add(quantityField);

        // Cost Price
        JLabel costPriceLabel = new JLabel("Cost Price:");
        costPriceLabel.setFont(labelFont);
        mainPanel.add(costPriceLabel);
        costPriceField = new JTextField(String.valueOf(product.getCostPrice()));
        costPriceField.setFont(fieldFont);
        costPriceField.addKeyListener(new java.awt.event.KeyListener() {
            @Override
            public void keyTyped(java.awt.event.KeyEvent e) {
                if (!Character.isDigit(e.getKeyChar()) && e.getKeyChar() != '.') e.consume();
            }
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {}
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {}
        });
        mainPanel.add(costPriceField);

        // Selling Price
        JLabel sellingPriceLabel = new JLabel("Selling Price:");
        sellingPriceLabel.setFont(labelFont);
        mainPanel.add(sellingPriceLabel);
        sellingPriceField = new JTextField(String.valueOf(product.getSellingPrice()));
        sellingPriceField.setFont(fieldFont);
        sellingPriceField.addKeyListener(new java.awt.event.KeyListener() {
            @Override
            public void keyTyped(java.awt.event.KeyEvent e) {
                if (!Character.isDigit(e.getKeyChar()) && e.getKeyChar() != '.') e.consume();
            }
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {}
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {}
        });
        mainPanel.add(sellingPriceField);

        // Supplier
        JLabel supplierLabel = new JLabel("Supplier:");
        supplierLabel.setFont(labelFont);
        mainPanel.add(supplierLabel);
        supplierField = new JTextField(product.getSupplier());
        supplierField.setFont(fieldFont);
        mainPanel.add(supplierField);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        JButton updateButton = new JButton("Update");
        JButton cancelButton = new JButton("Cancel");

        updateButton.setBackground(new Color(33, 150, 243));
        updateButton.setForeground(Color.WHITE);
        updateButton.setFont(new Font("Arial", Font.BOLD, 15));
        updateButton.setPreferredSize(new Dimension(120, 40));
        updateButton.addActionListener(e -> {
            if (validateInput()) {
                confirmed = true;
                dispose();
            }
        });

        cancelButton.setBackground(new Color(200, 200, 200));
        cancelButton.setFont(new Font("Arial", Font.BOLD, 15));
        cancelButton.setPreferredSize(new Dimension(120, 40));
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(updateButton);
        buttonPanel.add(cancelButton);

        setLayout(new BorderLayout(10, 10));
        add(mainPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private boolean validateInput() {
        if (productNameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Product name cannot be empty!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (categoryField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Category cannot be empty!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (quantityField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Quantity cannot be empty!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (costPriceField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cost price cannot be empty!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (sellingPriceField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selling price cannot be empty!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (supplierField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Supplier cannot be empty!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        try {
            int qty = Integer.parseInt(quantityField.getText());
            double costPrice = Double.parseDouble(costPriceField.getText());
            double sellingPrice = Double.parseDouble(sellingPriceField.getText());
            if (qty < 0 || costPrice < 0 || sellingPrice < 0) {
                JOptionPane.showMessageDialog(this, "Quantity and prices must be positive!", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid number format!", "Input Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    public int getProductId() {
        return Integer.parseInt(productIdField.getText());
    }

    public String getProductName() {
        return productNameField.getText().trim();
    }

    public String getCategory() {
        return categoryField.getText().trim();
    }

    public int getQuantity() {
        return Integer.parseInt(quantityField.getText().trim());
    }

    public double getCostPrice() {
        return Double.parseDouble(costPriceField.getText().trim());
    }

    public double getSellingPrice() {
        return Double.parseDouble(sellingPriceField.getText().trim());
    }

    public double getPrice() {
        return getSellingPrice();
    }

    public String getSupplier() {
        return supplierField.getText().trim();
    }

    public boolean isConfirmed() {
        return confirmed;
    }
}
