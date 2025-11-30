package ui;

import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import javafx.application.Application;

import hospital.Hospital;
import hospital.LogBook;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            // --- Initialize AppTab ---
            AppTab appTab = new AppTab();
            BorderPane root = new BorderPane();
            root.setTop(appTab);

            // --- Get controllers ---
            StaffScene staffController = appTab.getStaffController();
            PatientScene patientController = appTab.getPatientController();
            LabRequestScene labRequestController = appTab.getLabRequestController(); // <-- added

            // --- Create scene ---
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/application.css").toExternalForm());

            // --- Initialize hospital ---
            LogBook logBook = new LogBook();
            Hospital hospital = new Hospital("Mylah's Hospital", logBook);

            // --- Pass hospital to controllers ---
            staffController.setHospital(hospital);
            patientController.setHospital(hospital);
            labRequestController.setHospital(hospital); // <-- added

            // --- Setup primary stage ---
            primaryStage.setTitle("Hospital Laboratory Logger");
            primaryStage.setScene(scene);
            primaryStage.sizeToScene();
            primaryStage.setResizable(false);
            primaryStage.centerOnScreen();
            primaryStage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
