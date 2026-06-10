package polyfill;

import greenfoot.core.Simulation;
import greenfoot.export.GreenfootScenarioViewer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.InputStream;

public class GreenfootScenarioApplication extends Application {

	@Override
	public void start(Stage primaryStage) throws Exception {
		GreenfootScenarioViewer greenfootScenarioViewer = new GreenfootScenarioViewer();
		Scene scene = new Scene(greenfootScenarioViewer);

		primaryStage.setScene(scene);
		primaryStage.setTitle("Zombie");
		InputStream iconStream = getClass().getResourceAsStream("/images/icon.png");
		if (iconStream != null) {
			primaryStage.getIcons().add(new Image(iconStream));
		}
		primaryStage.show();

		primaryStage.setOnHiding(e -> {
			Simulation.getInstance().abort();

			// Fail safe: if we haven't exited after a second, force exit:
			Thread exiter = new Thread() {
				public void run() {
					try {
						Thread.sleep(1000);
					} catch (InterruptedException ignored) {
					}
					System.exit(1);
				}
			};
			// Don't let the exiter fallback prevent us exiting normally:
			exiter.setDaemon(true);
			exiter.start();
		});
	}
}
