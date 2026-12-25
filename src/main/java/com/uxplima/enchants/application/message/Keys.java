package com.uxplima.enchants.application.message;

import com.uxplima.uxmlib.text.message.MessageKey;

public enum Keys implements MessageKey {
    BOOK_HINT("book.hint", "<subtext>Put this and an item in an anvil."),
    USAGE("admin.usage", "<tag:'ENCHANTS'> <body>Add <value>help<body> after this command to see everything it does."),
    VERSION("admin.version", "<tag:'ENCHANTS'> <body>uxmEnchants <value><version>"),
    DOCTOR_HEADER("admin.doctor.header", "<h:'How this plugin is'>"),
    DOCTOR_OK("admin.doctor.ok", "<good>ok<body>  <value><check><body>: <subtext><said>"),
    DOCTOR_WARN("admin.doctor.warn", "<warn>warn<body>  <value><check><body>: <subtext><said>"),
    DOCTOR_FAIL("admin.doctor.fail", "<bad>fail<body>  <value><check><body>: <subtext><said>"),
    DOCTOR_WELL("admin.doctor.well", "<tag:'ENCHANTS'> <body>Everything answered."),
    DOCTOR_UNWELL(
            "admin.doctor.unwell",
            "<etag:'ERROR'> <body>Something is wrong above. The console carries the whole of it."),
    DOCTOR_CHECK_STORAGE("admin.doctor.check.storage", "storage"),
    DOCTOR_CHECK_ENCHANTMENTS("admin.doctor.check.enchantments", "enchantments"),
    DOCTOR_CHECK_OTHER_ENCHANTMENTS("admin.doctor.check.other-enchantments", "other enchantment plugins"),
    DOCTOR_CHECK_PLACEHOLDERS("admin.doctor.check.placeholders", "placeholders"),
    DOCTOR_CHECK_CLAIMS("admin.doctor.check.claims", "claims"),
    DOCTOR_CHECK_WINDOWS("admin.doctor.check.windows", "menus"),
    DOCTOR_STORAGE_ANSWERED("admin.doctor.storage.answered", "the database answered: <where>"),
    DOCTOR_STORAGE_SILENT(
            "admin.doctor.storage.silent",
            "the storage did not answer, so preferences and cooldowns are lost on a restart"),
    DOCTOR_ENCHANTMENTS_NONE(
            "admin.doctor.enchantments.none",
            "no enchantment was read, so the anvil, the table and the books offer nothing"),
    DOCTOR_ENCHANTMENTS_READ("admin.doctor.enchantments.read", "<found> read"),
    DOCTOR_OTHER_ENCHANTMENTS_PRESENT(
            "admin.doctor.other-enchantments.present",
            "another enchantment plugin answered, and its enchantments count here too"),
    DOCTOR_OTHER_ENCHANTMENTS_ABSENT(
            "admin.doctor.other-enchantments.absent", "none answered, so a conflict that names one does nothing"),
    DOCTOR_PLACEHOLDERS_PUBLISHED("admin.doctor.placeholders.published", "published"),
    DOCTOR_PLACEHOLDERS_ABSENT(
            "admin.doctor.placeholders.absent",
            "PlaceholderAPI is missing or loaded after this plugin, so our placeholders show nothing"),
    DOCTOR_CLAIMS_PRESENT("admin.doctor.claims.present", "a claim plugin answered"),
    DOCTOR_CLAIMS_ABSENT(
            "admin.doctor.claims.absent", "no claim plugin is installed, so the block rules apply everywhere"),
    DOCTOR_WINDOWS_NONE("admin.doctor.windows.none", "no menu file was read, so no menu can open"),
    DOCTOR_WINDOWS_READ("admin.doctor.windows.read", "<count> read"),
    RELOADED("admin.reloaded", "<tag:'ENCHANTS'> <body>The configuration is loaded again, in <value><ms><body> ms."),
    RELOAD_FAILED("admin.reload-failed", "<etag:'ERROR'> <body>The reload failed. The console holds the reason."),
    CONTENT_BROKEN(
            "admin.content-broken",
            "<etag:'ERROR'> <body>The content did not load, so nothing changed: <subtext><reason>"),

