package ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.util.StringConverter;
import utils.AlertSystem;
import hospital.*;

public class LabRequestScene {

    private Hospital hospital;

    // FXML elements for input fields
    @FXML private TextField requestIdField;
    @FXML private ComboBox<Patient> patientComboBox;
    @FXML private ComboBox<String> examTypeComboBox;
    @FXML private ComboBox<Staff> staffComboBox;
    @FXML private ComboBox<String> statusComboBox;
    @FXML private TextArea notesTextArea;

    // FXML elements for buttons
    @FXML private Button addButton;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;
    @FXML private Button searchButton;
    @FXML private Button resetButton;

    // FXML elements for table
    @FXML private TableView<LabRequest> requestTable;
    @FXML private TableColumn<LabRequest, String> requestIdCol;
    @FXML private TableColumn<LabRequest, String> patientNameCol;
    @FXML private TableColumn<LabRequest, String> examTypeCol;
    @FXML private TableColumn<LabRequest, String> assignedStaffCol;
    @FXML private TableColumn<LabRequest, String> statusCol;
    @FXML private TableColumn<LabRequest, String> dateRequestedCol;

    // FXML element for search
    @FXML private TextField searchField;

    private LabRequest selectedRequest = null;

    // Initializes the scene components
    @FXML
    private void initialize() {
        setupTableColumns();
        setupComboBoxes();
        configureComboDisplays();
        setupEventHandlers();
        disableButtons();
        
        enableTableDeselection();  // ADDED: click empty table area to clear form
        resetFormAndSelection();  // ADDED: start with a clean form + no selection
        
    }

