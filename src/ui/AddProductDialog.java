package ui;

import javax.swing.*;
import java.awt.*;

/**
 * Add Product Dialog Window
 * Provides a dedicated popup window for adding new products
 */
public class AddProductDialog extends JDialog {
    private JTextField productNameField;
    private JTextField categoryField;
    private JTextField quantityField;
    private JTextField costPriceField;
    private JTextField sellingPriceField;
    private JTextField supplierField;
    private boolean confirmed = false;

    public AddProductDialog(Frame parent) {
        super(parent, "Add New Product", true);
        initializeUI();
    }

    private void initializeUI() {
        setSize(520, 430);
        setLocationRelativeTo(getParent());
        setResizable(false);

        Font labelFont = new Font("Arial", Font.BOLD, 16);
        Font fieldFont = new Font("Arial", Font.PLAIN, 16);

        JPanel mainPanel = new JPanel(new GridLayout(7, 2, 12, 12));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Product Name
        JLabel productNameLabel = new JLabel("Product Name:");
        productNameLabel.setFont(labelFont);
        mainPanel.add(productNameLabel);
        productNameField = new JTextField();
        productNameField.setFont(fieldFont);
        productNameField.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                productNameField.setBackground(new Color(232, 245, 255));
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                productNameField.setBackground(Color.WHITE);
            }
        });
        mainPanel.add(productNameField);

        // Category
        JLabel categoryLabel = new JLabel("Category:");
        categoryLabel.setFont(labelFont);
        mainPanel.add(categoryLabel);
        categoryField = new JTextField();
        categoryField.setFont(fieldFont);
        mainPanel.add(categoryField);

        // Quantity
        JLabel quantityLabel = new JLabel("Quantity:");
        quantityLabel.setFont(labelFont);
        mainPanel.add(quantityLabel);
        quantityField = new JTextField();
        quantityField.setFont(fieldFont);
        quantityField.addKeyListener(new java.awt.event.KeyListener() {
            @Override
            public void keyTyped(java.awt.event.KeyEvent e) {
                if (!Character.isDigit(e.getKeyChar())) e.consume();
            }
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {}
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {}
        });
        mainPanel.add(quantityField);

        // Cost Price
        JLabel costPriceLabel = new JLabel("Cost Price:");
        costPriceLabel.setFont(labelFont);
        mainPanel.add(costPriceLabel);
        costPriceField = new JTextField();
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
        sellingPriceField = new JTextField();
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
        supplierField = new JTextField();
        supplierField.setFont(fieldFont);
        mainPanel.add(supplierField);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        JButton addButton = new JButton("Add");
        JButton cancelButton = new JButton("Cancel");

        addButton.setBackground(new Color(76, 175, 80));
        addButton.setForeground(Color.WHITE);
        addButton.setFont(new Font("Arial", Font.BOLD, 15));
        addButton.setPreferredSize(new Dimension(120, 40));
        addButton.addActionListener(e -> {
            if (validateInput()) {
                confirmed = true;
                dispose();
            }
        });

        cancelButton.setBackground(new Color(200, 200, 200));
        cancelButton.setFont(new Font("Arial", Font.BOLD, 15));
        cancelButton.setPreferredSize(new Dimension(120, 40));
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(addButton);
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
