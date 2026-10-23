package com.gik.settingsstorage.desktop.ui;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Window;

public final class Dialogs {

    private Dialogs() {
    }

    public static boolean confirm(Window owner, String title, String message) {
        var alert = new Alert(Alert.AlertType.CONFIRMATION, message,
                ButtonType.CANCEL, ButtonType.OK);
        alert.initOwner(owner);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.getDialogPane().setMinWidth(420);

        Theme.applyTo(alert.getDialogPane());

        return alert.showAndWait()
                .filter(button -> button == ButtonType.OK)
                .isPresent();
    }
}
