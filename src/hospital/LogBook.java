package hospital;

import java.util.ArrayList;

public class LogBook {
	
	ArrayList<Log> logs;		 
	
	public LogBook(){
		this.logs = new ArrayList<>();
	}
	
    public void addToLogbook(String author, String tag, String message, String timestamp){
        Log logEntry = new Log(author, tag, message, timestamp);
        logs.add(logEntry);
    }
    
	
	public ArrayList<Log> getLogs() {
		return logs;
	}
	
}
