
package utils;

import java.util.ArrayList;

import hospital.Log;

public class ReadWrite {

    // exporting logs to a text file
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