    HOLD_AN_ITEM("error.hold-an-item", "<etag:'ERROR'> <body>Hold the item you mean in your main hand."),
    UNKNOWN_PLAYER("error.unknown-player", "<etag:'ERROR'> <body>No player here is called <value><name><body>."),
    UNKNOWN_WORLD("error.unknown-world", "<etag:'ERROR'> <body>This server has no world called <value><name><body>."),

    DROP_APPLIED("drop.applied", "<tag:'ENCHANTS'> <body>The book is on the item."),
    DROP_REFUSED("drop.refused", "<etag:'ERROR'> <body>That book does not go on that item."),
    DROP_TOO_EXPENSIVE(
            "drop.too-expensive", "<etag:'ERROR'> <body>That costs <level><levels><body> experience levels."),

    ENCHANT_UNKNOWN("enchant.unknown", "<etag:'ERROR'> <body>There is no enchantment called <value><name><body>."),
    ENCHANT_APPLIED(
            "enchant.applied", "<tag:'ENCHANTS'> <body>The item now carries <value><name> <level><roman><body>."),
    ENCHANT_REMOVED("enchant.removed", "<tag:'ENCHANTS'> <body><value><name><body> is off the item."),
    ENCHANT_NOT_ON_ITEM("enchant.not-on-item", "<etag:'ERROR'> <body>The item does not carry <value><name><body>."),
    ENCHANT_NOT_PERMITTED("enchant.not-permitted", "<etag:'ERROR'> <body>You cannot use <value><name><body>."),
    ENCHANT_WRONG_ITEM(
            "enchant.wrong-item", "<etag:'ERROR'> <body><value><name><body> does not go on a <value><item><body>."),
    ENCHANT_CONFLICTS("enchant.conflicts", "<etag:'ERROR'> <body>The item already carries <value><other><body>."),
    ENCHANT_REQUIRES("enchant.requires", "<etag:'ERROR'> <body>The item needs <value><other><body> on it first."),
    ENCHANT_OVER_MAXIMUM(
            "enchant.over-maximum", "<etag:'ERROR'> <body>The highest level of this is <level><maximum><body>."),
    ENCHANT_LIMIT_REACHED(
            "enchant.limit-reached",
            "<etag:'ERROR'> <body>The item is full at <value><total><body>. Run <value><command><body> to see why."),
    ENCHANT_TYPE_LIMIT_REACHED(
            "enchant.type-limit-reached",
            "<etag:'ERROR'> <body>The item already carries as many <value><type><body> as it may."),

    BOOK_GIVEN(
            "book.given",
            "<tag:'ENCHANTS'> <body><value><player><body> has a book of <value><name> <level><roman><body>."),
    BOOK_NONE_MATCHED("book.none-matched", "<etag:'ERROR'> <body>Nothing on this server matches that."),
    BOOK_INVENTORY_FULL(
            "book.inventory-full", "<etag:'ERROR'> <body>There is no room in that inventory, so the book dropped."),

    LIMIT_HEADER("limit.header", "<h:'Your limit'>"),
    LIMIT_BASE("limit.base", "<icon>| <body>Everybody starts with <value><base><body>."),
    LIMIT_NODE("limit.node", "<icon>| <body><value><node><body> raises that to <value><granted><body>."),
    LIMIT_NO_NODE("limit.no-node", "<icon>| <body>No node of yours raises it."),
    LIMIT_USED("limit.used", "<icon>| <body>This item uses <value><used><body> of <value><total><body>."),
    LIMIT_LEFT("limit.left", "<icon>| <body><value><left><body> left."),

