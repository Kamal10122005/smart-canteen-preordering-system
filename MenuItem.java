package com.canteen.model;

/**
 * MenuItem Model - Maps to menu_items table
 */
public class MenuItem {
    private int id;
    private int categoryId;
    private String categoryName;
    private String name;
    private String description;
    private double price;
    private String imageUrl;
    private boolean available;
    private int prepTimeMins;
    private int calories;
    private boolean isVeg;

    public MenuItem() {}

    public MenuItem(int id, String name, String description, double price,
                    boolean available, int prepTimeMins, int calories, boolean isVeg) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.available = available;
        this.prepTimeMins = prepTimeMins;
        this.calories = calories;
        this.isVeg = isVeg;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    public int getPrepTimeMins() { return prepTimeMins; }
    public void setPrepTimeMins(int prepTimeMins) { this.prepTimeMins = prepTimeMins; }

    public int getCalories() { return calories; }
    public void setCalories(int calories) { this.calories = calories; }

    public boolean isVeg() { return isVeg; }
    public void setVeg(boolean veg) { isVeg = veg; }

    public String toJson() {
        return String.format(
            "{\"id\":%d,\"categoryId\":%d,\"categoryName\":\"%s\",\"name\":\"%s\"," +
            "\"description\":\"%s\",\"price\":%.2f,\"available\":%b," +
            "\"prepTimeMins\":%d,\"calories\":%d,\"isVeg\":%b}",
            id, categoryId, categoryName, name, description, price,
            available, prepTimeMins, calories, isVeg
        );
    }
}
