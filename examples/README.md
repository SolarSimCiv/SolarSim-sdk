# Example mods

Each folder is a complete mod that the game's own tests start and play. Copy the one closest to what you want.

| Folder | Shows | Runs on |
|---|---|---|
| [example-assets](example-assets) | A ship model, sprite sheet, icon and sound, drawn with formulas when the mod is built | Everything |
| [example-menus](example-menus) | Menu buttons, a screen, a display, a key, a dialog, two languages, saved settings | Android, desktop |
| [example-ship](example-ship) | A technology and the ship it unlocks, made by a data generator, and a script that rewards arrivals | Everything |
| [example-rivals](example-rivals) | Roles, a civilization that arrives later, a quest, and a script that changes what rivals decide | Everything |
| [example-network](example-network) | Packets, a command, tasks, and what belongs on the host in multiplayer | Android, desktop, servers |
| [example-game-mode](example-game-mode) | A game mode with its own galaxy, start, rules, quest, script and end | Everything |
| [example-ages](example-ages) | A start before space travel: two ages, buildings on the planet map, a choice of rulers, an event, and a technology tree with its own look | Everything |
| [example-family](example-family) | A people of its own, the family that leads them, a mill with a room inside, and a script that chooses heirs, zones towns and opens them | Everything |
| [example-universal-content](example-universal-content) | A resource, technology, craft, species and rule as plain JSON, with some Java on top | Everything (Java: Android, desktop, servers) |
| [example-client-hud](example-client-hud) | The smallest display over the game | Android, desktop |
| [example-server-admin](example-server-admin) | Commands and messages for a server. Players don't need it | Servers |

Build all of them, from the folder above this one:

```
./gradlew -p examples buildMod
```

The mods are then in `example-*/build/libs/*.ssmod`.

## Start your own from one

Copy a folder and add this `settings.gradle.kts` to it. The version is the SDK's, and it has to fit the game you play:

```kotlin
pluginManagement {
    repositories { maven("https://solarsim.fun/cdn/maven/"); google(); mavenCentral(); gradlePluginPortal() }
    plugins { id("net.notaglitch.solarsim.mod") version "0.3.0-0.9.0" }
}
dependencyResolutionManagement {
    repositories { maven("https://solarsim.fun/cdn/maven/"); google(); mavenCentral() }
}
rootProject.name = "my-mod"
```

Then change `modId`, the name and the packages, and run `gradlew buildMod`.
