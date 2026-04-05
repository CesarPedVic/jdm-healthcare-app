package repository;

import model.Patient;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class PatientRepository {

    private Map<String, Patient> patients;

    public PatientRepository() {
        this.patients = new HashMap<>();
    }

    public void addPatient(Patient patient) {
        patients.put(patient.getPatientId(), patient);
    }

    public Patient getPatientById(String patientId) {
        return patients.get(patientId);
    }

    public boolean containsPatient(String patientId) {
        return patients.containsKey(patientId);
    }

    public Collection<Patient> getAllPatients() {
        return patients.values();
    }

    public int size() {
        return patients.size();
    }
}
