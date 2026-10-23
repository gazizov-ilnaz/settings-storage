package com.gik.settingsstorage.desktop.view;

import com.gik.settingsstorage.desktop.AppPreferences;
import com.gik.settingsstorage.desktop.session.Session;
import com.gik.settingsstorage.desktop.ui.Errors;
import com.gik.settingsstorage.desktop.ui.Fx;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Login / registration screen shown when there is no authenticated user.
 */
public final class LoginView extends StackPane {

    private final Session session;

    private final TextField server = new TextField();
    private final TextField login = new TextField();
    private final PasswordField password = new PasswordField();
    private final TextField email = new TextField();
    private final TextField registerLogin = new TextField();
    private final PasswordField registerPassword = new PasswordField();

    private final Label error = new Label();
    private final ProgressIndicator progress = new ProgressIndicator();
    private final Button signIn = new Button("Sign in");
    private final Button register = new Button("Create account");

    private boolean busy;

    public LoginView(Session session) {
        this.session = session;

        getStyleClass().add("auth-root");

        var brand = new Label("Settings Storage");
        brand.getStyleClass().add("auth-title");

        var tagline = new Label("Application settings, available from your desktop.");
        tagline.getStyleClass().add("muted");
        tagline.setWrapText(true);

        var card = new VBox(14, brand, tagline, buildTabs(), buildServerField(), buildErrorRow());
        card.getStyleClass().add("auth-card");
        card.setMaxWidth(480);

        setAlignment(card, Pos.CENTER);
        getChildren().add(card);

        Platform.runLater(login::requestFocus);
    }

    private TabPane buildTabs() {
        var tabs = new TabPane();
        tabs.getStyleClass().add("auth-tabs");
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.setPrefWidth(420);

        tabs.getTabs().addAll(
                new Tab("Sign in", buildLoginForm()),
                new Tab("Create account", buildRegisterForm()));

        tabs.getSelectionModel().selectedItemProperty().addListener(
                (observable, old, tab) -> hideError());

        return tabs;
    }

    private VBox buildLoginForm() {
        signIn.getStyleClass().add("primary");
        signIn.setMaxWidth(Double.MAX_VALUE);
        signIn.setOnAction(event -> doLogin());
        login.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ENTER) {
                event.consume();
                password.requestFocus();
            }
        });
        password.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ENTER) {
                event.consume();
                doLogin();
            }
        });

        var form = new VBox(12,
                field("Login", login),
                field("Password", password),
                signIn);
        form.getStyleClass().add("auth-form");
        return form;
    }

    private VBox buildRegisterForm() {
        register.getStyleClass().add("primary");
        register.setMaxWidth(Double.MAX_VALUE);
        register.setOnAction(event -> doRegister());
        registerPassword.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ENTER) {
                event.consume();
                doRegister();
            }
        });

        var hint = new Label("The server requires at least 2 characters.");
        hint.getStyleClass().add("muted");
        hint.setWrapText(true);

        var form = new VBox(12,
                field("Email", email),
                field("Login", registerLogin),
                field("Password", registerPassword),
                hint,
                register);
        form.getStyleClass().add("auth-form");
        return form;
    }

    private VBox buildServerField() {
        server.setText(session.baseUrl());
        server.setPromptText("http://localhost:8080");
        server.setMaxWidth(Double.MAX_VALUE);

        var hint = new Label("Backend URL, for example https://settings.example.com");
        hint.getStyleClass().add("muted");
        hint.setWrapText(true);

        var box = new VBox(6, label("Server"), server, hint);
        box.getStyleClass().add("auth-server");
        return box;
    }

    private HBox buildErrorRow() {
        error.getStyleClass().add("error-text");
        error.setWrapText(true);
        error.setMaxWidth(Double.MAX_VALUE);
        error.setVisible(false);
        error.setManaged(false);

        progress.setPrefSize(18, 18);
        progress.setVisible(false);
        progress.setManaged(false);

        var row = new HBox(8, progress, error);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private VBox field(String text, Control input) {
        input.setMaxWidth(Double.MAX_VALUE);
        return new VBox(6, label(text), input);
    }

    private Label label(String text) {
        var label = new Label(text);
        label.getStyleClass().add("field-label");
        return label;
    }

    private void doLogin() {
        if (busy) {
            return;
        }

        hideError();

        String user = login.getText() == null ? "" : login.getText().trim();
        String pass = password.getText() == null ? "" : password.getText();

        if (user.isEmpty() || pass.isEmpty()) {
            showError("Enter login and password.");
            return;
        }

        setBusy(true);

        session.login(server.getText(), user, pass)
                .whenComplete((result, failure) -> Fx.run(() -> {
                    setBusy(false);
                    if (failure != null) {
                        showError(Errors.humanize(failure));
                    } else {
                        AppPreferences.get().put("api.url", session.baseUrl());
                        password.clear();
                    }
                }));
    }

    private void doRegister() {
        if (busy) {
            return;
        }

        hideError();

        String mail = email.getText() == null ? "" : email.getText().trim();
        String user = registerLogin.getText() == null ? "" : registerLogin.getText().trim();
        String pass = registerPassword.getText() == null ? "" : registerPassword.getText();

        if (mail.isEmpty() || !mail.contains("@")) {
            showError("Enter a valid email address.");
            return;
        }
        if (user.length() < 2) {
            showError("Login must contain at least 2 characters.");
            return;
        }
        if (pass.length() < 2) {
            showError("Password must contain at least 2 characters.");
            return;
        }

        setBusy(true);

        session.register(server.getText(), mail, user, pass)
                .whenComplete((result, failure) -> Fx.run(() -> {
                    setBusy(false);
                    if (failure != null) {
                        showError(Errors.humanize(failure));
                    } else {
                        AppPreferences.get().put("api.url", session.baseUrl());
                        registerPassword.clear();
                    }
                }));
    }

    private void setBusy(boolean busy) {
        this.busy = busy;
        signIn.setDisable(busy);
        register.setDisable(busy);
        server.setDisable(busy);
        login.setDisable(busy);
        password.setDisable(busy);
        email.setDisable(busy);
        registerLogin.setDisable(busy);
        registerPassword.setDisable(busy);
        progress.setVisible(busy);
        progress.setManaged(busy);
    }

    private void showError(String message) {
        error.setText(message);
        error.setVisible(true);
        error.setManaged(true);
    }

    private void hideError() {
        error.setVisible(false);
        error.setManaged(false);
    }
}
