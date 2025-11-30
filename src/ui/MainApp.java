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
