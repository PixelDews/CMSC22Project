package ui;

import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.util.ArrayList;

import hospital.Hospital;
import hospital.Log;
import hospital.LogBook;
import javafx.application.*;

public class MainApp extends Application {
	
	@Override
	public void start(Stage primaryStage) {
		try
		{		
			
			AppTab appTab = new AppTab();
            BorderPane root = new BorderPane();
            root.setTop(appTab);
            
            StaffScene staffController = appTab.getStaffController();
            PatientScene patientController = appTab.getPatientController();
            LabRequestScene labRequestController = appTab.getLabRequestController(); //Get lab request controller (Added by Dylan)

            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/application.css").toExternalForm());

            LogBook logBook = new LogBook();
            Hospital hospital = new Hospital("Mylah's Hospital", logBook);
            
            staffController.setHospital(hospital);
            patientController.setHospital(hospital);
            labRequestController.setHospital(hospital); // Sets hospital for lab request scene (Added by Dylan) 

            primaryStage.setTitle("Hospital Laboratory Logger");
            primaryStage.setScene(scene);
            primaryStage.sizeToScene(); 
            primaryStage.setResizable(false);
            primaryStage.centerOnScreen(); 
            primaryStage.show();

		}
		catch(Exception e) 
		{
			e.printStackTrace();
		}
	}

    public static void main(String[] args) {
        launch(args);
    }
    
}