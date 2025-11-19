package hospital;

public class Log {
  private String ID;	
  private String author;
  private String tag;
  private String message;
  private String timestamp;		//May setters and getters each
  
  final static String SYSTEM = "System"; //If in case na system yung nag log and hindi user
	  
  Log(String id, String author, String tag, String message, String timestamp){
    this.setID(id);
	this.setAuthor(author);
    this.setTag(tag);
    this.setMessage(message);
    this.setTimestamp(timestamp);
  }

  public String getID() {
	return ID;
  }

  public void setID(String id) {
	ID = id;
  }

  public String getAuthor() {
	return author;
  }

  public void setAuthor(String author) {
	this.author = author;
  }

  public String getTag() {
	return tag;
  }

  public void setTag(String tag) {
	this.tag = tag;
  }

  public String getMessage() {
	return message;
  }

  public void setMessage(String message) {
	this.message = message;
  }

  public String getTimestamp() {
	return timestamp;
  }

  public void setTimestamp(String timestamp) {
	this.timestamp = timestamp;
  }
}
