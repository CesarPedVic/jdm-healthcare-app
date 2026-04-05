package model;

import java.util.ArrayList;
import java.util.List;

public class Patient {

    private String patientId;
    private String name;
    private List<Visit> visits;

    public Patient(String patientId) {
        this.patientId = patientId;
        this.name = "";
        this.visits = new ArrayList<>();
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Visit> getVisits() {
        return visits;
    }

    public void addVisit(Visit visit) {
        visits.add(visit);
    }

    @Override
    public String toString() {
        return "Patient{patientId='" + patientId + "', name='" + name + "', visits=" + visits + "}";
    }
}
