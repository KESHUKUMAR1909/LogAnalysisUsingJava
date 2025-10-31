package models;

import java.time.LocalDateTime;

public class InfoLog extends LogEntry{

    public InfoLog(LocalDateTime timeStamp , String source , String message){
        super(timeStamp , "INFO" , source , message);
    }

    @Override
    public int getSeverity() {
        return 1; // Highest severity
    }
}
