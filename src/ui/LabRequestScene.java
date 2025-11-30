package ui;

import hospital.*;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LabRequestScene {

    private Hospital hospital; // Passed from MainApp

    // --- FXML Controls ---
    @FXML private TextField requestIDField;
    @FXML private ComboBox<Patient> patientComboBox;
    @FXML private ComboBox<String> examTypeComboBox;
    @FXML private ComboBox<Staff> assignedStaffComboBox;
    @FXML private ComboBox<String> statusComboBox;
    @FXML private TextArea notesTextArea;

    @FXML private TableView<LabExam> tableLabRequests;
    @FXML private TableColumn<LabExam, String> colRequestID;
    @FXML private TableColumn<LabExam, String> colPatient;
    @FXML private TableColumn<LabExam, String> colExamType;
    @FXML private TableColumn<LabExam, String> colStaff;
    @FXML private TableColumn<LabExam, String> colStatus;
    @FXML private TableColumn<LabExam, String> colDateRequested;

    // --- Called by MainApp after FXMLLoader ---
    public void setHospital(Hospital hospital) {
        this.hospital = hospital;
        loadComboBoxes();
        loadTable();
    }

    @FXML
    public void initialize() {
        requestIDField.setEditable(false);

        // Auto-fill Request ID when patient is selected
        patientComboBox.setOnAction(event -> {
            Patient selectedPatient = patientComboBox.getValue();
            if (selectedPatient != null) {
                requestIDField.setText("REQ-" + selectedPatient.getID());
            } else {
                requestIDField.clear();
            }
        });

        examTypeComboBox.setItems(FXCollections.observableArrayList(LabExam.getAvailableTypes()));
        statusComboBox.setItems(FXCollections.observableArrayList(LabExam.getAvailableStatuses()));

        // Setup table columns
        colRequestID.setCellValueFactory(new PropertyValueFactory<>("requestID"));
        colExamType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colDateRequested.setCellValueFactory(new PropertyValueFactory<>("dateRequested"));

        // For patient and staff, wrap name as observable
        colPatient.setCellValueFactory(cell ->
            new javafx.beans.property.SimpleStringProperty(cell.getValue().getPatient().getName())
        );
        colStaff.setCellValueFactory(cell ->
            new javafx.beans.property.SimpleStringProperty(
                cell.getValue().getStaff() != null ? cell.getValue().getStaff().getName() : ""
            )
        );

        // Select table row to populate form
        tableLabRequests.setOnMouseClicked((MouseEvent event) -> {
            LabExam selected = tableLabRequests.getSelectionModel().getSelectedItem();
            if (selected != null) {
                populateForm(selected);
            }
        });
    }

    private void loadComboBoxes() {
        if (hospital != null) {
            patientComboBox.setItems(FXCollections.observableArrayList(hospital.getPatientList()));
            assignedStaffComboBox.setItems(FXCollections.observableArrayList(hospital.getStaffList()));
        }
    }

    private void loadTable() {
        if (hospital != null) {
            tableLabRequests.setItems(FXCollections.observableArrayList(hospital.getLabExams()));
        }
    }

    private void populateForm(LabExam exam) {
        requestIDField.setText(exam.getRequestID());
        patientComboBox.setValue(exam.getPatient());
        examTypeComboBox.setValue(exam.getType());
        assignedStaffComboBox.setValue(exam.getStaff());
        statusComboBox.setValue(exam.getStatus());
        notesTextArea.setText(exam.getNotes());
    }

    // --- Button Actions ---
    @FXML
    private void handleAdd() {
        Patient patient = patientComboBox.getValue();
        String requestID = requestIDField.getText();
        String type = examTypeComboBox.getValue();
        Staff staff = assignedStaffComboBox.getValue();
        String status = statusComboBox.getValue();
        String notes = notesTextArea.getText();

        if (patient == null || type == null || status == null) {
            showAlert("Please select patient, exam type, and status.");
            return;
        }

        LabExam newExam = new LabExam(requestID, patient, type, staff, status, notes);
        
        // --- Set current date and time for dateRequested ---
        newExam.setDateRequested(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        
        hospital.addLabExam(newExam);
        loadTable();
        clearForm();
    }

    @FXML
    private void handleUpdate() {
        LabExam selected = tableLabRequests.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Please select a lab request to update.");
            return;
        }

        selected.setRequestID(requestIDField.getText());
        selected.setPatient(patientComboBox.getValue());
        selected.setType(examTypeComboBox.getValue());
        selected.setStaff(assignedStaffComboBox.getValue());
        selected.setStatus(statusComboBox.getValue());
        selected.setNotes(notesTextArea.getText());

        loadTable();
        clearForm();
    }

    @FXML
    private void handleDelete() {
        LabExam selected = tableLabRequests.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Please select a lab request to delete.");
            return;
        }

        hospital.getLabExams().remove(selected);
        loadTable();
        clearForm();
    }

    @FXML
    private void handleReset() {
        clearForm();
    }

    @FXML
    private void handleSearch() {
        String searchTerm = notesTextArea.getText().trim().toLowerCase();
        if (searchTerm.isEmpty()) {
            loadTable();
            return;
        }

        tableLabRequests.setItems(FXCollections.observableArrayList(
            hospital.getLabExams().stream()
                .filter(exam -> exam.getPatient().getName().toLowerCase().contains(searchTerm)
                        || exam.getType().toLowerCase().contains(searchTerm)
                        || exam.getStatus().toLowerCase().contains(searchTerm))
                .toList()
        ));
    }

    // --- Helper Methods ---
    private void clearForm() {
        requestIDField.clear();
        patientComboBox.setValue(null);
        examTypeComboBox.setValue(null);
        assignedStaffComboBox.setValue(null);
        statusComboBox.setValue(null);
        notesTextArea.clear();
    }

    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Warning");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
