package com.uxplima.enchants.domain;

import java.util.Locale;
import java.util.Optional;

public enum AcquisitionRoute {
    TABLE("table"),

    VILLAGER("villager"),

    LOOT("loot"),

    ANVIL("anvil"),

    FISHING("fishing"),

    MOB_DROP("mob-drops"),

    RAID("raids");

    private final String id;

    AcquisitionRoute(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public static Optional<AcquisitionRoute> byId(String value) {
        if (value == null) {
            return Optional.empty();
        }
        String wanted = value.trim().toLowerCase(Locale.ROOT);
        for (AcquisitionRoute route : values()) {
            if (route.id.equals(wanted)) {
                return Optional.of(route);
            }
        }
        return Optional.empty();
    }
}
