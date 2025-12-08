package ui;

import java.io.IOException;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;

public class AppTab extends TabPane {
	
	private StaffScene staffController; 
	private PatientScene patientController;
	private LogbookScene logbookController;
	private LabRequestScene labRequestController;  //Added Lab Request scene controller
	private LabExamScene labExamController;
	
	AppTab(){
		
	    try {
	    	
	    	FXMLLoader logbookLoader = new FXMLLoader(getClass().getResource("/logbook_scene.fxml"));
			FXMLLoader patientLoader = new FXMLLoader(getClass().getResource("/patients_scene.fxml"));
			FXMLLoader staffLoader = new FXMLLoader(getClass().getResource("/staff_scene.fxml"));
			FXMLLoader labExamLoader = new FXMLLoader(getClass().getResource("/labexam_scene.fxml"));
			FXMLLoader labRequestLoader = new FXMLLoader(getClass().getResource("/labrequest_scene.fxml"));
			
		    Node logbookRoot = logbookLoader.load();
		    Node patientRoot = patientLoader.load();
		    Node staffRoot = staffLoader.load();
		    Node labExamRoot = labExamLoader.load();
		    Node labRequestRoot = labRequestLoader.load();
		    
		    this.staffController = staffLoader.getController();
		    this.patientController = patientLoader.getController();
		    this.patientController.setAppTab(this); // Set AppTab reference in PatientScene (Added by Dylan)
		    this.labRequestController = labRequestLoader.getController(); // Gets lab request controller (Added by Dylan)
		    this.logbookController = logbookLoader.getController();
		    this.labExamController = labExamLoader.getController();  // ADDED: wire lab exam controller
		    
		    Tab tabStaff = new Tab("Staff");
		    Tab tabPatient = new Tab("Patient");
		    Tab tabLabExs = new Tab("Lab Exams");
		    Tab tabLabReqs = new Tab("Lab Requests");
		    Tab tabLogbook = new Tab("Logbook");

		    tabLogbook.setContent(logbookRoot);
		    tabPatient.setContent(patientRoot);
		    tabStaff.setContent(staffRoot);
		    tabLabExs.setContent(labExamRoot);
		    tabLabReqs.setContent(labRequestRoot);

		    tabStaff.setClosable(false);
		    tabPatient.setClosable(false);
		    tabLabExs.setClosable(false);
		    tabLabReqs.setClosable(false);
		    tabLogbook.setClosable(false);
		    
		    this.getTabs().addAll(tabStaff, tabPatient, tabLabExs, tabLabReqs, tabLogbook);
		    this.getStylesheets().add(getClass().getResource("/application.css").toExternalForm());
		    
		    // ADDED: refresh combos whenever labexams tab is selected
		    tabLabExs.setOnSelectionChanged(event -> {
		        if (tabLabExs.isSelected() && labExamController != null) {
		            labExamController.refreshStaffCombos();
		        }
		    });
		    
		    // ADDED: refresh combos whenever labrequests tab is selected
		    tabLabReqs.setOnSelectionChanged(event -> {
		        if (tabLabReqs.isSelected() && labRequestController != null) {
		            labRequestController.refreshData();   // updates its patient/staff combos + table
		        }
		    });
		    
		    // ADDED: refresh combos whenever logbook tab is selected
		    tabLogbook.setOnSelectionChanged(event -> {
		        if (tabLogbook.isSelected() && logbookController != null) {
		            logbookController.refreshComboBox();   // updates its patient/staff combos + table
		        }
		    });
		    
		    // ADDED: refresh combos whenever patients tab is selected
		    tabPatient.setOnSelectionChanged(event -> {
		        if (tabPatient.isSelected() && patientController != null) {
		            patientController.refreshPendingColumn();   // updates its has pending column
		        }
		    });


		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	// setters and getters
	public StaffScene getStaffController() { return this.staffController; }
	public void setStaffController(StaffScene staffController) { this.staffController = staffController; }
	
	public PatientScene getPatientController() { return this.patientController; }
	public void setPatientController(PatientScene patientController) { this.patientController = patientController; }

	public LogbookScene getLogbookController() { return logbookController; }
	public void setLogbookController(LogbookScene logbookController) { this.logbookController = logbookController; }


	public LabRequestScene getLabRequestController() { return labRequestController; }

	public void setLabRequestController(LabRequestScene labRequestController) { this.labRequestController = labRequestController; }


	public LabExamScene getLabExamController() { return labExamController; }

	public void setLabExamController(LabExamScene labExamController) { this.labExamController = labExamController; }
	
}
