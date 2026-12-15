package com.uxplima.enchants.adapter.inbound.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;

import com.uxplima.enchants.adapter.inbound.ItemNames;
import com.uxplima.enchants.application.port.ContentSource;
import com.uxplima.enchants.domain.Catalogue;
import com.uxplima.enchants.domain.CustomEnchantment;
import com.uxplima.enchants.domain.EnchantmentId;
import com.uxplima.uxmlib.content.ContentNames;
import com.uxplima.uxmlib.menu.binding.MenuBindings;
import com.uxplima.uxmlib.menu.runtime.MenuActionContext;
import com.uxplima.uxmlib.menu.runtime.MenuContext;

public final class EnchantMenus implements Listener {

    public static final String WIKI = "wiki";

    public static final String GROUPED = "grouped";

    public static final String INFO = "info";

    private static final String SOURCE_FITTING = "enchants:fitting";
    private static final String SOURCE_GROUPS = "enchants:groups";

    private static final String CONDITION_INSPECTING = "enchants:inspecting";

    private static final String ACTION_INSPECT = "enchants:inspect";
    private static final String ACTION_INSPECT_HELD = "enchants:inspect-held";
    private static final String ACTION_CLEAR = "enchants:clear";
    private static final String ACTION_OPEN_INFO = "enchants:open-info";
    private static final String ACTION_OPEN_GROUP = "enchants:open-group";
    private static final String ACTION_OPEN_GROUPED = "enchants:open-grouped";
    private static final String ACTION_OPEN_WIKI = "enchants:open-wiki";

    private static final String TOKEN_ITEM = "wiki_item";
    private static final String TOKEN_ITEM_NAME = "wiki_item_name";
    private static final String TOKEN_COUNT = "wiki_count";
    private static final String TOKEN_STATE = "wiki_state";
    private static final String TOKEN_GROUP_NAME = "group_name";
    private static final String TOKEN_GROUP_KIND = "group_kind";
    private static final String TOKEN_GROUP_COUNT = "group_count";

    private static final String STATE_EMPTY = "empty";
    private static final String STATE_FILLED = "filled";

    private static final String DRAG_MATERIAL = "drag_material";

    private final ContentSource content;
    private final Windows windows;
    private final MenuWords words;
    private final Groups groups;

    private final Map<UUID, String> inspecting = new ConcurrentHashMap<>();

    private final Map<UUID, List<EnchantmentId>> grouped = new ConcurrentHashMap<>();

    public EnchantMenus(MenuBindings bindings, ContentSource content, Windows windows, MenuWords words) {
        this.content = Objects.requireNonNull(content, "content");
        this.windows = Objects.requireNonNull(windows, "windows");
        this.words = Objects.requireNonNull(words, "words");
        this.groups = new Groups(content, words);
        Objects.requireNonNull(bindings, "bindings");

        new EnchantTokens(bindings, content, words);

        bindings.list(SOURCE_FITTING, this::fitting);
        bindings.list(SOURCE_GROUPS, groups::all);
        bindings.condition(CONDITION_INSPECTING, (context, args) -> inspecting.containsKey(viewerOf(context)));
        bindings.action(ACTION_INSPECT, this::inspect);
        bindings.action(ACTION_INSPECT_HELD, this::inspectHeld);
        bindings.action(ACTION_CLEAR, this::clear);
        bindings.action(ACTION_OPEN_INFO, this::openInfo);
        bindings.action(ACTION_OPEN_GROUP, this::openGroup);
        bindings.action(ACTION_OPEN_GROUPED, context -> windows.open(context.player(), GROUPED, null));
        bindings.action(ACTION_OPEN_WIKI, context -> openWiki(context.player()));
        bindings.placeholder(TOKEN_ITEM, context -> inspecting.getOrDefault(viewerOf(context), ""));
        bindings.placeholder(TOKEN_ITEM_NAME, context -> ItemNames.of(inspecting.getOrDefault(viewerOf(context), "")));
        bindings.placeholder(
                TOKEN_COUNT, context -> String.valueOf(fitting(context).size()));
        bindings.placeholder(
                TOKEN_STATE, context -> inspecting.containsKey(viewerOf(context)) ? STATE_FILLED : STATE_EMPTY);
        bindings.placeholder(TOKEN_GROUP_NAME, context -> groups.of(context).name());
        bindings.placeholder(TOKEN_GROUP_KIND, context -> groups.of(context).kind());
        bindings.placeholder(
                TOKEN_GROUP_COUNT,
                context -> String.valueOf(groups.of(context).members().size()));
    }

