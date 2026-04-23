#!/bin/bash

# Inventory Management System - Run Script
# Launches the enhanced v2.0 with popup dialogs, transaction tracking, and SQLite DB storage

cd "$(dirname "$0")"

# Ensure SQLite JDBC driver is available
SQLITE_JDBC_JAR="lib/sqlite-jdbc.jar"
SQLITE_JDBC_URL="https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.46.1.3/sqlite-jdbc-3.46.1.3.jar"

if [ ! -f "$SQLITE_JDBC_JAR" ]; then
    echo "SQLite JDBC driver not found. Downloading..."
    mkdir -p lib
    if command -v curl >/dev/null 2>&1; then
        curl -L "$SQLITE_JDBC_URL" -o "$SQLITE_JDBC_JAR"
    elif command -v wget >/dev/null 2>&1; then
        wget "$SQLITE_JDBC_URL" -O "$SQLITE_JDBC_JAR"
    else
        echo "Neither curl nor wget is available to download SQLite JDBC driver."
        echo "Please download the jar manually and place it at $SQLITE_JDBC_JAR"
        exit 1
    fi

    if [ ! -f "$SQLITE_JDBC_JAR" ]; then
        echo "Failed to download SQLite JDBC driver."
        exit 1
    fi
fi

# Compile the application
echo "Compiling the application..."
javac -d bin src/model/Product.java src/model/Transaction.java src/util/InventoryManager.java src/ui/*.java
if [ $? -ne 0 ]; then
    echo "Compilation failed!"
    exit 1
fi

# Run the enhanced application v2.0
echo "Starting Inventory Management System v2.0 (Enhanced)..."
java -cp "bin:$SQLITE_JDBC_JAR" ui.InventoryManagementAppV2
