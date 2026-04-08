package model;

public class Measurement {

    private double value;
    private String unit;

    public Measurement(double value, String unit) {
        this.value = value;
        this.unit = unit == null ? "" : unit;
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        this.value = value;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    @Override
    public String toString() {
        return value + (unit.isEmpty() ? "" : " " + unit);
    }
}
