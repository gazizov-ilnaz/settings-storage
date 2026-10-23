package com.gik.settingsstorage.desktop.ui;

import com.gik.settingsstorage.desktop.AppPreferences;
import javafx.scene.Scene;
import javafx.scene.control.DialogPane;

import java.util.Objects;

public final class Theme {

    private static final String APP_CSS = "/app.css";
    private static final String DARK_CSS = "/dark.css";

    private Theme() {
    }

    public static void install(Scene scene) {
        String appCss = resource(APP_CSS);
        if (!scene.getStylesheets().contains(appCss)) {
            scene.getStylesheets().add(appCss);
        }
        apply(scene, isDarkPreferred());
    }

    public static boolean toggle(Scene scene) {
        boolean dark = !isDark(scene);
        apply(scene, dark);
        AppPreferences.get().putBoolean("ui.dark", dark);
        return dark;
    }

    public static boolean isDark(Scene scene) {
        return scene != null && scene.getStylesheets().contains(resource(DARK_CSS));
    }

    public static void applyTo(DialogPane pane) {
        String appCss = resource(APP_CSS);
        if (!pane.getStylesheets().contains(appCss)) {
            pane.getStylesheets().add(appCss);
        }
        if (isDarkPreferred()) {
            String darkCss = resource(DARK_CSS);
            if (!pane.getStylesheets().contains(darkCss)) {
                pane.getStylesheets().add(darkCss);
            }
        }
    }

    private static boolean isDarkPreferred() {
        return AppPreferences.get().getBoolean("ui.dark", false);
    }

    private static void apply(Scene scene, boolean dark) {
        String darkCss = resource(DARK_CSS);
        scene.getStylesheets().remove(darkCss);
        if (dark) {
            scene.getStylesheets().add(darkCss);
        }
    }

    private static String resource(String path) {
        return Objects.requireNonNull(Theme.class.getResource(path), path + " is missing")
                .toExternalForm();
    }
}
