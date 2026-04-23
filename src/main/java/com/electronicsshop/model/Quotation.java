package com.electronicsshop.model;

public class Quotation {
    public int id;
    public String customerName;
    public String description;
    public String status; // "DRAFT" or "FINALIZED"
    public String createdDate;

    public Quotation() {}

    public Quotation(int id, String customerName, String description, String status, String createdDate) {
        this.id = id;
        this.customerName = customerName;
        this.description = description;
        this.status = status;
        this.createdDate = createdDate;
    }
}
