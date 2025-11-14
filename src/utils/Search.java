package utils;
import java.util.ArrayList;
import hospital.*;

public class Search {

	  // LOGBOOK SEARCH FIELDS
	  public static final String BY_ID = "by id";
		public static final String BY_TIMESTAMP = "by timestamp";
		public static final String BY_AUTHOR = "by author";
	  public static final String BY_MESSAGE = "by message";
	  public static final String BY_TAG = "by tag";
	      
		// Search staff regardless of field
	  public ArrayList<Staff> searchAllStaff(String query, ArrayList<Staff> data){
	    
	  }
	   
	  // Search patients regardless of field
	  public ArrayList<Patient> searchAllPatients(String query, ArrayList<Patient> data){
	    
	  }
	  
	  // Search logs regardless of field
	  public ArrayList<Log> searchAllLogs(String query, ArrayList<Log> data){
	    
	    
	  }
	  
	  // Filter logs given a field
	  // If match all keywords is true, kahit hindi pasok sa fields, ididisplay mo parin, else, magiging strict sa keywords
	  public ArrayList<Log> filterLogsByFields( String keyword, ArrayList<String> fields, boolean matchAllKeywords, ArrayList<Log> data)
	  {
	  	
	    
	    
	  }
}
