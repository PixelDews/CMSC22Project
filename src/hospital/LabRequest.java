package hospital;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LabRequest implements Serializable {
    private String requestId;
    private Patient patient;
    private String examType;
    private Staff assignedStaff;
    private String status;
    private String notes;
    private String dateRequested;
    
    // REMOVED
//    private static int numOfRequests = 0;
    
    // Status constants for lab requests
    public static final String NEW = "New";
    public static final String IN_PROGRESS = "In Progress";
    public static final String DONE = "Done";
    
    // Constructor - creates new lab request
    public LabRequest(Patient patient, String examType, Staff assignedStaff, String status, String notes) {
    	  // CHANGED: ID will be assigned by Hospital.addLabRequest(...)
        this.patient = patient;
        this.examType = examType;
        this.assignedStaff = assignedStaff;
        this.status = status;
        this.notes = notes;
        this.dateRequested = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }
    
    // Updates request information
    public void updateRequest(String examType, Staff assignedStaff, String status, String notes) {
        this.examType = examType;
        this.assignedStaff = assignedStaff;
        this.status = status;
        this.notes = notes;
    }
    
    // Getters
    public String getRequestId() { return requestId; }
    public Patient getPatient() { return patient; }
    public String getExamType() { return examType; }
    public Staff getAssignedStaff() { return assignedStaff; }
    public String getStatus() { return status; }
    public String getNotes() { return notes; }
    public String getDateRequested() { return dateRequested; }
    
    // Setters
    public void setPatient(Patient patient) { this.patient = patient; }
    public void setExamType(String examType) { this.examType = examType; }
    public void setAssignedStaff(Staff assignedStaff) { this.assignedStaff = assignedStaff; }
    public void setStatus(String status) { this.status = status; }
    public void setNotes(String notes) { this.notes = notes; }
    public void setRequestId (String id) { this.requestId = id; }
    
    // Static method for UI dropdown - available statuses
    public static String[] getAvailableStatuses() {
        return new String[]{NEW, IN_PROGRESS, DONE};
    }
}