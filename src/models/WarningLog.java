package models;

import java.time.LocalDateTime;

public class WarningLog extends LogEntry {


    public WarningLog(LocalDateTime timeStamp , String source , String message){
        super(timeStamp , "ERROR" , source , message);
    }

    @Override
    public int getSeverity() {
        return 2;
    }
}
