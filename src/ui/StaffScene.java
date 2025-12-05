
package ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import utils.AlertSystem;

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
    @FXML private Button resetButton;
    @FXML private ImageView imageView;
    // UPDATED
    @FXML private ComboBox<String> filterRoleCombo;
    @FXML private ComboBox<String> filterStatusCombo;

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

        // Setup role combo box with allowed roles
        roleCombo.getItems().addAll(
                Staff.MEDTECH,
                Staff.PATHOLOGIST,
                Staff.PHLEBOTOMIST,
                Staff.CLERK,
                Staff.OTHER
        );
        roleCombo.setButtonCell(new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("Select role...");  // default prompt text
                } else {
                    setText(item);
                }
            }
        });

        // Setup status combo box with ACTIVE/INACTIVE 
        statusCombo.getItems().addAll(
                Staff.ACTIVE,
                Staff.INACTIVE
        );
        statusCombo.setButtonCell(new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("Select status...");  // default prompt text
                } else {
                    setText(item);
                }
            }
        });
        
        // ROLE filter options
        filterRoleCombo.getItems().addAll(
                Staff.MEDTECH,
                Staff.PATHOLOGIST,
                Staff.PHLEBOTOMIST,
                Staff.CLERK,
                Staff.OTHER
        );
        filterRoleCombo.setOnAction(e -> searchStaff());
        filterRoleCombo.setEditable(true);

        // STATUS filter options
        filterStatusCombo.getItems().addAll(
                Staff.ACTIVE,
                Staff.INACTIVE
        );
        filterStatusCombo.setOnAction(e -> searchStaff());


        // connect button clicks to their corresponding methods
        addButton.setOnAction(e -> addStaff());
        deleteButton.setOnAction(e -> deleteStaff());
        updateButton.setOnAction(e -> updateStaff());

        // table is filtered as user types
        findField.textProperty().addListener((obs, oldText, newText) -> searchStaff());

        // when user presses Enter in name field, attempt to add staff
        nameField.setOnAction(e -> addStaff());

        // reset button clears search field and reloads table
        resetButton.setOnAction(e -> {
            findField.clear();

            if (filterRoleCombo != null) {
                filterRoleCombo.getSelectionModel().clearSelection();
                filterRoleCombo.setValue(null);
            }
            if (filterStatusCombo != null) {
                filterStatusCombo.getSelectionModel().clearSelection();
                filterStatusCombo.setValue(null);
            }

            refreshStaffTable();
        });


        //initially disable update/delete until a row is selected
        updateButton.setDisable(true);
        deleteButton.setDisable(true);

        // when a row is selected, enable update/delete and fill form
        // when selection is cleared, disable buttons and clear form fields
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
        
        // allow clicking empty space to clear selection & fields
        staffTable.setRowFactory(tv -> {
            TableRow<Staff> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (row.isEmpty()) {
                    staffTable.getSelectionModel().clearSelection();
                }
            });
            return row;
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
        refreshStaffTable();  // reload table to see changes
    }

   
    // if name exists, offers to update existing staff via confirmation alert
    // else create a new Staff, add to hospital, then refresh table
    private void addStaff() {
    	// trim unnecessary
        String name = nameField.getText().trim();

        // name must not be empty
        if (name.isEmpty()) {
            AlertSystem.showAlert(Alert.AlertType.WARNING, "Missing name", "Please enter a staff name.");
            return;
        }

        // get role and status from form fields
        String role = roleCombo.getValue();
        String status = statusCombo.getValue();

        // validate role selection
        if (role == null || role.isEmpty()) {
        	AlertSystem.showAlert(Alert.AlertType.WARNING, "Missing role", "Please select a role.");
            return;
        }

        // validate status selection
        if (status == null || status.isEmpty()) {
        	AlertSystem.showAlert(Alert.AlertType.WARNING, "Missing status", "Please select a status.");
            return;
        }

        // check if a staff member with the same name already exists
        Staff existingStaff = null;
        for (Staff s : hospital.getStaffList()) {
            if (s.getName().equalsIgnoreCase(name)) {
                existingStaff = s;  // then it already exists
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
                // if user clicks "update", update with the details from the form
                existingStaff.setRole(role);
                existingStaff.setStatus(status);

                // console debugger
                System.out.println("Updated Staff: " + existingStaff.getName() + " | Role: " + existingStaff.getRole() +  " | Status: " + existingStaff.getStatus());

                // refresh table and reselect updated staff
                refreshStaffTable();
                staffTable.getSelectionModel().select(existingStaff);
                AlertSystem.showAlert(Alert.AlertType.INFORMATION, "Success", "Staff details updated successfully.");
            }
            
            return;  // else don't update existing staff
        }

        // if no duplicate staff found, create a new staff member instrad
        Staff newStaff = new Staff(name, role);
        newStaff.setStatus(status);
        hospital.addStaff(newStaff);

        // debugger in console
        System.out.println("Added New Staff: " + newStaff.getName() + " | Role: " + newStaff.getRole() + " | Status: " + newStaff.getStatus());

        // refresh table and select the newly added staff
        refreshStaffTable();
        staffTable.getSelectionModel().select(newStaff);

        // clear fields after adding new staff
        clearFields();

        AlertSystem.showAlert(Alert.AlertType.INFORMATION, "Success", "New staff member added successfully.");
    }

    
    // resets input fields to their default states
    private void clearFields() {
        nameField.clear();
        roleCombo.getSelectionModel().clearSelection();
        roleCombo.setValue(null);  // buttonCell shows "Select role..."
        statusCombo.getSelectionModel().clearSelection();
        statusCombo.setValue(null);  // buttonCell shows "Select status..."
    }


    // ensures a staff is selected
    // Prevents deletion of ACTIVE staff
    private void deleteStaff() {
        Staff selected = staffTable.getSelectionModel().getSelectedItem();  // retrieve selected
        if (selected == null) {  // just in case user is able to press delete btn even without selecting anything
        	AlertSystem.showAlert(Alert.AlertType.WARNING, "No selection", "Please select a staff member to delete.");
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
        	AlertSystem.showAlert(Alert.AlertType.ERROR, "Cannot delete", "This staff member is Active. Set them to Inactive first.");
            return;
        }

        // perform deletion
        hospital.deleteStaff(selected);

        // reapply current search filter so list remains filtered after delete
        searchStaff();
    }

    
    // if new name clashes with another staff, offers to update that staff instead
    // else updates the currently selected Staff and refreshes table
    @FXML
    private void updateStaff() {
        // get the selected staff from the table
        Staff selected = staffTable.getSelectionModel().getSelectedItem();
        if (selected == null) {  // in case user is able to press update btn even without selecting anything
        	AlertSystem.showAlert(Alert.AlertType.WARNING, "No selection", "Please select a staff member to update.");
            return;
        }
        
        // get values
        String newName = nameField.getText().trim();
        String newRole = roleCombo.getValue();
        String newStatus = statusCombo.getValue();

        // check all input fields
        if (newName.isEmpty() || newRole == null || newRole.isEmpty() || newStatus == null || newStatus.isEmpty()) {
        	AlertSystem.showAlert(Alert.AlertType.WARNING, "Missing information", "Please ensure all fields are filled.");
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
            alert.getDialogPane().applyCss();
            ButtonBar bar = (ButtonBar) alert.getDialogPane().lookup(".button-bar");
            if (bar != null) {
                bar.setButtonOrder(ButtonBar.BUTTON_ORDER_NONE);
            }

            // show the alert and wait for the user's response
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == updateButtonType) {
                // if the user clicks "update", update that existing staff
                existingStaff.setRole(newRole);
                existingStaff.setStatus(newStatus);

                // debugger in console
                System.out.println("Updated Staff: " + existingStaff.getName() + " | Role: " + existingStaff.getRole() +  " | Status: " + existingStaff.getStatus());

                // refresh the table and reselect that staff
                searchStaff();  // retain search field
                staffTable.getSelectionModel().select(existingStaff);
                AlertSystem.showAlert(Alert.AlertType.INFORMATION, "Success", "Staff details updated successfully.");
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
            AlertSystem.showAlert(Alert.AlertType.INFORMATION, "Success", "Staff details updated successfully.");
        }
    }

    
    // reloads table to reflect changes
    private void refreshStaffTable() {
        if (hospital == null) {
        	return;
        }

        //convert the hospital's staff list into an ObservableList for the table
        ObservableList<Staff> data = FXCollections.observableArrayList(hospital.getStaffList());
        staffTable.setItems(data);  // update table items
        staffTable.refresh();       //  refresh to reflect changes
    }

    
    // reads text from findField + separate role and status filters
    private void searchStaff() {
        if (hospital == null) {
            return;
        }

        String query = (findField.getText() == null) ? "" : findField.getText().trim().toLowerCase();

        String roleFilter = (filterRoleCombo   == null) ? null : filterRoleCombo.getValue();
        String statusFilter = (filterStatusCombo == null) ? null : filterStatusCombo.getValue();

        ObservableList<Staff> filtered = FXCollections.observableArrayList();

        for (Staff s : hospital.getStaffList()) {
            String id     = s.getID().toLowerCase();
            String name   = s.getName().toLowerCase();
            String role   = s.getRole();
            String status = s.getStatus();

            // text search: id or name
            boolean matchesSearch =
                    query.isEmpty() ||
                    id.contains(query) ||
                    name.contains(query);

            // role filter: exact match on role constant
            boolean matchesRole =
                    roleFilter == null || roleFilter.isEmpty() ||
                    (role != null && role.equalsIgnoreCase(roleFilter));

            // status filter: exact match on ACTIVE/INACTIVE
            boolean matchesStatus =
                    statusFilter == null || statusFilter.isEmpty() ||
                    (status != null && status.equalsIgnoreCase(statusFilter));

            if (matchesSearch && matchesRole && matchesStatus) {
                filtered.add(s);
            }
        }

        staffTable.setItems(filtered);
        staffTable.refresh();
    }
   
}
