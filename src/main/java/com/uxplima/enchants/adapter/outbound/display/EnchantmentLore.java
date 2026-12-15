package com.uxplima.enchants.adapter.outbound.display;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Predicate;

import org.bukkit.inventory.ItemStack;

import net.kyori.adventure.text.Component;

import com.uxplima.enchants.adapter.outbound.PluginSettings;
import com.uxplima.enchants.adapter.outbound.item.ItemCharges;
import com.uxplima.enchants.application.port.ContentSource;
import com.uxplima.enchants.domain.Catalogue;
import com.uxplima.enchants.domain.ChargeBands;
import com.uxplima.enchants.domain.CustomEnchantment;
import com.uxplima.enchants.domain.EnchantType;
import com.uxplima.enchants.domain.EnchantmentId;
import com.uxplima.enchants.domain.EnchantmentSet;
import com.uxplima.enchants.domain.Rarity;
import com.uxplima.enchants.domain.VanillaDisplay;
import com.uxplima.uxmlib.item.LoreWrap;
import com.uxplima.uxmlib.menu.eval.Expressions;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.style.Styler;

public final class EnchantmentLore {

    private static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger(EnchantmentLore.class);

    private static final String TYPE = "type";
    private static final String RARITY = "rarity";

    private final ContentSource content;
    private final Styler styler;
    private final @org.jspecify.annotations.Nullable ItemCharges charges;
    private final BiFunction<Locale, String, String> words;

    public EnchantmentLore(ContentSource content, Styler styler) {
        this(content, styler, null);
    }

    public EnchantmentLore(
            ContentSource content, Styler styler, @org.jspecify.annotations.Nullable ItemCharges charges) {
        this(content, styler, charges, (locale, line) -> line);
    }

    public EnchantmentLore(
            ContentSource content,
            Styler styler,
            @org.jspecify.annotations.Nullable ItemCharges charges,
            BiFunction<Locale, String, String> words) {
        this.content = Objects.requireNonNull(content, "content");
        this.styler = Objects.requireNonNull(styler, "styler");
        this.charges = charges;
        this.words = Objects.requireNonNull(words, "words");
    }

    public List<Component> lines(
            EnchantmentSet set,
            Locale locale,
            boolean descriptionsOn,
            PluginSettings.Display display,
            Predicate<EnchantmentId> conditionsMet) {
        Objects.requireNonNull(set, "set");
        Objects.requireNonNull(locale, "locale");
        Objects.requireNonNull(display, "display");
        Objects.requireNonNull(conditionsMet, "conditionsMet");
        return lines(set, Map.of(), locale, descriptionsOn, display, conditionsMet);
    }

    public List<Component> lines(
            EnchantmentSet set,
            Map<String, Integer> vanilla,
            Locale locale,
            boolean descriptionsOn,
            PluginSettings.Display display,
            Predicate<EnchantmentId> conditionsMet) {
        Objects.requireNonNull(set, "set");
        Objects.requireNonNull(vanilla, "vanilla");
        Objects.requireNonNull(locale, "locale");
        Objects.requireNonNull(display, "display");
        Objects.requireNonNull(conditionsMet, "conditionsMet");
        if (!display.enabled() || (set.isEmpty() && vanilla.isEmpty())) {
            return List.of();
        }
        List<Component> lines = new ArrayList<>();
        if (!set.isEmpty()) {
            List<CustomEnchantment> drawn = sorted(set, display.order());
            lines.addAll(
                    drawn.size() > display.collapseThreshold()
                            ? collapsed(drawn, set, locale, display, conditionsMet)
                            : expanded(drawn, set, locale, descriptionsOn, display, conditionsMet));
        }
        lines.addAll(vanillaLines(vanilla, locale, descriptionsOn, display));
        return List.copyOf(lines);
    }

