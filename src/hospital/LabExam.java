package hospital;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LabExam {
    private String id;               // Auto-generated ID
    private String requestID;        // For LabRequestScene table and text field
    private String type;
    private String dateRequested;    // Unified date field
    private Staff physician;
    private Patient patient;
    private String status;
    private Hospital hospital;
    private Staff staff;
    private String results;
    private String remarks;
    private String notes;            // Notes for user input

    private static int numOfExams = 0;

    // Status constants
    public static final String REQUESTED = "Requested";
    public static final String ORDERED = "Ordered";
    public static final String IN_PROGRESS = "In-progress";
    public static final String COMPLETED = "Completed";
    public static final String CANCELLED = "Cancelled";

    // Lab exam types
    public static final String CBC = "CBC";
    public static final String URINALYSIS = "Urinalysis";
    public static final String FBS = "FBS";
    public static final String LIPID_PROFILE = "Lipid Profile";
    public static final String PCR = "PCR";
    public static final String XRAY = "X-Ray";

    // Default constructor for creating with just type, physician, and patient
    public LabExam(String type, Staff physician, Patient patient){
        this.id = "EXAM-" + (++numOfExams);
        this.requestID = this.id;               // Default request ID
        this.type = type;
        this.physician = physician;
        this.patient = patient;
        this.status = LabExam.REQUESTED;
        this.notes = "";
        this.dateRequested = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    // --- NEW: Constructor for LabRequestScene to create fully populated entries ---
    public LabExam(String requestID, Patient patient, String type, Staff staff, String status, String notes){
        this.id = "EXAM-" + (++numOfExams);     // Auto-generated internal ID
        this.requestID = requestID;             // Set from LabRequestScene
        this.patient = patient;                 // Selected patient
        this.type = type;                       // Selected exam type
        this.staff = staff;                     // Assigned staff
        this.status = status;                   // Selected status
        this.notes = notes;                     // User input notes
        this.dateRequested = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")); // Current date/time
    }

    // --- Update exam ---
    public void updateExam(String status, String results, String remarks, Staff assignedStaff) {
        this.status = status;
        this.results = results;
        this.remarks = remarks;
        if (assignedStaff != null) {
            this.staff = assignedStaff;
        }
    }

    public void markInProgress() {
        if (this.staff != null) {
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

    // --- Validation ---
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

    // --- Getters and setters ---
    public String getID() { return id; }

    public String getRequestID() { return requestID; }
    public void setRequestID(String requestID) { this.requestID = requestID; } //Adds request ID

    public String getType() { return type; }
    public void setType(String type) { this.type = type; } //Sets exam type

    public String getDateRequested() { return dateRequested; }
    public void setDateRequested(String dateRequested) { this.dateRequested = dateRequested; }

    public Staff getPhysician() { return physician; }
    public void setPhysician(Staff physician) { this.physician = physician; }

    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; } //Sets patient

    public Staff getStaff() { return staff; }
    public void setStaff(Staff staff) { this.staff = staff; } //Sets assigned staff

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; } //Sets status

    public String getResults() { return results != null ? results : ""; }
    public void setResults(String results) { this.results = results; }

    public String getRemarks() { return remarks != null ? remarks : ""; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public String getNotes() { return notes != null ? notes : ""; }
    public void setNotes(String notes) { this.notes = notes; } //Sets notes

    public Hospital getHospital() { return hospital; }
    public void setHospital(Hospital hospital) { this.hospital = hospital; }

    // --- Utility methods ---
    public boolean isCompleted() { return COMPLETED.equals(status); }
    public boolean isCancelled() { return CANCELLED.equals(status); }
    public boolean isInProgress() { return IN_PROGRESS.equals(status); }
    public boolean isRequested() { return REQUESTED.equals(status); }
    public boolean hasStaffAssigned() { return staff != null; }
    public boolean canBeCompleted() {
        return (IN_PROGRESS.equals(status) || ORDERED.equals(status)) && hasStaffAssigned();
    }

    // --- Static methods for UI ---
    public static String[] getAvailableTypes() {
        return new String[]{CBC, URINALYSIS, FBS, LIPID_PROFILE, PCR, XRAY};
    }

    public static String[] getAvailableStatuses() {
        return new String[]{REQUESTED, ORDERED, IN_PROGRESS, COMPLETED, CANCELLED};
    }
}
