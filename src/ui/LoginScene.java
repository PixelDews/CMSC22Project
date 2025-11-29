package ui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;

import hospital.*;

public class LoginScene {
	
	
	// FXML fields
	@FXML private TextField usernameField;
	@FXML private PasswordField passwordField;
	@FXML private Button loginBtn;
	 
	private Stage primaryStage;
	private Hospital hospital;
	 
	public LoginScene() {
		// No-arg constructor for controllers
	}
	 
	@FXML
	private void handleLogin(ActionEvent event) throws IOException {
		String username = usernameField.getText();
		String password = passwordField.getText();

		// re-initialize just in case something wrong happens
		if (username == null) {
			username = "";
		}
		if (password == null) {
			password = "";
		}

		// validate creds
		if (username.equalsIgnoreCase(Hospital.USERNAME_LOGIN) && password.equals(Hospital.PASSWORD_LOGIN)) {

			System.out.println("LOGIN SUCCESS");

			// build main app UI
			AppTab appTab = new AppTab();
			BorderPane root = new BorderPane();
            root.setTop(appTab);
            Scene appScene = new Scene(root);
            
			// get controller from AppTab and inject hospital
			StaffScene staffController = appTab.getStaffController();
			staffController.setHospital(hospital);
			
			PatientScene patientController = appTab.getPatientController();
			patientController.setHospital(hospital);
			
			LogbookScene logbookController = appTab.getLogbookController();
			logbookController.setHospital(hospital);
			logbookController.setLogBook(hospital.getLogBook());
			this.hospital.setLogBookController(logbookController);
			
			primaryStage.setTitle("Hospital Laboratory Logger");
			primaryStage.setScene(appScene);
			primaryStage.sizeToScene();
			primaryStage.setResizable(false);
			primaryStage.centerOnScreen();
			primaryStage.getIcons().add(new Image("file:resources/images/2.png"));
			primaryStage.show();

			// load welcome scene
			FXMLLoader welcomeLoader = new FXMLLoader(getClass().getResource("/welcome_scene.fxml"));
            Parent welcomeRoot = welcomeLoader.load();
            // show welcome scene on top of app tab
            Stage welcomeStage = new Stage();
            welcomeStage.setTitle("Welcome");
            Scene welcomeScene = new Scene(welcomeRoot);
            welcomeStage.setScene(welcomeScene);
            welcomeStage.setResizable(false);
            welcomeStage.centerOnScreen();
            welcomeStage.getIcons().add(new Image("file:resources/images/2.png"));
            welcomeStage.showAndWait();
            
			} else {
				System.out.println("LOGIN FAILED");
	            showAlert(Alert.AlertType.WARNING, "Invalid Credentials", "Invalid username or password. Try again.");
			}
		}
 
	@FXML
	private void initialize() throws IOException {
		// when user presses enter, trigger login
	    loginBtn.setDefaultButton(true);

	    // if user presses Enter in username field, trigger login
	    usernameField.setOnAction(e -> loginBtn.fire());

	    // orif user presses Enter in password field, trigger login
	    passwordField.setOnAction(e -> loginBtn.fire());
	} 
	
	private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
	 
	// setters
	public void setPrimaryStage(Stage stage) {
		this.primaryStage = stage;
    }
    public void setHospital(Hospital hospital) {
		this.hospital = hospital;
    }
}
