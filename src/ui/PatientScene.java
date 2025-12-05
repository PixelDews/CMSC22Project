package ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import utils.AlertSystem;

import java.time.LocalDate;

import hospital.*;

// Controller class for the Patient Scene.
// Handles displaying, adding, updating, deleting, and searching patients.
public class PatientScene {

    private Hospital hospital; // shared model for all patient data

    @FXML private TableView<Patient> patientTable;
    @FXML private TableColumn<Patient, String> idCol;
    @FXML private TableColumn<Patient, String> nameCol;
    @FXML private TableColumn<Patient, String> dobCol;
    @FXML private TableColumn<Patient, String> sexCol;
//    @FXML private TableColumn<Patient, String> notesCol;
    @FXML private TableColumn<Patient, String> statusCol;

    @FXML private TextField nameField;
    @FXML private DatePicker dobField;
    @FXML private ComboBox<String> sexCombo;
    @FXML private TextArea notesArea;

    @FXML private TextField searchField;
    @FXML private ComboBox<String> filterSexCombo;
    @FXML private ComboBox<String> filterStatusCombo;
    @FXML private Button resetButton;

    @FXML private Button addButton;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;
    
    private Patient selectedPatient = null; // remembers the currently selected patient
    private String originalName  = "";      // stores original name for change detection
    private String originalDob   = "";      // stores original DOB for change detection
    private String originalSex   = "";      // stores original sex for change detection
    private String originalNotes = "";      // stores original notes for change detection
    private AppTab appTab;
    
    // runs automatically after FXML is loaded; wires up table, inputs, and buttons
    @FXML
    private void initialize() {
        // connect table columns to Patient properties
        idCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getID()));
        nameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));
        dobCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDateOfBirth()));
        sexCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getSex()));
