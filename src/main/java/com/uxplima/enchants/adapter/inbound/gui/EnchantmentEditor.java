package com.uxplima.enchants.adapter.inbound.gui;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

import org.bukkit.Material;
import org.bukkit.entity.Player;

import net.kyori.adventure.text.Component;

import com.uxplima.enchants.adapter.outbound.content.EnchantmentWriter;
import com.uxplima.enchants.application.message.Keys;
import com.uxplima.enchants.application.port.ContentSource;
import com.uxplima.enchants.domain.CustomEnchantment;
import com.uxplima.enchants.domain.EnchantmentId;
import com.uxplima.uxmlib.gui.GuiText;
import com.uxplima.uxmlib.gui.input.InputRequest;
import com.uxplima.uxmlib.gui.style.Lore;
import com.uxplima.uxmlib.gui.style.Tiles;
import com.uxplima.uxmlib.menu.EditorSpec;
import com.uxplima.uxmlib.menu.Menus;
import com.uxplima.uxmlib.menu.binding.MenuBindings;
import com.uxplima.uxmlib.menu.property.CatalogTextPrompt;
import com.uxplima.uxmlib.menu.property.EditableProperty;
import com.uxplima.uxmlib.menu.property.EnumProperty;
import com.uxplima.uxmlib.menu.property.ListProperty;
import com.uxplima.uxmlib.menu.property.ListPropertyLayout;
import com.uxplima.uxmlib.menu.property.NumberProperty;
import com.uxplima.uxmlib.menu.property.TextProperty;
import com.uxplima.uxmlib.menu.property.ToggleProperty;
import com.uxplima.uxmlib.menu.runtime.MenuActionContext;
import com.uxplima.uxmlib.menu.runtime.MenuContext;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.Messages;
import com.uxplima.uxmlib.text.style.Styler;

public final class EnchantmentEditor {

    public static final String MENU = "editor";

    public static final int ROWS = 6;

    private static final String INPUT_KEY = "editor.text-field";

    private static final String VALUE_LINE = Keys.MENU_EDITOR_VALUE.defaultTemplate();

    private static final String SOURCE_ENCHANTS = "enchants:editor-list";
    private static final String ACTION_PROPERTIES = "enchants:editor-properties";
    private static final String ACTION_NEW = "enchants:editor-new";
    private static final String PLACEHOLDER_NAME = "editor_enchant";
    private static final String PLACEHOLDER_TILE = "tile_editor_enchant";

    private static final String HEADER = "header";

    public record Row(CustomEnchantment enchantment) {}

    public record View(List<Row> rows) {

        public View {
            rows = List.copyOf(rows);
        }
    }

    private final Windows windows;
    private final Menus menus;
    private final Messages messages;
    private final Styler styler;
    private final ContentSource content;
    private final EnchantmentWriter writer;
    private final CatalogTextPrompt prompt;
    private final GuiText guiWords;
    private final Path dataFolder;
    private final Runnable contentChanged;
    private final Scheduler scheduler;

    public EnchantmentEditor(
            MenuBindings bindings,
            Windows windows,
            Menus menus,
            Messages messages,
            Styler styler,
            ContentSource content,
            EnchantmentWriter writer,
            CatalogTextPrompt prompt,
            GuiText guiWords,
            Path dataFolder,
            Runnable contentChanged,
            Scheduler scheduler) {
        this.windows = Objects.requireNonNull(windows, "windows");
        this.menus = Objects.requireNonNull(menus, "menus");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.styler = Objects.requireNonNull(styler, "styler");
        this.content = Objects.requireNonNull(content, "content");
        this.writer = Objects.requireNonNull(writer, "writer");
        this.prompt = Objects.requireNonNull(prompt, "prompt");
        this.guiWords = Objects.requireNonNull(guiWords, "guiWords");
        this.dataFolder = Objects.requireNonNull(dataFolder, "dataFolder");
        this.contentChanged = Objects.requireNonNull(contentChanged, "contentChanged");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        Objects.requireNonNull(bindings, "bindings");

        bindings.list(SOURCE_ENCHANTS, context -> context.subject(View.class).rows());
        bindings.action(ACTION_PROPERTIES, context -> openProperties(context.player(), idOf(context)));
        bindings.action(ACTION_NEW, this::askForANewEnchantment);
        bindings.placeholder(PLACEHOLDER_NAME, this::name);
        bindings.placeholder(PLACEHOLDER_TILE, this::tile);
    }

