package util;

import model.Product;
import model.Transaction;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Inventory Manager Class
 * Handles all CRUD operations and business logic for inventory using SQLite DB.
 */
public class InventoryManager {
    private static final String DB_URL = "jdbc:sqlite:data/inventory.db";

    public InventoryManager() {
        initializeDatabase();
    }

    private Connection getConnection() throws SQLException {
        try {
            Files.createDirectories(Paths.get("data"));
        } catch (IOException e) {
            throw new SQLException("Could not create data directory", e);
        }

        Connection connection = DriverManager.getConnection(DB_URL);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }
        return connection;
    }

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

        try (Connection connection = getConnection(); Statement statement = connection.createStatement()) {
            statement.execute(createProductsTableSql);
            statement.execute(createTransactionsTableSql);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize database. Ensure SQLite JDBC driver is available.", e);
        }
    }

    private int getNextId(String tableName, String columnName, int startValue) {
        String sql = "SELECT COALESCE(MAX(" + columnName + ") + 1, ?) AS next_id FROM " + tableName;
        try (Connection connection = getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, startValue);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("next_id");
                }
            }
        } catch (SQLException ignored) {
        }
        return startValue;
    }

    private Product mapProduct(ResultSet resultSet) throws SQLException {
        return new Product(
                resultSet.getInt("product_id"),
                resultSet.getString("product_name"),
                resultSet.getString("category"),
                resultSet.getInt("quantity"),
                resultSet.getDouble("cost_price"),
                resultSet.getDouble("selling_price"),
                resultSet.getString("supplier")
        );
    }

    private Transaction mapTransaction(ResultSet resultSet) throws SQLException {
        return new Transaction(
                resultSet.getInt("transaction_id"),
                resultSet.getInt("product_id"),
                resultSet.getString("product_name"),
                resultSet.getString("transaction_type"),
                resultSet.getInt("quantity"),
                resultSet.getDouble("unit_price"),
                resultSet.getDouble("total_amount"),
                new Date(resultSet.getLong("transaction_date")),
                resultSet.getString("notes")
        );
    }

    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products ORDER BY product_id";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                products.add(mapProduct(resultSet));
            }
        } catch (SQLException ignored) {
        }

        return products;
    }

    public boolean addProduct(String name, String category, int quantity, double costPrice, double sellingPrice, String supplier) {
        if (name == null || name.trim().isEmpty() || category == null || category.trim().isEmpty() ||
                quantity < 0 || costPrice < 0 || sellingPrice < 0 || supplier == null || supplier.trim().isEmpty()) {
            return false;
        }

        int nextProductId = getNextId("products", "product_id", 1001);
        String sql = "INSERT INTO products(product_id, product_name, category, quantity, cost_price, selling_price, supplier) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, nextProductId);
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

    public boolean addProduct(String name, String category, int quantity, double price, String supplier) {
        return addProduct(name, category, quantity, price, price, supplier);
    }

    public boolean updateProduct(int productId, String name, String category, int quantity, double costPrice, double sellingPrice, String supplier) {
        if (name == null || name.trim().isEmpty() || category == null || category.trim().isEmpty() ||
                quantity < 0 || costPrice < 0 || sellingPrice < 0 || supplier == null || supplier.trim().isEmpty()) {
            return false;
        }

        String updateProductSql = "UPDATE products SET product_name = ?, category = ?, cost_price = ?, selling_price = ?, supplier = ? WHERE product_id = ?";
        String updateTransactionNamesSql = "UPDATE transactions SET product_name = ? WHERE product_id = ?";

        try (Connection connection = getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement updateProductStatement = connection.prepareStatement(updateProductSql);
                 PreparedStatement updateTransactionStatement = connection.prepareStatement(updateTransactionNamesSql)) {
                updateProductStatement.setString(1, name.trim());
                updateProductStatement.setString(2, category.trim());
                updateProductStatement.setDouble(3, costPrice);
                updateProductStatement.setDouble(4, sellingPrice);
                updateProductStatement.setString(5, supplier.trim());
                updateProductStatement.setInt(6, productId);

                int updatedProducts = updateProductStatement.executeUpdate();
                if (updatedProducts == 0) {
                    connection.rollback();
                    return false;
                }

                updateTransactionStatement.setString(1, name.trim());
                updateTransactionStatement.setInt(2, productId);
                updateTransactionStatement.executeUpdate();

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

    public boolean updateProduct(int productId, String name, String category, int quantity, double price, String supplier) {
        return updateProduct(productId, name, category, quantity, price, price, supplier);
    }

    public boolean deleteProduct(int productId) {
        String sql = "DELETE FROM products WHERE product_id = ?";
        try (Connection connection = getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, productId);
            return statement.executeUpdate() > 0;
        } catch (SQLException ignored) {
            return false;
        }
    }

    public List<Product> searchByName(String name) {
        List<Product> results = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE LOWER(product_name) LIKE ? ORDER BY product_id";

        try (Connection connection = getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "%" + name.toLowerCase().trim() + "%");
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    results.add(mapProduct(resultSet));
                }
            }
        } catch (SQLException ignored) {
        }

        return results;
    }

    public Product searchById(int productId) {
        String sql = "SELECT * FROM products WHERE product_id = ?";
        try (Connection connection = getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, productId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapProduct(resultSet);
                }
            }
        } catch (SQLException ignored) {
        }
        return null;
    }

    public List<Product> sortByName(boolean ascending) {
        return getSortedProducts("product_name", ascending);
    }

    public List<Product> sortById(boolean ascending) {
        return getSortedProducts("product_id", ascending);
    }

    public List<Product> sortByPrice(boolean ascending) {
        return getSortedProducts("selling_price", ascending);
    }

    public List<Product> sortByQuantity(boolean ascending) {
        return getSortedProducts("quantity", ascending);
    }

    private List<Product> getSortedProducts(String orderByColumn, boolean ascending) {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products ORDER BY " + orderByColumn + (ascending ? " ASC" : " DESC");

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                products.add(mapProduct(resultSet));
            }
        } catch (SQLException ignored) {
        }

        return products;
    }

    public int getProductCount() {
        String sql = "SELECT COUNT(*) AS product_count FROM products";
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getInt("product_count");
            }
        } catch (SQLException ignored) {
        }
        return 0;
    }

    public boolean productExists(int productId) {
        return searchById(productId) != null;
    }

    public boolean recordPurchase(int productId, int quantity) {
        if (quantity <= 0) {
            return false;
        }

        String getProductSql = "SELECT * FROM products WHERE product_id = ?";
        String updateQuantitySql = "UPDATE products SET quantity = ? WHERE product_id = ?";
        String insertTransactionSql = "INSERT INTO transactions(transaction_id, product_id, product_name, transaction_type, quantity, unit_price, total_amount, transaction_date, notes) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = getConnection()) {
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
                    product = mapProduct(resultSet);
                }

                int updatedQuantity = product.getQuantity() + quantity;
                updateQuantityStatement.setInt(1, updatedQuantity);
                updateQuantityStatement.setInt(2, productId);
                updateQuantityStatement.executeUpdate();

                int nextTransactionId = getNextId("transactions", "transaction_id", 1);
                double unitPrice = product.getCostPrice();
                long now = System.currentTimeMillis();

                insertTransactionStatement.setInt(1, nextTransactionId);
                insertTransactionStatement.setInt(2, productId);
                insertTransactionStatement.setString(3, product.getProductName());
                insertTransactionStatement.setString(4, "Purchase");
                insertTransactionStatement.setInt(5, quantity);
                insertTransactionStatement.setDouble(6, unitPrice);
                insertTransactionStatement.setDouble(7, quantity * unitPrice);
                insertTransactionStatement.setLong(8, now);
                insertTransactionStatement.setString(9, "Stock purchased");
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

    public boolean recordSales(int productId, int quantity) {
        if (quantity <= 0) {
            return false;
        }

        String getProductSql = "SELECT * FROM products WHERE product_id = ?";
        String updateQuantitySql = "UPDATE products SET quantity = ? WHERE product_id = ?";
        String insertTransactionSql = "INSERT INTO transactions(transaction_id, product_id, product_name, transaction_type, quantity, unit_price, total_amount, transaction_date, notes) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = getConnection()) {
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
                    product = mapProduct(resultSet);
                }

                if (product.getQuantity() < quantity) {
                    connection.rollback();
                    return false;
                }

                int updatedQuantity = product.getQuantity() - quantity;
                updateQuantityStatement.setInt(1, updatedQuantity);
                updateQuantityStatement.setInt(2, productId);
                updateQuantityStatement.executeUpdate();

                int nextTransactionId = getNextId("transactions", "transaction_id", 1);
                double unitPrice = product.getSellingPrice();
                long now = System.currentTimeMillis();

                insertTransactionStatement.setInt(1, nextTransactionId);
                insertTransactionStatement.setInt(2, productId);
                insertTransactionStatement.setString(3, product.getProductName());
                insertTransactionStatement.setString(4, "Sales");
                insertTransactionStatement.setInt(5, quantity);
                insertTransactionStatement.setDouble(6, unitPrice);
                insertTransactionStatement.setDouble(7, quantity * unitPrice);
                insertTransactionStatement.setLong(8, now);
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

    public boolean updatePurchaseTransactionQuantity(int transactionId, int newQuantity) {
        return updateTransactionQuantity(transactionId, newQuantity, "Purchase", "Stock purchased (edited)");
    }

    public boolean deletePurchaseTransaction(int transactionId) {
        return deleteTransaction(transactionId, "Purchase");
    }

    public boolean updateSalesTransactionQuantity(int transactionId, int newQuantity) {
        return updateTransactionQuantity(transactionId, newQuantity, "Sales", "Stock sold (edited)");
    }

    public boolean deleteSalesTransaction(int transactionId) {
        return deleteTransaction(transactionId, "Sales");
    }

    private boolean updateTransactionQuantity(int transactionId, int newQuantity, String transactionType, String notes) {
        if (newQuantity <= 0) {
            return false;
        }

        String getTransactionSql = "SELECT * FROM transactions WHERE transaction_id = ? AND transaction_type = ?";
        String getProductSql = "SELECT * FROM products WHERE product_id = ?";
        String updateProductSql = "UPDATE products SET quantity = ? WHERE product_id = ?";
        String updateTransactionSql = "UPDATE transactions SET quantity = ?, total_amount = ?, notes = ? WHERE transaction_id = ?";

        try (Connection connection = getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement getTransactionStatement = connection.prepareStatement(getTransactionSql);
                 PreparedStatement getProductStatement = connection.prepareStatement(getProductSql);
                 PreparedStatement updateProductStatement = connection.prepareStatement(updateProductSql);
                 PreparedStatement updateTransactionStatement = connection.prepareStatement(updateTransactionSql)) {

                getTransactionStatement.setInt(1, transactionId);
                getTransactionStatement.setString(2, transactionType);

                Transaction transaction;
                try (ResultSet transactionResult = getTransactionStatement.executeQuery()) {
                    if (!transactionResult.next()) {
                        connection.rollback();
                        return false;
                    }
                    transaction = mapTransaction(transactionResult);
                }

                getProductStatement.setInt(1, transaction.getProductId());
                Product product;
                try (ResultSet productResult = getProductStatement.executeQuery()) {
                    if (!productResult.next()) {
                        connection.rollback();
                        return false;
                    }
                    product = mapProduct(productResult);
                }

                int oldQuantity = transaction.getQuantity();
                int updatedStock = "Purchase".equals(transactionType)
                        ? product.getQuantity() + (newQuantity - oldQuantity)
                        : product.getQuantity() + (oldQuantity - newQuantity);

                if (updatedStock < 0) {
                    connection.rollback();
                    return false;
                }

                updateProductStatement.setInt(1, updatedStock);
                updateProductStatement.setInt(2, product.getProductId());
                updateProductStatement.executeUpdate();

                updateTransactionStatement.setInt(1, newQuantity);
                updateTransactionStatement.setDouble(2, newQuantity * transaction.getUnitPrice());
                updateTransactionStatement.setString(3, notes);
                updateTransactionStatement.setInt(4, transactionId);
                updateTransactionStatement.executeUpdate();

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

    private boolean deleteTransaction(int transactionId, String transactionType) {
        String getTransactionSql = "SELECT * FROM transactions WHERE transaction_id = ? AND transaction_type = ?";
        String getProductSql = "SELECT * FROM products WHERE product_id = ?";
        String updateProductSql = "UPDATE products SET quantity = ? WHERE product_id = ?";
        String deleteTransactionSql = "DELETE FROM transactions WHERE transaction_id = ?";

        try (Connection connection = getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement getTransactionStatement = connection.prepareStatement(getTransactionSql);
                 PreparedStatement getProductStatement = connection.prepareStatement(getProductSql);
                 PreparedStatement updateProductStatement = connection.prepareStatement(updateProductSql);
                 PreparedStatement deleteTransactionStatement = connection.prepareStatement(deleteTransactionSql)) {

                getTransactionStatement.setInt(1, transactionId);
                getTransactionStatement.setString(2, transactionType);

                Transaction transaction;
                try (ResultSet transactionResult = getTransactionStatement.executeQuery()) {
                    if (!transactionResult.next()) {
                        connection.rollback();
                        return false;
                    }
                    transaction = mapTransaction(transactionResult);
                }

                getProductStatement.setInt(1, transaction.getProductId());
                Product product;
                try (ResultSet productResult = getProductStatement.executeQuery()) {
                    if (!productResult.next()) {
                        connection.rollback();
                        return false;
                    }
                    product = mapProduct(productResult);
                }

                int updatedStock = "Purchase".equals(transactionType)
                        ? product.getQuantity() - transaction.getQuantity()
                        : product.getQuantity() + transaction.getQuantity();

                if (updatedStock < 0) {
                    connection.rollback();
                    return false;
                }

                updateProductStatement.setInt(1, updatedStock);
                updateProductStatement.setInt(2, product.getProductId());
                updateProductStatement.executeUpdate();

                deleteTransactionStatement.setInt(1, transactionId);
                deleteTransactionStatement.executeUpdate();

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

    public List<Transaction> getAllTransactions() {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT * FROM transactions ORDER BY transaction_id";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                transactions.add(mapTransaction(resultSet));
            }
        } catch (SQLException ignored) {
        }

        return transactions;
    }

    public List<Transaction> getProductTransactions(int productId) {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE product_id = ? ORDER BY transaction_id";

        try (Connection connection = getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, productId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    transactions.add(mapTransaction(resultSet));
                }
            }
        } catch (SQLException ignored) {
        }

        return transactions;
    }

    public List<Transaction> getTransactionsByType(String type) {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE transaction_type = ? ORDER BY transaction_id";

        try (Connection connection = getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, type);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    transactions.add(mapTransaction(resultSet));
                }
            }
        } catch (SQLException ignored) {
        }

        return transactions;
    }

    public int getTransactionCount() {
        String sql = "SELECT COUNT(*) AS transaction_count FROM transactions";
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getInt("transaction_count");
            }
        } catch (SQLException ignored) {
        }
        return 0;
    }
}
