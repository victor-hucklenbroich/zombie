package de.victorhucklenbroich.zombie;

import de.victorhucklenbroich.zombie.util.AppPaths;
import polyfill.GreenfootScenarioApplication;

import java.io.IOException;
import java.nio.file.Files;

public final class Main extends GreenfootScenarioApplication {
    public static void main(final String[] args) {
        try {
            Files.createDirectories(AppPaths.logsDir());
        } catch(IOException e) {
            throw new RuntimeException(e);
        }
        System.setProperty("LOG_DIR", AppPaths.logsDir().toString());

        launch(args);
    }
}
