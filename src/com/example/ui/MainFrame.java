package com.example.ui;

import com.example.model.Product;
import com.example.api.ProductAPIService;
import com.example.dao.FavoriteProductDAO;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Главное окно приложения - отображает каталог товаров
 * Содержит панель инструментов, список товаров и статусную строку
 */
public class MainFrame extends JFrame {
    // Сервис для работы с API товаров
    private ProductAPIService apiService;
    // DAO для работы с избранными товарами
    private FavoriteProductDAO favoriteDAO;
    // Панель для отображения списка товаров
    private JPanel productsPanel;
    // Метка для отображения статуса операций
    private JLabel statusLabel;
    // Текущий список товаров для отображения
    private List<Product> currentProducts;

    /**
     * Конструктор главного окна
     * Инициализирует сервисы и компоненты интерфейса
     */
    public MainFrame() {
        this.apiService = new ProductAPIService();
        this.favoriteDAO = new FavoriteProductDAO();
        initComponents(); // Инициализация компонентов UI
        loadProducts();   // Загрузка товаров при старте
    }

    /**
     * Инициализация всех компонентов пользовательского интерфейса
     */
    private void initComponents() {
        // Настройка основных параметров окна
        setTitle("Каталог товаров - Open API");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null); // Центрирование окна на экране

        // Установка менеджера компоновки для главного окна
        setLayout(new BorderLayout());

