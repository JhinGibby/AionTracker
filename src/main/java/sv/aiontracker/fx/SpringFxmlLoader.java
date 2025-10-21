package sv.aiontracker.fx;

import javafx.fxml.FXMLLoader;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URL;

/**
 * A special FXML loader that is aware of the Spring Application Context.
 * This class is the bridge that allows JavaFX to use Spring-managed beans
 * as controllers for FXML files, enabling dependency injection.
 */
@Component
public class SpringFxmlLoader {

    private final ApplicationContext context;

    public SpringFxmlLoader(ApplicationContext context) {
        this.context = context;
    }

    /**
     * Loads an FXML file, using the Spring context as the controller factory.
     *
     * @param fxmlPath The path to the FXML file within the resources directory.
     * @return The root Parent node of the loaded FXML scene graph.
     * @throws IOException if the FXML file cannot be loaded.
     */
    public <T> T load(String fxmlPath) throws IOException {
        FXMLLoader loader = new FXMLLoader();
        loader.setControllerFactory(context::getBean);
        URL url = getClass().getResource(fxmlPath);
        if (url == null) {
            throw new IOException("Cannot find FXML file at path: " + fxmlPath);
        }
        loader.setLocation(url);
        return loader.load();
    }
}