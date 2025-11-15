package hospital;

public class Patient {
	  private String ID;	// Implement automated ID generation
	  private String name;
	  private String dateOfBirth;  // DatePicker dob.getValue() feeds LocalDate dateOfBirth. use dateOfBirth.toString() to get equivalent String
	  private String sex;
	  private String notes;  // TextArea notes.getText() returns a String
	  private String status;  // getters and setters
	  private Hospital hospital;
	  private static int numOfPatients = 0;
	  
	  private static final String MALE = "M";
	  private static final String FEMALE = "F";
	  
	  public void Testfunc() {
		  System.out.print("HI!");
	  }
	  
	  public Patient(String name, String dateOfBirth, String sex, String notes, String status){
	    this.ID = "PAT-" + (++numOfPatients);
	    this.name = name;
	    this.dateOfBirth = dateOfBirth;
	    this.sex = sex;
	    this.notes = notes;
	    this.status = status;
	  }
	  
	  public void updatePatient(String notes, String status){
	    setNotes(notes);
	    setStatus(status);
	  }
		
	  public String getID(){ return this.ID; }
	  public String getName(){ return this.name; }
	  public String getDateOfBirth(){ return this.dateOfBirth; }
	  public String getSex(){ return this.sex; }
	  public String getNotes(){ return this.notes; }
	  public String getStatus(){ return this.status; }
	  public Hospital getHospital(){ return this.hospital; }
	  
	  public void setNotes(String notes){ this.notes = notes; }
	  public void setStatus(String status){ this.status = status; }

	  public void setHospital(Hospital hospital2) {
		// TODO Auto-generated method stub
		
	  }
}
