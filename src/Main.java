import repository.PatientRepository;
import service.DataLoader;
import ui.ConsoleUI;

public class Main {
    public static void main(String[] args) {
        ConsoleUI ui = new ConsoleUI();
        ui.start();
        PatientRepository repository = new PatientRepository();
        DataLoader loader = new DataLoader();

        String base = "data/PatientX/";

        loader.loadPatients(base + "Patient.csv", repository);
        loader.loadVisits(base + "CMAS.csv", repository);
        loader.loadBiomarkerMeasurements(
            base + "Measurement.csv",
            base + "LabResult.csv",
            repository
        );

        loader.printSummary(repository);
    }
}