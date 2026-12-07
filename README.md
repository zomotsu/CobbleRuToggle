# CobbleRuToggle

Client-side NeoForge mod for Minecraft 1.21.1 that provides toggleable Russian translations for **Cobblemon** and **16 Cobblemon addons**.

Designed for Russian-speaking players who want Russian UI, tooltips, and descriptions while keeping the freedom to switch Pokémon, move, ability, or battle item names back to English (e.g., for easier wiki lookups and competitive play). When the Minecraft client language is set to English, this mod is inactive.

## Features

- **Per-category RU / EN toggles** (no restart required — resources reload automatically):
  - **Pokémon names** (including regional/alternate forms)
  - **Move names** (move descriptions remain in Russian)
  - **Ability names** (ability descriptions remain in Russian)
  - **Held and battle item names** (held items, berries, gems, plates, orbs, drives, mega stones; Poké Balls, food, and potions remain in Russian)
- **Russian UI & tooltips**: menus, prompts, and descriptions stay in Russian regardless of category toggles.
- **Flexible virtual resource pack**: the built-in `CobbleRuToggle` resource pack is optional and movable in **Options → Resource Packs**, so you can enable, disable, or reorder it alongside other Russian resource packs without conflicts.
- **Client-side only**: does not need to be installed on servers.

## Requirements

- **Minecraft**: `1.21.1`
- **Mod Loader**: NeoForge `21.1.x`
- **Required Mod**: Cobblemon `1.8.x`

## Installation & Usage

1. Place the `cobblerutoggle` `.jar` file into your `.minecraft/mods` folder.
2. Launch Minecraft with the Russian language selected (`Русский (Россия)`).
3. Open **Options → Resource Packs** and enable the built-in **CobbleRuToggle** pack (you can freely move it above or below other resource packs).
4. Open **Mods → CobbleRuToggle → Config** (or edit `config/cobblerutoggle-client.toml`) to toggle each category between `RU` and `EN`.

## Translated Mods

Includes original Russian translations for **17 mod namespaces** (Cobblemon + 16 addons). See [CREDITS.md](CREDITS.md) for the complete list.

## License

Released under the [MIT License](LICENSE). Copyright © 2026 Zomotsu.

---

## Русский

**CobbleRuToggle** — клиентский мод для Minecraft 1.21.1 (NeoForge) для русскоязычных игроков, добавляющий переключаемый русский перевод для **Cobblemon** и **16 аддонов**. На английском клиенте мод не активен.

- Позволяет независимо переключать язык (**RU / EN**) для **названий покемонов**, **атак**, **способностей** и **боевых/удерживаемых предметов** через меню **Моды → CobbleRuToggle → Настройки** (перезагрузка ресурсов происходит автоматически).
- Интерфейс, подсказки и описания всегда остаются на русском языке.
- Встроенный ресурспак **CobbleRuToggle** можно включать, отключать и перемещать в меню **Настройки → Наборы ресурсов**, чтобы он не конфликтовал с другими русификаторами.
- Полный список всех 17 переведённых пространств имён приведён в [CREDITS.md](CREDITS.md).
