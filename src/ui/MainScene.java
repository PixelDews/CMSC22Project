package ui;

import hospital.Hospital;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;

import java.io.IOException;

public class MainScene {

    @FXML private StackPane contentPane;  // center area where pages go
    @FXML private Button homeBtn;
    @FXML private Button managementBtn;
    @FXML private Button aboutBtn;
    @FXML private Button creditsBtn;

    private Hospital hospital;

    // reference roots so we don't reload every time
    private Parent homeRoot;
    private Parent managementRoot;
    private Parent aboutRoot;
    private Parent creditsRoot;
    
    private DashboardScene dashboardController;

    public void setHospital(Hospital hospital) {
        this.hospital = hospital;
        this.dashboardController.setHospital(hospital);
        preloadManagement();

        // attach to contentpane but keep it hidden by default
        if (managementRoot != null && !contentPane.getChildren().contains(managementRoot)) {
            contentPane.getChildren().add(managementRoot);
            managementRoot.setVisible(false);
            managementRoot.setManaged(false);
        }
    }
    
    // pre-build Management so upon first click it instantly loads
    private void preloadManagement() {
        if (managementRoot != null) {
        	return;
        }

        try {
        	
            AppTab appTab = new AppTab();
            
            // for staff
            StaffScene staffController = appTab.getStaffController();
            if (staffController != null) {
                staffController.setHospital(hospital);
            }
            
            // for patient
            PatientScene patientController = appTab.getPatientController();
            if (patientController != null) {
                patientController.setHospital(hospital);
            }
            
            // for logbook
            LogbookScene logbookController = appTab.getLogbookController();
            if (logbookController != null) {
                logbookController.setHospital(hospital);  
                logbookController.setLogBook(hospital.getLogBook());
            }
            
            // for lab exams
            LabExamScene labExamController = appTab.getLabExamController();
            if (labExamController != null) {
                labExamController.setHospital(hospital);
            }
            
            // for lab requests
            LabRequestScene labRequestController = appTab.getLabRequestController();
            if (labRequestController != null) {
            	labRequestController.setHospital(hospital);
            }

            BorderPane pane = new BorderPane();
            pane.setTop(appTab);
            managementRoot = pane;

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void initialize() {
        try {
            if (homeRoot == null) {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/dashboard_scene.fxml"));
                homeRoot = loader.load();
                this.dashboardController = loader.getController();
                this.dashboardController.refreshDashboard();
            }

            // attach home once
            if (!contentPane.getChildren().contains(homeRoot)) {
                contentPane.getChildren().add(homeRoot);
            }
            
            String css = getClass().getResource("/tabs.css").toExternalForm();
            contentPane.getStylesheets().add(css);

            // start on Home
            showHome();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // -----------------NAVIGATION-----------------

    private void showOnly(Parent rootToShow) {
        for (Parent p : new Parent[]{homeRoot, managementRoot, aboutRoot, creditsRoot}) {
            if (p == null) continue;
            p.setVisible(p == rootToShow);
            p.setManaged(p == rootToShow);
            if (p == rootToShow) {
                p.toFront();
            }
        }
    }

    @FXML
    public void showHome() {
        // aboutRoot/creditsRoot might still be null; that’s fine
        if (homeRoot == null) return;
        showOnly(homeRoot);
        resetDefaultButtons();
        homeBtn.setDefaultButton(true);
        setActiveButton(homeBtn);
        this.dashboardController.refreshDashboard();
    }

    @FXML
    public void showManagement() {
        if (managementRoot == null) {
            preloadManagement();
            if (!contentPane.getChildren().contains(managementRoot)) {
                contentPane.getChildren().add(managementRoot);
            }
        }
        showOnly(managementRoot);
        resetDefaultButtons();
        managementBtn.setDefaultButton(true);
        setActiveButton(managementBtn);
    }

    @FXML
    public void showAbout() {
        try {
            if (aboutRoot == null) {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/about_scene.fxml"));
                aboutRoot = loader.load();
                contentPane.getChildren().add(aboutRoot);
            }
            showOnly(aboutRoot);
            resetDefaultButtons();
            aboutBtn.setDefaultButton(true);
            setActiveButton(aboutBtn);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void showCredits() {
        try {
            if (creditsRoot == null) {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/credits_scene.fxml"));
                creditsRoot = loader.load();
                contentPane.getChildren().add(creditsRoot);
            }
            showOnly(creditsRoot);
            resetDefaultButtons();
            creditsBtn.setDefaultButton(true);
            setActiveButton(creditsBtn);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    
    // UTILS HERE:
    private void resetDefaultButtons() {
        homeBtn.setDefaultButton(false);
        managementBtn.setDefaultButton(false);
        aboutBtn.setDefaultButton(false);
        creditsBtn.setDefaultButton(false);
    }

    // getters
    public Button getHomeBtn()  { return homeBtn; }
    public Button getManagementBtn()  { return managementBtn; }
    public Button getAboutBtn()  { return aboutBtn; }
    public Button getCreditsBtn()  { return creditsBtn; }
    
    private void setActiveButton(Button activeBtn) {
        Button[] buttons = { homeBtn, managementBtn, aboutBtn, creditsBtn };

        for (Button btn : buttons) {
            btn.getStyleClass().remove("active"); // remove active from all
        }

        activeBtn.getStyleClass().add("active"); // add active to the clicked button
    }
}
