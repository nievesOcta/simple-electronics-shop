package com.electronicsshop.model;

public class QuotationItem {
    public int id;
    public int quotationId;
    public Integer componentId; // null para objetos personalizados
    public String itemName;
    public int quantity;
    public double unitPrice;

    public QuotationItem() {}

    public QuotationItem(int quotationId, Integer componentId, String itemName, int quantity, double unitPrice) {
        this.quotationId = quotationId;
        this.componentId = componentId;
        this.itemName = itemName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public double getSubtotal() {
        return quantity * unitPrice;
    }
}
