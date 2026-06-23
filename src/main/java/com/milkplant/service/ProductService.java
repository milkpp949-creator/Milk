package com.milkplant.service;

import com.google.gson.reflect.TypeToken;
import com.milkplant.model.Product;
import com.milkplant.util.HttpClient;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;

public class ProductService {

    private static final String TABLE = "products";

    public List<Product> getAll() throws IOException {
        String json = HttpClient.get(TABLE, "order=id.asc");
        Type type = new TypeToken<List<Product>>() {
        }.getType();
        return HttpClient.GSON.fromJson(json, type);
    }

    public List<Product> search(String query) throws IOException {
        String json = HttpClient.get(TABLE,
                "name=ilike.*" + query + "*&order=id.asc");
        Type type = new TypeToken<List<Product>>() {
        }.getType();
        return HttpClient.GSON.fromJson(json, type);
    }

    public void create(Product p) throws IOException {
        String body = HttpClient.GSON.toJson(p);
        HttpClient.post(TABLE, body);
    }

    public void update(Product p) throws IOException {
        String body = HttpClient.GSON.toJson(p);
        HttpClient.patch(TABLE, "id=eq." + p.getId(), body);
    }

    public void delete(int id) throws IOException {
        HttpClient.delete(TABLE, "id=eq." + id);
    }
}
