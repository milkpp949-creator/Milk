package com.milkplant.controller;

import com.milkplant.service.AuthService;
import com.milkplant.util.AlertHelper;
import com.milkplant.util.NavigationHelper;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class RegisterController {

    @FXML
    private TextField emailField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private PasswordField confirmField;
    @FXML
    private Button registerBtn;

    private final AuthService authService = new AuthService();

    @FXML
    private void onRegister() {
        String email = emailField.getText().trim();
        String password = passwordField.getText().trim();
        String confirm = confirmField.getText().trim();

        if (email.isEmpty() || password.isEmpty()) {
            AlertHelper.error("Ошибка", "Заполните все поля.");
            return;
        }
        if (!password.equals(confirm)) {
            AlertHelper.error("Ошибка", "Пароли не совпадают.");
            return;
        }
        if (password.length() < 6) {
            AlertHelper.error("Ошибка", "Пароль должен содержать минимум 6 символов.");
            return;
        }

        registerBtn.setDisable(true);
        new Thread(() -> {
            try {
                authService.register(email, password);
                Platform.runLater(() -> {
                    registerBtn.setDisable(false);
                    AlertHelper.info("Готово", "Аккаунт создан! Войдите в систему.");
                    NavigationHelper.navigate("Login.fxml", "Вход");
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    registerBtn.setDisable(false);
                    AlertHelper.error("Ошибка регистрации", e.getMessage());
                });
            }
        }).start();
    }

    @FXML
    private void onBack() {
        NavigationHelper.navigate("Login.fxml", "Вход");
    }
}
