package com.gik.settingsstorage.desktop.view;

import com.gik.settingsstorage.desktop.AppPreferences;
import com.gik.settingsstorage.desktop.api.dto.UserDto;
import com.gik.settingsstorage.desktop.session.Session;
import com.gik.settingsstorage.desktop.ui.Theme;
import com.gik.settingsstorage.desktop.ui.Toasts;
import com.gik.settingsstorage.desktop.view.dialog.ProfileDialog;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.SplitPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

/**
 * Main window layout: top bar, Applications/Administration tabs, status bar, toasts.
 */
public final class AppShell extends StackPane {

    private static final String VERSION = "1.0.0";

    private final Session session;
    private final Toasts toasts = new Toasts();

    private final BorderPane frame = new BorderPane();
    private final StackPane content = new StackPane();
    private final ApplicationsPane applications;
    private final SettingsPane settings;
    private final LoginView loginView;
    private final SplitPane split;

    private final HBox nav = new HBox(4);
    private final ToggleGroup navGroup = new ToggleGroup();
    private ToggleButton applicationsNavButton;
    private ToggleButton administrationNavButton;
    private boolean administrationView;

    private UsersPane usersPane;

    private final HBox right = new HBox(8);
    private final Label status = new Label();
    private final Label userStatus = new Label();

    public AppShell(Session session) {
        this.session = session;

        applications = new ApplicationsPane(session, toasts);
        settings = new SettingsPane(session, toasts);
        applications.setOnSelected(settings::setApplication);

        loginView = new LoginView(session);

        split = new SplitPane(applications, settings);
        split.setDividerPositions(0.32);
        split.getStyleClass().add("main-split");

        nav.setAlignment(Pos.CENTER_LEFT);
        nav.getStyleClass().add("nav-tabs");

        frame.setTop(buildTopBar());
        frame.setCenter(content);
        frame.setBottom(buildStatusBar());

        getChildren().addAll(frame, toasts);
        StackPane.setAlignment(toasts, Pos.TOP_RIGHT);

        session.currentUserProperty().addListener((observable, oldUser, newUser) -> {
            if (newUser == null) {
                showLogin();
            } else if (oldUser == null) {
                showMain(newUser);
            } else {
                refreshUserMenu(newUser);
            }
        });

        if (session.currentUser() == null) {
            showLogin();
        } else {
            showMain(session.currentUser());
        }

        addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (session.currentUser() == null) {
                return;
            }
            if (event.isControlDown() && event.getCode() == KeyCode.N) {
                applications.requestCreate();
                event.consume();
            } else if (event.getCode() == KeyCode.F5) {
                if (administrationView && usersPane != null) {
                    usersPane.refresh();
                } else {
                    applications.refresh();
                }
                event.consume();
            }
        });
    }

    private HBox buildTopBar() {
        var spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        right.setAlignment(Pos.CENTER_RIGHT);

        var bar = new HBox(12, nav, spacer, right);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("top-bar");
        return bar;
    }

    private HBox buildStatusBar() {
        var version = new Label("v" + VERSION);
        version.getStyleClass().add("muted");

        userStatus.getStyleClass().add("muted");
        status.getStyleClass().add("muted");

        var spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        var bar = new HBox(12, version, userStatus, spacer, status);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("status-bar");
        return bar;
    }

    private void showLogin() {
        content.getChildren().setAll(loginView);
        right.getChildren().setAll(themeButton(), new Label("Not signed in"));
        navGroup.getToggles().clear();
        nav.getChildren().clear();
        applicationsNavButton = null;
        administrationNavButton = null;
        administrationView = false;
        usersPane = null;
        applications.clear();
        settings.clear();
        toasts.clear();
        userStatus.setText("");
        status.setText("Not connected");
    }

    private void showMain(UserDto user) {
        navGroup.getToggles().clear();
        nav.getChildren().clear();
        usersPane = null;
        administrationView = false;

        applicationsNavButton = navButton("Applications");
        applicationsNavButton.setSelected(true);
        applicationsNavButton.setOnAction(event -> {
            if (!applicationsNavButton.isSelected()) {
                applicationsNavButton.setSelected(true);
                return;
            }
            selectApplications();
        });
        nav.getChildren().add(applicationsNavButton);

        if (user.isAdmin()) {
            usersPane = new UsersPane(session, toasts);
            administrationNavButton = navButton("Administration");
            administrationNavButton.setOnAction(event -> {
                if (!administrationNavButton.isSelected()) {
                    administrationNavButton.setSelected(true);
                    return;
                }
                selectAdministration();
            });
            nav.getChildren().add(administrationNavButton);
        }

        content.getChildren().setAll(split);
        refreshUserMenu(user);
        userStatus.setText("Signed in as " + user.login());
        status.setText("API: " + session.baseUrl());
        applications.refresh();
        javafx.application.Platform.runLater(applications::focusSearch);
    }

    private ToggleButton navButton(String text) {
        var button = new ToggleButton(text);
        button.getStyleClass().add("nav-tab");
        button.setToggleGroup(navGroup);
        return button;
    }

    private void selectApplications() {
        administrationView = false;
        if (applicationsNavButton != null) {
            applicationsNavButton.setSelected(true);
        }
        content.getChildren().setAll(split);
        applications.focusSearch();
    }

    private void selectAdministration() {
        if (usersPane == null) {
            return;
        }
        administrationView = true;
        if (administrationNavButton != null) {
            administrationNavButton.setSelected(true);
        }
        content.getChildren().setAll(usersPane);
        usersPane.refresh();
    }

    private void refreshUserMenu(UserDto user) {
        right.getChildren().setAll(themeButton(), userMenu(user));
        userStatus.setText("Signed in as " + user.login());
    }

    private ToggleButton themeButton() {
        boolean dark = AppPreferences.get().getBoolean("ui.dark", false);

        var toggle = new ToggleButton(dark ? "Light" : "Dark");
        toggle.setSelected(dark);
        toggle.getStyleClass().add("theme-toggle");
        toggle.setTooltip(new Tooltip("Toggle light/dark theme"));

        toggle.setOnAction(event -> {
            if (getScene() == null) {
                return;
            }
            boolean isDark = Theme.toggle(getScene());
            toggle.setSelected(isDark);
            toggle.setText(isDark ? "Light" : "Dark");
        });

        return toggle;
    }

    private MenuButton userMenu(UserDto user) {
        var menu = new MenuButton(user.displayName());
        menu.getStyleClass().add("user-menu");
        menu.setMaxWidth(260);
        menu.setTooltip(new Tooltip(user.login() + " · " + user.role()));

        var profile = new MenuItem("Profile...");
        profile.setOnAction(event -> openProfile());
        menu.getItems().add(profile);

        menu.getItems().add(new SeparatorMenuItem());

        var signOut = new MenuItem("Sign out");
        signOut.setOnAction(event -> session.logout());
        menu.getItems().add(signOut);

        return menu;
    }

    private void openProfile() {
        ProfileDialog.open(owner(), session, toasts);
    }

    private Window owner() {
        return getScene() == null ? null : getScene().getWindow();
    }
}
