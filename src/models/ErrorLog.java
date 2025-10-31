package models;

import java.time.LocalDateTime;

public class ErrorLog extends  LogEntry {

    public ErrorLog(LocalDateTime timeStamp , String source , String message){
        super(timeStamp , "ERROR" , source , message);
    }

    @Override
    public int getSeverity() {
        return 3; // Highest severity
    }
}
