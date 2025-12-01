package hospital;

import java.io.Serializable;

public class Log implements Serializable {
	String ID;	
	String author;
	String tag;
	String message;
	String timestamp;		//May setters and getters each
  
	
	public final static String SYSTEM = "System"; //If in case na system yung nag log and hindi user
	
	public final static String PATIENT = "Patient";
	public final static String STAFF = "Staff";
	
	Log(int id, String author, String tag, String message, String timestamp){
		this.ID = "LOG-" + (id);
		this.author=author;
	    this.tag=tag;
	    this.message=message;
	    this.timestamp=timestamp;
	  }
	
	public String getID() {return ID;}
	public void setID(String ID) {this.ID = ID;}

	public String getAuthor() {return author;}
	public void setAuthor(String author) {this.author = author;}

	public String getTag() {return tag;}
	public void setTag(String tag) {this.tag = tag;}

	public String getMessage() {return message;}
	public void setMessage(String message) {this.message = message;}

	public String getTimestamp() {return timestamp;}
	public void setTimestamp(String timestamp) {this.timestamp = timestamp;}
}
