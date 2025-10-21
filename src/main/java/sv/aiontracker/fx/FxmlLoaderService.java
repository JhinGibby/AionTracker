package sv.aiontracker.fx;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URL;

/**
 * A utility service that correctly loads FXML files from the classpath
 * while ensuring their controllers are managed by the Spring Application Context.
 * This is the crucial link between JavaFX's FXML and Spring's dependency injection.
 */
@Service
public class FxmlLoaderService {

    private final ApplicationContext context;

    public FxmlLoaderService(ApplicationContext context) {
        this.context = context;
    }

    public Parent load(String fxmlPath) throws IOException {
        URL fxmlUrl = getClass().getResource(fxmlPath);
        if (fxmlUrl == null) {
            throw new IOException("Cannot load FXML file: " + fxmlPath);
        }

        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        // Set the controller factory to use Spring's context. This is the magic part.
        loader.setControllerFactory(context::getBean);
        return loader.load();
    }
}