        // Создание и настройка панели инструментов
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false); // Запрещаем перемещение панели инструментов

        // Создание кнопок панели инструментов
        JButton refreshButton = new JButton("Обновить");
        refreshButton.addActionListener(e -> loadProducts()); // Обновление списка товаров

        JButton favoritesButton = new JButton("Избранное");
        favoritesButton.addActionListener(e -> showFavorites()); // Показ избранных товаров

        JButton searchButton = new JButton("Поиск");
        searchButton.addActionListener(e -> showSearchDialog()); // Открытие диалога поиска

        JButton filterButton = new JButton("Фильтр по категории");
        filterButton.addActionListener(e -> showFilterDialog()); // Открытие диалога фильтрации

        // Добавление кнопок на панель инструментов
        toolBar.add(refreshButton);
        toolBar.addSeparator(); // Разделитель между группами кнопок
        toolBar.add(favoritesButton);
        toolBar.addSeparator();
        toolBar.add(searchButton);
        toolBar.add(filterButton);

        // Размещение панели инструментов в верхней части окна
        add(toolBar, BorderLayout.NORTH);

        // Создание и настройка панели статуса
        statusLabel = new JLabel("Загрузка товаров...");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10)); // Отступы вокруг текста
        add(statusLabel, BorderLayout.SOUTH); // Размещение в нижней части окна

        // Создание панели для отображения товаров
        productsPanel = new JPanel();
        productsPanel.setLayout(new BoxLayout(productsPanel, BoxLayout.Y_AXIS)); // Вертикальное расположение
        productsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); // Отступы вокруг панели

        // Создание прокручиваемой панели для списка товаров
        JScrollPane scrollPane = new JScrollPane(productsPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS); // Всегда показывать вертикальную полосу прокрутки
        add(scrollPane, BorderLayout.CENTER); // Размещение в центральной части окна
    }

    /**
     * Загрузка товаров из API в фоновом режиме
     * Использует SwingWorker для избежания блокировки UI
     */
    private void loadProducts() {
        statusLabel.setText("Загрузка товаров из API...");

        // Создание фоновой задачи для загрузки товаров
        SwingWorker<List<Product>, Void> worker = new SwingWorker<List<Product>, Void>() {
            @Override
            protected List<Product> doInBackground() throws Exception {
                // Выполнение в фоновом потоке - загрузка данных из API
                return apiService.fetchProducts();
            }

            @Override
            protected void done() {
                // Выполнение в EDT (Event Dispatch Thread) после завершения загрузки
                try {
                    currentProducts = get(); // Получение результата фоновой задачи
                    displayProducts(currentProducts); // Отображение загруженных товаров
                    statusLabel.setText("Загружено товаров: " + currentProducts.size()); // Обновление статуса
                } catch (Exception e) {
                    // Обработка ошибок загрузки
                    statusLabel.setText("Ошибка загрузки товаров: " + e.getMessage());
                    JOptionPane.showMessageDialog(MainFrame.this,
                            "Ошибка загрузки товаров: " + e.getMessage(),
                            "Ошибка",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };

        worker.execute(); // Запуск фоновой задачи
    }

    /**
     * Отображение списка товаров на панели
     * @param products список товаров для отображения
     */
    private void displayProducts(List<Product> products) {
        productsPanel.removeAll(); // Очистка панели перед добавлением новых товаров

        if (products.isEmpty()) {
            // Отображение сообщения при отсутствии товаров
            JLabel emptyLabel = new JLabel("Товары не найдены", JLabel.CENTER);
            emptyLabel.setFont(new Font("Arial", Font.ITALIC, 16));
            productsPanel.add(emptyLabel);
        } else {
            // Создание и добавление панелей для каждого товара
            for (Product product : products) {
                ProductPanel productPanel = new ProductPanel(product, favoriteDAO);
                productsPanel.add(productPanel);
                productsPanel.add(Box.createRigidArea(new Dimension(0, 10))); // Добавление отступа между товарами
            }
        }

        // Обновление отображения панели
        productsPanel.revalidate();
        productsPanel.repaint();
    }

    /**
     * Показ диалогового окна с избранными товарами
     */
    private void showFavorites() {
        FavoriteProductsDialog dialog = new FavoriteProductsDialog(this, favoriteDAO);
        dialog.setVisible(true);
    }

    /**
     * Показ диалога поиска товаров
     * Осуществляет поиск по названию, описанию и категории
     */
    private void showSearchDialog() {
        // Запрос ключевого слова у пользователя
        String keyword = JOptionPane.showInputDialog(this,
                "Введите ключевое слово для поиска:",
                "Поиск товаров",
                JOptionPane.QUESTION_MESSAGE);

        // Проверка введенных данных
        if (keyword != null && !keyword.trim().isEmpty()) {
            List<Product> results = new java.util.ArrayList<>();

            // Поиск товаров по ключевому слову
            for (Product product : currentProducts) {
                if (product.getTitle().toLowerCase().contains(keyword.toLowerCase()) ||
                        product.getDescription().toLowerCase().contains(keyword.toLowerCase()) ||
                        product.getCategory().toLowerCase().contains(keyword.toLowerCase())) {
                    results.add(product);
                }
            }

            // Отображение результатов поиска
            displayProducts(results);
            statusLabel.setText("Найдено товаров: " + results.size());
        }
    }

    /**
     * Показ диалога фильтрации товаров по категории
     * Загружает товары указанной категории из API
     */
    private void showFilterDialog() {
        // Запрос категории у пользователя
        String category = JOptionPane.showInputDialog(this,
                "Введите категорию для фильтрации:",
                "Фильтр по категории",
                JOptionPane.QUESTION_MESSAGE);

        if (category != null && !category.trim().isEmpty()) {
            statusLabel.setText("Загрузка товаров категории: " + category);

            // Фоновая задача для загрузки отфильтрованных товаров
            SwingWorker<List<Product>, Void> worker = new SwingWorker<List<Product>, Void>() {
                @Override
                protected List<Product> doInBackground() throws Exception {
                    return apiService.fetchProductsByCategory(category);
                }

                @Override
                protected void done() {
                    try {
                        List<Product> filteredProducts = get();
                        displayProducts(filteredProducts);
                        statusLabel.setText("Найдено товаров в категории '" + category + "': " + filteredProducts.size());
                    } catch (Exception e) {
                        statusLabel.setText("Ошибка фильтрации: " + e.getMessage());
                    }
                }
            };

            worker.execute();
        }
    }
}