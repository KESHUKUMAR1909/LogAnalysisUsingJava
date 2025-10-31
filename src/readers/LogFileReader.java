package readers;

import models.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class LogFileReader {

    // Date format used in log files: 2025-10-30 10:15:23
    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Read a log file and return list of LogEntry objects
     *
     * @param filePath Path to the log file (e.g., "logs/app1.log")
     * @return List of parsed LogEntry objects
     */
    public List<LogEntry> readLogFile(String filePath) {
        List<LogEntry> logEntries = new ArrayList<>();
        int lineNumber = 0;

        System.out.println("Reading file: " + filePath);

        // Try-with-resources: automatically closes BufferedReader
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {

            String line;
            // Read file line by line
            while ((line = reader.readLine()) != null) {
                lineNumber++;

                // Skip empty lines
                if (line.trim().isEmpty()) {
                    continue;
                }

                // Parse the line into a LogEntry object
                try {
                    LogEntry logEntry = parseLogLine(line);
                    if (logEntry != null) {
                        logEntries.add(logEntry);
                    }
                } catch (Exception e) {
                    // If parsing fails, print warning but continue reading
                    System.err.println("Warning: Could not parse line " + lineNumber + ": " + line);
                    System.err.println("Reason: " + e.getMessage());
                }
            }

            System.out.println("✓ Successfully read " + logEntries.size() + " log entries from " + filePath);

        } catch (IOException e) {
            System.err.println("✗ Error reading file: " + filePath);
            System.err.println("Reason: " + e.getMessage());
        }

        return logEntries;
    }

    /**
     * Parse a single log line into a LogEntry object
     *
     * Format: "2025-10-30 10:15:23 ERROR UserService - Connection failed"
     *
     * @param line A single line from the log file
     * @return LogEntry object (ErrorLog, WarningLog, or InfoLog)
     */
    private LogEntry parseLogLine(String line) {
        try {
            // Example line: "2025-10-30 10:15:23 ERROR UserService - Connection failed"

            // Step 1: Find the position of " - " separator
            int dashIndex = line.indexOf(" - ");
            if (dashIndex == -1) {
                throw new IllegalArgumentException("Invalid format: missing ' - ' separator");
            }

            // Step 2: Split the part before " - "
            String beforeDash = line.substring(0, dashIndex);
            String message = line.substring(dashIndex + 3); // Everything after " - "

            // Step 3: Split beforeDash into parts
            String[] parts = beforeDash.split("\\s+"); // Split by whitespace

            // Need at least 4 parts: date, time, level, source
            if (parts.length < 4) {
                throw new IllegalArgumentException("Invalid format: not enough parts");
            }

            // Step 4: Extract components
            String dateStr = parts[0];        // "2025-10-30"
            String timeStr = parts[1];        // "10:15:23"
            String logLevel = parts[2];       // "ERROR"
            String source = parts[3];         // "UserService"

            // Step 5: Parse timestamp
            String timestampStr = dateStr + " " + timeStr;
            LocalDateTime timestamp = LocalDateTime.parse(timestampStr, DATE_FORMATTER);

            // Step 6: Create appropriate LogEntry object based on level
            return createLogEntry(timestamp, logLevel, source, message);

        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid timestamp format: " + e.getMessage());
        } catch (Exception e) {
            throw new IllegalArgumentException("Error parsing line: " + e.getMessage());
        }
    }

    /**
     * Create appropriate LogEntry subclass based on log level
     */
    private LogEntry createLogEntry(LocalDateTime timestamp, String logLevel,
                                    String source, String message) {
        switch (logLevel.toUpperCase()) {
            case "ERROR":
                return new ErrorLog(timestamp, source, message);
            case "WARNING":
                return new WarningLog(timestamp, source, message);
            case "INFO":
                return new InfoLog(timestamp, source, message);
            default:
                System.err.println("Warning: Unknown log level '" + logLevel + "', treating as INFO");
                return new InfoLog(timestamp, source, message);
        }
    }


    public List<LogEntry> readMultipleFiles(String[] filePaths) {
        List<LogEntry> allLogs = new ArrayList<>();

        System.out.println("\n=== Reading Multiple Log Files ===");
        for (String filePath : filePaths) {
            List<LogEntry> logs = readLogFile(filePath);
            allLogs.addAll(logs);
        }

        System.out.println("\n✓ Total logs read: " + allLogs.size());
        return allLogs;
    }

    /**
     * Get statistics about the read operation
     */
    public void printReadStatistics(List<LogEntry> logs) {
        long errorCount = logs.stream().filter(log -> log instanceof ErrorLog).count();
        long warningCount = logs.stream().filter(log -> log instanceof WarningLog).count();
        long infoCount = logs.stream().filter(log -> log instanceof InfoLog).count();

        System.out.println("\n=== Read Statistics ===");
        System.out.println("Total Logs: " + logs.size());
        System.out.println("ERROR: " + errorCount);
        System.out.println("WARNING: " + warningCount);
        System.out.println("INFO: " + infoCount);
    }
}