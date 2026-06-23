package com.milkplant.controller;

import com.milkplant.service.AuthService;
import com.milkplant.util.AlertHelper;
import com.milkplant.util.NavigationHelper;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML
    private TextField emailField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Button loginBtn;

    private final AuthService authService = new AuthService();

    @FXML
    private void onLogin() {
        String email = emailField.getText().trim();
        String password = passwordField.getText().trim();

        if (email.isEmpty() || password.isEmpty()) {
            AlertHelper.error("Ошибка", "Введите email и пароль.");
            return;
        }

        loginBtn.setDisable(true);
        loginBtn.setText("Вход...");
        new Thread(() -> {
            try {
                authService.login(email, password);
                Platform.runLater(() -> {
                    loginBtn.setDisable(false);
                    loginBtn.setText("Войти");
                    NavigationHelper.navigate("Main.fxml", "Главная");
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    loginBtn.setDisable(false);
                    loginBtn.setText("Войти");
                    AlertHelper.error("Ошибка входа", e.getMessage());
                });
            }
        }).start();
    }

    @FXML
    private void onRegister() {
        NavigationHelper.navigate("Register.fxml", "Регистрация");
    }
}
