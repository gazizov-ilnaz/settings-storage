package com.gik.settingsstorage.desktop;

import com.gik.settingsstorage.desktop.session.Session;
import com.gik.settingsstorage.desktop.ui.Theme;
import com.gik.settingsstorage.desktop.view.AppShell;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Entry point of the desktop client.
 */
public final class DesktopApp extends Application {

    @Override
    public void start(Stage stage) {
        var preferences = AppPreferences.get();

        String baseUrl = System.getProperty("api.url",
                preferences.get("api.url", "http://localhost:8080"));

        Session session;
        try {
            session = new Session(baseUrl);
        } catch (IllegalArgumentException e) {
            session = new Session("http://localhost:8080");
        }

        var shell = new AppShell(session);

        double width = preferences.getDouble("window.width", 1180);
        double height = preferences.getDouble("window.height", 780);

        var scene = new Scene(shell, width, height);
        Theme.install(scene);

        stage.setTitle("Settings Storage");
        stage.setMinWidth(980);
        stage.setMinHeight(660);
        stage.setScene(scene);

        stage.setOnCloseRequest(event -> {
            preferences.putDouble("window.width", stage.getWidth());
            preferences.putDouble("window.height", stage.getHeight());
        });

        stage.show();
        stage.centerOnScreen();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
