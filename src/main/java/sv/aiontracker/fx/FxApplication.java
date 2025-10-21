package sv.aiontracker.fx;

import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import sv.aiontracker.AiontrackerApplication;

/**
 * The main entry point for the JavaFX application.
 * This class is responsible for bootstrapping the Spring Boot application context
 * and managing its lifecycle in coordination with the JavaFX lifecycle.
 */
public class FxApplication extends Application {

    private ConfigurableApplicationContext applicationContext;

    @Override
    public void init() {
        System.out.println("[AIONTRACKER] Initializing Spring context...");
        long t0 = System.nanoTime();
        this.applicationContext = new SpringApplicationBuilder(AiontrackerApplication.class).run();
        long ms = (System.nanoTime() - t0) / 1_000_000;
        System.out.println("[AIONTRACKER] Spring context initialized. Took ~" + ms + " ms");
    }

    @Override
    public void start(Stage stage) {
        try {
            System.out.println("[AIONTRACKER] Starting JavaFX UI...");
            System.out.println("[AIONTRACKER] java.awt.headless=" + System.getProperty("java.awt.headless"));
            // Get our special Spring-aware FXML loader from the context.
            SpringFxmlLoader loader = applicationContext.getBean(SpringFxmlLoader.class);

            // Load the main dashboard view.
            String fxmlPath = "/fx/Dashboard.fxml";
            System.out.println("[AIONTRACKER] Loading FXML: " + fxmlPath);
            Parent root = loader.load(fxmlPath);
            System.out.println("[AIONTRACKER] FXML loaded successfully.");

            // Create the scene and set it on the stage.
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("AION Tracker");
            stage.show();
            System.out.println("[AIONTRACKER] Stage shown. If you don't see a window, you may be in a headless/remote session.");

        } catch (Exception e) {
            // If we can't load the UI, we should log it and exit.
            System.err.println("[AIONTRACKER] Failed to load or show the UI. Common causes:\n" +
                    " - Missing FXML at src/main/resources/fx/Dashboard.fxml\n" +
                    " - Running in a headless environment (no display)\n" +
                    " - IDE run configuration not using Gradle (try: gradlew.bat run)\n");
            e.printStackTrace();
            stop(); // Ensure the backend is shut down.
        }
    }

    @Override
    public void stop() {
        if (this.applicationContext != null) {
            System.out.println("[AIONTRACKER] Shutting down Spring context...");
            this.applicationContext.close();
        }
    }
}