package ui;

import hospital.Hospital;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.net.URL;

public class MainScene {

    @FXML private StackPane contentPane;  // center area where pages go
    @FXML private Button homeBtn;
    @FXML private Button managementBtn;
    @FXML private Button aboutBtn;
    @FXML private Button creditsBtn;
    
    @FXML private ImageView homeIcon;
    @FXML private ImageView managementIcon;
    @FXML private ImageView aboutIcon;
    @FXML private ImageView creditsIcon;

    private Hospital hospital;

    // cached roots so we don't reload every time
    private Parent homeRoot;
    private Parent managementRoot;
    private Parent aboutRoot;
    private Parent creditsRoot;

    public void setHospital(Hospital hospital) {
        this.hospital = hospital;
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
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/homepage_scene.fxml"));
                homeRoot = loader.load();
            }

            // attach home once
            if (!contentPane.getChildren().contains(homeRoot)) {
                contentPane.getChildren().add(homeRoot);
            }
            
            initializeIcons();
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
        ImageView[] icons = { homeIcon, managementIcon, aboutIcon, creditsIcon };
        String[] defaultImages = { "home_icon.png", "management_icon.png", "about_icon.png", "credits_icon.png" };
        String[] activeImages = { "home_icon-active.png", "management_icon-active.png", "about_icon-active.png", "credits_icon-active.png" };

        for (int i = 0; i < buttons.length; i++) {
            buttons[i].getStyleClass().remove("active");
            icons[i].setImage(loadImage(defaultImages[i])); // reset all to default
        }

        activeBtn.getStyleClass().add("active");

        // set active icon
        int idx = java.util.Arrays.asList(buttons).indexOf(activeBtn);
        icons[idx].setImage(loadImage(activeImages[idx]));
    }
    
    private Image loadImage(String imageName) {
        // resources/images should be in runtime classpath
        URL url = getClass().getResource("/images/" + imageName);
        if (url == null) {
            System.err.println("Image not found: " + imageName);
            return null;
        }
        return new Image(url.toExternalForm());
    }
    
    private void initializeIcons() {
        // Set default icons
        homeIcon.setImage(loadImage("home_icon.png"));
        managementIcon.setImage(loadImage("management_icon.png"));
        aboutIcon.setImage(loadImage("about_icon.png"));
        creditsIcon.setImage(loadImage("credits_icon.png"));

        // Add hover effects
        addHoverEffect(homeBtn, homeIcon, "home_icon.png", "home_icon-active.png");
        addHoverEffect(managementBtn, managementIcon, "management_icon.png", "management_icon-active.png");
        addHoverEffect(aboutBtn, aboutIcon, "about_icon.png", "about_icon-active.png");
        addHoverEffect(creditsBtn, creditsIcon, "credits_icon.png", "credits_icon-active.png");
    }
    
    private void addHoverEffect(Button btn, ImageView icon, String defaultImg, String hoverImg) {
        btn.setOnMouseEntered(e -> icon.setImage(loadImage(hoverImg)));
        btn.setOnMouseExited(e -> {
            if (btn.getStyleClass().contains("active")) {
                icon.setImage(loadImage(hoverImg)); // active icon
            } else {
                icon.setImage(loadImage(defaultImg)); // default icon
            }
        });
    }
}
