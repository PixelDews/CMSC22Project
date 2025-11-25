package ui;

import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import javafx.application.*;

public class MainApp extends Application {
	
    	
	public void start(Stage primaryStage) {
		try
		{		
			
			AppTab appTab = new AppTab();
            BorderPane root = new BorderPane();
            root.setTop(appTab);
            
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/application.css").toExternalForm());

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

 

}
