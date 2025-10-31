package readers;

import models.LogEntry;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class MultiThreadedLogReader {

    private final LogFileReader logFileReader;
    private final ExecutorService executorService;

    public MultiThreadedLogReader(int threadPoolSize) {
        this.logFileReader = new LogFileReader();
        this.executorService = Executors.newFixedThreadPool(threadPoolSize);
        System.out.println("✓ Thread pool created with " + threadPoolSize + " threads");
    }

    public List<LogEntry> readLogFilesConcurrently(String[] filePaths) {
        System.out.println("\n=== Starting Concurrent Log Reading ===");
        System.out.println("Files to read: " + filePaths.length);

        List<LogEntry> allLogs = new ArrayList<>();
        List<Future<List<LogEntry>>> futures = new ArrayList<>();

        long startTime = System.currentTimeMillis();

        // Submit tasks to thread pool
        for (String filePath : filePaths) {
            Callable<List<LogEntry>> task = new LogReaderTask(filePath, logFileReader);
            Future<List<LogEntry>> future = executorService.submit(task);
            futures.add(future);
            System.out.println("→ Task submitted for: " + filePath);
        }

        // Collect results from all tasks
        System.out.println("\nWaiting for all tasks to complete...");

        for (int i = 0; i < futures.size(); i++) {
            try {
                List<LogEntry> logs = futures.get(i).get();
                allLogs.addAll(logs);
                System.out.println("✓ Task " + (i+1) + "/" + futures.size() + " completed: "
                        + logs.size() + " logs read");
            } catch (InterruptedException e) {
                System.err.println("✗ Task interrupted: " + e.getMessage());
                Thread.currentThread().interrupt();
            } catch (ExecutionException e) {
                System.err.println("✗ Task failed: " + e.getMessage());
            }
        }

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        System.out.println("\n=== Reading Complete ===");
        System.out.println("Total logs read: " + allLogs.size());
        System.out.println("Time taken: " + duration + "ms");

        return allLogs;
    }

    public void shutdown() {
        System.out.println("\nShutting down thread pool...");
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(10, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
            System.out.println("✓ Thread pool shutdown complete");
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    public void printStatistics(List<LogEntry> logs) {
        long errorCount = logs.stream()
                .filter(log -> log.getLogLevel().equals("ERROR"))
                .count();

        long warningCount = logs.stream()
                .filter(log -> log.getLogLevel().equals("WARNING"))
                .count();

        long infoCount = logs.stream()
                .filter(log -> log.getLogLevel().equals("INFO"))
                .count();

        System.out.println("\n=== Statistics ===");
        System.out.println("Total Logs: " + logs.size());
        System.out.println("ERROR: " + errorCount + " (" +
                String.format("%.1f%%", 100.0 * errorCount / logs.size()) + ")");
        System.out.println("WARNING: " + warningCount + " (" +
                String.format("%.1f%%", 100.0 * warningCount / logs.size()) + ")");
        System.out.println("INFO: " + infoCount + " (" +
                String.format("%.1f%%", 100.0 * infoCount / logs.size()) + ")");
    }
}

class LogReaderTask implements Callable<List<LogEntry>> {

    private final String filePath;
    private final LogFileReader reader;

    public LogReaderTask(String filePath, LogFileReader reader) {
        this.filePath = filePath;
        this.reader = reader;
    }

    @Override
    public List<LogEntry> call() throws Exception {
        String threadName = Thread.currentThread().getName();
        System.out.println("[" + threadName + "] Reading: " + filePath);

        long startTime = System.currentTimeMillis();
        List<LogEntry> logs = reader.readLogFile(filePath);
        long duration = System.currentTimeMillis() - startTime;

        System.out.println("[" + threadName + "] Completed " + filePath +
                " in " + duration + "ms");

        return logs;
    }
}