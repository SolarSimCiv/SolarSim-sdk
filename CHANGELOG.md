# Changelog

## 0.3.0 (2026-12-31), for SolarSim Civ 0.9.0

Mod API 0.3.0. Everything here needs SolarSim Civ 0.9.0. Mods made with SDK 0.1.x and 0.2.0 keep running.

- **Custom People (`data/people/*.json`)**: added `PersonDef`, `ContentRegistries.people()`, `RegistryJsonLoader.parsePerson`, `ModData.person(...)`, Gradle `verifyModSandbox` validation, IntelliJ `people.schema.json`, optional `people` field on `SpeciesDef` and `NativeDef` (ABI backwards-compatible), an example in `example-universal-content`, and the **Custom People** docs chapter. The game draws them: a species with `people` looks as its file says in the commander creator. Tops include `armor`.
- **Variants for Custom People**: `variants` in `data/people/*.json` lists several versions of something, such as eight crowns, and `variant` on a part says which one it belongs to. Each person has one, keeps it, and hands it on to children; players choose it in the commander creator. Added `PersonDef.Variant` and `PersonDef.Option`. The limits on parts, shapes and points count what one person has, and the whole file has limits of its own.
- **`interior`** in the `map` of a building: what is seen when it opens in a city. The name of one of the game's 29 interiors, or a room of the mod's own made of the shapes Custom People use, with places for people. Without it the game picks rooms by `shape`, so existing mods need no change. Added `InteriorDef`, the schema, and one in `example-ages`. Older games refuse a mod that uses it.
- **Zoning**: `district` in the `map` of a building says which part of a city it stands in (`homes`, `trade`, `industry`, `farming`, `learning` or `parks`; without it the game picks by `shape`), and `zones` in the `home` of a game mode is the age from which players can zone their settlements. A settlement nobody zoned is balanced and changes no number. Added `MapRules.DISTRICTS`, schemas, tests, and both in `example-ages`. Older games refuse a mod that uses either.
- **Families**: `family` in the `home` of a game mode. The commander the player made founds it, and `heirsPerAge` times in each age one of the children takes over, looking like both parents. The player picks partners or leaves it to the family; some come from tribes and countries they know. An event can come up `on` `heir`. New conditions `generation`, `heirs`, `partner`, `no_partner`, `partner_tribe` and `partner_country`, and effects `heir`, `suitor`, `wedding`, `change_heir` and `succession`. The texts of events and quests can say `{commander}`, `{partner}` and `{heir}`. Added `GameModeDef.Family`, schemas, docs, tests, and an event in `example-ages`. A family changes no number by itself, and older games refuse a mod that uses it.
- **Cities, the commander and the family from Java and scripts**: `EmpireHandle.commander()`, `family()` and `cities()`; `ColonyHandle.cities()`, `cityCost()`, `findCityPlace(...)` and `foundCity(...)`; and `CityHandle`, `FamilyHandle`, `Person`, `CityLot`, `CityRoad`, `MapPoint` and `OrderResult`. A mod can zone districts and lots, draw roads, found cities, and choose partners and heirs, all through the checks a player's own orders go through. Scripts have the same as `empire.commander`, `empire.family`, `empire.cities` and `colony.foundCity(...)`.
- **New events** `CityFoundedEvent` and `FamilyChangedEvent`; `city_founded` and `family_changed` in scripts.
- **Opening places**: `ModUi.openGlobe`, `openCity` and `openBuilding`; `screens.globe`, `screens.city` and `screens.building` in scripts.
- **Checks**: `verifyModSandbox` now reads buildings too, names every bad file at once, and finds a species, native people or game mode that asks for a people or age the mod doesn't have. The mod site's check (`mod-check.jar`) reads a mod's data and scripts the same way.
- Buildings without `map` stand in the first city of their colony, with an inside that follows what they make. Existing mods get this without a change.
- **`example-family`**: a people, a family, a building with an inside, events and a script that uses the calls above.
- New docs chapter **Cities, the Commander & the Family**. Corrected: scripts open the planet map with `screens.planetMap(...)`.

## 0.2.0 (2026-12-28), for SolarSim Civ 0.8.8c8.7

The first full release of mod API 0.2.0. It is the same API as in 0.8.8c8.7-snapshot8, with nothing added or removed, and collects what
the entries for snapshots 1 to 8 below describe. New projects ask for 0.8.8c8.7. Mods made for its snapshots work as before.

## 0.2.0 (2026-12-27), for SolarSim Civ 0.8.8c8.7-snapshot8

- **Other tribes** (`tribes` in the `home` of a game mode): they live near where the player begins, and show on the planet map like native
  peoples once there is contact. New effects `meet_tribe`, `tribe_attitude` and `share_ages`, and conditions `tribe_met`, `tribe_unmet` and
  `tribe_behind`. The texts of an event can say `{tribe}`.
- **`tech_hint`**: an effect that makes one technology cheaper to research, before space travel.
- **`requires`** in the choices of an event: a technology the player has to know first.

Games up to snapshot7 refuse mods that use the new effects or conditions, or `tribes`.

## 0.2.0 (2026-12-27), for SolarSim Civ 0.8.8c8.7-snapshot7

