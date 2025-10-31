package analyzers;


import models.LogEntry;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.*;

public class LogAnalyzer {

    public Map<String, Long> countByLogLevel(List<LogEntry> logs) {
        return logs.stream().collect(Collectors.groupingBy(LogEntry::getLogLevel, Collectors.counting()));
    }

    public List<Map.Entry<String, Long>> getTopErrorMessages(List<LogEntry> logs, int limit) {
        return logs.stream()
                .filter(log -> log.getLogLevel().equals("ERROR"))  // Only errors
                .collect(Collectors.groupingBy(
                        LogEntry::getMessage,                           // Group by message
                        Collectors.counting()                           // Count occurrences
                ))
                .entrySet().stream()                               // Convert to stream of entries
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())  // Sort by count (high to low)
                .limit(limit)                                      // Take top N
                .collect(Collectors.toList());
    }

    public Map<Integer, Long> getErrorsPerHour(List<LogEntry> logs) {
        return logs.stream()
                .filter(log -> log.getLogLevel().equals("ERROR"))  // Only errors
                .collect(Collectors.groupingBy(
                        log -> log.getTimeStamp().getHour(),           // Group by hour (0-23)
                        TreeMap::new,                                   // TreeMap keeps it sorted
                        Collectors.counting()
                ));
    }

    public Map<String, List<LogEntry>> groupBySource(List<LogEntry> logs) {
        return logs.stream()
                .collect(Collectors.groupingBy(LogEntry::getSource));

    }

    public Map<String, Long> countBySource(List<LogEntry> logs) {
        return logs.stream()
                .collect(Collectors.groupingBy(
                        LogEntry::getSource,
                        Collectors.counting()
                ));
    }
    public List<LogEntry> filterByTimeRange(List<LogEntry> logs,
                                            LocalDateTime start,
                                            LocalDateTime end) {
        return logs.stream()
                .filter(log -> {
                    LocalDateTime timestamp = log.getTimeStamp();
                    return !timestamp.isBefore(start) && !timestamp.isAfter(end);
                })
                .collect(Collectors.toList());
    }
    public String getMostActiveSource(List<LogEntry> logs) {
        return countBySource(logs).entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("Unknown");
    }
    public Set<String> getUniqueErrorMessages(List<LogEntry> logs) {
        return logs.stream()
                .filter(log -> log.getLogLevel().equals("ERROR"))
                .map(LogEntry::getMessage)
                .collect(Collectors.toSet());
    }

    /**
     * 9. Calculate error percentage
     * Stream concept: filter + count
     */
    public double calculateErrorPercentage(List<LogEntry> logs) {
        if (logs.isEmpty()) return 0.0;

        long errorCount = logs.stream()
                .filter(log -> log.getLogLevel().equals("ERROR"))
                .count();

        return (errorCount * 100.0) / logs.size();
    }

    /**
     * 10. Get logs with severity above threshold
     * Stream concept: filter with method reference
     */
    public List<LogEntry> getCriticalLogs(List<LogEntry> logs, int severityThreshold) {
        return logs.stream()
                .filter(log -> log.getSeverity() >= severityThreshold)
                .collect(Collectors.toList());
    }

    /**
     * 11. Get error count by source
     * Stream concept: filter + groupingBy + counting
     */
    public Map<String, Long> getErrorCountBySource(List<LogEntry> logs) {
        return logs.stream()
                .filter(log -> log.getLogLevel().equals("ERROR"))
                .collect(Collectors.groupingBy(
                        LogEntry::getSource,
                        Collectors.counting()
                ));
    }

    /**
     * 12. Find peak error hour
     * Stream concept: max
     */
    public int getPeakErrorHour(List<LogEntry> logs) {
        return getErrorsPerHour(logs).entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(-1);
    }

    /**
     * 13. Get average logs per hour
     * Stream concept: average
     */
    public double getAverageLogsPerHour(List<LogEntry> logs) {
        if (logs.isEmpty()) return 0.0;

        Map<Integer, Long> logsPerHour = logs.stream()
                .collect(Collectors.groupingBy(
                        log -> log.getTimeStamp().getHour(),
                        Collectors.counting()
                ));

        return logsPerHour.values().stream()
                .mapToLong(Long::longValue)
                .average()
                .orElse(0.0);
    }

    /**
     * Print comprehensive analysis
     */
    public void printAnalysis(List<LogEntry> logs) {
        System.out.println("\n╔════════════════════════════════════════════╗");
        System.out.println("║           ANALYSIS RESULTS                 ║");
        System.out.println("╚════════════════════════════════════════════╝\n");

        // 1. Log level distribution
        System.out.println("[1] LOG LEVEL DISTRIBUTION");
        System.out.println("━".repeat(50));
        Map<String, Long> levelCounts = countByLogLevel(logs);
        levelCounts.forEach((level, count) -> {
            double percentage = (count * 100.0) / logs.size();
            System.out.printf("  %-10s : %3d logs (%.1f%%)\n", level, count, percentage);
        });

        // 2. Top errors
        System.out.println("\n[2] TOP 5 ERROR MESSAGES");
        System.out.println("━".repeat(50));
        List<Map.Entry<String, Long>> topErrors = getTopErrorMessages(logs, 5);
        int rank = 1;
        for (Map.Entry<String, Long> entry : topErrors) {
            System.out.printf("  %d. %-40s - %d times\n", rank++, entry.getKey(), entry.getValue());
        }

        // 3. Errors by hour
        System.out.println("\n[3] ERRORS BY HOUR");
        System.out.println("━".repeat(50));
        Map<Integer, Long> errorsPerHour = getErrorsPerHour(logs);
        errorsPerHour.forEach((hour, count) -> {
            System.out.printf("  %02d:00 - %2d errors\n", hour, count);
        });

        // 4. Logs by source
        System.out.println("\n[4] LOGS BY SOURCE");
        System.out.println("━".repeat(50));
        Map<String, Long> sourceCount = countBySource(logs);
        sourceCount.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .forEach(entry -> {
                    double percentage = (entry.getValue() * 100.0) / logs.size();
                    System.out.printf("  %-20s : %3d logs (%.1f%%)\n",
                            entry.getKey(), entry.getValue(), percentage);
                });

        // 5. Statistics
        System.out.println("\n[5] STATISTICS");
        System.out.println("━".repeat(50));
        System.out.printf("  Total Logs           : %d\n", logs.size());
        System.out.printf("  Error Percentage     : %.1f%%\n", calculateErrorPercentage(logs));
        System.out.printf("  Unique Error Messages: %d\n", getUniqueErrorMessages(logs).size());
        System.out.printf("  Most Active Source   : %s\n", getMostActiveSource(logs));
        System.out.printf("  Peak Error Hour      : %02d:00\n", getPeakErrorHour(logs));
        System.out.printf("  Avg Logs per Hour    : %.1f\n", getAverageLogsPerHour(logs));
    }

}
