package ui;

import model.Patient;
import repository.PatientRepository;
import service.AnalysisService;
import service.ReportService;

import java.util.Scanner;

public class ConsoleUI {

    private PatientRepository repository;
    private AnalysisService analysisService;
    private ReportService reportService;

    public ConsoleUI(PatientRepository repository) {
        this.repository = repository;
        this.analysisService = new AnalysisService();
        this.reportService = new ReportService();
    }

    public void start() {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("\n=== JDM Tracker Menu ===");
            System.out.println("1. List patients");
            System.out.println("2. Show patient history");
            System.out.println("3. Show patient progression");
            System.out.println("4. Exit");
            System.out.print("Choose an option: ");

            String option = scanner.nextLine();

            switch (option) {
                case "1":
                    listPatients();
                    break;
                case "2":
                    showPatientHistory(scanner);
                    break;
                case "3":
                    showPatientProgression(scanner);
                    break;
                case "4":
                    running = false;
                    System.out.println("Exiting application.");
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private void listPatients() {
        System.out.println("\nPatients:");
        for (Patient patient : repository.getAllPatients()) {
            System.out.println("- " + patient.getPatientId() + " | " + patient.getName() + " | visits: " + patient.getVisits().size());
        }
    }

    private void showPatientHistory(Scanner scanner) {
        System.out.print("Enter patient ID: ");
        String patientId = scanner.nextLine();

        Patient patient = repository.getPatientById(patientId);

        if (patient == null) {
            System.out.println("Patient not found.");
            return;
        }

        System.out.println();
        System.out.println(reportService.generatePatientReport(patient));
    }

    private void showPatientProgression(Scanner scanner) {
        System.out.print("Enter patient ID: ");
        String patientId = scanner.nextLine();

        Patient patient = repository.getPatientById(patientId);

        if (patient == null) {
            System.out.println("Patient not found.");
            return;
        }

        System.out.println(analysisService.getPatientProgression(patient));
    }
}
