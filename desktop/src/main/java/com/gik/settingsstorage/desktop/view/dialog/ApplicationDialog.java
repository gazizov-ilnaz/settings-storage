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

public final class ApplicationDialog {

    private ApplicationDialog() {
    }

    public static Optional<String> ask(Window owner, String title, String initialName) {
        var dialog = new Dialog<String>();
        dialog.initOwner(owner);
        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.setTitle(title);
        dialog.setHeaderText(null);

        var pane = dialog.getDialogPane();
        Theme.applyTo(pane);
        pane.getStyleClass().add("app-dialog");

        var name = new TextField(initialName == null ? "" : initialName);
        name.setPromptText("Application name");
        name.setMaxWidth(Double.MAX_VALUE);

        var hint = new Label("At least 2 characters.");
        hint.getStyleClass().add("muted");

        var content = new VBox(8, new Label("Name"), name, hint);
        content.getStyleClass().add("dialog-content");
        pane.setContent(content);

        var saveType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        pane.getButtonTypes().addAll(saveType, ButtonType.CANCEL);

        var save = pane.lookupButton(saveType);
        save.disableProperty().bind(Bindings.createBooleanBinding(
                () -> name.getText() == null || name.getText().trim().length() < 2,
                name.textProperty()));

        dialog.setResultConverter(button -> button == saveType ? name.getText().trim() : null);

        Platform.runLater(() -> {
            name.requestFocus();
            name.selectAll();
        });

        return dialog.showAndWait();
    }
}
