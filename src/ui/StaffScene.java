package ui;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.stage.Modality;

import hospital.*;

public class StaffScene {

    private final Scene scene;
    private final Hospital hospital;

    private ListView<String> staffListView;
    private TextField nameField;
    private ComboBox<String> roleCombo;
    private ComboBox<String> statusCombo;
    private Button addButton;
    private Button updateButton;
    private Button deleteButton;
    private TextField findField;
    private Button searchButton;
    private Button resetButton;

    public StaffScene(Stage stage, Hospital hospital) {
    	this.hospital = hospital;
    	
        BorderPane root = new BorderPane();
        root.setTop(createTopBar());
        root.setCenter(createMainContent());
        this.scene = new Scene(root, 860, 320);
    }

    private Node createTopBar() {
        Button staffButton = new Button("Staff");
        Button patientsButton = new Button("Patients");
        Button labExamsButton = new Button("Lab Exams");
        Button labRequestsButton = new Button("Lab Requests");
        Button logbookButton = new Button("Logbook");
        staffButton.setDisable(true); // since this is current screen

        Label titleLabel = new Label("Hospital Laboratory Logger");
        
        // init. region
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        // header buttons
        HBox topBar = new HBox(10,
                staffButton,
                patientsButton,
                labExamsButton,
                labRequestsButton,
                logbookButton,
                spacer,
                titleLabel
        );
        topBar.setPadding(new Insets(10));
        return topBar;
    }

    private Node createMainContent() {
        // for staff list
        staffListView = new ListView<>();
        staffListView.setPrefWidth(300);
        
        // sample data
        Staff mylene = new Staff("Mylene", Staff.MEDTECH);
        mylene.setStatus(Staff.ACTIVE);
        hospital.addStaff(mylene);
        refreshStaffListView();  // make changes reflect
        
        // for right side
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(10));
        
        // for name
        Label nameLabel = new Label("Name:");
        nameField = new TextField();
        nameField.setPromptText("Full name");
        
        // for role
        Label roleLabel = new Label("Role:");
        roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll(
                Staff.MEDTECH,
                Staff.PATHOLOGIST,
                Staff.PHLEBOTOMIST,
                Staff.CLERK,
                Staff.OTHER
        );        
        roleCombo.getSelectionModel().selectFirst();
        
        // for status
        Label statusLabel = new Label("Status:");
        statusCombo = new ComboBox<>();
        statusCombo.getItems().addAll(
                Staff.ACTIVE,
                Staff.INACTIVE
        );
        statusCombo.getSelectionModel().selectFirst();
        
        // for buttons (1st set)
        addButton = new Button("Add");
        updateButton = new Button("Update");
        deleteButton = new Button("Delete");

        // for 2nd set
        Label findLabel = new Label("Find:");
        findField = new TextField();
        findField.setPromptText("Search name/role/status");
        searchButton = new Button("Search");
        resetButton = new Button("Reset");

        // Row 1: Name
        form.add(nameLabel, 0, 0);
        form.add(nameField, 1, 0, 3, 1);

        // Row 2: Role + Status
        form.add(roleLabel, 0, 1);
        form.add(roleCombo, 1, 1);
        form.add(statusLabel, 2, 1);
        form.add(statusCombo, 3, 1);

        // Row 3: buttons
        form.add(addButton, 0, 2);
        form.add(updateButton, 1, 2);
        form.add(deleteButton, 2, 2);

        // Row 4: line separator
        Separator sep = new Separator();
        form.add(sep, 0, 3, 4, 1);

        // Row 5: Find + Search/Reset
        form.add(findLabel, 0, 4);
        form.add(findField, 1, 4);
        form.add(searchButton, 2, 4);
        form.add(resetButton, 3, 4);
        
//        // Button functionalities
//        addButton.setOnAction(e -> addStaff());
//        deleteButton.setOnAction(e -> deleteStaff());
//        updateButton.setOnAction(e -> updateStaff());
//        searchButton.setOnAction(e -> searchStaff());
//        resetButton.setOnAction(e -> {
//            findField.clear();
//            refreshStaffListView();
//        });
        
