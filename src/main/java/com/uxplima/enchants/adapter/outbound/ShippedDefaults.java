package com.uxplima.enchants.adapter.outbound;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

import org.spongepowered.configurate.CommentedConfigurationNode;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.hocon.HoconConfigurationLoader;

final class ShippedDefaults {

    private static final String RESOURCE = "config.conf";

    private final CommentedConfigurationNode root;

    private ShippedDefaults(CommentedConfigurationNode root) {
        this.root = root;
    }

    static ShippedDefaults read() {
        try (InputStream shipped = ShippedDefaults.class.getClassLoader().getResourceAsStream(RESOURCE)) {
            if (shipped == null) {
                return new ShippedDefaults(
                        HoconConfigurationLoader.builder().build().createNode());
            }
            return new ShippedDefaults(parse(shipped));
        } catch (IOException unreadable) {
            throw new UncheckedIOException(unreadable);
        }
    }

    private static CommentedConfigurationNode parse(InputStream shipped) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(shipped, StandardCharsets.UTF_8));
        try {
            return HoconConfigurationLoader.builder()
                    .source(() -> reader)
                    .build()
                    .load();
        } catch (ConfigurateException broken) {
            throw new IOException("the shipped config.conf does not parse", broken);
        }
    }

    String string(String path) {
        Objects.requireNonNull(path, "path");
        String value = root.node((Object[]) path.split("\\.")).getString();
        if (value == null) {
            throw new IllegalStateException(
                    "the shipped " + RESOURCE + " does not write '" + path + "', so this jar is incomplete");
        }
        return value;
    }
}
