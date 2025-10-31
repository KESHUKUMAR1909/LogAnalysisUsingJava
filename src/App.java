import analyzers.LogStatistics;
import models.LogEntry;
import readers.LogFileReader;
import reporters.ReportGenerator;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

/**
 * Log Analysis & Monitoring System - Main Application
 * ---------------------------------------------------
 * Uses only LogStatistics methods for analysis.
 */
public class App {

    public static void main(String[] args) {
        System.out.println("=== LOG ANALYSIS & MONITORING SYSTEM ===\n");

        ExecutorService executor = Executors.newFixedThreadPool(3);
        List<Future<List<LogEntry>>> futures = new ArrayList<>();

        try {
            // 1️⃣ Locate log files
            File logDir = new File("src/logs");
            if (!logDir.exists() || !logDir.isDirectory()) {
                System.err.println("✗ 'logs/' folder not found. Please create it and add log files.");
                return;
            }

            File[] logFiles = logDir.listFiles((dir, name) -> name.endsWith(".log"));
            if (logFiles == null || logFiles.length == 0) {
                System.err.println("✗ No log files found in 'logs/' folder.");
                return;
            }

            System.out.println("Found " + logFiles.length + " log files to process.\n");

            // 2️⃣ Submit reading tasks concurrently
            for (File file : logFiles) {
                Callable<List<LogEntry>> task = () -> {
                    LogFileReader reader = new LogFileReader();
                    return reader.readLogFile(file.getPath());
                };
                futures.add(executor.submit(task));
            }

            // 3️⃣ Merge results
            List<LogEntry> allLogs = new ArrayList<>();
            for (Future<List<LogEntry>> future : futures) {
                try {
                    allLogs.addAll(future.get());
                } catch (InterruptedException | ExecutionException e) {
                    System.err.println("Error reading logs: " + e.getMessage());
                }
            }

            System.out.println("\n✓ Total logs collected: " + allLogs.size());
            System.out.println("--------------------------------------------------");

            // 4️⃣ Analyze using LogStatistics only
            LogStatistics stats = new LogStatistics();
            int severityThreshold = 4; // Example: critical errors threshold

            // Print nicely
            stats.printStatisticsSummary(allLogs, severityThreshold);

            // 5️⃣ Generate reports
            File reportsDir = new File("reports");
            if (!reportsDir.exists()) reportsDir.mkdirs();

            ReportGenerator reportGen = new ReportGenerator();
            reportGen.printConsoleReport(stats, allLogs);
            reportGen.generateTextReport(stats, allLogs, "reports/analysis_report.txt");

            System.out.println("\n✓ Reports generated successfully in 'reports/' folder.");
            System.out.println("--------------------------------------------------");

        } catch (Exception e) {
            System.err.println("✗ Unexpected error: " + e.getMessage());
        } finally {
            executor.shutdown();
            System.out.println("\n=== LOG ANALYSIS COMPLETED SUCCESSFULLY ===");
        }
    }
}
