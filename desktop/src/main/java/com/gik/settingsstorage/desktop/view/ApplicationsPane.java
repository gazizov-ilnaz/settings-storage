package com.gik.settingsstorage.desktop.view;

import com.fasterxml.jackson.core.type.TypeReference;
import com.gik.settingsstorage.desktop.api.dto.ApplicationDto;
import com.gik.settingsstorage.desktop.api.dto.CreateApplicationRequest;
import com.gik.settingsstorage.desktop.session.Session;
import com.gik.settingsstorage.desktop.ui.Dialogs;
import com.gik.settingsstorage.desktop.ui.Errors;
import com.gik.settingsstorage.desktop.ui.Fx;
import com.gik.settingsstorage.desktop.ui.Toasts;
import com.gik.settingsstorage.desktop.view.dialog.ApplicationDialog;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * Left sidebar: searchable list of the current user's applications.
 */
public final class ApplicationsPane extends BorderPane {

    private final Session session;
    private final Toasts toasts;

    private final ObservableList<ApplicationDto> items = FXCollections.observableArrayList();
    private final FilteredList<ApplicationDto> filtered = new FilteredList<>(items, application -> true);
    private final ListView<ApplicationDto> list = new ListView<>(filtered);

    private final TextField search = new TextField();
    private final Button addButton = new Button("New");
    private final Button refreshButton = new Button("Refresh");
    private final ProgressIndicator progress = new ProgressIndicator();
    private final Label count = new Label();

    private Consumer<ApplicationDto> onSelected = application -> {
    };

    private int generation;

