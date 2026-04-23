package com.electronicsshop.model;

public class Component {
    public int id;
    public String name;
    public String category;
    public String description;
    public double price;
    public int stockQuantity;

    public Component() {}

    public Component(int id, String name, String category, String description, double price, int stockQuantity) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.description = description;
        this.price = price;
        this.stockQuantity = stockQuantity;
    }

    @Override
    public String toString() {
        return name + " (" + category + ")";
    }
}
