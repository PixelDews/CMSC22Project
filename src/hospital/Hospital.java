package hospital;
import java.util.ArrayList;

public class Hospital {
	  private String name;
		private ArrayList<Staff> staffList;
	  private ArrayList<Patient> patientList;
	  
	  // INEDITT KOOO
	  // ISA PANG EDITT
	  
	  
	  //dev lang to
	  
	  public Hospital(String name){
	    this.name = name;
	    this.staffList = new ArrayList<>();
	    this.patientList = new ArrayList<>();
	  }
	  
	  public void addStaff(Staff staff){
	    staffList.add(staff);
	    staff.setHospital(this);
	    // Log
	  }
	  
	  public void deleteStaff(Staff staff){
	    if(staff.getStatus() == Staff.ACTIVE) return;
	    staffList.remove(staff);
	    // Log
	  }
	  
	  public void addPatient(Patient patient){
	    patientList.add(patient);
	    patient.setHospital(this);
	    // Log
	  }
	  
	  public void deletePatient(Patient patient){
	    // Check if Patient has pending lab tests
	    // Log
	  }

}
