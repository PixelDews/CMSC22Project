package ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import hospital.*;

public class LabExamScene {

    private Hospital hospital;
    private ObservableList<LabExam> examList = FXCollections.observableArrayList();

    @FXML private TableView<LabExam> examsTable;
    @FXML private TableColumn<LabExam, String> idColumn;
    @FXML private TableColumn<LabExam, String> patientNameColumn;
    @FXML private TableColumn<LabExam, String> examTypeColumn;
    @FXML private TableColumn<LabExam, String> physicianColumn;
    @FXML private TableColumn<LabExam, String> staffColumn;
    @FXML private TableColumn<LabExam, String> statusColumn;
    @FXML private TableColumn<LabExam, String> dateColumn;

    @FXML private TextField examIdField;
    @FXML private ComboBox<Patient> patientComboBox;
    @FXML private ComboBox<String> examTypeComboBox;
    @FXML private ComboBox<Staff> physicianComboBox;
    @FXML private ComboBox<Staff> staffComboBox;
    @FXML private ComboBox<String> statusComboBox;
    @FXML private TextField resultsField;
    @FXML private DatePicker dateField;
    @FXML private TextArea remarksTextArea;

    @FXML private TextField searchField;
    @FXML private Button searchButton;
    @FXML private Button resetButton;

    @FXML private Button addButton;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;
    @FXML private Button clearButton;

    private LabExam selectedExam = null;
    private boolean isPopulatingFromPatient = false;

    // special dummy staff to be used as "None" option in combos
    private final Staff NONE_STAFF = new Staff("None", Staff.OTHER);

    @FXML
    private void initialize() {
        System.out.println("LabExamScene: initialize() called");

        setupTableColumns();
        setupComboBoxes();
        setupEventHandlers();
        setupSelectionListener();
        setupChangeListeners();
        enableWhitespaceReset();

        // display / formatting for staff + patient
        configureStaffComboDisplay(physicianComboBox, "Select physician...");
        configureStaffComboDisplay(staffComboBox, "Select staff...");
        configurePatientComboDisplay();
        configureExamTypeDisplay();
        configureStatusDisplay();

        // Initialize combo boxes with placeholder text
        initializeComboBoxPlaceholders();

        // Set initial states
        updateButton.setDisable(true);
        deleteButton.setDisable(true);
        
        dateField.setEditable(false);
        
        resetFormAndSelection();
    }

