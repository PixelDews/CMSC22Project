package utils;

import java.util.ArrayList;
import hospital.Log;
import hospital.Patient;
import hospital.Staff;

public class Search {

    // Search logs by any field
    public ArrayList<Log> searchAllLogs(String query, ArrayList<Log> data) {
        ArrayList<Log> result = new ArrayList<>();
        for (Log log : data) {
            if (log.getMessage().contains(query) || log.getAuthor().contains(query)) {
                result.add(log);
            }
        }
        return result;
    }

    // Search staff by name, role, or status
    public ArrayList<Staff> searchAllStaff(String query, ArrayList<Staff> data) {
        ArrayList<Staff> result = new ArrayList<>();
        for (Staff staff : data) {
            if (staff.getName().contains(query) || staff.getRole().contains(query)) {
                result.add(staff);
            }
        }
        return result;
    }

    // Search patients by name or status
    public ArrayList<Patient> searchAllPatients(String query, ArrayList<Patient> data) {
        ArrayList<Patient> result = new ArrayList<>();
        for (Patient patient : data) {
            if (patient.getName().contains(query) || patient.getStatus().contains(query)) {
                result.add(patient);
            }
        }
        return result;
    }

    // Filter logs by specific fields (e.g., ID, Timestamp, Author)
    public ArrayList<Log> filterLogsByFields(String keyword, ArrayList<String> fields, boolean matchAllKeywords, ArrayList<Log> data) {
        ArrayList<Log> filteredLogs = new ArrayList<>();
        for (Log log : data) {
            boolean matches = true;
            for (String field : fields) {
                if (field.equals("by id") && !log.getID().contains(keyword)) matches = false;
                if (field.equals("by timestamp") && !log.getTimestamp().contains(keyword)) matches = false;
                if (field.equals("by author") && !log.getAuthor().contains(keyword)) matches = false;
                if (field.equals("by message") && !log.getMessage().contains(keyword)) matches = false;
                if (field.equals("by tag") && !log.getTag().contains(keyword)) matches = false;
            }
            if (matches) filteredLogs.add(log);
        }
        return filteredLogs;
    }
}
