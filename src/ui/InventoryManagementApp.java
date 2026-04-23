package ui;

import model.Product;
import util.InventoryManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.*;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * Main Inventory Management System GUI Application
 * Uses Java Swing with multiple event listeners and menu bar
 */
public class InventoryManagementApp extends JFrame {
    private InventoryManager inventoryManager;

    // GUI Components
    private JTable productTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;

    // Form Fields
    private JTextField productIdField;
    private JTextField productNameField;
    private JTextField categoryField;
    private JTextField quantityField;
    private JTextField priceField;
    private JTextField supplierField;
    private JTextField searchField;

    // Buttons
    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;
    private JButton clearButton;
    private JButton searchButton;

    // Combo boxes
    private JComboBox<String> sortComboBox;
    private JComboBox<String> orderComboBox;

    // Status label
    private JLabel statusLabel;

    // Decimal format for prices
    private DecimalFormat decimalFormat = new DecimalFormat("0.00");

    /**
     * Constructor - Initialize the application
     */
    public InventoryManagementApp() {
        inventoryManager = new InventoryManager();
        initializeUI();
        setupEventListeners();
        loadTableData();
        setVisible(true);
    }

    /**
     * Initialize UI Components
     */
    private void initializeUI() {
        // Frame settings
        setTitle("Inventory Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setResizable(true);

        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Create menu bar
        createMenuBar();

        // Create form panel
        JPanel formPanel = createFormPanel();

        // Create table panel
        JPanel tablePanel = createTablePanel();

        // Create button panel
        JPanel buttonPanel = createButtonPanel();

        // Create sorting panel
        JPanel sortPanel = createSortPanel();

        // Create status panel
        JPanel statusPanel = createStatusPanel();

        // Add components to main panel
        mainPanel.add(formPanel, BorderLayout.NORTH);
        mainPanel.add(buttonPanel, BorderLayout.WEST);
        mainPanel.add(sortPanel, BorderLayout.CENTER);
        mainPanel.add(tablePanel, BorderLayout.CENTER);
        mainPanel.add(statusPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    /**
     * Create Menu Bar
     */
    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // File Menu
        JMenu fileMenu = new JMenu("File");
        fileMenu.setMnemonic(KeyEvent.VK_F);

        JMenuItem newItem = new JMenuItem("New", KeyEvent.VK_N);
        newItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK));
        newItem.addActionListener(e -> clearForm());

        JMenuItem refreshItem = new JMenuItem("Refresh", KeyEvent.VK_R);
        refreshItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_R, InputEvent.CTRL_DOWN_MASK));
        refreshItem.addActionListener(e -> loadTableData());

        JMenuItem exitItem = new JMenuItem("Exit", KeyEvent.VK_X);
        exitItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK));
        exitItem.addActionListener(e -> exitApplication());

        fileMenu.add(newItem);
        fileMenu.add(refreshItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        // Edit Menu
        JMenu editMenu = new JMenu("Edit");
        editMenu.setMnemonic(KeyEvent.VK_E);

        JMenuItem deleteAllItem = new JMenuItem("Clear All", KeyEvent.VK_C);
        deleteAllItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, InputEvent.CTRL_DOWN_MASK));
        deleteAllItem.addActionListener(e -> clearForm());

        JMenuItem statsItem = new JMenuItem("Statistics", KeyEvent.VK_S);
        statsItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK));
        statsItem.addActionListener(e -> showStatistics());

        editMenu.add(deleteAllItem);
        editMenu.addSeparator();
        editMenu.add(statsItem);

        // Help Menu
        JMenu helpMenu = new JMenu("Help");
        helpMenu.setMnemonic(KeyEvent.VK_H);

        JMenuItem aboutItem = new JMenuItem("About", KeyEvent.VK_A);
        aboutItem.addActionListener(e -> showAbout());

        JMenuItem helpContentItem = new JMenuItem("Help Contents", KeyEvent.VK_H);
        helpContentItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0));
        helpContentItem.addActionListener(e -> showHelpContent());

        helpMenu.add(aboutItem);
        helpMenu.addSeparator();
        helpMenu.add(helpContentItem);

        // Add menus to menu bar
        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        menuBar.add(helpMenu);

        setJMenuBar(menuBar);
    }

    /**
     * Create Form Panel for input fields
     */
    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel(new GridLayout(2, 6, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Product Information"));

        // Row 1: Product ID, Name, Category
        formPanel.add(new JLabel("Product ID:"));
        productIdField = new JTextField();
        productIdField.setEditable(false);
        formPanel.add(productIdField);

        formPanel.add(new JLabel("Product Name:"));
        productNameField = new JTextField();
        formPanel.add(productNameField);

        formPanel.add(new JLabel("Category:"));
        categoryField = new JTextField();
        formPanel.add(categoryField);

        // Row 2: Quantity, Price, Supplier
        formPanel.add(new JLabel("Quantity:"));
        quantityField = new JTextField();
        formPanel.add(quantityField);

        formPanel.add(new JLabel("Price:"));
        priceField = new JTextField();
        formPanel.add(priceField);

        formPanel.add(new JLabel("Supplier:"));
        supplierField = new JTextField();
        formPanel.add(supplierField);

        return formPanel;
    }

    /**
     * Create Button Panel
     */
    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new GridLayout(5, 1, 5, 5));
        buttonPanel.setBorder(BorderFactory.createTitledBorder("Actions"));
        buttonPanel.setPreferredSize(new Dimension(100, 200));

        addButton = new JButton("Add");
        addButton.setBackground(new Color(76, 175, 80));
        addButton.setForeground(Color.WHITE);
        addButton.setFont(new Font("Arial", Font.BOLD, 12));

        updateButton = new JButton("Update");
        updateButton.setBackground(new Color(33, 150, 243));
        updateButton.setForeground(Color.WHITE);
        updateButton.setFont(new Font("Arial", Font.BOLD, 12));

        deleteButton = new JButton("Delete");
        deleteButton.setBackground(new Color(244, 67, 54));
        deleteButton.setForeground(Color.WHITE);
        deleteButton.setFont(new Font("Arial", Font.BOLD, 12));

        clearButton = new JButton("Clear");
        clearButton.setBackground(new Color(255, 152, 0));
        clearButton.setForeground(Color.WHITE);
        clearButton.setFont(new Font("Arial", Font.BOLD, 12));

        searchButton = new JButton("Search");
        searchButton.setBackground(new Color(156, 39, 176));
        searchButton.setForeground(Color.WHITE);
        searchButton.setFont(new Font("Arial", Font.BOLD, 12));

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(searchButton);

        return buttonPanel;
    }

    /**
     * Create Sort Panel
     */
    private JPanel createSortPanel() {
        JPanel sortPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        sortPanel.setBorder(BorderFactory.createTitledBorder("Search & Sort"));

        sortPanel.add(new JLabel("Search:"));
        searchField = new JTextField(20);
        sortPanel.add(searchField);

        sortPanel.add(new JLabel("Sort By:"));
        sortComboBox = new JComboBox<>(new String[]{"Name", "ID", "Price", "Quantity"});
        sortPanel.add(sortComboBox);

        sortPanel.add(new JLabel("Order:"));
        orderComboBox = new JComboBox<>(new String[]{"Ascending", "Descending"});
        sortPanel.add(orderComboBox);

        return sortPanel;
    }

    /**
     * Create Status Panel
     */
    private JPanel createStatusPanel() {
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusPanel.setBorder(BorderFactory.createEtchedBorder());

        statusLabel = new JLabel("Ready | Total Products: " + inventoryManager.getProductCount());
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        statusPanel.add(statusLabel);

        return statusPanel;
    }

    /**
     * Create Table Panel
     */
    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("Inventory List"));

        // Create table model
        String[] columnNames = {"Product ID", "Name", "Category", "Quantity", "Price", "Supplier"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };

        productTable = new JTable(tableModel);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        productTable.setRowHeight(25);
        productTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));

        // Add table sorter
        sorter = new TableRowSorter<>(tableModel);
        productTable.setRowSorter(sorter);

        JScrollPane scrollPane = new JScrollPane(productTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        return tablePanel;
    }

    /**
     * Setup all Event Listeners
     */
    private void setupEventListeners() {
        // ActionListener - Add Button
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addProduct();
            }
        });

        // ActionListener - Update Button
        updateButton.addActionListener(e -> updateProduct());

        // ActionListener - Delete Button
        deleteButton.addActionListener(e -> deleteProduct());

        // ActionListener - Clear Button
        clearButton.addActionListener(e -> clearForm());

        // ActionListener - Search Button
        searchButton.addActionListener(e -> performSearch());

        // KeyListener - Search Field (real-time search on key typing)
        searchField.addKeyListener(new KeyListener() {
            @Override
            public void keyTyped(KeyEvent e) {
                // Not used
            }

            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    performSearch();
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                // Real-time filtering as user types
                String searchText = searchField.getText().trim();
                if (searchText.isEmpty()) {
                    loadTableData();
                }
            }
        });

        // MouseListener - Table row selection
        productTable.addMouseListener(new MouseListener() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int selectedRow = productTable.getSelectedRow();
                if (selectedRow >= 0) {
                    populateFormFromTable(selectedRow);
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                // Not used
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                // Not used
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                // Not used
            }

            @Override
            public void mouseExited(MouseEvent e) {
                // Not used
            }
        });

        // WindowListener - Handle frame events
        addWindowListener(new WindowListener() {
            @Override
            public void windowOpened(WindowEvent e) {
                statusLabel.setText("Application started | Total Products: " + inventoryManager.getProductCount());
            }

            @Override
            public void windowClosing(WindowEvent e) {
                exitApplication();
            }

            @Override
            public void windowClosed(WindowEvent e) {
                // Not used
            }

            @Override
            public void windowIconified(WindowEvent e) {
                // Not used
            }

            @Override
            public void windowDeiconified(WindowEvent e) {
                // Not used
            }

            @Override
            public void windowActivated(WindowEvent e) {
                // Not used
            }

            @Override
            public void windowDeactivated(WindowEvent e) {
                // Not used
            }
        });

        // ItemListener - Sort ComboBox
        sortComboBox.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                performSort();
            }
        });

        // ItemListener - Order ComboBox
        orderComboBox.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                performSort();
            }
        });

        // FocusListener - Product Name field
        productNameField.addFocusListener(new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
                productNameField.setBackground(new Color(255, 250, 205));
            }

            @Override
            public void focusLost(FocusEvent e) {
                productNameField.setBackground(Color.WHITE);
            }
        });

        // DocumentListener - Real-time validation on quantity field
        quantityField.addKeyListener(new KeyListener() {
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isDigit(c)) {
                    e.consume();
                }
            }

            @Override
            public void keyPressed(KeyEvent e) {
                // Not used
            }

            @Override
            public void keyReleased(KeyEvent e) {
                // Not used
            }
        });

        // DocumentListener - Real-time validation on price field
        priceField.addKeyListener(new KeyListener() {
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isDigit(c) && c != '.') {
                    e.consume();
                }
            }

            @Override
            public void keyPressed(KeyEvent e) {
                // Not used
            }

            @Override
            public void keyReleased(KeyEvent e) {
                // Not used
            }
        });
    }

    /**
     * Add Product
     */
    private void addProduct() {
        try {
            String name = productNameField.getText().trim();
            String category = categoryField.getText().trim();
            String quantityStr = quantityField.getText().trim();
            String priceStr = priceField.getText().trim();
            String supplier = supplierField.getText().trim();

            // Validation
            if (name.isEmpty() || category.isEmpty() || quantityStr.isEmpty() || priceStr.isEmpty() || supplier.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields!", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int quantity = Integer.parseInt(quantityStr);
            double price = Double.parseDouble(priceStr);

            if (quantity < 0 || price < 0) {
                JOptionPane.showMessageDialog(this, "Quantity and Price must be positive numbers!", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (inventoryManager.addProduct(name, category, quantity, price, supplier)) {
                JOptionPane.showMessageDialog(this, "Product added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadTableData();
                updateStatusLabel();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add product!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid input! Quantity must be integer, Price must be decimal.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Update Product
     */
    private void updateProduct() {
        try {
            String productIdStr = productIdField.getText().trim();
            if (productIdStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select a product to update!", "Selection Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int productId = Integer.parseInt(productIdStr);
            String name = productNameField.getText().trim();
            String category = categoryField.getText().trim();
            String quantityStr = quantityField.getText().trim();
            String priceStr = priceField.getText().trim();
            String supplier = supplierField.getText().trim();

            // Validation
            if (name.isEmpty() || category.isEmpty() || quantityStr.isEmpty() || priceStr.isEmpty() || supplier.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields!", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int quantity = Integer.parseInt(quantityStr);
            double price = Double.parseDouble(priceStr);

            if (quantity < 0 || price < 0) {
                JOptionPane.showMessageDialog(this, "Quantity and Price must be positive numbers!", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (inventoryManager.updateProduct(productId, name, category, quantity, price, supplier)) {
                JOptionPane.showMessageDialog(this, "Product updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadTableData();
                updateStatusLabel();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update product!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid input! Quantity must be integer, Price must be decimal.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Delete Product
     */
    private void deleteProduct() {
        String productIdStr = productIdField.getText().trim();
        if (productIdStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a product to delete!", "Selection Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int productId = Integer.parseInt(productIdStr);
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this product?", "Confirm Delete", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                if (inventoryManager.deleteProduct(productId)) {
                    JOptionPane.showMessageDialog(this, "Product deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    clearForm();
                    loadTableData();
                    updateStatusLabel();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to delete product!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid Product ID!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Clear Form
     */
    private void clearForm() {
        productIdField.setText("");
        productNameField.setText("");
        categoryField.setText("");
        quantityField.setText("");
        priceField.setText("");
        supplierField.setText("");
        searchField.setText("");
        productNameField.requestFocus();
        loadTableData();
    }

    /**
     * Perform Search
     */
    private void performSearch() {
        String searchText = searchField.getText().trim();

        if (searchText.isEmpty()) {
            loadTableData();
            return;
        }

        // Try searching by ID first
        try {
            int id = Integer.parseInt(searchText);
            Product product = inventoryManager.searchById(id);
            if (product != null) {
                displaySearchResult(List.of(product));
                return;
            }
        } catch (NumberFormatException e) {
            // Not an ID, search by name
        }

        // Search by name
        List<Product> results = inventoryManager.searchByName(searchText);
        if (results.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No products found matching: " + searchText, "Search Result", JOptionPane.INFORMATION_MESSAGE);
            loadTableData();
        } else {
            displaySearchResult(results);
        }
    }

    /**
     * Display search results in table
     */
    private void displaySearchResult(List<Product> products) {
        tableModel.setRowCount(0);
        for (Product product : products) {
            Object[] row = {
                    product.getProductId(),
                    product.getProductName(),
                    product.getCategory(),
                    product.getQuantity(),
                    decimalFormat.format(product.getPrice()),
                    product.getSupplier()
            };
            tableModel.addRow(row);
        }
        statusLabel.setText("Search Results | Found: " + products.size() + " products");
    }

    /**
     * Perform Sort
     */
    private void performSort() {
        String sortBy = (String) sortComboBox.getSelectedItem();
        boolean ascending = orderComboBox.getSelectedItem().equals("Ascending");

        List<Product> sortedProducts = new ArrayList<>();

        switch (sortBy) {
            case "Name":
                sortedProducts = inventoryManager.sortByName(ascending);
                break;
            case "ID":
                sortedProducts = inventoryManager.sortById(ascending);
                break;
            case "Price":
                sortedProducts = inventoryManager.sortByPrice(ascending);
                break;
            case "Quantity":
                sortedProducts = inventoryManager.sortByName(ascending);
                break;
        }

        tableModel.setRowCount(0);
        for (Product product : sortedProducts) {
            Object[] row = {
                    product.getProductId(),
                    product.getProductName(),
                    product.getCategory(),
                    product.getQuantity(),
                    decimalFormat.format(product.getPrice()),
                    product.getSupplier()
            };
            tableModel.addRow(row);
        }

        statusLabel.setText("Sorted by " + sortBy + " (" + (ascending ? "Ascending" : "Descending") + ")");
    }

    /**
     * Load all products into table
     */
    private void loadTableData() {
        tableModel.setRowCount(0);
        List<Product> products = inventoryManager.getAllProducts();

        for (Product product : products) {
            Object[] row = {
                    product.getProductId(),
                    product.getProductName(),
                    product.getCategory(),
                    product.getQuantity(),
                    decimalFormat.format(product.getPrice()),
                    product.getSupplier()
            };
            tableModel.addRow(row);
        }

        sorter.setSortKeys(null);
        updateStatusLabel();
    }

    /**
     * Populate form from selected table row
     */
    private void populateFormFromTable(int selectedRow) {
        int modelRow = productTable.convertRowIndexToModel(selectedRow);
        productIdField.setText(tableModel.getValueAt(modelRow, 0).toString());
        productNameField.setText(tableModel.getValueAt(modelRow, 1).toString());
        categoryField.setText(tableModel.getValueAt(modelRow, 2).toString());
        quantityField.setText(tableModel.getValueAt(modelRow, 3).toString());
        priceField.setText(tableModel.getValueAt(modelRow, 4).toString());
        supplierField.setText(tableModel.getValueAt(modelRow, 5).toString());
    }

    /**
     * Update status label with current product count
     */
    private void updateStatusLabel() {
        statusLabel.setText("Ready | Total Products: " + inventoryManager.getProductCount());
    }

    /**
     * Exit Application
     */
    private void exitApplication() {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to exit?", "Confirm Exit", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    /**
     * Show About Dialog
     */
    private void showAbout() {
        JOptionPane.showMessageDialog(this,
                "Inventory Management System v1.0\n\n" +
                        "A comprehensive inventory management solution\n" +
                        "built with Java Swing.\n\n" +
                        "© 2026 All Rights Reserved",
                "About", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Show Help Content
     */
    private void showHelpContent() {
        JOptionPane.showMessageDialog(this,
                "HELP CONTENTS:\n\n" +
                        "1. ADD: Fill the form and click Add button\n" +
                        "2. UPDATE: Select a row and modify fields, then click Update\n" +
                        "3. DELETE: Select a row and click Delete\n" +
                        "4. SEARCH: Enter product name or ID in search field\n" +
                        "5. SORT: Select sort criteria and order\n\n" +
                        "Keyboard Shortcuts:\n" +
                        "Ctrl+N - New/Clear\n" +
                        "Ctrl+R - Refresh\n" +
                        "Ctrl+Q - Exit\n" +
                        "Ctrl+S - Statistics\n" +
                        "F1 - Help",
                "Help Contents", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Show Statistics
     */
    private void showStatistics() {
        List<Product> products = inventoryManager.getAllProducts();
        int totalProducts = products.size();
        int totalQuantity = products.stream().mapToInt(Product::getQuantity).sum();
        double totalValue = products.stream().mapToDouble(p -> p.getQuantity() * p.getPrice()).sum();

        JOptionPane.showMessageDialog(this,
                "INVENTORY STATISTICS:\n\n" +
                        "Total Unique Products: " + totalProducts + "\n" +
                        "Total Quantity in Stock: " + totalQuantity + "\n" +
                        "Total Inventory Value: $" + decimalFormat.format(totalValue),
                "Statistics", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Main method - Entry point
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new InventoryManagementApp();
            }
        });
    }
}
