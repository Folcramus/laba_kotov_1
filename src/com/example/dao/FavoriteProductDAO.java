package com.example.dao;

import com.example.model.Product;
import com.example.database.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) для работы с избранными товарами
 * Обеспечивает взаимодействие с базой данных для операций CRUD с избранными товарами
 */
public class FavoriteProductDAO {

    /**
     * Добавляет товар в список избранных
     * Использует INSERT OR IGNORE для избежания дубликатов
     *
     * @param product товар для добавления в избранное
     * @return true если товар успешно добавлен, false в случае ошибки или если товар уже в избранном
     */
    public boolean addToFavorites(Product product) {
        // SQL запрос с OR IGNORE для игнорирования попыток добавления дубликатов
        String sql = "INSERT OR IGNORE INTO favorite_products " +
                "(product_id, title, description, price, category, image, rating) " +
                "VALUES(?, ?, ?, ?, ?, ?, ?)";

        // Использование try-with-resources для автоматического закрытия соединения и statement
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Установка параметров в prepared statement для защиты от SQL-инъекций
            pstmt.setInt(1, product.getId());
            pstmt.setString(2, product.getTitle());
            pstmt.setString(3, product.getDescription());
            pstmt.setDouble(4, product.getPrice());
            pstmt.setString(5, product.getCategory());
            pstmt.setString(6, product.getImage());
            pstmt.setDouble(7, product.getRating());

            // Выполнение запроса и получение количества затронутых строк
            int affectedRows = pstmt.executeUpdate();
            // Возвращаем true если была добавлена хотя бы одна строка
            return affectedRows > 0;

        } catch (SQLException e) {
            // Логирование ошибки и возврат false при возникновении исключения
            System.err.println("Ошибка добавления в избранное: " + e.getMessage());
            return false;
        }
    }

    /**
     * Удаляет товар из списка избранных по идентификатору товара
     *
     * @param productId идентификатор товара для удаления из избранного
     * @return true если товар успешно удален, false если товар не найден или произошла ошибка
     */
    public boolean removeFromFavorites(int productId) {
        // SQL запрос для удаления товара по идентификатору
        String sql = "DELETE FROM favorite_products WHERE product_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Установка параметра productId в запрос
            pstmt.setInt(1, productId);
            // Выполнение запроса и получение количества удаленных строк
            int affectedRows = pstmt.executeUpdate();
            // Возвращаем true если была удалена хотя бы одна строка
            return affectedRows > 0;

        } catch (SQLException e) {
            // Логирование ошибки удаления
            System.err.println("Ошибка удаления из избранного: " + e.getMessage());
            return false;
        }
    }

    /**
     * Получает все избранные товары из базы данных
     * Товары возвращаются в порядке убывания даты добавления (новые первыми)
     *
     * @return список объектов Product, представляющих избранные товары
     */
    public List<Product> getAllFavorites() {
        List<Product> favorites = new ArrayList<>();
        // SQL запрос для получения всех избранных товаров, отсортированных по дате добавления
        String sql = "SELECT * FROM favorite_products ORDER BY added_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            // Итерация по результатам запроса
            while (rs.next()) {
                // Создание нового объекта Product
                Product product = new Product();
                // Заполнение объекта данными из ResultSet
                product.setId(rs.getInt("product_id"));
                product.setTitle(rs.getString("title"));
                product.setDescription(rs.getString("description"));
                product.setPrice(rs.getDouble("price"));
                product.setCategory(rs.getString("category"));
                product.setImage(rs.getString("image"));
                product.setRating(rs.getDouble("rating"));

                // Добавление товара в список результатов
                favorites.add(product);
            }

        } catch (SQLException e) {
            // Логирование ошибки при получении данных
            System.err.println("Ошибка получения избранных товаров: " + e.getMessage());
        }

        // Возврат списка избранных товаров (может быть пустым)
        return favorites;
    }

    /**
     * Проверяет, находится ли товар в списке избранных
     *
     * @param productId идентификатор товара для проверки
     * @return true если товар находится в избранном, false если нет или произошла ошибка
     */
    public boolean isFavorite(int productId) {
        // SQL запрос для проверки существования товара в избранном
        // SELECT 1 используется для оптимизации - не нужно получать все данные
        String sql = "SELECT 1 FROM favorite_products WHERE product_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Установка параметра productId в запрос
            pstmt.setInt(1, productId);
            // Выполнение запроса и получение результата
            ResultSet rs = pstmt.executeQuery();
            // Если ResultSet содержит хотя бы одну строку - товар в избранном
            return rs.next();

        } catch (SQLException e) {
            // Логирование ошибки проверки
            System.err.println("Ошибка проверки избранного: " + e.getMessage());
            return false;
        }
    }
}