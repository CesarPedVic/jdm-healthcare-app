import model.Patient;
import repository.PatientRepository;
import service.DataLoader;

public class Main {
    public static void main(String[] args) {

        PatientRepository repository = new PatientRepository();
        DataLoader loader = new DataLoader();

        String patientFilePath = "data/PatientX/Patient.csv";

        loader.loadPatients(patientFilePath, repository);

        System.out.println("Number of patients loaded: " + repository.size());

        for (Patient patient : repository.getAllPatients()) {
            System.out.println(patient);
        }
    }
}
