package com.example.bakeryproject.product;

public class Sweet {
    private String sweetId;
    private String sweetName;
    private String category;
    private double price;
    private int quantity;
    private String imagePath;

    public Sweet() {
    }

    public Sweet(String sweetId, String sweetName, String category, double price, int quantity) {
        this(sweetId, sweetName, category, price, quantity, "");
    }

    public Sweet(String sweetId, String sweetName, String category, double price, int quantity, String imagePath) {
        this.sweetId = sweetId;
        this.sweetName = sweetName;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
        this.imagePath = imagePath == null ? "" : imagePath;
    }

    public String toFileString() {
        return sweetId + "," + sweetName + "," + category + "," + price + "," + quantity + "," + (imagePath == null ? "" : imagePath);
    }

    public static Sweet fromFileString(String line) {
        String[] data = line.split(",", -1);
        return new Sweet(
                data.length > 0 ? data[0] : "",
                data.length > 1 ? data[1] : "",
                data.length > 2 ? data[2] : "",
                data.length > 3 && !data[3].isEmpty() ? Double.parseDouble(data[3]) : 0.0,
                data.length > 4 && !data[4].isEmpty() ? Integer.parseInt(data[4]) : 0,
                data.length > 5 ? data[5] : ""
        );
    }

    public String getSweetId() { return sweetId; }
    public void setSweetId(String sweetId) { this.sweetId = sweetId; }
    public String getSweetName() { return sweetName; }
    public void setSweetName(String sweetName) { this.sweetName = sweetName; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
}
