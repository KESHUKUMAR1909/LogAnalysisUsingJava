package reporters;

import analyzers.LogAnalyzer;
import analyzers.LogStatistics;
import models.LogEntry;
import java.io.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;


public class ReportGenerator {

    private final LogAnalyzer logAnalyzer = new LogAnalyzer();

    /**
     * 1️⃣ Generate a formatted text report and save to file
     */
    public void generateTextReport(LogStatistics stats, List<LogEntry> logs, String outputPath) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputPath))) {

            writer.write("╔══════════════════════════════════════════════════════════╗\n");
            writer.write("║                  LOG ANALYSIS REPORT                      ║\n");
            writer.write("╚══════════════════════════════════════════════════════════╝\n\n");

            // --- Summary Statistics ---
            writer.write("SUMMARY STATISTICS\n");
            writer.write("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");

            Map<String, Object> summary = stats.generateStatisticsSummary(logs, 7);
            for (Map.Entry<String, Object> entry : summary.entrySet()) {
                writer.write(String.format("%-25s : %s%n", entry.getKey(), entry.getValue()));
            }
            writer.newLine();

            // --- Errors Per Hour Chart ---
            writer.write("ERRORS PER HOUR\n");
            writer.write("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
            Map<Integer, Long> errorsPerHour = logAnalyzer.getErrorsPerHour(logs);
            for (Map.Entry<Integer, Long> entry : errorsPerHour.entrySet()) {
                String bar = "█".repeat(Math.toIntExact(entry.getValue()));
                writer.write(String.format("%02d:00  | %-50s %d%n", entry.getKey(), bar, entry.getValue()));
            }
            writer.newLine();

            // --- Top 10 Error Messages ---
            writer.write("TOP 10 ERROR MESSAGES\n");
            writer.write("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
            List<Map.Entry<String, Long>> topErrors = logAnalyzer.getTopErrorMessages(logs, 10);
            int rank = 1;
            for (Map.Entry<String, Long> entry : topErrors) {
                writer.write(String.format("%2d. %-60s (%d occurrences)%n",
                        rank++, entry.getKey(), entry.getValue()));
            }
            writer.newLine();

            // --- Logs by Source Breakdown ---
            writer.write("LOGS BY SOURCE\n");
            writer.write("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
            Map<String, Long> logsBySource = logAnalyzer.countBySource(logs);
            logsBySource.forEach((source, count) -> {
                try {
                    writer.write(String.format("%-25s : %d%n", source, count));
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });

            writer.newLine();
            writer.write("Report generated on: " +
                    java.time.LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

            System.out.println("✅ Text report successfully saved to: " + outputPath);

        } catch (IOException e) {
            System.err.println("❌ Error generating text report: " + e.getMessage());
        }
    }

    /**
     * 2️⃣ Export a map of data to CSV file
     */
    public void generateCSVReport(Map<String, Long> data, String outputPath) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputPath))) {
            writer.write("Key,Value\n");
            for (Map.Entry<String, Long> entry : data.entrySet()) {
                writer.write(entry.getKey() + "," + entry.getValue() + "\n");
            }
            System.out.println("✅ CSV report successfully saved to: " + outputPath);
        } catch (IOException e) {
            System.err.println("❌ Error generating CSV report: " + e.getMessage());
        }
    }

    /**
     * 3️⃣ Pretty print summary and insights to console
     */
    public void printConsoleReport(LogStatistics stats, List<LogEntry> logs) {
        System.out.println("\n╔════════════════════════════════════════════╗");
        System.out.println("║              CONSOLE REPORT                ║");
        System.out.println("╚════════════════════════════════════════════╝");

        Map<String, Object> summary = stats.generateStatisticsSummary(logs, 7);
        summary.forEach((key, value) -> System.out.printf("  %-25s : %s%n", key, value));

        System.out.println("\n[ ERRORS PER HOUR ]");
        Map<Integer, Long> errorsPerHour = logAnalyzer.getErrorsPerHour(logs);
        errorsPerHour.forEach((hour, count) -> {
            String bar = "█".repeat(Math.toIntExact(count));
            System.out.printf("  %02d:00 | %-50s %d%n", hour, bar, count);
        });

        System.out.println("\n[ TOP 5 ERROR MESSAGES ]");
        List<Map.Entry<String, Long>> topErrors = logAnalyzer.getTopErrorMessages(logs, 5);
        int rank = 1;
        for (Map.Entry<String, Long> entry : topErrors) {
            System.out.printf("  %d. %-50s (%d)%n", rank++, entry.getKey(), entry.getValue());
        }

        System.out.println("\n[ LOGS BY SOURCE ]");
        Map<String, Long> logsBySource = logAnalyzer.countBySource(logs);
        logsBySource.forEach((source, count) ->
                System.out.printf("  %-20s : %3d logs%n", source, count)
        );
    }
}
