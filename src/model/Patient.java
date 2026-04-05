package model;

import java.util.ArrayList;
import java.util.List;

public class Patient {

    private String patientId;
    private List<Visit> visits;

    public Patient(String patientId) {
        this.patientId = patientId;
        this.visits = new ArrayList<>();
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public List<Visit> getVisits() {
        return visits;
    }

    public void addVisit(Visit visit) {
        visits.add(visit);
    }

    @Override
    public String toString() {
        return "Patient{patientId='" + patientId + "', visits=" + visits + "}";
    }
}
