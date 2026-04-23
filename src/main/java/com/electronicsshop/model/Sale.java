package com.electronicsshop.model;

public class Sale {
    public int id;
    public String customerName;
    public String saleDate;
    public double totalAmount;
    public String notes;

    public Sale() {}

    public Sale(String customerName, String saleDate, double totalAmount, String notes) {
        this.customerName = customerName;
        this.saleDate = saleDate;
        this.totalAmount = totalAmount;
        this.notes = notes;
    }
}
