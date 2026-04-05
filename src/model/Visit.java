package model;

import java.util.ArrayList;
import java.util.List;

public class Visit {

    private String date;
    private CMASScore cmasScore;
    private List<BiomarkerMeasurement> biomarkers;
    private List<LabResult> labResults;

    public Visit(String date) {
        this.date = date;
        this.biomarkers = new ArrayList<>();
        this.labResults = new ArrayList<>();
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public CMASScore getCmasScore() {
        return cmasScore;
    }

    public void setCmasScore(CMASScore cmasScore) {
        this.cmasScore = cmasScore;
    }

    public List<BiomarkerMeasurement> getBiomarkers() {
        return biomarkers;
    }

    public void addBiomarker(BiomarkerMeasurement biomarker) {
        biomarkers.add(biomarker);
    }

    public List<LabResult> getLabResults() {
        return labResults;
    }

    public void addLabResult(LabResult labResult) {
        labResults.add(labResult);
    }

    @Override
    public String toString() {
        return "Visit{date='" + date + "', cmasScore=" + cmasScore
                + ", biomarkers=" + biomarkers
                + ", labResults=" + labResults + "}";
    }
}
