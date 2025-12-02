package ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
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
    @FXML private TextField patientField;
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
    @FXML private Button completeButton;
    
    private LabExam selectedExam = null;

    @FXML
    private void initialize() {
        System.out.println("LabExamScene: initialize() called");
        
        setupTableColumns();
        setupComboBoxes();
        setupEventHandlers();
        setupSelectionListener();
        
        // Set initial states
        updateButton.setDisable(true);
        deleteButton.setDisable(true);
        completeButton.setDisable(true);
    }

    private void setupTableColumns() {
        idColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getID()));
        patientNameColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPatient().getName()));
        examTypeColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getType()));
        physicianColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPhysician().getName()));
        staffColumn.setCellValueFactory(data -> {
            Staff staff = data.getValue().getStaff();
            return new SimpleStringProperty(staff != null ? staff.getName() : "Not assigned");
        });
        statusColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus()));
        dateColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDate_Requested()));
    }

    private void setupComboBoxes() {
        examTypeComboBox.getItems().addAll(LabExam.CBC, LabExam.URINALYSIS, LabExam.FBS, 
                                   LabExam.LIPID_PROFILE, LabExam.PCR, LabExam.XRAY);
        statusComboBox.getItems().addAll(LabExam.REQUESTED, LabExam.ORDERED, LabExam.IN_PROGRESS,
                                     LabExam.COMPLETED, LabExam.CANCELLED);
    }

    private void setupEventHandlers() {
        addButton.setOnAction(e -> addExam());
        updateButton.setOnAction(e -> updateExam());
        deleteButton.setOnAction(e -> deleteExam());
        completeButton.setOnAction(e -> completeExam());
        searchButton.setOnAction(e -> searchExam());
        resetButton.setOnAction(e -> { 
            searchField.clear(); 
            refreshTable(); 
        });
        searchField.setOnAction(e -> searchExam());
    }

    private void setupSelectionListener() {
        examsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldExam, newExam) -> {
            selectedExam = newExam;
            if (newExam == null) {
                clearFields();
                updateButton.setDisable(true);
                deleteButton.setDisable(true);
                completeButton.setDisable(true);
            } else {
                deleteButton.setDisable(false);
                completeButton.setDisable(newExam.isCompleted() || newExam.isCancelled());
                fillFields(newExam);
                updateButton.setDisable(true);
            }
        });
    }

    private void fillFields(LabExam exam) {
        examIdField.setText(exam.getID());
        patientField.setText(exam.getPatient().getName());
        examTypeComboBox.setValue(exam.getType());
        physicianComboBox.setValue(exam.getPhysician());
        staffComboBox.setValue(exam.getStaff());
        statusComboBox.setValue(exam.getStatus());
        resultsField.setText(exam.getResults());
        dateField.setText(exam.getDate_Requested());
        remarksTextArea.setText(exam.getRemarks());
        
        updateButton.setDisable(true);
    }

    public void setHospital(Hospital hospital) {
        System.out.println("LabExamScene: setHospital() called");
        this.hospital = hospital;
        refreshTable();
        populateStaffCombos();
    }

    private void populateStaffCombos() {
        if (hospital == null) {
            System.out.println("Hospital is null in populateStaffCombos");
            return;
        }
        
        ObservableList<Staff> physicians = FXCollections.observableArrayList();
        ObservableList<Staff> staffMembers = FXCollections.observableArrayList();
        
        for (Staff staff : hospital.getStaffList()) {
            if (staff.getRole().equals(Staff.PATHOLOGIST)) {
                physicians.add(staff);
            } else if (staff.getRole().equals(Staff.MEDTECH) || staff.getRole().equals(Staff.PHLEBOTOMIST)) {
                staffMembers.add(staff);
            }
        }
        
        physicianComboBox.setItems(physicians);
        staffComboBox.setItems(staffMembers);
        
        System.out.println("Populated " + physicians.size() + " physicians and " + staffMembers.size() + " staff members");
    }

    private void addExam() {
        System.out.println("Add Exam button clicked");
        
        if (!validateInputs()) return;

        String patientName = patientField.getText().trim();
        String type = examTypeComboBox.getValue();
        Staff physician = physicianComboBox.getValue();

        Patient patient = findPatientByName(patientName);
        if (patient == null) {
            showAlert(Alert.AlertType.ERROR, "Patient Not Found", 
                     "Patient \"" + patientName + "\" not found. Please add the patient first.");
            return;
        }

        try {
            // Create new exam using hospital's method
            LabExam newExam = hospital.requestLabExam(type, physician, patient);
            
            // Set additional fields
            Staff staff = staffComboBox.getValue();
            if (staff != null) {
                newExam.setStaff(staff);
            }
            
            String status = statusComboBox.getValue();
            if (status != null && !status.equals(LabExam.REQUESTED)) {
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
            examsTable.getSelectionModel().select(newExam);
            fillFields(newExam);
            showAlert(Alert.AlertType.INFORMATION, "Success", "New lab exam added: " + newExam.getID());
            
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to add exam: " + e.getMessage());
        }
    }

    private void updateExam() {
        if (selectedExam == null) return;
        if (!validateInputs()) return;

        String type = examTypeComboBox.getValue();
        Staff physician = physicianComboBox.getValue();

        // Update exam fields
        selectedExam.setPhysician(physician);
        
        Staff newStaff = staffComboBox.getValue();
        selectedExam.setStaff(newStaff);
        
        String newStatus = statusComboBox.getValue();
        if (newStatus != null) {
            String oldStatus = selectedExam.getStatus();
            selectedExam.setStatus(newStatus);
            
            // Handle status transitions
            if (!newStatus.equals(oldStatus)) {
                if (newStatus.equals(LabExam.ORDERED)) {
                    hospital.orderLabExam(selectedExam);
                } else if (newStatus.equals(LabExam.IN_PROGRESS) && newStaff != null) {
                    hospital.assignLabExam(selectedExam, newStaff);
                } else if (newStatus.equals(LabExam.COMPLETED)) {
                    hospital.completeLabExam(selectedExam);
                }
            }
        }
        
        selectedExam.setResults(resultsField.getText());
        selectedExam.setRemarks(remarksTextArea.getText());

        refreshTable();
        examsTable.getSelectionModel().select(selectedExam);
        fillFields(selectedExam);
        showAlert(Alert.AlertType.INFORMATION, "Updated", "Lab exam updated.");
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
            // Cancel and remove exam
            selectedExam.cancelExam();
            hospital.getAllLabExams().remove(selectedExam);
            refreshTable();
            clearFields();
            showAlert(Alert.AlertType.INFORMATION, "Deleted", "Lab exam deleted.");
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to delete exam: " + e.getMessage());
        }
    }

    private void completeExam() {
        if (selectedExam == null) return;

        if (!selectedExam.hasStaffAssigned()) {
            showAlert(Alert.AlertType.WARNING, "Cannot Complete", "Please assign staff before completing the exam.");
            return;
        }

        if (resultsField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Missing Results", "Please enter test results before completing the exam.");
            return;
        }

        try {
            // Complete the exam
            if (selectedExam.completeExam(resultsField.getText(), remarksTextArea.getText())) {
                hospital.completeLabExam(selectedExam);
                refreshTable();
                examsTable.getSelectionModel().select(selectedExam);
                fillFields(selectedExam);
                showAlert(Alert.AlertType.INFORMATION, "Completed", "Lab exam marked as completed.");
            } else {
                showAlert(Alert.AlertType.ERROR, "Cannot Complete", "Exam cannot be completed in its current status.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to complete exam: " + e.getMessage());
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
                exam.getPhysician().getName().toLowerCase().contains(query) ||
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

    private void clearFields() {
        examIdField.clear();
        patientField.clear();
        examTypeComboBox.setValue(null);
        physicianComboBox.setValue(null);
        staffComboBox.setValue(null);
        statusComboBox.setValue(null);
        resultsField.clear();
        dateField.clear();
        remarksTextArea.clear();
    }

    private boolean validateInputs() {
        String patientName = patientField.getText().trim();
        String type = examTypeComboBox.getValue();
        Staff physician = physicianComboBox.getValue();

        if (patientName.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Missing Patient", "Please enter a patient name.");
            return false;
        }

        if (type == null) {
            showAlert(Alert.AlertType.WARNING, "Missing Type", "Please select an exam type.");
            return false;
        }

        if (physician == null) {
            showAlert(Alert.AlertType.WARNING, "Missing Physician", "Please select a physician.");
            return false;
        }

        return true;
    }

    private Patient findPatientByName(String name) {
        if (hospital == null) {
            System.out.println("Hospital is null in findPatientByName");
            return null;
        }
        
        for (Patient patient : hospital.getPatientList()) {
            if (patient.getName().equalsIgnoreCase(name.trim())) {
                return patient;
            }
        }
        return null;
    }

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
