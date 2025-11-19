package hospital;

import java.util.ArrayList;

public class Patient {
	  private String ID;	// Implement automated ID generation
	  private String name;
	  private String dateOfBirth;  // DatePicker dob.getValue() feeds LocalDate dateOfBirth. use dateOfBirth.toString() to get equivalent String
	  private String sex;
	  private String notes;  // TextArea notes.getText() returns a String
	  private String status;  // getters and setters
	  private Hospital hospital;
	  private static int numOfPatients = 0;
	  
	  public static final String MALE = "M";
	  public static final String FEMALE = "F";
	  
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

	  public void setHospital(Hospital hospital) {
		// TODO Auto-generated method stub
		  this.hospital = hospital;
	
	  }
	  
	  public ArrayList<LabExam> getPendingLabExams(Patient patient) {
		    ArrayList<LabExam> pendingExams = new ArrayList<>();
		    
		    // Get all lab exams from hospital
		    for (LabExam exam : patient.getHospital().getAllLabExams()) {
		        // Check if this exam is ordered for the current patient
		        if (exam.getOrderingPhysician() != null && exam.getOrderingPhysician().getHospital() == this.hospital &&  exam.getStatus().equals(LabExam.ORDERED)) {
		            pendingExams.add(exam);
		        }
		    }
		    return pendingExams;
		}

}
