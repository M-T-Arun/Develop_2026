package com.example;

public class OrderEvent {

    private String orderId;
    private String product;
    private int quantity;
    private String customerName;
    private String status;

    public OrderEvent() {
    }

    public OrderEvent(String orderId, String product,
                      int quantity, String customerName,
                      String status) {
        this.orderId = orderId;
        this.product = product;
        this.quantity = quantity;
        this.customerName = customerName;
        this.status = status;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getStatus() {
        return status;
    }
}
