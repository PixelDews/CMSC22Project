package hospital;

import java.time.LocalDateTime;

public class LabRequest {

    private String requestId;        //Unique ID of the request
    private String patientId;        //ID of the patient requesting the exam
    private String examType;         //Type of laboratory test (CBC, Urinalysis, etc.)
    private String orderingPhysician;
    private String assignedStaffId;  //ID of staff currently handling the request
    private String status;           //new, in progress, done, cancelled
    private LocalDateTime timestamp; //When the request was created
    private String remarks;          //Notes or comments

    
    //Constructors
    public LabRequest(String requestId, String patientId, String examType, String orderingPhysician) {
        this.requestId = requestId;
        this.patientId = patientId;
        this.examType = examType;
        this.orderingPhysician = orderingPhysician;
        this.status = "new";              
        this.timestamp = LocalDateTime.now();
        this.remarks = "";
        this.assignedStaffId = null; 
        
    }//End of LabReques Constructor

    //Getters
    public String getRequestId() { return requestId; }
    public String getPatientId() { return patientId; }
    public String getExamType() { return examType; }
    public String getOrderingPhysician() { return orderingPhysician; }
    public String getAssignedStaffId() { return assignedStaffId; }
    public String getStatus() { return status; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getRemarks() { return remarks; }

    //Setters
    public void setAssignedStaffId(String assignedStaffId) { this.assignedStaffId = assignedStaffId; }
    public void setStatus(String status) { this.status = status; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    //Utility Method
    @Override
    public String toString() {
        return requestId + "," + patientId + "," + examType + "," + orderingPhysician + "," + assignedStaffId + "," + status + "," + timestamp + "," + remarks;
    }

}//End of LabRequest Class

