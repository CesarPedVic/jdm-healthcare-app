package service;

import model.Patient;
import model.Visit;

public class ReportService {

    public String generatePatientReport(Patient patient) {
        StringBuilder sb = new StringBuilder();

        sb.append("Patient Report\n");
        sb.append("--------------\n");
        sb.append("ID: ").append(patient.getPatientId()).append("\n");
        sb.append("Name: ").append(patient.getName()).append("\n");
        sb.append("Number of visits: ").append(patient.getVisits().size()).append("\n\n");

        for (Visit visit : patient.getVisits()) {
            sb.append(visit).append("\n");
        }

        return sb.toString();
    }
}
