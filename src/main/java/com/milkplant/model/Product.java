package com.milkplant.model;

import com.google.gson.annotations.SerializedName;

public class Product {
    private Integer id;
    private String name;
    private String category;
    @SerializedName("unit_price")
    private Double unitPrice;
    @SerializedName("stock_qty")
    private Integer stockQty;
    private String unit;

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public Double getUnitPrice() {
        return unitPrice;
    }

    public Integer getStockQty() {
        return stockQty;
    }

    public String getUnit() {
        return unit;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setUnitPrice(Double unitPrice) {
        this.unitPrice = unitPrice;
    }

    public void setStockQty(Integer stockQty) {
        this.stockQty = stockQty;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    @Override
    public String toString() {
        return name;
    }
}
