package ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import java.util.Optional;

import hospital.*;

public class StaffScene {

    private Hospital hospital;

    @FXML private TableView<Staff> staffTable;
    @FXML private TableColumn<Staff, String> idCol;
    @FXML private TableColumn<Staff, String> nameCol;
    @FXML private TableColumn<Staff, String> roleCol;
    @FXML private TableColumn<Staff, String> statusCol;

    @FXML private TextField nameField;
    @FXML private ComboBox<String> roleCombo;
    @FXML private ComboBox<String> statusCombo;
    @FXML private Button addButton;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;
    @FXML private TextField findField;
    @FXML private Button searchButton;
    @FXML private Button resetButton;
    @FXML private ImageView imageView;

    public StaffScene() {
        // No-arg constructor for FXML
    }

    // runs automatically after FXML is loaded
    // Binds tablecols to Staff
    // Sets combo box options
    // Connects button actions and Enter-key behavior
    // Sets up selection listener for enabling/disabling buttons
    @FXML
    private void initialize() {
        // Bind each table column to a specific Staff property
        idCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getID()));
        nameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));
        roleCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getRole()));
        statusCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus()));

        // Set preferred widths for table columns
        idCol.setPrefWidth(80);    
        nameCol.setPrefWidth(300);
        roleCol.setPrefWidth(120);
        statusCol.setPrefWidth(120);

        // Setup role combo box with allowed roles and pre-select first = Medtech
        roleCombo.getItems().addAll(
                Staff.MEDTECH,
                Staff.PATHOLOGIST,
                Staff.PHLEBOTOMIST,
                Staff.CLERK,
                Staff.OTHER
        );
        roleCombo.getSelectionModel().selectFirst();

        // Setup status combo box with ACTIVE/INACTIVE and pre-select first = active
        statusCombo.getItems().addAll(
                Staff.ACTIVE,
                Staff.INACTIVE
        );
        statusCombo.getSelectionModel().selectFirst();

        // Connect button clicks to their corresponding methods
        addButton.setOnAction(e -> addStaff());
        deleteButton.setOnAction(e -> deleteStaff());
        updateButton.setOnAction(e -> updateStaff());
        searchButton.setOnAction(e -> searchStaff());

        // When user presses Enter in search field, apply search
        findField.setOnAction(e -> searchStaff());

        // When user presses Enter in name field, attempt to add staff
        nameField.setOnAction(e -> addStaff());

        // Reset button clears search field and reloads table
        resetButton.setOnAction(e -> {
            findField.clear();
            refreshStaffTable();
        });

        // Initially disable update/delete until a row is selected
        updateButton.setDisable(true);
        deleteButton.setDisable(true);

        // Listen to table selection:
        // - when a row is selected, enable update/delete and fill form
        // - when selection is cleared, disable buttons and clear form fields
        staffTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null) {
                updateButton.setDisable(true);
                deleteButton.setDisable(true);
                clearFields(); // clear fields if no row is selected
            } else {
                updateButton.setDisable(false);
                deleteButton.setDisable(false);
                // update form fields with selected staff's data
                updateFieldsFromSelection(newValue);
            }
        });
    }

    
    // Copies data from the selected Staff into the input fields
    private void updateFieldsFromSelection(Staff selectedStaff) {
        nameField.setText(selectedStaff.getName());        
        roleCombo.setValue(selectedStaff.getRole());       
        statusCombo.setValue(selectedStaff.getStatus());      
    }

   
    // sets Hospital and creates one sample staff, then loads table
    public void setHospital(Hospital hospital) {
        this.hospital = hospital;

        // sample staff
        Staff mylene = new Staff("Mylah", Staff.MEDTECH);
        mylene.setStatus(Staff.ACTIVE);
        hospital.addStaff(mylene);

        refreshStaffTable();  // reload table to see changes
    }

   
    // Validates inputs
    // If name exists, offers to update existing staff via confirmation alert
    // Otherwise, create a new Staff, add to hospital, then refresh table
    private void addStaff() {
    	// trim unnecessary
        String name = nameField.getText().trim();

        // name must not be empty
        if (name.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Missing name", "Please enter a staff name.");
            return;
        }

        // get role and status from form fields
        String role = roleCombo.getValue();
        String status = statusCombo.getValue();

        // validate role selection
        if (role == null || role.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Missing role", "Please select a role.");
            return;
        }

        // Default status to INACTIVE if not chosen PS I think this won't run but just because...
        if (status == null || status.isEmpty()) {
            status = Staff.INACTIVE;  // Default to INACTIVE if no status is selected
        }

        // Check if a staff member with the same name already exists
        Staff existingStaff = null;
        for (Staff s : hospital.getStaffList()) {
            if (s.getName().equalsIgnoreCase(name)) {
                existingStaff = s;
                break;
            }
        }

        // if staff with same name exists, show confirmation dialog to update instead of adding
        if (existingStaff != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Duplicate Staff");
            alert.setHeaderText("Staff member " + existingStaff.getName() + " already exists.");
            alert.setContentText("Do you want to update " + existingStaff.getName() + "'s details with the current inputs?");

            // "update" is treated as ok (or Enter), "cancel" is cancel (or Esc)
            ButtonType updateButtonType = new ButtonType("Update", ButtonBar.ButtonData.OK_DONE);
            ButtonType cancelButtonType = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
            alert.getButtonTypes().setAll(updateButtonType, cancelButtonType);

            // force align buttons to the right side in the button bar bcs apparently that's not a normal thing
            alert.getDialogPane().applyCss();
            ButtonBar bar = (ButtonBar) alert.getDialogPane().lookup(".button-bar");
            bar.setButtonOrder(ButtonBar.BUTTON_ORDER_NONE);

            // show the dialog and respond to user's choice
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == updateButtonType) {
                // If user clicks "update", update with the details from the form
                existingStaff.setRole(role);
                existingStaff.setStatus(status);

                // console debugger
                System.out.println("Updated Staff: " + existingStaff.getName() + " | Role: " + existingStaff.getRole() +  " | Status: " + existingStaff.getStatus());

                // Refresh table and reselect updated staff
                refreshStaffTable();
                staffTable.getSelectionModel().select(existingStaff);
                showAlert(Alert.AlertType.INFORMATION, "Success", "Staff details updated successfully.");
            }
            
            return;  // else don't create a new staff
        }

        // if no duplicate staff found, create a new staff member
        Staff newStaff = new Staff(name, role);
        newStaff.setStatus(status);
        hospital.addStaff(newStaff);

        // Debugger in console
        System.out.println("Added New Staff: " + newStaff.getName() + " | Role: " + newStaff.getRole() + " | Status: " + newStaff.getStatus());

        // Refresh table and select the newly added staff
        refreshStaffTable();
        staffTable.getSelectionModel().select(newStaff);

        // Clear fields after adding the new staff member
        clearFields();

        showAlert(Alert.AlertType.INFORMATION, "Success", "New staff member added successfully.");
    }

    
    // Resets input fields to their default states
    private void clearFields() {
        nameField.clear();
        roleCombo.getSelectionModel().selectFirst();
        statusCombo.getSelectionModel().select(Staff.INACTIVE);
    }

    
    // Ensures a staff is selected
    // Prevents deletion of ACTIVE staff
    private void deleteStaff() {
        Staff selected = staffTable.getSelectionModel().getSelectedItem();  // retrieve selected
        if (selected == null) {  // just in case user is able to press delete btn even without selecting anything
            showAlert(Alert.AlertType.WARNING, "No selection", "Please select a staff member to delete.");
            return;
        }

        // confirmation dialog before deleting staff
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete staff");
        confirm.setHeaderText(null);
        confirm.setContentText("Delete " + selected.getName() + " (" + selected.getID() + ")?");
        var result = confirm.showAndWait();
        if (result.isEmpty() || result.get() != ButtonType.OK) {
            return;
        }

        // DO NOT allow deletion of active staff
        if (Staff.ACTIVE.equals(selected.getStatus())) {
            showAlert(Alert.AlertType.ERROR, "Cannot delete", "This staff member is Active. Set them to Inactive first.");
            return;
        }

        // delete
        hospital.deleteStaff(selected);

        // reapply current search filter so list remains filtered after delete
        searchStaff();
    }

    
    // If new name clashes with another staff, offers to update that staff instead
    // else updates the currently selected Staff and refreshes table
    @FXML
    private void updateStaff() {
        // get the selected staff from the table
        Staff selected = staffTable.getSelectionModel().getSelectedItem();
        if (selected == null) {  // in case user is able to press update btn even without selecting anything
            showAlert(Alert.AlertType.WARNING, "No selection", "Please select a staff member to update.");
            return;
        }
        
        // get values
        String newName = nameField.getText().trim();
        String newRole = roleCombo.getValue();
        String newStatus = statusCombo.getValue();

        // check all input fields
        if (newName.isEmpty() || newRole == null || newRole.isEmpty() || newStatus == null || newStatus.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Missing information", "Please ensure all fields are filled.");
            return;
        }

        // check if a staff member with the new name already exists (different ID)
        Staff existingStaff = null;
        for (Staff s : hospital.getStaffList()) {
            if (s.getName().equalsIgnoreCase(newName) && !s.getID().equals(selected.getID())) {
                existingStaff = s;
                break;
            }
        }

        // if another staff with the new name exists, prompt to update that one instead
        if (existingStaff != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Duplicate Staff");
            alert.setHeaderText("Staff member " + existingStaff.getName() + " already exists.");
            alert.setContentText("Do you want to update " + existingStaff.getName() + "'s details with the current inputs?");

            // "Update" is main action, "Cancel" can be closed with Esc
            ButtonType updateButtonType = new ButtonType("Update");
            ButtonType cancelButtonType = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
            alert.getButtonTypes().setAll(updateButtonType, cancelButtonType);

            // modify button bar alignment
            DialogPane dialogPane = alert.getDialogPane();
            HBox buttonBar = (HBox) dialogPane.lookup(".button-bar"); 

            // align buttons to the right side
            buttonBar.setAlignment(Pos.CENTER_RIGHT);
            buttonBar.setSpacing(1000);

            // show the alert and wait for the user's response
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == updateButtonType) {
                // If the user clicks "update", update that existing staff
                existingStaff.setRole(newRole);
                existingStaff.setStatus(newStatus);

                // Debugger in console
                System.out.println("Updated Staff: " + existingStaff.getName() + " | Role: " + existingStaff.getRole() +  " | Status: " + existingStaff.getStatus());

                // Refresh the table and reselect that staff
                searchStaff();  // retain search field
                staffTable.getSelectionModel().select(existingStaff);
                showAlert(Alert.AlertType.INFORMATION, "Success", "Staff details updated successfully.");
            }

        } else {
            // if no staff with the new name exists, update the currently selected staff
            selected.setName(newName);
            selected.setRole(newRole);
            selected.setStatus(newStatus);

            // console debugger
            System.out.println("Updated Staff: " + selected.getName() + " | Role: " + selected.getRole() + " | Status: " + selected.getStatus());

            // refresh the table and reselect updated staff
            searchStaff();  // retain search field
            staffTable.getSelectionModel().select(selected);
            showAlert(Alert.AlertType.INFORMATION, "Success", "Staff details updated successfully.");
        }
    }

    
    // Reloads table
    private void refreshStaffTable() {
        if (hospital == null) return;

        //c onvert the hospital's staff list into an ObservableList for the table
        ObservableList<Staff> data = FXCollections.observableArrayList(hospital.getStaffList());
        staffTable.setItems(data);  // update table items
        staffTable.refresh();       //  refresh to reflect changes
    }

    
    // Reads text from findField
    // If empty, loads full table
    // else filters staff by ID, name, role (i.e. if contains...)
    // or status (exact or prefix match like "act" -> "active")
    private void searchStaff() {
        String query = findField.getText().trim().toLowerCase();

        // if search is empty, show full list
        if (query.isEmpty()) {
            refreshStaffTable();
            return;
        }
        ObservableList<Staff> filtered = FXCollections.observableArrayList();

        // check each staff depending on query
        for (Staff s : hospital.getStaffList()) {
            String id     = s.getID().toLowerCase();
            String name   = s.getName().toLowerCase();
            String role   = s.getRole().toLowerCase();
            String status = s.getStatus().toLowerCase();

            boolean matchesId     = id.contains(query);
            boolean matchesName   = name.contains(query);
            boolean matchesRole   = role.contains(query);

            // exact/prefix match for status so "active" != "inactive"
            boolean matchesStatus = status.equals(query) || status.startsWith(query);

            if (matchesId || matchesName || matchesRole || matchesStatus) {
                filtered.add(s);
            }
        }

        // show only the matching staff in the table
        staffTable.setItems(filtered);
    }

   
    // show alert with given type, title, message
    // esc key will close 
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
