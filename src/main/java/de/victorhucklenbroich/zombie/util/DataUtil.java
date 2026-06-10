package de.victorhucklenbroich.zombie.util;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public abstract class DataUtil {

    private static final Logger LOG = LoggerFactory.getLogger(DataUtil.class);

    private static final Path DATA_DIR = AppPaths.dataDir();
    private static final Path SETTINGS_FILE = DATA_DIR.resolve("settings.json");
    private static final Path PROGRESS_FILE = DATA_DIR.resolve("progress.json");

    public static final JSONObject settings;
    public static final JSONObject progress;
    public static final Map<String, JSONObject> weaponSpecs;

    static {
        try {
            Files.createDirectories(DATA_DIR);
            seedIfMissing(SETTINGS_FILE, "/data/settings.json");
            seedIfMissing(PROGRESS_FILE, "/data/progress.json");
            settings = readJson(SETTINGS_FILE);
            progress = readJson(PROGRESS_FILE);
            weaponSpecs = loadWeaponSpecs();
            LOG.info("Loaded app data from {}", DATA_DIR);
        } catch(IOException e) {
            throw new RuntimeException("Failed to initialize app data", e);
        }
    }

    private DataUtil() {}

    private static void seedIfMissing(final Path target, final String resourcePath) throws IOException {
        if(Files.exists(target)) {
            return;
        }
        try(InputStream in = DataUtil.class.getResourceAsStream(resourcePath)) {
            if(in == null) {
                throw new IOException("Missing bundled default: " + resourcePath);
            }
            Files.copy(in, target);
        }
        LOG.info("Seeded {} from bundled defaults", target.getFileName());
    }

    private static JSONObject readJson(final Path file) throws IOException {
        return new JSONObject(Files.readString(file));
    }

    private static Map<String, JSONObject> loadWeaponSpecs() throws IOException {
        final Map<String, JSONObject> specs = new HashMap<>();
        for(final String type : progress.getJSONObject("unlocked").keySet()) {
            final String resource = "/data/specs/" + type + ".json";
            try(InputStream in = DataUtil.class.getResourceAsStream(resource)) {
                if(in == null) {
                    throw new IOException("Missing classpath resource: " + resource);
                }
                specs.put(type, new JSONObject(new String(in.readAllBytes())));
            }
        }
        return Map.copyOf(specs);
    }

    private static void writeJson(final Path file, final JSONObject obj) {
        try {
            Files.writeString(file, obj.toString(2));
        } catch(IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void updateSettings() {
        writeJson(SETTINGS_FILE, settings);
    }

    public static void updateProgress() {
        writeJson(PROGRESS_FILE, progress);
    }

    public static boolean showFPS() {
        return settings.getBoolean("showFPS");
    }

    public static void setShowFPS(final boolean value) {
        settings.put("showFPS", value);
    }

    public static boolean showTutorial() {
        return settings.optBoolean("showTutorial", true);
    }

    public static void setShowTutorial(final boolean value) {
        settings.put("showTutorial", value);
    }

    public static int volume() {
        return settings.getInt("volume");
    }

    public static void setVolume(final int value) {
        settings.put("volume", Math.max(0, Math.min(100, value)));
    }

    public static boolean soundEnabled() {
        return volume() > 0;
    }
}