    LIST_HEADER("list.header", "<h:'Enchantments'> <dim>(<value><count><dim>)"),
    LIST_ENTRY("list.entry", "<icon>| <value><name><dim> : <rank><rarity><dim>, <subtext><type>"),
    LIST_EMPTY("list.empty", "<tag:'ENCHANTS'> <body>This server defines no enchantment yet."),

    EXPORT_HEADER("export.header", "<h:'What this item carries'>"),
    EXPORT_LINE("export.line", "<subtext><line>"),
    EXPORT_EMPTY("export.empty", "<tag:'ENCHANTS'> <body>The item carries nothing of ours."),

    DESCRIPTIONS_ON("descriptions.on", "<tag:'ENCHANTS'> <body>Descriptions are <good>on<body>."),
    DESCRIPTIONS_OFF("descriptions.off", "<tag:'ENCHANTS'> <body>Descriptions are <bad>off<body>."),

    STRIP_STARTED("strip.started", "<tag:'ENCHANTS'> <body>Stripping <value><world><body>. This may take a while."),
    STRIP_DONE("strip.done", "<tag:'ENCHANTS'> <body><value><count><body> items in <value><world><body> are clean."),

    IMPORT_STARTED("import.started", "<tag:'ENCHANTS'> <body>Reading what <value><product><body> left behind."),
    IMPORT_DONE("import.done", "<tag:'ENCHANTS'> <body><value><count><body> items were brought across."),
    IMPORT_UNKNOWN(
            "import.unknown",
            "<etag:'ERROR'> <body>There is no importer for <value><product><body>. Try one of <value><known><body>."),

    MENU_MISSING("menu.missing", "<etag:'ERROR'> <body>The window <value><menu><body> has no file."),
    MENU_YES("menu.yes", "yes"),
    MENU_NO("menu.no", "no"),
    MENU_NONE("menu.none", "none"),
    MENU_GROUP_RARITY("menu.group.rarity", "By rarity"),
    MENU_GROUP_TYPE("menu.group.type", "By type"),
    MENU_GROUP_TARGET("menu.group.target", "By what it goes on"),

    MENU_BUTTON_BACK("menu.button.back", "<accent>« Back"),
    MENU_TITLE_EDITOR("menu.title.editor", "Enchantments"),
    MENU_LORE_DESCRIPTION("menu.lore.description", "Description"),
    MENU_LORE_DETAILS("menu.lore.details", "Details"),

    EDITOR_BAD_ID(
            "editor.bad-id",
            "<etag:'ERROR'> <body><value><input><body> will not do as an id. Letters, digits and dashes."),
    EDITOR_CREATED("editor.created", "<tag:'ENCHANTS'> <body><value><name><body> is written. Open it and fill it in."),
    EDITOR_EXISTS("editor.exists", "<etag:'ERROR'> <body>A file already carries the id <value><name><body>."),
    EDITOR_DELETED("editor.deleted", "<tag:'ENCHANTS'> <body><value><name><body> is gone."),
    EDITOR_OFF(
            "editor.off",
            "<etag:'ERROR'> <body>The in-game editor is off on this server."
                    + " Turn it on with <value>editor.enabled<body> in config.conf."),

