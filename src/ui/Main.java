package ui;

import java.util.ArrayList;
import hospital.*;
import utils.Search;

public class Main {
    public static void main(String[] args) {
        
        LogBook logBook = new LogBook();
        Hospital hospital = new Hospital("City Hospital", logBook);
        Staff drSmith = new Staff("Dr. Smith", Staff.PATHOLOGIST, Staff.ACTIVE);
        Staff medTech = new Staff("Jane Doe", Staff.MEDTECH, Staff.ACTIVE);
        Staff clerk = new Staff("John Clark", Staff.CLERK, Staff.ACTIVE);
        hospital.addStaff(drSmith);
        hospital.addStaff(medTech);
        hospital.addStaff(clerk);
        Patient patient1 = new Patient("John Doe", "1985-07-20", Patient.MALE, "No known allergies", "Active");
        Patient patient2 = new Patient("Mary Jane", "1990-09-15", Patient.FEMALE, "Asthma", "Active");
        hospital.addPatient(patient1);
        hospital.addPatient(patient2);
        
        // ordered but not completed
        LabExam exam1 = new LabExam();
        exam1.setStatus(LabExam.ORDERED);
        exam1.setOrderingPhysician(drSmith);
        hospital.addLabExam(exam1);

        // in-progress
        LabExam exam2 = new LabExam();
        exam2.setStatus(LabExam.IN_PROGRESS);
        exam2.setOrderingPhysician(drSmith);
        hospital.addLabExam(exam2);
        
        hospital.addPatient(patient1);
        hospital.addStaff(medTech);

        // Check pending exams for patient1
        ArrayList<LabExam> pendingExams = patient1.getPendingLabExams(patient1);
        System.out.println("Pending Exams for " + patient1.getName() + ": " + pendingExams.size());

        // update a patient's status and notes
        patient1.updatePatient("Updated allergies: Pollen", "Discharged");
        hospital.logAction("Patient Updated", "PATIENT", "Updated patient: " + patient1.getName(), hospital.getCurrentTimestamp());

        // staff delete (not allowed for staff with active assignments)
        hospital.deleteStaff(drSmith); // This should not delete drSmith as they have active lab exams

        //Delete patient if no pending lab exams
        hospital.deletePatient(patient1);

        // Search
        Search search = new Search();
        ArrayList<Staff> foundStaff = search.searchAllStaff("Dr. Smith", hospital.getStaffList());
        System.out.println("Search Results for staff (Dr. Smith): " + foundStaff.size());

        ArrayList<Log> logs = search.searchAllLogs("Added", logBook.getLogs());
        System.out.println("Logs containing 'Added': " + logs.size());
        exportLogsToTextFile(logBook.getLogs());
        displayLogs(logBook.getLogs());
    }

    // exporting logs to a text file
    private static void exportLogsToTextFile(ArrayList<Log> logs) {
        System.out.println("Exporting logs to text file (simulation):");
        for (Log log : logs) {
            System.out.println(log.getTimestamp() + " | " + log.getAuthor() + " | " + log.getTag() + " | " + log.getMessage());
        }
    }

    //display logs in the console
    private static void displayLogs(ArrayList<Log> logs) {
        System.out.println("Displaying all logs:");
        for (Log log : logs) {
            System.out.println(log.getTimestamp() + " | " + log.getAuthor() + " | " + log.getTag() + " | " + log.getMessage());
        }
    }
}
