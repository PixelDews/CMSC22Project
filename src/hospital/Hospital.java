package hospital;

import java.util.ArrayList;
import java.util.Date;

import ui.LogbookScene;

public class Hospital {
    private String name;
    private ArrayList<Staff> staffList;
    private ArrayList<Patient> patientList;
    private ArrayList<LabExam> labExams;  // Add a list to hold all LabExams
    private LogBook logBook; // Add LogBook to manage logs
    private ArrayList<LabRequest> labRequests; // Stores all lab requests (Added by Dylan)

    public Hospital(String name, LogBook logBook) {
        this.name = name;
        this.staffList = new ArrayList<>();
        this.patientList = new ArrayList<>();
        this.logBook = logBook; // Initialize LogBook
        this.labExams = new ArrayList<>();  // Initialize the labExams list
        this.labRequests = new ArrayList<>(); // Initialize lab requests list (Added by Dylan)
    }

    public void addStaff(Staff staff) {
        staffList.add(staff);
        staff.setHospital(this);
        this.logBookController.addLog(Log.SYSTEM, Log.STAFF, "Added staff: " + staff.getName());
    }

    public void deleteStaff(Staff staff) {
        if(staff.getStatus().equals(Staff.ACTIVE)) return;  // cannot remove active staff
        staffList.remove(staff);
        this.logBookController.addLog(Log.SYSTEM, Log.STAFF, "Deleted staff: " + staff.getName());
    }

    public void addPatient(Patient patient) {
        patientList.add(patient);
        patient.setHospital(this);
        this.logBookController.addLog(Log.SYSTEM, Log.PATIENT, "Added patient: " + patient.getName());
    }

    public void deletePatient(Patient patient) {
        // Check if the patient has any pending lab exams
        boolean hasPendingExams = false;
        for (LabExam exam : patient.getPendingExams()) {
        	// if exam is anything but completed or cancelled
            if (!exam.getStatus().equals(LabExam.COMPLETED) || !exam.getStatus().equals(LabExam.CANCELLED)) {
                hasPendingExams = true;
                break;
            }
        }
        // Don't delete if there are pending exams
        if (hasPendingExams) {
            System.out.println("Cannot delete patient with pending exams.");
            return; 
        }

        patientList.remove(patient);
        this.logBookController.addLog(Log.SYSTEM, Log.PATIENT, "Deleted patient: " + patient.getName());
    }
    

    public LabExam requestLabExam(String type, Staff physician, Patient patient) {
    	LabExam labExam = new LabExam(type, physician, patient);
    	labExam.setDate_Requested(getCurrentTimestamp());
        labExam.setHospital(this);
        labExams.add(labExam);
        return labExam;
    }
    
    public void orderLabExam(LabExam labExam) {
    	for(LabExam exam: this.labExams) {
    		if(labExam == exam) {
    			exam.setStatus(LabExam.ORDERED);
    			exam.getPatient().addPendingExam(labExam);
    			return;
    		}
    	}
    }
    
    public void assignLabExam(LabExam labExam, Staff staff) {
    	
    	for(LabExam exam: this.labExams) {
    		if(labExam == exam) {
    			exam.setStatus(LabExam.IN_PROGRESS);
    			staff.setAssignment(labExam);
    			staff.setStatus(Staff.ACTIVE);
    	    	exam.setStaff(staff);
    		}
    	}
    }
    
    public void completeLabExam(LabExam labExam) {
    	for(LabExam exam: this.labExams) {
    		if(labExam == exam) {
    			exam.setStatus(LabExam.COMPLETED);
    			exam.getPatient().removePendingExam(labExam);
    			exam.getStaff().setAssignment(null);
    			exam.getStaff().setStatus(Staff.INACTIVE);
    			exam.setStaff(null);
    			exam.setPhysician(null);
    		}
    	}
    }
    
 // Returns all lab exams in the hospital
    public ArrayList<LabExam> getLabExams() {
        return this.labExams;
    }

    // Adds a new LabExam (so the LabRequestScene add works) (Added by Dylan)
    public void addLabExam(LabExam exam) {
        exam.setHospital(this);
        labExams.add(exam);
    }

    // Removes a LabExam (so the LabRequestScene delete works) (Added bu Dylan)
    public void removeLabExam(LabExam exam) {
        labExams.remove(exam);
    }

    public ArrayList<LabExam> getAllLabExams() {return this.labExams;}

    // Adds a new lab request to the system (Added by Dylan)
    public void addLabRequest(LabRequest request) {
        labRequests.add(request);
        logAction(Log.SYSTEM, "LabRequest", "Added lab request: " + request.getRequestId(), getCurrentTimestamp());
    }

    // Returns all lab requests (Added by Dylan)
    public ArrayList<LabRequest> getAllLabRequests() {
        return this.labRequests;
    }

    // Removes a lab request (Added by Dylan)
    public void removeLabRequest(LabRequest request) {
        labRequests.remove(request);
        logAction(Log.SYSTEM, "LabRequest", "Removed lab request: " + request.getRequestId(), getCurrentTimestamp());
    }

    public void logAction(String action, String tag, String message, String timestamp) {
        logBook.addToLogbook(action, tag, message, timestamp);
    }
    
    public static String getCurrentTimestamp() {Date date = new Date(); return date.toString();}
	public ArrayList<Staff> getStaffList() {return this.staffList;}
	public ArrayList<Patient> getPatientList() {return this.patientList;}
	public String getName() {return name;}

}
