package hospital;

public class Log {
  private String id;	
  private String author;
  private String tag;
  private String message;
  private String timestamp;		//May setters and getters each
  
  final static String SYSTEM = "System"; //If in case na system yung nag log and hindi user
  private static int numOfLogs = 0;

  Log(String author, String tag, String message, String timestamp){
	this.id = "LOG-" + (++numOfLogs);
	this.author = author;
	this.tag = tag;
	this.message = message;
	this.timestamp = timestamp;
  }

  // Setters and Getters
  public String getID() {return id;}
  
  public String getAuthor() {return author;}

  public String getTag() {return tag;}
  
  public String getMessage() {return message;}
  
  public String getTimestamp() {return timestamp;}
}
