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
	  public static ArrayList<Staff> searchAllStaff(String query, ArrayList<Staff> data){
	    
		ArrayList<Staff> found = new ArrayList<Staff>();
		  
		for(Staff staff: data) {
			if(found.contains(staff)) {
				continue;
			}
	    	if(staff.getID().contains(query)|| staff.getName().contains(query) || staff.getRole().contains(query) || staff.getStatus().contains(query)) {
	    		found.add(staff);
	    	}
	    }
		
		return found;
	  }
	   
	  // Search patients regardless of field
	  public static ArrayList<Patient> searchAllPatients(String query, ArrayList<Patient> data){
		ArrayList<Patient> found = new ArrayList<Patient>();
		  
		for(Patient patient: data) {
			if(found.contains(patient)) {
				continue;
			}
	    	if(patient.getID().contains(query)|| patient.getName().contains(query) || patient.getDateOfBirth().contains(query) || patient.getSex().contains(query) || patient.getNotes().contains(query) || patient.getStatus().contains(query)) {
	    		found.add(patient);
	    	}
	    }
		
		return found;

	  }
	  
	  // Search logs regardless of field
	  public static ArrayList<Log> searchAllLogs(String query, ArrayList<Log> data){
	    
		ArrayList<Log> found = new ArrayList<Log>();

		  for(Log log: data) {
			if(found.contains(log)) {
				continue;
			}
			if(log.getAuthor().contains(query)||log.getID().contains(query)||log.getMessage().contains(query)||log.getTag().contains(query)||log.getTimestamp().contains(query)){
				found.add(log);
			}
		  }
		  
		  return found;
	    
	  }
	  
	  // Filter logs given a field
	  // If match all keywords is true, kahit hindi pasok sa fields, ididisplay mo parin, else, magiging strict sa keywords
	  
	  public static ArrayList<Log> filterLogsByFields(String keyword, String author, String tag, String timeStamp, boolean matchAllKeywords, ArrayList<Log> data)
	  {
		ArrayList<Log> found = new ArrayList<Log>();
		
		for(Log log: data) {
			
		    boolean matches = false;    	    
		    boolean allMatch = true;
		    boolean finalMatch = false;

			if(found.contains(log)) {
				continue;
			}
			
	        if (author != null) {
	        	boolean keywordMatch = true;
	            boolean match = log.getAuthor().contains(author);
	            
	            if(keyword != null) {
	            	keywordMatch = log.getAuthor().contains(keyword);
	            }
	            
	            if(matchAllKeywords) {
	            	finalMatch = match && keywordMatch;
	            }else {
	            	finalMatch = match || keywordMatch;
	            }
	            
	            matches |= finalMatch;
	            allMatch &= finalMatch;
	        }

	        if (tag != null) {
	        	boolean keywordMatch = true;
	            boolean match = log.getTag().contains(tag);
	            
	            if(keyword != null) {
	            	keywordMatch = log.getTag().contains(keyword);
	            }
	            
	            if(matchAllKeywords) {
	            	finalMatch = match && keywordMatch;
	            }else {
	            	finalMatch = match || keywordMatch;
	            }
	            
	            matches |= finalMatch;
	            allMatch &= finalMatch;

	        }

	        if (timeStamp != null) {
	        	boolean keywordMatch = true;
	        	boolean match = log.getTimestamp().contains(timeStamp);
	            
	            if(keyword != null) {
	            	keywordMatch = log.getTimestamp().contains(keyword);
	            }
	            
	            if(matchAllKeywords) {
	            	finalMatch = match && keywordMatch;
	            }else {
	            	finalMatch = match || keywordMatch;
	            }
	            
	            matches |= finalMatch;
	            allMatch &= finalMatch;

	        }

	        if (keyword != null) {
	            boolean match = log.getMessage().contains(keyword); 
	            
	            matches |= match;
	            allMatch &= match;

	        }
	        
	        if (keyword != null) {
	            boolean match = log.getID().contains(keyword); 
	            matches |= match;
	            allMatch &= match;

	        }
	        

	        if (matchAllKeywords) {
	            if (allMatch) found.add(log);
	        } else {
	            if (matches) found.add(log);
	        }
	    }
		  
		return found; 
	  }
}
