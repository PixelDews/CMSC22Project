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
            
            // show login
            Scene loginScene = new Scene(loginRoot);
            primaryStage.setScene(loginScene);
            primaryStage.setTitle("Login");
			AppTab appTab = new AppTab();
            BorderPane root = new BorderPane();
            root.setTop(appTab);
            
            StaffScene staffController = appTab.getStaffController();
            PatientScene patientController = appTab.getPatientController();
            LogbookScene logbookController = appTab.getLogbookController();
            
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/application.css").toExternalForm());

            LogBook logBook = new LogBook();
            Hospital hospital = new Hospital("Mylah's Hospital", logBook);
            
            staffController.setHospital(hospital);
            patientController.setHospital(hospital);
            logbookController.setHospital(hospital);
            logbookController.setLogBook(hospital.getLogBook());
            
            primaryStage.setTitle("Hospital Laboratory Logger");
            primaryStage.setScene(scene);
            primaryStage.sizeToScene(); 
            primaryStage.setResizable(false);
            primaryStage.centerOnScreen();
            primaryStage.show();
            primaryStage.getIcons().add(new Image("file:resources/images/2.png"));

		}
		catch(Exception e) {
			e.printStackTrace();
		}
	}

    public static void main(String[] args) {
        launch(args);
    }
    
}
