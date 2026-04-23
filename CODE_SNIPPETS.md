# Code Snippets and Implementation Examples

## Quick Start Guide

### Running the Application

```bash
# Navigate to the project directory
cd javainventory

# Option 1: Using the run script
./run.sh

# Option 2: Using Java directly
java -cp bin ui.InventoryManagementApp
```

---

## Key Code Snippets

### 1. Product Model (Getter/Setter Example)

```java
// Creating a new product
Product product = new Product(1001, "Laptop", "Electronics", 5, 999.99, "Tech Corp");

// Accessing properties
int id = product.getProductId();
String name = product.getProductName();
int qty = product.getQuantity();
double price = product.getPrice();

// Modifying properties
product.setQuantity(10);
product.setPrice(899.99);
product.setSupplier("New Supplier");
```

### 2. Inventory Manager - CRUD Operations

```java
InventoryManager manager = new InventoryManager();

// CREATE - Add new product
boolean added = manager.addProduct("Mouse", "Electronics", 50, 25.50, "Tech Corp");

// READ - Get all products
List<Product> allProducts = manager.getAllProducts();

// READ - Search by ID
Product product = manager.searchById(1001);

// READ - Search by name
List<Product> results = manager.searchByName("Laptop");

// UPDATE
boolean updated = manager.updateProduct(1001, "Updated Name", "Electronics", 10, 1099.99, "New Supplier");

// DELETE
boolean deleted = manager.deleteProduct(1001);
```

### 3. Search Functionality

```java
// Search by ID
private void searchById() {
    try {
        int id = Integer.parseInt(searchField.getText());
        Product product = inventoryManager.searchById(id);
        if (product != null) {
            displaySearchResult(List.of(product));
        } else {
            JOptionPane.showMessageDialog(this, "Product not found!");
        }
    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(this, "Invalid ID format!");
    }
}

// Search by name (partial match)
private void searchByName() {
    String searchText = searchField.getText().trim();
    if (!searchText.isEmpty()) {
        List<Product> results = inventoryManager.searchByName(searchText);
        if (!results.isEmpty()) {
            displaySearchResult(results);
        } else {
            JOptionPane.showMessageDialog(this, "No products found!");
            loadTableData();
        }
    }
}
```

### 4. Sort Functionality

```java
// Sort by name
List<Product> sortedByName = inventoryManager.sortByName(true); // true = ascending

// Sort by ID
List<Product> sortedById = inventoryManager.sortById(false); // false = descending

// Sort by price
List<Product> sortedByPrice = inventoryManager.sortByPrice(true);

// Display sorted results in table
private void displaySortedResults(List<Product> products) {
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
}
```

### 5. Form Validation

```java
private boolean validateForm() {
    String name = productNameField.getText().trim();
    String category = categoryField.getText().trim();
    String quantityStr = quantityField.getText().trim();
    String priceStr = priceField.getText().trim();
    String supplier = supplierField.getText().trim();

    // Check for empty fields
    if (name.isEmpty() || category.isEmpty() || quantityStr.isEmpty() || 
        priceStr.isEmpty() || supplier.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Please fill all fields!", 
                                    "Validation Error", JOptionPane.WARNING_MESSAGE);
        return false;
    }

    // Check for valid numbers
    try {
        int quantity = Integer.parseInt(quantityStr);
        double price = Double.parseDouble(priceStr);

        if (quantity < 0 || price < 0) {
            JOptionPane.showMessageDialog(this, "Quantity and Price must be positive!", 
                                        "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(this, "Invalid number format!", 
                                    "Input Error", JOptionPane.ERROR_MESSAGE);
        return false;
    }

    return true;
}
```

### 6. Table Model Operations

```java
// Add row to table
Object[] newRow = {productId, name, category, quantity, price, supplier};
tableModel.addRow(newRow);

// Get selected row data
int selectedRow = productTable.getSelectedRow();
if (selectedRow >= 0) {
    int modelRow = productTable.convertRowIndexToModel(selectedRow);
    String value = tableModel.getValueAt(modelRow, 0).toString();
}

// Clear table
tableModel.setRowCount(0);

// Sort table
TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
productTable.setRowSorter(sorter);
sorter.setSortKeys(Arrays.asList(new RowSorter.SortKey(0, SortOrder.ASCENDING)));
```

### 7. Dialog Messages

```java
// Information Dialog
JOptionPane.showMessageDialog(this, "Product added successfully!", 
                            "Success", JOptionPane.INFORMATION_MESSAGE);

// Warning Dialog
JOptionPane.showMessageDialog(this, "Please fill all fields!", 
                            "Warning", JOptionPane.WARNING_MESSAGE);

// Error Dialog
JOptionPane.showMessageDialog(this, "Failed to add product!", 
                            "Error", JOptionPane.ERROR_MESSAGE);

// Confirmation Dialog
int result = JOptionPane.showConfirmDialog(this, "Are you sure?", 
                                          "Confirm", JOptionPane.YES_NO_OPTION);
if (result == JOptionPane.YES_OPTION) {
    // User clicked Yes
}

// Custom Input Dialog
String input = JOptionPane.showInputDialog(this, "Enter product name:");
if (input != null) {
    // User entered something
}
```

### 8. Menu Bar Setup

```java
// Create menu bar
JMenuBar menuBar = new JMenuBar();

// Create menu with mnemonic
JMenu fileMenu = new JMenu("File");
fileMenu.setMnemonic(KeyEvent.VK_F); // Alt+F

// Create menu item with accelerator
JMenuItem exitItem = new JMenuItem("Exit");
exitItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK)); // Ctrl+Q
exitItem.addActionListener(e -> exitApplication());

// Add to menu
fileMenu.add(exitItem);

// Add to menu bar
menuBar.add(fileMenu);

// Add to frame
setJMenuBar(menuBar);
```