    MENU_EDITOR_CRUMB("menu.editor.crumb", "Enchantment"),
    MENU_EDITOR_ENCHANT_CRUMB("menu.editor.enchant-crumb", "Editing"),
    MENU_EDITOR_DESCRIPTION("menu.editor.description", "Every line of the file, on a button."),
    MENU_EDITOR_VALUE("menu.editor.value", "<value>"),
    MENU_EDITOR_ACTION("menu.editor.action", "Click to change"),
    MENU_EDITOR_ACTION_EDIT("menu.editor.action-edit", "Click to edit"),
    MENU_EDITOR_ACTION_TOGGLE("menu.editor.action-toggle", "Click to turn it over"),
    MENU_EDITOR_PICK("menu.editor.pick", "Click to pick the next one"),
    MENU_EDITOR_NEW("menu.editor.new", "Type the id of the new enchantment"),
    MENU_EDITOR_DELETE("menu.editor.delete", "Delete this enchantment"),
    MENU_EDITOR_DELETE_CONFIRM("menu.editor.delete-confirm", "Click again to delete it"),
    MENU_EDITOR_ON("menu.editor.on", "on"),
    MENU_EDITOR_OFF("menu.editor.off", "off"),
    MENU_EDITOR_ID_LABEL("menu.editor.id-label", "Id"),
    MENU_EDITOR_MAX_LEVEL_LABEL("menu.editor.max-level-label", "Highest level"),
    MENU_EDITOR_NAME("menu.editor.name", "The name a player reads"),
    MENU_EDITOR_DESCRIPTION_LINE("menu.editor.description-line", "What it does, in one sentence"),
    MENU_EDITOR_RARITY("menu.editor.rarity", "How hard it is to find"),
    MENU_EDITOR_TYPE("menu.editor.type", "How it is drawn"),
    MENU_EDITOR_MAX_LEVEL("menu.editor.max-level", "The highest level any route hands out"),
    MENU_EDITOR_OVERPOWER("menu.editor.overpower", "How far an anvil may push it"),
    MENU_EDITOR_PERMISSION("menu.editor.permission", "The node a player needs"),
    MENU_EDITOR_TARGETS("menu.editor.targets", "What it goes on"),
    MENU_EDITOR_ANVIL_ITEMS("menu.editor.anvil-items", "The items an anvil takes"),
    MENU_EDITOR_TABLE_ITEMS("menu.editor.table-items", "The items a table offers it on"),
    MENU_EDITOR_CONFLICTS("menu.editor.conflicts", "What it will not sit beside"),
    MENU_EDITOR_ROUTE("menu.editor.route", "A way of finding it"),
    MENU_EDITOR_LIST_TITLE("menu.editor.list.title", "Lines"),
    MENU_EDITOR_LIST_ENTRY("menu.editor.list.entry", "<value><line>"),
    MENU_EDITOR_LIST_HINTS("menu.editor.list.hints", "<subtext>Left click to change it, right click to remove it."),
    MENU_EDITOR_LIST_ADD("menu.editor.list.add", "<accent>Add a line"),
    MENU_EDITOR_LIST_ADD_PROMPT("menu.editor.list.add-prompt", "Type the line to add"),
    MENU_EDITOR_LIST_EDIT_PROMPT("menu.editor.list.edit-prompt", "Type the line again"),
    MENU_EDITOR_LIST_REMOVE_CONFIRM("menu.editor.list.remove-confirm", "Right click again to remove it"),
    MENU_EDITOR_LIST_EMPTY("menu.editor.list.empty", "nothing yet"),
    MENU_EDITOR_ACTION_LIST("menu.editor.action-list", "Click to open the list"),

