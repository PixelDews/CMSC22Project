
package utils;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.io.FileWriter;


import hospital.Log;
import javafx.collections.ObservableList;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import hospital.Hospital;

public class ReadWrite {

	public static Path saveFiletoDirectory(Stage root, String type) {

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Directory to Save Logbook Data");
        String userHome = System.getProperty("user.home");
        fileChooser.setInitialDirectory(new File(userHome));
        String defaultFilename = "Logbook_Export";
        

        FileChooser.ExtensionFilter extFilter;
        
        if (type.equalsIgnoreCase("csv")) { // Use equalsIgnoreCase just in case
            extFilter = new FileChooser.ExtensionFilter("CSV files (*.csv)", "*.csv");
            fileChooser.setInitialFileName(defaultFilename + ".csv");
            fileChooser.setTitle("Save Logs as CSV");
        } else if (type.equalsIgnoreCase("txt")) {
            extFilter = new FileChooser.ExtensionFilter("Text files (*.txt)", "*.txt");
            fileChooser.setInitialFileName(defaultFilename + ".txt");
            fileChooser.setTitle("Save Logs as TXT");
        } else {
            return null;
        }
        
        fileChooser.getExtensionFilters().add(extFilter);
        
        File selectedDirectory = fileChooser.showSaveDialog(root);
        
        if (selectedDirectory != null) {
            return selectedDirectory.toPath();
        } else {
            return null;
        }
    }
	
	public static void saveHospital(Hospital hospital, Path path) {
		System.out.println("Saving Hospital Data....");
		try {
		ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(path));
		out.writeObject(hospital);        
		out.close();
		System.out.println("Saving complete.");
		}catch(IOException e) {e.printStackTrace();};

	}
	
	public static Hospital loadHospital(Path path) {
		System.out.println("Loading Hospital Data....");

		Hospital hospital = null;
		ObjectInputStream in;
		try {
			in = new ObjectInputStream(Files.newInputStream(path));
			hospital = (Hospital)in.readObject();
			in.close();
			System.out.println("Loading complete.");

		} catch (IOException e) {
			e.printStackTrace();
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
		}
		return hospital;
	}
	
	
    public static void csvExportLogs(ObservableList<Log> observableList, Path filePath) {
	     	try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath.toFile()))) {
	        		
	     		writer.write("ID,Timestamp,Author,Tag,Message\n");
	            for (Log log : observableList) {
	            	String cleanedMessage = "\"" + log.getMessage().replace("\"", "\"\"") + "\"";
	            	String line = String.format("%s,%s,%s,%s,%s\n",
	                        log.getID(),
	                        log.getTimestamp(),
	                        log.getAuthor(),
	                        log.getTag(),
	                        cleanedMessage // Use the escaped version
	                    );
	            	writer.write(line);
	            }
	            writer.flush();
	
        	} catch (IOException e) {
				e.printStackTrace();
			}
        	
    }
    
    // exporting logs to a txt file
    public static void txtExportLogs(ObservableList<Log> observableList, Path filePath) {
        
    	try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath.toFile()))) {
    		
    		writer.write("Hospital Logbook\n");
    		writer.write("Time and Date of Export: " + Hospital.getCurrentTimestamp() + "\n");

    		String headerFormat = "%-5s | %-20s | %-15s | %-10s | %s\n";
    		writer.write(String.format(headerFormat, "ID", "Timestamp", "Author", "Tag", "Message"));
    		writer.write("----------------------------------------------------------------------------------\n");
            
            
            for (Log log : observableList) {
            	String dataFormat = "%-5s | %-20s | %-15s | %-10s | %s\n";

            	String line = String.format(dataFormat,
            	    log.getID(),
            	    log.getTimestamp(),
            	    log.getAuthor(),
            	    log.getTag(),
            	    log.getMessage()
            	);

            	writer.write(line);
            }
            writer.flush();

    		
    	} catch (IOException e) {
			e.printStackTrace();
		}

    	
    }


    //display logs in the console
    public static void displayLogs(ArrayList<Log> logs) {
        System.out.println("Displaying all logs:");
        for (Log log : logs) {
            System.out.println(log.getTimestamp() + " | " + log.getAuthor() + " | " + log.getTag() + " | " + log.getMessage());
        }
    }
}
