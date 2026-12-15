package com.uxplima.enchants.adapter.outbound.content;

import java.util.Locale;
import java.util.Objects;

import com.uxplima.enchants.domain.Curve;
import com.uxplima.enchants.domain.Modifier;
import com.uxplima.enchants.domain.ModifierMode;

final class Modifiers {

    private static final String BASE = "base";
    private static final String PER_LEVEL = "per-level";
    private static final String CAP = "cap";
    private static final String MODE = "mode";
    private static final String CURVE = "curve";

    private Modifiers() {}

    static Modifier read(ContentFile file, String path, Modifier fallback) {
        Objects.requireNonNull(file, "file");
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(fallback, "fallback");
        if (!file.has(path)) {
            return fallback;
        }
        return read(file, path);
    }

    static Modifier read(ContentFile file, String path) {
        Objects.requireNonNull(file, "file");
        Objects.requireNonNull(path, "path");
        if (file.isNumber(path)) {
            return Modifier.constant(file.number(path, 0.0));
        }
        ContentFile block = file.block(path);
        double base = block.number(BASE, 0.0);
        double perLevel = block.number(PER_LEVEL, 0.0);
        double cap = block.number(CAP, Modifier.UNCAPPED);
        try {
            return new Modifier(base, perLevel, cap, mode(block), curve(block));
        } catch (IllegalArgumentException refused) {
            throw file.fail(path, refused.getMessage() == null ? "is not a modifier" : refused.getMessage());
        }
    }

    private static ModifierMode mode(ContentFile block) {
        String written = block.string(MODE, "add").trim().toLowerCase(Locale.ROOT);
        return switch (written) {
            case "add" -> ModifierMode.ADD;
            case "multiply" -> ModifierMode.MULTIPLY;
            default -> throw block.fail(MODE, "a mode is add or multiply, and this says '" + written + "'");
        };
    }

    private static Curve curve(ContentFile block) {
        String written = block.string(CURVE, "linear").trim().toLowerCase(Locale.ROOT);
        return switch (written) {
            case "linear" -> Curve.LINEAR;
            case "diminishing" -> Curve.DIMINISHING;
            case "exponential" -> Curve.EXPONENTIAL;
            default ->
                throw block.fail(
                        CURVE, "a curve is linear, diminishing or exponential, and this says '" + written + "'");
        };
    }
}
