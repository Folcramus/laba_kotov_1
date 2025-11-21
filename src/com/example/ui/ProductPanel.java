package com.example.ui;

import com.example.model.Product;
import com.example.dao.FavoriteProductDAO;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URL;

/**
 * Панель для отображения информации о товаре
 * Содержит основную информацию о товаре и кнопки для взаимодействия
 */
public class ProductPanel extends JPanel {
    // Модель товара для отображения
    private Product product;
    // DAO для работы с избранными товарами
    private FavoriteProductDAO favoriteDAO;
    // Кнопка для добавления/удаления из избранного
    private JButton favoriteButton;
    // Кнопка для просмотра детальной информации
    private JButton detailsButton;

    /**
     * Конструктор панели товара
     * @param product товар для отображения
     * @param favoriteDAO DAO для работы с избранными товарами
     */
    public ProductPanel(Product product, FavoriteProductDAO favoriteDAO) {
        this.product = product;
        this.favoriteDAO = favoriteDAO;
        // Инициализация компонентов UI
        initComponents();
    }

    /**
     * Инициализация компонентов пользовательского интерфейса
     */
    private void initComponents() {
        // Установка менеджера компоновки с отступами
        setLayout(new BorderLayout(10, 10));
        // Создание составной границы: линия + пустые отступы
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        // Установка белого фона
        setBackground(Color.WHITE);

        // Панель для основной информации о товаре
        JPanel infoPanel = new JPanel(new BorderLayout());
        infoPanel.setBackground(Color.WHITE);

        // Заголовок товара с жирным шрифтом
        JLabel titleLabel = new JLabel("<html><b>" + product.getTitle() + "</b></html>");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));

        // Форматирование текста с информацией о товаре
        String infoText = String.format(
                "<html>Цена: <font color='green'>$%.2f</font><br>" +
                        "Рейтинг: ★%.1f<br>" +
                        "Категория: %s</html>",
                product.getPrice(), product.getRating(), product.getCategory()
        );
        JLabel infoLabel = new JLabel(infoText);

        // Добавление компонентов на панель информации
        infoPanel.add(titleLabel, BorderLayout.NORTH);
        infoPanel.add(infoLabel, BorderLayout.CENTER);

        // Панель для кнопок действий
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(Color.WHITE);

        // Инициализация кнопки избранного
        favoriteButton = new JButton();
        // Обновление внешнего вида кнопки в зависимости от статуса
        updateFavoriteButton();
        // Добавление обработчика событий для кнопки избранного
        favoriteButton.addActionListener(new FavoriteButtonListener());

        // Кнопка для просмотра детальной информации
        detailsButton = new JButton("Подробнее");
        detailsButton.addActionListener(new DetailsButtonListener());

        // Добавление кнопок на панель
        buttonPanel.add(favoriteButton);
        buttonPanel.add(detailsButton);

        // Добавление основных компонентов на панель
        add(infoPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // Установка предпочтительного и максимального размеров
        setPreferredSize(new Dimension(400, 220));
        setMaximumSize(new Dimension(600, 320));
    }

    /**
     * Обновление внешнего вида кнопки избранного
     * В зависимости от того, добавлен ли товар в избранное
     */
    private void updateFavoriteButton() {
        // Проверка, находится ли товар в избранном
        boolean isFavorite = favoriteDAO.isFavorite(product.getId());
        if (isFavorite) {
            // Если товар в избранном - показываем кнопку для удаления
            favoriteButton.setText("♥ Удалить");
            favoriteButton.setForeground(Color.RED);
        } else {
            // Если товар не в избранном - показываем кнопку для добавления
            favoriteButton.setText("♡ В избранное");
            favoriteButton.setForeground(Color.BLUE);
        }
    }

    /**
     * Обработчик событий для кнопки избранного
     * Обрабатывает добавление/удаление товара из избранного
     */
    private class FavoriteButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            // Проверка текущего статуса товара
            boolean isFavorite = favoriteDAO.isFavorite(product.getId());

            if (isFavorite) {
                // Если товар в избранном - удаляем его
                if (favoriteDAO.removeFromFavorites(product.getId())) {
                    // Показываем сообщение об успешном удалении
                    JOptionPane.showMessageDialog(ProductPanel.this,
                            "Товар удален из избранного",
                            "Избранное",
                            JOptionPane.INFORMATION_MESSAGE);
                }
            } else {
                // Если товар не в избранном - добавляем его
                if (favoriteDAO.addToFavorites(product)) {
                    // Показываем сообщение об успешном добавлении
                    JOptionPane.showMessageDialog(ProductPanel.this,
                            "Товар добавлен в избранное!",
                            "Избранное",
                            JOptionPane.INFORMATION_MESSAGE);
                }
            }

            // Обновляем внешний вид кнопки после изменения статуса
            updateFavoriteButton();
        }
    }

    /**
     * Обработчик событий для кнопки "Подробнее"
     * Показывает детальную информацию о товаре
     */
    private class DetailsButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            // Создание основной панели с изображением и информацией
            JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
            mainPanel.setBackground(Color.WHITE);
            mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            // Загрузка и отображение изображения товара
            ImageIcon productImage = loadProductImage();
            JLabel imageLabel = new JLabel(productImage);
            imageLabel.setHorizontalAlignment(JLabel.CENTER);
            imageLabel.setBorder(BorderFactory.createTitledBorder("Изображение товара"));

            // Панель для информации
            JLabel htmlLabel = new JLabel("<html><body style='width: 350px; padding: 10px;'>" +
                    product.toDetailedString() + "</body></html>");
            htmlLabel.setFont(new Font("Arial", Font.PLAIN, 12));

            // Размещаем изображение сверху, информацию снизу
            mainPanel.add(imageLabel, BorderLayout.NORTH);
            mainPanel.add(htmlLabel, BorderLayout.CENTER);

            // Создание прокручиваемой панели
            JScrollPane scrollPane = new JScrollPane(mainPanel);
            scrollPane.setPreferredSize(new Dimension(500, 500));
            scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
            scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

            // Показываем диалоговое окно
            JOptionPane.showMessageDialog(ProductPanel.this,
                    scrollPane,
                    "Детали товара: " + product.getTitle(),
                    JOptionPane.INFORMATION_MESSAGE);
        }

        /**
         * Метод для загрузки изображения товара по URL
         */
        private ImageIcon loadProductImage() {
            try {
                String imageUrl = product.getImage();

                if (imageUrl != null && !imageUrl.trim().isEmpty()) {
                    // Загружаем изображение по URL
                    URL url = new URL(imageUrl);
                    ImageIcon originalIcon = new ImageIcon(url);

                    // Масштабируем изображение для оптимального отображения
                    Image originalImage = originalIcon.getImage();
                    Image scaledImage = originalImage.getScaledInstance(300, 300, Image.SCALE_SMOOTH);
                    return new ImageIcon(scaledImage);
                }
            } catch (Exception ex) {
                System.err.println("Ошибка загрузки изображения по URL: " + ex.getMessage());
                ex.printStackTrace();
            }

            // Заглушка если изображение не найдено
            return createPlaceholderImage();
        }

        /**
         * Создание заглушки для отсутствующего изображения
         */
        private ImageIcon createPlaceholderImage() {
            BufferedImage placeholder = new BufferedImage(300, 300, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = placeholder.createGraphics();

            // Настройка сглаживания
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Градиентный фон
            GradientPaint gradient = new GradientPaint(0, 0, new Color(240, 240, 240), 300, 300, new Color(220, 220, 220));
            g2d.setPaint(gradient);
            g2d.fillRect(0, 0, 300, 300);

            // Рамка
            g2d.setColor(Color.LIGHT_GRAY);
            g2d.setStroke(new BasicStroke(2));
            g2d.drawRect(10, 10, 280, 280);

            // Иконка камеры
            g2d.setColor(new Color(100, 100, 100));
            g2d.fillRect(130, 130, 40, 30); // тело камеры
            g2d.fillOval(135, 115, 30, 30); // объектив
            g2d.setColor(Color.WHITE);
            g2d.fillOval(140, 120, 20, 20); // внутренняя часть объектива

            // Текст
            g2d.setColor(Color.DARK_GRAY);
            g2d.setFont(new Font("Arial", Font.BOLD, 16));
            String text = "Изображение не загружено";
            int textWidth = g2d.getFontMetrics().stringWidth(text);
            g2d.drawString(text, 150 - textWidth / 2, 200);

            g2d.setFont(new Font("Arial", Font.PLAIN, 12));
            String urlText = "URL: " + (product.getImage() != null ? product.getImage() : "не указан");
            int urlWidth = g2d.getFontMetrics().stringWidth(urlText);
            g2d.drawString(urlText, 150 - urlWidth / 2, 220);

            g2d.dispose();
            return new ImageIcon(placeholder);
        }
    }
}