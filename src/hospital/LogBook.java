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
    private ArrayList<Log> serializableLogs; // Field that holds the data to be saved

    private int nextLogID = 0;
    
    public LogBook() {
        this.logs = FXCollections.observableArrayList();
        // Initialize serializableLogs to an empty list on creation
        this.serializableLogs = new ArrayList<>(); 
    }
    
    // ... (rest of the methods like addToLogbook and getLogs remain similar)

    public void addToLogbook(String author, String tag, String message) {
        Log log = new Log(++nextLogID, author, tag, message, Hospital.getCurrentTimestamp());
        getLogs().add(log);  // always use getLogs() to initialize if needed
    }
    
    public ObservableList<Log> getLogs() {
        if (logs == null) {
            logs = FXCollections.observableArrayList();
            // Load from serializableLogs if it exists (happens during loading)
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