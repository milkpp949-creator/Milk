package com.milkplant.service;

import com.google.gson.JsonObject;
import com.milkplant.util.HttpClient;

import java.io.IOException;
import java.util.Map;

public class AuthService {

    private static final Map<String, String> ERROR_MESSAGES = Map.of(
            "user_already_exists", "Пользователь с таким email уже зарегистрирован.",
            "invalid_credentials", "Неверный email или пароль.",
            "email_not_confirmed", "Email не подтверждён. Проверьте почту.",
            "weak_password", "Слишком простой пароль. Минимум 6 символов.",
            "invalid_email", "Некорректный формат email.",
            "over_email_send_rate_limit", "Слишком много попыток. Подождите немного.",
            "signup_disabled", "Регистрация временно отключена."
    );

    public void login(String email, String password) throws IOException {
        String body = "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";
        String response;
        try {
            response = HttpClient.authPost("token?grant_type=password", body);
        } catch (IOException e) {
            throw new IOException(resolveNetworkError(e.getMessage()));
        }
        JsonObject obj = HttpClient.GSON.fromJson(response, JsonObject.class);
        if (obj.has("access_token")) {
            HttpClient.setAccessToken(obj.get("access_token").getAsString());
            return;
        }
        throw new IOException(resolveMessage(obj));
    }

    private String resolveNetworkError(String raw) {
        if (raw == null) return "Ошибка соединения.";
        if (raw.contains("Failed to connect")
                || raw.contains("Unable to resolve host")
                || raw.contains("No address associated")
                || raw.contains("неизвестен")) {
            return "Нет подключения к серверу. Проверьте интернет-соединение.";
        }
        if (raw.contains("timeout") || raw.contains("SocketTimeoutException")) {
            return "Сервер не отвечает. Попробуйте позже.";
        }
        return "Ошибка соединения: " + raw;
    }

    public void register(String email, String password) throws IOException {
        String body = "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";
        String response = HttpClient.authPost("signup", body);
        JsonObject obj = HttpClient.GSON.fromJson(response, JsonObject.class);
        if (obj.has("id")) return;
        throw new IOException(resolveMessage(obj));
    }

    public void logout() {
        HttpClient.clearToken();
    }

    private String resolveMessage(JsonObject obj) {
        String code = obj.has("error_code") ? obj.get("error_code").getAsString() : "";
        String msg = obj.has("msg") ? obj.get("msg").getAsString()
                : obj.has("message") ? obj.get("message").getAsString()
                : "Неизвестная ошибка.";
        return ERROR_MESSAGES.getOrDefault(code, msg);
    }
}
