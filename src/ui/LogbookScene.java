package ui;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import hospital.Hospital;
import hospital.Log;
import hospital.LogBook;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import utils.AlertSystem;
import utils.ReadWrite;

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
	@FXML private ComboBox<String> tagField;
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
	
	public final static String TXT = "txt";
	public final static String CSV = "csv";

    @FXML
    private void initialize() {
    	
        idCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getID()));
        timestampCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTimestamp()));
        authorCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getAuthor()));
        tagCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTag()));
        messageCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getMessage()));

        appendButton.setOnAction(e -> getInputAddtoLog());
        clearButton.setOnAction(e-> clearFields());
        
        // apply filters when user clicks Apply
        applyButton.setOnAction(e -> applyFilters());

        // reset filters and show all logs
        resetButton.setOnAction(e -> resetFilters());

        // pressing Enter in keyword field applies filters
        keywordField.setOnAction(e -> applyFilters());
        
        csvButton.setOnAction(e -> exportLogs(CSV));
        txtButton.setOnAction(e -> exportLogs(TXT));
        
        tagField.setEditable(true);
        
        datePicker.getEditor().setDisable(true);
        datePicker.setEditable(false);

        authorField.setPromptText("Enter author...");
        tagField.setPromptText("Enter tag...");
        messageArea.setPromptText("Enter message...");
        datePicker.setPromptText("Enter date...");
        keywordField.setPromptText("keyword(s)");
        
    }
	
    public void refreshComboBox() {
        
    	if (hospital == null || hospital.getLogBook() == null) {
            return; 
        }
    	
    	Set<String> authors = new HashSet<>();
        Set<String> tags = new HashSet<>();
    	
    	ObservableList<Log> logs = hospital.getLogBook().getLogs();

        for (Log log : logs) {
            authors.add(log.getAuthor());
            tags.add(log.getTag());
        }
        
        List<String> authorList = new ArrayList<>(authors);
        List<String> tagList = new ArrayList<>(tags);


        
        // Optionally sort alphabetically
        Collections.sort(authorList);
        Collections.sort(tagList);
                
        authorCombo.setItems(FXCollections.observableArrayList(authorList));
        tagField.setItems(FXCollections.observableArrayList(tagList));
        tagCombo.setItems(FXCollections.observableArrayList(tagList));


    }
    
    private void clearFields() {
    	authorField.clear();
    	tagField.setValue(null);
    	messageArea.clear();
    }
    
    
    private void exportLogs(String type) {
        Stage currentStage = (Stage) txtButton.getScene().getWindow();        
        Path savePath = ReadWrite.saveFiletoDirectory(currentStage, type); 
        
        if (savePath != null) {
        	
        	if (this.logBook==null || this.logBook.getLogs().isEmpty()) {
                AlertSystem.showAlert(AlertType.WARNING, "No Data", "The table is empty. Nothing to export.");
                return;
            }
        	
        	if(type.equals(CSV)) {
            	ReadWrite.csvExportLogs(this.logBook.getLogs(), savePath);
            	
            	AlertSystem.showAlert(Alert.AlertType.INFORMATION, "Success", 
                        "Logs successfully exported to:\n" + savePath.toString());
            	
        	}else if(type.equals(TXT)) {
            	ReadWrite.txtExportLogs(this.logBook.getLogs(), savePath);
            	
            	AlertSystem.showAlert(Alert.AlertType.INFORMATION, "Success", 
                        "Logs successfully exported to:\n" + savePath.toString());
            }
        	
        }
    }

    
    
    private void refreshTableView() {
        if (hospital == null) return;
        
        ObservableList<Log> logs = hospital.getLogBook().getLogs();

        SortedList<Log> sorted = new SortedList<>(logs); 
        sorted.comparatorProperty().bind(logTable.comparatorProperty());

        logTable.setItems(sorted);

        TableColumn<Log, ?> timestampColumn = (TableColumn<Log, ?>) logTable.getColumns().stream()
            .filter(col -> col.getId().equals("timestampCol")) 
            .findFirst()
            .orElse(null);

        if (timestampColumn != null) {
            timestampColumn.setSortType(TableColumn.SortType.DESCENDING);

            logTable.getSortOrder().clear();
            logTable.getSortOrder().add(timestampColumn);
            logTable.sort();
        }
        
    }
    
    private void getInputAddtoLog() {
    	
        String author = authorField.getText();
        
        if(author.isBlank()) {
        	AlertSystem.showAlert(AlertType.ERROR, "Missing author", "Please enter an author.");
        	return;
        }
        
        String tag = tagField.getValue();
        
        if(tag.isBlank()) {
        	AlertSystem.showAlert(AlertType.ERROR, "Missing tag", "Please enter a tag.");
        	return;
        }
        
        
        String message = messageArea.getText();
        if(message.isBlank()) {
        	AlertSystem.showAlert(AlertType.ERROR, "Missing message", "Please enter a log message.");
        	return;
        }
              
        hospital.getLogBook().addToLogbook(author, tag, message);
        AlertSystem.showAlert(Alert.AlertType.INFORMATION, "Success", "Log appended successfully.");

        refreshTableView();  
        refreshComboBox();  // ADDED
        clearFields();  // ADDED
    }
    
    
    
	
	// applies current filter controls to the table
	private void applyFilters() {
	    if (hospital == null) {
	        return;
	    }

	    List<Log> allLogs = hospital.getLogBook().getLogs();
	    ObservableList<Log> filtered = FXCollections.observableArrayList();

	    // read filter controls
	    String keywordText = keywordField.getText();
	    String[] keywords = (keywordText == null || keywordText.trim().isEmpty()) ? new String[0] : keywordText.toLowerCase().trim().split("\\s+");

	    // checkbox: true = log must contain ALL keywords, false = ANY keyword
	    boolean matchAllKeywords = matchCheckbox.isSelected();

	    String selectedAuthor = authorCombo.getSelectionModel().isEmpty() ? null : authorCombo.getValue();
	    String selectedTag = tagCombo.getSelectionModel().isEmpty() ? null : tagCombo.getValue();
	    
	    // for Date filter
	    LocalDate selectedDate = datePicker.getValue();
	    
	    // apply OR logic
	    boolean hasKeywords = keywords.length > 0;
	    boolean hasAuthorFilter = selectedAuthor != null;
	    boolean hasTagFilter = selectedTag != null;
	    boolean hasDateFilter = selectedDate != null;

	    // if nothing is set, just show everything
	    if (!hasKeywords && !hasAuthorFilter && !hasTagFilter && !hasDateFilter) {
	        refreshTableView();
	        return;
	    }

	    // filter here
	    for (Log log : allLogs) {

	        // per-filter match flags
	        boolean matchesKeywords = false;
	        boolean matchesAuthor = false;
	        boolean matchesTag = false;
	        boolean matchesDate = false;

	        // Author match
	        if (hasAuthorFilter) {
	            matchesAuthor = selectedAuthor.equals(log.getAuthor());
	        }

	        // Tag match
	        if (hasTagFilter) {
	            matchesTag = selectedTag.equals(log.getTag());
	        }

	        // Date match
	        if (hasDateFilter) {
	            LocalDate logDate = extractDateFromTimestamp(log.getTimestamp());
	            matchesDate = (logDate != null && selectedDate.equals(logDate));
	        }

	        // Keyword match
	        if (hasKeywords) {
	            String haystack = (log.getID() + " " + log.getTimestamp() + " " + log.getAuthor() + " " + log.getTag() + " " + log.getMessage()).toLowerCase();

	            if (matchAllKeywords) {
	                // all keywords must appear
	                matchesKeywords = true;
	                for (String kw : keywords) {
	                    if (!haystack.contains(kw)) {
	                        matchesKeywords = false;
	                        break;
	                    }
	                }
	            } else {
	                // any keyword is enough
	                for (String kw : keywords) {
	                    if (haystack.contains(kw)) {
	                        matchesKeywords = true;
	                        break;
	                    }
	                }
	            }
	        }

	        boolean rowMatches;

	        if (matchAllKeywords) {
	            // AND logic
	            rowMatches = true;

	            if (hasKeywords     && !matchesKeywords) {
	            	rowMatches = false;
	            }
	            if (hasAuthorFilter && !matchesAuthor) {
	            	rowMatches = false;
	            }
	            if (hasTagFilter    && !matchesTag) {
	            	rowMatches = false;
	            }
	            if (hasDateFilter   && !matchesDate) {
	            	rowMatches = false;
	            }

	        } else {
	            // OR logic; match ANY of (keywords, author, tag, date)
	            rowMatches = false;

	            if (hasKeywords     && matchesKeywords) {
	            	rowMatches = true;
	            }
	            if (hasAuthorFilter && matchesAuthor) {
	            	rowMatches = true;
	            }
	            if (hasTagFilter    && matchesTag) {
	            	rowMatches = true;
	            }
	            if (hasDateFilter   && matchesDate) {
	            	rowMatches = true;
	            }
	        }

	        if (rowMatches) {
	            filtered.add(log);
	        }
	    }

	    logTable.setItems(filtered);
	    logTable.refresh();
	}


    private void resetFilters() {
        keywordField.clear();
        datePicker.setValue(null);
        matchCheckbox.setSelected(false);
        
        authorCombo.getSelectionModel().clearSelection();
        tagCombo.getSelectionModel().clearSelection();

        authorCombo.setValue(null);
        tagCombo.setValue(null);



        refreshTableView();
        
        authorCombo.setButtonCell(new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty) ;
                if (empty || item == null) {
                    setText("Author");
                } else {
                    setText(item);
                }
            }
        });

        tagCombo.setButtonCell(new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty) ;
                if (empty || item == null) {
                    setText("Tag");
                } else {
                    setText(item);
                }
            }
        });

        


    }
    
    // converts string timestamp into LocalDate for date-based filtering
    private LocalDate extractDateFromTimestamp(String ts) {
        if (ts == null) {
            return null;
        }
        
        try {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH);
            LocalDateTime ldt = LocalDateTime.parse(ts, fmt);
            return ldt.toLocalDate();
        } catch (Exception ex) {
        	System.out.println(ex);
            // if parsing fails, just skip date filtering for this log
            return null;
        }
    }
	
	
	// setters and getters
    public void setLogBook(LogBook logBook) {
        this.logBook = logBook;
        refreshTableView();   
    }

	
    public Hospital getHospital() {
		return hospital;
	}

	public void setHospital(Hospital hospital) {
		this.hospital = hospital;
		refreshComboBox();
	}
	
}
