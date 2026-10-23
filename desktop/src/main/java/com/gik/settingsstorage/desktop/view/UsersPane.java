package com.gik.settingsstorage.desktop.view;

import com.fasterxml.jackson.core.type.TypeReference;
import com.gik.settingsstorage.desktop.api.dto.UserDto;
import com.gik.settingsstorage.desktop.session.Session;
import com.gik.settingsstorage.desktop.ui.Dialogs;
import com.gik.settingsstorage.desktop.ui.Errors;
import com.gik.settingsstorage.desktop.ui.Fx;
import com.gik.settingsstorage.desktop.ui.Toasts;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.Comparator;
import java.util.List;

/**
 * Administration window: active users and soft-delete action (ADMIN only).
 */
public final class UsersPane extends BorderPane {

    private final Session session;
    private final Toasts toasts;

    private final ObservableList<UserDto> items = FXCollections.observableArrayList();
    private final TableView<UserDto> table = new TableView<>(items);
    private final Button refreshButton = new Button("Refresh");
    private final Button deactivateButton = new Button("Deactivate");
    private final ProgressIndicator progress = new ProgressIndicator();
    private final Label count = new Label();

    private int generation;
    private boolean loading;

    public UsersPane(Session session, Toasts toasts) {
        this.session = session;
        this.toasts = toasts;

        getStyleClass().addAll("content-pane", "pane");

        var title = new Label("Users");
        title.getStyleClass().add("pane-title");
        var subtitle = new Label("Active users. Deactivation is reversible with a database update.");
        subtitle.getStyleClass().add("muted");
        subtitle.setWrapText(true);
        count.getStyleClass().add("count");

        var titleRow = new HBox(8, title, count);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        var heading = new VBox(2, titleRow, subtitle);

        deactivateButton.getStyleClass().add("danger-button");
        deactivateButton.setDisable(true);
        refreshButton.getStyleClass().add("ghost-button");

        progress.setPrefSize(18, 18);
        progress.setVisible(false);
        progress.setManaged(false);

        var spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        var toolbar = new HBox(6, spacer, progress, refreshButton, deactivateButton);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.getStyleClass().add("toolbar");

        var header = new VBox(10, heading, toolbar);
        header.getStyleClass().add("pane-header");
        setTop(header);
        setCenter(table);

        var nameColumn = new TableColumn<UserDto, String>("Name");
        nameColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().displayName()));
        nameColumn.setPrefWidth(190);

        var loginColumn = new TableColumn<UserDto, String>("Login");
        loginColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().login()));
        loginColumn.setPrefWidth(140);

        var emailColumn = new TableColumn<UserDto, String>("Email");
        emailColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().email()));
        emailColumn.setPrefWidth(220);

        var roleColumn = new TableColumn<UserDto, String>("Role");
        roleColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().role()));
        roleColumn.setPrefWidth(90);
        roleColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String role, boolean empty) {
                super.updateItem(role, empty);
                getStyleClass().remove("role-admin");
                if (empty || role == null) {
                    setText(null);
                } else {
                    setText(role);
                    if ("ADMIN".equals(role)) {
                        getStyleClass().add("role-admin");
                    }
                }
            }
        });

        table.getColumns().add(nameColumn);
        table.getColumns().add(loginColumn);
        table.getColumns().add(emailColumn);
        table.getColumns().add(roleColumn);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("No users."));
        table.getStyleClass().add("users-table");

        table.getSelectionModel().selectedItemProperty().addListener(
                (observable, old, user) -> updateButtons());

        refreshButton.setOnAction(event -> refresh());
        deactivateButton.setOnAction(event -> deactivateSelected());
    }

    public void refresh() {
        int request = ++generation;
        setLoading(true);

        session.api().get("/api/users", new TypeReference<List<UserDto>>() {
                })
                .thenAccept(users -> Fx.run(() -> {
                    if (request != generation) {
                        return;
                    }

                    var sorted = (users == null ? List.<UserDto>of() : users).stream()
                            .sorted(Comparator.comparing(UserDto::displayName, String.CASE_INSENSITIVE_ORDER))
                            .toList();

                    items.setAll(sorted);
                    count.setText(sorted.isEmpty() ? "" : String.valueOf(sorted.size()));
                    setLoading(false);
                }))
                .exceptionally(failure -> {
                    Fx.run(() -> {
                        if (request == generation) {
                            setLoading(false);
                            toasts.error(Errors.humanize(failure));
                        }
                    });
                    return null;
                });
    }

    private void deactivateSelected() {
        var user = table.getSelectionModel().getSelectedItem();
        if (user == null) {
            return;
        }

        var current = session.currentUser();
        if (current != null && current.id() == user.id()) {
            toasts.error("You cannot deactivate your own account from here.");
            return;
        }

        var owner = getScene() == null ? null : getScene().getWindow();
        boolean confirmed = Dialogs.confirm(owner, "Deactivate user",
                "Deactivate \"" + user.displayName() + "\"?\n\n"
                        + "The account will be hidden and its token will stop working. "
                        + "Data is kept in the database (soft delete).");
        if (!confirmed) {
            return;
        }

        setLoading(true);
        session.api().delete("/api/users/" + user.id())
                .whenComplete((ignored, failure) -> Fx.run(() -> {
                    setLoading(false);
                    if (failure != null) {
                        toasts.error(Errors.humanize(failure));
                        return;
                    }
                    toasts.success("User deactivated");
                    refresh();
                }));
    }

    private void setLoading(boolean value) {
        loading = value;
        progress.setVisible(value);
        progress.setManaged(value);
        refreshButton.setDisable(value);
        updateButtons();
    }

    private void updateButtons() {
        deactivateButton.setDisable(loading || table.getSelectionModel().getSelectedItem() == null);
    }
}
