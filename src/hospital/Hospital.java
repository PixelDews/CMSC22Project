package hospital;

import java.util.ArrayList;

public class Hospital {
    private String name;
    private ArrayList<Staff> staffList;
    private ArrayList<Patient> patientList;
    private ArrayList<LabExam> labExams;  // Add a list to hold all LabExams
    private LogBook logBook; // Add LogBook to manage logs


	// for logins
	public static final String USERNAME_LOGIN = "a";  // temp for easy access
    public static final String PASSWORD_LOGIN = "a";
    
    public Hospital(String name, LogBook logBook) {
        this.name = name;
        this.staffList = new ArrayList<>();
        this.patientList = new ArrayList<>();
        this.logBook = logBook; // Initialize LogBook
        this.labExams = new ArrayList<>();  // Initialize the labExams list
    }

    public void addStaff(Staff staff) {
        staffList.add(staff);
        staff.setHospital(this);
        logAction(Log.SYSTEM, Log.STAFF, "Added staff: " + staff.getName(), getCurrentTimestamp());
    }

    public void deleteStaff(Staff staff) {
        if(staff.getStatus().equals(Staff.ACTIVE)) return;  // cannot remove active staff
        staffList.remove(staff);
        logAction(Log.SYSTEM, Log.STAFF, "Deleted staff: " + staff.getName(), getCurrentTimestamp());
    }

    public void addPatient(Patient patient) {
        patientList.add(patient);
        patient.setHospital(this);
        logAction(Log.SYSTEM, Log.PATIENT, "Added patient: " + patient.getName(), getCurrentTimestamp());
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
        logAction(Log.SYSTEM, Log.PATIENT, "Deleted patient: " + patient.getName(), getCurrentTimestamp());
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
    

    public ArrayList<LabExam> getAllLabExams() {return this.labExams;}

    public void logAction(String action, String tag, String message, String timestamp) {
        logBook.addToLogbook(action, tag, message, timestamp);
    }
    
    public String getCurrentTimestamp() {return java.time.LocalDateTime.now().toString();}
	public ArrayList<Staff> getStaffList() {return this.staffList;}
	public ArrayList<Patient> getPatientList() {return this.patientList;}
	public String getName() {return name;}

    public LogBook getLogBook() {
		return logBook;
	}

	public void setLogBook(LogBook logBook) {
		this.logBook = logBook;
	}
}
