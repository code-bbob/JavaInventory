# Installation & Quick Start Guide - Inventory Management System v2.0

## 🚀 Quick Start (30 Seconds)

```bash
cd /home/bibhab/javainventory
./run.sh
```

That's it! The application will start automatically.

---

## 📋 What You Have

### Source Code (9 Java files)
- **Models**: Product.java, Transaction.java
- **Utilities**: InventoryManager.java
- **UI**: 6 dialog classes + 2 main applications

### Compiled & Ready
- 30 compiled Java class files
- Automatic compilation via run.sh script
- No external dependencies required

### Documentation (10 files)
- User guides, technical specs, code examples
- Feature overviews, troubleshooting guides

---

## 💻 System Requirements

### Minimum
- Java 8 or higher
- 256 MB RAM
- 50 MB disk space
- Display: 1024x768

### Recommended
- Java 11 or higher
- 512 MB RAM
- 100 MB disk space
- Display: 1920x1080

### Supported OS
- Windows (with Java installed)
- macOS (with Java installed)
- Linux (with Java installed)
- WSL (Windows Subsystem for Linux)

---

## 🔧 Installation Methods

### Method 1: Using Run Script (Recommended)

```bash
cd /home/bibhab/javainventory
./run.sh
```

**What happens:**
- Script checks if compiled files exist
- Auto-compiles if needed
- Launches InventoryManagementAppV2

### Method 2: Direct Compilation & Execution

```bash
cd /home/bibhab/javainventory

# Compile
javac -d bin src/model/Product.java src/model/Transaction.java \
  src/util/InventoryManager.java src/ui/*.java

# Run v2.0 (Enhanced)
java -cp bin ui.InventoryManagementAppV2

# Or run v1.0 (Original)
java -cp bin ui.InventoryManagementApp
```

### Method 3: Using IDE (IntelliJ IDEA / Eclipse)

1. Open project folder
2. Mark `src` as sources root
3. Mark `bin` as output folder
4. Run `InventoryManagementAppV2.java`

---

## ✅ Verify Installation

After running, you should see:
1. Main window titled "Inventory Management System v2.0"
2. Two tabs: "Inventory Management" and "Transaction History"
3. Action buttons: Add, Update, Delete, Purchase, Sales, Clear, Search
4. Product table with sample data (5 products pre-loaded)
5. Menu bar with File, Edit, Help menus

---

## 🎯 First Time Usage

### 1. Explore the Inventory
- See 5 sample products in the table
- Products include Laptop, Mouse, Keyboard, Monitor, Desk Chair

### 2. Try Adding a Product
- Click "Add" button
- AddProductDialog opens
- Enter: Name, Category, Quantity, Price, Supplier
- Click "Add"

### 3. Try Recording a Purchase
- Select a product
- Click "Purchase" button
- PurchaseSalesDialog opens
- Select quantity using spinner
- Click "Confirm Purchase"
- Stock increases automatically

### 4. Try Recording a Sales
- Select a product
- Click "Sales" button
- Select quantity to sell
- System validates stock
- Click "Confirm Sales"
- Stock decreases automatically

### 5. View Transactions
- Click "Transaction History" tab
- See all purchases and sales
- Note date and time stamps

---

## 📚 Documentation Reading Order

### For First-Time Users
1. **QUICK_START.md** (5 min) - Overview
2. **README.md** (15 min) - Features & usage
3. **V2_ENHANCEMENTS.md** (10 min) - New features in v2.0

### For Developers
1. **PROJECT_OVERVIEW.md** - Architecture
2. **EVENT_LISTENERS.md** - Event handling
3. **CODE_SNIPPETS.md** - Code examples
4. Source files (well-commented)

### For Reference
- **INDEX.md** - Navigation guide
- **FILES_SUMMARY.txt** - File listing
- **EVENT_LISTENERS.md** - Technical details

---

## 🔍 File Locations

```
/home/bibhab/javainventory/
├── src/
│   ├── model/Product.java
│   ├── model/Transaction.java
│   ├── ui/InventoryManagementAppV2.java (Main - Run this!)
│   ├── ui/AddProductDialog.java
│   ├── ui/UpdateProductDialog.java
│   ├── ui/DeleteProductDialog.java
│   ├── ui/PurchaseSalesDialog.java
│   └── util/InventoryManager.java
│
├── bin/ (Compiled classes - auto-generated)
│
├── run.sh (Executable script)
│
└── Documentation
    ├── V2_ENHANCEMENTS.md (Read this first!)
    ├── README.md
    ├── QUICK_START.md
    ├── PROJECT_OVERVIEW.md
    └── ...more files
```

---

## 🎓 Feature Walkthrough

### Adding a Product
```
Click "Add" → Dialog opens → Fill form → Click "Add" → Product added
```

### Updating a Product
```
Select product → Click "Update" → Dialog opens with current data → 
Modify → Click "Update" → Product updated
```

### Deleting a Product
```
Select product → Click "Delete" → Confirmation dialog → 
Click "Delete" → Product removed
```

### Recording Purchase (NEW in v2.0)
```
Select product → Click "Purchase" → Dialog shows current stock → 
Use spinner to select quantity → Click "Confirm" → Stock increases
```

