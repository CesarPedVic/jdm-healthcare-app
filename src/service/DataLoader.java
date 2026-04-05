package service;

import model.Patient;
import repository.PatientRepository;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class DataLoader {

    public void loadPatients(String filePath, PatientRepository repository) {
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean firstLine = true;

            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    firstLine = false;
                    continue;
                }

                String[] parts = line.split(",");

                if (parts.length < 2) {
                    continue;
                }

                String patientId = parts[0].trim();
                String patientName = parts[1].trim();

                Patient patient = new Patient(patientId);
                patient.setName(patientName);

                repository.addPatient(patient);
            }

        } catch (IOException e) {
            System.out.println("Error loading patients: " + e.getMessage());
        }
    }
}
