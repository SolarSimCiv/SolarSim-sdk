# Comprehensive modding roadmap — SDK v0.2.0

The aim is a stable extension architecture that lets authors augment or replace
the game itself, from content-only packs to total conversions, without editing the
game source. It applies to desktop, Android, dedicated server, and the supported
Apple/console clients subject to their runtime and distribution constraints.

The public roadmap at https://docs.solarsim.fun/roadmap.html is the progress
source of truth. Maintain its acceptance checklist in
`docs-site/public/roadmap-data.js`. Each check has one status:
released, snapshot (in the latest public game snapshot only), verified (local
tests, not published), partial, or planned. The nav
and detailed roadmap compute the percentages directly from that file. Do not
advance a check based on an API declaration alone: verify its actual consumer
and behavior, and change verified to released only after publication.

## Implementation sequence

1. Complete the existing declarative pipeline. Finish custom craft simulation
   and persistence, tech tree display/asset hooks, and remaining content
   registries. Retest Antimatter Frontier from installation through gameplay.
2. Define stable, versioned extension contracts. Namespaced registry identifiers,
   explicit replacement/patch permissions, dependency resolution, deterministic
   ordering, graceful fallback, save migrations, and ownership are required.
   Migrate vanilla definitions and gameplay consumers onto these contracts.
3. Build UI and asset extension layers. Add screen registration, replacement,
   input mappings, layout and accessibility, localization, ship/tech/UI assets,
   rendering/audio lifecycles, cache budgets, and unload cleanup.
4. Extend simulation systems and world/AI providers. Define before/after and
   approved replacement hooks for the simulation, world generation, NPC AI,
   gameplay modes, physics, resources, colonies, combat, diplomacy and logistics.
   Keep deterministic behavior and make mods composable.
5. Design multiplayer parity with authoritative server actions, schema/version
   negotiation, mod hashes, capability/permission manifests, deterministic
   replicated state, client-only visual changes, and verified session lifecycle.
6. Implement a portable runtime with explicit capabilities on non-JVM platforms.
   Select the runtime after a feasibility spike for iOS/tvOS, consoles and
   platform distribution restrictions. Keep portable data and behavior separate
   from optional platform-specific extensions; fail safely when unsupported.
7. Finish sample mods, performance and security tests, documentation, IDE/Gradle
   templates, SDK/game version pairing, platform CI and actual device testing.
   Publish only when each supported capability is demonstrated end to end.

## Release gate

Use automated tests plus real in-game/device validation for each claimed
capability. Never transfer executable or privileged mod code silently from a
server. Preserve server authority, safe unload, save compatibility and
resource limits. Do not claim every platform supports a capability until it
has passed appropriate tests. Store deployment evidence alongside the
checklist update. The temporary navigation widget may be removed once the
roadmap is complete.


### Content integration update (2026-12-20)
- Strategic mod craft now build at the home spaceport, launch, travel known hyperlanes, consume upkeep and produce resources, and persist by namespaced ID. Disabled mods retain dormant instances. Native orbital craft and combat still need integration.
- Mod research is grouped by namespace, supports unlocks and bounded PNG icons, with spiral atlas integration still outstanding.
- Vanilla technology and craft definitions are visible in the registry; vanilla craft base costs consult it. Mod registration rejects duplicate and foreign IDs. Vanilla IDs are reserved; explicit opt-in overrides remain future work. Legacy tech ordinals, special mechanics and save format are unchanged.

