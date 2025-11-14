package hospital;

public class Log {
  String ID;	
  String author;
  String tag;
  String message;
  String timestamp;		//May setters and getters each
  
  final static String SYSTEM = "System"; //If in case na system yung nag log and hindi user
	  
	  Log(String author, String tag, String message, String timestamp){
	    this.author=author;
	    this.tag=tag;
	    this.message=message;
	    this.timestamp=timestamp;
	  }
}