    LANGUAGE_CURRENT("language.current", "<tag:'ENCHANTS'> <body>You read this in <value><language><body>."),
    LANGUAGE_CHOICES("language.choices", "<tag:'ENCHANTS'> <body>You may read it in <value><languages><body>."),
    LANGUAGE_CHANGED("language.changed", "<tag:'ENCHANTS'> <body>You now read this in <value><language><body>."),
    LANGUAGE_ALREADY("language.already", "<tag:'ENCHANTS'> <body>You already read this in <value><language><body>."),
    LANGUAGE_RESET("language.reset", "<tag:'ENCHANTS'> <body>You no longer have a language of your own."),
    LANGUAGE_SEPARATOR("language.separator", "<dim>, "),
    LANGUAGE_UNKNOWN(
            "language.unknown",
            "<etag:'ERROR'> <body>This server has no <value><input><body>. It has <value><languages><body>."),
    LANGUAGE_FORCED(
            "language.forced",
            "<etag:'ERROR'> <body>This server reads one language, and it is <value><language><body>."),
    LANGUAGE_SET_PLAYER(
            "language.set-player", "<tag:'ENCHANTS'> <value><player><body> now reads <value><language><body>."),
    LANGUAGE_SET_PLAYER_AWAY(
            "language.set-player-away",
            "<tag:'ENCHANTS'> <value><player><body> is away and reads <value><language><body> from their next join."),
    LANGUAGE_RESET_PLAYER(
            "language.reset-player", "<tag:'ENCHANTS'> <value><player><body> no longer has a language of their own."),
    LANGUAGE_RESET_PLAYER_AWAY(
            "language.reset-player-away",
            "<tag:'ENCHANTS'> <value><player><body> is away, and their language is cleared at their next join."),
    LANGUAGE_FORCED_ANYWAY(
            "language.forced-anyway",
            "<tag:'ENCHANTS'> <body>It is kept, and everyone reads <value><language><body> while that is forced."),
    LANGUAGE_UNKNOWN_PLAYER(
            "language.unknown-player", "<etag:'ERROR'> <body>Nobody called <value><input><body> has played here."),

    COMMAND_NO_PERMISSION("command.no-permission", "<etag:'ERROR'> <body>You do not have permission to do that."),

    COMMAND_PLAYER_ONLY("command.player-only", "<etag:'ERROR'> <body>Only a player can run this command."),
    COMMAND_INVALID_VALUE(
            "command.invalid-value",
            "<etag:'ERROR'> <body><value><input><body> is not a valid <value><argument><body>."),
    COMMAND_INVALID_VALUE_WHY(
            "command.invalid-value-why",
            "<etag:'ERROR'> <body><value><input><body> is not a valid <value><argument><body>: <subtext><reason>"),
    COMMAND_NOT_ONE_OF(
            "command.not-one-of",
            "<etag:'ERROR'> <body><value><input><body> is not a valid <value><argument><body>. Try one of <value><allowed><body>."),
    COMMAND_INVALID_ARGUMENT("command.invalid-argument", "<etag:'ERROR'> <body><detail>"),
    COMMAND_BAD_ARGUMENT("command.bad-argument", "<etag:'ERROR'> <body>That argument is not valid."),
    COMMAND_INTERNAL_ERROR(
            "command.internal-error",
            "<etag:'ERROR'> <body>Something went wrong while running this command. The console holds the reason."),
    COMMAND_ON_COOLDOWN(
            "command.on-cooldown", "<etag:'ERROR'> <body>Wait <value><time><body> before you use this again."),
    COMMAND_USAGE_HEADER("command.usage-header", "<h:'Usage'>"),
    COMMAND_HELP_HEADER(
            "command.help-header", "<h:'Help'> <dim>/<value><command> <dim>(<value><page><dim>/<value><pages><dim>)"),
    COMMAND_HELP_ENTRY("command.help-entry", "<value>/<command><dim><arguments> • <subtext><description>"),
    COMMAND_HELP_ENTRY_BARE("command.help-entry-bare", "<value>/<command><dim><arguments>"),
    COMMAND_HELP_FILL_HINT("command.help-fill-hint", "<cta>Click<subtext> to write this command."),
    COMMAND_HELP_PAGE_HINT("command.help-page-hint", "<subtext>Page <value><page>"),
    COMMAND_HELP_PREVIOUS("command.help-previous", "<value>« previous"),
    COMMAND_HELP_NEXT("command.help-next", "<value>next »");

    public static final String DOCTOR_CHECKS = "admin.doctor.check";

    private final String path;
    private final String defaultTemplate;

    Keys(String path, String defaultTemplate) {
        this.path = path;
        this.defaultTemplate = defaultTemplate;
    }

    @Override
    public String path() {
        return path;
    }

    @Override
    public String defaultTemplate() {
        return defaultTemplate;
    }
}
