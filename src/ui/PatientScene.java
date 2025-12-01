package ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.time.LocalDate;

import hospital.*;

// Controller class for the Patient Scene.
// Handles displaying, adding, updating, deleting, and searching patients.
public class PatientScene {

    private Hospital hospital;
    private AppTab appTab; // Reference to AppTab for accessing other controllers (Added by Dylan)

    @FXML private TableView<Patient> patientTable;
    @FXML private TableColumn<Patient, String> idCol;
    @FXML private TableColumn<Patient, String> nameCol;
    @FXML private TableColumn<Patient, String> dobCol;
    @FXML private TableColumn<Patient, String> sexCol;
    @FXML private TableColumn<Patient, String> notesCol;
    @FXML private TableColumn<Patient, String> statusCol;

    @FXML private TextField nameField;
    @FXML private DatePicker dobField;
    @FXML private ComboBox<String> sexCombo;
    @FXML private TextArea notesArea;

    @FXML private TextField searchField;
//    @FXML private Button searchButton;
    @FXML private Button resetButton;

    @FXML private Button addButton;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;
    
    private Patient selectedPatient = null; // Currently selected patient in the table
    private String originalName = ""; 		// Original name for change detection
    private String originalDob = "";		// Original DOB for change detection
    private String originalSex = ""; 		// Original sex for change detection
    private String originalNotes = ""; 		// Original notes for change detection

    @FXML
    private void initialize() {
        idCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getID()));
        nameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));
        dobCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDateOfBirth()));
        sexCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getSex()));
        notesCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNotes()));
        statusCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus()));
        sexCombo.getItems().addAll(Patient.MALE, Patient.FEMALE);
        
        // Placeholder texts
        searchField.setPromptText("Search by name/notes");
        nameField.setPromptText("Enter name...");
        dobField.setPromptText("Enter/select date of birth...");
        notesArea.setPromptText("Optional notes...");
        sexCombo.setPromptText("M/F");
        
        // Allow unselecting table row by clicking empty space
        patientTable.setRowFactory(tv -> {
            TableRow<Patient> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (row.isEmpty()) {
                    patientTable.getSelectionModel().clearSelection();
                }
            });
            return row;
        });

        addButton.setOnAction(e -> addPatient());
        updateButton.setOnAction(e -> updatePatient());
        deleteButton.setOnAction(e -> deletePatient());
