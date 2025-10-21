package sv.aiontracker.io;

import lombok.Getter;

import java.util.List;

/**
 * A simple data carrier class that holds the result of a partial log file read.
 * It contains the new lines that were read and the new total size of the file,
 * which serves as the bookmark for the next read operation.
 */
@Getter
public class LogReadResult {
    private final List<String> newLines;
    private final long newFileSize;

    public LogReadResult(List<String> newLines, long newFileSize) {
        this.newLines = newLines;
        this.newFileSize = newFileSize;
    }
}