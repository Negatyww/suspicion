package dev.suspicion.setting;

public final class DoubleSetting extends Setting<Double> {
    private final double min;
    private final double max;

    public DoubleSetting(String name, String description, double defaultValue, double min, double max) {
        super(name, description, defaultValue);
        this.min = min;
        this.max = max;
    }

    public double getMin() {
        return min;
    }

    public double getMax() {
        return max;
    }

    public double getRatio() {
        return (getValue() - min) / (max - min);
    }

    public void setFromRatio(double ratio) {
        double clamped = Math.max(0.0, Math.min(1.0, ratio));
        setValue(min + (max - min) * clamped);
    }
}