    public ApplicationsPane(Session session, Toasts toasts) {
        this.session = session;
        this.toasts = toasts;

        getStyleClass().addAll("sidebar", "pane");
        setPrefWidth(350);
        setMinWidth(300);

        var title = new Label("Applications");
        title.getStyleClass().add("pane-title");
        count.getStyleClass().add("count");

        var header = new HBox(8, title, count);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("pane-header");

        search.setPromptText("Search applications");
        search.getStyleClass().add("search-field");

        addButton.getStyleClass().add("primary");
        addButton.setTooltip(new Tooltip("Create a new application (Ctrl+N)"));
        refreshButton.getStyleClass().add("ghost-button");
        refreshButton.setTooltip(new Tooltip("Reload the list (F5)"));

        progress.setPrefSize(18, 18);
        progress.setVisible(false);
        progress.setManaged(false);

        var spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        var toolbar = new HBox(6, spacer, progress, refreshButton, addButton);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.getStyleClass().add("toolbar");

        var top = new VBox(8, header, search, toolbar);
        top.getStyleClass().add("pane-top");
        setTop(top);
        setCenter(list);

        list.setPlaceholder(new Label("No applications yet.\nClick \"New\" to create one."));
        list.setFixedCellSize(46);
        list.setCellFactory(view -> new ApplicationCell());
        list.getStyleClass().add("app-list");

        list.getSelectionModel().selectedItemProperty().addListener(
                (observable, old, application) -> onSelected.accept(application));

        search.textProperty().addListener((observable, old, text) -> filtered.setPredicate(application -> {
            if (text == null || text.isBlank()) {
                return true;
            }
            return application.name().toLowerCase(Locale.ROOT)
                    .contains(text.trim().toLowerCase(Locale.ROOT));
        }));

        addButton.setOnAction(event -> requestCreate());
        refreshButton.setOnAction(event -> refresh());

        list.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && selected() != null) {
                editSelected();
            }
        });
        list.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.DELETE) {
                deleteSelected();
            } else if (event.getCode() == KeyCode.ENTER) {
                editSelected();
            }
        });
    }

    public void setOnSelected(Consumer<ApplicationDto> onSelected) {
        this.onSelected = onSelected;
    }

    public void focusSearch() {
        search.requestFocus();
    }

    public void requestCreate() {
        if (session.currentUser() == null) {
            return;
        }

        var owner = getScene() == null ? null : getScene().getWindow();
        ApplicationDialog.ask(owner, "New application", "").ifPresent(name -> {
            setLoading(true);
            session.api().post("/api/applications", new CreateApplicationRequest(name))
                    .whenComplete((ignored, failure) -> Fx.run(() -> {
                        setLoading(false);
                        if (failure != null) {
                            toasts.error(Errors.humanize(failure));
                            return;
                        }
                        toasts.success("Application created");
                        refresh();
                    }));
        });
    }

    public void refresh() {
        if (session.currentUser() == null) {
            return;
        }

        int request = ++generation;
        setLoading(true);

        session.api().get("/api/applications", new TypeReference<List<ApplicationDto>>() {
                })
                .thenAccept(applications -> Fx.run(() -> {
                    if (request != generation) {
                        return;
                    }

                    var selected = selected();
                    Integer selectedId = selected == null ? null : selected.id();

                    items.setAll(applications == null ? List.of() : applications);
                    updateCount();
                    setLoading(false);
                    restoreSelection(selectedId);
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

    public void clear() {
        generation++;
        items.clear();
        list.getSelectionModel().clearSelection();
        updateCount();
        onSelected.accept(null);
    }

    private void restoreSelection(Integer selectedId) {
        if (items.isEmpty()) {
            onSelected.accept(null);
            return;
        }

        if (selectedId != null) {
            for (ApplicationDto application : items) {
                if (application.id() == selectedId) {
                    list.getSelectionModel().select(application);
                    return;
                }
            }
        }

        list.getSelectionModel().selectFirst();
    }

    private ApplicationDto selected() {
        return list.getSelectionModel().getSelectedItem();
    }

    private void editSelected() {
        edit(selected());
    }

    private void edit(ApplicationDto application) {
        if (application == null) {
            return;
        }

        var owner = getScene() == null ? null : getScene().getWindow();
        ApplicationDialog.ask(owner, "Edit application", application.name()).ifPresent(name -> {
            setLoading(true);
            session.api().put("/api/applications", new ApplicationDto(application.id(), name))
                    .whenComplete((ignored, failure) -> Fx.run(() -> {
                        setLoading(false);
                        if (failure != null) {
                            toasts.error(Errors.humanize(failure));
                            return;
                        }
                        toasts.success("Application updated");
                        refresh();
                    }));
        });
    }

    private void deleteSelected() {
        delete(selected());
    }

    private void delete(ApplicationDto application) {
        if (application == null) {
            return;
        }

        var owner = getScene() == null ? null : getScene().getWindow();
        boolean confirmed = Dialogs.confirm(owner, "Delete application",
                "Delete \"" + application.name() + "\"?\n\n"
                        + "The application and its settings will be hidden. "
                        + "Data is kept in the database (soft delete).");
        if (!confirmed) {
            return;
        }

        setLoading(true);
        session.api().delete("/api/applications/" + application.id())
                .whenComplete((ignored, failure) -> Fx.run(() -> {
                    setLoading(false);
                    if (failure != null) {
                        toasts.error(Errors.humanize(failure));
                        return;
                    }
                    toasts.success("Application deleted");
                    refresh();
                }));
    }

    private void setLoading(boolean value) {
        progress.setVisible(value);
        progress.setManaged(value);
        addButton.setDisable(value);
        refreshButton.setDisable(value);
    }

    private void updateCount() {
        count.setText(items.isEmpty() ? "" : String.valueOf(items.size()));
    }

    private final class ApplicationCell extends ListCell<ApplicationDto> {

        private final Label name = new Label();
        private final MenuButton menu = new MenuButton("⋯");
        private final MenuItem editItem = new MenuItem("Edit");
        private final MenuItem deleteItem = new MenuItem("Delete");
        private final HBox box = new HBox(8, name, menu);
        private final Tooltip tooltip = new Tooltip();

        private ApplicationCell() {
            name.getStyleClass().add("item-title");
            name.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(name, Priority.ALWAYS);

            menu.getStyleClass().add("row-menu");
            menu.setFocusTraversable(false);
            menu.setTooltip(new Tooltip("Actions"));
            menu.getItems().addAll(editItem, deleteItem);

            editItem.setOnAction(event -> {
                ApplicationDto application = getItem();
                if (application != null) {
                    list.getSelectionModel().select(application);
                    edit(application);
                }
            });
            deleteItem.setOnAction(event -> {
                ApplicationDto application = getItem();
                if (application != null) {
                    list.getSelectionModel().select(application);
                    delete(application);
                }
            });
            menu.setOnShowing(event -> {
                ApplicationDto application = getItem();
                if (application != null) {
                    list.getSelectionModel().select(application);
                }
            });

            box.setAlignment(Pos.CENTER_LEFT);
            box.prefWidthProperty().bind(widthProperty().subtract(20));
            Tooltip.install(this, tooltip);
        }

        @Override
        protected void updateItem(ApplicationDto application, boolean empty) {
            super.updateItem(application, empty);

            if (empty || application == null) {
                setText(null);
                setGraphic(null);
                tooltip.setText("");
            } else {
                name.setText(application.name());
                tooltip.setText(application.name());
                setText(null);
                setGraphic(box);
            }
        }
    }
}
