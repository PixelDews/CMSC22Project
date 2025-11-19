package hospital;

import java.util.ArrayList;

public class LogBook {
    private ArrayList<Log> logs = new ArrayList<>();
    
    public void addToLogbook(String author, String tag, String message, String timestamp){
        Log logEntry = new Log(author, tag, message, timestamp);
        logs.add(logEntry);
        //TODO save to a file or database for persistence here
    }
    
    public ArrayList<Log> getLogs(){
        return logs;
    }
}
