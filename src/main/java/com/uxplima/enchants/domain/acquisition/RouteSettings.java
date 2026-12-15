package com.uxplima.enchants.domain.acquisition;

public record RouteSettings(boolean enabled, int cap, double reduction) {

    public RouteSettings {
        if (cap < 0) {
            throw new IllegalArgumentException("a cap is not negative, got: " + cap);
        }
        if (reduction < 1.0 || Double.isNaN(reduction)) {
            throw new IllegalArgumentException("a reduction divides a chance, so it is 1 or more, got: " + reduction);
        }
    }

    public static RouteSettings single() {
        return new RouteSettings(true, 1, 1.0);
    }

    public static RouteSettings off() {
        return new RouteSettings(false, 0, 1.0);
    }
}
