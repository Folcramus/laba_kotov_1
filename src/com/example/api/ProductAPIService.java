package com.example.api;

import com.example.model.Product;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class ProductAPIService {
    private static final String API_URL = "https://fakestoreapi.com/products";
    private List<Product> cachedProducts; // Кэш для хранения загруженных продуктов

    /**
     * Получает список всех продуктов из API
     * @return список объектов Product
     */
    public List<Product> fetchProducts() {
        // Используем кэш, если данные уже загружены
        if (cachedProducts != null) {
            return new ArrayList<>(cachedProducts);
        }

        List<Product> products = new ArrayList<>();

        try {
            URL url = new URL(API_URL);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);

            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader in = new BufferedReader(
                        new InputStreamReader(connection.getInputStream())
                );

                String inputLine;
                StringBuilder content = new StringBuilder();
                while ((inputLine = in.readLine()) != null) {
                    content.append(inputLine);
                }
                in.close();

                // Парсим JSON и создаем объекты Product
                products = parseProductsFromJson(content.toString());

                // Сохраняем в кэш
                cachedProducts = new ArrayList<>(products);

            } else {
                System.err.println("Ошибка HTTP: " + responseCode);
                products = getSampleProducts();
            }

            connection.disconnect();

        } catch (Exception e) {
            System.err.println("Ошибка при получении данных из API: " + e.getMessage());
            products = getSampleProducts();
        }

        return products;
    }

    /**
     * Парсит JSON строку в список объектов Product
     * @param jsonString JSON строка с данными о продуктах
     * @return список объектов Product
     */
    private List<Product> parseProductsFromJson(String jsonString) {
        List<Product> products = new ArrayList<>();
        JSONArray productsArray = new JSONArray(jsonString);

        for (int i = 0; i < productsArray.length(); i++) {
            JSONObject productNode = productsArray.getJSONObject(i);

            // Создаем объект Product через конструктор со всеми параметрами
            Product product = new Product(
                    productNode.getInt("id"),
                    productNode.getString("title"),
                    productNode.getString("description"),
                    productNode.getDouble("price"),
                    productNode.getString("category"),
                    productNode.getString("image"),
                    productNode.getJSONObject("rating").getDouble("rate")
            );

            products.add(product);
        }

        return products;
    }

    /**
     * Получает продукт по ID
     * @param id идентификатор продукта
     * @return объект Product или null, если не найден
     */
    public Product getProductById(int id) {
        List<Product> products = fetchProducts();
        return products.stream()
                .filter(product -> product.getId() == id)
                .findFirst()
                .orElse(null);
    }

    /**
     * Получает продукты по категории
     * @param category категория для фильтрации
     * @return отфильтрованный список продуктов
     */
    public List<Product> fetchProductsByCategory(String category) {
        List<Product> allProducts = fetchProducts();
        List<Product> filteredProducts = new ArrayList<>();

        for (Product product : allProducts) {
            if (product.getCategory().equalsIgnoreCase(category)) {
                filteredProducts.add(product);
            }
        }

        return filteredProducts;
    }

    /**
     * Получает продукты в указанном ценовом диапазоне
     * @param minPrice минимальная цена
     * @param maxPrice максимальная цена
     * @return отфильтрованный список продуктов
     */
    public List<Product> getProductsByPriceRange(double minPrice, double maxPrice) {
        List<Product> allProducts = fetchProducts();
        List<Product> filteredProducts = new ArrayList<>();

        for (Product product : allProducts) {
            if (product.getPrice() >= minPrice && product.getPrice() <= maxPrice) {
                filteredProducts.add(product);
            }
        }

        return filteredProducts;
    }

    /**
     * Получает продукты с рейтингом выше указанного
     * @param minRating минимальный рейтинг
     * @return отфильтрованный список продуктов
     */
    public List<Product> getProductsByRating(double minRating) {
        List<Product> allProducts = fetchProducts();
        List<Product> filteredProducts = new ArrayList<>();

        for (Product product : allProducts) {
            if (product.getRating() >= minRating) {
                filteredProducts.add(product);
            }
        }

        return filteredProducts;
    }

    /**
     * Ищет продукты по названию (регистронезависимо)
     * @param searchQuery поисковый запрос
     * @return список найденных продуктов
     */
    public List<Product> searchProducts(String searchQuery) {
        List<Product> allProducts = fetchProducts();
        List<Product> foundProducts = new ArrayList<>();

        for (Product product : allProducts) {
            if (product.getTitle().toLowerCase().contains(searchQuery.toLowerCase()) ||
                    product.getDescription().toLowerCase().contains(searchQuery.toLowerCase())) {
                foundProducts.add(product);
            }
        }

        return foundProducts;
    }

    /**
     * Получает все доступные категории продуктов
     * @return список уникальных категорий
     */
    public List<String> getAllCategories() {
        List<Product> allProducts = fetchProducts();
        List<String> categories = new ArrayList<>();

        for (Product product : allProducts) {
            String category = product.getCategory();
            if (!categories.contains(category)) {
                categories.add(category);
            }
        }

        return categories;
    }

    /**
     * Очищает кэш продуктов (для принудительного обновления данных)
     */
    public void clearCache() {
        cachedProducts = null;
    }

    /**
     * Резервные тестовые данные на случай недоступности API
     */
    private List<Product> getSampleProducts() {
        List<Product> sampleProducts = new ArrayList<>();

        sampleProducts.add(new Product(1, "Ноутбук", "Мощный игровой ноутбук", 999.99, "electronics", "https://via.placeholder.com/150", 4.5));
        sampleProducts.add(new Product(2, "Смартфон", "Флагманский смартфон", 799.99, "electronics", "https://via.placeholder.com/150", 4.8));
        sampleProducts.add(new Product(3, "Футболка", "Хлопковая футболка", 29.99, "clothing", "https://via.placeholder.com/150", 4.2));
        sampleProducts.add(new Product(4, "Книга", "Интересная книга", 19.99, "books", "https://via.placeholder.com/150", 4.7));
        sampleProducts.add(new Product(5, "Наушники", "Беспроводные наушники", 149.99, "electronics", "https://via.placeholder.com/150", 4.3));
        sampleProducts.add(new Product(6, "Часы", "Умные часы", 199.99, "electronics", "https://via.placeholder.com/150", 4.4));
        sampleProducts.add(new Product(7, "Сумка", "Кожаная сумка", 89.99, "clothing", "https://via.placeholder.com/150", 4.1));
        sampleProducts.add(new Product(8, "Кошелек", "Кожаный кошелек", 49.99, "clothing", "https://via.placeholder.com/150", 4.0));

        return sampleProducts;
    }
}