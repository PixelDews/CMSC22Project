package ui;

import java.util.ArrayList;

import hospital.*;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import utils.Search;

public class Main extends Application {
    public static void main(String[] args) {
//        
//        LogBook logBook = new LogBook();
//        Hospital hospital = new Hospital("City Hospital", logBook);
//        Staff drSmith = new Staff("Dr. Smith", Staff.PATHOLOGIST);
//        Staff medTech = new Staff("Jane Doe", Staff.MEDTECH);
//        Staff clerk = new Staff("John Clark", Staff.CLERK);
//        
//        hospital.addStaff(drSmith);
//        hospital.addStaff(medTech);
//        hospital.addStaff(clerk);
//        
//        Patient patient1 = new Patient("John Doe", "1985-07-20", Patient.MALE);
//        patient1.setNotes("No known allergies");
//        
//        Patient patient2 = new Patient("Mary Jane", "1990-09-15", Patient.FEMALE);
//        patient2.setNotes("Asthmatic");
//        
//        hospital.addPatient(patient1);
//        hospital.addPatient(patient2);
//        
//        // requested but not ordered
//        LabExam exam1 = hospital.requestLabExam(LabExam.PCR, drSmith, patient1);
//        
//        // ordered but not assigned
//        hospital.orderLabExam(exam1);
//        
//        // assigned but not completed
//        ArrayList<Staff> toBeAssigned = new ArrayList<>(Arrays.asList(medTech, clerk));
//        hospital.assignLabExam(exam1, toBeAssigned);
//                
//        // Check pending exams for patient1
//        ArrayList<LabExam> pendingExams = patient1.getPendingExams();
//        System.out.println("Pending Exams for " + patient1.getName() + ": " + pendingExams.size());
//
//        // update a patient's status and notes
//        patient1.setStatus("Updated allergies: Pollen");
//        patient1.setNotes("Discharged");
//        hospital.logAction(Log.SYSTEM, Log.PATIENT, "Updated patient: " + patient1.getName(), hospital.getCurrentTimestamp());
//
//        // staff delete (not allowed for staff with active assignments)
//        hospital.deleteStaff(clerk); // This should not delete clerk as they have active lab exams
//
//        //Delete patient if no pending lab exams
//        hospital.deletePatient(patient1);
//
//        hospital.completeLabExam(exam1);
//        
//        hospital.deletePatient(patient1);
//
//        // Search
//        ArrayList<Staff> foundStaff = Search.searchAllStaff("Dr. Smith", hospital.getStaffList());
//        System.out.println("Search Results for staff (Dr. Smith): " + foundStaff.size());
//
//        ArrayList<Log> logs = Search.searchAllLogs("Added", logBook.getLogs());
//        System.out.println("Logs containing 'Added': " + logs.size());
//        exportLogsToTextFile(logBook.getLogs());
//        displayLogs(logBook.getLogs());
    	
    	launch(args);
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

    
    // UPDATES HERE
    @Override
    public void start(Stage primaryStage) throws Exception {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/StaffScene.fxml"));
            BorderPane root = loader.load();
            Scene scene = new Scene(root);
//            scene.getStylesheets().add(getClass().getResource("application.css").toExternalForm());

//            LogBook logBook = new LogBook();
//            Hospital hospital = new Hospital("Mylah's Hospital", logBook);
//
//            StaffScene staffScene = new StaffScene(primaryStage, hospital);
            primaryStage.setTitle("Hospital Laboratory Logger");
            primaryStage.sizeToScene();        // Make window fit scene
            primaryStage.setResizable(false);
//            primaryStage.setScene(staffScene.getScene());
            primaryStage.setScene(scene);
            primaryStage.show();
            
        } catch(Exception e) {
            e.printStackTrace();
        }
    }
}
