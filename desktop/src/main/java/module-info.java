module com.gik.settingsstorage.desktop {
    requires javafx.controls;
    requires java.net.http;
    requires java.prefs;
    requires java.logging;
    requires jdk.httpserver;
    requires com.fasterxml.jackson.databind;

    opens com.gik.settingsstorage.desktop.api.dto to com.fasterxml.jackson.databind;
    exports com.gik.settingsstorage.desktop;
}
