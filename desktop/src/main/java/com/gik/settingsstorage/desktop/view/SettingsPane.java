package com.gik.settingsstorage.desktop.view;

import com.fasterxml.jackson.core.type.TypeReference;
import com.gik.settingsstorage.desktop.api.dto.ApplicationDto;
import com.gik.settingsstorage.desktop.api.dto.CreateSettingRequest;
import com.gik.settingsstorage.desktop.api.dto.SettingDto;
import com.gik.settingsstorage.desktop.session.Session;
import com.gik.settingsstorage.desktop.ui.Dialogs;
import com.gik.settingsstorage.desktop.ui.Errors;
import com.gik.settingsstorage.desktop.ui.Fx;
import com.gik.settingsstorage.desktop.ui.Toasts;
import com.gik.settingsstorage.desktop.view.dialog.SettingDialog;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Right pane: settings of the selected application.
 */
public final class SettingsPane extends BorderPane {

    private final Session session;
    private final Toasts toasts;

    private final ObservableList<SettingDto> items = FXCollections.observableArrayList();
    private final TableView<SettingDto> table = new TableView<>(items);

    private final Label title = new Label("Settings");
    private final Label subtitle = new Label("Select an application");
    private final Button addButton = new Button("Add");
    private final Button refreshButton = new Button("Refresh");
    private final ProgressIndicator progress = new ProgressIndicator();

    private ApplicationDto application;
    private int generation;

