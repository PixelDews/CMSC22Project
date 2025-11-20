package ui;

import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;

public class AppTab extends TabPane {

	AppTab(){
	    Tab tabStaff = new Tab("Staff");
	    Tab tabPatient = new Tab("Patient");
	    Tab tabLabExs = new Tab("Lab Exams");
	    Tab tabLabReqs = new Tab("Lab Requests");
	    Tab tabLogbook = new Tab("Logbook");

	    tabStaff.setClosable(false);
	    tabPatient.setClosable(false);
	    tabLabExs.setClosable(false);
	    tabLabReqs.setClosable(false);
	    tabLogbook.setClosable(false);
	    
	    // Create toolbar and add buttons
	    this.getTabs().addAll(tabStaff, tabPatient, tabLabExs, tabLabReqs, tabLogbook);
	}
}
