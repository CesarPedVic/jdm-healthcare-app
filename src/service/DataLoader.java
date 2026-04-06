package service;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;
import model.*;
import repository.PatientRepository;

public class DataLoader {

    private int totalRows = 0;
    private int skippedRows = 0;
    private int loadedVisits = 0;
    private int loadedMeasurements = 0;
    private int loadedCmasScores = 0;

    public void loadPatients(String filePath, PatientRepository repository) {
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean firstLine = true;
            while ((line = reader.readLine()) != null) {
                totalRows++;
                if (firstLine) { firstLine = false; continue; }
                String[] parts = line.split(",");
                if (parts.length < 2) { skippedRows++; continue; }
                String patientId = parts[0].trim();
                String patientName = parts[1].trim();
                if (patientId.isEmpty()) { skippedRows++; continue; }
                Patient patient = new Patient(patientId);
                patient.setName(patientName);
                repository.addPatient(patient);
            }
        } catch (IOException e) {
            System.out.println("Error loading patients: " + e.getMessage());
        }
    }

    public void loadVisits(String cmasFilePath, PatientRepository repository) {
        try (BufferedReader reader = new BufferedReader(new FileReader(cmasFilePath))) {
            String headerLine = reader.readLine();
            if (headerLine == null) return;

            String[] columns = headerLine.split(",", -1);
            List<String> dates = new ArrayList<>();
            for (int i = 1; i < columns.length; i++) {
                String d = columns[i].trim();
                if (!d.isEmpty()) dates.add(d);
                else dates.add(null);
            }

            Map<Integer, List<String>> scoresByCol = new HashMap<>();
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                for (int i = 1; i < parts.length && i - 1 < dates.size(); i++) {
                    scoresByCol.computeIfAbsent(i - 1, k -> new ArrayList<>())
                               .add(parts[i].trim());
                }
            }

            Patient patient = repository.getAllPatients().iterator().next();
            for (int col = 0; col < dates.size(); col++) {
                String date = dates.get(col);
                if (date == null || date.isEmpty()) { skippedRows++; continue; }

                Visit visit = new Visit(date);

                List<String> colScores = scoresByCol.get(col);
                boolean cmasSet = false;
                if (colScores != null) {
                    for (String val : colScores) {
                        if (!val.isEmpty()) {
                            Double score = parseNumeric(val);
                            if (score != null) {
                                visit.setCmasScore(new CMASScore(score));
                                loadedCmasScores++;
                                cmasSet = true;
                                break;
                            }
                        }
                    }
                }
                if (!cmasSet) {
                    System.out.println("[WARN] Visit " + date + " has no CMAS score — included anyway.");
                }

                patient.addVisit(visit);
                loadedVisits++;
            }

        } catch (IOException e) {
            System.out.println("Error loading visits: " + e.getMessage());
        }
    }

    public void loadBiomarkerMeasurements(String measurementFilePath,
                                          String labResultFilePath,
                                          PatientRepository repository) {

        Map<String, String[]> labResultInfo = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(labResultFilePath))) {
            String line;
            boolean first = true;
            while ((line = reader.readLine()) != null) {
                if (first) { first = false; continue; }
                String[] parts = line.split(",", -1);
                if (parts.length < 5) continue;
                String labId   = parts[0].trim();
                String name    = parts[3].trim();
                String unit    = parts[4].trim();
                labResultInfo.put(labId, new String[]{name, unit});
            }
        } catch (IOException e) {
            System.out.println("Error loading lab results: " + e.getMessage());
            return;
        }

        Patient patient = repository.getAllPatients().iterator().next();

        try (BufferedReader reader = new BufferedReader(new FileReader(measurementFilePath))) {
            String line;
            boolean first = true;
            while ((line = reader.readLine()) != null) {
                totalRows++;
                if (first) { first = false; continue; }

                String[] parts = line.split(",", -1);
                if (parts.length < 4) { skippedRows++; continue; }

                String labResultId = parts[1].trim();
                String dateTime    = parts[2].trim().replaceAll("\"", "").trim();
                String rawValue    = parts[3].trim();

                // skip non-numeric values
                Double numericValue = parseNumeric(rawValue);
                if (numericValue == null) { skippedRows++; continue; }

                String[] info = labResultInfo.get(labResultId);
                if (info == null) { skippedRows++; continue; }
                String bioName = info[0];
                String unit    = info[1];

                String dateOnly = extractDate(dateTime);

                Visit target = findVisit(patient, dateOnly);
                if (target != null) {
                    target.addBiomarker(new BiomarkerMeasurement(bioName, numericValue, unit));
                    loadedMeasurements++;
                } else {
                    Visit newVisit = new Visit(dateOnly);
                    newVisit.addBiomarker(new BiomarkerMeasurement(bioName, numericValue, unit));
                    patient.addVisit(newVisit);
                    loadedMeasurements++;
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading measurements: " + e.getMessage());
        }
    }

    public void printSummary(PatientRepository repository) {
        System.out.println("\nDataset Loading Summary ");
        System.out.println("Patients loaded  : " + repository.size());
        System.out.println("Visits loaded    : " + loadedVisits);
        System.out.println("CMAS scores      : " + loadedCmasScores);
        System.out.println("Measurements     : " + loadedMeasurements);
        System.out.println("Rows skipped     : " + skippedRows);
    }

    private Double parseNumeric(String value) {
        if (value == null || value.isEmpty()) return null;
        String cleaned = value.replaceAll("<", "").replaceAll(">", "").trim();
        try {
            return Double.parseDouble(cleaned);
        } catch (NumberFormatException e) {
            return null; 
        }
    }

    private String extractDate(String dateTime) {
        if (dateTime.length() >= 10) {
            String part = dateTime.substring(0, 10);
            return part;
        }
        return dateTime;
    }

    private Visit findVisit(Patient patient, String dateOnly) {
        for (Visit v : patient.getVisits()) {
            String vDate = v.getDate();
            if (vDate != null && vDate.startsWith(dateOnly)) return v;
            if (vDate != null && vDate.equals(dateOnly)) return v;
        }
        return null;
    }
}