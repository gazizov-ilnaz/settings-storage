package com.gik.settingsstorage.desktop;

import java.util.prefs.Preferences;

/**
 * Single place for user preferences (server URL, theme, window state).
 */
public final class AppPreferences {

    private static final Preferences NODE = Preferences.userNodeForPackage(DesktopApp.class);

    private AppPreferences() {
    }

    public static Preferences get() {
        return NODE;
    }
}
