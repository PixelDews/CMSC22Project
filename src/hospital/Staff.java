package hospital;

import java.io.Serializable;

public class Staff implements Serializable {
	  private String id;	// Implement automated ID generation
	  private String name;
	  private String role;
	  private String status;
	  private LabExam assignment;
	  private Hospital hospital;
	  
	  
	  // STATUS
	  public static final String ACTIVE = "Active";
	  public static final String INACTIVE = "Inactive";
	  
	  // ROLES
	  public static final String MEDTECH = "MedTech";
	  public static final String PATHOLOGIST = "Pathologist";
	  public static final String PHLEBOTOMIST = "Phlebotomist";
	  public static final String CLERK = "Clerk";
	  public static final String OTHER = "Other";
	  
	  public Staff(String name, String role){
	    this.name = name;
	    this.role = role;
	    this.status = Staff.INACTIVE;
	  }
	  
	  public void assignExam(LabExam exam) {
		  this.setAssignment(exam);
		  this.setStatus(Staff.ACTIVE);
	  }
	  
	  //Helpers
	  public boolean isAssigned() {
		  return this.status == Staff.ACTIVE;
	  }
	  
	  //Setters and Getters
	  
	  
	  public String getName(){ return this.name; }

	  public String getRole(){ return this.role; }

	  public void setStatus(String status){ this.status = status; }
	  public String getStatus(){ return this.status; }
	  
	  public void setAssignment(LabExam assignment){ this.assignment = assignment; }
	  public LabExam getAssignment() { return this.assignment;}
	  
	  public void setHospital(Hospital hospital){ this.hospital = hospital; }
	  public Hospital getHospital() {return this.hospital;}
	  
	  // UPDATES HERE
	  public void setName(String name) { this.name = name; }
	  public void setRole(String role) { this.role = role; }

	  public String getID() {
		  return id;
	  }

	  public void setID(String nextStaffID) {
		  this.id = nextStaffID;
	  }


}
