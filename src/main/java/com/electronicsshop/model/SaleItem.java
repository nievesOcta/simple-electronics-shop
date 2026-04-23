package com.electronicsshop.model;

public class SaleItem {
    public int id;
    public int saleId;
    public Integer componentId; // null para objetos personalizados
    public String itemName;
    public int quantity;
    public double unitPrice;

    public SaleItem() {}

    public SaleItem(int saleId, Integer componentId, String itemName, int quantity, double unitPrice) {
        this.saleId = saleId;
        this.componentId = componentId;
        this.itemName = itemName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public double getSubtotal() {
        return quantity * unitPrice;
    }
}
