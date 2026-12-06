package campusbot;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

/**
 * Logs questions that the rule-based chatbot could not answer so administrators
 * can review gaps and add new keywords to the KnowledgeBase.
 */
public class UnansweredLogger {

    private static final DateTimeFormatter TIMESTAMP_FORMAT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Path logFile;

    public UnansweredLogger() {
        this(Paths.get("logs", "unanswered_questions.log"));
    }

    public UnansweredLogger(Path logFile) {
        this.logFile = logFile;
    }

    public Path getLogFile() {
        return logFile;
    }

    /**
     * Appends an unanswered question with a timestamp to the log file.
     */
    public synchronized void log(String question) {
        if (question == null || question.trim().isEmpty()) {
            return;
        }
        String sanitized = question.replaceAll("[\\r\\n]+", " ").trim();
        String entry = String.format("[%s] %s%n", LocalDateTime.now().format(TIMESTAMP_FORMAT), sanitized);
        try {
            Path parent = logFile.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.write(
                logFile,
                entry.getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
            );
        } catch (IOException e) {
            System.err.println("Failed to log unanswered question: " + e.getMessage());
        }
    }

    /**
     * Reads all logged unanswered questions, or an empty list if none exist yet.
     */
    public synchronized List<String> readAll() {
        if (!Files.exists(logFile)) {
            return Collections.emptyList();
        }
        try {
            return Files.readAllLines(logFile, StandardCharsets.UTF_8);
        } catch (IOException e) {
            return Collections.emptyList();
        }
    }
}
