package hospital;
import java.util.ArrayList;

public class LabExam {
	  private String ID;	// Implement automated ID generation
	  private String testType;
	  private String date;
	  private Staff orderingPhysician;
	  private ArrayList<Staff> performingStaffs = new ArrayList<Staff>();
	  private String status;
	  private Hospital hospital;  // Add hospital field
	  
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
	  
	  public String getID(){ return this.ID; }
	  public String getTestType(){ return this.testType; }
	  public String getDate(){ return this.date; }
	  public Staff getOrderingPhysician(){ return this.orderingPhysician; }
	  public ArrayList<Staff> getPerformingStaffs(){ return this.performingStaffs; }
	  public String getStatus() { return this.status; }
	  public Hospital getHospital() { return this.hospital; }
	  public void setHospital(Hospital hospital) { this.hospital = hospital; }
	  public void setStatus(String status) { this.status = status; }
	  public void setOrderingPhysician (Staff staff) { this.orderingPhysician = staff; }
}
