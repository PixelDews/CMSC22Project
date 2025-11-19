package hospital;

public class Staff {
	  private String ID;	// Implement automated ID generation
		private String name;
		private String role;
		private String status;
	  private LabExam assignment;
	  private Hospital hospital;
	  
	  private static int numOfStaff = 0;
	  
	  public static final String ACTIVE = "Active";
	  public static final String INACTIVE = "Inactive";
	  
	  public static final String MEDTECH = "MedTech";
		public static final String PATHOLOGIST = "Pathologist";
		public static final String PHLEBOTOMIST = "Phlebotomist";
		public static final String CLERK = "Clerk";
		public static final String OTHER = "Other";
	  
	  public Staff(String name, String role, String status){
	    this.ID = "STF-" + (++numOfStaff);
	    this.name = name;
	    this.role = role;
	    this.status = status; 
	  }
	  
	  public void updateStaff(String status, LabExam assignment){
	    setStatus(status);
	    setAssignment(assignment);
	    // Log
	  }
	  
	  //Getters
	  public String getID(){ return this.ID; }
	  public String getName(){ return this.name; }
	  public String getRole(){ return this.role; }
	  public String getStatus(){ return status; }
	  public Hospital getHospital() { return this.hospital; }
	  
	  //Setters
	  public void setRole(String role){ this.role = role; }
	  public void setName(String name){ this.name = name; }
	  public void setStatus(String status){ this.status = status; }
	  public void setAssignment(LabExam assignment){ this.assignment = assignment; }
	  public void setHospital(Hospital hospital){ this.hospital = hospital; }
	  

}
