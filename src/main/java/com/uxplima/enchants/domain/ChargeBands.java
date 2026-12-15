package com.uxplima.enchants.domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public record ChargeBands(List<Band> bands) {

    public record Band(int from, String format) {

        public Band {
            Objects.requireNonNull(format, "format");
            if (from < 0 || from > 100) {
                throw new IllegalArgumentException("a charge band starts between 0 and 100, got: " + from);
            }
        }
    }

    private static final ChargeBands NONE = new ChargeBands(List.of());

    public ChargeBands {
        Objects.requireNonNull(bands, "bands");
        List<Band> sorted = new ArrayList<>(bands);
        sorted.sort(Comparator.comparingInt(Band::from).reversed());
        bands = List.copyOf(sorted);
    }

    public static ChargeBands none() {
        return NONE;
    }

    public boolean isEmpty() {
        return bands.isEmpty();
    }

    public Optional<String> formatFor(int percent) {
        for (Band band : bands) {
            if (percent >= band.from()) {
                return Optional.of(band.format());
            }
        }
        return Optional.empty();
    }

    public static int percentOf(int left, int maximum) {
        if (maximum < 1) {
            return 0;
        }
        return Math.max(0, Math.min(100, (int) Math.round(100.0 * left / maximum)));
    }
}
