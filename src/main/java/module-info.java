module com.milkplant {
    requires javafx.controls;
    requires javafx.fxml;
    requires okhttp3;
    requires com.google.gson;
    requires java.net.http;
    requires java.base;

    opens com.milkplant.controller to javafx.fxml;
    opens com.milkplant.model to com.google.gson;
    opens com.milkplant to javafx.fxml, javafx.graphics;

    exports com.milkplant;
    exports com.milkplant.controller;
    exports com.milkplant.model;
    exports com.milkplant.service;
    exports com.milkplant.util;
}
