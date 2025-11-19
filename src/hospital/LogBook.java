package hospital;
import java.util.ArrayList;

public class LogBook {
	ArrayList<Log> logs;		 
	
	LogBook(){
		this.logs = new ArrayList<>();
	}
	
	public void addToLogbook(Log log){
		logs.add(log);
	}
	
	public ArrayList<Log> getLogs() {
		return logs;
	}
	
	
}
