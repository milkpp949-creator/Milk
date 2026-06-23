package com.milkplant.service;

import com.google.gson.reflect.TypeToken;
import com.milkplant.model.Order;
import com.milkplant.util.HttpClient;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;

public class OrderService {

    private static final String TABLE = "orders";

    public List<Order> getAll() throws IOException {
        String json = HttpClient.get(TABLE, "order=id.desc");
        Type type = new TypeToken<List<Order>>() {
        }.getType();
        return HttpClient.GSON.fromJson(json, type);
    }

    public void create(Order o) throws IOException {
        HttpClient.post(TABLE, HttpClient.GSON.toJson(o));
    }

    public void updateStatus(int id, String status) throws IOException {
        HttpClient.patch(TABLE, "id=eq." + id,
                "{\"status\":\"" + status + "\"}");
    }

    public void delete(int id) throws IOException {
        HttpClient.delete(TABLE, "id=eq." + id);
    }
}
