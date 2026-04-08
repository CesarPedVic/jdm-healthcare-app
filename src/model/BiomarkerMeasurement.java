package model;

public class BiomarkerMeasurement extends Measurement {

    private String biomarkerName;

    public BiomarkerMeasurement(String biomarkerName, double value, String unit) {
        super(value, unit);
        this.biomarkerName = biomarkerName;
    }

    public String getBiomarkerName() {
        return biomarkerName;
    }

    public void setBiomarkerName(String biomarkerName) {
        this.biomarkerName = biomarkerName;
    }

    @Override
    public String toString() {
        return biomarkerName + ": " + getValue() + (getUnit().isEmpty() ? "" : " " + getUnit());
    }
}
