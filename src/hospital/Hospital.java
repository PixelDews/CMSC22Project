package hospital;

import java.util.ArrayList;

public class Hospital {
    private String name;
    private ArrayList<Staff> staffList;
    private ArrayList<Patient> patientList;
    private ArrayList<LabExam> labExams;  // Add a list to hold all LabExams
    private LogBook logBook; // Add LogBook to manage logs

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
        logAction("Staff Added", "STAFF", "Added staff: " + staff.getName(), getCurrentTimestamp());
    }

    public void deleteStaff(Staff staff) {
        if(staff.getStatus().equals(Staff.ACTIVE)) return;
        staffList.remove(staff);
        logAction("Staff Deleted", "STAFF", "Deleted staff: " + staff.getName(), getCurrentTimestamp());
    }

    public void addPatient(Patient patient) {
        patientList.add(patient);
        patient.setHospital(this);
        logAction("Patient Added", "PATIENT", "Added patient: " + patient.getName(), getCurrentTimestamp());
    }

    public void deletePatient(Patient patient) {
        // Check if the patient has any pending lab exams (i.e., status is not completed or cancelled)
        boolean hasPendingExams = false;
        for (LabExam exam : patient.getPendingLabExams(patient)) {
            if (!exam.getStatus().equals(LabExam.COMPLETED) && !exam.getStatus().equals(LabExam.CANCELLED)) {
                hasPendingExams = true;
                break;
            }
        }
        if (hasPendingExams) {
            System.out.println("Cannot delete patient with pending exams.");
            return; // Don't delete if there are pending exams
        }

        patientList.remove(patient);
        logAction("Patient Deleted", "PATIENT", "Deleted patient: " + patient.getName(), getCurrentTimestamp());
    }
    
    public void addLabExam(LabExam labExam) {
        labExams.add(labExam);
        labExam.setHospital(this);  //set the exam with this hospital
    }

    public ArrayList<LabExam> getAllLabExams() {
        return this.labExams;  //return all lab exams
    }


    public void logAction(String action, String tag, String message, String timestamp) {
        logBook.addToLogbook(action, tag, message, timestamp);
    }

    public String getCurrentTimestamp() {
        return java.time.LocalDateTime.now().toString();
    }

	public ArrayList<Staff> getStaffList() {
		return this.staffList;
	}
}
