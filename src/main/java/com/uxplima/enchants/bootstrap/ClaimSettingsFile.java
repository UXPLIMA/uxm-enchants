package com.uxplima.enchants.bootstrap;

import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

import com.uxplima.uxmlib.claim.ClaimSettings;
import com.uxplima.uxmlib.config.HoconConfig;

final class ClaimSettingsFile implements ClaimSettings {

    private final HoconConfig config;

    ClaimSettingsFile(Path file) {
        this.config = HoconConfig.load(Objects.requireNonNull(file, "file"));
    }

    @Override
    public List<String> keys(String path) {
        Objects.requireNonNull(path, "path");
        return config.keys(path);
    }

    @Override
    public boolean getBoolean(String path, boolean fallback) {
        Objects.requireNonNull(path, "path");
        return config.getBoolean(path, fallback);
    }

    @Override
    public String getString(String path, String fallback) {
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(fallback, "fallback");
        return config.getString(path, fallback);
    }
}