    public void openWiki(Player player) {
        Objects.requireNonNull(player, "player");
        grouped.remove(player.getUniqueId());
        windows.open(player, WIKI, null);
    }

    public void openGrouped(Player player) {
        Objects.requireNonNull(player, "player");
        windows.open(player, GROUPED, null);
    }

    public void openInfo(Player player, CustomEnchantment enchantment) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(enchantment, "enchantment");
        windows.open(player, INFO, enchantment);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void forgetOnQuit(PlayerQuitEvent event) {
        forget(event.getPlayer().getUniqueId());
    }

    public void forget(UUID player) {
        Objects.requireNonNull(player, "player");
        inspecting.remove(player);
        grouped.remove(player);
    }

    private List<CustomEnchantment> fitting(MenuContext context) {
        Catalogue catalogue = content.catalogue();
        UUID viewer = viewerOf(context);
        String material = inspecting.get(viewer);
        if (material != null) {
            return catalogue.forAnvilItem(material);
        }
        List<EnchantmentId> group = grouped.get(viewer);
        if (group == null) {
            return catalogue.sorted();
        }
        List<CustomEnchantment> members = new ArrayList<>(group.size());
        for (EnchantmentId id : group) {
            catalogue.enchantment(id).ifPresent(members::add);
        }
        return List.copyOf(members);
    }

    private void inspect(MenuActionContext context) {
        String material = context.context().localPlaceholders().getOrDefault(DRAG_MATERIAL, "");
        if (material.isBlank()) {
            return;
        }
        inspecting.put(context.player().getUniqueId(), material.toUpperCase(Locale.ROOT));
        grouped.remove(context.player().getUniqueId());
        windows.redraw(context.player(), WIKI);
    }

    private void inspectHeld(MenuActionContext context) {
        Player player = context.player();
        ItemStack held = player.getInventory().getItemInMainHand();
        if (held.isEmpty()) {
            clear(context);
            return;
        }
        inspecting.put(player.getUniqueId(), ContentNames.upperOf(held));
        grouped.remove(player.getUniqueId());
        windows.redraw(player, WIKI);
    }

    private void clear(MenuActionContext context) {
        inspecting.remove(context.player().getUniqueId());
        grouped.remove(context.player().getUniqueId());
        windows.redraw(context.player(), WIKI);
    }

    private void openInfo(MenuActionContext context) {
        openInfo(context.player(), EnchantTokens.of(context.context()));
    }

    private void openGroup(MenuActionContext context) {
        Groups.Group group = groups.of(context.context());
        if (group.members().isEmpty()) {
            return;
        }
        List<EnchantmentId> ids = new ArrayList<>(group.members().size());
        for (CustomEnchantment member : group.members()) {
            ids.add(member.id());
        }
        UUID viewer = context.player().getUniqueId();
        inspecting.remove(viewer);
        grouped.put(viewer, List.copyOf(ids));
        windows.open(context.player(), WIKI, null);
    }

    private static UUID viewerOf(MenuContext context) {
        return context.viewer().getUniqueId();
    }

    public MenuWords words() {
        return words;
    }

    public List<EnchantmentId> defined() {
        List<EnchantmentId> ids = new ArrayList<>();
        for (CustomEnchantment enchantment : content.catalogue().sorted()) {
            ids.add(enchantment.id());
        }
        return List.copyOf(ids);
    }
}
