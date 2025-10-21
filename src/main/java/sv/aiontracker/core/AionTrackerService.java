package sv.aiontracker.core;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import sv.aiontracker.io.LogReadResult;
import sv.aiontracker.io.LogReader;
import sv.aiontracker.model.LogParseResult;
import sv.aiontracker.service.EtlService;

import java.nio.file.Files;
import java.nio.file.Paths;

@Service
@Slf4j
public class AionTrackerService {

    private final LogReader logReader;
    private final EtlService etlService;
    private LogParser logParser;

    @Value("${aiontracker.log.path:C:/games/eldenaion/Chat.log}")
    private String logFilePath;

    @Value("${aiontracker.character.name:You}")
    private String characterName;

    @Getter
    private long currentOffset = 0;

    @Autowired
    public AionTrackerService(EtlService etlService) {
        this.logReader = new LogReader();
        this.etlService = etlService;
    }

    @PostConstruct
    public void init() {
        log.info("Initializing AionTracker Service...");
        if (!Files.isRegularFile(Paths.get(logFilePath))) {
            log.error("Log file path is not valid or does not exist. Service will not start. Path: {}", logFilePath);
            return;
        }

        log.info("Using character name: {}", characterName);
        this.logParser = new LogParser(characterName);

        log.info("Performing initial read of log file: {}", logFilePath);
        processLogUpdates();
        log.info("Initial log file processing complete. Service is now ready for real-time updates.");
    }

    public synchronized void processLogUpdates() {
        log.debug("Checking for log updates from offset: {}", currentOffset);

        LogReadResult readResult = logReader.readNewLines(logFilePath, this.currentOffset);

        if (readResult.getNewLines().isEmpty()) {
            log.debug("No new lines to process.");
            return;
        }

        log.info("Read {} new lines from the log file.", readResult.getNewLines().size());

        this.currentOffset = readResult.getNewFileSize();

        LogParseResult parseResult = logParser.parse(readResult.getNewLines());

        // Log unmatched lines for debugging purposes
        if (!parseResult.getUnmatchedLines().isEmpty()) {
            log.warn("Found {} lines that could not be parsed.", parseResult.getUnmatchedLines().size());
            parseResult.getUnmatchedLines().stream()
                    .limit(10) // Log the first 10 to avoid spam
                    .forEach(line -> log.debug("Unmatched line: {}", line));
        }

        // Check if there are any structured events to persist
        boolean hasEventsToPersist = !parseResult.getDamageEvents().isEmpty() ||
                !parseResult.getHealingEvents().isEmpty() ||
                !parseResult.getLootEvents().isEmpty() ||
                !parseResult.getDefenseEvents().isEmpty() ||
                !parseResult.getResourceEvents().isEmpty();

        if (hasEventsToPersist) {
            etlService.processAndLoad(parseResult);
        } else {
            log.info("Parsing complete. No new structured events found to persist.");
        }
    }
}