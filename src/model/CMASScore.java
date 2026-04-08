package model;

public class CMASScore extends Measurement {

    public CMASScore(double value) {
        super(value, "points");
    }

    @Override
    public String toString() {
        return "CMAS: " + getValue() + " " + getUnit();
    }
}
