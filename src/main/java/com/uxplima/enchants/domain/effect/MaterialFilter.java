package com.uxplima.enchants.domain.effect;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

public record MaterialFilter(Set<String> whitelist, Set<String> blacklist) {

    public static final MaterialFilter ALLOW_ALL = new MaterialFilter(Set.of(), Set.of());

    public MaterialFilter {
        Objects.requireNonNull(whitelist, "whitelist");
        Objects.requireNonNull(blacklist, "blacklist");
        whitelist = upper(whitelist);
        blacklist = upper(blacklist);
    }

    private static Set<String> upper(Set<String> values) {
        Set<String> out = new LinkedHashSet<>();
        for (String value : values) {
            out.add(value.trim().toUpperCase(Locale.ROOT));
        }
        return Set.copyOf(out);
    }

    public boolean allows(String material) {
        Objects.requireNonNull(material, "material");
        String wanted = material.trim().toUpperCase(Locale.ROOT);
        if (!whitelist.isEmpty() && !whitelist.contains(wanted)) {
            return false;
        }
        return !blacklist.contains(wanted);
    }

    public MaterialFilter and(MaterialFilter global) {
        Objects.requireNonNull(global, "global");
        Set<String> mergedBlacklist = new LinkedHashSet<>(blacklist);
        mergedBlacklist.addAll(global.blacklist);
        Set<String> mergedWhitelist;
        if (whitelist.isEmpty()) {
            mergedWhitelist = global.whitelist;
        } else if (global.whitelist.isEmpty()) {
            mergedWhitelist = whitelist;
        } else {
            mergedWhitelist = new LinkedHashSet<>(whitelist);
            mergedWhitelist.retainAll(global.whitelist);
        }
        return new MaterialFilter(mergedWhitelist, mergedBlacklist);
    }
}
