package com.example.model;

public class Product {
    private int id;
    private String title;
    private String description;
    private double price;
    private String category;
    private String image;
    private double rating;

    public Product() {}

    public Product(int id, String title, String description, double price,
                   String category, String image, double rating) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.price = price;
        this.category = category;
        this.image = image;
        this.rating = rating;
    }

    // Геттеры и сеттеры
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    @Override
    public String toString() {
        return String.format("ID: %d | %s | $%.2f | ★%.1f | %s",
                id, title, price, rating, category);
    }

    public String toDetailedString() {
        return String.format(
                "<html><b>%s</b><br>" +
                        "ID: %d<br>" +
                        "Описание: %s<br>" +
                        "Цена: $%.2f<br>" +
                        "Категория: %s<br>" +
                        "Рейтинг: ★%.1f<br>" +
                        "Изображение: %s</html>",
                title, id, description, price, category, rating, image
        );
    }
}