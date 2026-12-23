// Update task statuses only when their acceptance checks have passed.
// released = in a public SDK or stable game release; snapshot = in the latest public game snapshot only;
// verified = shown as "Tested locally": finished and tested here, not released; partial = in progress; planned = not verified.
export const updated = "2026-12-23";
export const target = "SDK v0.2.0";
export const snapshot = {
  game: "0.8.8c8.7-snapshot1",
  protocol: 79,
  published: "2026-12-22",
  sdk: "0.1.1-0.8.8c8.7-snapshot1",
  stable: "0.8.8c8.6 (protocol 78)",
  docs: "/#snapshot",
  release: "https://github.com/SolarSimCiv/game/releases/tag/v0.8.8c8.7-snapshot1",
  highlights: [
    "Custom species, resources, research, exploration events and spacecraft work in gameplay and are kept in saves.",
    "Mod craft are real orbiting craft: build, launch, travel, pay upkeep, produce, and fight at war fronts.",
    "Mod technologies appear on the technology atlas with prerequisite lanes and optional PNG icons.",
    "Mods can propose changes to vanilla costs, buildings, output, trade and species. Nothing changes until the save owner or server operator approves it.",
    "Spacecraft orbits no longer drift or jump."
  ],
  limits: [
    "In co-op, only the host can act on mod content. Mod actions are not yet available to dedicated-server players or in Versus.",
    "Apple Silicon startup and native macOS signing are still to be tested. Apple and console builds are sideload packages awaiting device testing."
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
    ["snapshot", "Resolve custom exploration events and rewards."],
    ["snapshot", "Prevent foreign declarative namespaces from overwriting vanilla definitions."],
    ["snapshot", "Implement registry-driven craft, construction, launch, movement, combat and persistence. Multiplayer and portable-platform validation are separate milestones."],
    ["snapshot", "Integrate custom technology tree branches, unlocks, icons and research presentation. Platform parity is a separate milestone."],
    ["verified", "Replace remaining hardcoded content with registry-backed definitions and explicit override rules. Snapshot1 covers craft and research costs, farm and mine economics, colony output, market quotes, species habitability and a server policy. Snapshot2 (in development) adds spacecraft, payloads, operations, ships and weapons, technology effects, rules and prerequisites, key materials, starting stock, species traits, diplomacy, rival and pirate rules, and custom buildings, tested with a dedicated host and separate clients in co-op and Versus. What each technology unlocks stays mostly fixed."]
  ] },
  { id: "ui", title: "Full interface modding", short: "UI", tasks: [
    ["verified", "Connect and validate the existing HUD, overlay, panel and action interfaces end to end. They were not connected in snapshot1. In development for snapshot2, and tested on desktop with a real Java mod."],
    ["verified", "Create, replace, extend and remove main menu and in-game screens. In development for snapshot2, and tested on desktop with a real Java mod. The two maps are extended with widgets and overlays rather than replaced."],
    ["verified", "Expose widget layout, themes, localization, accessibility and responsive scaling. In development for snapshot2, and tested on desktop with a real Java mod. Themes recolor mod screens and many game menus. Screen readers are not supported."],
    ["verified", "Expose input actions for touch, mouse, keyboard, controller and VR where applicable. In development for snapshot2, and tested on desktop with a real Java mod and simulated input. VR controllers count as controllers and are still to be tried on a headset."],
    ["verified", "Support navigation hooks, dialogs, screen transitions and safe restoration after unloading. In development for snapshot2, and tested on desktop with a real Java mod."]
  ] },
  { id: "assets", title: "Assets and rendering", short: "Assets", tasks: [
    ["verified", "Expand existing asset, canvas and audio interfaces into a validated runtime asset pipeline. In development for snapshot2, and tested on desktop with a real Java mod."],
    ["verified", "Support custom ship geometry, sprites, models, textures and animations. In development for snapshot2. Models are drawn as shaded pictures, without bones or live 3D."],
    ["verified", "Support icons for technologies, resources, species, ships and UI. In development for snapshot2; snapshot1 shows PNG icons for technologies only."],
    ["verified", "Support audio, music, fonts, effects and localization assets. In development for snapshot2. Fonts and effects need Java, so they work on Android and desktop only."],
    ["verified", "Add import, override, caching, fallback, memory budgets and unload lifecycle. In development for snapshot2, and tested on desktop with a real Java mod."],
    ["partial", "Validate rendering and asset formats on each supported client. Tested on desktop and in a test build of the console and Apple game. Real phones, consoles and Apple devices remain."]
  ] },
  { id: "simulation", title: "Simulation and game modes", short: "Simulation", tasks: [
    ["partial", "Expand existing simulation events and handles into cancellable, replaceable system contracts."],
    ["planned", "Expose deterministic simulation scheduling, physics, movement and orbital systems."],
    ["planned", "Expose colonies, buildings, population, economy, logistics and trade systems."],
    ["planned", "Expose combat, diplomacy, alliances, research, victory and progression."],
    ["planned", "Support custom game modes, scenarios, rulesets and total conversions."],
    ["partial", "Support custom persistent state, version migration, replay and deterministic tests. Declarative mod state persists in the snapshot; host-run migrations and replay remain."]
  ] },
  { id: "world-ai", title: "World generation and NPC AI", short: "World / AI", tasks: [
    ["planned", "Expose galaxy, star system, planet and resource generation hooks."],
    ["planned", "Support custom species behavior, civilizations, NPC roles and AI decision policies."],
    ["planned", "Allow behavioral replacements for exploration, diplomacy, economy and combat."],
    ["planned", "Expose scripted scenarios, quests, narrative, events and spawn rules."],
    ["planned", "Validate deterministic generation, AI performance and safe fallback behavior."]
  ] },
  { id: "multiplayer", title: "Multiplayer and server extensibility", short: "Multiplayer", tasks: [
    ["partial", "Complete existing network messages, server commands, player handles and scheduling APIs."],
    ["planned", "Define server-authoritative simulation operations and client-only presentation boundaries."],
    ["partial", "Synchronize mod identifiers, versions, hashes, manifests and dependency order. Mod offers carry IDs, versions and hashes; dependency order remains."],
    ["partial", "Validate custom state replication, join/rejoin, save/load and mod mismatch handling. The snapshot sends mod resources, research, events and override grants to clients; full session testing remains."],
    ["partial", "Support server-configurable permissions, resource limits and safe mod distribution. The snapshot adds a persistent server-wide override policy with console approval and revocation."],
    ["planned", "Test singleplayer, hosted co-op, competitive and dedicated server modes."]
  ] },
  { id: "portable", title: "Portable runtime and platform parity", short: "Platforms", tasks: [
    ["planned", "Choose and implement a deterministic portable scripting runtime for non-JVM hosts."],
    ["planned", "Define shared content and behavior APIs with explicit platform capability checks."],
    ["partial", "Validate Windows, Linux, macOS and Android standalone / store-compatible builds. Snapshot builds are published; Apple Silicon startup testing and native macOS signing remain."],
    ["partial", "Validate iOS/iPadOS and tvOS against runtime and distribution restrictions. Snapshot sideload packages are published; device testing remains."],
    ["partial", "Validate Xbox, PS Vita and Wii within their hardware and distribution constraints. Snapshot sideload packages are published; device testing remains."],
    ["planned", "Fail safely when a mod requests unsupported features; document platform differences."]
  ] },
  { id: "release", title: "SDK v0.2.0 readiness", short: "Release", tasks: [
    ["planned", "Add full end-to-end examples for assets, menus, custom ships, AI, networking and game modes."],
    ["planned", "Complete performance, security, compatibility, save migration and mod-unload tests."],
    ["planned", "Update SDK tooling, templates, docs, and source artifacts with the matching game version."],
    ["planned", "Run platform CI, device testing and dedicated server integration; verify playable examples."],
    ["planned", "Publish the SDK and corresponding game build, with changelog and accurate compatibility matrix."]
  ] }
];
const DONE = new Set(["released", "snapshot", "verified"]);
export const measured = tasks => tasks.filter(([status]) => DONE.has(status)).length;
export const percentage = tasks => tasks.length ? Math.round(100 * measured(tasks) / tasks.length) : 0;
