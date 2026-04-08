package service;

import model.Patient;
import model.Visit;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class AnalysisService {

    public String getPatientProgression(Patient patient) {
        List<Visit> visitsWithCmas = new ArrayList<>();

        for (Visit visit : patient.getVisits()) {
            if (visit.getCmasScore() != null) {
                visitsWithCmas.add(visit);
            }
        }

        visitsWithCmas.sort(Comparator.comparing(Visit::getDate));

        if (visitsWithCmas.size() < 2) {
            return "Not enough CMAS data to determine progression.";
        }

        double first = visitsWithCmas.get(0).getCmasScore().getValue();
        double last = visitsWithCmas.get(visitsWithCmas.size() - 1).getCmasScore().getValue();

        if (last > first) {
            return "Improving (CMAS " + first + " -> " + last + ")";
        } else if (last < first) {
            return "Worsening (CMAS " + first + " -> " + last + ")";
        } else {
            return "Stable (CMAS " + first + " -> " + last + ")";
        }
    }
}
