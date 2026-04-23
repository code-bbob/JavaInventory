# Event Listeners Documentation

## Overview
The Inventory Management System implements 7 different event listeners to handle various user interactions and system events. This document details each listener implementation.

---

## 1. ActionListener

### Purpose
Handles button clicks and menu item selections.

### Implementation
```java
addButton.addActionListener(new ActionListener() {
    @Override
    public void actionPerformed(ActionEvent e) {
        addProduct();
    }
});
```

### Used for:
- Add Button - Adds new product to inventory
- Update Button - Updates selected product
- Delete Button - Deletes selected product
- Clear Button - Clears the form
- Search Button - Performs product search
- Menu Items - File, Edit, and Help menu actions

### Total ActionListeners: 5+ (buttons and menu items)

---

## 2. KeyListener

### Purpose
Detects keyboard input events (key typing, pressing, releasing).

### Implementation 1 - Search Field (Real-time Search)
```java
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
        String searchText = searchField.getText().trim();
        if (searchText.isEmpty()) {
            loadTableData();
        }
    }
});
```

### Implementation 2 - Quantity Field (Validation)
```java
quantityField.addKeyListener(new KeyListener() {
    @Override
    public void keyTyped(KeyEvent e) {
        char c = e.getKeyChar();
        if (!Character.isDigit(c)) {
            e.consume(); // Block non-numeric input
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
```

### Implementation 3 - Price Field (Validation)
```java
priceField.addKeyListener(new KeyListener() {
    @Override
    public void keyTyped(KeyEvent e) {
        char c = e.getKeyChar();
        if (!Character.isDigit(c) && c != '.') {
            e.consume(); // Block non-numeric and non-decimal input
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
```

### Used for:
- Search Field - Enter key to search, real-time clearing
- Quantity Field - Only allow digits
- Price Field - Only allow digits and decimal point

### Total KeyListeners: 3

---

## 3. MouseListener

### Purpose
Detects mouse events (click, press, release, enter, exit).

### Implementation
```java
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
```

### Used for:
- Table Row Selection - When user clicks a row, the form is auto-populated with product details
- Used to enable Update and Delete operations

### Total MouseListeners: 1

---

## 4. WindowListener

### Purpose
Handles window/frame lifecycle events (open, close, minimize, maximize, etc.).

### Implementation
```java
addWindowListener(new WindowListener() {
    @Override
    public void windowOpened(WindowEvent e) {
        statusLabel.setText("Application started | Total Products: " + 
                           inventoryManager.getProductCount());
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
```

### Used for:
- Window Open - Initialize status label with product count
- Window Closing - Graceful exit with confirmation dialog
- Application Lifecycle Management

### Total WindowListeners: 1

---

## 5. ItemListener

### Purpose
Detects changes in selectable components (ComboBox, CheckBox, etc.).

### Implementation 1 - Sort By ComboBox
```java
sortComboBox.addItemListener(e -> {
    if (e.getStateChange() == ItemEvent.SELECTED) {
        performSort();
    }
});
```

### Implementation 2 - Order ComboBox
```java
orderComboBox.addItemListener(e -> {
    if (e.getStateChange() == ItemEvent.SELECTED) {
        performSort();
    }
});
```

### Used for:
- Sort By Dropdown - Change sort criteria (Name, ID, Price, Quantity)
- Order Dropdown - Change sort order (Ascending, Descending)
- Automatic table re-sorting on selection change

### Total ItemListeners: 2

---

## 6. FocusListener

### Purpose
Detects when a component gains or loses focus.

### Implementation
```java
productNameField.addFocusListener(new FocusListener() {
    @Override
    public void focusGained(FocusEvent e) {
        productNameField.setBackground(new Color(255, 250, 205)); // Light yellow
    }

    @Override
    public void focusLost(FocusEvent e) {
        productNameField.setBackground(Color.WHITE);
    }
});
```

### Used for:
- Product Name Field - Visual feedback when field is active
- Light yellow background when focused
- White background when not focused
- Improves user experience

### Total FocusListeners: 1

---

## Event Listener Summary

| Listener Type | Count | Components | Function |
|---|---|---|---|
| ActionListener | 5+ | Buttons, Menu Items | Execute actions on click |
| KeyListener | 3 | Search Field, Quantity, Price | Handle keyboard input |
| MouseListener | 1 | Product Table | Select rows, populate form |
| WindowListener | 1 | Main Frame | Manage window lifecycle |
| ItemListener | 2 | Sort Dropdowns | Handle dropdown changes |
| FocusListener | 1 | Name Field | Visual feedback on focus |
| **TOTAL** | **13+** | **Multiple** | **Comprehensive interaction** |

---

## Event Flow Diagram

```
User Input
    ↓
Event Generated
    ↓
Listener Detects Event
    ↓
Handler Method Called
    ↓
Action Performed
    ↓
UI Updated
    ↓
User Sees Result
```

---

## Key Features of Event Handling

1. **Input Validation** - KeyListener prevents invalid input
2. **Real-time Response** - Immediate UI updates on events
3. **User Feedback** - Visual and dialog feedback for actions
4. **Error Handling** - Try-catch blocks in ActionListeners
5. **Graceful Exit** - Confirmation dialogs before destructive actions
6. **Focus Management** - Visual cues for active inputs
7. **Keyboard Navigation** - Menu mnemonics and accelerators

---

## Best Practices Implemented

✓ Separate listener implementations for clarity  
✓ Null checks before accessing selected data  
✓ Exception handling in event handlers  
✓ UI thread safety with SwingUtilities  
✓ Logical grouping of related events  
✓ Meaningful method names (e.g., `performSearch()`, `addProduct()`)  
✓ Comments explaining event handlers  
✓ Avoiding infinite loops in event handlers  

---

## Testing Event Listeners

To test each listener:

1. **ActionListener** - Click each button, check corresponding action
2. **KeyListener** - Type in search field, try non-numeric in quantity
3. **MouseListener** - Click table rows, form should populate
4. **WindowListener** - Open app (status shows), close with X button
5. **ItemListener** - Change sort criteria, table should re-sort
6. **FocusListener** - Click product name field, observe color change

---

## Common Issues and Solutions

| Issue | Solution |
|---|---|
| Event not firing | Check if listener is properly added |
| Null pointer exception | Add null checks in event handler |
| Duplicate events | Use ItemEvent.SELECTED check for ItemListener |
| Slow response | Keep event handlers lightweight |
| Memory leak | Remove listeners when component is destroyed |

---

## Conclusion

The application uses 13+ event listeners to provide a responsive, user-friendly interface. Each listener is strategically placed to handle specific user interactions, making the application intuitive and professional.
