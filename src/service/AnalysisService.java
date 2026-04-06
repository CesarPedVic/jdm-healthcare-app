package service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import model.BiomarkerMeasurement;
import model.Patient;
import model.Visit;

public class AnalysisService {

    private static final List<DateTimeFormatter> FORMATTERS = List.of(
        DateTimeFormatter.ofPattern("dd-MM-yyyy"),
        DateTimeFormatter.ofPattern("yyyy-MM-dd"),
        DateTimeFormatter.ofPattern("d-M-yyyy"),
        DateTimeFormatter.ofPattern("dd-MM-yyyyHH:mm")
    );

    public List<Visit> getSortedVisits(Patient patient) {
        List<Visit> sorted = new ArrayList<>(patient.getVisits());
        sorted.sort(Comparator.comparing(v -> parseDate(v.getDate())));
        return sorted;
    }

    public void displayVisitHistory(Patient patient) {
        System.out.println("\nVisit History: " + patient.getName());
        List<Visit> sorted = getSortedVisits(patient);
        if (sorted.isEmpty()) {
            System.out.println("No visits found.");
            return;
        }
        for (int i = 0; i < sorted.size(); i++) {
            Visit v = sorted.get(i);
            String cmas = v.getCmasScore() != null
                ? String.valueOf(v.getCmasScore().getValue()) : "N/A";
            System.out.printf("  %2d. Date: %-15s | CMAS: %-6s | Biomarkers: %d%n",
                i + 1, v.getDate(), cmas, v.getBiomarkers().size());
        }
    }

    public void displayCMASProgression(Patient patient) {
        System.out.println("\nCMAS Progression: " + patient.getName());
        List<Visit> sorted = getSortedVisits(patient);
        for (Visit v : sorted) {
            if (v.getCmasScore() != null) {
                double score = v.getCmasScore().getValue();
                String bar = "#".repeat((int) Math.min(score, 53));
                System.out.printf("  %-15s | %5.1f | %s%n", v.getDate(), score, bar);
            }
        }
    }

    public void displayBiomarkersForVisit(Visit visit) {
        System.out.println("\n--- Biomarkers for visit: " + visit.getDate() + " ---");
        List<BiomarkerMeasurement> biomarkers = visit.getBiomarkers();
        if (biomarkers.isEmpty()) {
            System.out.println("  No biomarker data available.");
            return;
        }
        for (BiomarkerMeasurement b : biomarkers) {
            System.out.printf("  %-40s %10.2f  %s%n",
                b.getBiomarkerName(), b.getValue(), b.getUnit());
        }
    }

    private LocalDate parseDate(String dateStr) {
        if (dateStr == null) return LocalDate.MIN;
        String cleaned = dateStr.trim().replaceAll("\"", "");
        if (cleaned.length() > 10 && cleaned.charAt(2) == '-') {
            cleaned = cleaned.substring(0, 10);
        }
        for (DateTimeFormatter fmt : FORMATTERS) {
            try {
                return LocalDate.parse(cleaned, fmt);
            } catch (DateTimeParseException ignored) {}
        }
        return LocalDate.MIN;
    }
}