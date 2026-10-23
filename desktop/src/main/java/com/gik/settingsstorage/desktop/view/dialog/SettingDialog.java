package com.gik.settingsstorage.desktop.view.dialog;

import com.gik.settingsstorage.desktop.ui.Theme;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Window;

import java.util.Optional;

public final class SettingDialog {

    public record Input(String name, String value) {
    }

    private SettingDialog() {
    }

    public static Optional<Input> ask(Window owner, String title, String initialName, String initialValue) {
        var dialog = new Dialog<Input>();
        dialog.initOwner(owner);
        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.setTitle(title);
        dialog.setHeaderText(null);

        var pane = dialog.getDialogPane();
        Theme.applyTo(pane);
        pane.getStyleClass().add("app-dialog");

        var name = new TextField(initialName == null ? "" : initialName);
        name.setPromptText("Setting name");
        name.setMaxWidth(Double.MAX_VALUE);

        var value = new TextField(initialValue == null ? "" : initialValue);
        value.setPromptText("Setting value");
        value.setMaxWidth(Double.MAX_VALUE);

        var hint = new Label("Name and value must contain at least 2 characters.");
        hint.getStyleClass().add("muted");

        var content = new VBox(8,
                new Label("Name"), name,
                new Label("Value"), value,
                hint);
        content.getStyleClass().add("dialog-content");
        pane.setContent(content);

        var saveType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        pane.getButtonTypes().addAll(saveType, ButtonType.CANCEL);

        var save = pane.lookupButton(saveType);
        save.disableProperty().bind(Bindings.createBooleanBinding(
                () -> invalid(name.getText()) || invalid(value.getText()),
                name.textProperty(), value.textProperty()));

        dialog.setResultConverter(button -> button == saveType
                ? new Input(name.getText().trim(), value.getText().trim())
                : null);

        Platform.runLater(() -> {
            name.requestFocus();
            name.selectAll();
        });

        return dialog.showAndWait();
    }

    private static boolean invalid(String value) {
        return value == null || value.trim().length() < 2;
    }
}
