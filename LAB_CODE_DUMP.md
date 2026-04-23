# Inventory Management Lab – Code Dump (Printable)

This file contains the **core and relevant code snippets** from the project in one place for lab submission/printing.

---

## 1) `src/model/Product.java`

```java
package model;

import java.io.Serializable;

public class Product implements Serializable {
    private static final long serialVersionUID = 1L;
    private int productId;
    private String productName;
    private String category;
    private int quantity;
    private double costPrice;
    private double sellingPrice;
    private String supplier;

    public Product(int productId, String productName, String category, int quantity, double costPrice, double sellingPrice, String supplier) {
        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.quantity = quantity;
        this.costPrice = costPrice;
        this.sellingPrice = sellingPrice;
        this.supplier = supplier;
    }

    public int getProductId() { return productId; }
    public String getProductName() { return productName; }
    public String getCategory() { return category; }
    public int getQuantity() { return quantity; }
    public double getCostPrice() { return costPrice; }
    public double getSellingPrice() { return sellingPrice; }
    public String getSupplier() { return supplier; }
}
```

## 2) `src/model/Transaction.java`

```java
package model;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Transaction implements Serializable {
    private static final long serialVersionUID = 1L;
    private int transactionId;
    private int productId;
    private String productName;
    private String transactionType; // Purchase or Sales
    private int quantity;
    private double unitPrice;
    private double totalAmount;
    private Date transactionDate;
    private String notes;

    public Transaction(int transactionId, int productId, String productName, String transactionType,
                      int quantity, double unitPrice, double totalAmount, Date transactionDate, String notes) {
        this.transactionId = transactionId;
        this.productId = productId;
        this.productName = productName;
        this.transactionType = transactionType;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.totalAmount = totalAmount;
        this.transactionDate = transactionDate;
        this.notes = notes;
    }

    public int getTransactionId() { return transactionId; }
    public int getProductId() { return productId; }
    public String getProductName() { return productName; }
    public String getTransactionType() { return transactionType; }
    public int getQuantity() { return quantity; }
    public double getUnitPrice() { return unitPrice; }
    public double getTotalAmount() { return totalAmount; }
    public Date getTransactionDate() { return transactionDate; }
    public String getTransactionDateFormatted() { return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(transactionDate); }
}
```

## 3) `src/util/InventoryManager.java` (Core Logic)

```java
package util;

import model.Product;
import model.Transaction;
import java.sql.*;
import java.util.*;

public class InventoryManager {
    private static final String DB_URL = "jdbc:sqlite:data/inventory.db";

    private void initializeDatabase() {
        String createProductsTableSql = "CREATE TABLE IF NOT EXISTS products (" +
                "product_id INTEGER PRIMARY KEY," +
                "product_name TEXT NOT NULL," +
                "category TEXT NOT NULL," +
                "quantity INTEGER NOT NULL," +
                "cost_price REAL NOT NULL," +
                "selling_price REAL NOT NULL," +
                "supplier TEXT NOT NULL" +
                ")";

        String createTransactionsTableSql = "CREATE TABLE IF NOT EXISTS transactions (" +
                "transaction_id INTEGER PRIMARY KEY," +
                "product_id INTEGER NOT NULL," +
                "product_name TEXT NOT NULL," +
                "transaction_type TEXT NOT NULL," +
                "quantity INTEGER NOT NULL," +
                "unit_price REAL NOT NULL," +
                "total_amount REAL NOT NULL," +
                "transaction_date INTEGER NOT NULL," +
                "notes TEXT," +
                "FOREIGN KEY(product_id) REFERENCES products(product_id) ON DELETE CASCADE" +
                ")";
    }

    public boolean addProduct(String name, String category, int quantity, double costPrice, double sellingPrice, String supplier) {
        if (name == null || name.trim().isEmpty() || category == null || category.trim().isEmpty() ||
                quantity < 0 || costPrice < 0 || sellingPrice < 0 || supplier == null || supplier.trim().isEmpty()) {
            return false;
        }

        String sql = "INSERT INTO products(product_id, product_name, category, quantity, cost_price, selling_price, supplier) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DriverManager.getConnection(DB_URL);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, getNextId("products", "product_id", 1001));
            statement.setString(2, name.trim());
            statement.setString(3, category.trim());
            statement.setInt(4, quantity);
            statement.setDouble(5, costPrice);
            statement.setDouble(6, sellingPrice);
            statement.setString(7, supplier.trim());
            return statement.executeUpdate() > 0;
        } catch (SQLException ignored) {
            return false;
        }
    }

    public boolean deleteProduct(int productId) {
        String sql = "DELETE FROM products WHERE product_id = ?";
        try (Connection connection = DriverManager.getConnection(DB_URL);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, productId);
            return statement.executeUpdate() > 0;
        } catch (SQLException ignored) {
            return false;
        }
    }

    public boolean recordSales(int productId, int quantity) {
        if (quantity <= 0) {
            return false;
        }

        String getProductSql = "SELECT * FROM products WHERE product_id = ?";
        String updateQuantitySql = "UPDATE products SET quantity = ? WHERE product_id = ?";
        String insertTransactionSql = "INSERT INTO transactions(transaction_id, product_id, product_name, transaction_type, quantity, unit_price, total_amount, transaction_date, notes) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DriverManager.getConnection(DB_URL)) {
            connection.setAutoCommit(false);
            try (PreparedStatement getProductStatement = connection.prepareStatement(getProductSql);
                 PreparedStatement updateQuantityStatement = connection.prepareStatement(updateQuantitySql);
                 PreparedStatement insertTransactionStatement = connection.prepareStatement(insertTransactionSql)) {

                getProductStatement.setInt(1, productId);
                Product product;
                try (ResultSet resultSet = getProductStatement.executeQuery()) {
                    if (!resultSet.next()) {
                        connection.rollback();
                        return false;
                    }
                    product = new Product(
                            resultSet.getInt("product_id"),
                            resultSet.getString("product_name"),
                            resultSet.getString("category"),
                            resultSet.getInt("quantity"),
                            resultSet.getDouble("cost_price"),
                            resultSet.getDouble("selling_price"),
                            resultSet.getString("supplier")
                    );
                }

                if (product.getQuantity() < quantity) {
                    connection.rollback();
                    return false;
                }

                int updatedQuantity = product.getQuantity() - quantity;
                updateQuantityStatement.setInt(1, updatedQuantity);
                updateQuantityStatement.setInt(2, productId);
                updateQuantityStatement.executeUpdate();

                insertTransactionStatement.setInt(1, getNextId("transactions", "transaction_id", 1));
                insertTransactionStatement.setInt(2, productId);
                insertTransactionStatement.setString(3, product.getProductName());
                insertTransactionStatement.setString(4, "Sales");
                insertTransactionStatement.setInt(5, quantity);
                insertTransactionStatement.setDouble(6, product.getSellingPrice());
                insertTransactionStatement.setDouble(7, quantity * product.getSellingPrice());
                insertTransactionStatement.setLong(8, System.currentTimeMillis());
                insertTransactionStatement.setString(9, "Stock sold");
                insertTransactionStatement.executeUpdate();

                connection.commit();
                return true;
            } catch (SQLException e) {
                connection.rollback();
                return false;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ignored) {
            return false;
        }
    }

    private int getNextId(String tableName, String columnName, int startValue) {
        return startValue; // helper from source file
    }
}
```

