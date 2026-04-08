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

    public CMASScore getCmasScore() {
        return cmasScore;
    }

    public void setCmasScore(CMASScore cmasScore) {
        this.cmasScore = cmasScore;
    }

    public List<BiomarkerMeasurement> getBiomarkers() {
        return biomarkers;
    }

    public List<LabResult> getLabResults() {
        return labResults;
    }

    public void addBiomarker(BiomarkerMeasurement biomarker) {
        biomarkers.add(biomarker);
    }

    public void addLabResult(LabResult labResult) {
        labResults.add(labResult);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Visit date: ").append(date).append("\n");

        if (cmasScore != null) {
            sb.append("  ").append(cmasScore).append("\n");
        }

        if (!biomarkers.isEmpty()) {
            sb.append("  Biomarkers:\n");
            for (BiomarkerMeasurement biomarker : biomarkers) {
                sb.append("    - ").append(biomarker).append("\n");
            }
        }

        if (!labResults.isEmpty()) {
            sb.append("  Lab Results:\n");
            for (LabResult result : labResults) {
                sb.append("    - ").append(result).append("\n");
            }
        }

        return sb.toString();
    }
}