### Native craft, atlas and controlled override follow-up (2026-12-20)
- A launched mod craft now owns a native orbital body via a persisted instance ID. Transit removes the body and reattaches it on arrival; collisions and world loss remove the matching mod state. Disabled mods retain their strategic instance but do not spawn a body until re-enabled.
- Optional craft JSON field `combat.attackPower` (0 to 1000, default 0) is an experimental battle-front power contribution. Hull loss scales with the participating craft's share of the enemy attack; civilian craft remain unarmed. A reference fleet hull is 100 hull units. No custom weapon geometry or projectile system yet.
- Mod technologies appear as selectable outer-branch atlas nodes with prerequisite lanes, state colors, PNG artwork and a research control. The ordinary research list remains available.
- Experimental cost-only override proposals: `data/overrides/craft/*.json` may specify `target` (an existing solarsim craft ID) and `buildCosts` (vanilla credit, food, structural, volatile or exotic resource IDs). Proposals are inert by default. Trusted game code must explicitly grant each mod/target using approveCraftCosts; one grant per target, no implicit last-mod-wins behavior; revoke or deactivate restores the base costs. Persistent per-world consent UI and other override types remain to be implemented.
- Native craft gameplay is locally tested on desktop and the Java server; Android compilation is checked. Multiplayer mod-specific authority and other platform builds/device testing remain separate acceptance gates. New combat and override contracts are development-only until SDK/game release.
### Save-scoped override permission follow-up (2026-12-20)
- Development-only: craft construction costs and vanilla technology science costs consult explicit civilization-save grants. Proposals are inert by default. The host can approve or revoke them in the civilization mod overrides section; one grant per target and type, bound to the proposing mod ID and SHA-256 of its JSON. A changed or unloaded proposal does not take effect; stale grants can be revoked. Existing saves start with no grants.
- Technology cost format: `data/overrides/tech/*.json` with `target` (existing vanilla technology ID) and `scienceCost` (finite, 0–1e9). Research timing, unlocks and other mechanics remain unchanged.
- This is civilization-save scope, not a universal server-wide rule. Dedicated server administration and remaining hardcoded systems are still pending.

### Additional registry-backed engine properties (development)
A declarative mod can submit a proposal in `data/overrides/<category>/*.json`:
```json
{"target":"solarsim:farm","properties":{"creditsPerLevel":20,"outputMultiplier":1.5}}
```
Supported property sets:
- building: `solarsim:farm`, `solarsim:mine`; creditsPerLevel, structuralsPerLevel (0..1e9); outputMultiplier and upkeepMultiplier (0..100). Level scaling, tech unlocks and construction material requirements remain intact.
- resource: vanilla resource IDs, colonyOutputMultiplier (0..100). Changes colony production before accounting, local storage, extraction and depletion; it does not change event rewards or every non-colony source.
- economy: Food, Structurals, Volatiles, Exotics; tradeMultiplier (0.01..100). Changes merchant and market quotes without rewriting saved price history.
- species: vanilla species IDs, oceanFit, landFit, rockFit, and world_rocky, world_desert, world_ocean, world_terran, world_ice, world_lava, world_toxic, world_gas, world_ice_giant, world_comet, world_bio (0..1). Changes population habitability; settlement eligibility, native species mechanics and NPC allocation rules are separate.

