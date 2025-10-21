package sv.aiontracker.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import sv.aiontracker.core.AionTrackerService;

import java.io.IOException;
import java.nio.file.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class LogFileWatcherService {

    private final AionTrackerService aionTrackerService;

    @Value("${aiontracker.log.path:C:/games/eldenaion/Chat.log}")
    private String logFilePath;

    @Async
    @PostConstruct
    public void startWatching() {
        log.info("Initializing LogFileWatcherService...");
        try {
            Path logFile = Paths.get(logFilePath);
            Path logDirectory = logFile.getParent();

            if (logDirectory == null || !Files.exists(logDirectory)) {
                log.error("Log directory does not exist or is invalid, cannot start watcher: {}", logDirectory);
                return;
            }

            log.info("Starting to watch directory: {} for changes to {}", logDirectory, logFile.getFileName());

            WatchService watchService = FileSystems.getDefault().newWatchService();
            logDirectory.register(watchService, StandardWatchEventKinds.ENTRY_MODIFY);

            WatchKey key;
            while ((key = watchService.take()) != null) {
                for (WatchEvent<?> event : key.pollEvents()) {
                    Path changedFile = (Path) event.context();
                    // Ensure the modified file is the one we are interested in.
                    if (logFile.getFileName().equals(changedFile)) {
                        log.debug("Log file '{}' has been modified. Triggering processing of new lines.", changedFile);
                        // This is the final connection in our real-time pipeline.
                        aionTrackerService.processLogUpdates();
                    }
                }
                key.reset();
            }
        } catch (IOException | InterruptedException e) {
            log.error("Exception in LogFileWatcherService. The watcher will stop.", e);
            Thread.currentThread().interrupt(); // Preserve the interrupted status
        } catch (Exception e) {
            log.error("An unexpected error occurred in the LogFileWatcherService. The watcher will stop.", e);
        }
    }
}