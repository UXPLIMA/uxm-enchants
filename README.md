<p align="center">
  <img src="docs/images/banner.jpg" alt="uxmEnchants: custom enchantments, one file each" width="100%">
</p>

<p align="center">
  <a href="https://github.com/UXPLIMA/uxm-enchants/releases/latest"><img alt="Release" src="https://img.shields.io/badge/dynamic/json?url=https%3A%2F%2Fraw.githubusercontent.com%2FUXPLIMA%2Fuxm-enchants%2Fmain%2F.release-please-manifest.json&query=%24%5B%27.%27%5D&label=release&prefix=v&color=4c9a2a"></a>
  <a href="https://github.com/UXPLIMA/uxm-enchants/actions/workflows/ci.yml"><img alt="CI" src="https://github.com/UXPLIMA/uxm-enchants/actions/workflows/ci.yml/badge.svg"></a>
  <img alt="Paper | Folia 26.2+" src="https://img.shields.io/badge/Paper%20%7C%20Folia-26.2%2B-62b47a">
  <img alt="GPL-3.0" src="https://img.shields.io/badge/license-GPL--3.0-blue">
</p>

**uxmEnchants** adds custom enchantments, each written as one file, and weaves them into the enchanting table,
villager trades, loot chests, the anvil and books. Rarities decide how they are found, types decide how they are
shown and how many one item may carry, and targets decide which items and slots they fire from.

One jar, nothing else required. PlaceholderAPI, an economy and the claim plugins are used when present. Every
enchantment, window and line a player reads is a plain file, in seven languages.

**[Download](https://github.com/UXPLIMA/uxm-enchants/releases/latest)** ·
**[Manual](https://docs.uxplima.com/minecraft/plugins/uxmenchants)** ·
**[Report a bug](https://github.com/UXPLIMA/uxm-enchants/issues)**

## What it does

### Found the vanilla way

<img src="docs/images/sword.jpg" alt="A netherite sword with Ember III, Sharpened III and Thunderstruck II, each with a line saying what it does" width="100%">

The table offers them beside vanilla enchantments, villagers trade them, loot chests hold them, fishing and mob drops
can give them, and the anvil puts books on items. `rarities.conf` sets how likely each rarity is on each route and
the table level it starts at. Each enchantment on an item carries a line saying what it does.

### One file each

`enchantments/<id>.conf` holds one enchantment: its rarity, type, targets, highest level, what it conflicts with or
requires, and the effects it runs on one of twelve triggers such as attack, defend, block-break or periodic. Every
number can scale with the level. A wrong file refuses the reload as a whole and names the file, the key and the line,
so the server keeps what it had. Twelve enchantments ship as examples.

### Browse and edit in game

<img src="docs/images/menu.jpg" alt="The enchantments window with Ember hovered, showing its type, highest level and the items it goes on" width="100%">

`/enchants` lists every enchantment with the items it goes on. `/uxmenchants editor` creates and changes them in a
window that writes the same files. `/uxmenchants import` converts enchantments other plugins wrote as lore.

## Install

Download `uxmEnchants-<version>.jar` from the [latest release](https://github.com/UXPLIMA/uxm-enchants/releases/latest),
check it against `SHA256SUMS`, put it in `plugins/` and start the server. Paper or Folia 26.2 or later, Java 25.
More in [the manual](https://docs.uxplima.com/minecraft/plugins/uxmenchants).

## Build

```sh
./gradlew build       # format check, static analysis, the shaded jar and its check
./gradlew runServer   # a local Paper server with the plugin
```

More in [docs/README.md](docs/README.md). Every picture on this page was taken in game on a test server.

By [UXPLIMA](https://github.com/UXPLIMA) · GPL-3.0
