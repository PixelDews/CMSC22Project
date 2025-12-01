
package utils;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

import hospital.Log;
import hospital.Hospital;

public class ReadWrite {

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
	
	
    public static void txtExportLogs(ArrayList<Log> logs) {
        for (Log log : logs) {
        }
    }
    
    // exporting logs to a csv file
    public static void csvExportLogs(ArrayList<Log> logs) {
        for (Log log : logs) {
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
