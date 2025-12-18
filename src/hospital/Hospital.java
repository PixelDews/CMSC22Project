package hospital;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Date;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import ui.LogbookScene;

public class Hospital implements Serializable {
    public static String USERNAME_LOGIN="group5";
    public static String PASSWORD_LOGIN="msmylah!";

	private String name;
    private ArrayList<Staff> staffList;
    private ArrayList<Patient> patientList;
    private ArrayList<LabExam> labExams;  // Add a list to hold all LabExams
    private LogBook logBook; // Add LogBook to manage logs
    private ArrayList<LabRequest> labRequests; // Stores all lab requests (Added by Dylan)
    
    private int nextStaffID = 0;
    private int nextPatientID = 0;
    private int nextLabExamID = 0;
    // ADDED: track LabRequest IDs per Hospital
    private int nextLabRequestID = 0;
    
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
        staff.setID("STF-" + (++nextStaffID));
        staff.setHospital(this);
        this.logBook.addToLogbook(Log.SYSTEM, Log.STAFF, "Added staff: " + staff.getName());
    }

    public void deleteStaff(Staff staff) {
        if(staff.getStatus().equals(Staff.ACTIVE)) return;  // cannot remove active staff
        staffList.remove(staff);
        this.logBook.addToLogbook(Log.SYSTEM, Log.STAFF, "Deleted staff: " + staff.getName());
    }

    public void addPatient(Patient patient) {
        patientList.add(patient);
        patient.setHospital(this);
        patient.setID("PAT-" + (++nextPatientID));
        this.logBook.addToLogbook(Log.SYSTEM, Log.PATIENT, "Added patient: " + patient.getName());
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
        this.logBook.addToLogbook(Log.SYSTEM, Log.PATIENT, "Deleted patient: " + patient.getName());
    }
    

    public LabExam requestLabExam(String type, Staff physician, Patient patient) {
    	LabExam labExam = new LabExam(++nextLabExamID, type, physician, patient);  // UPDATED: increment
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
    	        this.logBook.addToLogbook(Log.SYSTEM, "Lab Exam", "Ordered lab exam: " + exam.getID());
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
    	        this.logBook.addToLogbook(Log.SYSTEM, "Lab Exam", "Assigned lab exam: " + exam.getID() + " to: " + exam.getStaff());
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
    	        this.logBook.addToLogbook(Log.SYSTEM, "Lab Exam", "Completed lab exam: " + exam.getID());

    		}
    	}
    }

    public ArrayList<LabExam> getAllLabExams() {return this.labExams;}

    // Adds a new lab request to the system (Added by Dylan)
    public void addLabRequest(LabRequest request) {
    	// ADDED: assign an ID in hospital instead of inside LabRequest
        request.setRequestId("REQ-" + (++nextLabRequestID));
        labRequests.add(request);
        this.logBook.addToLogbook(Log.SYSTEM, "Lab Request", "Added lab request: " + request.getRequestId());
    }

    // Returns all lab requests (Added by Dylan)
    public ArrayList<LabRequest> getAllLabRequests() {
        return this.labRequests;
    }

    // Removes a lab request (Added by Dylan)
    public void removeLabRequest(LabRequest request) {
        labRequests.remove(request);
        this.logBook.addToLogbook(Log.SYSTEM, "LabRequest", "Removed lab request: " + request.getRequestId());
    }


    public static String getCurrentTimestamp() {
    	
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime now = LocalDateTime.now();  
        return now.format(formatter);
    
    }
	public ArrayList<Staff> getStaffList() {return this.staffList;}
	public ArrayList<Patient> getPatientList() {return this.patientList;}
	public String getName() {return name;}

	public LogBook getLogBook() {
		return this.logBook;
	}


}
