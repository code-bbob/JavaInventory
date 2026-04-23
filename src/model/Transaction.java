package model;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Transaction Class
 * Represents a purchase or sales transaction
 */
public class Transaction implements Serializable {
    private static final long serialVersionUID = 1L;
    private int transactionId;
    private int productId;
    private String productName;
    private String transactionType; // "Purchase" or "Sales"
    private int quantity;
    private double unitPrice;
    private double totalAmount;
    private Date transactionDate;
    private String notes;

    public Transaction(int transactionId, int productId, String productName, String transactionType, 
                      int quantity, double unitPrice, double totalAmount, String notes) {
        this.transactionId = transactionId;
        this.productId = productId;
        this.productName = productName;
        this.transactionType = transactionType;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.totalAmount = totalAmount;
        this.transactionDate = new Date();
        this.notes = notes;
    }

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

    // Getters
    public int getTransactionId() {
        return transactionId;
    }

    public int getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public Date getTransactionDate() {
        return transactionDate;
    }

    public String getTransactionDateFormatted() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(transactionDate);
    }

    public String getNotes() {
        return notes;
    }

    // Setters
    public void setNotes(String notes) {
        this.notes = notes;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s - %s: %d units @ $%.2f = $%.2f", 
            getTransactionDateFormatted(), transactionType, productName, quantity, unitPrice, totalAmount);
    }
}
