package service;

import model.BiomarkerMeasurement;
import model.CMASScore;
import model.LabResult;
import model.Patient;
import model.Visit;
import repository.PatientRepository;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class DataLoader {

    private static class LabDefinition {
        String labResultId;
        String groupId;
        String groupName;
        String patientId;
        String resultName;
        String unit;

        LabDefinition(String labResultId, String groupId, String groupName, String patientId, String resultName, String unit) {
            this.labResultId = labResultId;
            this.groupId = groupId;
            this.groupName = groupName == null ? "" : groupName;
            this.patientId = patientId;
            this.resultName = resultName == null ? "" : resultName;
            this.unit = unit == null ? "" : unit;
        }
    }

    private Map<String, String> groupNames;
    private Map<String, LabDefinition> labDefinitions;

    private int patientsLoaded;
    private int measurementsLoaded;
    private int biomarkersLoaded;
    private int cmasLoaded;
    private int skippedRows;

    public DataLoader() {
        this.groupNames = new HashMap<>();
        this.labDefinitions = new HashMap<>();
    }

    public void loadAll(String basePath, PatientRepository repository) {
        resetCounters();

        loadPatients(basePath + "/Patient.csv", repository);
        loadLabResultGroups(basePath + "/LabResultGroup.csv");
        loadLabDefinitions(basePath + "/LabResults(EN).csv", repository);
        loadMeasurements(basePath + "/Measurement.csv", repository);
        loadCmas(basePath + "/CMAS.csv", repository);
    }

    private void resetCounters() {
        patientsLoaded = 0;
        measurementsLoaded = 0;
        biomarkersLoaded = 0;
        cmasLoaded = 0;
        skippedRows = 0;
    }

    public void loadPatients(String filePath, PatientRepository repository) {
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean firstLine = true;

            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    firstLine = false;
                    continue;
                }

                String[] parts = line.split(",", -1);
                if (parts.length < 2) {
                    skippedRows++;
                    continue;
                }

                String patientId = parts[0].trim();
                String patientName = parts[1].trim();

                Patient patient = new Patient(patientId);
                patient.setName(patientName);
                repository.addPatient(patient);
                patientsLoaded++;
            }

        } catch (IOException e) {
            System.out.println("Error loading patients: " + e.getMessage());
        }
    }

    public void loadLabResultGroups(String filePath) {
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean firstLine = true;

            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    firstLine = false;
                    continue;
                }

                String[] parts = line.split(",", -1);
                if (parts.length < 2) {
                    skippedRows++;
                    continue;
                }

                groupNames.put(parts[0].trim(), parts[1].trim());
            }

        } catch (IOException e) {
            System.out.println("Error loading lab result groups: " + e.getMessage());
        }
    }

    public void loadLabDefinitions(String filePath, PatientRepository repository) {
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean firstLine = true;

            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    firstLine = false;
                    continue;
                }

                String[] parts = line.split(",", -1);
                if (parts.length < 6) {
                    skippedRows++;
                    continue;
                }

                String labResultId = parts[0].trim();
                String groupId = parts[1].trim();
                String patientId = parts[2].trim();
                String resultNameOriginal = parts[3].trim();
                String unit = parts[4].trim();
                String resultNameEnglish = parts[5].trim();

                String resultName = resultNameEnglish.isEmpty() ? resultNameOriginal : resultNameEnglish;
                String groupName = groupNames.getOrDefault(groupId, "");

                labDefinitions.put(
                        labResultId,
                        new LabDefinition(labResultId, groupId, groupName, patientId, resultName, unit)
                );

                ensurePatientExists(repository, patientId);
            }

        } catch (IOException e) {
            System.out.println("Error loading lab definitions: " + e.getMessage());
        }
    }

    public void loadMeasurements(String filePath, PatientRepository repository) {
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean firstLine = true;

            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    firstLine = false;
                    continue;
                }

                String[] parts = line.split(",", -1);
                if (parts.length < 4) {
                    skippedRows++;
                    continue;
                }

                String labResultId = parts[1].trim();
                String dateTime = parts[2].trim();
                String valueText = parts[3].trim();

                LabDefinition definition = labDefinitions.get(labResultId);
                if (definition == null) {
                    skippedRows++;
                    continue;
                }

                Double numericValue = tryParseDouble(valueText);
                if (numericValue == null) {
                    continue;
                }

                String normalizedDate = normalizeMeasurementDate(dateTime);
                if (normalizedDate == null) {
                    skippedRows++;
                    continue;
                }

                Patient patient = repository.getPatientById(definition.patientId);
                if (patient == null) {
                    ensurePatientExists(repository, definition.patientId);
                    patient = repository.getPatientById(definition.patientId);
                }

                Visit visit = patient.getOrCreateVisit(normalizedDate);

                if (isBiomarker(definition.resultName)) {
                    visit.addBiomarker(new BiomarkerMeasurement(definition.resultName, numericValue, definition.unit));
                    biomarkersLoaded++;
                } else {
                    visit.addLabResult(new LabResult(definition.resultName, numericValue, definition.unit, definition.groupName));
                }

                measurementsLoaded++;
            }

        } catch (IOException e) {
            System.out.println("Error loading measurements: " + e.getMessage());
        }
    }

    public void loadCmas(String filePath, PatientRepository repository) {
        List<String[]> rows = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                rows.add(line.split(",", -1));
            }
        } catch (IOException e) {
            System.out.println("Error loading CMAS: " + e.getMessage());
            return;
        }

        if (rows.size() < 3) {
            return;
        }

        String[] header = rows.get(0);
        String[] rowHigh = rows.get(1);
        String[] rowLow = rows.get(2);

        Patient primaryPatient = getPrimaryPatient(repository);
        if (primaryPatient == null) {
            return;
        }

        for (int i = 1; i < header.length; i++) {
            String rawDate = header[i].trim();
            if (rawDate.isEmpty() || rawDate.equalsIgnoreCase("points")) {
                continue;
            }

            String normalizedDate = normalizeGenericDate(rawDate);
            if (normalizedDate == null) {
                continue;
            }

            String valueText = "";
            if (i < rowHigh.length && !rowHigh[i].trim().isEmpty()) {
                valueText = rowHigh[i].trim();
            } else if (i < rowLow.length && !rowLow[i].trim().isEmpty()) {
                valueText = rowLow[i].trim();
            }

            Double score = tryParseDouble(valueText);
            if (score == null) {
                continue;
            }

            Visit visit = primaryPatient.getOrCreateVisit(normalizedDate);
            visit.setCmasScore(new CMASScore(score));
            cmasLoaded++;
        }
    }

    private void ensurePatientExists(PatientRepository repository, String patientId) {
        if (!repository.containsPatient(patientId)) {
            Patient patient = new Patient(patientId);
            String shortId = patientId.length() > 8 ? patientId.substring(0, 8) : patientId;
            patient.setName("Imported-" + shortId);
            repository.addPatient(patient);
            patientsLoaded++;
        }
    }

    private Patient getPrimaryPatient(PatientRepository repository) {
        for (Patient patient : repository.getAllPatients()) {
            return patient;
        }
        return null;
    }

    private boolean isBiomarker(String resultName) {
        String normalized = resultName.toLowerCase();
        return normalized.equals("cxcl10")
                || normalized.equals("galectin-9")
                || normalized.equals("gal-9")
                || normalized.equals("tnfr2");
    }

    private Double tryParseDouble(String valueText) {
        if (valueText == null || valueText.trim().isEmpty()) {
            return null;
        }

        try {
            return Double.parseDouble(valueText.replace(",", "."));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String normalizeMeasurementDate(String dateTimeText) {
        if (dateTimeText == null || dateTimeText.length() < 10) {
            return null;
        }
        return normalizeGenericDate(dateTimeText.substring(0, 10));
    }

    private String normalizeGenericDate(String rawDate) {
        List<DateTimeFormatter> formats = Arrays.asList(
                DateTimeFormatter.ofPattern("yyyy-MM-dd"),
                DateTimeFormatter.ofPattern("d-M-yyyy"),
                DateTimeFormatter.ofPattern("dd-MM-yyyy")
        );

        for (DateTimeFormatter formatter : formats) {
            try {
                LocalDate date = LocalDate.parse(rawDate, formatter);
                return date.toString();
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    public String getLoadSummary() {
        return "Patients loaded: " + patientsLoaded + "\n"
                + "Measurements loaded: " + measurementsLoaded + "\n"
                + "Biomarkers loaded: " + biomarkersLoaded + "\n"
                + "CMAS loaded: " + cmasLoaded + "\n"
                + "Skipped rows: " + skippedRows;
    }
}
