import repository.PatientRepository;
import service.DataLoader;
import ui.ConsoleUI;

public class Main {
    public static void main(String[] args) {

        PatientRepository repository = new PatientRepository();
        DataLoader loader = new DataLoader();

        String basePath = "data/PatientX";
        loader.loadAll(basePath, repository);

        System.out.println("=== Dataset Loading Summary ===");
        System.out.println(loader.getLoadSummary());

        ConsoleUI ui = new ConsoleUI(repository);
        ui.start();
    }
}
