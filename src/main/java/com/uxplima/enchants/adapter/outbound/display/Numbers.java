package com.uxplima.enchants.adapter.outbound.display;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Numbers {

    private static final int PLACES = 2;

    private static final double WHOLE = 1e-9;

    private Numbers() {}

    public static String forAPlayer(double value) {
        if (!Double.isFinite(value)) {
            return String.valueOf(value);
        }
        if (Math.abs(value - Math.rint(value)) < WHOLE) {
            return String.valueOf((long) Math.rint(value));
        }
        return new BigDecimal(value)
                .setScale(PLACES, RoundingMode.HALF_UP)
                .stripTrailingZeros()
                .toPlainString();
    }
}