Added for 0.8.8c8.7-snapshot2, published 2026-12-23:
- spacecraft: vanilla craft IDs; upkeepPerDay, launchMass.
- payload: mining_rig, settlement_pod, spaceport, telescope_base; five base costs; telescope sciencePerDay and upkeepPerDay.
- operation: the seven world operations; five level-1 costs, six daily outputs, upkeepPerLevel.
- warship: `solarsim:warship`; base costs and daily upkeep.
- diplomacy: `solarsim:relations`; gift, charts and institute costs, institute research bonus.
- npc: `solarsim:rivals` (growth, starting and settler population, progress, expansion, world limits, fleet size, war chance) and `solarsim:pirates` (first day, launch interval, raider limit, base defense, bounties).
- technology: exoticsCost, effectValue (shared effect table), and named bonuses declared in `VanillaContent.TECH_BONUS`.
- vessel (freighter, tanker, miner, escort), hull and weapon: costs, key materials, mass and combat or cargo multipliers. spacecraft and payload also take key materials; spacecraft takes requiresResearch.
- diplomacy attitude thresholds; npc rival count, reach, crowding, minimum world capacity and the age for lifeless worlds.
- data/buildings/*.json: custom colony buildings (`GameContentRegistry.BuildingDef`, no SDK Java type yet), run by `ModBuildings`.
- Versus: the host sends its approvals as MOD_POLICY; they replace a player's own until the session ends.
Ranges are declared in `VanillaContent.registerNumericProperties`. Also added for snapshot2:
- technology `requires`: replaces a vanilla technology's prerequisites. Checked on load by `VanillaContent.canRequire`; loops between approved files are left out in `VanillaContent.requirements`. Ages take previousAgeTechnologies and requiresGoals.
- technology rules (levels, ranges, hazards, settlers, species discoveries) are named bonuses in `TECH_BONUS`.
- start: `solarsim:homeworld`; six resources, six key materials, population. Added once within `START_WINDOW` days and recorded in `ModCivState.startApplied`.
- species: research cost by branch, domes, homeworld ore, native way bonus, farm or power output, and the robotic upkeep and Dyson traits. Species overrides now apply to rivals of that species too.
- vessel, hull, weapon and warship take requiresResearch.
Still fixed: other technology unlocks, which species a discovery belongs to, and which goals an age asks for.

One mod can be granted per category and target. Existing saves use the unmodified defaults. Proposals are fingerprint-bound, conflicts are rejected, and revocation or unloading restores defaults. Save-local consent applies in singleplayer/shared host games. Dedicated hosts instead use a persistent administrator policy, applied to all civilizations:
```
mods override list
mods override approve <modId> <category|target> <sha256>
mods override revoke <category|target>
```
Use the exact proposal key and fingerprint shown in list (craft_cost and tech_cost are also valid categories). A stale grant requires explicit revocation and approval. `OverrideMultiplayerTest` covers a dedicated host with separate client processes in co-op and Versus. Platform parity and custom behavior are still separate acceptance gates.

### Simulation events, handles and replaceable systems (in development for snapshot3)
`SimHooks` is the SDK-free class the simulation asks (`Civ.hooks`; `SimHooks.NONE` is the unmodified game). `ModSimulation` implements it for builds that run mod code. It sends all 27 `SimulationEvents`, gives live handles, and runs approved replacements of `SimulationSystems`. Events that can be cancelled are asked where the action happens, before anything is spent. The rest are noticed by comparing the civilization once a tick. Replacements use the override grants above, with category `system` and the archive's SHA-256 as fingerprint.

`ModSimulationTest` (server) and `ModSimulationGameTest` (desktop) run sandboxed Java mods. `ModSimulationMultiplayerTest` plays a dedicated server with separate player processes, in co-op and Versus. In Versus every player's own copy acts on their own civilization (see below). Co-op joiners only get events for their own actions, and can't change anything; the host's copy is asked too, before the host applies them (`Coop.askMods`), and a refusal drops the whole change, cost included. `Coop.absorb` shares everything a civilization saves; a new saved record needs its own key in `Coop.keyOf` if it can repeat, and a line in `absorb`. Rivals make their demands on the host, so `RivalDemandEvent` is only sent there; `RivalDemandAnsweredEvent` is noticed from what each rival remembers, whoever answered. So a mod's rules hold for players whose device can't run its code. Replaced calculations for launch fuel and peace are still worked out on the player's own device. `Coop.askMods` doesn't ask about construction, trades and treaties yet; only the acting player's own copy is asked.

Plans, random streams, force fields, metadata versions and the game mode are saved in `ModCivState`. `SimFields` is the one place that works out a field's push, for flight and for predicted paths alike. `ModSimulation.migrate` upgrades metadata before any event is sent, all of it or nothing. The orbit speed a host sends already has its mods' answer in it, so joiners don't apply theirs.

### Game modes (in development for snapshot3)
`GameModeDef` is read from `data/gamemodes/*.json` into `ContentRegistries.gameModes()`. `GameModes` is the only class that plays by them: setup, start, switches, winning and losing. It uses no mod code, so consoles and Apple devices have modes too, but nobody has tried one on a device. A dedicated server reads the mode from its archives before it makes the galaxy (`GameModes.find`), because its mods start later. The Windows and console branches have no rival demands yet, so the `demands` switch does nothing there.

### Replays (in development for snapshot3)
`SimReplay` in the server plays a saved galaxy in a temporary folder with a fixed step and a seeded `Logistics.rnd`, and takes a fingerprint of the civilization, mod state and every body at the end of each day. `SimReplayTest` checks that a galaxy plays the same twice, and that a mod using `Math.random()` is caught.

Tests: `ModSimulationControlTest` and `SimReplayTest` (server), `DedicatedServerTest.aServerPlaysAModsGameMode`, and `ApiCoreTest` in the SDK.

The portable game was run headless as Wii, Vita, Xbox, iOS and tvOS: mods that are only code are refused, and a server that uses one can't be joined. A mod with both code and data can be joined: those players run its data, and the host applies its code. Data mods work in single player, co-op and Versus.

### Versus (from snapshot7)
Each player's game runs their civilization with the host's mods (`SimView.modsAct`); `ModManager.visiting` keeps their own client mods from changing it. `VS_MODS` carries the whole mod state just before the `VS_STATE`, `SNAP` or `VS_BACK` it belongs to. The host reads it into a new `Civ`, puts back what is its own to say (`ModCivState.keepHosts`), asks `ModCheck` whether it is possible, then its mods. `ModSimulation.of` is a player's civilization on the host: whatever a mod changes there is noted by `VsGame.touch`, sent as differences in `VS_DO`, and added to incoming states until the player's `VS_STATE` says they have it. `VsGame.hostRuns` says whose code the host runs for a player: server-side mods, those the device can't run (`MOD_READY`), and before space travel all of them. The dedicated server's own civilization is nobody's (`SimHooks.commons`). `VersusModsTest` plays it all with separate processes.

### Portable scripts and capabilities (snapshot4, SDK 0.2.0)
`api/script` compiles `scripts/*.solar` to a small instruction list and runs it with a step budget. It has its own `exp`, `sin`, `pow` and number printing, so results don't depend on the platform. Scripts go through the same handles, events, replacements and `ModUi` as Java mods. `ModRuntime` in the games starts them everywhere; `ModJava` adds Java where there is a JVM or ART. `ModCapability` says what each platform has, and `ApiCompatibility.refusal` turns a missing one into words for the player.

Evidence: `ScriptTest`, `ModDataTest` and `ExtensionContractTest` (SDK), `ScriptModTest` (server, all three game folders). `ParityTest` and `console/nettest/parity` play the same mod for 60 days on the JVM and in the console game and compare every line; that program also ran in Dolphin, in Vita3K and as a UWP app on Windows. C is compiled with `-ffp-contract=off`, or ARM and PowerPC would round some sums differently. No real console, phone or Apple device has run it.

`ModData` and `ModDataGenerator` (`src/datagen/java`, task `generateModData`) write a mod's files at build time and read each one back.

### Homeworlds, late resources and research galaxies (snapshot5)
- `SpeciesDef.homeworld` becomes `Civ.homeType`, saved as `hometype` only when it isn't a bio world, so older saves are unchanged. `Civ.living` and `Galaxy.Planet.living` are the places that ask whether a world is as good as a bio world. Without its mod, the homeworld's capacity is that of a bio world. A game without this field makes the homeworld a bio world again, so snapshot5 has protocol 83.
- `ResourceTypeDef.requiredTech` is checked by `ModGameplay.available` and `ModManager.applyDailyCustomResources`.
- `ResearchGalaxyDef` (`data/research/*.json`, one for each mod) is laid out and drawn by `TechTreeMap.Dwarf`. Without one, a mod's technologies circle the game's galaxy as before.

- `VisualDef.IconShape` (`shapes` of an icon in `data/visuals`) is worked out in plain arithmetic by `IconShapes`, at 32 to 512 pixels by how large it is drawn. `ModArt` does one large icon a frame and keeps them in the picture budget. The game's own technologies use the same renderer: `assets/tech_icons.txt`, written by `scripts/make_tech_icons.py`, with the branch symbol as the fallback (`TechIconsTest`).

Evidence: `IconShapesTest`, `ModAssetsTest`, `HomeworldTest` (server) and `ResearchGalaxyTest` (desktop). The console game was run headless as Wii, Vita, iOS, tvOS and Xbox with Antimatter Frontier Shared, and hosted and joined a co-op game with it.

### Client interfaces (added in 0.8.8c8.7-snapshot2)
`ModScreen` is the SDK-free hook the game's screen calls; `mods/ModUiBridge` implements it for builds that run mod code. Connected: HUD widgets, panels, planet buttons, system and galaxy overlays, and the started, screen, HUD, world, galaxy map and pointer events. `ModInterfaceTest` (desktop) runs a sandboxed Java mod through all of them with real input. Not connected: audio, the sound event, and the galaxy and empire handles.

`mods/ModScreens` adds whole screens, replacements of the game's screens, dialogs, menu buttons, themes and input actions; `mods/ModSurface` lays out and draws them. Screens and menu items cross `ModScreen` by the names in `GameScreen` and `GameMenuItem`, so builds that run no mod code need no SDK types. `ModScreensTest` (desktop) covers them with touch, keyboard and controller input. Phones, consoles and VR headsets are still to be tried.