    public SettingsPane(Session session, Toasts toasts) {
        this.session = session;
        this.toasts = toasts;

        getStyleClass().addAll("content-pane", "pane");
        setMinWidth(420);

        title.getStyleClass().add("pane-title");
        subtitle.getStyleClass().add("muted");
        subtitle.setWrapText(true);

        var heading = new VBox(2, title, subtitle);

        addButton.getStyleClass().add("primary");
        addButton.setDisable(true);
        addButton.setTooltip(new Tooltip("Create a setting"));
        refreshButton.getStyleClass().add("ghost-button");
        refreshButton.setDisable(true);
        refreshButton.setTooltip(new Tooltip("Reload settings (F5)"));

        progress.setPrefSize(18, 18);
        progress.setVisible(false);
        progress.setManaged(false);

        var spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        var toolbar = new HBox(6, spacer, progress, refreshButton, addButton);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.getStyleClass().add("toolbar");

        var header = new VBox(10, heading, toolbar);
        header.getStyleClass().add("pane-header");
        setTop(header);
        setCenter(table);

        var nameColumn = new TableColumn<SettingDto, String>("Name");
        nameColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().name()));
        nameColumn.setPrefWidth(190);
        nameColumn.setMinWidth(120);

        var valueColumn = new TableColumn<SettingDto, String>("Value");
        valueColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().value()));
        valueColumn.setPrefWidth(380);
        valueColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String value, boolean empty) {
                super.updateItem(value, empty);
                if (empty || value == null) {
                    setText(null);
                    setTooltip(null);
                } else {
                    setText(value);
                    setTooltip(new Tooltip(value));
                }
            }
        });

        table.getColumns().add(nameColumn);
        table.getColumns().add(valueColumn);
        table.getColumns().add(actionsColumn());
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPlaceholder(new Label("Select an application on the left."));
        table.getStyleClass().add("settings-table");

        table.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                var setting = table.getSelectionModel().getSelectedItem();
                if (setting != null) {
                    edit(setting);
                }
            }
        });

        table.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.DELETE) {
                deleteSelected();
            } else if (event.getCode() == KeyCode.ENTER) {
                editSelected();
            }
        });

        addButton.setOnAction(event -> createSetting());
        refreshButton.setOnAction(event -> refresh());
    }

    private TableColumn<SettingDto, Void> actionsColumn() {
        var column = new TableColumn<SettingDto, Void>("");
        column.setSortable(false);
        column.setResizable(false);
        column.setPrefWidth(56);
        column.setMinWidth(56);
        column.setMaxWidth(56);
        column.setCellFactory(ignored -> new TableCell<>() {
            private final MenuButton menu = new MenuButton("⋯");
            private final MenuItem editItem = new MenuItem("Edit");
            private final MenuItem deleteItem = new MenuItem("Delete");

            {
                menu.getStyleClass().add("row-menu");
                menu.setFocusTraversable(false);
                menu.setTooltip(new Tooltip("Actions"));
                menu.getItems().addAll(editItem, deleteItem);

                editItem.setOnAction(event -> {
                    SettingDto setting = rowSetting();
                    if (setting != null) {
                        table.getSelectionModel().select(setting);
                        edit(setting);
                    }
                });
                deleteItem.setOnAction(event -> {
                    SettingDto setting = rowSetting();
                    if (setting != null) {
                        table.getSelectionModel().select(setting);
                        delete(setting);
                    }
                });
                menu.setOnShowing(event -> {
                    SettingDto setting = rowSetting();
                    if (setting != null) {
                        table.getSelectionModel().select(setting);
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : menu);
            }

            private SettingDto rowSetting() {
                return getTableRow() == null ? null : getTableRow().getItem();
            }
        });
        return column;
    }

    public void setApplication(ApplicationDto application) {
        this.application = application;
        generation++;
        items.clear();

        if (application == null) {
            title.setText("Settings");
            subtitle.setText("Select an application");
            addButton.setDisable(true);
            refreshButton.setDisable(true);
            table.setPlaceholder(new Label("Select an application on the left."));
            return;
        }

        title.setText("Settings");
        subtitle.setText(application.name());
        addButton.setDisable(false);
        refreshButton.setDisable(false);
        table.setPlaceholder(new Label("No settings yet. Click \"Add\"."));
        refresh();
    }

    public void clear() {
        setApplication(null);
    }

    public void refresh() {
        if (application == null) {
            return;
        }

        var requestedApplication = application;
        int request = ++generation;
        setLoading(true);

        session.api().get("/api/settings/all/" + requestedApplication.id(),
                        new TypeReference<List<SettingDto>>() {
                        })
                .thenAccept(settings -> Fx.run(() -> {
                    if (request != generation || application == null
                            || application.id() != requestedApplication.id()) {
                        return;
                    }

                    items.setAll(settings == null ? List.of() : settings);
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

    private void createSetting() {
        if (application == null) {
            return;
        }

        var owner = getScene() == null ? null : getScene().getWindow();
        SettingDialog.ask(owner, "New setting", "", "").ifPresent(input -> {
            setLoading(true);
            session.api().post("/api/settings",
                            new CreateSettingRequest(application.id(), input.name(), input.value()))
                    .whenComplete((ignored, failure) -> Fx.run(() -> {
                        setLoading(false);
                        if (failure != null) {
                            toasts.error(Errors.humanize(failure));
                            return;
                        }
                        toasts.success("Setting created");
                        refresh();
                    }));
        });
    }

    private void editSelected() {
        edit(table.getSelectionModel().getSelectedItem());
    }

    private void edit(SettingDto setting) {
        if (setting == null) {
            return;
        }

        var owner = getScene() == null ? null : getScene().getWindow();
        SettingDialog.ask(owner, "Edit setting", setting.name(), setting.value()).ifPresent(input -> {
            setLoading(true);
            session.api().put("/api/settings",
                            new SettingDto(setting.id(), input.name(), input.value()))
                    .whenComplete((ignored, failure) -> Fx.run(() -> {
                        setLoading(false);
                        if (failure != null) {
                            toasts.error(Errors.humanize(failure));
                            return;
                        }
                        toasts.success("Setting updated");
                        refresh();
                    }));
        });
    }

    private void deleteSelected() {
        delete(table.getSelectionModel().getSelectedItem());
    }

    private void delete(SettingDto setting) {
        if (setting == null) {
            return;
        }

        var owner = getScene() == null ? null : getScene().getWindow();
        boolean confirmed = Dialogs.confirm(owner, "Delete setting",
                "Delete \"" + setting.name() + "\"?\n\n"
                        + "The setting will be hidden. Data is kept in the database (soft delete).");
        if (!confirmed) {
            return;
        }

        setLoading(true);
        session.api().delete("/api/settings/" + setting.id())
                .whenComplete((ignored, failure) -> Fx.run(() -> {
                    setLoading(false);
                    if (failure != null) {
                        toasts.error(Errors.humanize(failure));
                        return;
                    }
                    toasts.success("Setting deleted");
                    refresh();
                }));
    }

    private void setLoading(boolean value) {
        progress.setVisible(value);
        progress.setManaged(value);
        addButton.setDisable(value || application == null);
        refreshButton.setDisable(value || application == null);
    }
}
