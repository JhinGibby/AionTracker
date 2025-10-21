package sv.aiontracker;

import javafx.application.Application;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import sv.aiontracker.fx.FxApplication;

@SpringBootApplication
@EnableScheduling
@EnableAsync
public class AiontrackerApplication {

    public static void main(String[] args) {
        // Launch the JavaFX application. The FxApplication class will manage the Spring context.
        Application.launch(FxApplication.class, args);
    }
}