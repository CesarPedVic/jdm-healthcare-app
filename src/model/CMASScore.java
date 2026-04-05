package model;

public class CMASScore extends Measurement {

    public CMASScore(double value) {
        super(value, "score");
    }

    @Override
    public String toString() {
        return "CMASScore{" + super.toString() + "}";
    }
}