//        searchButton.setOnAction(e -> searchPatient());
        resetButton.setOnAction(e -> { searchField.clear(); refreshTable(); });
        searchField.setOnAction(e -> searchPatient()); 	// Press Enter to search
        nameField.setOnAction(e -> addPatient()); 		// Press Enter to add

        updateButton.setDisable(true); 	// Disabled until a patient is selected and changed
        deleteButton.setDisable(true); 	// Disabled until a patient is selected

        // Enable/disable update & delete based on table selection
        patientTable.getSelectionModel().selectedItemProperty().addListener((obs, oldP, newP) -> {
        	selectedPatient = newP;
        	if (newP == null) {
        		clearFields(); // Clear fields when no selection
                updateButton.setDisable(true);
                deleteButton.setDisable(true);
            } else {
                deleteButton.setDisable(false); // Delete enabled when selected
                fillFields(newP); 				// Fill fields with selected patient
                updateButton.setDisable(true); 	// Update disabled until changes occur
            }
        });
        
        setupChangeListeners(); // Listen for input changes to enable/disable update
    }

    private void fillFields(Patient p) {
        nameField.setText(p.getName());
        try {
            dobField.setValue(LocalDate.parse(p.getDateOfBirth()));
        } catch (Exception ex) {
            dobField.setValue(null);
        }
        sexCombo.setValue(p.getSex());
        notesArea.setText(p.getNotes());
        
        // Save original values for change detection
        originalName = p.getName();
        originalDob = p.getDateOfBirth();
        originalSex = p.getSex();
        originalNotes = p.getNotes();

        updateButton.setDisable(true); // Update button disabled until changes are detected
    }

    // Set AppTab reference for accessing other controllers (Added by Dylan)
    public void setAppTab(AppTab appTab) {
        this.appTab = appTab;
    }

    public void setHospital(Hospital hospital) {
        this.hospital = hospital;
        refreshTable();
    }

    private void addPatient() {
        String name = nameField.getText().trim();

        if (name.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Missing Name", "Please enter a name.");
            return;
        }

        if (dobField.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Missing DOB", "Please select a date of birth.");
            return;
        }

        String dob = dobField.getValue().toString();
        String sex = sexCombo.getValue();
        String notes = notesArea.getText();

        // Check for duplicate patient by name
        Patient existing = null;
        for (Patient p : hospital.getPatientList()) {
            if (p.getName().equalsIgnoreCase(name)) {
                existing = p;
                break;
            }
        }

        if (existing != null) {
        	// Ask user if they want to update existing patient
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Duplicate Patient");
            alert.setHeaderText("Patient \"" + existing.getName() + "\" already exists.");
            alert.setContentText("Do you want to update this patient's info instead?");

            if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                existing.updatePatient(name, dob, sex, notes);
                refreshTable();
                patientTable.getSelectionModel().select(existing);
                refreshLabRequestScene(); // Refresh lab request scene (Added by Dylan)
                showAlert(Alert.AlertType.INFORMATION, "Updated", "Patient updated.");
            }
            return;
        }

        // Create new patient
        Patient newP = new Patient(name, dob, sex);
        newP.setNotes(notes);
        hospital.addPatient(newP);
        refreshTable();
        patientTable.getSelectionModel().select(newP);
        fillFields(newP); 
        refreshLabRequestScene(); // Refresh lab request scene after adding patient (Added by Dylan)
        showAlert(Alert.AlertType.INFORMATION, "Success", "New patient added.");
    }

    private void updatePatient() {
        Patient selected = patientTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Missing Name", "Please enter a name.");
            return;
        }

        if (dobField.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Missing DOB", "DOB is required.");
            return;
        }

        String dob = dobField.getValue().toString();
        String sex = sexCombo.getValue();
        String notes = notesArea.getText();

        // Duplicate name check (allowing same patient)
        for (Patient p : hospital.getPatientList()) {
            if (p != selected && p.getName().equalsIgnoreCase(name)) {

                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("Duplicate Patient");
                alert.setHeaderText("Another patient named \"" + p.getName() + "\" exists.");
                alert.setContentText("Update that patient with these details instead?");

                if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                    p.updatePatient(name, dob, sex, notes);
                    refreshTable();
                    patientTable.getSelectionModel().select(p);
                    refreshLabRequestScene(); // Refresh lab request scene (Added by Dylan)
                    showAlert(Alert.AlertType.INFORMATION, "Updated", "Patient updated.");
                }
                return;
            }
        }

        // Update
        selected.updatePatient(name, dob, sex, notes);
        refreshTable();
        patientTable.getSelectionModel().select(selected);
        fillFields(selected);
        refreshLabRequestScene(); // Refresh lab request scene after updating patient (Added by Dylan)
        showAlert(Alert.AlertType.INFORMATION, "Updated", "Patient updated.");
    }

    private void deletePatient() {
        Patient selected = patientTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        if (!selected.canBeDeleted()) {
            showAlert(Alert.AlertType.ERROR,
                    "Cannot Delete",
                    "This patient has pending lab exams."
            );
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete patient \"" + selected.getName() + "\"?",
                ButtonType.OK, ButtonType.CANCEL);

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK)
            return;

        selected.cleanupBeforeDeletion();
        hospital.deletePatient(selected);
        refreshTable();
        refreshLabRequestScene(); // Refresh lab request scene after deleting patient (Added by Dylan)
    }

    private void searchPatient() {
        String q = searchField.getText().trim().toLowerCase();

        if (q.isEmpty()) {
            refreshTable();
            return;
        }

        ObservableList<Patient> filtered = FXCollections.observableArrayList();

        for (Patient p : hospital.getPatientList()) {
            if (p.getID().toLowerCase().contains(q) ||
                p.getName().toLowerCase().contains(q) ||
                p.getDateOfBirth().toLowerCase().contains(q) ||
                p.getSex().toLowerCase().contains(q) ||
                p.getStatus().toLowerCase().contains(q)
            ) {
                filtered.add(p);
            }
        }

        patientTable.setItems(filtered);
    }

    private void refreshTable() {
        if (hospital == null) return;
        patientTable.setItems(FXCollections.observableArrayList(hospital.getPatientList()));
        patientTable.refresh();
    }

    private void clearFields() {
        nameField.clear();
        dobField.setValue(null);
        sexCombo.getSelectionModel().selectFirst();
        notesArea.clear();
    }

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
    
    // Sets up listeners on input fields to detect changes and enable the update button.
    private void setupChangeListeners() {
        nameField.textProperty().addListener((obs, oldV, newV) -> checkForChanges());
        dobField.valueProperty().addListener((obs, oldV, newV) -> checkForChanges());
        sexCombo.valueProperty().addListener((obs, oldV, newV) -> checkForChanges());
        notesArea.textProperty().addListener((obs, oldV, newV) -> checkForChanges());
    }
    
    // Checks if any input field differs from the original selected patient values.
    // Enables/disables the update button accordingly.
    private void checkForChanges() {
        if (selectedPatient == null) {
            updateButton.setDisable(true);
            return;
        }

        boolean changed = false;

        // Name
        if (!nameField.getText().trim().equals(originalName)) changed = true;

        // DOB (handle nulls safely)
        LocalDate currentDob = dobField.getValue();
        LocalDate originalDobDate = null;
        try {
            originalDobDate = LocalDate.parse(originalDob);
        } catch (Exception ignored) {}

        if ((currentDob == null && originalDobDate != null) ||
            (currentDob != null && !currentDob.equals(originalDobDate))) {
            changed = true;
        }

        // Sex
        if (sexCombo.getValue() != null && !sexCombo.getValue().equals(originalSex)) changed = true;

        // Notes
        if (!notesArea.getText().equals(originalNotes)) changed = true;

        updateButton.setDisable(!changed);
    }

    // Added Refreshes the lab request scene to update patient dropdown
    private void refreshLabRequestScene() {
        if (appTab != null && appTab.getLabRequestController() != null) {
            appTab.getLabRequestController().refreshData();
        }
    }

}