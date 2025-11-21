package com.example;

import com.example.database.DatabaseInitializer;
import com.example.ui.MainFrame;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {

        try {

            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Ошибка установки Look and Feel: " + e.getMessage());
        }

        // Инициализация базы данных
        DatabaseInitializer.initializeDatabase();

        // Запуск GUI в Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            MainFrame mainFrame = new MainFrame();
            mainFrame.setVisible(true);
        });

        // Закрытие соединения с БД при выходе
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            com.example.database.DatabaseConnection.closeConnection();
        }));
    }
}