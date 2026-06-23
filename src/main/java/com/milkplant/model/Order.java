package com.milkplant.model;

import com.google.gson.annotations.SerializedName;

public class Order {
    private Integer id;
    @SerializedName("client_name")
    private String clientName;
    @SerializedName("order_date")
    private String orderDate;
    private String status;
    @SerializedName("total_amount")
    private Double totalAmount;

    public Integer getId() {
        return id;
    }

    public String getClientName() {
        return clientName;
    }

    public String getOrderDate() {
        return orderDate;
    }

    public String getStatus() {
        return status;
    }

    public Double getTotalAmount() {
        return totalAmount;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setClientName(String n) {
        this.clientName = n;
    }

    public void setOrderDate(String d) {
        this.orderDate = d;
    }

    public void setStatus(String s) {
        this.status = s;
    }

    public void setTotalAmount(Double t) {
        this.totalAmount = t;
    }
}