    private List<Component> vanillaLines(
            Map<String, Integer> vanilla, Locale locale, boolean descriptionsOn, PluginSettings.Display display) {
        if (vanilla.isEmpty()) {
            return List.of();
        }
        Catalogue catalogue = content.catalogue();
        boolean describe = descriptionsOn && vanilla.size() <= display.descriptionThreshold();
        List<Component> lines = new ArrayList<>();
        for (Map.Entry<String, Integer> held : vanilla.entrySet()) {
            VanillaDisplay written = catalogue.vanilla(held.getKey());
            String format = written.typeId()
                    .flatMap(catalogue::type)
                    .map(EnchantType::format)
                    .orElseGet(() -> plainFormat(display));
            lines.add(Text.mini(
                    styler.apply(format, locale),
                    Text.placeholder("name", written.name().in(locale)),
                    Text.placeholder("roman", Roman.of(held.getValue())),
                    Text.placeholder("number", String.valueOf(held.getValue()))));
            if (describe && !written.description().in(locale).isBlank()) {
                for (String wrapped : LoreWrap.wrap(written.description().in(locale), display.wrapWidth())) {
                    lines.add(Text.mini(
                            styler.apply(display.descriptionFormat(), locale), Text.placeholder("line", wrapped)));
                }
            }
        }
        return List.copyOf(lines);
    }

    private String plainFormat(PluginSettings.Display display) {
        return content.catalogue().types().stream()
                .findFirst()
                .map(EnchantType::format)
                .orElseGet(display::notMetFormat);
    }

    private List<Component> expanded(
            List<CustomEnchantment> drawn,
            EnchantmentSet set,
            Locale locale,
            boolean descriptionsOn,
            PluginSettings.Display display,
            Predicate<EnchantmentId> conditionsMet) {
        boolean describe = descriptionsOn && drawn.size() <= display.descriptionThreshold();
        List<Component> lines = new ArrayList<>();
        for (CustomEnchantment enchantment : drawn) {
            int level = set.level(enchantment.id()).orElseThrow();
            lines.add(one(enchantment, level, locale, display, conditionsMet));
            if (describe) {
                lines.addAll(description(enchantment, level, locale, display));
            }
        }
        return List.copyOf(lines);
    }

    private List<Component> collapsed(
            List<CustomEnchantment> drawn,
            EnchantmentSet set,
            Locale locale,
            PluginSettings.Display display,
            Predicate<EnchantmentId> conditionsMet) {
        List<Component> lines = new ArrayList<>();
        Component delimiter = Text.mini(styler.apply(display.collapseDelimiter(), locale));
        Component line = null;
        int onThisLine = 0;
        for (CustomEnchantment enchantment : drawn) {
            int level = set.level(enchantment.id()).orElseThrow();
            Component drawnOne = one(enchantment, level, locale, display, conditionsMet);
            if (line == null) {
                line = drawnOne;
            } else {
                line = line.append(delimiter).append(drawnOne);
            }
            onThisLine++;
            if (onThisLine == display.collapsePerLine()) {
                lines.add(line);
                line = null;
                onThisLine = 0;
            }
        }
        if (line != null) {
            lines.add(line);
        }
        return List.copyOf(lines);
    }

    private Component one(
            CustomEnchantment enchantment,
            int level,
            Locale locale,
            PluginSettings.Display display,
            Predicate<EnchantmentId> conditionsMet) {
        Catalogue catalogue = content.catalogue();
        String format = conditionsMet.test(enchantment.id())
                ? catalogue.typeOf(enchantment).map(EnchantType::format).orElse(display.notMetFormat())
                : display.notMetFormat();
        return Text.mini(
                styler.apply(format, locale),
                Text.placeholder("name", enchantment.name().in(locale)),
                Text.placeholder("roman", Roman.of(level)),
                Text.placeholder("number", String.valueOf(level)));
    }

    public List<Component> chargeLine(ItemStack item, Locale locale) {
        Objects.requireNonNull(item, "item");
        Objects.requireNonNull(locale, "locale");
        if (charges == null || !charges.enabled()) {
            return List.of();
        }
        PluginSettings.Charges written = charges.settings();
        if (written.bands().isEmpty()) {
            return List.of();
        }
        int left = charges.left(item);
        int maximum = written.maximum();
        return written.bands()
                .formatFor(ChargeBands.percentOf(left, maximum))
                .map(format -> List.of(Text.mini(
                        styler.apply(format, locale),
                        Text.placeholder("left", String.valueOf(left)),
                        Text.placeholder("max", String.valueOf(maximum)),
                        Text.placeholder("percent", String.valueOf(ChargeBands.percentOf(left, maximum))))))
                .orElseGet(List::of);
    }

