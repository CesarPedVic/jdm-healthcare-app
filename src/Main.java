import model.BiomarkerMeasurement;
import model.CMASScore;
import model.LabResult;
import model.Patient;
import model.Visit;

public class Main {
    public static void main(String[] args) {

        Patient patient = new Patient("P001");

        Visit visit1 = new Visit("2023-01-10");
        Visit visit2 = new Visit("2023-03-15");

        visit1.setCmasScore(new CMASScore(42));
        visit2.setCmasScore(new CMASScore(36));

        visit1.addBiomarker(new BiomarkerMeasurement("CXCL10", 120.5, "pg/mL"));
        visit1.addBiomarker(new BiomarkerMeasurement("TNFR2", 8.1, "ng/mL"));

        visit2.addBiomarker(new BiomarkerMeasurement("CXCL10", 150.2, "pg/mL"));
        visit2.addBiomarker(new BiomarkerMeasurement("Gal-9", 14.8, "ng/mL"));

        visit1.addLabResult(new LabResult("CRP", 3.2, "mg/L"));
        visit2.addLabResult(new LabResult("CRP", 5.1, "mg/L"));

        patient.addVisit(visit1);
        patient.addVisit(visit2);

        System.out.println("Patient ID: " + patient.getPatientId());
        System.out.println("Number of visits: " + patient.getVisits().size());
        System.out.println(patient);
    }
}
