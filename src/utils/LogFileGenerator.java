package  utils;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public class LogFileGenerator {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final String[] LOG_LEVELS = {"INFO", "WARNING", "ERROR"};
    private static final int[] LEVEL_WEIGHTS = {60, 25, 15};

    private static final String[] SERVICES = {
            "UserService", "OrderService", "PaymentService", "DatabaseService",
            "EmailService", "NotificationService", "AuthService", "InventoryService"
    };

    private static final String[] INFO_MESSAGES = {
            "Application started successfully",
            "User logged in successfully",
            "Order processed successfully",
            "Payment completed",
            "Email sent successfully",
            "Database connection established"
    };

    private static final String[] WARNING_MESSAGES = {
            "Response time exceeding threshold (2.5s)",
            "Cache hit ratio below 70%",
            "Memory usage at 85%",
            "Database connection pool running low"
    };

    private static final String[] ERROR_MESSAGES = {
            "Database connection failed",
            "Connection timeout after 30s",
            "Invalid JWT token detected",
            "Payment gateway unreachable",
            "File upload failed: Size exceeds limit"
    };

    private static final Random random = new Random();

    public static void main(String[] args) {
        System.out.println("=== Log File Generator ===\n");

        File logsDir = new File("logs");
        if (!logsDir.exists()) {
            logsDir.mkdir();
            System.out.println("✓ Created 'logs' directory");
        }

        generateLogFile("logs/app1.log", 200);
        generateLogFile("logs/app2.log", 150);
        generateLogFile("logs/app3.log", 180);

        System.out.println("\n=== Generation Complete! ===");
    }

    public static void generateLogFile(String filePath, int lineCount) {
        System.out.println("Generating " + filePath + "...");

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {

            LocalDateTime currentTime = LocalDateTime.now()
                    .withHour(10).withMinute(0).withSecond(0).withNano(0);

            for (int i = 0; i < lineCount; i++) {
                String logLevel = getRandomLogLevel();
                String service = SERVICES[random.nextInt(SERVICES.length)];
                String message = getRandomMessage(logLevel);

                String logEntry = String.format("%s %s %s - %s",
                        currentTime.format(DATE_FORMAT),
                        logLevel,
                        service,
                        message
                );

                writer.write(logEntry);
                writer.newLine();

                currentTime = currentTime.plusSeconds(10 + random.nextInt(80));
            }

            System.out.println("✓ Generated " + filePath);

        } catch (IOException e) {
            System.err.println("✗ Error: " + e.getMessage());
        }
    }

    private static String getRandomLogLevel() {
        int rand = random.nextInt(100);
        if (rand < 60) return "INFO";
        if (rand < 85) return "WARNING";
        return "ERROR";
    }

    private static String getRandomMessage(String logLevel) {
        switch (logLevel) {
            case "INFO":
                return INFO_MESSAGES[random.nextInt(INFO_MESSAGES.length)];
            case "WARNING":
                return WARNING_MESSAGES[random.nextInt(WARNING_MESSAGES.length)];
            case "ERROR":
                return ERROR_MESSAGES[random.nextInt(ERROR_MESSAGES.length)];
            default:
                return "Unknown message";
        }
    }
}