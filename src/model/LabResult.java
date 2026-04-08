package model;

public class LabResult extends Measurement {

    private String testName;
    private String groupName;

    public LabResult(String testName, double value, String unit, String groupName) {
        super(value, unit);
        this.testName = testName;
        this.groupName = groupName == null ? "" : groupName;
    }

    public String getTestName() {
        return testName;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setTestName(String testName) {
        this.testName = testName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    @Override
    public String toString() {
        if (groupName.isEmpty()) {
            return testName + ": " + getValue() + (getUnit().isEmpty() ? "" : " " + getUnit());
        }
        return testName + " [" + groupName + "]: " + getValue() + (getUnit().isEmpty() ? "" : " " + getUnit());
    }
}
