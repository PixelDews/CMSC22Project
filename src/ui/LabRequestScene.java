package ui;

import hospital.Hospital;
import hospital.LabExam;
import hospital.Patient;
import hospital.Staff;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class LabRequestScene {

    @FXML private TextField tfRequestID;
    @FXML private TextField tfPatientName;
    @FXML private ComboBox<String> cbExamType;
    @FXML private ComboBox<Staff> cbAssignedStaff;
    @FXML private ComboBox<String> cbStatus;
    @FXML private TextArea taNotes;

    @FXML private TableView<LabExam> tvLabRequests;
    @FXML private TableColumn<LabExam, String> colRequestID;
    @FXML private TableColumn<LabExam, String> colPatientName;
    @FXML private TableColumn<LabExam, String> colExamType;
    @FXML private TableColumn<LabExam, String> colAssignedStaff;
    @FXML private TableColumn<LabExam, String> colStatus;
    @FXML private TableColumn<LabExam, String> colDateRequested;

    @FXML private TextField tfSearch;
    @FXML private Button btnAdd;
    @FXML private Button btnUpdate;
    @FXML private Button btnDelete;
    @FXML private Button btnSearch;
    @FXML private Button btnReset;

    private Hospital hospital;
    private ObservableList<LabExam> labData;

    public void setHospital(Hospital hospital) {
        this.hospital = hospital;
        initializeData();
    }

    private void initializeData() {
        // Populate ComboBoxes
        cbExamType.setItems(FXCollections.observableArrayList("CBC", "Urinalysis", "FBS", "Lipid Profile",  "PCR", "X-Ray"));
        cbStatus.setItems(FXCollections.observableArrayList(LabExam.ORDERED, LabExam.IN_PROGRESS, LabExam.COMPLETED, LabExam.CANCELLED));

        cbAssignedStaff.setItems(FXCollections.observableArrayList(hospital.getStaffList()));

        // Initialize Table
        colRequestID.setCellValueFactory(new PropertyValueFactory<>("requestID"));
        colPatientName.setCellValueFactory(data -> {
            if (data.getValue().getPatient() != null)
                return new javafx.beans.property.SimpleStringProperty(data.getValue().getPatient().getName());
            else return new javafx.beans.property.SimpleStringProperty("");
        });
        colExamType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colAssignedStaff.setCellValueFactory(data -> {
            if (data.getValue().getStaff() != null)
                return new javafx.beans.property.SimpleStringProperty(data.getValue().getStaff().getName());
            else return new javafx.beans.property.SimpleStringProperty("");
        });
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colDateRequested.setCellValueFactory(new PropertyValueFactory<>("dateRequested"));

        labData = FXCollections.observableArrayList(hospital.getAllLabExams());
        tvLabRequests.setItems(labData);

        // Select table row to populate fields
        tvLabRequests.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                tfRequestID.setText(newSelection.getRequestID());
                tfPatientName.setText(newSelection.getPatient().getName());
                cbExamType.setValue(newSelection.getType());
                cbAssignedStaff.setValue(newSelection.getStaff());
                cbStatus.setValue(newSelection.getStatus());
                taNotes.setText(newSelection.getNotes());
            }
        });
    }

    @FXML
    private void addLabRequest() {
        if (tfPatientName.getText().isEmpty() || cbExamType.getValue() == null) return;

        // Find or create Patient from hospital list
        Patient patient = hospital.getPatientList().stream()
                .filter(p -> p.getName().equals(tfPatientName.getText()))
                .findFirst().orElse(null);


        LabExam labExam = new LabExam(cbExamType.getValue(), null, patient);
        labExam.setRequestID(tfRequestID.getText());
        labExam.setStaff(cbAssignedStaff.getValue());
        labExam.setStatus(cbStatus.getValue() != null ? cbStatus.getValue() : LabExam.ORDERED);
        labExam.setNotes(taNotes.getText());
        labExam.setDateRequested(java.time.LocalDateTime.now().toString());
        labExam.setHospital(hospital);

        hospital.getAllLabExams().add(labExam);
        labData.add(labExam);

        clearFields();
    }

    @FXML
    private void updateLabRequest() {
        LabExam selected = tvLabRequests.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        selected.setRequestID(tfRequestID.getText());
        selected.setType(cbExamType.getValue());
        selected.setStaff(cbAssignedStaff.getValue());
        selected.setStatus(cbStatus.getValue());
        selected.setNotes(taNotes.getText());


        tvLabRequests.refresh();
        clearFields();
    }

    @FXML
    private void deleteLabRequest() {
        LabExam selected = tvLabRequests.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        hospital.getAllLabExams().remove(selected);
        labData.remove(selected);
        clearFields();
    }

    @FXML
    private void searchLabRequests() {
        String search = tfSearch.getText().toLowerCase();
        if (search.isEmpty()) return;

        ObservableList<LabExam> filtered = FXCollections.observableArrayList();
        for (LabExam lab : hospital.getAllLabExams()) {
            if (lab.getRequestID().toLowerCase().contains(search) ||
                lab.getPatient().getName().toLowerCase().contains(search) ||
                lab.getType().toLowerCase().contains(search) ||
                (lab.getStaff() != null && lab.getStaff().getName().toLowerCase().contains(search)) ||
                lab.getStatus().toLowerCase().contains(search)) {
                filtered.add(lab);
            }
        }
        tvLabRequests.setItems(filtered);
    }

    @FXML
    private void resetSearch() {
        tfSearch.clear();
        tvLabRequests.setItems(labData);
    }

    private void clearFields() {
        tfRequestID.clear();
        tfPatientName.clear();
        cbExamType.getSelectionModel().clearSelection();
        cbAssignedStaff.getSelectionModel().clearSelection();
        cbStatus.getSelectionModel().clearSelection();
        taNotes.clear();
    }
}
