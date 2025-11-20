package hospital;

import java.util.ArrayList;

public class LabExam {
	  private String id;	// Implement automated ID generation
	  private String type;
	  private String date_Requested;
	  private Staff physician;
	  private Patient patient;
	  private String status;
	  private Hospital hospital;  // Add hospital field
	  private ArrayList<Staff> staff;

	  private static int numOfExams = 0;
	  
	  public static final String REQUESTED = "Requested";
	  public static final String ORDERED = "Ordered";
	  public static final String IN_PROGRESS = "In-progress";
	  public static final String COMPLETED = "Completed";
	  public static final String CANCELLED = "Cancelled";

	  public static final String CBC = "CBC";
	  public static final String URINALYSIS = "Urinalysis";
	  public static final String FBS = "FBS";
	  public static final String LIPID_PROFILE = "Lipid Profile";
	  public static final String PCR = "PCR";
	  public static final String XRAY = "X-Ray";
	  
	  public LabExam(String type, Staff physician, Patient patient){
			this.id = "EXAM-" + (++numOfExams);
			this.type=type;
			this.physician = physician;
			this.patient = patient;
			this.status = LabExam.REQUESTED;
			this.staff = new ArrayList<Staff>();
	  }
	  
	  public String getID(){ return this.id; }
	  public String getType(){ return this.type; }
	  public String getDate(){ return this.date_Requested; }
	  
	  public void setPhysician(Staff physician) {this.physician=physician;}
	  public Staff getPhysician(){ return this.physician; }
	  
	  public void setStatus(String status) {this.status=status;}
	  public String getStatus() {return this.status;}
	  
	  public Patient getPatient() {return patient;}
	  public void setPatient(Patient patient) {this.patient = patient;}

	  public ArrayList<Staff> getStaff(){ return this.staff; }
	  public void addStaff(Staff staff) {this.staff.add(staff);}

	  public String getDate_Requested() {
		return date_Requested;
	}

	  public void setDate_Requested(String date_Requested) {
		  this.date_Requested = date_Requested;
	  }

	  public Hospital getHospital() {return hospital;}
	  public void setHospital(Hospital hospital) {this.hospital = hospital;}


}
