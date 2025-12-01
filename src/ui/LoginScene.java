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

			FXMLLoader loader = new FXMLLoader(getClass().getResource("/welcome_scene.fxml"));
		    Parent root = loader.load();
		    WelcomeScene welcomeController = loader.getController();
		    welcomeController.setPrimaryStage(primaryStage);
		    welcomeController.setHospital(hospital);

		    Scene welcomeScene = new Scene(root);
		    primaryStage.setScene(welcomeScene);
		    primaryStage.centerOnScreen();
		    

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

	    // or if user presses Enter in password field, trigger login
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
