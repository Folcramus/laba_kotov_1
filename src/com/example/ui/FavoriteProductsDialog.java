package com.example.ui;

import com.example.model.Product;
import com.example.dao.FavoriteProductDAO;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Диалоговое окно для отображения избранных товаров
 * Наследуется от JDialog для создания модального окна
 */
public class FavoriteProductsDialog extends JDialog {
    // DAO для работы с избранными товарами (добавление/удаление/получение)
    private FavoriteProductDAO favoriteDAO;
    // Панель для отображения списка избранных товаров
    private JPanel productsPanel;

    /**
     * Конструктор диалогового окна избранных товаров
     * @param parent родительское окно, к которому привязан диалог
     * @param favoriteDAO объект для работы с базой данных избранных товаров
     */
    public FavoriteProductsDialog(Frame parent, FavoriteProductDAO favoriteDAO) {
        // Вызов конструктора родительского класса JDialog
        // true - делает окно модальным (блокирует родительское окно пока открыто)
        super(parent, "Избранные товары", true);
        this.favoriteDAO = favoriteDAO;
        initComponents();    // Инициализация компонентов интерфейса
        loadFavorites();     // Загрузка списка избранных товаров при создании
    }

    /**
     * Инициализация всех компонентов пользовательского интерфейса
     * Создает и размещает все элементы на диалоговом окне
     */
    private void initComponents() {
        // Установка менеджера компоновки BorderLayout для основного расположения
        setLayout(new BorderLayout());
        // Установка размеров диалогового окна
        setSize(600, 500);
        // Центрирование окна относительно родительского
        setLocationRelativeTo(getParent());

        // Создание и настройка заголовка окна
        JLabel titleLabel = new JLabel("Избранные товары", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18)); // Жирный шрифт крупного размера
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); // Отступы вокруг текста
        add(titleLabel, BorderLayout.NORTH); // Размещение в верхней части окна

        // Создание панели для отображения списка товаров
        productsPanel = new JPanel();
        // Вертикальное расположение элементов с помощью BoxLayout
        productsPanel.setLayout(new BoxLayout(productsPanel, BoxLayout.Y_AXIS));
        // Добавление отступов вокруг панели товаров
        productsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Создание прокручиваемой панели для списка товаров
        JScrollPane scrollPane = new JScrollPane(productsPanel);
        // Всегда показывать вертикальную полосу прокрутки
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        // Размещение прокручиваемой панели в центре окна
        add(scrollPane, BorderLayout.CENTER);

        // Создание кнопки закрытия диалога
        JButton closeButton = new JButton("Закрыть");
        // Обработчик события нажатия на кнопку - закрытие окна
        closeButton.addActionListener(e -> dispose());

        // Панель для размещения кнопки закрытия
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(closeButton);
        // Размещение панели с кнопкой в нижней части окна
        add(buttonPanel, BorderLayout.SOUTH);
    }

    /**
     * Загрузка и отображение списка избранных товаров
     * Получает товары из DAO и создает для каждого панель отображения
     */
    private void loadFavorites() {
        // Очистка панели перед добавлением новых элементов
        productsPanel.removeAll();

        // Получение списка всех избранных товаров из базы данных
        List<Product> favorites = favoriteDAO.getAllFavorites();

        // Проверка наличия избранных товаров
        if (favorites.isEmpty()) {
            // Создание сообщения о пустом списке избранного
            JLabel emptyLabel = new JLabel("В избранном пока нет товаров", JLabel.CENTER);
            emptyLabel.setFont(new Font("Arial", Font.ITALIC, 14)); // Курсивный шрифт
            productsPanel.add(emptyLabel);
        } else {
            // Создание панели для каждого избранного товара
            for (Product product : favorites) {
                // Создание панели товара с передачей DAO для управления избранным
                ProductPanel productPanel = new ProductPanel(product, favoriteDAO);
                productsPanel.add(productPanel);
                // Добавление вертикального отступа между товарами для лучшей читаемости
                productsPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            }
        }

        // Обновление отображения панели после добавления/удаления компонентов
        productsPanel.revalidate(); // Перерасчет компоновки
        productsPanel.repaint();    // Перерисовка компонентов
    }
}