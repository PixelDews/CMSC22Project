package ui;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import javafx.application.*;
import javafx.fxml.FXMLLoader;
import javafx.scene.text.Font;

import java.nio.file.Path;
import java.nio.file.Paths;

import utils.ReadWrite;
import hospital.Hospital;
import hospital.LogBook;

public class MainApp extends Application {
	
	Path savePath = Paths.get("save_data/hospital.dat");
	Hospital hospital;
	
	@Override
	public void start(Stage primaryStage) {
		
		try
		{	
			Font.loadFont(getClass().getResourceAsStream("/fonts/Poppins-Regular.ttf"), 14);
			Font.loadFont(getClass().getResourceAsStream("/fonts/Poppins-Bold.ttf"), 14);
			Font.loadFont(getClass().getResourceAsStream("/fonts/Poppins-BoldItalic.ttf"), 14);

			AppTab appTab = new AppTab();
            LogBook logBook;

	        if (java.nio.file.Files.exists(savePath)) {
	            System.out.println("Loading hospital data...");
	            this.hospital = ReadWrite.loadHospital(savePath);
	        } else {
	            System.out.println("No save file found — creating new hospital.");
	            this.hospital = new Hospital("Mylah's Hospital", new LogBook());
	        }
            logBook = this.hospital.getLogBook();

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
            LabExamScene labExamController = appTab.getLabExamController();   // ADDED
            LogbookScene logBookController = appTab.getLogbookController();
            
            Scene scene = new Scene(loginRoot);
            scene.getStylesheets().add(getClass().getResource("/application.css").toExternalForm());
            
            staffController.setHospital(hospital);
            patientController.setHospital(hospital);
            labRequestController.setHospital(hospital); // Sets hospital for lab request scene (Added by Dylan) 
            logBookController.setHospital(hospital);
            labExamController.setHospital(hospital);  // ADDED
			logBookController.setLogBook(logBook);
			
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
	
	@Override
	public void stop() {
	    System.out.println("Saving data before exit...");

	    try {
	    	ReadWrite.saveHospital(this.hospital, savePath);
	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	}
	
	
    public static void main(String[] args) {
        launch(args);
    }
    
}