### 9. Adding Event Listeners

```java
// ActionListener
button.addActionListener(new ActionListener() {
    @Override
    public void actionPerformed(ActionEvent e) {
        // Handle button click
    }
});

// KeyListener
textField.addKeyListener(new KeyListener() {
    @Override
    public void keyTyped(KeyEvent e) { }
    
    @Override
    public void keyPressed(KeyEvent e) { }
    
    @Override
    public void keyReleased(KeyEvent e) { }
});

// MouseListener
table.addMouseListener(new MouseListener() {
    @Override
    public void mouseClicked(MouseEvent e) { }
    
    @Override
    public void mousePressed(MouseEvent e) { }
    
    @Override
    public void mouseReleased(MouseEvent e) { }
    
    @Override
    public void mouseEntered(MouseEvent e) { }
    
    @Override
    public void mouseExited(MouseEvent e) { }
});

// ItemListener
comboBox.addItemListener(e -> {
    if (e.getStateChange() == ItemEvent.SELECTED) {
        // Handle selection
    }
});

// FocusListener
textField.addFocusListener(new FocusListener() {
    @Override
    public void focusGained(FocusEvent e) { }
    
    @Override
    public void focusLost(FocusEvent e) { }
});
```

### 10. Layout Examples

```java
// BorderLayout
JPanel panel = new JPanel(new BorderLayout(10, 10));
panel.add(northPanel, BorderLayout.NORTH);
panel.add(centerPanel, BorderLayout.CENTER);
panel.add(southPanel, BorderLayout.SOUTH);

// GridLayout (3 rows, 2 columns)
JPanel grid = new JPanel(new GridLayout(3, 2, 5, 5));
grid.add(label1);
grid.add(field1);
grid.add(label2);
grid.add(field2);

// FlowLayout (left aligned)
JPanel flow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
flow.add(button1);
flow.add(button2);
```

---

## Common Tasks

### Task: Add a New Product Programmatically

```java
InventoryManager manager = new InventoryManager();
boolean success = manager.addProduct("New Product", "Category", 10, 99.99, "Supplier Name");
if (success) {
    System.out.println("Product added successfully");
    loadTableData(); // Refresh UI
} else {
    System.out.println("Failed to add product");
}
```

### Task: Export Table Data to List

```java
List<Product> allProducts = inventoryManager.getAllProducts();
for (Product p : allProducts) {
    System.out.println(p.toString());
}
```

### Task: Calculate Total Inventory Value

```java
List<Product> products = inventoryManager.getAllProducts();
double totalValue = products.stream()
    .mapToDouble(p -> p.getQuantity() * p.getPrice())
    .sum();
System.out.println("Total Value: $" + totalValue);
```

### Task: Find Low Stock Products

```java
List<Product> products = inventoryManager.getAllProducts();
int lowStockThreshold = 10;
List<Product> lowStock = products.stream()
    .filter(p -> p.getQuantity() < lowStockThreshold)
    .collect(Collectors.toList());
```

### Task: Get Products by Category

```java
List<Product> products = inventoryManager.getAllProducts();
List<Product> electronics = products.stream()
    .filter(p -> p.getCategory().equals("Electronics"))
    .collect(Collectors.toList());
```

---

## Extending the Application

### Adding a New Feature: Print Reports

```java
private void printInventoryReport() {
    List<Product> products = inventoryManager.getAllProducts();
    StringBuilder report = new StringBuilder();
    
    report.append("INVENTORY REPORT\n");
    report.append("================\n\n");
    
    for (Product p : products) {
        report.append(String.format("ID: %d, Name: %s, Qty: %d, Price: %.2f\n",
            p.getProductId(), p.getProductName(), 
            p.getQuantity(), p.getPrice()));
    }
    
    JOptionPane.showMessageDialog(this, report.toString(), 
                                "Inventory Report", JOptionPane.PLAIN_MESSAGE);
}
```

### Adding a New Feature: Backup Data

```java
private void backupData() {
    List<Product> products = inventoryManager.getAllProducts();
    // Save to file or database
    JOptionPane.showMessageDialog(this, "Backup completed!", 
                                "Backup", JOptionPane.INFORMATION_MESSAGE);
}
```

---

## Performance Tips

1. **Use ListIterator for large lists** - More efficient than enhanced for loop
2. **Cache frequently accessed data** - Reduce repeated method calls
3. **Use StringBuilder for string concatenation** - Faster than String concatenation
4. **Lazy load data** - Load only needed data initially
5. **Use SwingWorker for long operations** - Keep UI responsive
6. **Batch database operations** - If using database backend

---

## Debugging Tips

```java
// Enable verbose output
public static final boolean DEBUG = true;

private void debug(String message) {
    if (DEBUG) {
        System.out.println("[DEBUG] " + message);
        System.out.println("[DEBUG] Timestamp: " + System.currentTimeMillis());
    }
}

// Usage
debug("Adding product: " + productName);
debug("Table rows: " + tableModel.getRowCount());
```

---

## Summary

This document provides practical code examples for:
- Creating and managing products
- Performing CRUD operations
- Implementing search and sort functionality
- Validating user input
- Creating UI components
- Setting up event listeners
- Common tasks and extensions

Refer back to these examples when implementing new features or modifying existing functionality.
