package ui;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import javafx.application.*;
import javafx.fxml.FXMLLoader;

import hospital.Hospital;
import hospital.LogBook;

public class MainApp extends Application {
	
	@Override
	public void start(Stage primaryStage) {
		
		try
		{	
			LogBook logBook = new LogBook();
			Hospital hospital = new Hospital("Mylah's Hospital", logBook);
			
			// load login scene
            FXMLLoader loginLoader = new FXMLLoader(getClass().getResource("/login_scene.fxml"));
            Parent loginRoot = loginLoader.load();

            // get controller and wire stage + hospital
            LoginScene loginController = loginLoader.getController();
            loginController.setPrimaryStage(primaryStage);
            loginController.setHospital(hospital);
            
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
            primaryStage.getIcons().add(new Image("file:resources/images/icon.png"));

		}
		catch(Exception e) {
			e.printStackTrace();
		}
	}

    public static void main(String[] args) {
        launch(args);
    }
    
}