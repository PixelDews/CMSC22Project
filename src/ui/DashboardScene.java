package ui;

import java.util.HashMap;
import java.util.Map;

import hospital.Hospital;
import hospital.LabExam;
import hospital.Log;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.text.Text;

public class DashboardScene {

	
    private Hospital hospital;

    
    @FXML private Text staff_text;
    @FXML private Text patient_text;
    @FXML private Text lab_text;

    @FXML private PieChart lab_pie;
    
    @FXML private TableView<Log> log_table;
    @FXML private TableColumn<Log, String> messageCol;
    @FXML private TableColumn<Log, String> timestampCol;
    
    private int n_staff;
    private int n_patients;
    private int n_labs;

    @FXML
    private void initialize() {
        timestampCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTimestamp()));
        messageCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getMessage()));

    	
    	
    }
    
    
    public void refreshDashboard() {
    	refreshCounters();
    	refreshTableView();
    	refreshLabPieChart();
    }
    
    private void refreshCounters() {
        if (hospital == null) return;
        this.n_staff = hospital.getStaffList().size();    
        this.n_patients = hospital.getPatientList().size();
        this.n_labs = hospital.getAllLabExams().size() + hospital.getAllLabRequests().size();
        
        staff_text.setText(String.valueOf(n_staff));
        patient_text.setText(String.valueOf(n_patients));
        lab_text.setText(String.valueOf(n_labs));

    }
    
    public Map<String, Integer> countExamsByType() {
        Map<String, Integer> counts = new HashMap<>();

        for (String type : LabExam.getAvailableTypes()) {
            counts.put(type, 0);
        }
        
        for (LabExam exam : hospital.getAllLabExams()) { 
            String type = exam.getType();
            counts.put(type, counts.getOrDefault(type, 0) + 1);
        }
        
        return counts;
    }    
    
    
    public void refreshLabPieChart() {
        if (hospital == null) return;

        Map<String, Integer> examCounts = countExamsByType();
        
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
        
        int totalExams = examCounts.values().stream().mapToInt(Integer::intValue).sum();

        for (Map.Entry<String, Integer> entry : examCounts.entrySet()) {
            String type = entry.getKey();
            int count = entry.getValue();
            
            if (count > 0) {
                double percentage = (totalExams > 0) ? ((double) count / totalExams * 100) : 0;
                String label = String.format("%s (%.1f%%)", type, percentage);
                
                pieChartData.add(new PieChart.Data(label, count));
            }
        }

        lab_pie.setData(pieChartData);
    }
    
    private void refreshTableView() {
        if (hospital == null) return;
        
        ObservableList<Log> logs = hospital.getLogBook().getLogs();

        SortedList<Log> sorted = new SortedList<>(logs); 
        sorted.comparatorProperty().bind(log_table.comparatorProperty());

        log_table.setItems(sorted);

        TableColumn<Log, ?> timestampColumn = (TableColumn<Log, ?>) log_table.getColumns().stream()
            .filter(col -> col.getId().equals("timestampCol")) 
            .findFirst()
            .orElse(null);

        if (timestampColumn != null) {
            timestampColumn.setSortType(TableColumn.SortType.DESCENDING);

            log_table.getSortOrder().clear();
            log_table.getSortOrder().add(timestampColumn);
            log_table.sort();
        }
        
    }


	public Hospital getHospital() {
		return hospital;
	}

	public void setHospital(Hospital hospital) {
		this.hospital = hospital;
        refreshDashboard();
	}
}
