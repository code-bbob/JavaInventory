package ui;

import model.Product;
import model.Transaction;
import util.InventoryManager;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.MouseAdapter;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class InventoryManagementAppV2 extends JFrame {
    private final InventoryManager inventoryManager;
    private final DecimalFormat decimalFormat = new DecimalFormat("0.00");

    private JTable inventoryTable;
    private DefaultTableModel inventoryTableModel;
    private JTextField searchField;
    private JComboBox<String> sortByCombo;
    private JComboBox<String> sortOrderCombo;
    private JLabel inventoryStatusLabel;

    private JComboBox<ProductComboItem> purchaseProductCombo;
    private JSpinner purchaseQuantitySpinner;
    private JLabel selectedStockLabel;
    private JLabel selectedCostLabel;
    private JLabel purchaseStatusLabel;
    private JTable purchaseHistoryTable;
    private DefaultTableModel purchaseHistoryTableModel;

    private JComboBox<ProductComboItem> salesProductCombo;
    private JSpinner salesQuantitySpinner;
    private JLabel selectedSalesStockLabel;
    private JLabel selectedSellingPriceLabel;
    private JLabel salesStatusLabel;
    private JTable salesHistoryTable;
    private DefaultTableModel salesHistoryTableModel;

    private static class ProductComboItem {
        private final int productId;
        private final String name;

        private ProductComboItem(int productId, String name) {
            this.productId = productId;
            this.name = name;
        }

        @Override
        public String toString() {
            return productId + " - " + name;
        }
    }

    public InventoryManagementAppV2() {
        applyLargeUIFontDefaults();
        this.inventoryManager = new InventoryManager();
        initializeUI();
        loadInventoryTable(inventoryManager.getAllProducts());
        refreshTransactionPages();
        setupListeners();
        setVisible(true);
    }

    private void applyLargeUIFontDefaults() {
        Font largeFont = new Font("Arial", Font.PLAIN, 16);
        Font largeBoldFont = new Font("Arial", Font.BOLD, 16);

        UIManager.put("Label.font", largeFont);
        UIManager.put("Button.font", largeBoldFont);
        UIManager.put("TextField.font", largeFont);
        UIManager.put("ComboBox.font", largeFont);
        UIManager.put("Spinner.font", largeFont);
        UIManager.put("Table.font", largeFont);
        UIManager.put("TableHeader.font", largeBoldFont);
        UIManager.put("TabbedPane.font", largeBoldFont);
        UIManager.put("Menu.font", largeBoldFont);
        UIManager.put("MenuItem.font", largeFont);
        UIManager.put("OptionPane.messageFont", largeFont);
        UIManager.put("OptionPane.buttonFont", largeBoldFont);
        UIManager.put("TitledBorder.font", largeBoldFont);
    }

    private void initializeUI() {
        setTitle("Inventory Management System v2.0");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1550, 920);
        setLocationRelativeTo(null);

        createMenuBar();

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Inventory Page", createInventoryPage());
        tabbedPane.addTab("Purchase Page", createPurchasePage());
        tabbedPane.addTab("Sales Page", createSalesPage());

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createInventoryPage() {
        JPanel page = new JPanel(new BorderLayout(12, 12));
        page.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel titleLabel = new JLabel("Inventory Page - All Items", SwingConstants.LEFT);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        page.add(titleLabel, BorderLayout.NORTH);

        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));
        leftPanel.add(createInventoryControlsPanel(), BorderLayout.NORTH);
        leftPanel.add(createInventoryActionsPanel(), BorderLayout.SOUTH);

        page.add(leftPanel, BorderLayout.WEST);
        page.add(createInventoryTablePanel(), BorderLayout.CENTER);
        page.add(createInventoryStatusPanel(), BorderLayout.SOUTH);

        return page;
    }

    private JPanel createInventoryControlsPanel() {
        JPanel panel = new JPanel(new GridLayout(7, 1, 8, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Find Items"));
        panel.setPreferredSize(new Dimension(320, 340));

        panel.add(new JLabel("Search by Product Name or ID"));
        searchField = new JTextField();
        panel.add(searchField);

        searchField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                searchField.setBackground(new Color(232, 245, 255));
            }

            @Override
            public void focusLost(FocusEvent e) {
                searchField.setBackground(Color.WHITE);
            }
        });

        JButton searchButton = createActionButton("Search", new Color(63, 81, 181));
        searchButton.addActionListener(e -> performInventorySearch(true));
        panel.add(searchButton);

        panel.add(new JLabel("Sort By"));
        sortByCombo = new JComboBox<>(new String[]{"Name", "ID", "Price", "Quantity"});
        panel.add(sortByCombo);

        panel.add(new JLabel("Order"));
        sortOrderCombo = new JComboBox<>(new String[]{"Ascending", "Descending"});
        panel.add(sortOrderCombo);

        return panel;
    }

    private JPanel createInventoryActionsPanel() {
        JPanel panel = new JPanel(new GridLayout(4, 1, 8, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Inventory Actions"));

        JButton addButton = createActionButton("Add Product", new Color(76, 175, 80));
        JButton updateButton = createActionButton("Update Product", new Color(33, 150, 243));
        JButton deleteButton = createActionButton("Delete Product", new Color(244, 67, 54));
        JButton refreshButton = createActionButton("Refresh List", new Color(96, 125, 139));

        addButton.addActionListener(e -> openAddProductPopup());
        updateButton.addActionListener(e -> openUpdateProductPopup());
        deleteButton.addActionListener(e -> deleteSelectedProduct());
        refreshButton.addActionListener(e -> {
            searchField.setText("");
            loadInventoryTable(inventoryManager.getAllProducts());
            refreshTransactionPages();
        });

        panel.add(addButton);
        panel.add(updateButton);
        panel.add(deleteButton);
        panel.add(refreshButton);

        return panel;
    }

    private JPanel createInventoryTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("All Inventory Items"));

        String[] columns = {"Product ID", "Name", "Category", "Quantity", "Cost Price", "Selling Price", "Supplier"};
        inventoryTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        inventoryTable = new JTable(inventoryTableModel);
        inventoryTable.setRowHeight(34);
        inventoryTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        inventoryTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int selectedRow = inventoryTable.getSelectedRow();
                if (selectedRow >= 0) {
                    int modelRow = inventoryTable.convertRowIndexToModel(selectedRow);
                    inventoryStatusLabel.setText("Selected: " + inventoryTableModel.getValueAt(modelRow, 1));
                }
            }
        });

        panel.add(new JScrollPane(inventoryTable), BorderLayout.CENTER);
        return panel;
    }

    private void setupListeners() {
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                performInventorySearch(false);
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                performInventorySearch(false);
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                performInventorySearch(false);
            }
        });

        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    performInventorySearch(true);
                }
            }
        });

        sortByCombo.addItemListener(e -> applySort());
        sortOrderCombo.addItemListener(e -> applySort());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                inventoryStatusLabel.setText("Ready");
            }

            @Override
            public void windowClosing(WindowEvent e) {
                inventoryStatusLabel.setText("Closing...");
            }
        });
    }

    private void applySort() {
        if (sortByCombo == null || sortOrderCombo == null) {
            return;
        }

        String sortBy = (String) sortByCombo.getSelectedItem();
        boolean ascending = "Ascending".equals(sortOrderCombo.getSelectedItem());
        List<Product> sorted;

        if ("ID".equals(sortBy)) {
            sorted = inventoryManager.sortById(ascending);
        } else if ("Price".equals(sortBy)) {
            sorted = inventoryManager.sortByPrice(ascending);
        } else if ("Quantity".equals(sortBy)) {
            sorted = inventoryManager.sortByQuantity(ascending);
        } else {
            sorted = inventoryManager.sortByName(ascending);
        }

        loadInventoryTable(sorted);
        inventoryStatusLabel.setText("Sorted by " + sortBy + " (" + (ascending ? "Ascending" : "Descending") + ")");
    }

    private JPanel createInventoryStatusPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        inventoryStatusLabel = new JLabel("Ready");
        panel.add(inventoryStatusLabel);
        return panel;
    }

    private JPanel createPurchasePage() {
        JPanel page = new JPanel(new BorderLayout(12, 12));
        page.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel titleLabel = new JLabel("Purchase Page - Add / Edit / Delete Purchase", SwingConstants.LEFT);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        page.add(titleLabel, BorderLayout.NORTH);

        page.add(createPurchaseEntryPanel(), BorderLayout.WEST);
        page.add(createPurchaseHistoryPanel(), BorderLayout.CENTER);
        page.add(createPurchaseStatusPanel(), BorderLayout.SOUTH);

        return page;
    }

    private JPanel createPurchaseEntryPanel() {
        JPanel panel = new JPanel(new GridLayout(12, 1, 8, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Purchase Controls"));
        panel.setPreferredSize(new Dimension(390, 520));

        JLabel productLabel = new JLabel("Select Item:");
        productLabel.setFont(new Font("Arial", Font.BOLD, 17));
        panel.add(productLabel);

        purchaseProductCombo = new JComboBox<>();
        purchaseProductCombo.addActionListener(e -> updateSelectedPurchaseProductInfo());
        panel.add(purchaseProductCombo);

        JLabel currentStockTitle = new JLabel("Current Stock:");
        currentStockTitle.setFont(new Font("Arial", Font.BOLD, 17));
        panel.add(currentStockTitle);

        selectedStockLabel = new JLabel("-");
        panel.add(selectedStockLabel);

        JLabel costPriceTitle = new JLabel("Cost Price:");
        costPriceTitle.setFont(new Font("Arial", Font.BOLD, 17));
        panel.add(costPriceTitle);

        selectedCostLabel = new JLabel("-");
        panel.add(selectedCostLabel);

        JLabel quantityLabel = new JLabel("Purchase Quantity:");
        quantityLabel.setFont(new Font("Arial", Font.BOLD, 17));
        panel.add(quantityLabel);

        purchaseQuantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 100000, 1));
        panel.add(purchaseQuantitySpinner);

        JButton addPurchaseButton = createActionButton("Add Purchase", new Color(76, 175, 80));
        addPurchaseButton.addActionListener(e -> addPurchaseForSelectedItem());
        panel.add(addPurchaseButton);

        JButton editPurchaseButton = createActionButton("Edit Selected Purchase", new Color(33, 150, 243));
        editPurchaseButton.addActionListener(e -> editSelectedPurchaseTransaction());
        panel.add(editPurchaseButton);

        JButton deletePurchaseButton = createActionButton("Delete Selected Purchase", new Color(244, 67, 54));
        deletePurchaseButton.addActionListener(e -> deleteSelectedPurchaseTransaction());
        panel.add(deletePurchaseButton);

        return panel;
    }

    private JPanel createPurchaseHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Purchase History"));

        String[] columns = {"Transaction ID", "Product", "Quantity", "Cost Price", "Total", "Date"};
        purchaseHistoryTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        purchaseHistoryTable = new JTable(purchaseHistoryTableModel);
        purchaseHistoryTable.setRowHeight(34);

        panel.add(new JScrollPane(purchaseHistoryTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createPurchaseStatusPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        purchaseStatusLabel = new JLabel("Ready");
        panel.add(purchaseStatusLabel);
        return panel;
    }

    private JPanel createSalesPage() {
        JPanel page = new JPanel(new BorderLayout(12, 12));
        page.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel titleLabel = new JLabel("Sales Page - Select Item and Add Sales", SwingConstants.LEFT);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        page.add(titleLabel, BorderLayout.NORTH);

        page.add(createSalesEntryPanel(), BorderLayout.WEST);
        page.add(createSalesHistoryPanel(), BorderLayout.CENTER);
        page.add(createSalesStatusPanel(), BorderLayout.SOUTH);

        return page;
    }

    private JPanel createSalesEntryPanel() {
        JPanel panel = new JPanel(new GridLayout(12, 1, 8, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Add Sales"));
        panel.setPreferredSize(new Dimension(390, 520));

        JLabel productLabel = new JLabel("Select Item:");
        productLabel.setFont(new Font("Arial", Font.BOLD, 17));
        panel.add(productLabel);

        salesProductCombo = new JComboBox<>();
        salesProductCombo.addActionListener(e -> updateSelectedSalesProductInfo());
        panel.add(salesProductCombo);

        JLabel currentStockTitle = new JLabel("Current Stock:");
        currentStockTitle.setFont(new Font("Arial", Font.BOLD, 17));
        panel.add(currentStockTitle);

        selectedSalesStockLabel = new JLabel("-");
        panel.add(selectedSalesStockLabel);

        JLabel sellingPriceTitle = new JLabel("Selling Price:");
        sellingPriceTitle.setFont(new Font("Arial", Font.BOLD, 17));
        panel.add(sellingPriceTitle);

        selectedSellingPriceLabel = new JLabel("-");
        panel.add(selectedSellingPriceLabel);

        JLabel quantityLabel = new JLabel("Sales Quantity:");
        quantityLabel.setFont(new Font("Arial", Font.BOLD, 17));
        panel.add(quantityLabel);

        salesQuantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 100000, 1));
        panel.add(salesQuantitySpinner);

        JButton addSalesButton = createActionButton("Add Sales", new Color(255, 152, 0));
        addSalesButton.addActionListener(e -> addSalesForSelectedItem());
        panel.add(addSalesButton);

        JButton editSalesButton = createActionButton("Edit Selected Sales", new Color(33, 150, 243));
        editSalesButton.addActionListener(e -> editSelectedSalesTransaction());
        panel.add(editSalesButton);

        JButton deleteSalesButton = createActionButton("Delete Selected Sales", new Color(244, 67, 54));
        deleteSalesButton.addActionListener(e -> deleteSelectedSalesTransaction());
        panel.add(deleteSalesButton);

        return panel;
    }

    private JPanel createSalesHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Sales History"));

        String[] columns = {"Transaction ID", "Product", "Quantity", "Selling Price", "Total", "Date"};
        salesHistoryTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        salesHistoryTable = new JTable(salesHistoryTableModel);
        salesHistoryTable.setRowHeight(34);

        panel.add(new JScrollPane(salesHistoryTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createSalesStatusPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        salesStatusLabel = new JLabel("Ready");
        panel.add(salesStatusLabel);
        return panel;
    }

    private JButton createActionButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(250, 42));
        return button;
    }

    private void loadInventoryTable(List<Product> products) {
        inventoryTableModel.setRowCount(0);
        for (Product product : products) {
            Object[] row = {
                    product.getProductId(),
                    product.getProductName(),
                    product.getCategory(),
                    product.getQuantity(),
                    "$" + decimalFormat.format(product.getCostPrice()),
                    "$" + decimalFormat.format(product.getSellingPrice()),
                    product.getSupplier()
            };
            inventoryTableModel.addRow(row);
        }
        inventoryStatusLabel.setText("Total Items: " + products.size());
    }

    private void performInventorySearch(boolean showNotFoundDialog) {
        String searchText = searchField.getText().trim();
        if (searchText.isEmpty()) {
            loadInventoryTable(inventoryManager.getAllProducts());
            inventoryStatusLabel.setText("Showing all items");
            return;
        }

        try {
            int productId = Integer.parseInt(searchText);
            Product product = inventoryManager.searchById(productId);
            if (product != null) {
                loadInventoryTable(java.util.Collections.singletonList(product));
                inventoryStatusLabel.setText("Found 1 item for ID: " + searchText);
            } else {
                inventoryTableModel.setRowCount(0);
                inventoryStatusLabel.setText("No item found for ID: " + searchText);
                if (showNotFoundDialog) {
                    JOptionPane.showMessageDialog(this, "No item found for ID: " + searchText, "Search", JOptionPane.INFORMATION_MESSAGE);
                }
            }
            return;
        } catch (NumberFormatException ignored) {
        }

        List<Product> products = inventoryManager.searchByName(searchText);
        if (products.isEmpty()) {
            products = findFuzzyMatches(searchText);
            if (products.isEmpty()) {
                inventoryTableModel.setRowCount(0);
                inventoryStatusLabel.setText("No item found for: " + searchText);
                if (showNotFoundDialog) {
                    JOptionPane.showMessageDialog(this, "No item found for: " + searchText, "Search", JOptionPane.INFORMATION_MESSAGE);
                }
                return;
            }
            loadInventoryTable(products);
            inventoryStatusLabel.setText("Fuzzy match: " + products.size() + " item(s) for: " + searchText);
            return;
        }
        loadInventoryTable(products);
        inventoryStatusLabel.setText("Found " + products.size() + " item(s) for: " + searchText);
    }

    private List<Product> findFuzzyMatches(String query) {
        String normalizedQuery = normalizeForSearch(query);
        if (normalizedQuery.isEmpty()) {
            return new ArrayList<>();
        }

        List<ScoredProduct> scoredProducts = new ArrayList<>();

        for (Product product : inventoryManager.getAllProducts()) {
            String normalizedName = normalizeForSearch(product.getProductName());
            int score = fuzzyMatchScore(normalizedQuery, normalizedName);
            if (score >= 0) {
                scoredProducts.add(new ScoredProduct(product, score));
            }
        }

        scoredProducts.sort(Comparator
                .comparingInt((ScoredProduct scoredProduct) -> scoredProduct.score)
                .thenComparing(scoredProduct -> scoredProduct.product.getProductName(), String.CASE_INSENSITIVE_ORDER));

        List<Product> results = new ArrayList<>();
        for (ScoredProduct scoredProduct : scoredProducts) {
            results.add(scoredProduct.product);
        }
        return results;
    }

    private int fuzzyMatchScore(String query, String normalizedName) {
        if (normalizedName.contains(query)) {
            return 0;
        }

        String[] tokens = normalizedName.split("\\s+");
        for (String token : tokens) {
            if (!token.isEmpty() && token.startsWith(query)) {
                return 1;
            }
        }

        if (isOrderedLettersMatch(query, normalizedName)) {
            return 2;
        }
        return -1;
    }

    private boolean isOrderedLettersMatch(String query, String target) {
        int queryIndex = 0;
        for (int targetIndex = 0; targetIndex < target.length() && queryIndex < query.length(); targetIndex++) {
            if (query.charAt(queryIndex) == target.charAt(targetIndex)) {
                queryIndex++;
            }
        }
        return queryIndex == query.length();
    }

    private String normalizeForSearch(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9 ]", " ").trim().replaceAll("\\s+", " ");
    }

    private static class ScoredProduct {
        private final Product product;
        private final int score;

        private ScoredProduct(Product product, int score) {
            this.product = product;
            this.score = score;
        }
    }

    private void openAddProductPopup() {
        AddProductDialog dialog = new AddProductDialog(this);
        dialog.setVisible(true);
        if (!dialog.isConfirmed()) {
            return;
        }

        boolean added = inventoryManager.addProduct(
                dialog.getProductName(),
                dialog.getCategory(),
                dialog.getQuantity(),
                dialog.getCostPrice(),
                dialog.getSellingPrice(),
                dialog.getSupplier()
        );

        if (added) {
            loadInventoryTable(inventoryManager.getAllProducts());
            refreshTransactionPages();
            JOptionPane.showMessageDialog(this, "Product added successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add product. Please verify inputs.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openUpdateProductPopup() {
        int selectedRow = inventoryTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an item to update.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = inventoryTable.convertRowIndexToModel(selectedRow);
        int productId = (Integer) inventoryTableModel.getValueAt(modelRow, 0);
        Product selectedProduct = inventoryManager.searchById(productId);
        if (selectedProduct == null) {
            JOptionPane.showMessageDialog(this, "Selected item not found.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        UpdateProductDialog dialog = new UpdateProductDialog(this, selectedProduct);
        dialog.setVisible(true);
        if (!dialog.isConfirmed()) {
            return;
        }

        boolean updated = inventoryManager.updateProduct(
                dialog.getProductId(),
                dialog.getProductName(),
                dialog.getCategory(),
                dialog.getQuantity(),
                dialog.getCostPrice(),
                dialog.getSellingPrice(),
                dialog.getSupplier()
        );

        if (updated) {
            loadInventoryTable(inventoryManager.getAllProducts());
            refreshTransactionPages();
            JOptionPane.showMessageDialog(this, "Product updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update product.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedProduct() {
        int selectedRow = inventoryTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an item to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = inventoryTable.convertRowIndexToModel(selectedRow);
        int productId = (Integer) inventoryTableModel.getValueAt(modelRow, 0);
        String productName = inventoryTableModel.getValueAt(modelRow, 1).toString();

        DeleteProductDialog dialog = new DeleteProductDialog(this, productName, productId);
        dialog.setVisible(true);
        if (!dialog.isConfirmed()) {
            return;
        }

        if (inventoryManager.deleteProduct(productId)) {
            loadInventoryTable(inventoryManager.getAllProducts());
            refreshTransactionPages();
            JOptionPane.showMessageDialog(this, "Product deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Failed to delete product.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshTransactionPages() {
        List<Product> products = inventoryManager.getAllProducts();

        purchaseProductCombo.removeAllItems();
        salesProductCombo.removeAllItems();
        for (Product product : products) {
            purchaseProductCombo.addItem(new ProductComboItem(product.getProductId(), product.getProductName()));
            salesProductCombo.addItem(new ProductComboItem(product.getProductId(), product.getProductName()));
        }

        updateSelectedPurchaseProductInfo();
        updateSelectedSalesProductInfo();
        loadPurchaseHistory();
        loadSalesHistory();
    }

    private void updateSelectedPurchaseProductInfo() {
        ProductComboItem selectedItem = (ProductComboItem) purchaseProductCombo.getSelectedItem();
        if (selectedItem == null) {
            selectedStockLabel.setText("-");
            selectedCostLabel.setText("-");
            return;
        }

        Product product = inventoryManager.searchById(selectedItem.productId);
        if (product == null) {
            selectedStockLabel.setText("-");
            selectedCostLabel.setText("-");
            return;
        }

        selectedStockLabel.setText(product.getQuantity() + " units");
        selectedCostLabel.setText("$" + decimalFormat.format(product.getCostPrice()));
    }

    private void addPurchaseForSelectedItem() {
        ProductComboItem selectedItem = (ProductComboItem) purchaseProductCombo.getSelectedItem();
        if (selectedItem == null) {
            JOptionPane.showMessageDialog(this, "Please select an item first.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int quantity = (Integer) purchaseQuantitySpinner.getValue();
        if (inventoryManager.recordPurchase(selectedItem.productId, quantity)) {
            loadInventoryTable(inventoryManager.getAllProducts());
            refreshTransactionPages();
            purchaseStatusLabel.setText("Purchase added: +" + quantity + " units for item " + selectedItem.productId);
            JOptionPane.showMessageDialog(this, "Purchase added successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add purchase.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editSelectedPurchaseTransaction() {
        int selectedRow = purchaseHistoryTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a purchase row to edit.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int transactionId = (Integer) purchaseHistoryTableModel.getValueAt(selectedRow, 0);
        int currentQuantity = (Integer) purchaseHistoryTableModel.getValueAt(selectedRow, 2);

        String input = JOptionPane.showInputDialog(this, "Enter new purchase quantity:", currentQuantity);
        if (input == null) {
            return;
        }

        int newQuantity;
        try {
            newQuantity = Integer.parseInt(input.trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid quantity number.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (newQuantity <= 0) {
            JOptionPane.showMessageDialog(this, "Quantity must be greater than 0.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (inventoryManager.updatePurchaseTransactionQuantity(transactionId, newQuantity)) {
            loadInventoryTable(inventoryManager.getAllProducts());
            refreshTransactionPages();
            JOptionPane.showMessageDialog(this, "Purchase updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update purchase transaction.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedPurchaseTransaction() {
        int selectedRow = purchaseHistoryTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a purchase row to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int transactionId = (Integer) purchaseHistoryTableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete selected purchase transaction?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        if (inventoryManager.deletePurchaseTransaction(transactionId)) {
            loadInventoryTable(inventoryManager.getAllProducts());
            refreshTransactionPages();
            JOptionPane.showMessageDialog(this, "Purchase deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Failed to delete purchase transaction.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadPurchaseHistory() {
        purchaseHistoryTableModel.setRowCount(0);
        List<Transaction> purchases = inventoryManager.getTransactionsByType("Purchase");
        purchases.sort((a, b) -> b.getTransactionDate().compareTo(a.getTransactionDate()));

        for (Transaction purchase : purchases) {
            Object[] row = {
                    purchase.getTransactionId(),
                    purchase.getProductName(),
                    purchase.getQuantity(),
                    "$" + decimalFormat.format(purchase.getUnitPrice()),
                    "$" + decimalFormat.format(purchase.getTotalAmount()),
                    purchase.getTransactionDateFormatted()
            };
            purchaseHistoryTableModel.addRow(row);
        }

        purchaseStatusLabel.setText("Total Purchases: " + purchases.size());
    }

    private void updateSelectedSalesProductInfo() {
        ProductComboItem selectedItem = (ProductComboItem) salesProductCombo.getSelectedItem();
        if (selectedItem == null) {
            selectedSalesStockLabel.setText("-");
            selectedSellingPriceLabel.setText("-");
            return;
        }

        Product product = inventoryManager.searchById(selectedItem.productId);
        if (product == null) {
            selectedSalesStockLabel.setText("-");
            selectedSellingPriceLabel.setText("-");
            return;
        }

        selectedSalesStockLabel.setText(product.getQuantity() + " units");
        selectedSellingPriceLabel.setText("$" + decimalFormat.format(product.getSellingPrice()));
    }

    private void addSalesForSelectedItem() {
        ProductComboItem selectedItem = (ProductComboItem) salesProductCombo.getSelectedItem();
        if (selectedItem == null) {
            JOptionPane.showMessageDialog(this, "Please select an item first.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int quantity = (Integer) salesQuantitySpinner.getValue();
        if (inventoryManager.recordSales(selectedItem.productId, quantity)) {
            loadInventoryTable(inventoryManager.getAllProducts());
            refreshTransactionPages();
            salesStatusLabel.setText("Sales added: -" + quantity + " units for item " + selectedItem.productId);
            JOptionPane.showMessageDialog(this, "Sales added successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add sales. Check available stock.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editSelectedSalesTransaction() {
        int selectedRow = salesHistoryTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a sales row to edit.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int transactionId = (Integer) salesHistoryTableModel.getValueAt(selectedRow, 0);
        int currentQuantity = (Integer) salesHistoryTableModel.getValueAt(selectedRow, 2);

        String input = JOptionPane.showInputDialog(this, "Enter new sales quantity:", currentQuantity);
        if (input == null) {
            return;
        }

        int newQuantity;
        try {
            newQuantity = Integer.parseInt(input.trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid quantity number.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (newQuantity <= 0) {
            JOptionPane.showMessageDialog(this, "Quantity must be greater than 0.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (inventoryManager.updateSalesTransactionQuantity(transactionId, newQuantity)) {
            loadInventoryTable(inventoryManager.getAllProducts());
            refreshTransactionPages();
            JOptionPane.showMessageDialog(this, "Sales updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update sales transaction.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedSalesTransaction() {
        int selectedRow = salesHistoryTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a sales row to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int transactionId = (Integer) salesHistoryTableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete selected sales transaction?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        if (inventoryManager.deleteSalesTransaction(transactionId)) {
            loadInventoryTable(inventoryManager.getAllProducts());
            refreshTransactionPages();
            JOptionPane.showMessageDialog(this, "Sales deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Failed to delete sales transaction.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadSalesHistory() {
        salesHistoryTableModel.setRowCount(0);
        List<Transaction> sales = inventoryManager.getTransactionsByType("Sales");
        sales.sort((a, b) -> b.getTransactionDate().compareTo(a.getTransactionDate()));

        for (Transaction sale : sales) {
            Object[] row = {
                    sale.getTransactionId(),
                    sale.getProductName(),
                    sale.getQuantity(),
                    "$" + decimalFormat.format(sale.getUnitPrice()),
                    "$" + decimalFormat.format(sale.getTotalAmount()),
                    sale.getTransactionDateFormatted()
            };
            salesHistoryTableModel.addRow(row);
        }

        salesStatusLabel.setText("Total Sales: " + sales.size());
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        fileMenu.setMnemonic(KeyEvent.VK_F);
        JMenuItem newItem = new JMenuItem("New");
        newItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK));
        newItem.addActionListener(e -> openAddProductPopup());

        JMenuItem refreshItem = new JMenuItem("Refresh");
        refreshItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_R, InputEvent.CTRL_DOWN_MASK));
        refreshItem.addActionListener(e -> {
            loadInventoryTable(inventoryManager.getAllProducts());
            refreshTransactionPages();
        });

        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK));
        exitItem.addActionListener(e -> System.exit(0));

        fileMenu.add(newItem);
        fileMenu.add(refreshItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        JMenu editMenu = new JMenu("Edit");
        editMenu.setMnemonic(KeyEvent.VK_E);

        JMenuItem clearAllItem = new JMenuItem("Clear All");
        clearAllItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, InputEvent.CTRL_DOWN_MASK));
        clearAllItem.addActionListener(e -> clearAllViewState());

        JMenuItem statisticsItem = new JMenuItem("Statistics");
        statisticsItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK));
        statisticsItem.addActionListener(e -> showStatistics());

        editMenu.add(clearAllItem);
        editMenu.add(statisticsItem);

        JMenu helpMenu = new JMenu("Help");
        helpMenu.setMnemonic(KeyEvent.VK_H);
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(
                this,
                "Inventory Management System v2.0\n\nInventory Page: manage products.\nPurchase Page: add/edit/delete purchases.\nSales Page: add/edit/delete sales.",
                "About",
                JOptionPane.INFORMATION_MESSAGE
        ));

        JMenuItem helpContentsItem = new JMenuItem("Help Contents");
        helpContentsItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0));
        helpContentsItem.addActionListener(e -> JOptionPane.showMessageDialog(
            this,
            "HELP\n\n" +
                "- Search by ID/Name\n" +
                "- Sort by Name/ID/Price/Quantity\n" +
                "- Use Purchase/Sales pages for stock changes\n" +
                "- Ctrl+N New, Ctrl+R Refresh, Ctrl+Q Exit, Ctrl+S Statistics",
            "Help Contents",
            JOptionPane.INFORMATION_MESSAGE
        ));

        helpMenu.add(aboutItem);
        helpMenu.addSeparator();
        helpMenu.add(helpContentsItem);

        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);
    }

        private void clearAllViewState() {
        searchField.setText("");
        inventoryTable.clearSelection();
        loadInventoryTable(inventoryManager.getAllProducts());
        refreshTransactionPages();
        inventoryStatusLabel.setText("Cleared");
        }

        private void showStatistics() {
        List<Product> products = inventoryManager.getAllProducts();
        int totalProducts = products.size();
        int totalQuantity = products.stream().mapToInt(Product::getQuantity).sum();
        double totalValue = products.stream().mapToDouble(p -> p.getQuantity() * p.getSellingPrice()).sum();

        List<Transaction> purchases = inventoryManager.getTransactionsByType("Purchase");
        List<Transaction> sales = inventoryManager.getTransactionsByType("Sales");

        JOptionPane.showMessageDialog(
            this,
            "Inventory Statistics\n\n" +
                "Products: " + totalProducts + "\n" +
                "Total Quantity: " + totalQuantity + "\n" +
                "Total Selling Value: $" + decimalFormat.format(totalValue) + "\n\n" +
                "Purchases: " + purchases.size() + "\n" +
                "Sales: " + sales.size(),
            "Statistics",
            JOptionPane.INFORMATION_MESSAGE
        );
        }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(InventoryManagementAppV2::new);
    }
}
