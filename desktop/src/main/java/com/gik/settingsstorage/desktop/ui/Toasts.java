package com.gik.settingsstorage.desktop.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import javafx.animation.PauseTransition;

/**
 * Lightweight in-app notifications shown in the top-right corner.
 */
public final class Toasts extends StackPane {

    private static final int MAX_VISIBLE = 4;

    private final VBox stack = new VBox(8);

    public Toasts() {
        setPickOnBounds(false);
        stack.setPickOnBounds(false);
        stack.setMaxWidth(420);
        stack.setMaxHeight(Region.USE_PREF_SIZE);
        stack.setAlignment(Pos.TOP_RIGHT);

        StackPane.setAlignment(stack, Pos.TOP_RIGHT);
        StackPane.setMargin(stack, new Insets(14));

        getChildren().add(stack);
    }

    public void error(String message) {
        show(message, "error", 9);
    }

    public void success(String message) {
        show(message, "success", 4);
    }

    public void info(String message) {
        show(message, "info", 4);
    }

    public void clear() {
        Fx.run(() -> stack.getChildren().clear());
    }

    private void show(String message, String kind, int seconds) {
        Fx.run(() -> {
            var text = new Label(message);
            text.setWrapText(true);
            text.setMaxWidth(360);
            text.getStyleClass().add("toast-text");

            var close = new Button("×");
            close.getStyleClass().add("toast-close");

            var box = new HBox(8, text, close);
            box.setAlignment(Pos.CENTER_LEFT);
            box.setMaxWidth(420);
            box.setPrefWidth(380);
            box.getStyleClass().addAll("toast", "toast-" + kind);
            HBox.setHgrow(text, Priority.ALWAYS);

            close.setOnAction(event -> stack.getChildren().remove(box));

            stack.getChildren().add(box);
            while (stack.getChildren().size() > MAX_VISIBLE) {
                stack.getChildren().remove(0);
            }

            var pause = new PauseTransition(Duration.seconds(seconds));
            pause.setOnFinished(event -> stack.getChildren().remove(box));
            pause.play();
        });
    }
}
