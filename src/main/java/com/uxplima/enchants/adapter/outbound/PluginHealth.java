package com.uxplima.enchants.adapter.outbound;

import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

import com.uxplima.enchants.application.message.Keys;
import com.uxplima.uxmlib.health.HealthCheck;
import com.uxplima.uxmlib.health.HealthResult;

public final class PluginHealth {

    private PluginHealth() {}

    public static HealthCheck storage(BooleanSupplier answers, Supplier<String> where) {
        return check(
                "storage",
                () -> answers.getAsBoolean()
                        ? HealthResult.ok(Keys.DOCTOR_STORAGE_ANSWERED, "where", where.get())
                        : HealthResult.fail(Keys.DOCTOR_STORAGE_SILENT));
    }

    public static HealthCheck enchantments(IntSupplier read) {
        return check("enchantments", () -> {
            int found = read.getAsInt();
            return found == 0
                    ? HealthResult.fail(Keys.DOCTOR_ENCHANTMENTS_NONE)
                    : HealthResult.ok(Keys.DOCTOR_ENCHANTMENTS_READ, "found", found);
        });
    }

    public static HealthCheck others(BooleanSupplier active) {
        return check(
                "other enchantments",
                () -> active.getAsBoolean()
                        ? HealthResult.ok(Keys.DOCTOR_OTHER_ENCHANTMENTS_PRESENT)
                        : HealthResult.ok(Keys.DOCTOR_OTHER_ENCHANTMENTS_ABSENT));
    }

    public static HealthCheck placeholders(BooleanSupplier registered) {
        return check(
                "placeholders",
                () -> registered.getAsBoolean()
                        ? HealthResult.ok(Keys.DOCTOR_PLACEHOLDERS_PUBLISHED)
                        : HealthResult.warn(Keys.DOCTOR_PLACEHOLDERS_ABSENT));
    }

    public static HealthCheck claims(BooleanSupplier installed) {
        return check(
                "claims",
                () -> installed.getAsBoolean()
                        ? HealthResult.ok(Keys.DOCTOR_CLAIMS_PRESENT)
                        : HealthResult.ok(Keys.DOCTOR_CLAIMS_ABSENT));
    }

    public static HealthCheck windows(java.util.function.IntSupplier read) {
        return check("windows", () -> {
            int count = read.getAsInt();
            return count == 0
                    ? HealthResult.fail(Keys.DOCTOR_WINDOWS_NONE)
                    : HealthResult.ok(Keys.DOCTOR_WINDOWS_READ, "count", count);
        });
    }

    private static HealthCheck check(String name, Supplier<HealthResult> answer) {
        return new HealthCheck() {

            @Override
            public String name() {
                return name;
            }

            @Override
            public HealthResult check() {
                return answer.get();
            }
        };
    }
}
