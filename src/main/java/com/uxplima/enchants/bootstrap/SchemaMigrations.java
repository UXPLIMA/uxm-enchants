package com.uxplima.enchants.bootstrap;

import java.util.List;
import java.util.Objects;

import com.uxplima.uxmlib.storage.migration.Migration;
import com.uxplima.uxmlib.storage.migration.MigrationResources;

public final class SchemaMigrations {

    public static final String DIRECTORY = "db/migration";

    private SchemaMigrations() {}

    public static List<Migration> load(ClassLoader classLoader) {
        Objects.requireNonNull(classLoader, "classLoader");
        List<Migration> found = MigrationResources.loadRequired(classLoader, DIRECTORY);
        if (found.isEmpty()) {
            throw new IllegalStateException(
                    "this jar carries no migration under " + DIRECTORY + ", so it lost its schema when it was built");
        }
        return found;
    }
}
