package com.milkplant.service;

import com.google.gson.reflect.TypeToken;
import com.milkplant.model.Supplier;
import com.milkplant.util.HttpClient;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;

public class SupplierService {

    private static final String TABLE = "suppliers";

    public List<Supplier> getAll() throws IOException {
        String json = HttpClient.get(TABLE, "order=id.asc");
        Type type = new TypeToken<List<Supplier>>() {
        }.getType();
        return HttpClient.GSON.fromJson(json, type);
    }

    public void create(Supplier s) throws IOException {
        HttpClient.post(TABLE, HttpClient.GSON.toJson(s));
    }

    public void update(Supplier s) throws IOException {
        HttpClient.patch(TABLE, "id=eq." + s.getId(), HttpClient.GSON.toJson(s));
    }

    public void delete(int id) throws IOException {
        HttpClient.delete(TABLE, "id=eq." + id);
    }
}
