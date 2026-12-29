# Cobblemon Dual Names

![Cobblemon Dual Names: one Charizard and its names in six languages](docs/cover.jpg)

*Called CobbleRuToggle before 3.0.0. Your settings are kept.*

Client-side mod for Minecraft 1.21.1 (NeoForge and Fabric) that shows **Cobblemon** names in the language of the game, in a **second language of your choice**, or in both at once: `Charizard (リザードン)`.

- **Play in English?** Give your Pokémon their Japanese, French, German, Korean or Chinese names, and leave everything else in English.
- **Play in another language?** Keep the menus and descriptions in it, and see the English names you need for a wiki, for trading and for competitive play.

Search finds things by either name, whichever is shown.

| Pokémon names | Moves |
|:---:|:---:|
| ![Pikachu and Squirtle with English and Japanese names](docs/names.jpg) | ![The summary screen with English and Japanese moves](docs/moves.jpg) |

## Features

- **18 languages for the names**: English, German, Spanish (Spain, Ecuador), French (France, Canada), Italian, Japanese, Korean, Portuguese (Brazil, Portugal), Russian, Thai, Ukrainian, Vietnamese and Chinese (Simplified, Traditional, Hong Kong). The names come from Cobblemon itself. A name that a language does not have stays as it was.
- **Three choices for each category**: game language, second language or both. No restart, the resources reload by themselves.
  - **Pokémon names** (including regional and alternate forms)
  - **Moves**, **abilities** and **natures** (their descriptions stay in the game language)
  - **Held and battle items** (berries, gems, plates, orbs, mega stones; Poké Balls, food and medicine stay in the game language)
- **Search by any name**: the PC, the Pokédex, the creative inventory and JEI know the name in the game language, in the second language and in English. Nothing extra appears on the screen.
- **One key for all names** (`F8`, can be changed in Controls): to the second language and back, without changing the settings.
- **Your own names**: put them in `config/cobblerutoggle/<game language>.json` and they win over everything else. The file is picked up as soon as you save it; a `README.txt` in that folder shows an example.
- **List of untranslated texts**: give **Controls → Cobblemon Dual Names → Save untranslated texts** a key, and it writes everything in Cobblemon and its addons that has no translation yet to a file, ready for your own dictionary.
- **Bonus: a full Russian translation** of Cobblemon and 56 addons, including menus and descriptions. The complete list is in [CREDITS.md](CREDITS.md).
- **Client-side only**: servers do not need it.

| Settings | Choose a language |
|:---:|:---:|
| ![The settings: a card shows every name as it will look](docs/settings.jpg) | ![The list of languages, each with its name for Charizard](docs/languages.jpg) |

## Requirements

- **Minecraft** `1.21.1` and **Cobblemon** `1.8.x`
- NeoForge `21.1.267` or newer, **or** Fabric Loader `0.17.2` or newer with Fabric API. Forge Config API Port is bundled in the Fabric jar; Mod Menu is optional and opens the settings

## Installation

1. Put the `.jar` for your loader (`cobblemon-dual-names-neoforge-…` or `cobblemon-dual-names-fabric-…`) into your `mods` folder. If you have an old `cobblerutoggle-…` file there, delete it.
2. Open **Mods → Cobblemon Dual Names → Config** (on Fabric this needs Mod Menu; or edit `config/cobblerutoggle-client.toml`) and choose your second language. Until you do, it is English, or Japanese when the game itself is in English.
3. Choose for each category what to show, or press `F8` in the world to switch all names.

The built-in resource pack of the mod is always on. To give another language pack priority, move it above **Cobblemon Dual Names** in **Options → Resource Packs**.

## Support

The mod is free. If you enjoy it, you can [support me on Boosty](https://boosty.to/zomotsu).

## License

Released under the [MIT License](LICENSE). Copyright © 2026 Zomotsu.

---

## Русский

**Cobblemon Dual Names** (до версии 3.0.0 назывался CobbleRuToggle) показывает названия Cobblemon на языке игры, на втором языке, который вы выберете, или на обоих сразу: `Чаризард (Charizard)`. Клиентский мод для Minecraft 1.21.1, NeoForge и Fabric. Ваши настройки сохранятся.

- **Полный русский перевод** Cobblemon и 56 аддонов, вместе с меню и описаниями. Список в [CREDITS.md](CREDITS.md).
- **Второй язык на выбор**: английский, японский, французский и другие, всего 18 языков. Пока вы ничего не выбрали, это английский.
- Язык выбирается отдельно для **покемонов**, **приёмов**, **способностей**, **характеров** и **предметов**: **Моды → Cobblemon Dual Names → Настройки** (на Fabric нужен Mod Menu).
- `F8` в мире переключает все названия на второй язык и обратно, настройки при этом не меняются.
- **Поиск по любому названию** в ПК, Покедексе, творческом инвентаре и JEI: «чаризард» и `charizard` находят одно и то же.
- Свои названия можно вписать в `config/cobblerutoggle/ru_ru.json`, пример лежит рядом, в `README.txt`.
- Нашли аддон без перевода? Назначьте клавишу действию **Управление → Cobblemon Dual Names → Сохранить непереведённое**, и все такие тексты запишутся в файл.
- Если у вас остался старый файл `cobblerutoggle-…`, удалите его из папки `mods`.

Мод бесплатный. Если он вам нравится, можно [поддержать меня на Boosty](https://boosty.to/zomotsu).
