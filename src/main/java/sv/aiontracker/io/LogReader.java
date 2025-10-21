package sv.aiontracker.io;

import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Reads the AION Chat.log file using a robust, streaming method
 * that can read the entire file or only new lines ("tailing").
 * This class is stateless and designed to be thread-safe.
 */
@Slf4j
public class LogReader {

    private static final Pattern TIMESTAMP_DELIMITER = Pattern.compile("(?=\\d{4}\\.\\d{2}\\.\\d{2} \\d{2}:\\d{2}:\\d{2} :)");

    /**
     * Reads a log file from a given offset, returning only the new content.
     * This is designed for "tailing" a file that is being actively written to.
     *
     * @param filePath The absolute path to the log file.
     * @param offset   The byte offset from which to start reading. Use 0 to read the entire file.
     * @return A {@link LogReadResult} containing the new lines and the new total size of the file.
     */
    public LogReadResult readNewLines(String filePath, long offset) {
        File file = new File(filePath);
        if (!file.exists()) {
            log.error("File does not exist, cannot read: {}", filePath);
            return new LogReadResult(Collections.emptyList(), 0);
        }

        long currentFileSize = file.length();

        // If the file has not grown or has been truncated, there's nothing new to read from this offset.
        if (currentFileSize <= offset) {
            return new LogReadResult(Collections.emptyList(), offset);
        }

        // Use try-with-resources for FileInputStream to ensure it's closed.
        try (FileInputStream fis = new FileInputStream(file)) {
            // Skip to the last known offset. This is the "tailing" magic.
            long skipped = fis.skip(offset);
            if (skipped < offset) {
                log.warn("Could not skip to the full offset. Expected {}, but skipped {}. Reading from current position.", offset, skipped);
            }

            // Use a second try-with-resources for the Scanner.
            try (Scanner scanner = new Scanner(fis, StandardCharsets.ISO_8859_1)) {
                scanner.useDelimiter(TIMESTAMP_DELIMITER);

                List<String> newLines = scanner.tokens()
                        .map(token -> token.replaceAll("\\u0000", "").trim()) // Clean null bytes and trim whitespace
                        .filter(line -> !line.isEmpty()) // Filter out any empty lines that might result
                        .collect(Collectors.toList());

                // On success, return the new lines and the updated file size.
                return new LogReadResult(newLines, currentFileSize);
            }

        } catch (IOException e) {
            log.error("Error during incremental file read:", e);
            // On error, return an empty result but preserve the original offset
            // to prevent skipping data on the next attempt.
            return new LogReadResult(Collections.emptyList(), offset);
        }
    }
}