package ui;

import java.util.Date;

import hospital.Hospital;
import hospital.Log;
import hospital.LogBook;
import hospital.Patient;
import hospital.Staff;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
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

    
    }
	
    public void refreshTableView() {
        if (hospital == null) return;

        ObservableList<Log> data = FXCollections.observableArrayList(hospital.getLogBook().getLogs());
        logTable.setItems(data);  // update table items
        logTable.refresh();       //  refresh to reflect changes
    }
    
    public void getInputAddtoLog() {
        String author = authorField.getText();
        String tag = tagField.getText();
        String message = messageArea.getText();
        addLog(author, tag, message);
    }
    
	public void addLog(String author, String tag, String message) {
		Date timestamp = new Date();
		this.logBook.addToLogbook(author, tag, message, timestamp.toString());
		refreshTableView();
		
		for (int i = 0; i < logBook.getLogs().size(); i++) {
		    System.out.println(logBook.getLogs().get(i).getMessage());
		}
		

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
	}


	
}
