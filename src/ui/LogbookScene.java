package ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import hospital.Hospital;
import hospital.Log;
import hospital.LogBook;
import hospital.Patient;
import hospital.Staff;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class LogbookScene {

	private Hospital hospital;
	private LogBook logBook;
	


	@FXML private TableView<Log> logTable;
    @FXML private TableColumn<Log, String> idCol;
    @FXML private TableColumn<Log, String> timestampCol;
    @FXML private TableColumn<Log, String> authorCol;
    @FXML private TableColumn<Log, String> tagCol;
    @FXML private TableColumn<Log, String> messageCol;

    @FXML private TextField authorField;
	@FXML private TextField tagField;
	@FXML private TextArea messageArea;
	
	@FXML private Button appendButton;
	@FXML private Button clearButton;
	
	@FXML private TextField keywordField;
	@FXML private ComboBox<String> authorCombo;
	@FXML private ComboBox<String> tagCombo;
	@FXML private DatePicker datePicker;
	@FXML private CheckBox matchCheckbox;
	@FXML private Button applyButton;
	@FXML private Button resetButton;
	@FXML private Button csvButton;
	@FXML private Button txtButton;
	
    @FXML
    private void initialize() {
    	
        idCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getID()));
        timestampCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTimestamp()));
        authorCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getAuthor()));
        tagCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTag()));
        messageCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getMessage()));

        appendButton.setOnAction(e -> getInputAddtoLog());
        clearButton.setOnAction(e-> clearFields());
    
    }
	
    private void refreshComboBox() {
        Set<String> authors = new HashSet<>();
        Set<String> tags = new HashSet<>();
    	
    	ArrayList<Log> logs = hospital.getLogBook().getLogs();

        for (Log log : logs) {
            authors.add(log.getAuthor());
            tags.add(log.getTag());
        }
        
        
        List<String> authorList = new ArrayList<>(authors);
        List<String> tagList = new ArrayList<>(tags);

        // Optionally sort alphabetically
        Collections.sort(authorList);
        Collections.sort(tagList);

        // Add blank option at the beginning
        authorList.add(0, "Author"); 
        tagList.add(0, "Tag");

        authorCombo.setItems(FXCollections.observableArrayList(authorList));
        tagCombo.setItems(FXCollections.observableArrayList(tagList));

    }
    
    private void clearFields() {
    	authorField.clear();
    	tagField.clear();
    	messageArea.clear();
    }
    
    
    private void refreshTableView() {
        if (hospital == null) return;

        ObservableList<Log> data = FXCollections.observableArrayList(hospital.getLogBook().getLogs());
        logTable.setItems(data);  // update table items
        logTable.refresh();       //  refresh to reflect changes
        refreshComboBox();
    }
    
    
    private void showWarningAlert() {
        Alert alert = new Alert(AlertType.WARNING);
        alert.setTitle("Missing information");
        alert.setHeaderText(null);
        alert.setContentText("Please ensure all fields are filled.");
        alert.showAndWait();
    }
    
    private void getInputAddtoLog() {
    	
        String author = authorField.getText();
        String tag = tagField.getText();
        String message = messageArea.getText();
        
        if(author.isBlank() || tag.isBlank() || message.isBlank()) {
        	showWarningAlert();
        	return;
        }
        
        addLog(author, tag, message);
    }
    
	public void addLog(String author, String tag, String message) {
		this.logBook.addToLogbook(author, tag, message, Hospital.getCurrentTimestamp());
		refreshTableView();
	}
	
	public LogBook getLogBook() {
		return logBook;
	}

	public void setLogBook(LogBook logBook) {
		this.logBook = logBook;
	}
	
    public Hospital getHospital() {
		return hospital;
	}

	public void setHospital(Hospital hospital) {
		this.hospital = hospital;
		this.hospital.setLogBookController(this);
	}


	
}
