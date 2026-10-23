package com.gik.settingsstorage.desktop.view.dialog;

import com.gik.settingsstorage.desktop.api.dto.UpdateUserRequest;
import com.gik.settingsstorage.desktop.api.dto.UserDto;
import com.gik.settingsstorage.desktop.session.Session;
import com.gik.settingsstorage.desktop.ui.Errors;
import com.gik.settingsstorage.desktop.ui.Fx;
import com.gik.settingsstorage.desktop.ui.Theme;
import com.gik.settingsstorage.desktop.ui.Toasts;
import javafx.beans.binding.Bindings;
import javafx.event.ActionEvent;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Window;

public final class ProfileDialog {

    private ProfileDialog() {
    }

    public static void open(Window owner, Session session, Toasts toasts) {
        UserDto user = session.currentUser();
        if (user == null) {
            return;
        }

        var dialog = new Dialog<Void>();
        dialog.initOwner(owner);
        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.setTitle("Profile");
        dialog.setHeaderText(null);

        var pane = dialog.getDialogPane();
        Theme.applyTo(pane);
        pane.getStyleClass().add("app-dialog");

        var login = new Label(user.login());
        login.getStyleClass().add("muted");
        var email = new Label(user.email());
        email.getStyleClass().add("muted");
        var role = new Label(user.role());
        role.getStyleClass().add("muted");

        var firstName = new TextField(user.firstName() == null ? "" : user.firstName());
        firstName.setMaxWidth(Double.MAX_VALUE);
        var lastName = new TextField(user.lastName() == null ? "" : user.lastName());
        lastName.setMaxWidth(Double.MAX_VALUE);

        var error = new Label();
        error.getStyleClass().add("error-text");
        error.setWrapText(true);
        error.setVisible(false);
        error.setManaged(false);

        var content = new VBox(8,
                new Label("Login"), login,
                new Label("Email"), email,
                new Label("Role"), role,
                new Label("First name"), firstName,
                new Label("Last name"), lastName,
                error);
        content.getStyleClass().add("dialog-content");
        pane.setContent(content);

        var saveType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        pane.getButtonTypes().addAll(saveType, ButtonType.CANCEL);

        var save = pane.lookupButton(saveType);
        save.disableProperty().bind(Bindings.createBooleanBinding(
                () -> invalid(firstName.getText()) || invalid(lastName.getText()),
                firstName.textProperty(), lastName.textProperty()));

        save.addEventFilter(ActionEvent.ACTION, event -> {
            event.consume();
            error.setVisible(false);
            error.setManaged(false);
            save.setDisable(true);

            session.api().put("/api/users", new UpdateUserRequest(
                            user.id(), firstName.getText().trim(), lastName.getText().trim()))
                    .thenCompose(ignored -> session.loadCurrentUser())
                    .whenComplete((updated, failure) -> Fx.run(() -> {
                        save.setDisable(false);
                        if (failure != null) {
                            error.setText(Errors.humanize(failure));
                            error.setVisible(true);
                            error.setManaged(true);
                        } else {
                            dialog.close();
                            toasts.success("Profile updated");
                        }
                    }));
        });

        dialog.showAndWait();
    }

    private static boolean invalid(String value) {
        return value == null || value.trim().length() < 2;
    }
}
