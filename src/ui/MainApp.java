package ui;

import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import hospital.Hospital;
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
            
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/application.css").toExternalForm());

            LogBook logBook = new LogBook();
            Hospital hospital = new Hospital("Mylah's Hospital", logBook);
            
            staffController.setHospital(hospital);
            
            primaryStage.setTitle("Hospital Laboratory Logger");
            primaryStage.setScene(scene);
            primaryStage.sizeToScene();        // Make window fit scene
            primaryStage.setResizable(false);
            primaryStage.centerOnScreen();     // Center the window on the screen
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
