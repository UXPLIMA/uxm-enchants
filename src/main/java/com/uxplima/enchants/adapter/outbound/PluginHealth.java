package com.uxplima.enchants.adapter.outbound;

import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

import com.uxplima.uxmlib.health.HealthCheck;
import com.uxplima.uxmlib.health.HealthResult;

public final class PluginHealth {

    private PluginHealth() {}

    public static HealthCheck storage(BooleanSupplier answers, Supplier<String> where) {
        return check(
                "storage",
                () -> answers.getAsBoolean()
                        ? HealthResult.ok(where.get())
                        : HealthResult.fail(
                                "the storage did not answer: no preference and no cooldown survives" + " a restart"));
    }

    public static HealthCheck enchantments(IntSupplier read) {
        return check("enchantments", () -> {
            int found = read.getAsInt();
            return found == 0
                    ? HealthResult.fail(
                            "no enchantment was read: the anvil, the table and the books offer" + " nothing")
                    : HealthResult.ok(found + " enchantments read");
        });
    }

    public static HealthCheck others(BooleanSupplier active) {
        return check(
                "other enchantments",
                () -> active.getAsBoolean()
                        ? HealthResult.ok("another enchantment plugin answered: the anvil and the table read"
                                + " its enchantments too")
                        : HealthResult.ok(
                                "no other enchantment plugin answered, so a conflict naming one" + " matches nothing"));
    }

    public static HealthCheck placeholders(BooleanSupplier registered) {
        return check(
                "placeholders",
                () -> registered.getAsBoolean()
                        ? HealthResult.ok("the expansion is registered")
                        : HealthResult.warn(
                                "no expansion is registered: PlaceholderAPI is not installed, or it loaded after us"));
    }

    public static HealthCheck claims(BooleanSupplier installed) {
        return check(
                "claims",
                () -> installed.getAsBoolean()
                        ? HealthResult.ok("a claim plugin answered")
                        : HealthResult.ok("no claim plugin is installed, so the block rules apply everywhere"));
    }

    public static HealthCheck windows(java.util.function.IntSupplier read) {
        return check("windows", () -> {
            int count = read.getAsInt();
            return count == 0
                    ? HealthResult.fail("no window was read: nothing this plugin draws can open")
                    : HealthResult.ok(count + " read");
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