The mod API is still 0.2.0, with no new classes. New projects ask for snapshot7. Mods for earlier games work as before, and more of
what they do now works in multiplayer:

- **Versus** runs mods in full: every player uses their technologies, craft, buildings, resources, events, quests, species and game
  modes in a civilization of their own. `sim.empire()` and `PlayerHandle.empire()` can change it, and the host checks and saves it.
- **Co-op**: every player can research, build, launch, trade and choose with mod content, not only the host.
- **Ages before space travel** work in co-op, Versus and on dedicated servers (`galaxy.scenario`).

## 0.2.0 (2026-12-27), for SolarSim Civ 0.8.8c8.7-snapshot6

The mod API is still 0.2.0. New projects ask for snapshot6. Mods for earlier games work as before.

- **Ages before space travel** (`data/ages/*.json`, `data/choices/*.json`, and `home` in game modes, technologies and buildings): a
  galaxy can begin on one planet, long before its first rocket. `startsAt` in `mod.json` says from which age a mod is open.
- **Planet map** (`map` in `data/buildings`): buildings with a place of their own on a flat map of the world, seen from space too.
  Open it with `ui.openPlanetMap(...)`, or `ui.planetMap(...)` in a script.
- **Technology tree looks** (`data/atlas/*.json`): timeline, rings, tree or your own layout, with backgrounds, shapes and lines.
- **Native peoples** (`data/natives/*.json`, Experimental): peoples who can't travel in space yet, with `native_met` and `native_changed`.
- `ModData` writes ages, choices, atlases and native peoples, and the new settings of technologies and game modes.
- A tenth example mod, `example-ages`, and a `sourceZip` task in the official add-ons.

## 0.2.0 (2026-12-26), for SolarSim Civ 0.8.8c8.7-snapshot5

The mod API is still 0.2.0. New projects ask for snapshot5.

Game versions up to snapshot4 ignore these settings, so a mod that uses them still loads there, except where noted.

- **`homeworld`** for species: the kind of world they start on, instead of always a bio world.
- **Research galaxies** (`data/research/*.json`): a mod's technologies get a dwarf galaxy of their own in the Technology Atlas.
- **`requiredTech`** for resources: hidden, not for sale and without daily income until a technology is researched.
- **Icons made of shapes** (`shapes` in `data/visuals`): the game draws them at the size they are seen, so they stay sharp when
  zoomed in. Unlike the rest, snapshot4 and earlier refuse a mod that has one.
- Each of the game's own technologies has an icon like that now. A mod's icon for a `solarsim:` technology takes its place, in the
  Technology Atlas too.

## 0.2.0 (2026-12-26), for SolarSim Civ 0.8.8c8.7-snapshot4

Mods made with SDK 0.1.x keep running. New projects declare mod API 0.2.0.

### New

- **World generation, civilizations, roles and quests** as JSON in `data/`, and as calculations Java mods can replace.
- **Scripts** (`scripts/*.solar`) that run on every platform, consoles and Apple devices included.
- **Capabilities**: a mod can say what it can't do without, and platforms that lack it refuse it with the reason.
- **Data generation** in `src/datagen/java`: code that writes a mod's JSON, scripts, pictures and sounds when it is built.
- **Upload checks**: mods.solarsim.fun runs the sandbox on every upload, and reads the version, platforms and signature from the file.
- **Nine example mods** in `examples/`, which the game's tests play.
- **`requires(...)` and `optional(...)`** in `solarsim { }` for other mods.
- **Editor schemas** for every folder in `data/`, and snapshots 2 and 3 in the New Project wizard.

### Changed

- A mod without Java is now built for every platform unless it lists its own.
- The game refuses mods made for an API version it doesn't have, and says why.
- The sandbox is stricter. Mods can't claim packages of Java, Android or the game, and can't use `Formatter`, `ResourceBundle`,
  `CompletableFuture`'s `...Async` methods, or change the default locale or time zone. Two files with one name are refused.
  Every published mod still passes.

### Fixed

- **Android**: a Java mod that left out a method such as `onEnable` could be switched off as soon as it started. Build it again with
  this plugin. The game also lets files built earlier run.
- A mod that failed halfway through its start could leave network handlers, tasks and commands behind.

### Compatibility

| Game | SDK | Protocol |
|---|---|---|
| 0.8.8c8.6 | 0.1.0-0.8.8c8.6 | 78 |
| 0.8.8c8.7-snapshot1 | 0.1.1-0.8.8c8.7-snapshot1 | 79 |
| 0.8.8c8.7-snapshot2 | 0.1.2-0.8.8c8.7-snapshot2 | 80 |
| 0.8.8c8.7-snapshot3 | 0.1.2-0.8.8c8.7-snapshot3 | 81 |
| 0.8.8c8.7-snapshot4 | 0.2.0-0.8.8c8.7-snapshot4 | 82 |
| 0.8.8c8.7-snapshot5 | 0.2.0-0.8.8c8.7-snapshot5 | 83 |

Mods and galaxies from c8.6 and snapshot3 were tested in this version. Galaxies from newer versions don't open in older ones.