//        notesCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNotes()));
        statusCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus()));

        // fill sex dropdown with constants
        sexCombo.getItems().addAll(Patient.MALE, Patient.FEMALE);
        sexCombo.setButtonCell(new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("M/F");  // default prompt text
                } else {
                    setText(item);
                }
            }
        });

        dobField.getEditor().setDisable(true);
        dobField.setEditable(false);

        
        // set placeholder texts to guide the user
        searchField.setPromptText("Search by ID / name / DOB / sex / status");
        nameField.setPromptText("Enter name...");
        dobField.setPromptText("Enter/select date of birth...");
        notesArea.setPromptText("Optional notes...");
        sexCombo.setPromptText("M/F");

        // allow clicking on empty space to unselect any patient
        patientTable.setRowFactory(tv -> {
            TableRow<Patient> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (row.isEmpty()) {
                    patientTable.getSelectionModel().clearSelection();
                }
            });
            return row;
        });

        // clicking these buttons will call their handler methods
        addButton.setOnAction(e -> addPatient());
        updateButton.setOnAction(e -> updatePatient());
        deleteButton.setOnAction(e -> deletePatient());

        // pressing Enter in the search field will perform a search once
        searchField.setOnAction(e -> searchPatient());

        // typing in the search field will dynamically filter the table (like StaffScene)
        searchField.textProperty().addListener((obs, oldText, newText) -> searchPatient());

        // pressing Enter in the name field will try to add a new patient
        nameField.setOnAction(e -> addPatient());
         
        // UPDATED
        filterSexCombo.getItems().addAll(Patient.MALE, Patient.FEMALE);
        filterSexCombo.setOnAction(e -> searchPatient());

        // UPDATED
        filterStatusCombo.getItems().addAll(Patient.HAS_PENDING, Patient.NO_PENDING);
        filterStatusCombo.setOnAction(e -> searchPatient());

        // reset button clears search field and reloads full table
        resetButton.setOnAction(e -> {
            searchField.clear();
            filterSexCombo.getSelectionModel().clearSelection();
            filterSexCombo.setValue(null);

            filterStatusCombo.getSelectionModel().clearSelection();
            filterStatusCombo.setValue(null);

            patientTable.getSelectionModel().clearSelection();
            clearFields();

            searchPatient(); // IMPORTANT: re-run full filtering logic
        });

        // initially disable update & delete until a patient is selected
        updateButton.setDisable(true);
        deleteButton.setDisable(true);

        // when table selection changes, update fields and enable/disable buttons
        patientTable.getSelectionModel().selectedItemProperty().addListener((obs, oldP, newP) -> {
            selectedPatient = newP;
            if (newP == null) {
                clearFields();              // clear inputs when nothing is selected
                updateButton.setDisable(true);
                deleteButton.setDisable(true);
            } else {
                deleteButton.setDisable(false); // can delete if something is selected
                fillFields(newP);              // show selected patient's data in form
                updateButton.setDisable(true); // update stays disabled until something changes
            }
        });

        // watch for changes in form fields to toggle the update button
        setupChangeListeners();
    }

    // copies a Patient's data into the input fields
    private void fillFields(Patient p) {
        nameField.setText(p.getName());
        try {
            dobField.setValue(LocalDate.parse(p.getDateOfBirth()));
        } catch (Exception ex) {
            dobField.setValue(null);
        }
        sexCombo.setValue(p.getSex());
        notesArea.setText(p.getNotes());

        // keep originals so we can detect changes later
        originalName  = p.getName();
        originalDob   = p.getDateOfBirth();
        originalSex   = p.getSex();
        originalNotes = p.getNotes();

        updateButton.setDisable(true);
    }

    // injects the shared Hospital instance and loads patient list into the table
    public void setHospital(Hospital hospital) {
        this.hospital = hospital;
        refreshTable();
    }

    // validates fields, handles duplicates, and either updates or creates a new patient
    private void addPatient() {
        String name = nameField.getText().trim();

        if (name.isEmpty()) {
        	AlertSystem.showAlert(Alert.AlertType.WARNING, "Missing Name", "Please enter a name.");
            return;
        }

        if (dobField.getValue() == null) {
        	AlertSystem.showAlert(Alert.AlertType.WARNING, "Missing DOB", "Please select a date of birth.");
            return;
        }
        
        LocalDate dobDate = dobField.getValue();
        if (dobDate.isAfter(LocalDate.now())) {
            AlertSystem.showAlert(Alert.AlertType.ERROR,
                    "Invalid DOB", "Date of birth cannot be in the future.");
            return;
        }

        // UPDATED: make Sex a required field
        String sex = sexCombo.getValue();
        if (sex == null || sex.isEmpty()) {
        	AlertSystem.showAlert(Alert.AlertType.WARNING, "Missing Sex", "Please select a sex (M/F).");
            return;
        }
        String dob   = dobField.getValue().toString();
        String notes = notesArea.getText();

        // check if a patient with the same name already exists
        Patient existing = null;
        for (Patient p : hospital.getPatientList()) {
            if (p.getName().equalsIgnoreCase(name)) {
                existing = p;
                break;
            }
        }

        // if found, ask user if they prefer to update instead of adding a duplicate
        if (existing != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Duplicate Patient");
            alert.setHeaderText("Patient \"" + existing.getName() + "\" already exists.");
            alert.setContentText("Do you want to update this patient's info instead?");

            if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                existing.updatePatient(name, dob, sex, notes);
                refreshTable();
                patientTable.getSelectionModel().select(existing);
                refreshLabRequestScene(); // Refresh lab request scene (Added by Dylan)
                AlertSystem.showAlert(Alert.AlertType.INFORMATION, "Updated", "Patient updated.");
            }
            return;
        }

        // if no duplicate, create a brand new patient
        Patient newP = new Patient(name, dob, sex);
        newP.setNotes(notes);
        hospital.addPatient(newP);

        refreshTable();
        patientTable.getSelectionModel().select(newP);
        fillFields(newP);
        AlertSystem.showAlert(Alert.AlertType.INFORMATION, "Success", "New patient added.");
    }

    // applies edits for the currently selected patient (with duplicate-name handling)
    private void updatePatient() {
        Patient selected = patientTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        String name = nameField.getText().trim();
        if (name.isEmpty()) {
        	AlertSystem.showAlert(Alert.AlertType.WARNING, "Missing Name", "Please enter a name.");
            return;
        }

        if (dobField.getValue() == null) {
        	AlertSystem.showAlert(Alert.AlertType.WARNING, "Missing date of birth", "Date of birth is required.");
            return;
        }
        
        LocalDate dobDate = dobField.getValue();
        if (dobDate.isAfter(LocalDate.now())) {
            AlertSystem.showAlert(Alert.AlertType.ERROR,
                    "Invalid DOB", "Date of birth cannot be in the future.");
            return;
        }

        // UPDATED: make Sex a required field
        String sex = sexCombo.getValue();
        if (sex == null || sex.isEmpty()) {
        	AlertSystem.showAlert(Alert.AlertType.WARNING, "Missing Sex", "Please select a sex (M/F).");
            return;
        }
        String dob   = dobField.getValue().toString();
        String notes = notesArea.getText();

        // check if another patient (different object) already uses this name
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
                    AlertSystem.showAlert(Alert.AlertType.INFORMATION, "Updated", "Patient updated.");
                }
                return;
            }
        }

        // otherwise update the selected patient directly
        selected.updatePatient(name, dob, sex, notes);
        refreshTable();
        patientTable.getSelectionModel().select(selected);
        fillFields(selected);
        refreshLabRequestScene(); // Refresh lab request scene after updating patient (Added by Dylan)
        AlertSystem.showAlert(Alert.AlertType.INFORMATION, "Updated", "Patient updated.");
    }

    // safely deletes a patient after checking for pending lab exams
    private void deletePatient() {
        Patient selected = patientTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        if (!selected.canBeDeleted()) {
        	AlertSystem.showAlert(Alert.AlertType.ERROR,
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
        patientTable.getSelectionModel().clearSelection();
    }

    private void refreshLabRequestScene() {
		
	}

	// filters the patient table based on the current search text
    private void searchPatient() {
        if (hospital == null) return;

        String q = (searchField.getText() == null)
                ? ""
                : searchField.getText().trim().toLowerCase();

        String sexFilter = filterSexCombo.getValue();
        String statusFilter = filterStatusCombo.getValue();

        ObservableList<Patient> fullList =
                FXCollections.observableArrayList(hospital.getPatientList());

        ObservableList<Patient> filtered = FXCollections.observableArrayList();

        for (Patient p : fullList) {

            boolean matchText =
                    q.isEmpty() ||
                    p.getID().toLowerCase().contains(q) ||
                    p.getName().toLowerCase().contains(q) ||
                    p.getDateOfBirth().toLowerCase().contains(q) ||
                    p.getSex().toLowerCase().contains(q) ||
                    p.getStatus().toLowerCase().contains(q) ||
                    (p.getNotes() != null && p.getNotes().toLowerCase().contains(q));

            boolean matchSex =
                    sexFilter == null || sexFilter.isEmpty()
                            || p.getSex().equalsIgnoreCase(sexFilter);

            boolean matchStatus =
                    statusFilter == null || statusFilter.isEmpty()
                            || p.getStatus().equalsIgnoreCase(statusFilter);

            if (matchText && matchSex && matchStatus) {
                filtered.add(p);
            }
        }

        patientTable.setItems(filtered);
        patientTable.refresh();
    }

    // reloads the full patient list from the Hospital into the table
    private void refreshTable() {
        if (hospital == null) return;
        patientTable.setItems(FXCollections.observableArrayList(hospital.getPatientList()));
        patientTable.refresh();
    }

    // clears all input fields back to defaults
    private void clearFields() {
        nameField.clear();
        dobField.setValue(null);
        sexCombo.getSelectionModel().clearSelection();
        sexCombo.setValue(null);
        sexCombo.setPromptText("M/F");
        notesArea.clear();
    }
    
    // sets up listeners on inputs so we can detect changes and enable the update button
    private void setupChangeListeners() {
        nameField.textProperty().addListener((obs, oldV, newV) -> checkForChanges());
        dobField.valueProperty().addListener((obs, oldV, newV) -> checkForChanges());
        sexCombo.valueProperty().addListener((obs, oldV, newV) -> checkForChanges());
        notesArea.textProperty().addListener((obs, oldV, newV) -> checkForChanges());
    }
    
    // checks if current form values differ from the selected patient's original values
    private void checkForChanges() {
        if (selectedPatient == null) {
            updateButton.setDisable(true);
            return;
        }

        boolean changed = false;

        // compare name
        if (!nameField.getText().trim().equals(originalName)) changed = true;

        // compare DOB safely
        LocalDate currentDob = dobField.getValue();
        LocalDate originalDobDate = null;
        try {
            originalDobDate = LocalDate.parse(originalDob);
        } catch (Exception ignored) {}

        if ((currentDob == null && originalDobDate != null) ||
            (currentDob != null && !currentDob.equals(originalDobDate))) {
            changed = true;
        }

        // compare sex
        if (sexCombo.getValue() != null && !sexCombo.getValue().equals(originalSex)) changed = true;

        // compare notes
        if (!notesArea.getText().equals(originalNotes)) changed = true;

        updateButton.setDisable(!changed);
    }

	public void setAppTab(AppTab appTab) {
		this.appTab = appTab;
	}


	public void refreshPendingColumn() {
	    if (hospital == null) return;

	    // for every patient, recompute whether they have any pending lab exams
	    for (Patient p : hospital.getPatientList()) {

	        boolean hasPending = false;

	        // look through all lab exams in the hospital
	        for (LabExam exam : hospital.getAllLabExams()) {
	            if (exam.getPatient() == p) {  // if same patient object found
	                String status = exam.getStatus();

	                // "pending" means: not completed and not cancelled
	                if (!LabExam.COMPLETED.equals(status) &&
	                    !LabExam.CANCELLED.equals(status)) {
	                    hasPending = true;
	                    break;
	                }
	            }
	        }

	        // update the patient's status string used by the table/filter
	        if (hasPending) {
	            p.setStatus(Patient.HAS_PENDING);
	        } else {
	            p.setStatus(Patient.NO_PENDING);
	        }
	    }

	    // re-apply  current search + filter logic so the table updates
	    searchPatient();
	}

}
