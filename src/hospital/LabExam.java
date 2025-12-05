package hospital;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;	

public class LabExam implements Serializable {
	  private String id;  // Implement automated ID generation
	  private String type;
	  private String date_Requested;
	  private Staff physician;
	  private Patient patient;
	  private String status;
	  private Hospital hospital;  // Add hospital field
	  private Staff staff;
	  private String results;
	  private String remarks;
	  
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
	  
	  public LabExam(int id, String type, Staff physician, Patient patient){
			this.id = "EXAM-" + (id);
			this.type=type;
			this.physician = physician;
			this.patient = patient;
			this.status = LabExam.REQUESTED;
			this.date_Requested = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
	        patient.addPendingExam(this);
	  }
	  
	  
	  public void updateExam(String status, String results, String remarks, Staff assignedStaff) {
		  this.status = status;
		  this.results = results;
		  this.remarks = remarks;
		  if(assignedStaff != null) {
			  this.staff = assignedStaff;
		  }
	  }
	  
	  public void markInProgress() {
		  if(this.staff != null) {
			  this.status = IN_PROGRESS;
		  }
	  }
	  public void markCompleted(String results, String remarks) {
		  this.status = COMPLETED;
		  this.results = results;
		  this.remarks = remarks;
	  }
	  public void cancelExam() {
		  this.status = CANCELLED;
		  this.staff = null;
	  }
	  // Add validation methods
	    public boolean isValidType(String type) {
	        return type != null && (
	            type.equals(CBC) || type.equals(URINALYSIS) || 
	            type.equals(FBS) || type.equals(LIPID_PROFILE) || 
	            type.equals(PCR) || type.equals(XRAY)
	        );
	    }
	    
	    public boolean isValidStatus(String status) {
	        return status != null && (
	            status.equals(REQUESTED) || status.equals(ORDERED) || 
	            status.equals(IN_PROGRESS) || status.equals(COMPLETED) || 
	            status.equals(CANCELLED)
	        );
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

	  public Staff getStaff(){ return this.staff; }
	  public void setStaff(Staff staff) {this.staff=staff;}

	  public String getDate_Requested() {
		return date_Requested;
	}

	  public void setDate_Requested(String date_Requested) {
		  this.date_Requested = date_Requested;
	  }

	  public Hospital getHospital() {return hospital;}
	  public void setHospital(Hospital hospital) {this.hospital = hospital;}

	  // Add utility methods
    public boolean isCompleted() {
        return COMPLETED.equals(status);
    }
    
    public boolean isCancelled() {
        return CANCELLED.equals(status);
    }
    
    public boolean isInProgress() {
        return IN_PROGRESS.equals(status);
    }
    
    public boolean isRequested() {
        return REQUESTED.equals(status);
    }
    
    public boolean hasStaffAssigned() {
        return staff != null;
    }
    
    public boolean canBeCompleted() {
        return (IN_PROGRESS.equals(status) || ORDERED.equals(status)) && hasStaffAssigned();
    }
    
    // Add missing getters and setters
    public String getResults() { 
        return results != null ? results : ""; 
    }
    
    public void setResults(String results) { 
        this.results = results; 
    }
    
    public String getRemarks() { 
        return remarks != null ? remarks : ""; 
    }
    
    public void setRemarks(String remarks) { 
        this.remarks = remarks; 
    }
    
    // Static methods for UI
    public static String[] getAvailableTypes() {
        return new String[]{CBC, URINALYSIS, FBS, LIPID_PROFILE, PCR, XRAY};
    }
    
    public static String[] getAvailableStatuses() {
        return new String[]{REQUESTED, ORDERED, IN_PROGRESS, COMPLETED, CANCELLED};
    }


    public boolean completeExam(String results, String remarks) {
        // don't allow if already completed or cancelled
        if (isCompleted() || isCancelled()) {
            return false;
        }
        // dont allow if marked as cant be completed
        if (!canBeCompleted()) {
            return false;
        }

        // mark as completed
        this.status  = COMPLETED;
        this.results = results;
        this.remarks = remarks;
        return true;
    }
    
    public void setType(String type) {
    	this.type = type;
    }

}
