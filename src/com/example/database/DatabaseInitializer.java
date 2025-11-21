package com.example.database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {

    public static void initializeDatabase() {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS favorite_products (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "product_id INTEGER NOT NULL UNIQUE, " +
                "title TEXT NOT NULL, " +
                "description TEXT, " +
                "price REAL NOT NULL, " +
                "category TEXT NOT NULL, " +
                "image TEXT, " +
                "rating REAL, " +
                "added_date DATETIME DEFAULT CURRENT_TIMESTAMP" +
                ")";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute(createTableSQL);
            System.out.println("База данных избранных товаров инициализирована успешно");

        } catch (SQLException e) {
            System.err.println("Ошибка инициализации базы данных: " + e.getMessage());
        }
    }
}