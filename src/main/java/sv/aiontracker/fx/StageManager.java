package sv.aiontracker.fx;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URL;

/**
 * A Spring-managed service for managing JavaFX stages and scenes.
 * This class is the bridge between the Spring context and the JavaFX UI, responsible
 * for loading FXML views and connecting them to their Spring-managed controllers.
 */
@Component
public class StageManager {

    private final ApplicationContext applicationContext;

    public StageManager(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    /**
     * Loads an FXML view and displays it on a given stage.
     *
     * @param stage The primary stage of the application.
     * @param fxmlPath The path to the FXML file in the resources directory.
     * @param title The title for the window.
     */
    public void showView(Stage stage, String fxmlPath, String title) {
        try {
            URL fxmlUrl = getClass().getResource(fxmlPath);
            if (fxmlUrl == null) {
                throw new IOException("Cannot find FXML file at path: " + fxmlPath);
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);

            // Set the controller factory so that FXML views can be linked to Spring-managed beans.
            loader.setControllerFactory(applicationContext::getBean);

            Parent root = loader.load();
            Scene scene = new Scene(root);
            stage.setTitle(title);
            stage.setScene(scene);
            stage.show();

        } catch (IOException e) {
            // In a real application, you would show a proper error dialog here.
            e.printStackTrace();
        }
    }
}