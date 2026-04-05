import model.BiomarkerMeasurement;
import model.CMASScore;
import model.LabResult;
import model.Patient;
import model.Visit;
import repository.PatientRepository;

public class Main {
    public static void main(String[] args) {

        PatientRepository repository = new PatientRepository();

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

        repository.addPatient(patient);

        System.out.println("Repository size: " + repository.size());
        System.out.println("Patient exists: " + repository.containsPatient("P001"));
        System.out.println("Retrieved patient: " + repository.getPatientById("P001"));
    }
}