    public void open(Player player) {
        Objects.requireNonNull(player, "player");
        scheduler.async(() -> {
            List<Row> rows = new ArrayList<>();
            for (CustomEnchantment enchantment : content.catalogue().sorted()) {
                rows.add(new Row(enchantment));
            }
            scheduler.entity(player, () -> windows.open(player, MENU, new View(rows)));
        });
    }

    public void openProperties(Player player, EnchantmentId id) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(id, "id");
        menus.openEditor(player, specFor(id), id);
    }

    private EditorSpec specFor(EnchantmentId id) {
        return EditorSpec.builder()
                .layout(EditorLayouts.enchantEditor(dataFolder))
                .title((viewer, subject) -> Text.mini(styler.apply(
                        found(id)
                                .map(one -> one.name().in(messages.localeOf(viewer)))
                                .orElseGet(id::value),
                        messages.localeOf(viewer))))
                .valueLore(VALUE_LINE)
                .blocks(
                        Keys.MENU_EDITOR_ENCHANT_CRUMB.path(),
                        Keys.MENU_LORE_DESCRIPTION.path(),
                        Keys.MENU_EDITOR_DESCRIPTION.path(),
                        Keys.MENU_LORE_DETAILS.path(),
                        Keys.MENU_EDITOR_ACTION.path())
                .backName(Keys.MENU_BUTTON_BACK.path())
                .properties(subject -> propertiesOf(id))
                .onBack(this::open)
                .onDelete(
                        Keys.MENU_EDITOR_DELETE.path(),
                        Keys.MENU_EDITOR_DELETE_CONFIRM.path(),
                        (viewer, subject) -> delete(viewer, id))
                .build();
    }

    private List<EditableProperty> propertiesOf(EnchantmentId id) {
        List<EditableProperty> properties = new ArrayList<>();
        addWords(id, properties);
        addStanding(id, properties);
        addWhereItFits(id, properties);
        for (com.uxplima.enchants.domain.AcquisitionRoute route :
                com.uxplima.enchants.domain.AcquisitionRoute.values()) {
            properties.add(routeToggle(id, route));
        }
        return List.copyOf(properties);
    }

    private void addWords(EnchantmentId id, List<EditableProperty> properties) {
        properties.add(text(
                id,
                Keys.MENU_EDITOR_NAME,
                Material.NAME_TAG,
                "name.en",
                one -> one.name().in(Locale.ENGLISH)));
        properties.add(text(
                id,
                Keys.MENU_EDITOR_DESCRIPTION_LINE,
                Material.WRITABLE_BOOK,
                "description.en",
                one -> one.description().in(Locale.ENGLISH)));
    }

    private void addStanding(EnchantmentId id, List<EditableProperty> properties) {
        properties.add(pick(
                id,
                Keys.MENU_EDITOR_RARITY,
                Material.AMETHYST_SHARD,
                "rarity",
                rarityIds(),
                CustomEnchantment::rarityId));
        properties.add(pick(id, Keys.MENU_EDITOR_TYPE, Material.PAPER, "type", typeIds(), CustomEnchantment::typeId));
        properties.add(number(
                id,
                Keys.MENU_EDITOR_MAX_LEVEL,
                Material.EXPERIENCE_BOTTLE,
                "max-level",
                1,
                100,
                CustomEnchantment::maximumLevel));
        properties.add(number(
                id, Keys.MENU_EDITOR_OVERPOWER, Material.ANVIL, "overpower-max", 1, 100, one -> one.ceiling(true)));
        properties.add(
                text(id, Keys.MENU_EDITOR_PERMISSION, Material.NAME_TAG, "permission", CustomEnchantment::permission));
    }

    private void addWhereItFits(EnchantmentId id, List<EditableProperty> properties) {
        properties.add(
                lines(id, Keys.MENU_EDITOR_TARGETS, Material.ITEM_FRAME, "targets", CustomEnchantment::targetIds));
        properties.add(lines(
                id, Keys.MENU_EDITOR_ANVIL_ITEMS, Material.ANVIL, "anvil-items", one -> List.copyOf(one.anvilItems())));
        properties.add(lines(
                id,
                Keys.MENU_EDITOR_TABLE_ITEMS,
                Material.ENCHANTING_TABLE,
                "table-items",
                one -> List.copyOf(one.tableItems())));
        properties.add(lines(
                id,
                Keys.MENU_EDITOR_CONFLICTS,
                Material.BARRIER,
                "conflicts",
                one -> one.conflicts().stream().map(EnchantmentId::value).toList()));
    }

    private ToggleProperty<Boolean> routeToggle(EnchantmentId id, com.uxplima.enchants.domain.AcquisitionRoute route) {
        return ToggleProperty.ofBooleanPainted(
                Keys.MENU_EDITOR_ROUTE.path(),
                Material.COMPASS,
                () -> found(id).map(one -> one.reachableThrough(route)).orElse(Boolean.FALSE),
                (viewer, on) ->
                        messages.render(viewer, Boolean.TRUE.equals(on) ? Keys.MENU_EDITOR_ON : Keys.MENU_EDITOR_OFF),
                Keys.MENU_EDITOR_ACTION_TOGGLE.path(),
                on -> save(id, Map.of("obtaining." + route.id(), on)),
                scheduler);
    }

    private List<String> rarityIds() {
        return content.catalogue().rarities().stream()
                .map(com.uxplima.enchants.domain.Rarity::id)
                .toList();
    }

    private List<String> typeIds() {
        return content.catalogue().types().stream()
                .map(com.uxplima.enchants.domain.EnchantType::id)
                .toList();
    }

    private TextProperty text(
            EnchantmentId id, Keys label, Material icon, String path, Function<CustomEnchantment, String> current) {
        return new TextProperty(
                INPUT_KEY,
                label.path(),
                label.path(),
                icon,
                () -> found(id).map(current).orElse(""),
                written -> Optional.of(written.strip()),
                written -> save(id, Map.of(path, written)),
                prompt,
                scheduler);
    }

    private NumberProperty number(
            EnchantmentId id,
            Keys label,
            Material icon,
            String path,
            long min,
            long max,
            java.util.function.ToLongFunction<CustomEnchantment> current) {
        return new NumberProperty(
                label.path(),
                icon,
                () -> found(id).map(one -> current.applyAsLong(one)).orElse(min),
                1,
                10,
                min,
                max,
                value -> save(id, Map.of(path, value)),
                scheduler);
    }

    private EnumProperty<String> pick(
            EnchantmentId id,
            Keys label,
            Material icon,
            String path,
            List<String> options,
            Function<CustomEnchantment, String> current) {
        List<String> choices = options.isEmpty() ? List.of("") : options;
        return new EnumProperty<>(
                label.path(),
                Keys.MENU_EDITOR_PICK.path(),
                icon,
                guiWords,
                choices,
                () -> found(id).map(current).orElse(choices.get(0)),
                (viewer, option) -> option,
                option -> save(id, Map.of(path, option)),
                pickerLayout().entryIcon(),
                pickerLayout().fillerIcon(),
                pickerLayout().entrySlots(),
                pickerLayout().rows(),
                scheduler);
    }

    private ListProperty lines(
            EnchantmentId id,
            Keys label,
            Material icon,
            String path,
            Function<CustomEnchantment, List<String>> current) {
        return new ListProperty(
                INPUT_KEY,
                label.path(),
                icon,
                guiWords,
                () -> styler.theme(),
                () -> found(id).map(current).orElse(List.of()),
                written -> save(id, Map.of(path, List.copyOf(written))),
                listText(),
                pickerLayout(),
                prompt,
                scheduler);
    }

    private ListPropertyLayout pickerLayout() {
        return EditorLayouts.listSubMenu(dataFolder);
    }

    private static com.uxplima.uxmlib.menu.property.ListPropertyText listText() {
        return new com.uxplima.uxmlib.menu.property.ListPropertyText(
                Keys.MENU_EDITOR_LIST_TITLE.path(),
                Keys.MENU_EDITOR_LIST_ENTRY.path(),
                Keys.MENU_EDITOR_LIST_HINTS.path(),
                Keys.MENU_EDITOR_LIST_ADD.path(),
                Keys.MENU_EDITOR_LIST_ADD_PROMPT.path(),
                Keys.MENU_EDITOR_LIST_EDIT_PROMPT.path(),
                Keys.MENU_EDITOR_LIST_REMOVE_CONFIRM.path(),
                Keys.MENU_BUTTON_BACK.path(),
                Keys.MENU_EDITOR_LIST_EMPTY.path(),
                Keys.MENU_EDITOR_ACTION_LIST.path());
    }

    private void save(EnchantmentId id, Map<String, Object> values) {
        if (writer.write(id, values)) {
            contentChanged.run();
        }
    }

    private void askForANewEnchantment(MenuActionContext context) {
        Player player = context.player();
        prompt.prompt(
                player,
                InputRequest.of(INPUT_KEY, Keys.MENU_EDITOR_NEW.path()),
                written -> create(player, written),
                () -> open(player));
    }

    private void create(Player player, String written) {
        Optional<EnchantmentId> accepted = asIdentifier(written);
        if (accepted.isEmpty()) {
            messages.send(player, Keys.EDITOR_BAD_ID, Text.placeholder("input", written));
            scheduler.entity(player, () -> open(player));
            return;
        }
        EnchantmentId id = accepted.get();
        scheduler.async(() -> {
            boolean made = writer.create(id);
            if (made) {
                contentChanged.run();
            }
            scheduler.entity(player, () -> {
                messages.send(
                        player, made ? Keys.EDITOR_CREATED : Keys.EDITOR_EXISTS, Text.placeholder("name", id.value()));
                openProperties(player, id);
            });
        });
    }

    private void delete(Player player, EnchantmentId id) {
        scheduler.async(() -> {
            boolean gone = writer.delete(id);
            if (gone) {
                contentChanged.run();
            }
            scheduler.entity(player, () -> {
                messages.send(
                        player,
                        gone ? Keys.EDITOR_DELETED : Keys.ENCHANT_UNKNOWN,
                        Text.placeholder("name", id.value()));
                open(player);
            });
        });
    }

    private static Optional<EnchantmentId> asIdentifier(String written) {
        try {
            return Optional.of(EnchantmentId.of(written.strip().toLowerCase(Locale.ROOT)));
        } catch (IllegalArgumentException refused) {
            return Optional.empty();
        }
    }

    private Optional<CustomEnchantment> found(EnchantmentId id) {
        return content.catalogue().enchantment(id);
    }

    private String name(MenuContext context) {
        return row(context).enchantment().name().in(messages.localeOf(context.viewer()));
    }

    private String tile(MenuContext context) {
        Player viewer = context.viewer();
        CustomEnchantment enchantment = row(context).enchantment();
        Locale locale = messages.localeOf(viewer);
        Component title = Text.mini(styler.apply(enchantment.name().in(locale), locale));
        Component lore = Lore.of(styler.theme())
                .crumb(messages.render(viewer, Keys.MENU_EDITOR_CRUMB))
                .description(
                        messages.render(viewer, Keys.MENU_LORE_DESCRIPTION),
                        messages.render(viewer, Keys.MENU_EDITOR_DESCRIPTION))
                .details(messages.render(viewer, Keys.MENU_LORE_DETAILS))
                .row(
                        messages.render(viewer, Keys.MENU_EDITOR_ID_LABEL),
                        Text.mini(enchantment.id().value()))
                .row(
                        messages.render(viewer, Keys.MENU_EDITOR_MAX_LEVEL_LABEL),
                        Text.mini(String.valueOf(enchantment.maximumLevel())))
                .action(messages.render(viewer, Keys.MENU_EDITOR_ACTION_EDIT))
                .build();
        int slot = context.slot();
        return Text.serialize(
                slot < 0
                        ? Tiles.titled(styler.theme(), title, lore, HEADER)
                        : Tiles.titled(styler.theme(), title, lore, slot));
    }

    private static EnchantmentId idOf(MenuActionContext context) {
        return row(context.context()).enchantment().id();
    }

    private static Row row(MenuContext context) {
        return context.entry(Row.class);
    }
}
