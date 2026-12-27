// Update task statuses only when their acceptance checks have passed.
// released = in a public SDK or stable game release; snapshot = in the latest public game snapshot only;
// verified = shown as "Tested locally": finished and tested here, not released; mostly = shown as "Partially": confirmed on the main platforms, others remain, counted as done; partial = in progress; planned = not verified.
export const updated = "2026-12-26";
export const target = "SDK v0.2.0";
export const snapshot = {
  game: "0.8.8c8.7-snapshot5",
  protocol: 83,
  published: "2026-12-26",
  sdk: "0.2.0-0.8.8c8.7-snapshot5",
  stable: "0.8.8c8.6 (protocol 78)",
  docs: "/#snapshot",
  release: "https://solarsim.fun/patch-notes?version=0.8.8c8.7-snapshot5",
  highlights: [
    "Every technology in the game has an icon of its own, drawn by the game and sharp at every zoom.",
    "A mod can give its research a dwarf galaxy of its own, beside the main one.",
    "Species from mods can start on another kind of world than a bio world.",
    "Resources from mods can wait until a technology is researched.",
    "Icons from mods can be made of shapes, which the game draws itself.",
    "From snapshot4: scripts that run the same on every platform, galaxies, civilizations and quests from mods, and nine example mods."
  ],
  limits: [
    "In co-op, only the host can act on mod content. Mod actions are not yet available to dedicated-server players or in Versus.",
    "In Versus, mods can refuse what players start but can't change the simulation.",
    "Asset features are confirmed on desktop, Android, Mac, iPhone, iPad and Apple TV, but not yet on real consoles. Interface, simulation and multiplayer features are tested on PC only."
  ]
};
// finished or fixed for the next snapshot, and not in any download yet; empty the list when it is released
export const next = {
  game: "the next snapshot",
  docs: "/#snapshot",
  highlights: [
    "Native peoples (Experimental): planets in new galaxies can host pre-space peoples of any species (including modded ones) to study, trade with, ally with or subjugate, across co-op, Versus and dedicated servers (galaxy.native_peoples).",
    "Planet map backend: flat wrap-around maps generated from each planet's surface with exact lon/lat placement matching the turning planet in space, species-based land/sea rules and regions, opened by mods.",
    "Historical ages, homeland clock and mod locking: eight built-in ages before space travel (Stone to Modern) with homeland simulation, choices, plagues, revolutions and rival countries. Other mods lock until their age (startsAt).",
    "Custom technology tree atlases (data/atlas/): timeline, rings, tree and custom layouts with procedural backgrounds, shapes and lines.",
    "Official add-ons and optional source zips: server-only official badge in the catalog and games, plus optional release source zips kept out of game downloads.",
    "SolarSim: Groundwork official add-on: plays through all eight historical ages with 92 technologies, 92 procedural vector icons, 63 buildings and wonders, 19 choices, 37 events and 10 quests.",
    "Server panel and AMP template migration: galaxy.native_peoples, galaxy.scenario and galaxy.worldgen controls, tested locally."
  ]
};
export const milestones = [
  { id: "foundation", title: "SDK foundation", short: "Foundation", tasks: [
    ["released", "Publish versioned Java API, Gradle tooling, sandbox and IntelliJ plugin."],
    ["released", "Define the .ssmod package, manifest, dependency and platform metadata."],
    ["released", "Provide SDK documentation, downloads and the mod catalog."],
    ["snapshot", "Load and activate the Antimatter Frontier archive and populate content registries in tests."],
    ["released", "Define stable extension contracts, API compatibility policy and migration rules. Reference helpers ship in SDK 0.1.1; the game does not call them yet."]
  ] },
  { id: "content", title: "Content and gameplay integration", short: "Content", tasks: [
    ["snapshot", "Expose custom species in new-galaxy creation and apply habitability and science modifiers."],
    ["snapshot", "Integrate custom resource production, trading and balances."],
    ["snapshot", "Integrate custom research, prerequisites, costs and modifiers."],
    ["snapshot", "Persist mod resource, research, species and event-choice state."],
    ["snapshot", "Let species start on another kind of world, resources wait for a technology, mods have a research galaxy of their own, and icons be made of shapes."],
    ["snapshot", "Resolve custom exploration events and rewards."],
    ["snapshot", "Prevent foreign declarative namespaces from overwriting vanilla definitions."],
    ["snapshot", "Implement registry-driven craft, construction, launch, movement, combat and persistence. Multiplayer and portable-platform validation are separate milestones."],
    ["snapshot", "Integrate custom technology tree branches, unlocks, icons and research presentation. Platform parity is a separate milestone."],
    ["snapshot", "Replace remaining hardcoded content with registry-backed definitions and explicit override rules. Snapshot1 covers craft and research costs, farm and mine economics, colony output, market quotes, species habitability and a server policy. Snapshot2 adds spacecraft, payloads, operations, ships and weapons, technology effects, rules and prerequisites, key materials, starting stock, species traits, diplomacy, rival and pirate rules, and custom buildings, tested with a dedicated host and separate clients in co-op and Versus. What each technology unlocks stays mostly fixed."]
  ] },
  { id: "ui", title: "Full interface modding", short: "UI", tasks: [
    ["snapshot", "Connect and validate the existing HUD, overlay, panel and action interfaces end to end. They were not connected in snapshot1. Added in snapshot2, and tested on desktop with a real Java mod."],
    ["snapshot", "Create, replace, extend and remove main menu and in-game screens. Added in snapshot2, and tested on desktop with a real Java mod. The two maps are extended with widgets and overlays rather than replaced."],
    ["snapshot", "Expose widget layout, themes, localization, accessibility and responsive scaling. Added in snapshot2, and tested on desktop with a real Java mod. Themes recolor mod screens and many game menus. Screen readers are not supported."],
    ["snapshot", "Expose input actions for touch, mouse, keyboard, controller and VR where applicable. Added in snapshot2, and tested on desktop with a real Java mod and simulated input. VR controllers count as controllers and are still to be tried on a headset."],
    ["snapshot", "Support navigation hooks, dialogs, screen transitions and safe restoration after unloading. Added in snapshot2, and tested on desktop with a real Java mod."]
  ] },
  { id: "assets", title: "Assets and rendering", short: "Assets", tasks: [
    ["snapshot", "Expand existing asset, canvas and audio interfaces into a validated runtime asset pipeline. Added in snapshot2, and tested on desktop with a real Java mod."],
    ["snapshot", "Support custom ship geometry, sprites, models, textures and animations. Added in snapshot2. Models are drawn as shaded pictures, without bones or live 3D."],
    ["snapshot", "Support icons for technologies, resources, species, ships and UI. Added in snapshot2; snapshot1 shows PNG icons for technologies only."],
    ["snapshot", "Support audio, music, fonts, effects and localization assets. Added in snapshot2. Fonts and effects need Java, so they work on Android and desktop only."],
    ["snapshot", "Add import, override, caching, fallback, memory budgets and unload lifecycle. Added in snapshot2, and tested on desktop with a real Java mod."],
    ["mostly", "Validate rendering and asset formats on each supported client. Confirmed working on the main platforms: desktop, Android, Mac, iPhone, iPad and Apple TV. Real game consoles remain."]
  ] },
  { id: "simulation", title: "Simulation and game modes", short: "Simulation", tasks: [
    ["snapshot", "Expand existing simulation events and handles into cancellable, replaceable system contracts. All 27 simulation events are sent, 11 can be cancelled, handles read and change the open galaxy, and approved mods can replace 16 of the game's calculations. Rivals' new demands can be stopped, watched and tuned. In co-op, the host's mods have the last word."],
    ["snapshot", "Expose deterministic simulation scheduling, physics, movement and orbital systems. Java mods can plan work by galaxy day, draw random numbers that repeat from the same save, add pulls and drag to star systems, read motion and orbits, push craft, and replace how fast everything orbits and travels."],
    ["snapshot", "Expose colonies, buildings, population, economy, logistics and trade systems. Java mods can read and change them, stop construction and trades, and replace capacity, growth, output, prices and pact income. In multiplayer, the host checks every player's construction and trades with its mods."],
    ["snapshot", "Expose combat, diplomacy, alliances, research, victory and progression. Java mods can read and change rivals, treaties, wars and research, stop treaties, and replace attitudes, who takes sides in a war, research time and winning. The game has no formal alliances, so there are none to change."],
    ["snapshot", "Support custom game modes, scenarios, rulesets and total conversions. A mod's data can set how a galaxy is made, how it starts, its rules, and how it is won or lost. Players choose a mode in New Galaxy, and co-op servers in their settings. Not available in Versus."],
    ["snapshot", "Support custom persistent state, version migration, replay and deterministic tests. Java mods keep data in the galaxy, and the game upgrades it when a mod changes its format. The dedicated server can record a galaxy, play it again and report the first day that differs. Recordings contain commands, not what players do on screen."]
  ] },
  { id: "world-ai", title: "World generation and NPC AI", short: "World / AI", tasks: [
    ["snapshot", "Expose galaxy, star system, planet and resource generation hooks. Mods choose which stars and worlds there are, what they yield, and place star systems made by hand. Java mods can also shape the map with code. The result is saved with the galaxy."],
    ["snapshot", "Support custom species behavior, civilizations, NPC roles and AI decision policies. Mods add computer civilizations with their own start, and roles that set how they settle, grow, trade and go to war."],
    ["snapshot", "Allow behavioral replacements for exploration, diplomacy, economy and combat. Java mods can decide where rivals settle, how they grow, advance and build ships, when they attack and what they offer, once the owner allows it."],
    ["snapshot", "Expose scripted scenarios, quests, narrative, events and spawn rules. Quests have stages, goals, choices and time limits. Events and civilizations have rules for when they come."],
    ["snapshot", "Validate deterministic generation, AI performance and safe fallback behavior. Galaxies come out the same after loading, on joining and without the mod, and the usual ones are unchanged. If a mod's code fails, the game decides."]
  ] },
  { id: "multiplayer", title: "Multiplayer and server extensibility", short: "Multiplayer", tasks: [
    ["snapshot", "Complete existing network messages, server commands, player handles and scheduling APIs. Packets, players, kicks, bans, chat and server events work the same in single player, in a player's own hosted game and on a dedicated server."],
    ["snapshot", "Define server-authoritative simulation operations and client-only presentation boundaries. The host's mods decide about research, launches, construction, trades, treaties, war and peace in co-op and Versus. Mods on a joined player's side can only read and show things. In Versus, mods can refuse actions but not change the simulation."],
    ["snapshot", "Synchronize mod identifiers, versions, hashes, manifests and dependency order. Everyone starts the same files in the same order, each mod after those it needs. A mod that lacks one stays off and says why."],
    ["snapshot", "Validate custom state replication, join/rejoin, save/load and mod mismatch handling. Tested with separate players who leave, come back, have other versions, or meet a server that doesn't send its mods. A restarted server keeps its galaxy and bans."],
    ["snapshot", "Support server-configurable permissions, resource limits and safe mod distribution. Server owners can block mods, take away permissions, choose who uses commands, and limit packets, tasks and time. Downloads are agreed to first, checked and paced."],
    ["snapshot", "Test singleplayer, hosted co-op, competitive and dedicated server modes. All four are tested with separate players on PC, and the console game joins and hosts with mods on a PC. Not yet tried on real devices."]
  ] },
  { id: "portable", title: "Portable runtime and platform parity", short: "Platforms", tasks: [
    ["snapshot", "Choose and implement a deterministic portable scripting runtime for non-JVM hosts. Mods can hold scripts in a small language of our own that runs in every build. The same 60 days gave the same results on PC, in the Dolphin (Wii) and Vita3K emulators, and in the Xbox build on a PC."],
    ["snapshot", "Define shared content and behavior APIs with explicit platform capability checks. Scripts use the same events, galaxy, saved data and replaceable calculations as Java, and have screens on phones, PC, Apple and Xbox. Mods can name what they need or ask in the game. A data generator writes JSON and scripts when a mod is built."],
    ["partial", "Validate Windows, Linux, macOS and Android standalone / store-compatible builds. Snapshot5 is published for all four. Snapshot2's Intel build has been opened on a real Mac; Apple Silicon startup testing and native macOS signing remain."],
    ["partial", "Validate iOS/iPadOS and tvOS against runtime and distribution restrictions. Snapshot5 sideload packages are published, and earlier test builds ran on a real iPhone, iPad and Apple TV. Distribution checks remain."],
    ["partial", "Validate Xbox, PS Vita and Wii within their hardware and distribution constraints. Snapshot5 sideload packages are published; device testing remains."],
    ["snapshot", "Fail safely when a mod requests unsupported features; document platform differences. A platform refuses a mod that needs something it lacks and says why. Wii and Vita have no mod screens, and the build stops a mod that forgets this. A script that fails or never ends is stopped, not the game. Checked without real devices."]
  ] },
  { id: "release", title: "SDK v0.2.0 readiness", short: "Release", tasks: [
    ["snapshot", "Add full end-to-end examples for assets, menus, custom ships, AI, networking and game modes. There are nine complete mods to copy from, and the game's own tests play them."],
    ["snapshot", "Complete performance, security, compatibility, save migration and mod-unload tests. Galaxies from c8.6, snapshot3 and snapshot4 open with their progress, published mods still run, mods leave nothing behind when switched off, and tests with hostile mods made the sandbox stricter."],
    ["snapshot", "Update SDK tooling, templates, docs, and source artifacts with the matching game version. The editor plugin checks every kind of data file, mods without Java are built for every platform, and Java mods that leave out optional methods now work on Android."],
    ["partial", "Run platform CI, device testing and dedicated server integration; verify playable examples. The examples are played on desktop, on servers with several players, in CI, and in the Wii and Vita emulators. Real devices remain."],
    ["snapshot", "Publish the SDK and corresponding game build, with changelog and accurate compatibility matrix. SDK 0.2.0 is published with snapshots 4 and 5."]
  ] }
];
const DONE = new Set(["released", "snapshot", "verified", "mostly"]);
export const measured = tasks => tasks.filter(([status]) => DONE.has(status)).length;
export const percentage = tasks => tasks.length ? Math.round(100 * measured(tasks) / tasks.length) : 0;
