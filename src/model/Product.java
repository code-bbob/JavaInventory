package model;

import java.io.Serializable;

/**
 * Product Model Class
 * Represents a product in the inventory
 */
public class Product implements Serializable {
    private static final long serialVersionUID = 1L;
    private int productId;
    private String productName;
    private String category;
    private int quantity;
    private double costPrice;
    private double sellingPrice;
    private String supplier;

    /**
     * Constructor for Product
     */
    public Product(int productId, String productName, String category, int quantity, double costPrice, double sellingPrice, String supplier) {
        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.quantity = quantity;
        this.costPrice = costPrice;
        this.sellingPrice = sellingPrice;
        this.supplier = supplier;
    }

    public Product(int productId, String productName, String category, int quantity, double price, String supplier) {
        this(productId, productName, category, quantity, price, price, supplier);
    }

    /**
     * Getters and Setters
     */
    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getCostPrice() {
        return costPrice;
    }

    public void setCostPrice(double costPrice) {
        this.costPrice = costPrice;
    }

    public double getSellingPrice() {
        return sellingPrice;
    }

    public void setSellingPrice(double sellingPrice) {
        this.sellingPrice = sellingPrice;
    }

    public double getPrice() {
        return sellingPrice;
    }

    public void setPrice(double price) {
        this.sellingPrice = price;
    }

    public String getSupplier() {
        return supplier;
    }

    public void setSupplier(String supplier) {
        this.supplier = supplier;
    }

    /**
     * toString method for debugging
     */
    @Override
    public String toString() {
        return "Product{" +
                "productId=" + productId +
                ", productName='" + productName + '\'' +
                ", category='" + category + '\'' +
                ", quantity=" + quantity +
                ", costPrice=" + costPrice +
                ", sellingPrice=" + sellingPrice +
                ", supplier='" + supplier + '\'' +
                '}';
    }
}
