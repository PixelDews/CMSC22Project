package ui;

import java.io.IOException;

import hospital.Hospital;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;

public class WelcomeScene {

    @FXML private Button continueBtn;
    @FXML private Button creditsBtn;
    @FXML private Button aboutBtn;

    private Stage primaryStage;  // set by LoginScene
    private Hospital hospital;  // same Hospital instance

    public WelcomeScene() {
        // no-arg ctor
    }

    @FXML
    private void initialize() {
        // go to Continue upon Enter
        if (continueBtn != null) {
            continueBtn.setDefaultButton(true);
        }
    }

    // called from LoginScene after loading welcome_scene.fxml
    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    public void setHospital(Hospital hospital) {
        this.hospital = hospital;
    }

    // ---------button handlers---------

    @FXML
    private void handleContinue() {
        // just go to main; MainScene.initialize() will show Home by default
        openMainAndShow(null);
    }

    @FXML
    private void handleAbout() {
        // jump to main and immediately switch to About page
        openMainAndShow("about");
    }

    @FXML
    private void handleCredits() {
        // jump to main and immediately switch to Credits page
        openMainAndShow("credits");
    }

    // ---------helpers---------

    private void openMainAndShow(String target) {
        if (primaryStage == null) {
            System.err.println("WelcomeScene: primaryStage not set!");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/main_scene.fxml"));
            Parent root = loader.load();

            // wire hospital into MainScene
            MainScene mainController = loader.getController();
            mainController.setHospital(hospital);

            Scene mainScene = new Scene(root);
            primaryStage.setScene(mainScene);
            primaryStage.centerOnScreen();

            // now tell MainScene which page to show (optional)
            if ("about".equalsIgnoreCase(target)) {
                mainController.showAbout();
            } else if ("credits".equalsIgnoreCase(target)) {
                mainController.showCredits();
            } else if ("management".equalsIgnoreCase(target)) {
                mainController.showManagement();
            }
            // if target == null, MainScene.initialize() already called showHome()

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
