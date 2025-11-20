package ui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.ToolBar;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import javafx.application.*;

public class MainApp extends Application {
	
    	
	public void start(Stage primaryStage) {
		try
		{		
			
			AppTab appTab = new AppTab();
			FXMLLoader loader = new FXMLLoader(getClass().getResource("/logbook_scene.fxml"));
            BorderPane root = loader.load();
            root.setTop(appTab);
            
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/application.css").toExternalForm());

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

 

}
