package ui;

import java.util.ArrayList;

import hospital.*;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import utils.Search;

public class Main extends Application {
    public static void main(String[] args) {
    	launch(args);
    }

    // exporting logs to a text file
    private static void exportLogsToTextFile(ArrayList<Log> logs) {
        System.out.println("Exporting logs to text file (simulation):");
        for (Log log : logs) {
            System.out.println(log.getTimestamp() + " | " + log.getAuthor() + " | " + log.getTag() + " | " + log.getMessage());
        }
    }

    //display logs in the console
    private static void displayLogs(ArrayList<Log> logs) {
        System.out.println("Displaying all logs:");
        for (Log log : logs) {
            System.out.println(log.getTimestamp() + " | " + log.getAuthor() + " | " + log.getTag() + " | " + log.getMessage());
        }
    }

    
    // UPDATES HERE
    @Override
    public void start(Stage primaryStage) throws Exception {
        // Load FXML file
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/StaffScene.fxml"));
        BorderPane root = loader.load();

        // Create Hospital
        LogBook logBook = new LogBook();
        Hospital hospital = new Hospital("Mylah's Hospital", logBook);

        // Get controller and pass hospital
        StaffScene controller = loader.getController();
        controller.setHospital(hospital);

        Scene scene = new Scene(root);
        primaryStage.setTitle("Hospital Laboratory Logger");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }
}
