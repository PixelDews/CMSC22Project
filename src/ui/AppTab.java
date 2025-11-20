package ui;

import java.io.IOException;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;

public class AppTab extends TabPane {

	AppTab(){
		FXMLLoader logbookLoader = new FXMLLoader(getClass().getResource("/logbook_scene.fxml"));
		FXMLLoader patientLoader = new FXMLLoader(getClass().getResource("/patientsfxml.fxml"));

	    try {
		    Node logbookRoot = logbookLoader.load();
		    Node patientRoot = patientLoader.load();
		    
		    Tab tabStaff = new Tab("Staff");
		    Tab tabPatient = new Tab("Patient");
		    Tab tabLabExs = new Tab("Lab Exams");
		    Tab tabLabReqs = new Tab("Lab Requests");
		    Tab tabLogbook = new Tab("Logbook");

		    tabLogbook.setContent(logbookRoot);
		    tabPatient.setContent(patientRoot);
		    
		    tabStaff.setClosable(false);
		    tabPatient.setClosable(false);
		    tabLabExs.setClosable(false);
		    tabLabReqs.setClosable(false);
		    tabLogbook.setClosable(false);
		    
		    tabStaff.setContent(getClip());

		    // Create toolbar and add buttons
		    this.getTabs().addAll(tabStaff, tabPatient, tabLabExs, tabLabReqs, tabLogbook);

		} catch (IOException e) {
			e.printStackTrace();
		}
	    
	    
	}
}
