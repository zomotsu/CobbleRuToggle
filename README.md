# CobbleRuToggle

![CobbleRuToggle: Russian Cobblemon, names in RU or EN](docs/cover.jpg)

Client-side mod for Minecraft 1.21.1 (NeoForge and Fabric) that shows **Cobblemon** names in your language or in English, and finds them by **either name** whichever one is shown: type `charizard` and get Чаризард. If you like, it can also show both at once: `Чаризард (Charizard)`.

Made for players who want the interface and descriptions in their own language but need English names for wiki lookups, trading, and competitive play. It works with every language Cobblemon is translated into. For Russian it also brings its own translations of **Cobblemon** and **56 Cobblemon addons**. When the Minecraft client language is English, the mod has nothing to do.

| Pokémon names: RU or EN | English moves, Russian descriptions |
|:---:|:---:|
| ![Pikachu and Charmander with Russian and English names](docs/names.jpg) | ![The summary screen with Russian and English move names](docs/moves.jpg) |

## Features

- **Three choices for each category**: game language, both, or English (no restart required — resources reload automatically):
  - **Pokémon names** (including regional/alternate forms)
  - **Move names** (move descriptions stay in your language)
  - **Ability names** (ability descriptions stay in your language)
  - **Held and battle item names** (held items, berries, gems, plates, orbs, drives, mega stones; Poké Balls, food, and potions stay in your language)
  - **Natures** and the mints named after them
- **Search in both languages**: whichever name is shown, the PC, the Pokédex, the creative inventory, and JEI find things by the name in your language and by the English one. Nothing extra appears on the screen, and it can be turned off in the settings.
- **Quick switch key** (`F8`, can be changed in Controls): switches all names to English and back without changing the settings.
- **Your own names**: put them in `config/cobblerutoggle/<language>.json` and they win over everything else. The file is picked up as soon as you save it; a `README.txt` in that folder shows an example.
- **List of untranslated texts**: give **Controls → CobbleRuToggle → Save untranslated texts** a key, and it writes everything in Cobblemon and its addons that still has no translation to `config/cobblerutoggle/untranslated_<language>.json`, ready to be translated in your own dictionary.
- **Russian translations**: Cobblemon and 56 addons, including menus, prompts, and descriptions.
- **Movable built-in resource pack**: the `CobbleRuToggle` pack is enabled out of the box and starts at the top. It cannot be switched off in **Options → Resource Packs**, but it is not locked in place: move another Russian resource pack above it to let that pack take priority.
- **Client-side only**: does not need to be installed on servers.

![The settings screen: every row shows an example of the names](docs/settings.jpg)

## Requirements

- **Minecraft**: `1.21.1`
- **Mod Loader**, one of:
  - NeoForge `21.1.267` or newer
  - Fabric Loader `0.17.2` or newer with Fabric API. Forge Config API Port is bundled in the jar; Mod Menu is optional and opens the config screen
- **Required Mod**: Cobblemon `1.8.x`

## Installation & Usage

1. Place the `.jar` for your loader (`cobblerutoggle-neoforge-…` or `cobblerutoggle-fabric-…`) into your `.minecraft/mods` folder.
2. Launch Minecraft in any language except English.
3. The built-in **CobbleRuToggle** pack is already enabled. To give another resource pack priority, move it above CobbleRuToggle in **Options → Resource Packs**.
4. Open **Mods → CobbleRuToggle → Config** (on Fabric this needs Mod Menu; or edit `config/cobblerutoggle-client.toml`) to switch each category to **Game language**, **Both**, or **English** (`NATIVE`, `BOTH`, and `EN` in the file).
5. Press `F8` in the world to switch all names to English and back.

## Translated Mods

Includes original Russian translations for **57 mod namespaces** (Cobblemon + 56 addons). See [CREDITS.md](CREDITS.md) for the complete list.

## Support

The mod is free. If you enjoy it, you can [support me on Boosty](https://boosty.to/zomotsu).

## License

Released under the [MIT License](LICENSE). Copyright © 2026 Zomotsu.

---

## Русский

**CobbleRuToggle** — клиентский мод для Minecraft 1.21.1 (NeoForge и Fabric), который показывает названия Cobblemon на языке игры или на английском и находит их **по любому из двух названий**: введите `charizard` и найдёте Чаризарда. Если хочется, может показывать и оба сразу: `Чаризард (Charizard)`. Для русского языка в нём есть свой перевод **Cobblemon** и **56 аддонов**. С другими языками работает переключение названий. На английском клиенте моду делать нечего.

- Позволяет отдельно выбирать язык (**язык игры, оба или английский**) для **названий покемонов**, **атак**, **способностей**, **характеров** и **боевых/удерживаемых предметов** через меню **Моды → CobbleRuToggle → Настройки** (на Fabric нужен Mod Menu; перезагрузка ресурсов происходит автоматически).
- Клавиша `F8` в мире переключает все названия на английский и обратно и не меняет настройки. Её можно сменить в настройках управления.
- Поиск понимает оба языка: в ПК, Покедексе, творческом инвентаре и JEI «чаризард» и `charizard` находят одно и то же, какое бы название ни показывалось. На экране при этом ничего лишнего нет, а в настройках поиск на двух языках можно выключить.
- Свои названия можно вписать в `config/cobblerutoggle/ru_ru.json`: они важнее всего остального и подхватываются сразу после сохранения. Пример лежит рядом, в `README.txt`.
- Нашли аддон без перевода? Назначьте клавишу действию **Управление → CobbleRuToggle → Сохранить непереведённое**: все такие тексты запишутся в `config/cobblerutoggle/untranslated_ru_ru.json`, откуда их можно перенести в свой словарь.
- Интерфейс, подсказки и описания всегда остаются на языке игры.
- Встроенный ресурспак **CobbleRuToggle** включён сразу после установки. Отключить его в меню **Настройки → Наборы ресурсов** нельзя, но он не закреплён: поставьте другой русификатор выше, и приоритет будет у него. Чтобы убрать перевод полностью, удалите мод.
- Полный список всех 57 переведённых пространств имён приведён в [CREDITS.md](CREDITS.md).

Мод бесплатный. Если он вам нравится, можно [поддержать меня на Boosty](https://boosty.to/zomotsu).