    private void setupTableColumns() {
        idColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getID()));
        patientNameColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPatient().getName()));
        examTypeColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getType()));
        physicianColumn.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getPhysician() != null ? data.getValue().getPhysician().getName() : "None"
        ));
        staffColumn.setCellValueFactory(data -> {
            Staff staff = data.getValue().getStaff();
            return new SimpleStringProperty(staff != null ? staff.getName() : "Not assigned");
        });
        statusColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus()));
        dateColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDate_Requested()));
    }

    private void setupComboBoxes() {
        // exam types
        examTypeComboBox.getItems().setAll(LabExam.getAvailableTypes());
        examTypeComboBox.setPromptText("Select exam type...");

        // status options (using LabExam constants)
        statusComboBox.getItems().addAll(
                LabExam.ORDERED,
                LabExam.IN_PROGRESS,
                LabExam.COMPLETED,
                LabExam.CANCELLED
        );
        statusComboBox.setPromptText("Select status...");

        // text prompts
        resultsField.setPromptText("Write results...");
        dateField.setPromptText("Select date...");
        remarksTextArea.setPromptText("Write remarks...");
    }

    private void setupEventHandlers() {
        addButton.setOnAction(e -> addExam());
        updateButton.setOnAction(e -> updateExam());
        deleteButton.setOnAction(e -> deleteExam());
        clearButton.setOnAction(e -> resetFormAndSelection());
        searchButton.setOnAction(e -> searchExam());
        resetButton.setOnAction(e -> {
            searchField.clear();
            refreshTable();
        });
        searchField.setOnAction(e -> searchExam());
        
        // dynamic search while typing
        searchField.textProperty().addListener((obs, oldText, newText) -> searchExam());
    }

    private void setupSelectionListener() {
        examsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldExam, newExam) -> {
            selectedExam = newExam;
            if (newExam == null) {
                clearFields();
                updateButton.setDisable(true);
                deleteButton.setDisable(true);
            } else {
                deleteButton.setDisable(false);
                fillFields(newExam);
                // Enable update button when an exam is selected
                updateButton.setDisable(false);
            }
        });
    }
    
    // click whitespace (empty row) in table to reset form + selection
    private void enableWhitespaceReset() {
        examsTable.setRowFactory(tv -> {
            TableRow<LabExam> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getButton() == MouseButton.PRIMARY && row.isEmpty()) {
                    resetFormAndSelection();
                }
            });
            return row;
        });
    }
    
    // turn on Update button whenever user changes any field (or while a row is selected)
    private void setupChangeListeners() {
        examTypeComboBox.valueProperty().addListener((obs, o, n) -> {
            if (!isPopulatingFromPatient) {
                onFormChanged();
            }
        });
        physicianComboBox.valueProperty().addListener((obs, o, n) -> {
            if (!isPopulatingFromPatient) {
                onFormChanged();
            }
        });
        staffComboBox.valueProperty().addListener((obs, o, n) -> {
            if (!isPopulatingFromPatient) {
                onFormChanged();
            }
        });
        statusComboBox.valueProperty().addListener((obs, o, n) -> {
            if (!isPopulatingFromPatient) {
                onFormChanged();
            }
        });
        resultsField.textProperty().addListener((obs, o, n) -> {
            if (!isPopulatingFromPatient) {
                onFormChanged();
            }
        });
        remarksTextArea.textProperty().addListener((obs, o, n) -> {
            if (!isPopulatingFromPatient) {
                onFormChanged();
            }
        });
        dateField.valueProperty().addListener((obs, o, n) -> {
            if (!isPopulatingFromPatient) {
                onFormChanged();
            }
        });
        
        // When patient is selected, populate with their most recent exam
        patientComboBox.valueProperty().addListener((obs, oldPatient, newPatient) -> {
            if (!isPopulatingFromPatient) {
                onFormChanged();
                
                // If we're not editing an existing exam and a patient is selected
                if (selectedExam == null && newPatient != null && hospital != null) {
                    populateFormFromPatient(newPatient);
                }
            }
        });
    }

    private void onFormChanged() {
        // Enable update button only if we have a selected exam
        if (selectedExam != null) {
            updateButton.setDisable(false);
        }
    }

    // Initialize combo box placeholders to show on first run
    private void initializeComboBoxPlaceholders() {
        // Clear selections but don't set values to null
        patientComboBox.getSelectionModel().clearSelection();
        examTypeComboBox.getSelectionModel().clearSelection();
        statusComboBox.getSelectionModel().clearSelection();
        
        // Force button cells to update with placeholder text
        patientComboBox.setValue(null);
        examTypeComboBox.setValue(null);
        statusComboBox.setValue(null);
        
        // Set physician and staff to "None" as default
        physicianComboBox.setValue(NONE_STAFF);
        staffComboBox.setValue(NONE_STAFF);
    }

    // Populate form with patient's most recent exam data
    private void populateFormFromPatient(Patient patient) {
        // Don't populate if we're editing an existing exam
        if (selectedExam != null) return;
        
        // Find all exams for this patient
        List<LabExam> patientExams = hospital.getAllLabExams().stream()
                .filter(exam -> exam.getPatient().equals(patient))
                .sorted((e1, e2) -> {
                    // Sort by date requested, most recent first
                    return e2.getDate_Requested().compareTo(e1.getDate_Requested());
                })
                .toList();
        
        if (!patientExams.isEmpty()) {
            // Get the most recent exam
            LabExam recentExam = patientExams.get(0);
            
            // Set a flag to prevent triggering form change listeners
            isPopulatingFromPatient = true;
            
            // Populate form with data from the most recent exam
            examTypeComboBox.setValue(recentExam.getType());
            
            Staff examPhysician = recentExam.getPhysician();
            Staff examStaff = recentExam.getStaff();
            
            physicianComboBox.setValue(examPhysician != null ? examPhysician : NONE_STAFF);
            staffComboBox.setValue(examStaff != null ? examStaff : NONE_STAFF);
            
            statusComboBox.setValue(LabExam.ORDERED);
            
            // Clear results and remarks for new exam
            resultsField.clear();
            remarksTextArea.clear();
            
            // Set date to today for new exam
            dateField.setValue(LocalDate.now());
            
            // Reset the flag
            isPopulatingFromPatient = false;
            
            System.out.println("Populated form with data from patient's most recent exam: " + recentExam.getID());
        } else {
            // Patient has no previous exams, set defaults
            isPopulatingFromPatient = true;
            
            examTypeComboBox.setValue(null);
            physicianComboBox.setValue(NONE_STAFF);
            staffComboBox.setValue(NONE_STAFF);
            statusComboBox.setValue(LabExam.ORDERED);
            resultsField.clear();
            remarksTextArea.clear();
            dateField.setValue(LocalDate.now());
            
            isPopulatingFromPatient = false;
            
            System.out.println("Patient has no previous exams, form reset to defaults");
        }
    }

    // uses NONE_STAFF when exam's physician/staff is null
    private void fillFields(LabExam exam) {
        // Set flag to prevent triggering patient selection listener
        isPopulatingFromPatient = true;
        
        examIdField.setText(exam.getID());
        patientComboBox.setValue(exam.getPatient());
        examTypeComboBox.setValue(exam.getType());

        Staff examPhysician = exam.getPhysician();
        Staff examStaff = exam.getStaff();

        physicianComboBox.setValue(examPhysician != null ? examPhysician : NONE_STAFF);
        staffComboBox.setValue(examStaff != null ? examStaff : NONE_STAFF);

        statusComboBox.setValue(exam.getStatus());
        resultsField.setText(exam.getResults());
        remarksTextArea.setText(exam.getRemarks());

        // fill date as DatePicker
        LocalDate date = null;
        String rawDate = exam.getDate_Requested();
        if (rawDate != null && rawDate.length() >= 10) {
            String datePart = rawDate.substring(0, 10);
            try {
                date = LocalDate.parse(datePart);
            } catch (Exception ignored) {
                date = null;
            }
        }
        dateField.setValue(date);

        // Enable update button when filling fields for an existing exam
        updateButton.setDisable(false);
        
        // Reset the flag
        isPopulatingFromPatient = false;
    }

    public void setHospital(Hospital hospital) {
        System.out.println("LabExamScene: setHospital() called");
        this.hospital = hospital;
        refreshTable();
        populateStaffCombos();
        populatePatientCombo();
        resetFormAndSelection();
    }

    // fills physician/staff ComboBoxes with only ACTIVE staff + a "None" option
    private void populateStaffCombos() {
        if (hospital == null) {
            System.out.println("Hospital is null in populateStaffCombos");
            return;
        }

        ObservableList<Staff> physicians = FXCollections.observableArrayList();
        ObservableList<Staff> assistants = FXCollections.observableArrayList();

        // "None" option at top of both combos
        physicians.add(NONE_STAFF);
        assistants.add(NONE_STAFF);

        for (Staff staff : hospital.getStaffList()) {

            // must only include ACTIVE staff
            if (!Staff.ACTIVE.equals(staff.getStatus())) {
                continue;
            }

            String role = staff.getRole();

            // only PATHOLOGIST is physician
            if (Staff.PATHOLOGIST.equals(role)) {
                physicians.add(staff);
            }

            // MEDTECH / PHLEBO / CLERK / OTHER are assisting staff
            if (Staff.MEDTECH.equals(role) ||
                    Staff.PHLEBOTOMIST.equals(role) ||
                    Staff.CLERK.equals(role) ||
                    Staff.OTHER.equals(role)) {
                assistants.add(staff);
            }
        }

        physicianComboBox.setItems(physicians);
        staffComboBox.setItems(assistants);

        // Set default to "None" which will show the placeholder
        physicianComboBox.setValue(NONE_STAFF);
        staffComboBox.setValue(NONE_STAFF);

        System.out.println("Populated " + physicians.size() + " physician choices and " + assistants.size() + " staff choices (including None)");
    }

    // patient combo items
    private void populatePatientCombo() {
        if (hospital == null) {
            System.out.println("Hospital is null in populatePatientCombo");
            return;
        }
        patientComboBox.setItems(
                FXCollections.observableArrayList(hospital.getPatientList())
        );
        // Clear selection but don't set value to maintain placeholder
        patientComboBox.getSelectionModel().clearSelection();
    }

    // update staff combos from outside
    public void refreshStaffCombos() {
        populateStaffCombos();
        populatePatientCombo();
    }

    // converts "None" selection to null so model never sees the dummy
    private Staff unwrapStaffSelection(Staff selected) {
        if (selected == null || selected == NONE_STAFF) {
            return null;
        }
        return selected;
    }

    // Updated: sets items as "name | role" (or "None" for dummy item) + placeholder when empty
    private void configureStaffComboDisplay(ComboBox<Staff> combo, String placeholder) {
        combo.setCellFactory(cb -> new ListCell<>() {
            @Override
            protected void updateItem(Staff item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else if (item == NONE_STAFF) {
                    setText("None");
                } else {
                    setText(item.getName() + " | " + item.getRole());
                }
            }
        });

        combo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Staff item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(placeholder);
                } else if (item == NONE_STAFF) {
                    setText("None");
                } else {
                    setText(item.getName() + " | " + item.getRole());
                }
            }
        });
    }

    // patient combo + prompt text
    private void configurePatientComboDisplay() {
        // Set prompt text
        patientComboBox.setPromptText("Select patient...");
        
        // list items
        patientComboBox.setCellFactory(cb -> new ListCell<Patient>() {
            @Override
            protected void updateItem(Patient item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getName() + " (" + item.getID() + ")");
                }
            }
        });

        // selected item / prompt
        patientComboBox.setButtonCell(new ListCell<Patient>() {
            @Override
            protected void updateItem(Patient item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("Select patient...");
                } else {
                    setText(item.getName() + " (" + item.getID() + ")");
                }
            }
        });

        // optional converter (mainly safe if editable is ever turned on)
        patientComboBox.setConverter(new StringConverter<Patient>() {
            @Override
            public String toString(Patient patient) {
                return patient == null ? "" : patient.getName() + " (" + patient.getID() + ")";
            }

            @Override
            public Patient fromString(String string) {
                return null; // not used
            }
        });
    }

    private void configureExamTypeDisplay() {
        examTypeComboBox.setCellFactory(cb -> new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item);
            }
        });

        examTypeComboBox.setButtonCell(new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("Select exam type...");
                } else {
                    setText(item);
                }
            }
        });
    }

    private void configureStatusDisplay() {
        statusComboBox.setCellFactory(cb -> new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item);
            }
        });

        statusComboBox.setButtonCell(new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("Select status...");
                } else {
                    setText(item);
                }
            }
        });
    }

    // reset form + selection + buttons
    private void resetFormAndSelection() {
        // Set flag to prevent triggering patient selection listener
        isPopulatingFromPatient = true;
        
        examsTable.getSelectionModel().clearSelection();
        selectedExam = null;
        clearFields();
        updateButton.setDisable(true);
        deleteButton.setDisable(true);
        
        // Reset the flag
        isPopulatingFromPatient = false;
    }
    
    // Clear all fields and reset combo boxes to show placeholder text
    private void clearFields() {
        examIdField.clear();
        
        // Clear selections but maintain placeholder display
        patientComboBox.getSelectionModel().clearSelection();
        patientComboBox.setValue(null);
        
        examTypeComboBox.getSelectionModel().clearSelection();
        examTypeComboBox.setValue(null);
        
        physicianComboBox.setValue(NONE_STAFF);
        staffComboBox.setValue(NONE_STAFF);
        
        statusComboBox.getSelectionModel().clearSelection();
        statusComboBox.setValue(null);
        
        resultsField.clear();
        dateField.setValue(null);
        remarksTextArea.clear();
    }

    // ADD EXAM
    private void addExam() {
        System.out.println("Add Exam button clicked");

        if (!validateInputs()) return;

        Patient patient = patientComboBox.getValue();
        String type = examTypeComboBox.getValue();

        Staff physician = unwrapStaffSelection(physicianComboBox.getValue());
        Staff staff = unwrapStaffSelection(staffComboBox.getValue());

        if (patient == null) {
            showAlert(Alert.AlertType.ERROR, "Patient Not Selected", "Please select a patient.");
            return;
        }

        try {
            LabExam newExam = hospital.requestLabExam(type, physician, patient);

            LocalDate pickedDate = dateField.getValue();
            if (pickedDate != null) {
                String original = newExam.getDate_Requested();
                String timePart = "";
                if (original != null && original.length() > 10) {
                    timePart = original.substring(10);
                }
                newExam.setDate_Requested(pickedDate.toString() + timePart);
            }

            if (staff != null) {
                newExam.setStaff(staff);
            }

            String status = statusComboBox.getValue();
            if (status != null && !status.equals(LabExam.ORDERED)) {
                newExam.setStatus(status);
                if (status.equals(LabExam.ORDERED)) {
                    hospital.orderLabExam(newExam);
                } else if (status.equals(LabExam.IN_PROGRESS) && staff != null) {
                    hospital.assignLabExam(newExam, staff);
                }
            }

            newExam.setResults(resultsField.getText());
            newExam.setRemarks(remarksTextArea.getText());

            refreshTable();
            resetFormAndSelection();
            showAlert(Alert.AlertType.INFORMATION, "Success", "New lab exam added: " + newExam.getID());
	        hospital.getLogBook().addToLogbook(Log.SYSTEM, "Lab Exam", "Added lab exam: " + newExam.getID());


        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to add exam: " + e.getMessage());
        }
    }

    private void updateExam() {
        if (selectedExam == null) {
            showAlert(Alert.AlertType.WARNING, "No Exam Selected", "Please select an exam to update.");
            return;
        }
        
        System.out.println("Updating exam: " + selectedExam.getID());
        
        // Skip validation for update since we're just updating existing data
        Patient patient = patientComboBox.getValue();
        String type = examTypeComboBox.getValue();

        Staff physician = unwrapStaffSelection(physicianComboBox.getValue());
        Staff staff = unwrapStaffSelection(staffComboBox.getValue());

        if (patient == null) {
            showAlert(Alert.AlertType.ERROR, "Patient Not Selected", "Please select a patient.");
            return;
        }

        if (type == null) {
            showAlert(Alert.AlertType.ERROR, "Missing Type", "Please select an exam type.");
            return;
        }

        // Check if patient has changed - if so, update it
        if (!selectedExam.getPatient().equals(patient)) {
            selectedExam.setPatient(patient);
        }

        // Update basic fields
        selectedExam.setPhysician(physician);
        selectedExam.setStaff(staff);
        selectedExam.setType(type);

        // Update status with proper transitions
        String newStatus = statusComboBox.getValue();
        if (newStatus != null && !newStatus.equals(selectedExam.getStatus())) {
            String oldStatus = selectedExam.getStatus();
            selectedExam.setStatus(newStatus);

            // Handle status transitions
            if (!newStatus.equals(oldStatus)) {
                if (newStatus.equals(LabExam.ORDERED)) {
                    hospital.orderLabExam(selectedExam);
                } else if (newStatus.equals(LabExam.IN_PROGRESS) && staff != null) {
                    hospital.assignLabExam(selectedExam, staff);
                } else if (newStatus.equals(LabExam.COMPLETED)) {
                    // Only allow completion if exam is in progress or ordered
                    if (selectedExam.canBeCompleted()) {
                        selectedExam.markCompleted(resultsField.getText(), remarksTextArea.getText());
                        hospital.completeLabExam(selectedExam);
                    } else {
                        showAlert(Alert.AlertType.WARNING, "Cannot Complete", 
                            "Exam must be in IN-PROGRESS or ORDERED status to be marked as completed.");
                        return;
                    }
                } else if (newStatus.equals(LabExam.CANCELLED)) {
                    selectedExam.cancelExam();
                }
            }
        }

        // Update results and remarks
        selectedExam.setResults(resultsField.getText());
        selectedExam.setRemarks(remarksTextArea.getText());

        // Update date
        LocalDate pickedDate = dateField.getValue();
        if (pickedDate != null) {
            String original = selectedExam.getDate_Requested();
            String timePart = "";
            if (original != null && original.length() > 10) {
                timePart = original.substring(10);
            } else {
                // If no time part exists, use current time
                timePart = " " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
            }
            selectedExam.setDate_Requested(pickedDate.toString() + timePart);
        }

        // Refresh the table to show updated data
        refreshTable();
        
        // Show success message
        showAlert(Alert.AlertType.INFORMATION, "Success", "Lab exam updated successfully: " + selectedExam.getID());
        
        // Keep the selection and disable update button again
        updateButton.setDisable(true);
        
        System.out.println("Exam updated successfully: " + selectedExam.getID());
        hospital.getLogBook().addToLogbook(Log.SYSTEM, "Lab Exam", "Updated lab exam: " + selectedExam.getID());

    }

    private void deleteExam() {
        if (selectedExam == null) return;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete Lab Exam");
        confirm.setContentText("Are you sure you want to delete exam " + selectedExam.getID() + "?");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK)
            return;

        try {
            selectedExam.cancelExam();
            hospital.getLogBook().addToLogbook(Log.SYSTEM, "Lab Exam", "Deleted lab exam: " + selectedExam.getID());
            hospital.getAllLabExams().remove(selectedExam);
            refreshTable();
            resetFormAndSelection();
            showAlert(Alert.AlertType.INFORMATION, "Deleted", "Lab exam deleted.");
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to delete exam: " + e.getMessage());
        }

    }

    private void searchExam() {
        String query = searchField.getText().trim().toLowerCase();

        if (query.isEmpty()) {
            refreshTable();
            return;
        }

        ObservableList<LabExam> filtered = FXCollections.observableArrayList();

        for (LabExam exam : examList) {
            if (exam.getID().toLowerCase().contains(query) ||
                    exam.getPatient().getName().toLowerCase().contains(query) ||
                    exam.getType().toLowerCase().contains(query) ||
                    (exam.getPhysician() != null && exam.getPhysician().getName().toLowerCase().contains(query)) ||
                    (exam.getStaff() != null && exam.getStaff().getName().toLowerCase().contains(query)) ||
                    exam.getStatus().toLowerCase().contains(query) ||
                    (exam.getResults() != null && exam.getResults().toLowerCase().contains(query))) {
                filtered.add(exam);
            }
        }

        examsTable.setItems(filtered);
    }

    private void refreshTable() {
        if (hospital != null) {
            examList = FXCollections.observableArrayList(hospital.getAllLabExams());
            examsTable.setItems(examList);
            System.out.println("Refreshed table with " + examList.size() + " exams");
        } else {
            System.out.println("Hospital is null in refreshTable");
        }
        examsTable.refresh();
    }

    // checks basic fields for adding a new exam
    private boolean validateInputs() {
        Patient patient = patientComboBox.getValue();
        String type = examTypeComboBox.getValue();
        Staff physicianSel = physicianComboBox.getValue();
        Staff staffSel = staffComboBox.getValue();

        if (patient == null) {
            showAlert(Alert.AlertType.WARNING, "Missing Patient", "Please select a patient.");
            return false;
        }

        if (type == null) {
            showAlert(Alert.AlertType.WARNING, "Missing Type", "Please select an exam type.");
            return false;
        }

        boolean hasPhysician = (physicianSel != null && physicianSel != NONE_STAFF);
        boolean hasStaff = (staffSel != null && staffSel != NONE_STAFF);

        if (!hasPhysician && !hasStaff) {
            showAlert(Alert.AlertType.WARNING, "Missing Assignments",
                    "Please select at least a physician OR an assisting staff.\nBoth cannot be set to None.");
            return false;
        }
        return true;
    }

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}