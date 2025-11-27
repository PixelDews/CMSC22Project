package ui;

import java.io.IOException;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class WelcomeScene {
	
	// FXML fields
	@FXML private Button continueBtn;
	@FXML private Button creditsBtn;
	@FXML private Button aboutBtn;
	
	public WelcomeScene() {
		// No-arg constructor for FXML controllers
	}
	
	public void initialize() {
		// TODO
	}

	// FXML implementations
	@FXML
	private void handleContinue() {
		// close welcome scene
		Stage stage = (Stage) continueBtn.getScene().getWindow();
        stage.close();
	}
	
	@FXML
	private void handleCredits() {
		// show Credits stage
		openChildWindow("/credits_scene.fxml", "Credits");
	}
	
	@FXML
	private void handleAbout() {
		// show About stag
		openChildWindow("/about_scene.fxml", "About");
	}
	
	// helper to open a small modal window on top of the welcome stage
	private void openChildWindow(String fxmlPath, String title) {
    	try {
    		
    		// get fxml scene
        	FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
        	Parent root = loader.load();
        	
        	// get main window (welcome) then create a new child window off of it
        	Stage parentStage = (Stage) continueBtn.getScene().getWindow();
        	Stage childStage = new Stage();
        	childStage.setTitle(title);
            childStage.initOwner(parentStage);
        	childStage.initModality(Modality.WINDOW_MODAL);  // block welcome until closed
        	
        	// show child window
        	childStage.setScene(new Scene(root));
        	childStage.setResizable(false);
        	childStage.centerOnScreen();
        	childStage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
	
}
