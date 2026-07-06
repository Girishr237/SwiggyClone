package com.swiggyclone.model;

import java.sql.Timestamp;

public class Order {
    private int id;
    private int userId;
    private int restaurantId;
    private String restaurantName;
    private String customerName;
    private double totalAmount;
    private String status;
    private String deliveryAddress;
    private Timestamp orderDate;

    private int estimatedMinutes = 35;
    private Timestamp readyAt;
    private Timestamp outForDeliveryAt;
    private Timestamp deliveredAt;
    private String deliveryAgent;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getRestaurantId() { return restaurantId; }
    public void setRestaurantId(int restaurantId) { this.restaurantId = restaurantId; }

    public String getRestaurantName() { return restaurantName; }
    public void setRestaurantName(String restaurantName) { this.restaurantName = restaurantName; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }

    public Timestamp getOrderDate() { return orderDate; }
    public void setOrderDate(Timestamp orderDate) { this.orderDate = orderDate; }

    public int getEstimatedMinutes() { return estimatedMinutes; }
    public void setEstimatedMinutes(int estimatedMinutes) { this.estimatedMinutes = estimatedMinutes; }

    public Timestamp getReadyAt() { return readyAt; }
    public void setReadyAt(Timestamp readyAt) { this.readyAt = readyAt; }

    public Timestamp getOutForDeliveryAt() { return outForDeliveryAt; }
    public void setOutForDeliveryAt(Timestamp outForDeliveryAt) { this.outForDeliveryAt = outForDeliveryAt; }

    public Timestamp getDeliveredAt() { return deliveredAt; }
    public void setDeliveredAt(Timestamp deliveredAt) { this.deliveredAt = deliveredAt; }

    public String getDeliveryAgent() { return deliveryAgent; }
    public void setDeliveryAgent(String deliveryAgent) { this.deliveryAgent = deliveryAgent; }
    private String itemsSummary;

    public String getItemsSummary() { return itemsSummary; }
    public void setItemsSummary(String itemsSummary) { this.itemsSummary = itemsSummary; }
}