package analyzers;

import models.LogEntry;
import java.util.*;
import java.util.stream.Collectors;

public class LogStatistics {

    private final LogAnalyzer logAnalyzer = new LogAnalyzer();

    // ✅ Summarize key statistics using LogAnalyzer
    public Map<String, Object> generateStatisticsSummary(List<LogEntry> logs, int severityThreshold) {
        Map<String, Object> summary = new LinkedHashMap<>();

        summary.put("Total Logs", logs.size());
        summary.put("Error Percentage", logAnalyzer.calculateErrorPercentage(logs));
        summary.put("Unique Error Messages", logAnalyzer.getUniqueErrorMessages(logs).size());
        summary.put("Critical Logs Count", logAnalyzer.getCriticalLogs(logs, severityThreshold).size());
        summary.put("Most Active Source", logAnalyzer.getMostActiveSource(logs));
        summary.put("Peak Error Hour", logAnalyzer.getPeakErrorHour(logs));
        summary.put("Average Logs Per Hour", logAnalyzer.getAverageLogsPerHour(logs));

        return summary;
    }

    // ✅ Optionally, print statistics nicely
    public void printStatisticsSummary(List<LogEntry> logs, int severityThreshold) {
        Map<String, Object> stats = generateStatisticsSummary(logs, severityThreshold);

        System.out.println("\n╔══════════════════════════════════════════╗");
        System.out.println("║           LOG STATISTICS SUMMARY         ║");
        System.out.println("╚══════════════════════════════════════════╝");

        stats.forEach((key, value) -> {
            System.out.printf("  %-25s : %s%n", key, value);
        });
    }

    // ✅ If you want average logs per minute (not in LogAnalyzer)
    public double calculateAverageLogPerMinute(List<LogEntry> logs) {
        if (logs == null || logs.isEmpty()) return 0.0;

        Map<java.time.LocalDateTime, Long> logsPerMinute = logs.stream()
                .collect(Collectors.groupingBy(
                        log -> log.getTimeStamp().truncatedTo(java.time.temporal.ChronoUnit.MINUTES),
                        Collectors.counting()
                ));

        return logsPerMinute.values().stream()
                .mapToLong(Long::longValue)
                .average()
                .orElse(0.0);
    }
}
