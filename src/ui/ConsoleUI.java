package ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import model.Patient;
import model.Visit;
import repository.PatientRepository;
import service.AnalysisService;
import service.DataLoader;

public class ConsoleUI {

    private final PatientRepository repository;
    private final DataLoader loader;
    private final AnalysisService analysisService;
    private final Scanner scanner;
    private boolean datasetLoaded = false;

    public ConsoleUI() {
        this.repository      = new PatientRepository();
        this.loader          = new DataLoader();
        this.analysisService = new AnalysisService();
        this.scanner         = new Scanner(System.in);
    }

    // ── Main menu ─────────────────────────────────────────────────────
    public void start() {
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║     JDM Healthcare Application       ║");
        System.out.println("╚══════════════════════════════════════╝");

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> loadDataset();
                case "2" -> listPatients();
                case "3" -> showPatientHistory();
                case "4" -> showStatistics();
                case "5" -> showPatientProgression();
                case "0" -> running = exitApplication();
                default  -> System.out.println("[!] Invalid option. Try again.");
            }
        }
    }

    // ── Print menu ────────────────────────────────────────────────────
    private void printMenu() {
        System.out.println("\n┌──────────────────────────────────────┐");
        System.out.println("│              MAIN MENU               │");
        System.out.println("├──────────────────────────────────────┤");
        System.out.println("│  1. Load dataset                     │");
        System.out.println("│  2. List patients                    │");
        System.out.println("│  3. View patient history             │");
        System.out.println("│  4. Show statistics                  │");
        System.out.println("│  5. Show patient progression         │");
        System.out.println("│  0. Exit                             │");
        System.out.println("└──────────────────────────────────────┘");
        System.out.print("  Select option: ");
    }

    // ── Option 1: Load dataset ────────────────────────────────────────
    private void loadDataset() {
        System.out.print("  Enter dataset folder path (or press Enter for default): ");
        String input = scanner.nextLine().trim();
        String base  = input.isEmpty() ? "data/PatientX/" : input;
        if (!base.endsWith("/") && !base.endsWith("\\")) base += "/";

        System.out.println("  Loading dataset from: " + base);
        loader.loadPatients(base + "Patient.csv", repository);
        loader.loadVisits(base + "CMAS.csv", repository);
        loader.loadBiomarkerMeasurements(
            base + "Measurement.csv",
            base + "LabResult.csv",
            repository
        );
        loader.printSummary(repository);
        datasetLoaded = true;
    }

    // ── Option 2: List patients ───────────────────────────────────────
    private void listPatients() {
        if (!checkDataLoaded()) return;
        System.out.println("\n===== Patient List =====");
        int i = 1;
        for (Patient p : repository.getAllPatients()) {
            System.out.printf("  %d. [%s] %s  (%d visits)%n",
                i++, p.getPatientId(), p.getName(), p.getVisits().size());
        }
        System.out.println("========================\n");
    }

    // ── Option 3: View patient history ────────────────────────────────
    private void showPatientHistory() {
        if (!checkDataLoaded()) return;
        Patient patient = selectPatient();
        if (patient == null) return;

        analysisService.displayVisitHistory(patient);

        System.out.print("  View biomarkers for a specific visit? (y/n): ");
        if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
            List<Visit> sorted = analysisService.getSortedVisits(patient);
            System.out.print("  Enter visit number: ");
            try {
                int idx = Integer.parseInt(scanner.nextLine().trim()) - 1;
                if (idx >= 0 && idx < sorted.size()) {
                    analysisService.displayBiomarkersForVisit(sorted.get(idx));
                } else {
                    System.out.println("[!] Invalid visit number.");
                }
            } catch (NumberFormatException e) {
                System.out.println("[!] Please enter a number.");
            }
        }
    }

    // ── Option 4: Show statistics ─────────────────────────────────────
    private void showStatistics() {
        if (!checkDataLoaded()) return;
        System.out.println("\n===== Statistics =====");
        for (Patient p : repository.getAllPatients()) {
            List<Visit> sorted = analysisService.getSortedVisits(p);
            long withCmas = sorted.stream()
                .filter(v -> v.getCmasScore() != null).count();
            long withBio  = sorted.stream()
                .filter(v -> !v.getBiomarkers().isEmpty()).count();

            double avgCmas = sorted.stream()
                .filter(v -> v.getCmasScore() != null)
                .mapToDouble(v -> v.getCmasScore().getValue())
                .average().orElse(0);

            double maxCmas = sorted.stream()
                .filter(v -> v.getCmasScore() != null)
                .mapToDouble(v -> v.getCmasScore().getValue())
                .max().orElse(0);

            double minCmas = sorted.stream()
                .filter(v -> v.getCmasScore() != null)
                .mapToDouble(v -> v.getCmasScore().getValue())
                .min().orElse(0);

            System.out.println("  Patient      : " + p.getName());
            System.out.println("  Total visits : " + sorted.size());
            System.out.println("  With CMAS    : " + withCmas);
            System.out.println("  With biomark.: " + withBio);
            System.out.printf ("  Avg CMAS     : %.1f%n", avgCmas);
            System.out.printf ("  Max CMAS     : %.1f%n", maxCmas);
            System.out.printf ("  Min CMAS     : %.1f%n", minCmas);
        }
        System.out.println("======================\n");
    }

    // ── Option 5: Show patient progression ───────────────────────────
    private void showPatientProgression() {
        if (!checkDataLoaded()) return;
        Patient patient = selectPatient();
        if (patient == null) return;
        analysisService.displayCMASProgression(patient);
    }

    // ── Option 0: Exit ────────────────────────────────────────────────
    private boolean exitApplication() {
        System.out.println("\n  Goodbye! Closing JDM Healthcare App.");
        scanner.close();
        return false;
    }

    // ── Helpers ──────────────────────────────────────────────────────
    private boolean checkDataLoaded() {
        if (!datasetLoaded) {
            System.out.println("[!] No dataset loaded. Please select option 1 first.");
            return false;
        }
        return true;
    }

    private Patient selectPatient() {
        List<Patient> patients = new ArrayList<>(repository.getAllPatients());
        if (patients.size() == 1) return patients.get(0);

        System.out.println("  Select patient:");
        for (int i = 0; i < patients.size(); i++) {
            System.out.printf("    %d. %s%n", i + 1, patients.get(i).getName());
        }
        System.out.print("  Enter number: ");
        try {
            int idx = Integer.parseInt(scanner.nextLine().trim()) - 1;
            if (idx >= 0 && idx < patients.size()) return patients.get(idx);
        } catch (NumberFormatException ignored) {}
        System.out.println("[!] Invalid selection.");
        return null;
    }
}