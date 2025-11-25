package ui;

import java.io.IOException;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;

public class AppTab extends TabPane {
	
	private StaffScene staffController; 

	private StaffScene staffController;
	
	AppTab(){
<<<<<<< HEAD
=======
		FXMLLoader logbookLoader = new FXMLLoader(getClass().getResource("/logbook_scene.fxml"));
		FXMLLoader patientLoader = new FXMLLoader(getClass().getResource("/patients_scene.fxml"));
		FXMLLoader staffLoader = new FXMLLoader(getClass().getResource("/staff_scene.fxml"));		
		FXMLLoader labExamLoader = new FXMLLoader(getClass().getResource("/labexam_scene.fxml"));
		FXMLLoader labRequestLoader = new FXMLLoader(getClass().getResource("/labrequest_scene.fxml"));

        this.setStaffController(staffLoader.getController());
>>>>>>> 5c447e269e13749b769e151c1473ba466683ceac
		
	    try {
	    	
	    	FXMLLoader logbookLoader = new FXMLLoader(getClass().getResource("/logbook_scene.fxml"));
			FXMLLoader patientLoader = new FXMLLoader(getClass().getResource("/patients_scene.fxml"));
			FXMLLoader staffLoader = new FXMLLoader(getClass().getResource("/staff_scene.fxml"));

		    Node logbookRoot = logbookLoader.load();
		    Node patientRoot = patientLoader.load();
		    Node staffRoot = staffLoader.load();
		    Node labExamRoot = labExamLoader.load();
		    Node labRequestRoot = labRequestLoader.load();
		    
		    staffController = staffLoader.getController();
		    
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
		    
<<<<<<< HEAD
=======
		    // Create toolbar and add buttons
>>>>>>> 5c447e269e13749b769e151c1473ba466683ceac
		    this.getTabs().addAll(tabStaff, tabPatient, tabLabExs, tabLabReqs, tabLogbook);

		} catch (IOException e) {
			e.printStackTrace();
		}
	}
<<<<<<< HEAD
	
	 public StaffScene getStaffController() {
	        return staffController;
	    }
=======

	public StaffScene getStaffController() {
		return staffController;
	}

	public void setStaffController(StaffScene staffController) {
		this.staffController = staffController;
	}
>>>>>>> 5c447e269e13749b769e151c1473ba466683ceac
}
