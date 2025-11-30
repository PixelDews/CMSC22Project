
package utils;

import java.util.ArrayList;

import hospital.Log;

public class ReadWrite {

    // exporting logs to a text file
    public static void exportLogsToTextFile(ArrayList<Log> logs) {
        System.out.println("Exporting logs to text file (simulation):");
        for (Log log : logs) {
            System.out.println(log.getTimestamp() + " | " + log.getAuthor() + " | " + log.getTag() + " | " + log.getMessage());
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
