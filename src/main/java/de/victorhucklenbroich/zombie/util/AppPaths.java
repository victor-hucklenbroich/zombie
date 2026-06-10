package de.victorhucklenbroich.zombie.util;

import java.nio.file.Path;
import java.util.Locale;

public final class AppPaths {
    private static final String APP_NAME = "Zombie";
    
    private AppPaths() {}
    
    public static Path dataDir() {
        final String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        final String home = System.getProperty("user.home");
        if(os.contains("mac")) {
            return Path.of(home, "Library", "Application Support", APP_NAME);
        }
        if(os.contains("win")) {
            final String appData = System.getenv("APPDATA");
            return (appData != null && !appData.isEmpty())
                ? Path.of(appData, APP_NAME)
                : Path.of(home, "AppData", "Roaming", APP_NAME);
        }
        final String xdg = System.getenv("XDG_DATA_HOME");
        return (xdg != null && !xdg.isEmpty())
            ? Path.of(xdg, APP_NAME)
            : Path.of(home, ".local", "share", APP_NAME);
    }
    
    public static Path logsDir() {
        return dataDir().resolve("logs");
    }
}
