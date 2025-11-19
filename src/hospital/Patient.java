package hospital;

import java.util.ArrayList;

public class Patient {
	  private String id;	// Implement automated ID generation
	  private String name;
	  private String dateOfBirth;  // DatePicker dob.getValue() feeds LocalDate dateOfBirth. use dateOfBirth.toString() to get equivalent String
	  private String sex;
	  private String notes;  // TextArea notes.getText() returns a String
	  private String status;  // getters and setters
	  private ArrayList<LabExam> pendingExams;
	  private Hospital hospital;
	  
	  private static int numOfPatients = 0;
	  
	  // STATUS
	  public static final String HAS_PENDING = "Has Pending Lab Tests";
	  public static final String  NO_PENDING  = "No Pending Lab Tests";

	  // SEX
	  public static final String MALE = "M";
	  public static final String FEMALE = "F";
	  
	  public Patient(String name, String dateOfBirth, String sex){
	    this.id = "PAT-" + (++numOfPatients);
	    this.name = name;
	    this.dateOfBirth = dateOfBirth;
	    this.sex = sex;
	    this.status = Patient.NO_PENDING;
	    this.pendingExams = new ArrayList<LabExam>();
	  }
	  
	  public void orderTest(LabExam test) {
		  this.addPendingExam(test);
		  this.setStatus(Patient.HAS_PENDING);
		  test.setPatient(this);
	  }
	  
	  // Setters and Getters
	  public String getID(){ return this.id; }

	  public String getName(){ return this.name; }

	  public String getDateOfBirth(){ return this.dateOfBirth; }
	  
	  public String getSex(){ return this.sex; }

	  public void setNotes(String notes){ this.notes = notes; }
	  public String getNotes(){ return this.notes; }

	  public void setStatus(String status){ this.status = status; }
	  public String getStatus(){ return this.status; }

	  public void setHospital(Hospital hospital) {this.hospital = hospital;}
	  public Hospital getHospital(){ return this.hospital; }

	  public ArrayList<LabExam> getPendingExams() {return pendingExams;}
	  public void addPendingExam(LabExam exam) {this.pendingExams.add(exam);}
	  public void removePendingExam(LabExam exam) {this.pendingExams.remove(exam);}

}