    // Sets up table column bindings
    private void setupTableColumns() {
        requestIdCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getRequestId()));
        patientNameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPatient().getName()));
        examTypeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getExamType()));
        assignedStaffCol.setCellValueFactory(data -> {
            Staff staff = data.getValue().getAssignedStaff();
            return new SimpleStringProperty(staff != null ? staff.getName() : "Not Assigned");
        });
        statusCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus()));
        dateRequestedCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDateRequested()));
    }

    // Sets up combo box options and display formats
    private void setupComboBoxes() {
        // Set exam types from LabExam constants
        examTypeComboBox.getItems().addAll(LabExam.getAvailableTypes());
        
        // Set status options from LabRequest constants
        statusComboBox.getItems().addAll(LabRequest.getAvailableStatuses());
        
        // UPDATED: Setup patient ComboBox to display patient names
        patientComboBox.setConverter(new StringConverter<Patient>() {
            @Override
            public String toString(Patient patient) {
                return patient == null ? "" : patient.getName() + " (" + patient.getID() + ")";
            }
            
            @Override
            public Patient fromString(String string) {
                return null; // Not needed for display
            }
        });
        
        // UPDATED: setup staff ComboBox to display staff names and roles
        staffComboBox.setConverter(new StringConverter<Staff>() {
            @Override
            public String toString(Staff staff) {
                return staff == null ? "" : staff.getName() + " | " + staff.getRole();
            }
            
            @Override
            public Staff fromString(String string) {
                return null; // not needed for display
            }
        });
        
        // Add prompt text to combo boxes
        patientComboBox.setPromptText("Select Patient...");
        examTypeComboBox.setPromptText("Select Exam Type...");
        staffComboBox.setPromptText("Select Staff...");
        statusComboBox.setPromptText("Select Status...");
    }

    // Sets up button and selection handlers
    private void setupEventHandlers() {
        addButton.setOnAction(e -> addLabRequest());
        updateButton.setOnAction(e -> updateLabRequest());
        deleteButton.setOnAction(e -> deleteLabRequest());
        searchButton.setOnAction(e -> searchRequests());
        resetButton.setOnAction(e -> resetSearch());
        
        // Patient selection auto-fills request ID
        patientComboBox.setOnAction(e -> autoFillRequestId());
        
        // Table selection handler
        requestTable.getSelectionModel().selectedItemProperty().addListener((obs, oldRequest, newRequest) -> {
            selectedRequest = newRequest;
            if (newRequest != null) {
                fillFormFromRequest(newRequest);
                updateButton.setDisable(false);
                deleteButton.setDisable(false);
            } else {
                clearForm();
                disableButtons();
            }
        });
        
        // Refresh data when scene becomes visible
        requestTable.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                refreshAllData();
            }
        });
        
        // ADDED: dynamic search while typing
        searchField.textProperty().addListener((obs, oldText, newText) -> searchRequests());
    }

    // ADDED: clicking on empty space in the table clears selection & form
    private void enableTableDeselection() {
        requestTable.setRowFactory(tv -> {
            TableRow<LabRequest> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (row.isEmpty()) {
                    resetFormAndSelection();
                }
            });
            return row;
        });
    }

    // Auto-fills request ID when patient is selected
    private void autoFillRequestId() {
        Patient selectedPatient = patientComboBox.getValue();
        if (selectedPatient != null) {
            requestIdField.setText(selectedPatient.getID());
        } else {
            requestIdField.clear();
        }
    }

    // Fills form with selected request data
    private void fillFormFromRequest(LabRequest request) {
        patientComboBox.setValue(request.getPatient());
        examTypeComboBox.setValue(request.getExamType());
        staffComboBox.setValue(request.getAssignedStaff());
        statusComboBox.setValue(request.getStatus());
        notesTextArea.setText(request.getNotes());
        requestIdField.setText(request.getRequestId());
        
        // Disable patient selection during update (as per requirements)
        patientComboBox.setDisable(true);
        requestIdField.setDisable(true);
    }

    // UPDATED: Clears all form fields
    private void clearForm() {
        requestIdField.clear();
        patientComboBox.getSelectionModel().clearSelection();
        patientComboBox.setValue(null);
        examTypeComboBox.getSelectionModel().clearSelection();
        examTypeComboBox.setValue(null);
        staffComboBox.getSelectionModel().clearSelection();
        staffComboBox.setValue(null);
        statusComboBox.getSelectionModel().clearSelection();
        statusComboBox.setValue(null);
        notesTextArea.clear();

        // Re-enable patient after clearing
        patientComboBox.setDisable(false);
        requestIdField.setDisable(false);
    }

    // ADDED: reset form + selection + buttons (like LabExamScene)
    private void resetFormAndSelection() {
        requestTable.getSelectionModel().clearSelection();
        selectedRequest = null;
        clearForm();
        disableButtons();
    }
    
    // Disables update and delete buttons
    private void disableButtons() {
        updateButton.setDisable(true);
        deleteButton.setDisable(true);
    }
    
    // ADDED: configure how combos display values + prompts
    private void configureComboDisplays() {
        // PATIENT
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

        patientComboBox.setButtonCell(new ListCell<Patient>() {
            @Override
            protected void updateItem(Patient item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("Select Patient...");
                } else {
                    setText(item.getName() + " (" + item.getID() + ")");
                }
            }
        });

        // STAFF
        staffComboBox.setCellFactory(cb -> new ListCell<Staff>() {
            @Override
            protected void updateItem(Staff item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getName() + " | " + item.getRole());
                }
            }
        });

        staffComboBox.setButtonCell(new ListCell<Staff>() {
            @Override
            protected void updateItem(Staff item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("Select Staff...");
                } else {
                    setText(item.getName() + " | " + item.getRole());
                }
            }
        });

        // EXAM TYPE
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
                    setText("Select Exam Type...");
                } else {
                    setText(item);
                }
            }
        });

        // STATUS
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
                    setText("Select Status...");
                } else {
                    setText(item);
                }
            }
        });
    }


    // Adds new lab request
    private void addLabRequest() {
        if (!validateForm()) return;

        Patient patient = patientComboBox.getValue();
        String examType = examTypeComboBox.getValue();
        Staff staff = staffComboBox.getValue();
        String status = statusComboBox.getValue();
        String notes = notesTextArea.getText();

        LabRequest newRequest = new LabRequest(patient, examType, staff, status, notes);
        hospital.addLabRequest(newRequest);
        
        // ADDED: show the generated ID in the field
        requestIdField.setText(newRequest.getRequestId());
        
        refreshAllData();
        clearForm();
        AlertSystem.showAlert(AlertType.INFORMATION, "Success", "Lab request added successfully.");
    }

    // Updates existing lab request
    private void updateLabRequest() {
        if (selectedRequest == null || !validateForm()) return;

        String examType = examTypeComboBox.getValue();
        Staff staff = staffComboBox.getValue();
        String status = statusComboBox.getValue();
        String notes = notesTextArea.getText();

        // Update the selected request with new values
        selectedRequest.setExamType(examType);
        selectedRequest.setAssignedStaff(staff);
        selectedRequest.setStatus(status);
        selectedRequest.setNotes(notes);
        
        refreshAllData();
        clearForm();
        AlertSystem.showAlert(AlertType.INFORMATION, "Success", "Lab request updated successfully.");
        
    }

    // Deletes selected lab request
    private void deleteLabRequest() {
        if (selectedRequest == null) return;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText(null);
        confirm.setContentText("Delete lab request " + selectedRequest.getRequestId() + "?");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            hospital.removeLabRequest(selectedRequest);
            refreshAllData();
            clearForm();
            disableButtons();
            AlertSystem.showAlert(AlertType.INFORMATION, "Success", "Lab request deleted successfully.");
        }
    }

    // Searches requests by keyword
    private void searchRequests() {
    	if (hospital == null) return;  // ADDED: safety guard
    	
        String query = searchField.getText().trim().toLowerCase();
        
        if (query.isEmpty()) {
            refreshTable();
            return;
        }

        ObservableList<LabRequest> filtered = FXCollections.observableArrayList();
        for (LabRequest request : hospital.getAllLabRequests()) {
            if (request.getRequestId().toLowerCase().contains(query) ||
                request.getPatient().getName().toLowerCase().contains(query) ||
                request.getExamType().toLowerCase().contains(query) ||
                (request.getAssignedStaff() != null && request.getAssignedStaff().getName().toLowerCase().contains(query)) ||
                request.getStatus().toLowerCase().contains(query) ||
                request.getDateRequested().toLowerCase().contains(query)) {
                filtered.add(request);
            }
        }
        
        requestTable.setItems(filtered);
    }

    // Resets search and shows all requests
    private void resetSearch() {
        searchField.clear();
        refreshTable();
    }

    // Validates form inputs
    private boolean validateForm() {
        if (patientComboBox.getValue() == null) {
        	AlertSystem.showAlert(AlertType.ERROR, "Error", "Please select a patient.");
            return false;
        }
        if (examTypeComboBox.getValue() == null) {
        	AlertSystem.showAlert(AlertType.ERROR, "Error", "Please select an exam type.");
            return false;
        }
        if (staffComboBox.getValue() == null) {
        	AlertSystem.showAlert(AlertType.ERROR, "Error", "Please assign a staff member.");
            return false;
        }
        if (statusComboBox.getValue() == null) {
        	AlertSystem.showAlert(AlertType.ERROR, "Error", "Please select a status.");
            return false;
        }
        return true;
    }

    // Refreshes table with current data
    private void refreshTable() {
        if (hospital != null) {
            requestTable.setItems(FXCollections.observableArrayList(hospital.getAllLabRequests()));
            requestTable.refresh(); // Force table to update
        }
    }
    
    // Refreshes all data including dropdowns
    private void refreshAllData() {
        if (hospital != null) {
            // Refresh patient dropdown
            patientComboBox.setItems(FXCollections.observableArrayList(hospital.getPatientList()));
            
            // Refresh staff dropdown
            staffComboBox.setItems(FXCollections.observableArrayList(hospital.getStaffList()));
            
            // Refresh table
            refreshTable();
        }
    }

    // Sets hospital and populates dropdowns
    public void setHospital(Hospital hospital) {
        this.hospital = hospital;
        refreshAllData();
    }
    
    // Public method to refresh data from other scenes
    public void refreshData() {
        refreshAllData();
    }
}