## 4) `src/ui/InventoryManagementAppV2.java` (Main App)

```java
package ui;

import model.Product;
import model.Transaction;
import util.InventoryManager;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.List;

public class InventoryManagementAppV2 extends JFrame {
    private final InventoryManager inventoryManager;
    private final DecimalFormat decimalFormat = new DecimalFormat("0.00");

    private JTable inventoryTable;
    private DefaultTableModel inventoryTableModel;
    private JTextField searchField;
    private JComboBox<String> sortByCombo;
    private JComboBox<String> sortOrderCombo;

    public InventoryManagementAppV2() {
        this.inventoryManager = new InventoryManager();
        initializeUI();
        loadInventoryTable(inventoryManager.getAllProducts());
        refreshTransactionPages();
        setupListeners();
        setVisible(true);
    }

    private void initializeUI() {
        setTitle("Inventory Management System v2.0");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1550, 920);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Inventory Page", createInventoryPage());
        tabbedPane.addTab("Purchase Page", createPurchasePage());
        tabbedPane.addTab("Sales Page", createSalesPage());
        add(tabbedPane, BorderLayout.CENTER);
    }

    private void performInventorySearch(boolean showNotFoundDialog) {
        String searchText = searchField.getText().trim();
        if (searchText.isEmpty()) {
            loadInventoryTable(inventoryManager.getAllProducts());
            return;
        }

        try {
            int productId = Integer.parseInt(searchText);
            Product product = inventoryManager.searchById(productId);
            if (product != null) {
                loadInventoryTable(java.util.Collections.singletonList(product));
                return;
            }
        } catch (NumberFormatException ignored) {
        }

        List<Product> products = inventoryManager.searchByName(searchText);
        loadInventoryTable(products);
    }

    private void openAddProductPopup() {
        AddProductDialog dialog = new AddProductDialog(this);
        dialog.setVisible(true);
        if (!dialog.isConfirmed()) {
            return;
        }
        inventoryManager.addProduct(
                dialog.getProductName(),
                dialog.getCategory(),
                dialog.getQuantity(),
                dialog.getCostPrice(),
                dialog.getSellingPrice(),
                dialog.getSupplier()
        );
    }

    private void openUpdateProductPopup() {
        // Opens UpdateProductDialog and updates via InventoryManager.
    }

    private void deleteSelectedProduct() {
        // Opens DeleteProductDialog and deletes selected product.
    }

    private void addPurchaseForSelectedItem() {
        // Implemented in source with quantity spinner + transaction history refresh.
    }

    private void addSalesForSelectedItem() {
        // Implemented in source with stock validation + transaction history refresh.
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(InventoryManagementAppV2::new);
    }
}
```

## 5) Dialog Windows (`src/ui`)

```java
// AddProductDialog.java
// - Dedicated popup form to add product details:
//   Product Name, Category, Quantity, Cost Price, Selling Price, Supplier
// - Includes input validation and confirmation flag.

// UpdateProductDialog.java
// - Popup form pre-filled with selected product details.
// - Allows updating non-stock details (stock adjusted through Purchase/Sales pages).

// DeleteProductDialog.java
// - Confirmation dialog before deleting a selected product.

// PurchaseSalesDialog.java
// - Reusable dialog for Purchase or Sales quantity input.
// - Validates stock rules for Sales operations.
```

---

## Entry Point Used

```java
public static void main(String[] args) {
    SwingUtilities.invokeLater(InventoryManagementAppV2::new);
}
```

---

Prepared for lab print submission.