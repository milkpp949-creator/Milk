package com.milkplant;

import com.milkplant.util.NavigationHelper;
import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        NavigationHelper.setStage(primaryStage);
        NavigationHelper.initScene("Login.fxml", "Вход");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
