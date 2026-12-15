package com.uxplima.enchants.domain;

public enum Curve {
    LINEAR {
        @Override
        public double growth(int level) {
            return level - 1.0;
        }
    },

    DIMINISHING {
        @Override
        public double growth(int level) {
            return Math.sqrt(level - 1.0);
        }
    },

    EXPONENTIAL {
        @Override
        public double growth(int level) {
            return Math.pow(2.0, level - 1.0) - 1.0;
        }
    };

    public abstract double growth(int level);

    public final double growthAt(int level) {
        if (level < 1) {
            throw new IllegalArgumentException("a level starts at 1, got: " + level);
        }
        return growth(level);
    }
}
