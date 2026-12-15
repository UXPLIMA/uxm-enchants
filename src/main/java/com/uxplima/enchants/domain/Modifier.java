package com.uxplima.enchants.domain;

public record Modifier(double base, double perLevel, double cap, ModifierMode mode, Curve curve) {

    public static final double UNCAPPED = Double.POSITIVE_INFINITY;

    public Modifier {
        if (mode == null) {
            throw new IllegalArgumentException("a modifier must name a mode");
        }
        if (curve == null) {
            throw new IllegalArgumentException("a modifier must name a curve");
        }
        if (Double.isNaN(base) || Double.isNaN(perLevel) || Double.isNaN(cap)) {
            throw new IllegalArgumentException("a modifier holds numbers, and one of them is not a number");
        }
        if (Double.isInfinite(base) || Double.isInfinite(perLevel)) {
            throw new IllegalArgumentException("base and per-level must be finite");
        }
    }

    public static Modifier constant(double value) {
        return new Modifier(value, 0.0, UNCAPPED, ModifierMode.ADD, Curve.LINEAR);
    }

    public static Modifier of(double base, double perLevel, ModifierMode mode, Curve curve) {
        return new Modifier(base, perLevel, UNCAPPED, mode, curve);
    }

    public boolean capped() {
        return !Double.isInfinite(cap);
    }

    public double valueAt(int level) {
        double growth = curve.growthAt(level);
        double raw = mode == ModifierMode.ADD ? base + perLevel * growth : base * (1.0 + perLevel * growth);
        return Math.min(raw, cap);
    }

    public int wholeAt(int level) {
        return (int) Math.round(valueAt(level));
    }
}
