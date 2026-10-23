package com.gik.settingsstorage.desktop.ui;

import javafx.application.Platform;

public final class Fx {

    private Fx() {
    }

    public static void run(Runnable action) {
        if (Platform.isFxApplicationThread()) {
            action.run();
        } else {
            Platform.runLater(action);
        }
    }
}
