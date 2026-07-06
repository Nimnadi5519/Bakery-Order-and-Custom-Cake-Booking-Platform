package com.example.bakeryproject.product;

public class Cake {
    private String cakeId;
    private String cakeName;
    private String category;
    private double price;
    private int quantity;
    private String imagePath;

    public Cake() {
    }

    public Cake(String cakeId, String cakeName, String category, double price, int quantity) {
        this(cakeId, cakeName, category, price, quantity, "");
    }

    public Cake(String cakeId, String cakeName, String category, double price, int quantity, String imagePath) {
        this.cakeId = cakeId;
        this.cakeName = cakeName;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
        this.imagePath = imagePath == null ? "" : imagePath;
    }

    public double calculatePrice() {
        return price;
    }

    public String toFileString() {
        return cakeId + "," + cakeName + "," + category + "," + price + "," + quantity + "," + (imagePath == null ? "" : imagePath);
    }

    public static Cake fromFileString(String line) {
        String[] data = line.split(",", -1);
        return new Cake(
                data.length > 0 ? data[0] : "",
                data.length > 1 ? data[1] : "",
                data.length > 2 ? data[2] : "",
                data.length > 3 && !data[3].isEmpty() ? Double.parseDouble(data[3]) : 0.0,
                data.length > 4 && !data[4].isEmpty() ? Integer.parseInt(data[4]) : 0,
                data.length > 5 ? data[5] : ""
        );
    }

    public String getCakeId() { return cakeId; }
    public void setCakeId(String cakeId) { this.cakeId = cakeId; }
    public String getCakeName() { return cakeName; }
    public void setCakeName(String cakeName) { this.cakeName = cakeName; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
}
