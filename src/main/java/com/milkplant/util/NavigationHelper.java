package com.milkplant.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class NavigationHelper {

    private static Stage primaryStage;
    private static Scene mainScene;

    private static final double WINDOW_WIDTH = 1100;
    private static final double WINDOW_HEIGHT = 720;

    public static void setStage(Stage stage) {
        primaryStage = stage;
    }

    public static void initScene(String firstFxml, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    NavigationHelper.class.getResource("/com/milkplant/fxml/" + firstFxml));
            Parent root = loader.load();
            mainScene = new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT);
            primaryStage.setScene(mainScene);
            primaryStage.setMinWidth(WINDOW_WIDTH);
            primaryStage.setMinHeight(WINDOW_HEIGHT);
            primaryStage.setTitle("ООО «Молочный комбинат энгельсский» — " + title);
        } catch (IOException e) {
            throw new RuntimeException("Не удалось загрузить стартовый экран: " + firstFxml, e);
        }
    }

    public static void navigate(String fxmlName, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    NavigationHelper.class.getResource("/com/milkplant/fxml/" + fxmlName));
            Parent root = loader.load();
            mainScene.setRoot(root);
            primaryStage.setTitle("ООО «Молочный комбинат энгельсский» — " + title);
        } catch (IOException e) {
            AlertHelper.error("Ошибка навигации", "Не удалось загрузить: " + fxmlName);
            e.printStackTrace();
        }
    }

    public static void logout() {
        HttpClient.clearToken();
        navigate("Login.fxml", "Вход");
    }
}