### Recording Sales (NEW in v2.0)
```
Select product → Click "Sales" → Dialog shows current stock → 
Select quantity → System validates → Click "Confirm" → Stock decreases
```

### Viewing Transactions (NEW in v2.0)
```
Click "Transaction History" tab → See all purchases/sales with timestamps
```

---

## ⌨️ Keyboard Shortcuts

| Shortcut | Action |
|----------|--------|
| Ctrl+N | Clear form / New |
| Ctrl+R | Refresh data |
| Ctrl+Q | Exit application |
| Ctrl+S | Show statistics |
| F1 | Help contents |
| Enter | Search (in search field) |

---

## 🆘 Troubleshooting

### Issue: "Java not found"
**Solution**: Install Java 8 or higher
```bash
# Check Java version
java -version

# If not installed, install Java:
# Windows: Download from oracle.com or use chocolatey
# macOS: brew install java
# Linux: sudo apt install default-jdk
```

### Issue: "Cannot run script"
**Solution**: Make script executable
```bash
chmod +x run.sh
./run.sh
```

### Issue: "Compilation error"
**Solution**: Verify all files are present
```bash
# Check source files exist
ls src/model/*.java
ls src/ui/*.java
ls src/util/*.java

# Recompile
javac -d bin src/model/*.java src/util/*.java src/ui/*.java
```

### Issue: "Application won't open dialogs"
**Solution**: Verify compilation was successful
```bash
# Recompile everything
./run.sh

# Or manually
javac -d bin src/model/Product.java src/model/Transaction.java \
  src/util/InventoryManager.java src/ui/*.java
```

### Issue: "Buttons don't respond"
**Solution**: Application may need restart
```bash
./run.sh
```

---

## 🎯 Recommended First Steps

1. **Run the application**
   ```bash
   ./run.sh
   ```

2. **Read V2_ENHANCEMENTS.md**
   - Understand what's new
   - See feature descriptions

3. **Test each feature**
   - Add a product
   - Record a purchase
   - Record a sales
   - View transaction history

4. **Read README.md**
   - Complete user guide
   - All keyboard shortcuts
   - Troubleshooting

5. **Explore code** (optional)
   - Review src/ui/InventoryManagementAppV2.java
   - See how dialogs work
   - Understand transaction tracking

---

## 📊 Sample Data

The application includes 5 pre-loaded products:

| ID | Product | Category | Qty | Price |
|----|---------|----------|-----|-------|
| 1001 | Laptop | Electronics | 5 | $999.99 |
| 1002 | Mouse | Electronics | 50 | $25.50 |
| 1003 | Keyboard | Electronics | 30 | $75.00 |
| 1004 | Monitor | Electronics | 10 | $299.99 |
| 1005 | Desk Chair | Furniture | 15 | $199.99 |

Use these to test purchase and sales features!

---

## ✨ Key Features Summary

### v2.0 (Current)
✅ CRUD operations with popup dialogs
✅ Purchase and sales tracking
✅ Transaction history with timestamps
✅ Real-time stock updates
✅ Tabbed interface
✅ Enhanced statistics
✅ Data validation
✅ Search and sort
✅ Menu bar with shortcuts

### What's Different from v1.0
- **Popup dialogs** instead of inline forms
- **Purchase/Sales** functionality (new)
- **Transaction tracking** (new)
- **Tabbed interface** (enhanced)
- **Date/Time** tracking (new)
- All original features preserved ✅

---

## 🚀 Next Steps After Installation

### Option 1: Immediate Use
1. Run `./run.sh`
2. Test all features
3. Add/delete products
4. Record purchases and sales
5. View transaction history

### Option 2: Learn the Code
1. Review V2_ENHANCEMENTS.md
2. Read PROJECT_OVERVIEW.md
3. Explore src/ui/*.java
4. Study transaction logic
5. Understand dialog patterns

### Option 3: Extend the System
1. Read CODE_SNIPPETS.md
2. Study database integration examples
3. Add persistence (MySQL/SQLite)
4. Export to CSV/Excel
5. Add user authentication

---

## 📞 Support

**Need help?**
- Read V2_ENHANCEMENTS.md (new features)
- Read README.md (general guide)
- Read CODE_SNIPPETS.md (code examples)
- Read PROJECT_OVERVIEW.md (technical details)
- Check source code (well-commented)

**Found a bug?**
- Verify all files are present
- Recompile: `./run.sh`
- Check console for error messages

**Want to extend?**
- Follow OOP principles
- Keep code well-commented
- Add error handling
- Test thoroughly

---

## ✅ Installation Verification Checklist

- [ ] Java installed (version 8+)
- [ ] Project folder exists at /home/bibhab/javainventory
- [ ] Source files present (src/model/, src/ui/, src/util/)
- [ ] Can run ./run.sh successfully
- [ ] Application window opens
- [ ] Two tabs visible (Inventory, Transactions)
- [ ] Sample data loaded (5 products)
- [ ] All buttons functional
- [ ] Can add product
- [ ] Can record purchase
- [ ] Can record sales
- [ ] Can view transactions

---

## �� You're Ready!

Your Inventory Management System v2.0 is now installed and ready to use.

**Start now:**
```bash
cd /home/bibhab/javainventory
./run.sh
```

Enjoy! 🚀

---

**Version**: 2.0  
**Date**: April 19, 2026  
**Status**: Ready to Use ✅