    public Component bookName(CustomEnchantment enchantment, int level, Locale locale, PluginSettings.Books books) {
        Objects.requireNonNull(enchantment, "enchantment");
        Objects.requireNonNull(locale, "locale");
        Objects.requireNonNull(books, "books");
        return Text.mini(
                styler.apply(books.nameFormat(), locale),
                Text.placeholder("name", enchantment.name().in(locale)),
                Text.placeholder("roman", Roman.of(level)),
                Text.placeholder("number", String.valueOf(level)));
    }

    public List<Component> bookLore(
            CustomEnchantment enchantment,
            int level,
            Locale locale,
            PluginSettings.Display display,
            PluginSettings.Books books) {
        Objects.requireNonNull(enchantment, "enchantment");
        Objects.requireNonNull(locale, "locale");
        Objects.requireNonNull(display, "display");
        Objects.requireNonNull(books, "books");
        List<Component> lines = new ArrayList<>(description(enchantment, level, locale, display));
        for (String written : books.lore()) {
            lines.add(Text.mini(styler.apply(words.apply(locale, written), locale)));
        }
        return List.copyOf(lines);
    }

    private List<Component> description(
            CustomEnchantment enchantment, int level, Locale locale, PluginSettings.Display display) {
        String written = resolveNumbers(enchantment.description().in(locale), enchantment, level);
        if (written.isBlank()) {
            return List.of();
        }
        List<Component> lines = new ArrayList<>();
        for (String wrapped : LoreWrap.wrap(written, display.wrapWidth())) {
            lines.add(Text.mini(styler.apply(display.descriptionFormat(), locale), Text.placeholder("line", wrapped)));
        }
        return List.copyOf(lines);
    }

    private String resolveNumbers(String written, CustomEnchantment enchantment, int level) {
        if (written.indexOf('<') < 0) {
            return written;
        }
        Map<String, Double> numbers = numbersAt(enchantment, level);
        String filled = written;
        for (Map.Entry<String, Double> number : numbers.entrySet()) {
            filled = filled.replace("<" + number.getKey() + ">", Numbers.forAPlayer(number.getValue()));
        }
        return filled;
    }

    private Map<String, Double> numbersAt(CustomEnchantment enchantment, int level) {
        Map<String, Double> scope = new java.util.LinkedHashMap<>(enchantment.effectNumbersAt(level));
        for (Map.Entry<String, String> written : enchantment.numbers().entrySet()) {
            try {
                scope.put(written.getKey(), Expressions.evaluateNumber(written.getValue(), Map.copyOf(scope)));
            } catch (RuntimeException | com.uxplima.uxmlib.menu.eval.ExpressionException unreadable) {
                LOGGER.warn(
                        "The number {} of the enchantment {} could not be read",
                        written.getKey(),
                        enchantment.id().value(),
                        unreadable);
            }
        }
        return scope;
    }

    private List<CustomEnchantment> sorted(EnchantmentSet set, List<String> order) {
        Catalogue catalogue = content.catalogue();
        List<CustomEnchantment> drawn = new ArrayList<>();
        for (EnchantmentId id : set.ids()) {
            catalogue.enchantment(id).ifPresent(drawn::add);
        }
        Comparator<CustomEnchantment> comparator = null;
        for (String key : order) {
            Comparator<CustomEnchantment> next = comparatorFor(key, catalogue);
            comparator = comparator == null ? next : comparator.thenComparing(next);
        }
        drawn.sort(comparator == null ? byName() : comparator);
        return List.copyOf(drawn);
    }

    private Comparator<CustomEnchantment> comparatorFor(String key, Catalogue catalogue) {
        return switch (key.toLowerCase(Locale.ROOT)) {
            case TYPE ->
                Comparator.comparingInt(enchantment ->
                        catalogue.typeOf(enchantment).map(EnchantType::order).orElse(Integer.MAX_VALUE));
            case RARITY ->
                Comparator.comparingInt(enchantment ->
                        catalogue.rarityOf(enchantment).map(Rarity::order).orElse(Integer.MAX_VALUE));
            default -> byName();
        };
    }

    private static Comparator<CustomEnchantment> byName() {
        return Comparator.comparing(enchantment -> enchantment.id().value());
    }
}
