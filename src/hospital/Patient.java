// File: hospital/Patient.java
package hospital;

import java.io.Serializable;
import java.util.ArrayList;

public class Patient implements Serializable {
    private String id;
    private String name;
    private String dateOfBirth;
    private String sex;
    private String notes;
    private String status;
    private ArrayList<LabExam> pendingExams;
    private Hospital hospital;


    public static final String HAS_PENDING = "Has Pending Lab Tests";
    public static final String NO_PENDING = "No Pending Lab Tests";

    public static final String MALE = "M";
    public static final String FEMALE = "F";

    public Patient(String name, String dateOfBirth, String sex){
        this.name = name;
        this.dateOfBirth = dateOfBirth;
        this.sex = sex;
        this.status = Patient.NO_PENDING;
        this.pendingExams = new ArrayList<>();
        this.notes = "";
    }

    public void updatePatient(String name, String dateOfBirth, String sex, String notes) {
        if(name != null && !name.trim().isEmpty()) this.name = name;
        if(dateOfBirth != null && !dateOfBirth.trim().isEmpty()) this.dateOfBirth = dateOfBirth;
        if(sex != null && !sex.trim().isEmpty()) this.sex = sex;
        if(notes != null) this.notes = notes;
    }
    
    public void addPendingExam(LabExam exam) {
        this.pendingExams.add(exam);
        refreshStatus();
    }

    public void removePendingExam(LabExam exam) {
        this.pendingExams.remove(exam);
        refreshStatus();
    }
    
    public void refreshStatus() {
        if(pendingExams.isEmpty()) this.status = NO_PENDING;
        else this.status = HAS_PENDING;
    }

    public void orderTest(LabExam test) {
        this.addPendingExam(test);
        this.setStatus(Patient.HAS_PENDING);
        test.setPatient(this);
    }
    
    public boolean hasPendingExams() { return !getActivePendingExams().isEmpty(); }

    public boolean canBeDeleted() { return getActivePendingExams().isEmpty(); }

    public void cleanupBeforeDeletion() {
        pendingExams.clear();
        status = NO_PENDING;
    }

    public String getID(){ return this.id; }

    public String getName(){ return this.name; }

    public String getDateOfBirth(){ return this.dateOfBirth; }

    public String getSex(){ return this.sex; }

    public void setNotes(String notes){ this.notes = notes; }
    public String getNotes(){ return this.notes; }

    public void setStatus(String status){ this.status = status; }
    public String getStatus(){ return this.status; }

    public void setHospital(Hospital hospital) { this.hospital = hospital; }
    public Hospital getHospital(){ return this.hospital; }

    public ArrayList<LabExam> getPendingExams() { return pendingExams; }
    public ArrayList<LabExam> getActivePendingExams() {
        ArrayList<LabExam> active = new ArrayList<>();
        for(LabExam exam : pendingExams) {
            if(!exam.getStatus().equals(LabExam.COMPLETED) && !exam.getStatus().equals(LabExam.CANCELLED))
                active.add(exam);
        }
        return active;
    }
    
    
    public void setID(String id) {
    	this.id = id;
    }
}
