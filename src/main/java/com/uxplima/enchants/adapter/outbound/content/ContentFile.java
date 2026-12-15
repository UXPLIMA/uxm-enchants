package com.uxplima.enchants.adapter.outbound.content;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import com.typesafe.config.Config;
import com.typesafe.config.ConfigException;
import com.typesafe.config.ConfigFactory;
import com.typesafe.config.ConfigObject;
import com.typesafe.config.ConfigParseOptions;
import com.typesafe.config.ConfigValue;
import com.typesafe.config.ConfigValueType;

public final class ContentFile {

    private final String name;
    private final Config config;

    private final String prefix;

    private ContentFile(String name, Config config) {
        this.name = name;
        this.config = config;
        this.prefix = "";
    }

    public static ContentFile read(Path file, String displayName) {
        Objects.requireNonNull(file, "file");
        Objects.requireNonNull(displayName, "displayName");
        try {
            Config parsed = ConfigFactory.parseFile(
                            file.toFile(), ConfigParseOptions.defaults().setAllowMissing(false))
                    .resolve();
            return new ContentFile(displayName, parsed);
        } catch (ConfigException broken) {
            int line = broken.origin() == null ? 0 : broken.origin().lineNumber();
            throw new ContentException(displayName, line, "", reasonOf(broken), broken);
        }
    }

    public static ContentFile of(String displayName, String hocon) {
        Objects.requireNonNull(displayName, "displayName");
        Objects.requireNonNull(hocon, "hocon");
        try {
            return new ContentFile(displayName, ConfigFactory.parseString(hocon).resolve());
        } catch (ConfigException broken) {
            int line = broken.origin() == null ? 0 : broken.origin().lineNumber();
            throw new ContentException(displayName, line, "", reasonOf(broken), broken);
        }
    }

    private ContentFile(ContentFile parent, Config child, String path) {
        this.name = parent.name;
        this.config = child;
        this.prefix = parent.prefix + path + ".";
    }

    private static String reasonOf(ConfigException broken) {
        String message = broken.getMessage();
        return message == null ? broken.getClass().getSimpleName() : message;
    }

    public String name() {
        return name;
    }

    public boolean has(String path) {
        return config.hasPath(path);
    }

    public int lineOf(String path) {
        if (!config.hasPath(path)) {
            return 0;
        }
        return config.getValue(path).origin().lineNumber();
    }

    public ContentException fail(String path, String reason) {
        return new ContentException(name, lineOf(path), prefix + path, reason);
    }

    public String prefix() {
        return prefix;
    }

    public String string(String path) {
        require(path);
        try {
            return config.getString(path);
        } catch (ConfigException wrongType) {
            throw fail(path, "expected a word");
        }
    }

    public String string(String path, String fallback) {
        if (!config.hasPath(path)) {
            return fallback;
        }
        return string(path);
    }

    public int integer(String path) {
        require(path);
        try {
            return config.getInt(path);
        } catch (ConfigException wrongType) {
            throw fail(path, "expected a whole number");
        }
    }

    public int integer(String path, int fallback) {
        return config.hasPath(path) ? integer(path) : fallback;
    }

    public double number(String path, double fallback) {
        if (!config.hasPath(path)) {
            return fallback;
        }
        try {
            return config.getDouble(path);
        } catch (ConfigException wrongType) {
            throw fail(path, "expected a number");
        }
    }

    public boolean flag(String path, boolean fallback) {
        if (!config.hasPath(path)) {
            return fallback;
        }
        try {
            return config.getBoolean(path);
        } catch (ConfigException wrongType) {
            throw fail(path, "expected true or false");
        }
    }

    public List<String> strings(String path) {
        if (!config.hasPath(path)) {
            return List.of();
        }
        try {
            return List.copyOf(config.getStringList(path));
        } catch (ConfigException wrongType) {
            throw fail(path, "expected a list of words");
        }
    }

    public Set<String> stringSet(String path) {
        return Set.copyOf(strings(path));
    }

    public Map<Locale, String> byLanguage(String path) {
        if (!config.hasPath(path)) {
            return Map.of();
        }
        ConfigValue value = config.getValue(path);
        if (value.valueType() == ConfigValueType.STRING) {
            return Map.of();
        }
        if (value.valueType() != ConfigValueType.OBJECT) {
            throw fail(path, "expected a block of one line per language");
        }
        Map<Locale, String> byLocale = new LinkedHashMap<>();
        ConfigObject object = config.getObject(path);
        for (String tag : object.keySet()) {
            String line = path + "." + quoteIfNeeded(tag);
            byLocale.put(Locale.forLanguageTag(tag.replace('_', '-')), string(line));
        }
        return Map.copyOf(byLocale);
    }

    public List<ContentFile> blocks(String path) {
        if (!config.hasPath(path)) {
            return List.of();
        }
        ConfigValue value = config.getValue(path);
        if (value.valueType() != ConfigValueType.LIST) {
            throw fail(path, "expected a list of blocks");
        }
        List<ContentFile> children = new ArrayList<>();
        for (ConfigValue element : config.getList(path)) {
            if (element.valueType() != ConfigValueType.OBJECT) {
                throw new ContentException(name, element.origin().lineNumber(), prefix + path, "expected a block");
            }
            children.add(
                    new ContentFile(this, ((ConfigObject) element).toConfig(), path + "[" + children.size() + "]"));
        }
        return List.copyOf(children);
    }

    public Map<String, ContentFile> children(String path) {
        if (!config.hasPath(path)) {
            return Map.of();
        }
        ConfigValue value = config.getValue(path);
        if (value.valueType() != ConfigValueType.OBJECT) {
            throw fail(path, "expected a block");
        }
        Map<String, ContentFile> children = new LinkedHashMap<>();
        ConfigObject object = config.getObject(path);
        for (String key : object.keySet()) {
            ConfigValue child = object.get(key);
            if (child.valueType() != ConfigValueType.OBJECT) {
                throw new ContentException(
                        name, child.origin().lineNumber(), prefix + path + "." + key, "expected a block");
            }
            children.put(key, new ContentFile(this, ((ConfigObject) child).toConfig(), path + "." + key));
        }
        return Map.copyOf(children);
    }

    public ContentFile block(String path) {
        require(path);
        ConfigValue value = config.getValue(path);
        if (value.valueType() != ConfigValueType.OBJECT) {
            throw fail(path, "expected a block");
        }
        return new ContentFile(this, config.getConfig(path), path);
    }

    public boolean isNumber(String path) {
        return is(path, ConfigValueType.NUMBER);
    }

    public boolean isList(String path) {
        return is(path, ConfigValueType.LIST);
    }

    public boolean isBlock(String path) {
        return is(path, ConfigValueType.OBJECT);
    }

    public boolean isWord(String path) {
        return is(path, ConfigValueType.STRING) || is(path, ConfigValueType.BOOLEAN);
    }

    private boolean is(String path, ConfigValueType type) {
        return config.hasPath(path) && config.getValue(path).valueType() == type;
    }

    public List<String> keys() {
        List<String> found = new ArrayList<>();
        for (Map.Entry<String, ConfigValue> entry : config.root().entrySet()) {
            found.add(entry.getKey());
        }
        return List.copyOf(found);
    }

    private void require(String path) {
        if (!config.hasPath(path)) {
            throw new ContentException(name, 0, prefix + path, "is missing");
        }
    }

    private static String quoteIfNeeded(String key) {
        return key.indexOf('.') >= 0 ? "\"" + key + "\"" : key;
    }
}
