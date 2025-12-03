package hospital;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class LogBook implements Serializable {
	
    private transient ObservableList<Log> logs;
    private ArrayList<Log> serializableLogs;

    private int nextLogID = 0;
    
    public LogBook() {
        this.logs = FXCollections.observableArrayList();
        this.serializableLogs = new ArrayList<>(); 
    }
    

    public void addToLogbook(String author, String tag, String message) {
        Log log = new Log(++nextLogID, author, tag, message, Hospital.getCurrentTimestamp());
        getLogs().add(log); 
    }
    
    public ObservableList<Log> getLogs() {
        if (logs == null) {
            logs = FXCollections.observableArrayList();
            if (serializableLogs != null) {
                logs.addAll(serializableLogs);
            }
        }
        return logs;
    }
    
    private void writeObject(ObjectOutputStream oos) throws IOException {
        updateSerializableLogs(); 
                oos.defaultWriteObject(); 
    }

    private void readObject(ObjectInputStream ois) throws ClassNotFoundException, IOException {
        ois.defaultReadObject(); 
        
        this.logs = FXCollections.observableArrayList();
        if (this.serializableLogs != null) {
            this.logs.addAll(this.serializableLogs);
        }
    }
    
    private void updateSerializableLogs() {
        if (logs != null) { 
            serializableLogs = new ArrayList<>(logs);
        } else {
            serializableLogs = new ArrayList<>();
        }
    }
   
}