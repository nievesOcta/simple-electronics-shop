package com.electronicsshop.db;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

// Archivo principal del manejo de bases de datos, si tienen dudas acerca del proyecto, lean esto

public class DatabaseManager {
    private static final String DB_NAME = "electronics_shop.db";
    private static DatabaseManager instance;
    private Connection connection;

    private DatabaseManager() {
        try {
            String dbPath = resolveDbPath();
            connection = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
            connection.createStatement().execute("PRAGMA foreign_keys = ON");
            createTables();
        } catch (Exception e) {
            throw new RuntimeException("Database initialization failed: " + e.getMessage(), e);
        }
    }

    private String resolveDbPath() {
        try {
            String location = DatabaseManager.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI().getPath();
            File dir = new File(location).getParentFile();
            if (dir != null && dir.exists()) {
                return dir.getAbsolutePath() + File.separator + DB_NAME;
            }
        } catch (Exception ignored) {}
        return DB_NAME;
    }

    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    private void createTables() throws SQLException {
        try (Statement s = connection.createStatement()) {
            s.executeUpdate(
                "CREATE TABLE IF NOT EXISTS components (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL," +
                "category TEXT DEFAULT ''," +
                "description TEXT DEFAULT ''," +
                "price REAL NOT NULL DEFAULT 0.0," +
                "stock_quantity INTEGER NOT NULL DEFAULT 0)"
            );
            s.executeUpdate(
                "CREATE TABLE IF NOT EXISTS quotations (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "customer_name TEXT NOT NULL," +
                "description TEXT DEFAULT ''," +
                "status TEXT NOT NULL DEFAULT 'DRAFT'," +
                "created_date TEXT NOT NULL)"
            );
            s.executeUpdate(
                "CREATE TABLE IF NOT EXISTS quotation_items (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "quotation_id INTEGER NOT NULL," +
                "component_id INTEGER," +
                "item_name TEXT NOT NULL," +
                "quantity INTEGER NOT NULL DEFAULT 1," +
                "unit_price REAL NOT NULL DEFAULT 0.0," +
                "FOREIGN KEY (quotation_id) REFERENCES quotations(id)," +
                "FOREIGN KEY (component_id) REFERENCES components(id))"
            );
            s.executeUpdate(
                "CREATE TABLE IF NOT EXISTS sales (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "customer_name TEXT DEFAULT ''," +
                "sale_date TEXT NOT NULL," +
                "total_amount REAL NOT NULL DEFAULT 0.0," +
                "notes TEXT DEFAULT '')"
            );
            s.executeUpdate(
                "CREATE TABLE IF NOT EXISTS sale_items (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "sale_id INTEGER NOT NULL," +
                "component_id INTEGER," +
                "item_name TEXT NOT NULL," +
                "quantity INTEGER NOT NULL DEFAULT 1," +
                "unit_price REAL NOT NULL DEFAULT 0.0," +
                "FOREIGN KEY (sale_id) REFERENCES sales(id)," +
                "FOREIGN KEY (component_id) REFERENCES components(id))"
            );
        }
    }
}
