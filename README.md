# CobbleRuToggle

![CobbleRuToggle: Russian Cobblemon, names in RU or EN](docs/cover.jpg)

Client-side mod for Minecraft 1.21.1 (NeoForge and Fabric) that provides toggleable Russian translations for **Cobblemon** and **16 Cobblemon addons**.

Designed for Russian-speaking players who want Russian UI, tooltips, and descriptions while keeping the freedom to switch Pokémon, move, ability, or battle item names back to English (e.g., for easier wiki lookups and competitive play). When the Minecraft client language is set to English, this mod is inactive.

| Pokémon names: RU or EN | English moves, Russian descriptions |
|:---:|:---:|
| ![Pikachu and Charmander with Russian and English names](docs/names.jpg) | ![The summary screen with Russian and English move names](docs/moves.jpg) |

## Features

- **Per-category RU / EN toggles** (no restart required — resources reload automatically):
  - **Pokémon names** (including regional/alternate forms)
  - **Move names** (move descriptions remain in Russian)
  - **Ability names** (ability descriptions remain in Russian)
  - **Held and battle item names** (held items, berries, gems, plates, orbs, drives, mega stones; Poké Balls, food, and potions remain in Russian)
- **Russian UI & tooltips**: menus, prompts, and descriptions stay in Russian regardless of category toggles.
- **Movable built-in resource pack**: the `CobbleRuToggle` pack is enabled out of the box and starts at the top. It cannot be switched off in **Options → Resource Packs**, but it is not locked in place: move another Russian resource pack above it to let that pack take priority.
- **Client-side only**: does not need to be installed on servers.

## Requirements

- **Minecraft**: `1.21.1`
- **Mod Loader**, one of:
  - NeoForge `21.1.267` or newer
  - Fabric Loader `0.17.2` or newer with Fabric API. Forge Config API Port is bundled in the jar; Mod Menu is optional and opens the config screen
- **Required Mod**: Cobblemon `1.8.x`

## Installation & Usage

1. Place the `.jar` for your loader (`cobblerutoggle-neoforge-…` or `cobblerutoggle-fabric-…`) into your `.minecraft/mods` folder.
2. Launch Minecraft with the Russian language selected (`Русский (Россия)`).
3. The built-in **CobbleRuToggle** pack is already enabled. To give another resource pack priority, move it above CobbleRuToggle in **Options → Resource Packs**.
4. Open **Mods → CobbleRuToggle → Config** (on Fabric this needs Mod Menu; or edit `config/cobblerutoggle-client.toml`) to switch each category between **Russian** and **English** (`RU` and `EN` in the file).

## Translated Mods

Includes original Russian translations for **17 mod namespaces** (Cobblemon + 16 addons). See [CREDITS.md](CREDITS.md) for the complete list.

## Support

The mod is free. If you enjoy it, you can [support me on Boosty](https://boosty.to/zomotsu).

## License

Released under the [MIT License](LICENSE). Copyright © 2026 Zomotsu.

---

## Русский

**CobbleRuToggle** — клиентский мод для Minecraft 1.21.1 (NeoForge и Fabric) для русскоязычных игроков, добавляющий переключаемый русский перевод для **Cobblemon** и **16 аддонов**. На английском клиенте мод не активен.

- Позволяет независимо переключать язык (**RU / EN**) для **названий покемонов**, **атак**, **способностей** и **боевых/удерживаемых предметов** через меню **Моды → CobbleRuToggle → Настройки** (на Fabric нужен Mod Menu; перезагрузка ресурсов происходит автоматически).
- Интерфейс, подсказки и описания всегда остаются на русском языке.
- Встроенный ресурспак **CobbleRuToggle** включён сразу после установки. Отключить его в меню **Настройки → Наборы ресурсов** нельзя, но он не закреплён: поставьте другой русификатор выше, и приоритет будет у него. Чтобы убрать перевод полностью, удалите мод.
- Полный список всех 17 переведённых пространств имён приведён в [CREDITS.md](CREDITS.md).

Мод бесплатный. Если он вам нравится, можно [поддержать меня на Boosty](https://boosty.to/zomotsu).
