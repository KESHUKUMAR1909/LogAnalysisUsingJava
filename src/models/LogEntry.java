package models;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

abstract public class LogEntry {

    // Make fields private (encapsulation)
    private LocalDateTime timeStamp;
    private String logLevel;
    private String source;
    private String message;

    // Add constructor for easier object creation
    public LogEntry(LocalDateTime timeStamp, String logLevel, String source, String message) {
        this.timeStamp = timeStamp;
        this.logLevel = logLevel;
        this.source = source;
        this.message = message;
    }

    // Default constructor
    public LogEntry() {
    }

    // Getters and Setters
    public LocalDateTime getTimeStamp() {
        return timeStamp;
    }

    public void setTimeStamp(LocalDateTime timeStamp) {
        this.timeStamp = timeStamp;
    }

    public String getLogLevel() {
        return logLevel;
    }

    public void setLogLevel(String logLevel) {
        this.logLevel = logLevel;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    // Abstract method - to be implemented by subclasses
    public abstract int getSeverity();

    // Helper method to get formatted timestamp
    public String getFormattedTimestamp() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return timeStamp.format(formatter);
    }

    // Helper method to get hour from timestamp (useful for analysis)
    public int getHour() {
        return timeStamp.getHour();
    }

    @Override
    public String toString() {
        return getFormattedTimestamp() + " " + logLevel + " " + source + " - " + message;
    }
}