        // compile in a splitPane
        SplitPane splitPane = new SplitPane();
        splitPane.getItems().addAll(staffListView, form);
        splitPane.setDividerPositions(0.35);
        BorderPane.setMargin(splitPane, new Insets(10));
        return splitPane;
    }

    private void addStaff() {
        String name = nameField.getText().trim();
        // debugger
        if (name.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Missing name",
                    "Please enter a staff name.");
            return;
        }

        String role = roleCombo.getValue();
        // debugger
        if (role == null || role.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Missing role",
                    "Please select a role.");
            return;
        }

        String status = statusCombo.getValue();
        // debugger
        if (status == null || status.isEmpty()) {
            status = Staff.INACTIVE;
        }

        // Create staff
        Staff newStaff = new Staff(name, role);
        newStaff.setStatus(status);

        // Add to hospital (which should also log the action)
        hospital.addStaff(newStaff);

        // Refresh UI list
        refreshStaffListView();

        // Select the newly-added staff
        staffListView.getSelectionModel().selectLast();

        // Reset fields after 
        nameField.clear();
        roleCombo.getSelectionModel().selectFirst();
        statusCombo.getSelectionModel().select(Staff.INACTIVE);
    }

    private void deleteStaff() {
        String selectedItem = staffListView.getSelectionModel().getSelectedItem();
        if (selectedItem == null) {
            showAlert(Alert.AlertType.WARNING, "No selection",
                    "Please select a staff member to delete.");
            return;
        }

        // Extract ID
        String id = selectedItem.split("\\s+")[0];

        Staff selected = null;
        for (Staff s : hospital.getStaffList()) {
            if (s.getID().equals(id)) {
                selected = s;
                break;
            }
        }

        if (selected == null) {
            showAlert(Alert.AlertType.ERROR, "Error",
                    "Could not find the selected staff in the hospital data.");
            return;
        }

        // Confirm
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete staff");
        confirm.setHeaderText(null);
        confirm.setContentText("Delete " + selected.getName() +
                               " (" + selected.getID() + ")?");
        var result = confirm.showAndWait();
        if (result.isEmpty() || result.get() != ButtonType.OK) {
            return;
        }

        // Prevent deleting ACTIVE staff
        if (Staff.ACTIVE.equals(selected.getStatus())) {
            showAlert(Alert.AlertType.ERROR, "Cannot delete",
                    "This staff member is Active. Set them to Inactive first.");
            return;
        }

        hospital.deleteStaff(selected);
        refreshStaffListView();
    }

    private void updateStaff() {
        String selectedItem = staffListView.getSelectionModel().getSelectedItem();
        if (selectedItem == null) {
            showAlert(Alert.AlertType.WARNING, "No selection",
                    "Please select a staff member to update.");
            return;
        }

        // Extract ID: first token (e.g., "STF-1 | fullName=...")
        String id = selectedItem.split("\\s+")[0];

        Staff found = null;
        for (Staff s : hospital.getStaffList()) {
            if (s.getID().equals(id)) {
                found = s;
                break;
            }
        }

        if (found == null) {
            showAlert(Alert.AlertType.ERROR, "Error",
                    "Could not find the selected staff in the hospital data.");
            return;
        }

        final Staff staffToUpdate = found;

        // Build popup
        Stage dialog = new Stage();
        dialog.initOwner(scene.getWindow());
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Update Staff: " + staffToUpdate.getName());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(15));

        // Current values (for display only)
        Label currentNameLabel = new Label("Current name: " + staffToUpdate.getName());
        Label currentRoleLabel = new Label("Current role: " + staffToUpdate.getRole());
        Label currentStatusLabel = new Label("Current status: " + staffToUpdate.getStatus());

        // New values (user can leave blank/unselected to retain)
        Label newNameLabel = new Label("New name:");
        TextField newNameField = new TextField();
        newNameField.setPromptText("Leave blank to keep current");

        Label newRoleLabel = new Label("New role:");
        ComboBox<String> newRoleCombo = new ComboBox<>();
        newRoleCombo.getItems().addAll(
                Staff.MEDTECH,
                Staff.PATHOLOGIST,
                Staff.PHLEBOTOMIST,
                Staff.CLERK,
                Staff.OTHER
        );
        newRoleCombo.setPromptText("Leave unselected to keep current");

        Label newStatusLabel = new Label("New status:");
        ComboBox<String> newStatusCombo = new ComboBox<>();
        newStatusCombo.getItems().addAll(
                Staff.ACTIVE,
                Staff.INACTIVE
        );
        newStatusCombo.setPromptText("Leave unselected to keep current");

        // Layout rows
        int row = 0;
        grid.add(currentNameLabel, 0, row, 2, 1); row++;
        grid.add(currentRoleLabel, 0, row, 2, 1); row++;
        grid.add(currentStatusLabel, 0, row, 2, 1); row++;

        row++;
        grid.add(newNameLabel, 0, row);
        grid.add(newNameField, 1, row); row++;

        grid.add(newRoleLabel, 0, row);
        grid.add(newRoleCombo, 1, row); row++;

        grid.add(newStatusLabel, 0, row);
        grid.add(newStatusCombo, 1, row); row++;

        // Buttons
        Button confirmButton = new Button("Confirm");
        Button cancelButton = new Button("Cancel");

        HBox buttons = new HBox(10, confirmButton, cancelButton);
        grid.add(buttons, 0, ++row, 2, 1);

        // Button actions
        confirmButton.setOnAction(e -> {
            boolean changed = false;

            String newName = newNameField.getText().trim();
            if (!newName.isEmpty()) {
                staffToUpdate.setName(newName);
                changed = true;
            }

            String newRole = newRoleCombo.getValue();
            if (newRole != null && !newRole.isEmpty()) {
                staffToUpdate.setRole(newRole);
                changed = true;
            }

            String newStatus = newStatusCombo.getValue();
            if (newStatus != null && !newStatus.isEmpty()) {
                staffToUpdate.setStatus(newStatus);
                changed = true;
            }

            if (!changed) {
                showAlert(Alert.AlertType.INFORMATION, "No changes",
                        "No new values entered. Existing data was kept.");
            } else {
                refreshStaffListView();
                showAlert(Alert.AlertType.INFORMATION, "Success",
                        "Staff details updated successfully.");
            }

            dialog.close();
        });

        cancelButton.setOnAction(e -> dialog.close());

        Scene dialogScene = new Scene(grid);
        dialog.setScene(dialogScene);
        dialog.showAndWait();
    }


    
    private void searchStaff() {
        String query = findField.getText().trim().toLowerCase();

        staffListView.getItems().clear();

        // If query is empty, just show everything again
        if (query.isEmpty()) {
            refreshStaffListView();
            return;
        }

        for (Staff s : hospital.getStaffList()) {
            String details = (s.getID() + " " +
                               s.getName() + " " +
                               s.getRole() + " " +
                               s.getStatus()).toLowerCase();
            if (details.contains(query)) {
                staffListView.getItems().add(formatStaff(s));
            }
        }
    }

    
    // make changes show
    private void refreshStaffListView() {
        staffListView.getItems().clear();
        for (Staff s : hospital.getStaffList()) {
            staffListView.getItems().add(formatStaff(s));
        }
    }

    // helpers
    private String formatStaff(Staff s) {
        return s.getID() +
               " | fullName=" + s.getName() +
               " | role=" + s.getRole() +
               " | status=" + s.getStatus();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    public Scene getScene() {
        return scene;
    }

    // Getters
    public ListView<String> getStaffListView() { return staffListView; }
    public TextField getNameField() { return nameField; }
    public ComboBox<String> getRoleCombo() { return roleCombo; }
    public ComboBox<String> getStatusCombo() { return statusCombo; }
    public Button getAddButton() { return addButton; }
    public Button getUpdateButton() { return updateButton; }
    public Button getDeleteButton() { return deleteButton; }
    public TextField getFindField() { return findField; }
    public Button getSearchButton() { return searchButton; }
    public Button getResetButton() { return resetButton; }
}
