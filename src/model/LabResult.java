package model;

public class LabResult extends Measurement {

    private String testName;

    public LabResult(String testName, double value, String unit) {
        super(value, unit);
        this.testName = testName;
    }

    public String getTestName() {
        return testName;
    }

    public void setTestName(String testName) {
        this.testName = testName;
    }

    @Override
    public String toString() {
        return "LabResult{testName='" + testName + "', " + super.toString() + "}";
    }
}
