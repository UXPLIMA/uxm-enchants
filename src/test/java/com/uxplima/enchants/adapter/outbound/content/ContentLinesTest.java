package com.uxplima.enchants.adapter.outbound.content;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import com.typesafe.config.Config;
import com.typesafe.config.ConfigFactory;
import com.uxplima.enchants.domain.LocalisedText;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class ContentLinesTest {

    private static final Locale TURKISH = Locale.forLanguageTag("tr");

    @AfterEach
    void forgetTheLines() {
        ContentLines.use(Map.of(), Locale.ENGLISH);
    }

    @Test
    void aNameThatPointsAtALineReadsThatLineInEachLanguage() {
        ContentLines.use(
                Map.of(
                        Locale.ENGLISH,
                        Map.of("content.enchantments.sharpened.name", "Sharpened"),
                        TURKISH,
                        Map.of("content.enchantments.sharpened.name", "Keskin")),
                Locale.ENGLISH);

        LocalisedText name =
                Names.read(ContentFile.of("test", "name = \"@content.enchantments.sharpened.name\""), "name", "");

        assertThat(name.in(TURKISH)).isEqualTo("Keskin");
        assertThat(name.in(Locale.ENGLISH)).isEqualTo("Sharpened");
        assertThat(name.in(Locale.GERMAN)).as("a language no file writes").isEqualTo("Sharpened");
    }

    @Test
    void aLineNoFileHoldsStaysTheTextItIs() {
        LocalisedText name = Names.read(ContentFile.of("test", "name = \"@missing.line\""), "name", "");

        assertThat(name.in(TURKISH)).isEqualTo("@missing.line");
    }

    @Test
    void aBlockPerLanguageStillReads() {
        LocalisedText name =
                Names.read(ContentFile.of("test", "name { en = \"Sharpened\", tr = \"Keskin\" }"), "name", "");

        assertThat(name.in(TURKISH)).isEqualTo("Keskin");
    }

    @Test
    void everyLineTheShippedContentNamesIsInEveryLanguage() throws IOException, URISyntaxException {
        Path shipped = Objects.requireNonNull(
                Path.of(Objects.requireNonNull(getClass().getResource("/config.conf"), "config.conf")
                                .toURI())
                        .getParent(),
                "resources");
        Pattern named = Pattern.compile("\"@([a-z0-9-]+(?:\\.[a-z0-9_-]+)+)\"");
        Set<String> keys = new TreeSet<>();
        try (Stream<Path> files = Files.walk(shipped)) {
            for (Path content : files.filter(each -> each.toString().endsWith(".conf"))
                    .filter(each -> !shipped.relativize(each).startsWith("messages"))
                    .toList()) {
                Matcher found = named.matcher(Files.readString(content));
                while (found.find()) {
                    keys.add(found.group(1));
                }
            }
        }
        assertThat(keys).contains("content.enchantments.sharpened.name", "content.rarities.rarities.common.name");
        for (String language : List.of("en", "tr", "de", "es", "fr", "pt", "ru")) {
            Config messages = ConfigFactory.parseFile(
                    shipped.resolve("messages/messages_" + language + ".conf").toFile());
            assertThat(keys)
                    .as("lines missing from messages_" + language)
                    .allSatisfy(key -> assertThat(messages.hasPath(key)).as(key).isTrue());
        }
    }
}
