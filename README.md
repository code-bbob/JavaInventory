# Inventory Management System

A comprehensive Java Swing-based Inventory Management System with a user-friendly GUI, complete CRUD operations, advanced search and sort functionality, and multiple event listeners.

## Features

### Core Functionality
- **Add Products**: Add new products to the inventory with all details
- **Update Products**: Modify existing product information
- **Delete Products**: Remove products from inventory with confirmation dialog
- **Display Records**: View all products in a sortable JTable
- **Search Functionality**: 
  - Search by Product ID
  - Search by Product Name (partial match)
  - Real-time filtering
- **Sort Functionality**:
  - Sort by Name (Ascending/Descending)
  - Sort by ID (Ascending/Descending)
  - Sort by Price (Ascending/Descending)
  - Sort by Quantity

### Event Listeners Implemented
1. **ActionListener** - For all buttons (Add, Update, Delete, Clear, Search)
2. **KeyListener** - For search field (real-time search with Enter key support)
3. **MouseListener** - For table row selection (auto-populate form)
4. **WindowListener** - For frame opening, closing, and lifecycle events
5. **ItemListener** - For sort dropdown selections
6. **FocusListener** - For text field focus events with visual feedback
7. **DocumentListener (via KeyListener)** - For input validation (quantity and price)

### Menu Bar
- **File Menu** (Alt+F)
  - New (Ctrl+N) - Clear form
  - Refresh (Ctrl+R) - Reload all data
  - Exit (Ctrl+Q) - Close application
  
- **Edit Menu** (Alt+E)
  - Clear All (Ctrl+Del) - Clear form
  - Statistics (Ctrl+S) - View inventory statistics
  
- **Help Menu** (Alt+H)
  - About - Application information
  - Help Contents (F1) - User guide

### Validation
- Empty field validation
- Numeric validation for Quantity and Price fields
- Positive number validation
- Product ID existence check before update/delete

### UI Features
- Professional layout with BorderLayout, GridLayout, and FlowLayout
- Color-coded buttons (Green for Add, Blue for Update, Red for Delete, Orange for Clear, Purple for Search)
- JTable with column headers and read-only cells
- Form inputs for all product attributes
- Status bar showing current operation status
- Input field highlighting on focus
- Scroll pane for large data sets

### Additional Features
- Sample data pre-loaded for demonstration
- Decimal formatting for prices
- Confirmation dialogs for destructive actions
- Error handling and user-friendly messages
- Statistics display (total products, total quantity, total value)
- Auto-populate form when selecting table rows

## Project Structure

```
javainventory/
├── src/
│   ├── model/
│   │   └── Product.java           # Product model class
│   ├── ui/
│   │   └── InventoryManagementApp.java  # Main GUI application
│   └── util/
│       └── InventoryManager.java  # Business logic and CRUD operations
├── bin/                           # Compiled class files (generated)
├── run.sh                         # Run script
└── README.md                      # This file
```

## Requirements

- Java Development Kit (JDK) 8 or higher
- Java Runtime Environment (JRE) 8 or higher

## Compilation

To compile the application, run:

```bash
javac -d bin src/model/Product.java src/util/InventoryManager.java src/ui/InventoryManagementApp.java
```

Or use the provided run script which will auto-compile if needed.

## Running the Application

### Using the run script:
```bash
./run.sh
```

### Using Java directly:
```bash
java -cp bin ui.InventoryManagementApp
```

## Usage Guide

### Adding a Product
1. Fill in all form fields (Product Name, Category, Quantity, Price, Supplier)
2. Click the "Add" button or press Enter in any field
3. A success message will appear
4. The new product will be added to the table

### Updating a Product
1. Click on a row in the table to select it
2. The form will auto-populate with the product details
3. Modify any fields as needed
4. Click the "Update" button
5. Confirm the changes

### Deleting a Product
1. Click on a row in the table to select it
2. Click the "Delete" button
3. Confirm the deletion in the dialog
4. The product will be removed from inventory

### Searching
1. Enter a product name or ID in the search field at the top
2. Click "Search" button or press Enter
3. The table will display matching products
4. Leave search field empty and click Search to see all products

### Sorting
1. Select a sort criteria from the "Sort By" dropdown (Name, ID, Price, Quantity)
2. Select the order from the "Order" dropdown (Ascending or Descending)
3. The table will be sorted accordingly

### Keyboard Shortcuts
| Shortcut | Action |
|----------|--------|
| Ctrl+N | Clear/New Form |
| Ctrl+R | Refresh Data |
| Ctrl+Q | Exit Application |
| Ctrl+S | Show Statistics |
| F1 | Help Contents |
| Ctrl+Del | Clear Form |
| Enter (in Search) | Perform Search |

## Class Descriptions

### Product.java (model)
Represents a single product in the inventory with the following attributes:
- productId: Unique identifier
- productName: Name of the product
- category: Product category
- quantity: Stock quantity
- price: Unit price
- supplier: Supplier name

### InventoryManager.java (util)
Handles all business logic and data management:
- CRUD operations (Create, Read, Update, Delete)
- Search functionality (by name and ID)
- Sorting functionality (by name, ID, price, quantity)
- Data validation
- Sample data initialization

### InventoryManagementApp.java (ui)
Main GUI application with:
- JFrame as main window
- Multiple panels (Form, Table, Buttons, Sort, Status)
- Event listener implementations
- Menu bar with mnemonics and accelerators
- Dialog messages using JOptionPane
- Table model and sorter
- All user interactions

## Sample Data

The application comes with pre-loaded sample products:
- Laptop (Electronics) - 5 units @ $999.99
- Mouse (Electronics) - 50 units @ $25.50
- Keyboard (Electronics) - 30 units @ $75.00
- Monitor (Electronics) - 10 units @ $299.99
- Desk Chair (Furniture) - 15 units @ $199.99

## Code Quality

- Object-Oriented Design principles followed
- Clear separation of concerns (Model, View, Util)
- Comprehensive comments and documentation
- Exception handling for user input
- Consistent naming conventions
- Well-structured event handling

## Future Enhancements

- Database persistence (MySQL, SQLite)
- Export to CSV/Excel
- Barcode scanning integration
- Low stock alerts
- User authentication
- Multi-language support
- Advanced reporting and analytics
- Inventory history tracking

## Troubleshooting

### Application won't start
- Ensure Java is installed: `java -version`
- Check if all source files are present
- Recompile the project

### Input fields not accepting numbers
- This is intentional for Quantity and Price fields (validation in place)
- Ensure you're typing valid numbers (0-9 for quantity, 0-9 and . for price)

### Table not updating
- Click Refresh button or press Ctrl+R
- Check if operations were successful (look for dialog messages)

## License

This project is provided as-is for educational and commercial purposes.

## Author

Developed as a comprehensive Java Swing GUI application demonstrating professional software development practices.

---

**Version**: 1.0  
**Last Updated**: April 2026
