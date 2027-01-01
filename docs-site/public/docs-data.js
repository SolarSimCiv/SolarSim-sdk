export const DOC_SECTIONS = [
  {
    id: "multiplatform",
    group: "Getting Started",
    title: "Multiplatform Support & Compatibility",
    summary: "Windows, Linux, macOS, Android, dedicated servers, iOS/iPadOS, Apple TV, Xbox, PS Vita and Wii: runtimes, release status, cross-play and testing.",
    body: `
<div class="callout callout-info"><strong>[CURRENTLY BROKEN] Release status:</strong> SolarSim Civ Alpha 0.8.8c8.6 (protocol 78) introduces official mod support and the SolarSim SDK. Platform compatibility and mod capabilities may vary by runtime.</div>
<div class="callout"><strong>Latest release:</strong> <code>0.9.0c2</code> (protocol 87) is the default download. It plays together with <code>0.9.0</code> and <code>0.9.0c1</code> and adds nothing to the mod API. See <a href="#snapshot">what's new since 0.8.8c8.8</a>.</div>
<h3>Platform families</h3>
<table><thead><tr><th>Target</th><th>Manifest ID</th><th>Runtime / distribution</th></tr></thead><tbody>
<tr><td>Windows, Linux, macOS</td><td><code>desktop</code></td><td>Java desktop runtime; platform-specific downloads and Linux package channels where available.</td></tr>
<tr><td>Android</td><td><code>android</code></td><td>Android ART; standalone APK; DEX for executable mods.</td></tr>
<tr><td>Dedicated server</td><td><code>server</code></td><td>Headless JVM; server-side simulation and multiplayer hosting.</td></tr>
<tr><td>iPhone / iPad</td><td><code>ios</code></td><td>TeaVM-C / Metal; experimental Apple build, signing and provisioning required.</td></tr>
<tr><td>Apple TV</td><td><code>tvos</code></td><td>TeaVM-C / Metal; experimental tvOS build.</td></tr>
<tr><td>Xbox</td><td><code>xbox</code></td><td>TeaVM-C / D3D11 UWP; experimental developer deployment.</td></tr>
<tr><td>PlayStation Vita</td><td><code>vita</code></td><td>TeaVM-C / vita2d; experimental homebrew VPK.</td></tr>
<tr><td>Nintendo Wii</td><td><code>wii</code></td><td>TeaVM-C / libogc GX; experimental homebrew DOL.</td></tr>
</tbody></table>
<p>Desktop operating systems share one manifest ID; iOS includes iPadOS. Web and VR builds are not additional mod platform IDs. Do not advertise compatibility with them based on this matrix.</p>
<h3>Choosing a portable mod</h3>
<p>Use declarative JSON resources, technologies, crafting, species, events, lore and rules plus assets for the broadest compatibility. Java entrypoints execute only on JVM/DEX targets; native targets skip executable bytecode. A hybrid archive must remain functional without its Java entrypoint on every native target it advertises. From snapshot4, <a href="#scripts">scripts</a> bring behavior and screens to those targets too. See <a href="#console-idevice-modding">native modding</a> and <a href="#declarative-rules">declarative rules</a>.</p>
<h3>Multiplayer and saves</h3>
<p>Clients and servers must use compatible network protocols. Versions with different protocols cannot play together: c8.6 uses 78, c8.7-snapshot1 uses 79, c8.7-snapshot2 uses 80, c8.7-snapshot3 uses 81, c8.7-snapshot4 uses 82, c8.7-snapshot5 uses 83, c8.7-snapshot6 uses 84, c8.7-snapshot7 uses 85, and c8.7-snapshot8 and c8.7 use 86. Required universal mods must support the joining client's platform; review the consent dialog and test rejection of incompatible mods. Server-only mods do not require client Java execution. Back up worlds before changing versions or mod sets; cross-platform save portability should be tested rather than assumed.</p>
<h3>Which versions go together</h3>
<table><thead><tr><th>Game</th><th>SDK to build with</th><th>Protocol</th><th>New for mods</th></tr></thead><tbody>
<tr><td><code>0.8.8c8.6</code></td><td><code>0.1.0-0.8.8c8.6</code></td><td>78</td><td>JSON content, basic Java</td></tr>
<tr><td><code>0.8.8c8.7-snapshot1</code></td><td><code>0.1.1-0.8.8c8.7-snapshot1</code></td><td>79</td><td>JSON on consoles and Apple devices, overrides</td></tr>
<tr><td><code>0.8.8c8.7-snapshot2</code></td><td><code>0.1.2-0.8.8c8.7-snapshot2</code></td><td>80</td><td>Screens, art, sound, input</td></tr>
<tr><td><code>0.8.8c8.7-snapshot3</code></td><td><code>0.1.2-0.8.8c8.7-snapshot3</code></td><td>81</td><td>Simulation, game modes, multiplayer</td></tr>
<tr><td><code>0.8.8c8.7-snapshot4</code></td><td><code>0.2.0-0.8.8c8.7-snapshot4</code></td><td>82</td><td>World generation, rivals, quests, scripts</td></tr>
<tr><td><code>0.8.8c8.7</code></td><td><code>0.2.0-0.8.8c8.7</code></td><td>86</td><td>The first full release with everything from its snapshots</td></tr>
<tr><td><code>0.9.0</code> (the default download)</td><td><code>0.3.0-0.9.0</code></td><td>87</td><td>Custom people, building interiors, cities, zoning and families</td></tr>
<tr><td><code>0.8.8c8.8</code></td><td><code>0.2.0-0.8.8c8.7</code></td><td>86</td><td>A hotfix. Nothing changes for mods, so the SDK stays the same</td></tr>
<tr><td><code>0.8.8c8.7-snapshot8</code></td><td><code>0.2.0-0.8.8c8.7-snapshot8</code></td><td>86</td><td>Other tribes before space, cheaper technologies, event choices that need a technology</td></tr>
<tr><td><code>0.8.8c8.7-snapshot7</code></td><td><code>0.2.0-0.8.8c8.7-snapshot7</code></td><td>85</td><td>Full mod support in Versus and for every co-op player, ages before space in multiplayer</td></tr>
<tr><td><code>0.8.8c8.7-snapshot6</code></td><td><code>0.2.0-0.8.8c8.7-snapshot6</code></td><td>84</td><td>Native peoples, planet map, ages before space, technology tree looks</td></tr>
<tr><td><code>0.8.8c8.7-snapshot5</code></td><td><code>0.2.0-0.8.8c8.7-snapshot5</code></td><td>83</td><td>Research galaxies, homeworlds, icons made of shapes</td></tr>
</tbody></table>
<ul>
<li><strong>Older mods in a newer game:</strong> supported. The game's tests start the published Antimatter Frontier 0.1.1, 0.2.1, 0.3.0 and 0.4.0. A test also checks that every method of the SDKs for c8.6 and snapshots 1 to 4 is still there.</li>
<li><strong>Newer mods in an older game:</strong> refused with the version they need, from snapshot4. Earlier games may start them and fail. Set <code>minGameVersion</code> to the oldest game you have tried.</li>
<li><strong>Older saves:</strong> galaxies made in c8.6 to c8.8 and snapshot3 to snapshot8 open in 0.9.0, with and without the mod they were made with. Opening a newer galaxy in an older game isn't supported.</li>
<li><strong>Multiplayer:</strong> everyone needs the same protocol.</li>
</ul>
<h3>Input, rendering and resource budgets</h3>
<p>Test touch, mouse/keyboard and controller navigation as appropriate, including focus, back/cancel, small displays, text clipping and scrolling. Use the platform's documented mod memory budget, especially the Wii's 4 MB limit; keep assets small and avoid relying on desktop-only APIs. See <a href="#client-ui-audio">client UI and audio</a> for API details.</p>
<h3>Platform validation</h3>
<p>Alpha 0.9.0c2 builds are available through the official downloads page. Native console and Apple builds remain experimental; successful builds do not establish full gameplay or mod compatibility on physical hardware. Test mods on each advertised target.</p>
<p>Use <a href="https://solarsim.fun/downloads">official downloads</a> for released builds and <a href="https://mods.solarsim.fun">the mod hub</a> for published mod compatibility. No retail console store availability is implied.</p>`,
  },
  {
    id: "snapshot",
    group: "Getting Started",
    title: "What's New in 0.9.0",
    summary: "What the latest release adds for mods, how to get it, and what still has limits.",
    body: `
<div class="callout"><strong>Full release.</strong> SolarSim Civ <code>0.9.0</code> (<code>Net.PROTO = 87</code>) pairs with SDK <code>0.3.0-0.9.0</code>. Everyone who plays together needs this version.</div>
<h3>What mods can add now</h3>
<ul>
<li><strong>Peoples</strong> of their own (<code>data/people</code>), drawn from shapes, seen in the character creator, in cities and inside buildings.</li>
<li><strong>Interiors and districts</strong> for buildings: what is seen when one opens, and the part of a city it stands in.</li>
<li><strong>Families</strong> and zoning in game modes that begin before space travel.</li>
<li><strong>Cities, the commander and the family</strong> can be read and changed from Java and scripts.</li>
</ul>
<h3>Get the release</h3>
<p>On Windows, macOS and Linux, the SolarSim launcher updates by itself. On Android, <a href="https://solarsim.fun/cdn/releases/alpha/0.9.0c2/SolarSimCiv-v0.9.0c2-270101200.apk">download the APK</a>. See the <a href="https://solarsim.fun/patch-notes?version=0.9.0c2">patch notes</a> for players. For iPhone and iPad, sideload the <a href="https://solarsim.fun/cdn/experimental/0.9.0c2/SolarSimCiv-iOS-iPadOS-0.9.0c2.ipa">iOS package</a>; for Apple TV, the <a href="https://solarsim.fun/cdn/experimental/0.9.0c2/SolarSimCiv-tvOS-0.9.0c2.ipa">tvOS package</a>.</p>
<h3>Preparing your mod</h3>
<p>For players on the default download, set <code>minGameVersion</code> to <code>0.9.0</code>, which the Gradle plugin and the New Project wizard now fill in for you. Mods made for earlier versions keep running and don't need changes, with one exception: if yours has Java, runs on Android and was built before snapshot4, <a href="#gradle-signing">build it again</a>.</p>
<p>The mod API is 0.3.0. Games up to 0.8.8c8.8 refuse files that use what 0.9.0 added. The game runs mods for 0.1.x, 0.2.0 and 0.3.0. Leave <code>apiVersion</code> out unless you have a reason to set it.</p>
<h3>New for mods in snapshot8</h3>
<table><thead><tr><th>Feature</th><th>What works</th><th>Reference</th></tr></thead><tbody>
<tr><td>Other tribes</td><td>Peoples near the player's start in a game mode that begins before space travel. They show on the planet map once met, and can trade, ally and share ages.</td><td><a href="#ages-atlas-and-official-addons">Ages</a></td></tr>
<tr><td>Cheaper technologies</td><td>The effect <code>tech_hint</code>: someone shows the player a technology, and it costs less to research.</td><td><a href="#ages-atlas-and-official-addons">Ages</a></td></tr>
<tr><td>Choices that need a technology</td><td><code>requires</code> in an event's choice. It can't be chosen until the technology is known.</td><td><a href="#registry-species-events-lore">Events</a></td></tr>
<tr><td>Servers begin in a mod's ages</td><td>A dedicated server with such a mod starts in its first age without any setting.</td><td><a href="#server-amp">Settings</a></td></tr>
</tbody></table>
<h3>Added in snapshot7</h3>
<table><thead><tr><th>Feature</th><th>What works</th><th>Reference</th></tr></thead><tbody>
<tr><td>Mods in Versus</td><td>Everything a mod adds or changes works for every player, each in a civilization of their own. The host checks and saves it.</td><td><a href="#versus-mods">Mods in Versus</a></td></tr>
<tr><td>Mods in co-op</td><td>Every player can research, build, launch, trade and choose with mod content, not only the host. This includes dedicated servers.</td><td><a href="#multiplayer">Multiplayer</a></td></tr>
<tr><td>Ages before space in multiplayer</td><td>Co-op players lead one people together, and Versus players each lead their own. Servers can start this way too.</td><td><a href="#ages-atlas-and-official-addons">Ages</a></td></tr>
<tr><td>Consoles and Apple devices online</td><td>Fixed: in snapshot6 they couldn't join games on other devices or servers.</td><td></td></tr>
</tbody></table>
<h3>Added in snapshot6</h3>
<table><thead><tr><th>Feature</th><th>What works</th><th>Reference</th></tr></thead><tbody>
<tr><td>Native peoples (Experimental)</td><td>Peoples who can't travel in space yet live on some worlds of new galaxies. Mods can add their own and react to them.</td><td><a href="#native-peoples-and-planet-map">Native peoples</a></td></tr>
<tr><td>Planet map</td><td>A flat map of a world with buildings exactly where the player puts them, seen from space too. Only mods open it.</td><td><a href="#native-peoples-and-planet-map">Planet map</a></td></tr>
<tr><td>Ages before space</td><td>A game can begin on one planet, long before the first rocket. In snapshot6 this is for one player. <code>startsAt</code> says from which age your mod is open.</td><td><a href="#ages-atlas-and-official-addons">Ages</a></td></tr>
<tr><td>Technology tree looks</td><td>Timeline, rings, tree or your own layout, with backgrounds, shapes and lines.</td><td><a href="#ages-atlas-and-official-addons">Atlases</a></td></tr>
</tbody></table>
<h3>Added in snapshot5</h3>
<table><thead><tr><th>Feature</th><th>What works</th><th>Reference</th></tr></thead><tbody>
<tr><td>A research galaxy</td><td>One small file gives your technologies a dwarf galaxy of their own in the Technology Atlas, beside the main one.</td><td><a href="#registry-techs">Technologies</a></td></tr>
<tr><td>Homeworlds</td><td>Your species can start on a rocky, ocean, ice or other world, and not only on a bio world.</td><td><a href="#registry-species-events-lore">Species</a></td></tr>
<tr><td>Resources for later</td><td>A resource can stay hidden, off the market and without daily income until a technology is researched.</td><td><a href="#registry-resources">Resources</a></td></tr>
<tr><td>Icons made of shapes</td><td>Icons that the game draws itself, so they stay sharp at every zoom. The game's own technologies all have one now, and your mod can replace them.</td><td><a href="#visuals">Icons</a></td></tr>
<tr><td>Full-bubble icons</td><td>Technology icons fill their whole bubble in the atlas, gray until researched. This includes the PNG icons of existing mods.</td><td><a href="#registry-techs">Technologies</a></td></tr>
</tbody></table>
<h3>Added in snapshot4</h3>
<table><thead><tr><th>Feature</th><th>What works</th><th>Reference</th></tr></thead><tbody>
<tr><td>Scripts on every platform</td><td>A small language of the game's own, <code>scripts/*.solar</code>. The same script runs on phones, PC, servers, Apple devices, Xbox, Vita and Wii, with the same results.</td><td><a href="#scripts">Scripts</a></td></tr>
<tr><td>Data generation</td><td>Java that runs while your mod is built and writes its JSON, scripts, pictures and sounds, so the result works everywhere.</td><td><a href="#data-generation">Data generation</a></td></tr>
<tr><td>World generation</td><td>Rules for stars, planets, resources and landmarks, from JSON or Java.</td><td><a href="#registry-worldgen">World generation</a></td></tr>
<tr><td>Civilizations and roles</td><td>Rivals of your own that are there from the start or arrive later, with a role that decides how they behave.</td><td><a href="#registry-civilizations">Civilizations</a></td></tr>
<tr><td>Quests</td><td>Stages, goals, choices and rewards. Quests can lead to one another and follow the player's progress.</td><td><a href="#registry-quests">Quests</a></td></tr>
<tr><td>How rivals decide</td><td>Six more calculations to replace: where rivals settle, how they grow and progress, and when they build, attack or make offers.</td><td><a href="#simulation-systems">Replaceable systems</a></td></tr>
<tr><td>Capabilities</td><td>Say what your mod can't do without. A platform that lacks it refuses the mod and says why.</td><td><a href="#scripts">What each platform can do</a></td></tr>
<tr><td>Example mods</td><td>Nine complete mods to copy from.</td><td><a href="#example-mods">Example mods</a></td></tr>
<tr><td>Stricter sandbox</td><td>More ways around the sandbox are closed. Published mods aren't affected.</td><td><a href="#sandbox">Sandbox</a></td></tr>
<tr><td>Checked uploads</td><td>The mod site runs the sandbox on every upload and reads the details from your file.</td><td><a href="#mods-api">Mod site</a></td></tr>
</tbody></table>
<h3>Added in snapshot3</h3>
<table><thead><tr><th>Feature</th><th>What works</th><th>Reference</th></tr></thead><tbody>
<tr><td>Game modes</td><td>Scenarios and rulesets from data alone: how the galaxy is made, how it starts, its rules, and how it is won or lost.</td><td><a href="#registry-gamemodes">Game modes</a></td></tr>
<tr><td>Simulation events</td><td>All 27 are sent: days passing, research, construction, trades, launches, arrivals, colonies, treaties, war, peace, rivals' demands, raids, hazards, goals and victory.</td><td><a href="#events">Events</a></td></tr>
<tr><td>Stopping things</td><td>Eleven of them can be cancelled before anything is spent: research, construction, trades, launches, clashes, treaties, declarations of war, offers of peace, rivals' demands, pirate raids and hazards. Give a reason and the player sees it.</td><td><a href="#simulation-systems">Stopping things</a></td></tr>
<tr><td>The open galaxy</td><td><code>ctx.simulation()</code> gives handles that read and change the galaxy, its systems, the empire, its colonies and buildings, craft, economy, cargo ships, research and rivals. The handles from <code>ClientHandle</code> and <code>ServerHandle</code> work too.</td><td><a href="#simulation">Handles</a></td></tr>
<tr><td>Time and chance</td><td>Plan work by galaxy day, and draw random numbers that come out the same from the same save.</td><td><a href="#simulation-systems">Planning</a></td></tr>
<tr><td>Forces</td><td>Add pulls, pushes and drag to star systems. Craft and their predicted paths follow them.</td><td><a href="#simulation-systems">Forces</a></td></tr>
<tr><td>Upgrading saved data</td><td>Give your data a version and the steps between versions, and the game upgrades it when a galaxy is opened.</td><td><a href="#simulation-systems">Saved data</a></td></tr>
<tr><td>Replays</td><td>The dedicated server records a galaxy and plays it again to check that it comes out the same.</td><td><a href="#simulation-systems">Replays</a></td></tr>
<tr><td>Replacing calculations</td><td>Sixteen of them, from research, upkeep and combat to orbits, colony growth, prices, attitudes and winning. The galaxy's owner or the server's operator allows each one first.</td><td><a href="#simulation-systems">Replaceable systems</a></td></tr>
<tr><td>Rivals' demands</td><td>Rivals now ask the player for free passage, supplies or room for settlers. Mods can stop a demand, see how it was answered, and propose how often they come, how long there is to answer, and what refusing or stalling costs.</td><td><a href="#registry-overrides">Overrides</a></td></tr>
<tr><td>Co-op rules</td><td>The host checks every player's actions with its mods, so your rules also hold for console and Apple players, who can't run Java. That now includes buildings, trades and treaties.</td><td><a href="#multiplayer">Multiplayer</a></td></tr>
<tr><td>Versus rules</td><td>The host's mods can refuse research, launches, construction, trades, treaties, wars and peace of every player. The player's last step is undone and they see the reason. From snapshot7, mods work in full in Versus.</td><td><a href="#multiplayer">Multiplayer</a></td></tr>
<tr><td>Packets, players and server events</td><td>They now work the same in single player, in a game one of the players hosts, and on a dedicated server.</td><td><a href="#server-api">Server API</a></td></tr>
<tr><td>Mods that need other mods</td><td>Each starts after those it needs. If one is missing or the wrong version, the mod stays off and the Mods list says why.</td><td><a href="#multiplayer">Multiplayer</a></td></tr>
<tr><td>Safer downloads</td><td>Players get only the mods they agreed to, checked by size and SHA-256, a few pieces at a time. Exact copies they already have are used instead.</td><td><a href="#multiplayer">Multiplayer</a></td></tr>
<tr><td>Kicks and bans</td><td>Servers and hosting players can use <code>/kick</code>, <code>/ban</code>, <code>/unban</code> and <code>/bans</code>. Bans outlast a restart.</td><td><a href="#server-api">Server API</a></td></tr>
<tr><td>Limits for server owners</td><td>Block mods, take permissions away from them, choose who may use their commands, and limit their packets, tasks and time.</td><td><a href="#server-amp">Settings</a></td></tr>
</tbody></table>
<h3>Added in snapshot2</h3>
<table><thead><tr><th>Feature</th><th>What works</th><th>Reference</th></tr></thead><tbody>
<tr><td>More vanilla overrides</td><td>Spacecraft, payloads, world operations, ships and weapons, technologies, starting stock, species traits, diplomacy, rivals and pirates.</td><td><a href="#registry-overrides">Overrides</a></td></tr>
<tr><td>Custom buildings</td><td>Add colony buildings with JSON. Players build them from the Empire panel.</td><td><a href="#registry-overrides">Buildings</a></td></tr>
<tr><td>Client interfaces</td><td>Widgets, panels, planet buttons, map overlays, whole screens, menu items, dialogs, themes, translations and input actions. Needs Java, so Android and desktop only.</td><td><a href="#client-ui-audio">Client UI</a></td></tr>
<tr><td>Art and sound</td><td>Ship art, 3D models, icons, sound effects and music from JSON and asset files. Fonts and particle effects from Java.</td><td><a href="#visuals">Ship art, icons and sound</a></td></tr>
<tr><td>Versus</td><td>Every player uses the overrides the host approved.</td><td><a href="#registry-overrides">Overrides</a></td></tr>
<tr><td>SDK 0.1.2</td><td>The packaging check rejects broken or missing asset files, and <code>buildMod</code> now rebuilds after a Java-only change.</td><td><a href="#quickstart">Quick start</a></td></tr>
</tbody></table>
<h3>Added in snapshot1</h3>
<table><thead><tr><th>Feature</th><th>What works</th><th>Reference</th></tr></thead><tbody>
<tr><td>Species</td><td>Pick a mod species when creating a galaxy. Its habitability and modifiers apply in play.</td><td><a href="#registry-species-events-lore">Species</a></td></tr>
<tr><td>Resources</td><td>Daily colony income, HUD display, and buying and selling at the home spaceport.</td><td><a href="#registry-resources">Resources</a></td></tr>
<tr><td>Research</td><td>Mod technologies appear in the Research panel and on the technology atlas, with prerequisites, PNG icons, modifiers and craft unlocks.</td><td><a href="#registry-techs">Technologies</a></td></tr>
<tr><td>Spacecraft</td><td>Build, launch, orbit, travel, upkeep, production and war-front combat.</td><td><a href="#registry-craft">Craft</a></td></tr>
<tr><td>Exploration events</td><td>Exploring a new system can offer a choice with resource and technology rewards.</td><td><a href="#registry-species-events-lore">Events</a></td></tr>
<tr><td>Vanilla overrides</td><td>Propose changes to costs, buildings, output, trade and vanilla species. The save owner or server operator approves each one.</td><td><a href="#registry-overrides">Overrides</a></td></tr>
<tr><td>Safer registries</td><td>A mod can only register IDs in its own namespace. Duplicate and <code>solarsim:</code> IDs are rejected.</td><td><a href="/extension-contracts.html">Extension contracts</a></td></tr>
</tbody></table>
<p>All of this content is stored with the save. If you disable a mod, its craft and state are kept but stay inactive until you enable it again.</p>
<h3>Current limits</h3>
<ul>
  <li><strong>Mod content in multiplayer:</strong> in snapshot6, only a co-op host can research, build, trade or choose events for mod content. From snapshot7, every co-op player can, also on dedicated servers. So can every Versus player, each for their own civilization.</li>
  <li>Events, handles and replaced calculations need Java, so they work on Android, desktop and dedicated servers. Consoles and Apple devices run a mod's data only, which includes game modes and the settings for rivals' demands.</li>
  <li>In Versus in snapshot6, mods can refuse what a player starts, and the host's mods can read each player's empire, but they can't change the simulation. From snapshot7 they can do <a href="#versus-mods">everything they can in single player</a>.</li>
  <li>Physics means the speed of the orbits, and forces on craft in free flight. Gravity between bodies can't be replaced. The game has no formal alliances; mods can change treaties and who takes sides in a war.</li>
  <li>In co-op, a replaced launch fuel or peace talks calculation doesn't reach console and Apple players' own devices: those use the game's answer. In Versus this is so for every calculation a mod replaces in Java, because each player's device works out their own economy. Calculations replaced by scripts work on every device.</li>
  <li>Snapshot3 and snapshot2 players can't join each other's games (protocol 81 and 80). Snapshot2 galaxies open in snapshot3.</li>
  <li><strong>3D models</strong> are drawn as shaded pictures from 24 angles, without bones. The two maps can be extended but not replaced.</li>
  <li><strong>Devices:</strong> the mod features of snapshot4 to snapshot8 are tested on PC, with separate players. They have not been tried on real phones, consoles, Apple devices or VR headsets.</li>
</ul>
<p>See the <a href="/roadmap.html">roadmap</a> for what is finished and what comes next.</p>`,
  },
  {
    id: "quickstart",
    group: "Getting Started",
    title: "Quick Start & Project Setup",
    summary: "Everything you need to create, build, sandbox-verify, DEX-compile, and run your first SolarSim Civ mod across JVM, Android and native console targets.",
    body: `
<p>The <strong>SolarSim Modding SDK</strong> packages a hybrid <code>.ssmod</code>: declarative JSON (and assets) for every advertised platform, plus optional Java 17 bytecode (JVM <code>.class</code> + Android <code>classes.dex</code>) for Android, Desktop, and Dedicated Server — with <strong>zero Android SDK required</strong>.</p>
<div class="callout"><strong>Public game release:</strong> SolarSim Civ <code>0.9.0c2</code> (<code>Net.PROTO = 87</code>) is the default download.</div>
<div class="callout"><strong>SDK latest:</strong> SDK <code>0.3.0-0.9.0</code> is the current CDN SDK and targets Civ <code>0.9.0</code> (<code>Net.PROTO = 87</code>), the default download. See <a href="#snapshot">what's new</a>.</div>
<p>For Windows, Linux, macOS, Apple devices and console targets, see <a href="#multiplatform">Multiplatform support</a> before choosing your manifest and runtime. Native ports use declarative content rather than executable Java mods.</p><h3>Requirements</h3>
<ul>
  <li><strong>JDK 17+</strong> (JDK 21 recommended for the IntelliJ plugin; compiled mod bytecode always targets Java 17).</li>
  <li><strong>Gradle 8/9</strong> (included via <code>./gradlew</code> wrapper).</li>
  <li><strong>Optional:</strong> IntelliJ IDEA 2024.2+ or Android Studio (<code>sinceBuild = "242"</code>) for the visual SDK plugin.</li>
  <li><strong>No Android SDK needed:</strong> <code>solarsim-gradle-plugin</code> bundles <code>com.android.tools:r8:8.7.18</code> and runs D8 in-process.</li>
</ul>
<h3>Option 1: IntelliJ IDEA / Android Studio Plugin</h3>
<ol>
  <li>Download <code>solarsim-intellij-plugin-0.3.0-0.9.0.zip</code> from <a href="https://docs.solarsim.fun/downloads">SDK Downloads</a> and install it via <strong>Settings &rarr; Plugins &rarr; Gear &rarr; Install Plugin from Disk</strong>.</li>
  <li>Open <strong>File &rarr; New &rarr; Project &rarr; SolarSim Mod</strong>.</li>
  <li>Pick <strong>game version</strong> (<code>0.9.0</code>, or an earlier version), <strong>target side</strong> (universal / client / dedicated server), and a <strong>platform preset</strong> (all 8, JVM+Android, consoles &amp; Apple, or custom checkboxes). The wizard always writes a hybrid JSON pack under <code>data/</code>; Java is optional and skipped on TeaVM consoles.</li>
  <li>Run <code>buildMod</code> or use the <strong>SolarSim Mods</strong> tool window to launch a Dev Server, launch Desktop, or push to Android via ADB.</li>
</ol>
<h3>Option 2: Gradle Project Setup</h3>
<pre><code>// settings.gradle.kts
pluginManagement {
    repositories {
        mavenLocal()
        maven("https://solarsim.fun/cdn/maven/")
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositories {
        mavenLocal()
        maven("https://solarsim.fun/cdn/maven/")
        mavenCentral()
    }
}
rootProject.name = "my_mod"</code></pre>
<pre><code>// build.gradle.kts
plugins {
    id("net.notaglitch.solarsim.mod") version "0.3.0-0.9.0"
}

group = "com.example.mymod"
version = "1.0.0"

solarsim {
    modId.set("my_mod")
    modName.set("My SolarSim Mod")
    modVersion.set("1.0.0")
    minGameVersion.set("0.9.0") // the oldest game version you have tried
    side.set("universal") // universal | server | client
    platforms.set(listOf("android", "desktop", "server", "ios", "tvos", "xbox", "vita", "wii"))
    entrypoint.set("com.example.mymod.MyMod") // JVM/Android only; consoles run data/*.json
    allowedPackages.set(listOf("com.example.mymod"))
    alsoBuildJar.set(true) // optional .jar alongside .ssmod
}</code></pre>
<pre><code>./gradlew buildMod       # produces build/libs/my_mod-1.0.0.ssmod
./gradlew buildModJar    # produces build/libs/my_mod-1.0.0.jar
./gradlew runDevServer   # builds &amp; runs local Dedicated Server with --mod-dev-dir
./gradlew runDevDesktop  # builds &amp; launches Desktop with --mod-dev-dir
./gradlew deployDevAndroid # pushes .ssmod to Android /sdcard/Android/data/.../mod-dev/</code></pre>
<h3>GitHub Actions CI &amp; Automated Releases</h3>
<p>The SDK repository builds cleanly on <code>ubuntu-latest</code> with Temurin Java 21 + Node 22 and zero Android SDK. Tagging <code>v*</code> publishes <code>solarsim-api</code>, <code>solarsim-sandbox</code>, and <code>solarsim-gradle-plugin</code> to GitHub Packages and attaches JARs and the IntelliJ plugin ZIP to a GitHub Release.</p>`,
  },
  {
    id: "example-mods",
    group: "Getting Started",
    title: "Example Mods",
    summary: "Eleven complete mods to read, build and copy: assets, menus, a ship, rivals, networking, a game mode, ages, a family and its towns, plain content, a display and a server tool.",
    body: `
<div class="callout"><strong>Made for <code>0.8.8c8.7-snapshot4</code>.</strong> They use scripts and data generation, which snapshot3 doesn't have. <code>example-family</code>, <code>example-ages</code> and <code>example-universal-content</code> now need game version <code>0.9.0</code>.</div>
<p>Each example is a complete mod. The game's own tests start, play and stop every one of them, so they show what really works.</p>
<table>
  <thead><tr><th>Folder</th><th>Shows</th><th>Runs on</th></tr></thead>
  <tbody>
    <tr><td><a href="https://github.com/SolarSimCiv/SolarSim-sdk/tree/main/examples/example-assets">example-assets</a></td><td>A ship model, sprite sheet, icon and sound, drawn with formulas when the mod is built</td><td>Everything</td></tr>
    <tr><td><a href="https://github.com/SolarSimCiv/SolarSim-sdk/tree/main/examples/example-menus">example-menus</a></td><td>Menu buttons, a screen, a display, a key, a dialog, two languages and saved settings</td><td>Android, desktop</td></tr>
    <tr><td><a href="https://github.com/SolarSimCiv/SolarSim-sdk/tree/main/examples/example-ship">example-ship</a></td><td>A technology and the ship it unlocks, made by a data generator, and a script that rewards arrivals</td><td>Everything</td></tr>
    <tr><td><a href="https://github.com/SolarSimCiv/SolarSim-sdk/tree/main/examples/example-rivals">example-rivals</a></td><td>Roles, a civilization that arrives later, a quest, and a script that changes what rivals decide</td><td>Everything</td></tr>
    <tr><td><a href="https://github.com/SolarSimCiv/SolarSim-sdk/tree/main/examples/example-network">example-network</a></td><td>Packets, a command, tasks, and what belongs on the host in multiplayer</td><td>Android, desktop, servers</td></tr>
    <tr><td><a href="https://github.com/SolarSimCiv/SolarSim-sdk/tree/main/examples/example-game-mode">example-game-mode</a></td><td>A game mode with its own galaxy, start, rules, quest, script and end</td><td>Everything</td></tr>
    <tr><td><a href="https://github.com/SolarSimCiv/SolarSim-sdk/tree/main/examples/example-ages">example-ages</a></td><td>A start before space travel: two ages, buildings on the planet map, a choice of rulers, an event, and a technology tree with its own look</td><td>Everything</td></tr>
    <tr><td><a href="https://github.com/SolarSimCiv/SolarSim-sdk/tree/main/examples/example-family">example-family</a></td><td>A people of its own, the family that leads them, a mill with a room inside, and a script that chooses heirs, zones towns and opens them</td><td>Everything</td></tr>
    <tr><td><a href="https://github.com/SolarSimCiv/SolarSim-sdk/tree/main/examples/example-universal-content">example-universal-content</a></td><td>A resource, technology, craft, species and rule as plain JSON, with some Java on top</td><td>Everything; the Java on Android, desktop and servers</td></tr>
    <tr><td><a href="https://github.com/SolarSimCiv/SolarSim-sdk/tree/main/examples/example-client-hud">example-client-hud</a></td><td>The smallest display over the game</td><td>Android, desktop</td></tr>
    <tr><td><a href="https://github.com/SolarSimCiv/SolarSim-sdk/tree/main/examples/example-server-admin">example-server-admin</a></td><td>Commands and messages for a server. Players don't need it</td><td>Servers</td></tr>
  </tbody>
</table>
<h3>Build them</h3>
<pre><code>git clone https://github.com/SolarSimCiv/SolarSim-sdk
cd SolarSim-sdk
./gradlew -p examples buildMod</code></pre>
<p>The mods are then in <code>examples/example-*/build/libs/*.ssmod</code>. Install one from the game's Mods screen.</p>
<h3>Start your own from one</h3>
<ol>
  <li>Copy the folder closest to what you want.</li>
  <li>Add a <code>settings.gradle.kts</code> with the SDK version to use. The <a href="https://github.com/SolarSimCiv/SolarSim-sdk/blob/main/examples/README.md">examples' README</a> has one to copy.</li>
  <li>Change <code>modId</code>, the name and the package. The ids in <code>data/</code> and the scripts begin with your mod's id too.</li>
  <li>Run <code>./gradlew buildMod</code>.</li>
</ol>
<h3>Keys for mods</h3>
<p>If a mod asks for a key the game uses, the game keeps it. In a galaxy, <kbd>I</kbd>, <kbd>K</kbd>, <kbd>N</kbd>, <kbd>Q</kbd>, <kbd>U</kbd>, <kbd>V</kbd>, <kbd>X</kbd>, <kbd>Y</kbd> and <kbd>Z</kbd> are free.</p>`,
  },
  {
    id: "manifest",
    group: "Getting Started",
    title: "Manifest (mod.json) & Platform Targeting",
    summary: "Complete mod.json schema, entrypoints, semver dependencies, platform compatibility, and D8 DEX skipping.",
    body: `
<p>Every <code>.ssmod</code> or <code>.jar</code> mod archive requires a <code>mod.json</code> file at its root. The Gradle plugin generates this automatically from the <code>solarsim { ... }</code> DSL (or you can maintain <code>src/main/resources/mod.json</code> directly).</p>
<table>
  <thead><tr><th>Field</th><th>Type</th><th>Required</th><th>Default</th><th>Description</th></tr></thead>
  <tbody>
    <tr><td><code>id</code></td><td>string</td><td>Yes</td><td>—</td><td>Unique lowercase namespace matching <code>^[a-z][a-z0-9_.-]{1,47}$</code>.</td></tr>
    <tr><td><code>name</code></td><td>string</td><td>Yes</td><td>—</td><td>Human-readable display name.</td></tr>
    <tr><td><code>version</code></td><td>string</td><td>Yes</td><td>—</td><td>Mod version string (semver recommended, e.g. <code>1.0.0</code>).</td></tr>
    <tr><td><code>apiVersion</code></td><td>string</td><td>No</td><td><code>"0.1.0"</code> if omitted from the archive; SDK 0.2.0 fills in <code>"0.2.0"</code></td><td>Target SolarSim SDK API version (<code>ModContext.API_VERSION</code>). From snapshot4, a game that lacks this version refuses the mod and says why.</td></tr>
    <tr><td><code>minGameVersion</code></td><td>string</td><td>No</td><td><code>"0.8.8c8.6"</code> if omitted from the archive; Gradle/wizard default in SDK 0.3.0 is <code>"0.9.0"</code></td><td>Minimum SolarSim Civ version. Hybrid JSON on consoles requires the snapshot1 loader.</td></tr>
    <tr><td><code>side</code></td><td>string</td><td>No</td><td><code>"universal"</code></td><td><code>"universal"</code>, <code>"server"</code>, or <code>"client"</code>.</td></tr>
    <tr><td><code>platforms</code></td><td>string[]</td><td>No</td><td>From <code>side</code></td><td>Explicit non-empty subset of the 8 granular platforms: <code>["android", "desktop", "server", "ios", "tvos", "xbox", "vita", "wii"]</code>.</td></tr>
    <tr><td><code>description</code></td><td>string</td><td>No</td><td><code>""</code></td><td>Short summary shown in Mods Manager &amp; consent dialog.</td></tr>
    <tr><td><code>authors</code></td><td>string[]</td><td>No</td><td><code>[]</code></td><td>Author or studio names.</td></tr>
    <tr><td><code>entrypoint</code></td><td>string</td><td>No</td><td><code>null</code></td><td>Shared <code>SolarSimMod</code> implementation class name.</td></tr>
    <tr><td><code>clientEntrypoint</code></td><td>string</td><td>No</td><td><code>null</code></td><td>Optional client-only override class (takes priority when running on Android/Desktop).</td></tr>
    <tr><td><code>serverEntrypoint</code></td><td>string</td><td>No</td><td><code>null</code></td><td>Optional server-only override class (takes priority on Dedicated Servers).</td></tr>
    <tr><td><code>packages</code></td><td>string[]</td><td>No</td><td><code>[]</code></td><td>Mod-owned Java package prefixes allowed by the bytecode sandbox verifier.</td></tr>
    <tr><td><code>downloadUrl</code></td><td>string (URI)</td><td>No</td><td><code>null</code></td><td>Optional canonical download URL.</td></tr>
    <tr><td><code>capabilities</code></td><td>string[]</td><td>No</td><td><code>[]</code></td><td>What the mod can't do without, such as <code>"screens"</code>. From snapshot4, platforms that lack it refuse the mod and say why. See <a href="#scripts">what each platform can do</a>.</td></tr>
    <tr><td><code>dependencies</code></td><td>object[]</td><td>No</td><td><code>[]</code></td><td>Array of <code>{ "id", "version", "optional" }</code>. Supports semver range checks (e.g. <code>"&gt;=1.0.0 &lt;2.0.0"</code> or <code>"*"</code>).</td></tr>
  </tbody>
</table>
<h3>Side vs. Platforms</h3>
<p>When <code>platforms</code> is omitted, it defaults from <code>side</code>:</p>
<ul>
  <li><code>"universal"</code> &rarr; <code>["android", "desktop", "server"]</code></li>
  <li><code>"client"</code> &rarr; <code>["android", "desktop"]</code></li>
  <li><code>"server"</code> &rarr; <code>["server"]</code></li>
</ul>
<p>From snapshot4, the Gradle plugin lists every platform for a mod without Java, apart from those that lack one of its <code>capabilities</code>. Before that, a mod that left out <code>platforms</code> was refused by consoles and Apple devices, even if it was only JSON.</p>
<p>You can specify any non-empty combination — for example, a Desktop-only HUD mod sets <code>"side": "client", "platforms": ["desktop"]</code>. Doing so:</p>
<ol>
  <li>Automatically <strong>skips D8 <code>classes.dex</code> compilation</strong> in <code>solarsim-gradle-plugin</code>.</li>
  <li>Causes incompatible hosts (e.g. Android or Server) to mark the archive <code>INCOMPATIBLE_PLATFORM</code> and refuse activation or server-push.</li>
  <li>Allows players, servers, <code>solarsim.fun/server-panel</code>, and <code>mods.solarsim.fun</code> to filter via <code>?platform=android|desktop|server</code>.</li>
</ol>
<h3>Complete Example <code>mod.json</code></h3>
<pre><code>{
  "id": "example_content",
  "name": "Antimatter Frontier",
  "version": "1.0.0",
  "apiVersion": "0.1.0",
  "minGameVersion": "0.8.8c8.7-snapshot2",
  "side": "universal",
  "platforms": ["android", "desktop", "server", "ios", "tvos", "xbox", "vita", "wii"],
  "description": "Adds Antimatter resource, tech, cruiser craft, Crystalline species, and network ping.",
  "authors": ["SolarSim Team"],
  "entrypoint": "com.example.content.AntimatterMod",
  "packages": ["com.example.content"],
  "dependencies": [
    { "id": "other_lib", "version": "&gt;=1.0.0 &lt;2.0.0", "optional": true }
  ]
}</code></pre>`,
  },
  {
    id: "gradle-signing",
    group: "Getting Started",
    title: "Gradle Plugin DSL, Packaging & Signing",
    summary: "Complete reference for solarsim { }, signing { }, dev { }, all 9 Gradle tasks, .ssmod layout, and Ed25519 signing.",
    body: `
<h3><code>solarsim { ... }</code> Extension Properties</h3>
<table>
  <thead><tr><th>Property</th><th>Type</th><th>Default</th><th>Description</th></tr></thead>
  <tbody>
    <tr><td><code>modId</code></td><td><code>Property&lt;String&gt;</code></td><td>sanitized project name</td><td>Lowercase mod ID.</td></tr>
    <tr><td><code>modName</code></td><td><code>Property&lt;String&gt;</code></td><td><code>project.name</code></td><td>Display name.</td></tr>
    <tr><td><code>modVersion</code></td><td><code>Property&lt;String&gt;</code></td><td><code>project.version</code> or <code>"0.1.0"</code></td><td>Archive version string.</td></tr>
    <tr><td><code>sdkVersion</code></td><td><code>Property&lt;String&gt;</code></td><td><code>"0.3.0-0.9.0"</code></td><td>SDK artifact version used for the <code>compileOnly</code> dependency.</td></tr>
    <tr><td><code>apiVersion</code></td><td><code>Property&lt;String&gt;</code></td><td><code>"0.2.0"</code></td><td>Target runtime API compatibility version declared in the mod manifest; independent of the SDK artifact version.</td></tr>
    <tr><td><code>minGameVersion</code></td><td><code>Property&lt;String&gt;</code></td><td><code>"0.9.0"</code></td><td>Minimum compatible SolarSim Civ version for new Gradle projects in this SDK.</td></tr>
    <tr><td><code>side</code></td><td><code>Property&lt;String&gt;</code></td><td><code>"universal"</code></td><td><code>"universal"</code>, <code>"server"</code>, or <code>"client"</code>.</td></tr>
    <tr><td><code>platforms</code></td><td><code>ListProperty&lt;String&gt;</code></td><td>from <code>side</code>; from snapshot4, every platform if the mod has no Java</td><td>Any non-empty subset of <code>android</code>, <code>desktop</code>, <code>server</code>, <code>ios</code>, <code>tvos</code>, <code>xbox</code>, <code>vita</code>, <code>wii</code>.</td></tr>
    <tr><td><code>description</code></td><td><code>Property&lt;String&gt;</code></td><td><code>""</code></td><td>Description written into <code>mod.json</code>.</td></tr>
    <tr><td><code>authors</code></td><td><code>ListProperty&lt;String&gt;</code></td><td><code>[]</code></td><td>Author list.</td></tr>
    <tr><td><code>entrypoint</code></td><td><code>Property&lt;String&gt;</code></td><td>unset</td><td>Common entrypoint class.</td></tr>
    <tr><td><code>clientEntrypoint</code></td><td><code>Property&lt;String&gt;</code></td><td>unset</td><td>Client-only entrypoint override.</td></tr>
    <tr><td><code>serverEntrypoint</code></td><td><code>Property&lt;String&gt;</code></td><td>unset</td><td>Server-only entrypoint override.</td></tr>
    <tr><td><code>allowedPackages</code></td><td><code>ListProperty&lt;String&gt;</code></td><td><code>[]</code></td><td>Allowed internal package prefixes for bytecode verifier.</td></tr>
    <tr><td><code>downloadUrl</code></td><td><code>Property&lt;String&gt;</code></td><td>unset</td><td>Optional download URL written to <code>mod.json</code>.</td></tr>
    <tr><td><code>capabilities</code> <em>(snapshot4)</em></td><td><code>ListProperty&lt;String&gt;</code></td><td><code>[]</code></td><td>What the mod <a href="#scripts">can't do without</a>.</td></tr>
    <tr><td><code>dataGenerator</code> <em>(snapshot4)</em></td><td><code>Property&lt;String&gt;</code></td><td>unset</td><td>Classes that <a href="#data-generation">write the mod's files</a> at build time.</td></tr>
    <tr><td><code>archiveFormat</code></td><td><code>Property&lt;String&gt;</code></td><td><code>"ssmod"</code></td><td>Primary output format wired to <code>build</code> (<code>"ssmod"</code> or <code>"jar"</code>).</td></tr>
    <tr><td><code>alsoBuildJar</code></td><td><code>Property&lt;Boolean&gt;</code></td><td><code>false</code></td><td>Emit <code>.jar</code> alongside <code>.ssmod</code> when running <code>buildMod</code>.</td></tr>
    <tr><td><code>dexEnabled</code></td><td><code>Property&lt;Boolean&gt;</code></td><td><code>true</code></td><td>Enable in-process D8 compilation (automatically skipped when <code>android</code> is not targeted).</td></tr>
    <tr><td><code>minAndroidApi</code></td><td><code>Property&lt;Int&gt;</code></td><td><code>21</code></td><td>D8 <code>minApiLevel</code> (Android 5.0–16).</td></tr>
    <tr><td><code>addApiDependency</code></td><td><code>Property&lt;Boolean&gt;</code></td><td><code>true</code></td><td>Auto-add <code>compileOnly("net.notaglitch.solarsim:solarsim-api:...")</code>.</td></tr>
  </tbody>
</table>
<h3>Other mods yours builds on (snapshot4)</h3>
<pre><code>solarsim {
    requires("some_library", "&gt;=1.2.0 &lt;2.0.0") // yours stays off without it, and starts after it
    optional("other_mod")                        // starts first if it is there
}</code></pre>
<p>These are written to <code>dependencies</code> in <code>mod.json</code>. A range or id that can't be right stops the build.</p>
<h3>Java mods on Android</h3>
<div class="callout"><strong>Build Java mods for Android again with the snapshot4 plugin.</strong> With earlier plugins, a mod that left out a method such as <code>onEnable</code> could be switched off as soon as it started on Android. Snapshot4 of the game also lets those older files run.</div>
<h3><code>signing { ... }</code> &amp; <code>dev { ... }</code> Blocks</h3>
<pre><code>solarsim {
    signing {
        keyFile.set("solarsim-author.key")   // keep SECRET — never commit!
        signerLabel.set("Your Studio Name")
    }
    dev {
        serverJar.set("path/to/SolarSimServer.jar")
        serverDataDir.set("build/solarsim-dev-server") // default
        desktopCommand.set("path/to/SolarSimCiv.exe")  // or desktop .jar
        adbPath.set("adb")                             // default
        androidPackage.set("net.notaglitch.SolarSim")  // default
    }
}</code></pre>
<h3>All 9 Gradle Tasks (<code>solarsim</code> group)</h3>
<table>
  <thead><tr><th>Task</th><th>What It Does</th></tr></thead>
  <tbody>
    <tr><td><code>generateModJson</code></td><td>Generates <code>build/solarsim/generated/mod.json</code> from the DSL.</td></tr>
    <tr><td><code>verifyModSandbox</code></td><td>Statically checks all compiled JVM <code>.class</code> files against <code>SandboxPolicy</code>.</td></tr>
    <tr><td><code>compileModDex</code></td><td>Runs bundled D8 in-process (when <code>dexEnabled</code> &amp; targeting <code>android</code>) and verifies <code>classes.dex</code>.</td></tr>
    <tr><td><code>buildMod</code></td><td>Packages verified universal <code>.ssmod</code> archive with SHA-256 manifest &amp; optional Ed25519 signature.</td></tr>
    <tr><td><code>buildModJar</code></td><td>Packages verified <code>.jar</code> archive.</td></tr>
    <tr><td><code>generateSigningKey</code></td><td>Creates RFC 8032 Ed25519 keypair (<code>solarsim-author.key</code> + <code>.pub</code>) and prints fingerprint.</td></tr>
    <tr><td><code>runDevServer</code></td><td>Builds mod and runs Dedicated Server with <code>--mod-dev-dir</code>.</td></tr>
    <tr><td><code>runDevDesktop</code></td><td>Builds mod and launches Desktop game with <code>--mod-dev-dir</code>.</td></tr>
    <tr><td><code>deployDevAndroid</code></td><td>Builds mod and pushes <code>.ssmod</code> to <code>/sdcard/Android/data/&lt;pkg&gt;/files/mod-dev/</code> via ADB.</td></tr>
  </tbody>
</table>
<h3>Universal <code>.ssmod</code> Archive Structure</h3>
<ul>
  <li><code>mod.json</code> — manifest metadata &amp; platform compatibility.</li>
  <li><code>*.class</code> — Java 17 JVM bytecode (Desktop &amp; Dedicated Server).</li>
  <li><code>classes.dex</code> — Android DEX bytecode (included when targeting <code>android</code>).</li>
  <li><code>data/{resources,techs,craft,species,events,lore}/*.json</code> — declarative game content.</li>
  <li><code>assets/**</code> — images, OGG audio, and text assets accessed via <code>ctx.assets()</code>.</li>
  <li><code>META-INF/SOLARSIM.MF</code> — canonical SHA-256 digest of every entry.</li>
  <li><code>META-INF/SOLARSIM.SIG</code> — pure-Java RFC 8032 Ed25519 author signature (works on Android API 21–36 &amp; JVM 17–25).</li>
</ul>`,
  },
  {
    id: "intellij-plugin",
    group: "Getting Started",
    title: "IntelliJ IDEA & Android Studio Plugin",
    summary: "IDE features: New Project Wizard, live sandbox inspection & quick-fixes, JSON schemas, run configs, and visual content designers.",
    body: `
<p>The official plugin (<code>net.notaglitch.solarsim.plugin</code>, <code>sinceBuild = "242"</code>) works in both <strong>IntelliJ IDEA 2024.2+</strong> and <strong>Android Studio</strong>.</p>
<ul>
  <li><strong>New Project Wizard:</strong> <em>File &rarr; New &rarr; Project &rarr; SolarSim Mod</em> chooses game version (<code>0.8.8c8.7-snapshot2</code> or <code>0.8.8c8.7-snapshot1</code>), side (universal / client / server), and all eight platforms, then always scaffolds a hybrid JSON pack plus an optional Java entrypoint for JVM/Android hosts.</li>
  <li><strong>Live Sandbox Violation Inspector:</strong> Highlights disallowed imports/calls (e.g. <code>java.io.File</code>, <code>Runtime.exec</code>, <code>Thread</code>, <code>native</code>) right in the Java editor using the exact same <code>SandboxPolicy</code> rules as the game loader, with Quick-Fixes (remove <code>native</code> modifier, show SDK replacement hint).</li>
  <li><strong>Bundled JSON Schemas:</strong> Validation &amp; autocomplete for <code>mod.json</code> and for techs, craft, species, resources, events and rules in <code>data/</code>. The snapshot4 plugin covers every folder in <code>data/</code>, adding game modes, world generation, civilizations, roles, quests, buildings, lore, visuals and overrides.</li>
  <li><strong>Navigation, Completions &amp; Live Templates:</strong> Ctrl-click entrypoint references in <code>mod.json</code>, gutter icons on <code>SolarSimMod</code> classes, <code>ModId</code> autocomplete for vanilla/mod IDs, and live templates for events/commands/registries.</li>
  <li><strong>Run Configurations &amp; Tool Window:</strong> One-click <em>SolarSim Server</em>, <em>SolarSim Desktop</em>, and <em>SolarSim Android (ADB)</em> run configurations, plus the <strong>SolarSim Mods</strong> tool window and Settings page.</li>
  <li><strong>Visual Content Designers:</strong> Split visual + JSON editor for <code>data/*.json</code> featuring an interactive <strong>Tech Tree Graph Canvas</strong> and forms for Craft, Species, Resources, and Random Events.</li>
</ul>`,
  },
  {
    id: "core-api",
    group: "Core Java 17 API",
    title: "Lifecycle, ModContext, ModId & ModJson",
    summary: "Complete reference for SolarSimMod, ModContext, ModPlatform, ModSide, ModId, ModLogger, and ModJson.",
    body: `
<h3><code>SolarSimMod</code> Lifecycle</h3>
<pre><code>public interface SolarSimMod {
    void onLoad(ModContext ctx);        // Required: register events, commands, channels, registries
    default void onEnable() {}          // Called after onLoad succeeds
    default void onDisable() {}         // Called before world unload or /mods reload
    default void onUnload() {}          // Final cleanup before ClassLoader closes
}</code></pre>
<h3><code>ModContext</code> Constants &amp; Methods</h3>
<table>
  <thead><tr><th>Member</th><th>Value / Return</th><th>Description</th></tr></thead>
  <tbody>
    <tr><td><code>API_VERSION</code></td><td><code>"0.1.0"</code></td><td>Current SDK API version string.</td></tr>
    <tr><td><code>MIN_GAME_VERSION</code></td><td><code>"0.8.8c8.6"</code></td><td>First moddable game version.</td></tr>
    <tr><td><code>MIN_PROTOCOL_VERSION</code></td><td><code>78</code></td><td>Minimum multiplayer <code>Net.PROTO</code>.</td></tr>
    <tr><td><code>manifest()</code></td><td><code>ModManifest</code></td><td>Parsed <code>mod.json</code> metadata.</td></tr>
    <tr><td><code>platform()</code></td><td><code>ModPlatform</code></td><td><code>ANDROID</code>, <code>DESKTOP</code>, or <code>SERVER</code>.</td></tr>
    <tr><td><code>side()</code></td><td><code>ModSide</code></td><td><code>CLIENT</code>, <code>SERVER</code>, or <code>UNIVERSAL</code>.</td></tr>
    <tr><td><code>logger()</code></td><td><code>ModLogger</code></td><td>Mod-scoped logger (<code>debug</code>, <code>info</code>, <code>warn</code>, <code>error</code>).</td></tr>
    <tr><td><code>events()</code></td><td><code>EventBus</code></td><td>Subscribe to Server, Simulation, and Client events.</td></tr>
    <tr><td><code>commands()</code></td><td><code>CommandRegistry</code></td><td>Register slash commands.</td></tr>
    <tr><td><code>registries()</code></td><td><code>ContentRegistries</code></td><td>Access all 6 content registries.</td></tr>
    <tr><td><code>storage()</code></td><td><code>ModStorage</code></td><td>Scoped world-slot &amp; global key/value storage.</td></tr>
    <tr><td><code>network()</code></td><td><code>ModNetwork</code></td><td>Namespaced 256 KB packet channels.</td></tr>
    <tr><td><code>scheduler()</code></td><td><code>ModScheduler</code></td><td>Auto-cancelled tick &amp; async tasks.</td></tr>
    <tr><td><code>assets()</code></td><td><code>ModAssets</code></td><td>Read packaged <code>assets/*</code> files safely.</td></tr>
    <tr><td><code>server()</code></td><td><code>Optional&lt;ServerHandle&gt;</code></td><td>Present on Dedicated Servers and hosting peers.</td></tr>
    <tr><td><code>client()</code></td><td><code>Optional&lt;ClientHandle&gt;</code></td><td>Present on Android and Desktop clients from snapshot2. Always empty in <code>0.8.8c8.7-snapshot1</code>.</td></tr>
    <tr><td><code>simulation()</code> (snapshot3)</td><td><code>Optional&lt;SimulationHandle&gt;</code></td><td>The open galaxy and the game's replaceable systems. From snapshot3. See <a href="#simulation-systems">Simulation Handles &amp; Replaceable Systems</a>.</td></tr>
  </tbody>
</table>
<h3><code>ModPlatform</code> &amp; <code>ModSide</code> Enums</h3>
<ul>
  <li><code>ModPlatform</code>: <code>ANDROID</code>, <code>DESKTOP</code>, <code>SERVER</code>. Helpers: <code>id()</code>, <code>ModPlatform.parse(raw)</code>, <code>ModPlatform.defaultForSide(side)</code>.</li>
  <li><code>ModSide</code>: <code>UNIVERSAL</code>, <code>SERVER</code>, <code>CLIENT</code>. Helper: <code>ModSide.parse(raw)</code>.</li>
</ul>
<h3><code>ModId</code> Format &amp; Methods</h3>
<p>Canonical <code>namespace:path</code> format (lowercase ASCII <code>a-z0-9_.-</code>; path also allows <code>/</code>, no <code>..</code> or leading/trailing slashes; namespace 2–48 chars, path 1–96 chars).</p>
<ul>
  <li><code>ModId.of("mymod:antimatter")</code> / <code>ModId.of("mymod", "antimatter")</code></li>
  <li><code>ModId.parseWithDefaultNamespace(raw, defaultNs)</code></li>
  <li><code>ModId.isValid(full)</code> / <code>ModId.isValidNamespace(ns)</code></li>
  <li><code>id.namespace()</code>, <code>id.path()</code>, <code>id.toString()</code>, <code>Comparable&lt;ModId&gt;</code></li>
</ul>
<h3><code>ModJson</code> (Zero-Dependency Sandbox-Safe JSON)</h3>
<p>Use <code>ModJson</code> instead of <code>ObjectInputStream</code> or third-party reflection JSON libraries:</p>
<ul>
  <li>Parsing: <code>parse(json)</code>, <code>parseObject(json)</code>, <code>parseArray(json)</code></li>
  <li>Writing: <code>stringify(value)</code>, <code>stringifyPretty(value)</code>, <code>objectOf()</code></li>
  <li>Typed getters: <code>getString(obj, key, def)</code>, <code>getInt(obj, key, def)</code>, <code>getLong(obj, key, def)</code>, <code>getDouble(obj, key, def)</code>, <code>getBoolean(obj, key, def)</code>, <code>getObject(obj, key)</code>, <code>getArray(obj, key)</code>, <code>getStringList(obj, key)</code></li>
</ul>`,
  },
  {
    id: "events",
    group: "Core Java 17 API",
    title: "Event System (All 52 Events)",
    summary: "Complete reference for EventBus, EventPriority, CancellableEvent, and all 9 ServerEvents, 34 SimulationEvents, and 9 ClientEvents.",
    body: `
<h3><code>EventBus</code> &amp; <code>EventPriority</code></h3>
<p>Execution order runs from <code>LOWEST</code> &rarr; <code>LOW</code> &rarr; <code>NORMAL</code> &rarr; <code>HIGH</code> &rarr; <code>HIGHEST</code> &rarr; <code>MONITOR</code> (read-only observation). Every <code>subscribe(...)</code> returns an <code>AutoCloseable</code> handle for unsubscribing; all listeners are automatically removed on mod unload.</p>
<pre><code>ctx.events().subscribe(SimulationEvents.DayElapsedEvent.class, e -&gt; { ... });
ctx.events().subscribe(ServerEvents.ChatMessageEvent.class, EventPriority.HIGH, e -&gt; {
    if (e.message().contains("spoiler")) e.cancel();
});
ctx.events().subscribe(ServerEvents.ChatMessageEvent.class, EventPriority.MONITOR, true, e -&gt; {
    ctx.logger().info("Chat [" + e.channel + "]: " + e.message());
});</code></pre>
<p>Every cancellable event has <code>cancel()</code>, <code>setCancelled(boolean)</code> and <code>isCancelled()</code>. Snapshot3 adds <code>cancel(reason)</code> and <code>cancelReason()</code>.</p>
<h3><code>ServerEvents</code> (9 Events)</h3>
<table>
  <thead><tr><th>Event</th><th>Cancellable</th><th>Fields &amp; Methods</th></tr></thead>
  <tbody>
    <tr><td><code>ServerStartingEvent</code></td><td>No</td><td><code>ServerHandle server</code></td></tr>
    <tr><td><code>ServerStartedEvent</code></td><td>No</td><td><code>ServerHandle server</code></td></tr>
    <tr><td><code>ServerStoppingEvent</code></td><td>No</td><td><code>ServerHandle server</code></td></tr>
    <tr><td><code>PlayerPreJoinEvent</code></td><td>Yes</td><td><code>displayName</code>, <code>accountId</code>, <code>remoteHint</code>, <code>kickReason()</code>, <code>deny(reason)</code></td></tr>
    <tr><td><code>PlayerJoinEvent</code></td><td>No</td><td><code>PlayerHandle player</code>, <code>ServerHandle server</code></td></tr>
    <tr><td><code>PlayerLeaveEvent</code></td><td>No</td><td><code>PlayerHandle player</code>, <code>ServerHandle server</code>, <code>String reason</code></td></tr>
    <tr><td><code>ChatMessageEvent</code></td><td>Yes</td><td><code>PlayerHandle sender</code>, <code>String channel</code>, <code>message()</code>, <code>setMessage(msg)</code></td></tr>
    <tr><td><code>PrivateMessageEvent</code></td><td>Yes</td><td><code>PlayerHandle sender</code>, <code>String targetName</code>, <code>message()</code>, <code>setMessage(msg)</code></td></tr>
    <tr><td><code>CommandExecuteEvent</code></td><td>Yes</td><td><code>PlayerHandle sender</code>, <code>String commandName</code>, <code>String rawInput</code></td></tr>
  </tbody>
</table>
<h3><code>SimulationEvents</code> (34 Events)</h3>
<p>Sent from <code>0.8.8c8.7-snapshot3</code>. A cancellable event comes before the thing happens, the others after. Listeners of equal priority run in order of mod id. See <a href="#simulation-systems">Simulation Handles &amp; Replaceable Systems</a>.</p>
<table>
  <thead><tr><th>Event</th><th>Cancellable</th><th>Fields</th></tr></thead>
  <tbody>
    <tr><td><code>GalaxyCreateEvent</code></td><td>No</td><td><code>GalaxyHandle galaxy</code>, <code>boolean postGeneration</code></td></tr>
    <tr><td><code>GalaxyLoadedEvent</code></td><td>No</td><td><code>GalaxyHandle galaxy</code>, <code>EmpireHandle primaryEmpire</code>, <code>int saveSlot</code></td></tr>
    <tr><td><code>GalaxySavingEvent</code></td><td>No</td><td><code>GalaxyHandle galaxy</code>, <code>EmpireHandle primaryEmpire</code>, <code>int saveSlot</code></td></tr>
    <tr><td><code>SimulationTickEvent</code></td><td>No</td><td><code>GalaxyHandle galaxy</code>, <code>EmpireHandle primaryEmpire</code>, <code>long tickNumber</code>, <code>double deltaDays</code></td></tr>
    <tr><td><code>DayElapsedEvent</code></td><td>No</td><td><code>GalaxyHandle galaxy</code>, <code>EmpireHandle empire</code>, <code>long day</code></td></tr>
    <tr><td><code>ColonyFoundedEvent</code></td><td>No</td><td><code>EmpireHandle empire</code>, <code>ColonyHandle colony</code></td></tr>
    <tr><td><code>ColonyCapturedEvent</code></td><td>No</td><td><code>EmpireHandle newOwner</code>, <code>EmpireHandle previousOwner</code>, <code>ColonyHandle colony</code></td></tr>
    <tr><td><code>ColonyLostEvent</code></td><td>No</td><td><code>EmpireHandle owner</code>, <code>ColonyHandle colony</code>, <code>String reason</code></td></tr>
    <tr><td><code>TechResearchStartEvent</code></td><td>Yes</td><td><code>EmpireHandle empire</code>, <code>ModId techId</code></td></tr>
    <tr><td><code>TechResearchedEvent</code></td><td>No</td><td><code>EmpireHandle empire</code>, <code>ModId techId</code></td></tr>
    <tr><td><code>CraftLaunchedEvent</code></td><td>Yes</td><td><code>EmpireHandle empire</code>, <code>ModId craftKindId</code>, <code>int systemId</code>, <code>int targetBodyId</code></td></tr>
    <tr><td><code>CraftArrivedEvent</code></td><td>No</td><td><code>EmpireHandle empire</code>, <code>CraftHandle craft</code>, <code>BodyHandle body</code></td></tr>
    <tr><td><code>CraftDestroyedEvent</code></td><td>No</td><td><code>EmpireHandle empire</code>, <code>CraftHandle craft</code>, <code>String reason</code></td></tr>
    <tr><td><code>CombatClashEvent</code></td><td>Yes</td><td><code>StarSystemHandle system</code>, <code>attackerName</code>, <code>defenderName</code>, <code>attackerStrength</code>, <code>defenderStrength</code></td></tr>
    <tr><td><code>WarDeclaredEvent</code></td><td>Yes</td><td><code>String aggressor</code>, <code>String target</code></td></tr>
    <tr><td><code>PeaceProposedEvent</code></td><td>Yes</td><td><code>String proposer</code>, <code>String target</code></td></tr>
    <tr><td><code>DiplomacyChangedEvent</code></td><td>No</td><td><code>String empireA</code>, <code>String empireB</code>, <code>String newState</code></td></tr>
    <tr><td><code>RivalDemandEvent</code></td><td>Yes</td><td><code>String civilization</code>, <code>String target</code>, <code>String demand</code> (<code>passage</code>, <code>supply</code> or <code>settlers</code>), <code>int systemId</code>, <code>double amount</code>, <code>double daysToAnswer</code></td></tr>
    <tr><td><code>RivalDemandAnsweredEvent</code></td><td>No</td><td><code>String civilization</code>, <code>String target</code>, <code>String demand</code>, <code>String answer</code> (<code>accepted</code>, <code>settled</code>, <code>embargoed</code> or <code>backed_down</code>)</td></tr>
    <tr><td><code>GoalCompletedEvent</code></td><td>No</td><td><code>EmpireHandle empire</code>, <code>int goalIndex</code>, <code>String goalName</code></td></tr>
    <tr><td><code>AscensionVictoryEvent</code></td><td>No</td><td><code>EmpireHandle empire</code>, <code>long day</code></td></tr>
    <tr><td><code>PirateRaidEvent</code></td><td>Yes</td><td><code>StarSystemHandle system</code>, <code>double severity</code></td></tr>
    <tr><td><code>HazardTriggeredEvent</code></td><td>Yes</td><td><code>StarSystemHandle system</code>, <code>String hazardType</code></td></tr>
    <tr><td><code>ConstructionStartEvent</code></td><td>Yes</td><td><code>EmpireHandle empire</code>, <code>ColonyHandle colony</code>, <code>ModId buildingId</code>, <code>int level</code></td></tr>
    <tr><td><code>TradeEvent</code></td><td>Yes</td><td><code>EmpireHandle empire</code>, <code>String partner</code> (<code>market</code> or a trader), <code>ModId resourceId</code>, <code>boolean buying</code>, <code>double amount</code>, <code>double credits</code></td></tr>
    <tr><td><code>TreatySigningEvent</code></td><td>Yes</td><td><code>EmpireHandle empire</code>, <code>RivalHandle partner</code>, <code>RivalHandle.Treaty treaty</code></td></tr>
    <tr><td><code>QuestChangedEvent</code> <em>(snapshot4)</em></td><td>No</td><td><code>EmpireHandle empire</code>, <code>ModId questId</code>, <code>String stage</code></td></tr>
    <tr><td><code>CivilizationAppearedEvent</code> <em>(snapshot4)</em></td><td>No</td><td><code>EmpireHandle empire</code>, <code>RivalHandle rival</code></td></tr>
    <tr><td><code>NativesMetEvent</code>, <code>NativesChangedEvent</code> <em>(snapshot6)</em></td><td>No</td><td><code>EmpireHandle empire</code>, <code>NativeHandle people</code></td></tr>
    <tr><td><code>AgeBeganEvent</code> <em>(snapshot6)</em></td><td>No</td><td><code>EmpireHandle empire</code>, <code>ModId ageId</code></td></tr>
    <tr><td><code>CityFoundedEvent</code> <em>(from <code>0.9.0</code>)</em></td><td>No</td><td><code>EmpireHandle empire</code>, <code>CityHandle city</code>: a player or a mod founded it, or a settlement before space travel</td></tr>
    <tr><td><code>FamilyChangedEvent</code> <em>(from <code>0.9.0</code>)</em></td><td>No</td><td><code>EmpireHandle empire</code>, <code>FamilyHandle family</code>, <code>Change change</code> (<code>BIRTH</code>, <code>WEDDING</code> or <code>NEW_HEAD</code>), <code>Person person</code></td></tr>
    <tr><td><code>GameModeEndedEvent</code></td><td>No</td><td><code>EmpireHandle empire</code>, <code>ModId gameModeId</code>, <code>boolean won</code></td></tr>
  </tbody>
</table>
<h3><code>ClientEvents</code> (9 Events)</h3>
<table>
  <thead><tr><th>Event</th><th>Cancellable</th><th>Fields &amp; Methods</th></tr></thead>
  <tbody>
    <tr><td><code>ClientStartedEvent</code></td><td>No</td><td><code>ClientHandle client</code></td></tr>
    <tr><td><code>ScreenChangedEvent</code></td><td>No</td><td><code>int previousScreen</code>, <code>int newScreen</code></td></tr>
    <tr><td><code>HudRenderEvent</code></td><td>No</td><td><code>ModCanvas canvas</code>, <code>float width</code>, <code>float height</code>, <code>float density</code></td></tr>
    <tr><td><code>WorldRenderEvent</code></td><td>No</td><td><code>ModCanvas canvas</code>, <code>float width</code>, <code>float height</code>, <code>int currentSystemId</code></td></tr>
    <tr><td><code>GalaxyMapRenderEvent</code></td><td>No</td><td><code>ModCanvas canvas</code>, <code>float width</code>, <code>float height</code>, <code>float panX</code>, <code>float panY</code>, <code>float zoom</code></td></tr>
    <tr><td><code>ScreenOpeningEvent</code> (snapshot2)</td><td>Yes</td><td><code>GameScreen from</code>, <code>GameScreen to</code></td></tr>
    <tr><td><code>InputKeyEvent</code></td><td>Yes</td><td><code>int keyCode</code>, <code>char keyChar</code>, <code>boolean pressed</code></td></tr>
    <tr><td><code>InputPointerEvent</code></td><td>Yes</td><td><code>int action</code> (<code>ACTION_DOWN=0</code>, <code>ACTION_MOVE=1</code>, <code>ACTION_UP=2</code>), <code>float x</code>, <code>float y</code>, <code>int pointerId</code></td></tr>
    <tr><td><code>SoundPlayEvent</code></td><td>Yes</td><td><code>soundId()</code>, <code>setSoundId(id)</code>, <code>volume()</code>, <code>setVolume(0..2)</code></td></tr>
  </tbody>
</table>`,
  },
  {
    id: "simulation-systems",
    group: "Core Java 17 API",
    title: "Simulation Handles & Replaceable Systems",
    summary: "Read and change the open galaxy, stop things before they happen, and replace the game's own calculations.",
    body: `
<div class="callout"><strong>Requires <code>0.8.8c8.7-snapshot3</code>.</strong> In older versions <code>ctx.simulation()</code> doesn't exist, the galaxy and empire handles are empty, and none of the <code>SimulationEvents</code> are sent. Java mods run on Android, desktop and dedicated servers; consoles and Apple devices only run data mods.</div>
<h3>The open galaxy</h3>
<pre><code>SimulationHandle sim = ctx.simulation().orElseThrow();
ctx.events().subscribe(SimulationEvents.DayElapsedEvent.class, e -&gt; {
    if (e.empire.hasTech(ModId.of("solarsim:ion_drives")))
        e.empire.addResource(ModId.of("solarsim:science"), 5);
});</code></pre>
<ul>
  <li><code>sim.galaxy()</code> and <code>sim.empire()</code> are empty until a galaxy with a civilization is open. In snapshot6 they are also empty in Versus. From snapshot7 they give each player's own civilization there; on a dedicated Versus server, <code>sim.empire()</code> is only there while your mod handles something about one player, and is that player's. <code>ClientHandle.galaxy()</code>, <code>ClientHandle.primaryEmpire()</code> and <code>ServerHandle.galaxy()</code> give the same handles.</li>
  <li><code>sim.authoritative()</code> is true in single player and for a co-op host. For a player who joined, handles only read: changes do nothing, and only events that can be cancelled are sent, for that player's own actions. The host's copy is asked about those actions too, and has the last word. This way your rules also hold for console and Apple players, who can join a mod that has both code and data but can't run its code.</li>
  <li>Use handles from events, commands, scheduled tasks and screens. From <code>runAsync</code> they throw <code>IllegalStateException</code>. Changing a galaxy that has been closed throws too, so don't keep handles.</li>
  <li>Unknown resources and technologies, numbers that aren't finite, and modifier sources outside your namespace throw <code>IllegalArgumentException</code>.</li>
  <li><code>setMetadata</code>, <code>setCustomDailyRate</code> and star names are saved with the galaxy. Metadata is private to your mod: up to 256 keys of 65,536 characters. A daily rate stops while your mod is off.</li>
  <li>Some values are approximations, because the game has no such thing: <code>morale()</code> is how well supplied a colony is, and <code>hull()</code> is always 100 for the game's own craft. <code>setHull(0)</code> destroys any craft.</li>
</ul>
<h3>Stopping things</h3>
<p>Cancel an event to keep it from happening. Nothing is spent. Give a reason, and the player sees it when it was their own action.</p>
<pre><code>ctx.events().subscribe(SimulationEvents.CraftLaunchedEvent.class, e -&gt; {
    if (e.craftKindId.path().equals("station")) e.cancel("The range is closed today");
});</code></pre>
<h3>Planning by galaxy day</h3>
<p>Name your tasks during <code>onLoad</code>, then plan them. Plans are saved with the galaxy, and run in the same order however fast the game goes. <code>ctx.scheduler()</code> counts ticks instead, and forgets everything when the galaxy closes.</p>
<pre><code>sim.onScheduled("festival", day -&gt; sim.empire().ifPresent(e -&gt;
    e.addResource(ModId.of("solarsim:credits"), 100 * sim.random("festival").nextInt(6))));
// later, with a galaxy open: on day 30, and every 30 days after that (0 = once)
sim.schedule("festival", 30, 30);</code></pre>
<p><code>unschedule(task)</code> and <code>scheduled()</code> manage them. A mod can have 256 tasks, at least a quarter of a day apart. Use <code>sim.random(stream)</code> rather than <code>Math.random()</code>: each stream carries on from the save, so a galaxy played twice from the same save rolls the same numbers.</p>
<h3>Forces and movement</h3>
<pre><code>galaxy.setForceField(new ForceField(ModId.of("mymod:vortex"), systemId, "Kepler b", 0, 0, 40, 0.1, 60));</code></pre>
<ul>
  <li>The numbers are the position relative to that body (or to the middle of the system with <code>null</code>), the pull, the drag and the radius. The pull is as strong as the gravity of a body of that mass; negative pushes away. Drag is 0 to 2.</li>
  <li>Fields act on craft in free flight in the system on screen, not on planets or craft in a locked orbit. The predicted path shows them. A mod can have 64. They are saved, and stop while your mod is off.</li>
  <li><code>craft.motion()</code>, <code>craft.orbit()</code> and <code>body.motion()</code> are empty outside the system on screen. <code>craft.push(dvx, dvy)</code> changes a craft's speed without using fuel, and <code>craft.setFuel(deltaV)</code> sets what it has left.</li>
</ul>
<h3>Upgrading saved data</h3>
<p>Data saved with <code>setMetadata</code> has version 0 until you say otherwise. When its format changes, raise the version and give every step, during <code>onLoad</code>. Each step gets the data as a map from key to text, and returns it changed.</p>
<pre><code>sim.stateSchema(1, Map.of(0, data -&gt; {
    var next = new HashMap&lt;&gt;(data);
    next.put("score", next.remove("points"));
    return next;
}));</code></pre>
<p>If a step fails, or the galaxy was saved by a newer version of your mod, the data is kept as it was and can't be read or changed. <code>sim.stateProblem()</code> says why.</p>
<h3>Replays</h3>
<p>To check that your mod is deterministic, let the dedicated server play a saved galaxy twice. It works on a copy, with the mods in the server's <code>mods</code> folder.</p>
<pre><code>java -jar SolarSimServer.jar replay record run.json --days 60 --at 10 "mycommand"
java -jar SolarSimServer.jar replay check run.json</code></pre>
<p>The check reports the first day that came out differently, and ends with exit code 1. A recording holds the galaxy it started from and the commands, not what players do on screen. Compare on the same computer and Java version. It only fits the game version that made it.</p>
<h3>What the handles give back</h3>
<table>
  <thead><tr><th>Call</th><th>Answer</th></tr></thead>
  <tbody>
    <tr><td><code>empire.research()</code></td><td><code>ResearchStatus</code>: <code>techId</code>, <code>workDone</code>, <code>workNeeded</code>. Empty when nothing is being researched.</td></tr>
    <tr><td><code>empire.cargoShips()</code></td><td><code>CargoShip</code>: <code>name</code>, <code>kind</code>, <code>homeSystem</code>, <code>destination</code> (or -1), <code>state</code>, <code>daysLeft</code>, <code>cargo</code></td></tr>
    <tr><td><code>empire.supplyLines()</code></td><td><code>SupplyLine</code>: <code>fromSystem</code>, <code>toSystem</code>, <code>jumps</code></td></tr>
    <tr><td><code>craft.motion()</code>, <code>body.motion()</code></td><td><code>Motion</code>: <code>x</code>, <code>y</code>, <code>vx</code>, <code>vy</code>, <code>mass</code></td></tr>
    <tr><td><code>craft.orbit()</code></td><td><code>OrbitInfo</code>: <code>around</code>, <code>semiMajorAxis</code>, <code>eccentricity</code>, <code>periapsis</code>, <code>apoapsis</code>, <code>locked</code></td></tr>
    <tr><td><code>sim.random(stream)</code></td><td><code>SimRandom</code>: <code>nextDouble()</code>, <code>nextInt(bound)</code>, <code>chance(probability)</code>, <code>nextLong()</code></td></tr>
    <tr><td><code>sim.worldGenerator(id, generator)</code></td><td>Takes a <code>WorldGenerator</code>, which changes a <code>GalaxyDraft</code> once, when the galaxy is made. See <a href="#registry-worldgen">World Generation</a>.</td></tr>
    <tr><td><code>galaxy.natives()</code> <em>(snapshot6)</em></td><td><code>NativeHandle</code>. See <a href="#native-peoples-and-planet-map">Native Peoples</a>.</td></tr>
  </tbody>
</table>
<h3>Replacing a system</h3>
<p>Offer your own version of a calculation during <code>onLoad</code>. It isn't used until the galaxy's owner allows it, in the same list as data overrides, or an operator does with <code>mods override approve</code>. One mod can hold each system. A new version of your mod's file has to be allowed again.</p>
<pre><code>sim.replace(SimulationSystems.RESEARCH_SPEED, "Research doubles after day 100",
    (in, vanilla) -&gt; in.day() &gt; 100 ? vanilla.get() * 2 : vanilla.get());</code></pre>
<table>
  <thead><tr><th>System</th><th>Input</th><th>Answer</th></tr></thead>
  <tbody>
    <tr><td><code>RESEARCH_SPEED</code></td><td><code>EmpireInput</code></td><td>Work-days per day, 0 to 100</td></tr>
    <tr><td><code>UPKEEP</code></td><td><code>EmpireInput</code></td><td>Multiplier for every upkeep cost, 0 to 100</td></tr>
    <tr><td><code>LAUNCH_FUEL</code></td><td><code>LaunchInput</code></td><td>Volatiles burned, 0 to 1,000,000</td></tr>
    <tr><td><code>COMBAT</code></td><td><code>CombatInput</code></td><td><code>CombatResult</code>: losses on both sides, and how far the siege moves</td></tr>
    <tr><td><code>PEACE_ACCEPTANCE</code></td><td><code>PeaceInput</code></td><td>Whether they take your offer of peace</td></tr>
    <tr><td><code>ORBIT_SPEED</code></td><td><code>EmpireInput</code></td><td>How fast everything orbits, as a multiple of the usual pace, 0.01 to 10</td></tr>
    <tr><td><code>JUMP_DAYS</code></td><td><code>EmpireInput</code></td><td>Starship days per jump, 0.1 to 1,000</td></tr>
    <tr><td><code>COLONY_CAPACITY</code></td><td><code>ColonyInput</code></td><td>Room for people, in millions, 1 to 1,000,000</td></tr>
    <tr><td><code>COLONY_GROWTH</code></td><td><code>ColonyInput</code></td><td>Change in population per day, up to 10,000 either way</td></tr>
    <tr><td><code>COLONY_OUTPUT</code></td><td><code>ColonyInput</code></td><td><code>Goods</code> made per day, before what is used</td></tr>
    <tr><td><code>MARKET_PRICE</code></td><td><code>PriceInput</code></td><td>Credits a unit, 0 to 1,000,000</td></tr>
    <tr><td><code>TRADE_INCOME</code></td><td><code>RivalInput</code></td><td>Credits a day from a trade pact, 0 to 1,000,000</td></tr>
    <tr><td><code>ATTITUDE</code></td><td><code>RivalInput</code></td><td>The view of you a rival drifts towards, -100 to 100</td></tr>
    <tr><td><code>WAR_STANCE</code></td><td><code>StanceInput</code></td><td>How another civilization takes your war, from -2 (embargo) over 0 (neutral) to 2 (aid)</td></tr>
    <tr><td><code>RESEARCH_TIME</code></td><td><code>ResearchInput</code></td><td>Work-days a technology takes, 0.1 to 1,000,000</td></tr>
    <tr><td><code>VICTORY</code></td><td><code>EmpireInput</code></td><td>Whether the game is won</td></tr>
    <tr><td><code>RIVAL_EXPANSION</code> <em>(snapshot4)</em></td><td><code>ExpansionInput</code></td><td>Which of <code>choices</code> a rival settles, by its place in the list. The game's own is first, and -1 waits</td></tr>
    <tr><td><code>RIVAL_GROWTH</code> <em>(snapshot4)</em></td><td><code>RivalColonyInput</code></td><td>How fast the people of a rival's world grow, 0 to 1 a day</td></tr>
    <tr><td><code>RIVAL_PROGRESS</code> <em>(snapshot4)</em></td><td><code>RivalInput</code></td><td>How much a rival's technology age rises a day, 0 to 1</td></tr>
    <tr><td><code>RIVAL_SHIPBUILDING</code> <em>(snapshot4)</em></td><td><code>RivalInput</code></td><td>Warships a rival at war builds a day, 0 to 1,000</td></tr>
    <tr><td><code>RIVAL_WAR</code> <em>(snapshot4)</em></td><td><code>WarInput</code></td><td>Whether a rival attacks now. Counts only while it is <code>ready</code></td></tr>
    <tr><td><code>RIVAL_OFFER</code> <em>(snapshot4)</em></td><td><code>RivalInput</code></td><td>What a rival proposes: <code>none</code>, <code>trade</code>, <code>cohabitation</code> or <code>passage</code></td></tr>
  </tbody>
</table>
<ul>
  <li><code>EmpireInput</code>: <code>empire</code>, <code>day</code></li>
  <li><code>LaunchInput</code>: <code>empire</code>, <code>craftKindId</code>, <code>deltaV</code>, <code>fromSurface</code></li>
  <li><code>CombatInput</code>: <code>empire</code>, <code>opponent</code>, <code>systemId</code>, <code>youAttack</code>, <code>yourStrength</code>, <code>theirStrength</code>, <code>yourFleet</code>, <code>theirFleet</code>, <code>siege</code>, <code>days</code></li>
  <li><code>CombatResult</code>: <code>yourLosses</code>, <code>theirLosses</code> (0 to the fleet's size), <code>siegeChange</code> (at most 1 either way)</li>
  <li><code>PeaceInput</code>: <code>empire</code>, <code>opponent</code>, <code>yourStrength</code>, <code>theirStrength</code>, <code>weariness</code>, <code>siege</code>, <code>warDays</code>, <code>youStartedIt</code></li>
  <li><code>ColonyInput</code>: <code>empire</code>, <code>colony</code>, <code>day</code></li>
  <li><code>Goods</code>: <code>credits</code>, <code>food</code>, <code>structurals</code>, <code>volatiles</code>, <code>exotics</code>, <code>science</code>, each 0 to 1,000,000</li>
  <li><code>PriceInput</code>: <code>empire</code>, <code>resourceId</code>, <code>buying</code>, <code>day</code></li>
  <li><code>RivalInput</code>: <code>empire</code>, <code>rival</code>, <code>day</code></li>
  <li><code>StanceInput</code>: <code>empire</code>, <code>judge</code>, <code>opponent</code>, <code>reason</code> (<code>none</code>, <code>crowding</code>, <code>reclaim</code>, <code>broken_treaty</code>, <code>attacked</code>, <code>blockade</code> or <code>defence</code>)</li>
  <li><code>ResearchInput</code>: <code>empire</code>, <code>techId</code></li>
  <li><code>ExpansionInput</code>: <code>empire</code>, <code>rival</code>, <code>choices</code> (each with <code>systemId</code>, <code>body</code>, <code>worldType</code>, <code>capacity</code>, <code>jumps</code>, <code>worth</code>), <code>day</code></li>
  <li><code>RivalColonyInput</code>: <code>empire</code>, <code>rival</code>, <code>colony</code>, <code>day</code></li>
  <li><code>WarInput</code>: <code>empire</code>, <code>rival</code>, <code>ready</code>, <code>yourStrength</code>, <code>theirStrength</code>, <code>day</code></li>
</ul>
<p><code>sim.replaces(system)</code> tells you whether yours is the one in use in the open galaxy. <code>SimulationSystems.all()</code> lists them all.</p>
<p>Answer from the input alone: the game may ask at any time, more than once, and on every player's machine. If your code throws, returns <code>null</code> or gives a number out of range, the game uses its own answer.</p>`,
  },
  {
    id: "storage-net-scheduler",
    group: "Core Java 17 API",
    title: "Storage, Networking & Scheduler",
    summary: "Sandbox-safe replacements for filesystem I/O, sockets, and background threads.",
    body: `
<h3><code>ModStorage</code> (Replaces <code>java.io.File</code> / <code>java.nio.file</code>)</h3>
<p>Isolated per mod across two scopes: <strong>world-slot</strong> (tied to the active galaxy save) and <strong>global config</strong> (persists across all worlds). Keys must match <code>^[a-zA-Z0-9_.-]{1,96}$</code>; max value size is <strong>16 MB</strong>.</p>
<ul>
  <li>World scope: <code>getWorldString(key)</code>, <code>putWorldString(key, value)</code>, <code>removeWorldKey(key)</code>, <code>worldKeys()</code>, <code>getWorldBytes(key)</code>, <code>putWorldBytes(key, data)</code></li>
  <li>Config scope: <code>getConfigString(key)</code>, <code>putConfigString(key, value)</code>, <code>removeConfigKey(key)</code>, <code>configKeys()</code></li>
</ul>
<pre><code>ctx.storage().putConfigString("motd", "Welcome to the galaxy!");
ctx.storage().putWorldString("faction_score", ModJson.stringify(scores));</code></pre>
<h3><code>ModNetwork</code> (Replaces <code>java.net.Socket</code>)</h3>
<p>Namespaced custom packet channels routed over SolarSim's <code>MOD_PKT</code> protocol. Max payload: <code>MAX_PACKET_BYTES = 262_144</code> (<strong>256 KB</strong>).</p>
<ul>
  <li><code>registerChannel(ModId channel, ModPacketHandler handler)</code> — handler receives <code>(channel, Optional&lt;PlayerHandle&gt; sender, byte[] payload)</code>.</li>
  <li><code>sendToServer(ModId channel, byte[] payload)</code></li>
  <li><code>sendToPlayer(PlayerHandle player, ModId channel, byte[] payload)</code></li>
  <li><code>broadcastToAll(ModId channel, byte[] payload)</code></li>
</ul>
<pre><code>ModId PING = ModId.of("mymod:ping");
ctx.network().registerChannel(PING, (ch, sender, bytes) -&gt; {
    String msg = new String(bytes, StandardCharsets.UTF_8);
    ctx.logger().info("Packet on " + ch + ": " + msg);
});</code></pre>
<p><em>From <code>0.8.8c8.7-snapshot3</code>:</em></p>
<ul>
  <li><strong>The same code everywhere.</strong> In single player, and for a player who hosts, packets stay in the game and arrive on the next tick. The sender is then the player with seat 0.</li>
  <li><strong>Channels are your own.</strong> A channel's namespace must be your mod's id. A mod can have 64.</li>
  <li><strong>Wait for the player.</strong> Packets to a player are dropped until their game has your mod. Send the first one from <code>ServerEvents.PlayerReadyEvent</code>, not from <code>PlayerJoinEvent</code>.</li>
  <li><strong>There are limits.</strong> By default the mods of one player may send 40 packets and 512 KB a second together, with short bursts above that. More is dropped, and so are packets that a slow connection can't take. Don't rely on every packet arriving.</li>
  <li><strong>Don't trust the sender's data.</strong> <code>sender</code> is who really sent it, but the bytes come from their device. Check them.</li>
</ul>
<h3><code>ModScheduler</code> (Replaces <code>Thread</code> / <code>Timer</code> / <code>Executors</code>)</h3>
<p>All scheduled tasks are automatically cancelled when a mod disables, unloads, or a multiplayer session ends.</p>
<ul>
  <li><code>ScheduledTask runLater(long delayTicks, Runnable task)</code></li>
  <li><code>ScheduledTask runRepeating(long initialDelayTicks, long periodTicks, Runnable task)</code></li>
  <li><code>ScheduledTask runAsync(Runnable task)</code></li>
  <li><code>ScheduledTask</code>: <code>cancel()</code>, <code>isCancelled()</code></li>
</ul>
<p>There are 60 ticks a second. From <code>0.8.8c8.7-snapshot3</code>, a mod can have 1024 tasks waiting, or as many as the server's owner allows; one more throws an <code>IllegalStateException</code>.</p>`,
  },
  {
    id: "simulation",
    group: "Simulation & Server",
    title: "Simulation Facades, Modifiers & VanillaIds",
    summary: "Complete method tables for Galaxy, StarSystem, Body, Empire, Rival, Colony, Craft, all 14 ModifierKey values, and VanillaIds.",
    body: `
<div class="callout"><strong>These handles are connected from <code>0.8.8c8.7-snapshot3</code></strong>. In older versions they are always empty. See <a href="#simulation-systems">Simulation Handles &amp; Replaceable Systems</a> for how to get them and what they do in co-op.</div>
<h3><code>GalaxyHandle</code></h3>
<p><code>name()</code>, <code>seed()</code>, <code>systemCount()</code>, <code>systems()</code>, <code>system(id)</code>, <code>findSystemByName(name)</code>, <code>metadata(key)</code>, <code>setMetadata(key, value)</code>, <code>rivals()</code>, <code>gameMode()</code>, <code>forceFields(systemId)</code>, <code>setForceField(field)</code>, <code>removeForceField(systemId, id)</code></p>
<p>From snapshot4: <code>worldGen()</code>, <code>spawnCivilization(id)</code>, <code>quests()</code>, <code>startQuest(id)</code>, <code>setQuestStage(id, stage)</code></p>
<h3><code>StarSystemHandle</code></h3>
<p><code>id()</code>, <code>name()</code>, <code>setName(name)</code>, <code>x()</code>, <code>y()</code>, <code>starType()</code>, <code>isHazard()</code>, <code>isVisited()</code>, <code>setVisited(visited)</code>, <code>bodies()</code>, <code>hyperlaneNeighbors()</code></p>
<h3><code>BodyHandle</code></h3>
<p><code>index()</code>, <code>systemId()</code>, <code>name()</code>, <code>planetType()</code>, <code>mass()</code>, <code>radius()</code>, <code>orbitRadius()</code>, <code>colony()</code>, <code>motion()</code></p>
<h3><code>EmpireHandle</code></h3>
<p><code>name()</code>, <code>speciesId()</code>, <code>day()</code>, <code>hasWon()</code>, <code>resource(id)</code>, <code>setResource(id, amt)</code>, <code>addResource(id, delta)</code>, <code>consumeResource(id, amt)</code>, <code>allResources()</code>, <code>totalPopulation()</code>, <code>colonySystems()</code>, <code>colonies()</code>, <code>craft()</code>, <code>researchedTechs()</code>, <code>hasTech(id)</code>, <code>unlockTech(id)</code>, <code>addModifier(sourceId, key, mult)</code>, <code>removeModifier(sourceId, key)</code>, <code>modifier(key)</code></p>
<p>Economy: <code>dailyRate(id)</code>, <code>marketPrice(id)</code>, <code>setMarketPrice(id, price)</code> (held to a tenth to ten times the usual), <code>supplyLines()</code>, <code>cargoShips()</code>, <code>sendCargoShip(name, systemId)</code> (-1 keeps it home), <code>foundColony(systemId, bodyIndex, population)</code></p>
<p>Progress: <code>research()</code>, <code>addResearchWork(days)</code>, <code>warships()</code>, <code>setWarships(n)</code>, <code>reputation()</code>, <code>setReputation(0..100)</code>, <code>completedGoals()</code>, <code>gateProgress()</code>, <code>declareVictory()</code></p>
<p>People and cities: <code>commander()</code>, <code>family()</code>, <code>cities()</code>. See <a href="#cities-and-family">Cities, the Commander &amp; the Family</a>.</p>
<h3><code>RivalHandle</code></h3>
<p><code>id()</code>, <code>name()</code>, <code>speciesId()</code>, <code>met()</code>, <code>gone()</code>, <code>homeSystem()</code>, <code>population()</code>, <code>colonies()</code>, <code>techAge()</code>, <code>setTechAge(1..6)</code>, <code>attitude()</code>, <code>setAttitude(-100..100)</code>, <code>relation()</code>, <code>atWar()</code>, <code>warships()</code>, <code>setWarships(n)</code>, <code>weariness()</code>, <code>siege()</code>, <code>stance()</code>, <code>hasTreaty(treaty)</code>, <code>setTreaty(treaty, signed)</code>, <code>startWar(empireAttacks)</code>, <code>makePeace()</code>. From snapshot4: <code>role()</code>, <code>setRole(id)</code>, <code>civilizationId()</code></p>
<p>Treaties are <code>TRADE</code>, <code>COHABITATION</code> and <code>PASSAGE</code>. <code>startWar</code> ends them, and returns false if there is nowhere to fight. These changes don't send the events that a player's own action does.</p>
<h3><code>ColonyHandle</code></h3>
<p><code>systemId()</code>, <code>bodyIndex()</code>, <code>bodyName()</code>, <code>population()</code>, <code>addPopulation(delta)</code>, <code>maxPopulation()</code>, <code>morale()</code>, <code>setMorale(morale)</code>, <code>customDailyRates()</code>, <code>setCustomDailyRate(resourceId, rate)</code>, <code>isSettled()</code>, <code>isSupplied()</code>, <code>localStock(id)</code>, <code>dailyNet(id)</code>, <code>pollution()</code>, <code>buildingLevel(id)</code>, <code>setBuildingLevel(id, level)</code>, <code>maxBuildingLevel(id)</code></p>
<p>Cities: <code>cities()</code>, <code>cityCost()</code>, <code>findCityPlace(near)</code>, <code>foundCity(place)</code>. See <a href="#cities-and-family">Cities, the Commander &amp; the Family</a>.</p>
<p>The game's buildings are <code>solarsim:mine</code>, <code>solarsim:farm</code>, <code>solarsim:spaceport</code>, <code>solarsim:telescope</code> and <code>solarsim:dockyard</code>, which can only be read. Mods' buildings use their own ids.</p>
<p>Population is in millions. Morale is 0 to 1. A daily rate is added to the empire's stock every day while your mod is on; 0 removes it.</p>
<h3><code>CraftHandle</code></h3>
<p><code>id()</code>, <code>kindId()</code>, <code>systemId()</code>, <code>targetBodyIndex()</code>, <code>fuel()</code>, <code>hull()</code>, <code>setHull(hull)</code>, <code>isStation()</code>, <code>motion()</code>, <code>orbit()</code>, <code>push(dvx, dvy)</code>, <code>setFuel(deltaV)</code></p>
<p><code>systemId()</code> is -1 between stars, and <code>targetBodyIndex()</code> is -1 when the craft isn't at a world. <code>fuel()</code> is the delta-v left.</p>
<h3>All 14 <code>ModifierKey</code> Values</h3>
<table>
  <thead><tr><th>Economy &amp; Research</th><th>Logistics &amp; Population</th><th>Fleets &amp; Combat</th></tr></thead>
  <tbody>
    <tr><td><code>CREDITS_INCOME_MULT</code></td><td><code>UPKEEP_COST_MULT</code></td><td><code>CRAFT_SPEED_MULT</code></td></tr>
    <tr><td><code>FOOD_INCOME_MULT</code></td><td><code>LAUNCH_FUEL_COST_MULT</code></td><td><code>COMBAT_ATTACK_MULT</code></td></tr>
    <tr><td><code>STRUCTURALS_INCOME_MULT</code></td><td><code>CRAFT_COST_MULT</code></td><td><code>COMBAT_DEFENSE_MULT</code></td></tr>
    <tr><td><code>VOLATILES_INCOME_MULT</code></td><td><code>POPULATION_CAP_MULT</code></td><td>—</td></tr>
    <tr><td><code>EXOTICS_INCOME_MULT</code></td><td><code>POPULATION_GROWTH_MULT</code></td><td>—</td></tr>
    <tr><td><code>SCIENCE_RATE_MULT</code></td><td>—</td><td>—</td></tr>
  </tbody>
</table>
<h3><code>VanillaIds</code> Constants (Namespace <code>solarsim</code>)</h3>
<ul>
  <li><strong>Resources (<code>0..5</code>):</strong> <code>RES_CREDITS</code>, <code>RES_FOOD</code>, <code>RES_STRUCTURALS</code>, <code>RES_VOLATILES</code>, <code>RES_EXOTICS</code>, <code>RES_SCIENCE</code>. Helpers: <code>resourceByIndex(i)</code>, <code>resourceIndex(id)</code>.</li>
  <li><strong>Species (<code>0..2</code>):</strong> <code>SP_AQUATIC</code>, <code>SP_TERRESTRIAL</code>, <code>SP_ROBOTIC</code>. Helpers: <code>speciesByIndex(i)</code>, <code>speciesIndex(id)</code>.</li>
  <li><strong>Craft (13 kinds):</strong> <code>CRAFT_STATION</code>, <code>CRAFT_SURVEY</code>, <code>CRAFT_LAB</code>, <code>CRAFT_RELAY</code>, <code>CRAFT_HARVEST</code>, <code>CRAFT_MIRROR</code>, <code>CRAFT_RING</code>, <code>CRAFT_TERRA</code>, <code>CRAFT_DYSON</code>, <code>CRAFT_GATE</code>, <code>CRAFT_STARSHIP</code>, <code>CRAFT_STARBASE</code>, <code>CRAFT_DEFENSE</code>.</li>
</ul>`,
  },
  {
    id: "server-api",
    group: "Simulation & Server",
    title: "Server Control, Players, Commands & HTTP",
    summary: "Dedicated Server management APIs, slash command registration, and admin-whitelisted outbound HTTPS.",
    body: `
<h3><code>ServerHandle</code></h3>
<p><code>serverName()</code>, <code>gameMode()</code>, <code>maxPlayers()</code>, <code>players()</code>, <code>findPlayer(nameOrAccountId)</code>, <code>broadcast(msg)</code>, <code>kick(player, reason)</code>, <code>ban(accountIdOrName, reason)</code>, <code>isOperator(player)</code>, <code>speedIndex()</code>, <code>setSpeedIndex(0..6)</code>, <code>isPaused()</code>, <code>setPaused(paused)</code>, <code>galaxy()</code>, <code>triggerSave()</code>, <code>http()</code></p>
<p><em>From <code>0.8.8c8.7-snapshot3</code>:</em> <code>unban(accountIdOrName)</code>, <code>bans()</code>, <code>isDedicated()</code>, <code>allows(permission)</code>. The handle is there on a dedicated server and while a player hosts a game for others. Someone who joined, or plays alone, has none.</p>
<ul>
  <li><strong>Bans</strong> are by account for players who are signed in, and otherwise by device or name. They stay after a restart.</li>
  <li><strong>The hosting player</strong> has seat 0, is an operator and can't be kicked.</li>
  <li><strong>Permissions:</strong> <code>ServerPermission</code> has <code>PLAYERS</code>, <code>TIME</code>, <code>CHAT</code>, <code>PACKETS</code>, <code>COMMANDS</code>, <code>SAVE</code> and <code>HTTP</code>. All are allowed unless the server's owner says otherwise. A call that isn't allowed does nothing, so ask <code>allows(...)</code> if it matters.</li>
  <li>Use players and the server on the game's thread, not from <code>runAsync</code>.</li>
</ul>
<h3><code>PlayerHandle</code></h3>
<p><code>seatId()</code>, <code>accountId()</code>, <code>displayName()</code>, <code>isOperator()</code>, <code>empire()</code>, <code>sendMessage(msg)</code>, <code>sendToast(msg)</code>, <code>sendPacket(channel, payload)</code>, <code>kick(reason)</code></p>
<p>From snapshot3 also <code>isReady()</code> (their game has your mod) and <code>isConnected()</code>. <code>accountId()</code> is <code>offline:</code> and the name on servers that keep their own accounts, and empty for players without one. In Versus, <code>empire()</code> is that player's own. In snapshot6 it can only be read; from snapshot7 the host's mods can change it too, and the player gets the change at once.</p>
<h3>Server events</h3>
<p><em>These are all sent from <code>0.8.8c8.7-snapshot3</code>, to the mods of whoever hosts:</em></p>
<table><thead><tr><th>Event</th><th>When</th></tr></thead><tbody>
<tr><td><code>ServerStartingEvent</code>, <code>ServerStartedEvent</code>, <code>ServerStoppingEvent</code></td><td>Before players can join, once they can, and before the last save.</td></tr>
<tr><td><code>PlayerPreJoinEvent</code></td><td>Someone wants in. <code>deny(reason)</code> turns them away with that reason.</td></tr>
<tr><td><code>PlayerJoinEvent</code>, <code>PlayerReadyEvent</code>, <code>PlayerLeaveEvent</code></td><td>They are in, their game has the mods, and they have gone, with the reason.</td></tr>
<tr><td><code>ChatMessageEvent</code></td><td>Change it with <code>setMessage(text)</code> or cancel it. The sender is told what was sent instead, or the reason.</td></tr>
<tr><td><code>PrivateMessageEvent</code></td><td>The same for private messages on dedicated servers.</td></tr>
<tr><td><code>CommandExecuteEvent</code></td><td>Any command a player types. Cancel it with a reason.</td></tr>
</tbody></table>
<h3><code>CommandRegistry</code> &amp; <code>CommandContext</code></h3>
<pre><code>ctx.commands().register("motd", "Show/set MOTD", "/motd [text]", false, cmd -&gt; {
    if (!cmd.args().isEmpty() &amp;&amp; cmd.isOperator()) {
        ctx.storage().putConfigString("motd", String.join(" ", cmd.args()));
        cmd.reply("MOTD updated.");
    } else {
        cmd.reply(ctx.storage().getConfigString("motd").orElse("Welcome!"));
    }
});
ctx.commands().registerOperator("gift", "Grant credits", "/gift &lt;amount&gt;", cmd -&gt; { ... });
ctx.commands().unregister("motd");</code></pre>
<p><code>CommandContext</code> methods: <code>sender()</code>, <code>isOperator()</code>, <code>commandName()</code>, <code>args()</code>, <code>rawInput()</code>, <code>reply(msg)</code>, <code>error(msg)</code>, <code>server()</code>.</p>
<p>From snapshot3, every command also works as <code>/modid:name</code>. If two mods have the same command, the short name goes to the one that started first. The game's own commands, such as <code>/players</code> and <code>/kick</code>, come before those of mods.</p>
<p>You can also annotate metadata methods with <code>@Command(name, description, usage, operatorOnly)</code>.</p>
<h3>Admin-Gated <code>ModHttpClient</code> (Dedicated Servers Only)</h3>
<p>Outbound HTTP is <strong>completely disabled on clients</strong> and disabled by default on servers. Server admins opt in per host via <code>settings.yml</code>:</p>
<pre><code>mods:
  allowed_http_hosts: "discord.com,api.example.com"</code></pre>
<pre><code>ctx.server().flatMap(ServerHandle::http).ifPresent(http -&gt; {
    if (http.isHostAllowed("api.example.com")) {
        http.get("https://api.example.com/status", Map.of())
            .thenAccept(resp -&gt; {
                if (resp.isSuccess()) ctx.logger().info(resp.body());
            });
    }
});</code></pre>
<p>Methods: <code>isHostAllowed(host)</code>, <code>get(url, headers)</code>, <code>post(url, contentType, body, headers)</code> returning <code>CompletableFuture&lt;ModHttpResponse&gt;</code> (<code>statusCode()</code>, <code>body()</code>, <code>headers()</code>, <code>isSuccess()</code>).</p>`,
  },
  {
    id: "registry-resources",
    group: "Content Registries & JSON",
    title: "Custom Resources (data/resources/*.json)",
    summary: "Add brand-new economy resources with HUD badges, starting balances, trade values, and daily colony output.",
    body: `
<p>All 6 content registries share the generic <code>Registry&lt;T&gt;</code> interface (<code>register(id, entry)</code>, <code>get(id)</code>, <code>contains(id)</code>, <code>ids()</code>, <code>all()</code>) and are accessible via <code>ctx.registries()</code>. JSON files placed under <code>src/main/resources/data/</code> load automatically when your mod activates!</p>
<h3><code>data/resources/antimatter.json</code></h3>
<pre><code>{
  "id": "example_content:antimatter",
  "name": "Antimatter",
  "shortCode": "AM",
  "color": "#FFE040FB",
  "startingAmount": 12.0,
  "tradeValue": 25.0,
  "hudVisible": true,
  "defaultDailyPerColony": 0.5
}</code></pre>
<table>
  <thead><tr><th>Field</th><th>Type</th><th>Required</th><th>Description</th></tr></thead>
  <tbody>
    <tr><td><code>id</code></td><td>string</td><td>Yes</td><td>Namespaced ID (defaults to your mod ID if colon omitted).</td></tr>
    <tr><td><code>name</code></td><td>string</td><td>Yes</td><td>Display name.</td></tr>
    <tr><td><code>shortCode</code></td><td>string</td><td>No</td><td>Short HUD code (e.g. <code>"AM"</code>).</td></tr>
    <tr><td><code>color</code></td><td>string</td><td>No</td><td>ARGB hex color (e.g. <code>"#FFE040FB"</code>).</td></tr>
    <tr><td><code>icon</code></td><td>string</td><td>No</td><td>Optional icon asset path.</td></tr>
    <tr><td><code>startingAmount</code></td><td>number</td><td>No</td><td>Initial balance granted on new/loaded saves.</td></tr>
    <tr><td><code>tradeValue</code></td><td>number</td><td>No</td><td>Diplomacy / trade weighting.</td></tr>
    <tr><td><code>hudVisible</code></td><td>boolean</td><td>No</td><td>Display in empire resource HUD strip.</td></tr>
    <tr><td><code>defaultDailyPerColony</code></td><td>number</td><td>No</td><td>Daily income automatically added per colony.</td></tr>
    <tr><td><code>requiredTech</code></td><td>string</td><td>No</td><td>A technology of the game or a mod that the resource waits for. See below.</td></tr>
  </tbody>
</table>
<h3>In the game</h3>
<p><em>Works in <code>0.8.8c8.7-snapshot1</code> and later.</em></p>
<ul>
  <li><strong>HUD:</strong> up to three resources with <code>hudVisible</code> are shown, if the screen has room. The Empire panel lists all of them.</li>
  <li><strong>Trading:</strong> with a spaceport in the home system, players buy or sell one unit at a time for <code>tradeValue</code> credits.</li>
  <li><strong>Spending:</strong> craft costs, upkeep, production and event choices can all use mod resources.</li>
</ul>
<h3>Resources for later in the game</h3>
<p><em>New in <code>0.8.8c8.7-snapshot5</code>. Earlier versions ignore the setting.</em></p>
<pre><code>"requiredTech": "example_content:antimatter_drives"</code></pre>
<p>Until that technology is researched, the resource isn't shown while the player has none, can't be bought, and <code>defaultDailyPerColony</code> brings nothing. Events, rules, quests and game modes can still hand it out, so give those a condition too. What a player has already stays theirs, and they can sell it.</p>`,
  },
  {
    id: "registry-techs",
    group: "Content Registries & JSON",
    title: "Technologies (data/techs/*.json)",
    summary: "Extend the tech tree with prerequisites, science costs, ModifierKey buffs, and craft unlocks.",
    body: `
<h3><code>data/techs/antimatter_drives.json</code></h3>
<pre><code>{
  "id": "example_content:antimatter_drives",
  "name": "Antimatter Drives",
  "description": "High-impulse plasma containment drives increasing fleet speed by 40%.",
  "era": 2,
  "scienceCost": 180,
  "prerequisites": [],
  "modifiers": {
    "CRAFT_SPEED_MULT": 1.4
  },
  "unlocksCraft": ["example_content:antimatter_cruiser"]
}</code></pre>
<table>
  <thead><tr><th>Field</th><th>Type</th><th>Required</th><th>Description</th></tr></thead>
  <tbody>
    <tr><td><code>id</code></td><td>string</td><td>Yes</td><td>Unique tech ID.</td></tr>
    <tr><td><code>name</code></td><td>string</td><td>Yes</td><td>Display name.</td></tr>
    <tr><td><code>description</code></td><td>string</td><td>No</td><td>Tooltip / detail panel copy.</td></tr>
    <tr><td><code>era</code></td><td>integer (&ge;0)</td><td>No</td><td>Tech tree era column.</td></tr>
    <tr><td><code>scienceCost</code></td><td>number (&ge;1)</td><td>No</td><td>Science required to complete research.</td></tr>
    <tr><td><code>prerequisites</code></td><td>string[]</td><td>No</td><td>List of required vanilla or mod tech IDs.</td></tr>
    <tr><td><code>unlocksCraft</code></td><td>string[]</td><td>No</td><td>Craft IDs unlocked upon researching.</td></tr>
    <tr><td><code>modifiers</code></td><td>map</td><td>No</td><td><code>ModifierKey</code> &rarr; multiplier map (e.g. <code>1.4</code> = +40%).</td></tr>
    <tr><td><code>icon</code></td><td>string</td><td>No</td><td>Optional icon asset path.</td></tr>
  </tbody>
</table>
<h3>In the game</h3>
<p><em>Works in <code>0.8.8c8.7-snapshot1</code> and later.</em></p>
<ul>
  <li>Technologies appear under <strong>Mod research</strong> and as outer nodes on the technology atlas, linked to their prerequisites.</li>
  <li>Research completes at once and spends <code>scienceCost</code>. It needs every prerequisite and a civilization age of at least <code>era</code>.</li>
  <li><code>icon</code> is a PNG path inside <code>assets/</code>, for example <code>icons/drive.png</code>. The limit is 256 &times; 256 pixels and 256 KB. It is cut to a circle that fills the whole bubble in the Technology Atlas, so keep the corners free and draw your own background. It is gray until the technology is researched; you need only the colored picture. Save it without interlacing. Without a valid icon, the game draws a flask. An icon can also be <a href="#visuals">made of shapes</a>, which stays sharp when zoomed in.</li>
</ul>
<h3>A galaxy of your own &mdash; <code>data/research/frontier.json</code></h3>
<p><em>New in <code>0.8.8c8.7-snapshot5</code>. Earlier versions ignore the file.</em></p>
<p>Technologies of mods circle the game's research galaxy. With this file, yours get a dwarf galaxy beside it, drawn the same way: spiral arms, stars and lanes that light up as things are researched.</p>
<pre><code>{
  "id": "example_content:frontier",
  "name": "Antimatter Frontier",
  "color": "#C27CFF"
}</code></pre>
<table>
  <thead><tr><th>Field</th><th>Type</th><th>Required</th><th>Description</th></tr></thead>
  <tbody>
    <tr><td><code>id</code></td><td>string</td><td>Yes</td><td>In your mod's own namespace. A mod has one research galaxy.</td></tr>
    <tr><td><code>name</code></td><td>string</td><td>No</td><td>Shown at the galaxy, up to 40 characters.</td></tr>
    <tr><td><code>color</code></td><td>string</td><td>No</td><td>Of its core, lanes and researched technologies. Violet if left out.</td></tr>
  </tbody>
</table>
<ul>
  <li>The game places everything. Technologies that need nothing else of yours start near the middle, and each one that follows sits further out on an arm.</li>
  <li>A prerequisite from the game or another mod shows as a dashed line while your technology is selected.</li>
  <li>It only changes where technologies are drawn. Costs, ages and prerequisites work as before.</li>
</ul>`,
  },
  {
    id: "registry-craft",
    group: "Content Registries & JSON",
    title: "Craft & Stations (data/craft/*.json)",
    summary: "Define custom ships and orbital stations with build costs, upkeep, daily production, and tech requirements.",
    body: `
<h3><code>data/craft/antimatter_cruiser.json</code></h3>
<pre><code>{
  "id": "example_content:antimatter_cruiser",
  "name": "Antimatter Cruiser",
  "description": "Fast long-range deep space exploration vessel.",
  "requiredTech": "example_content:antimatter_drives",
  "hull": 320,
  "speed": 2.6,
  "orbitalStation": false,
  "costs": {
    "solarsim:structurals": 120,
    "example_content:antimatter": 10
  },
  "upkeep": {
    "solarsim:credits": 5
  },
  "dailyProduction": {
    "solarsim:science": 2
  }
}</code></pre>
<table>
  <thead><tr><th>Field</th><th>Type</th><th>Required</th><th>Description</th></tr></thead>
  <tbody>
    <tr><td><code>id</code>, <code>name</code></td><td>string</td><td>Yes</td><td>Unique craft ID and display name.</td></tr>
    <tr><td><code>description</code></td><td>string</td><td>No</td><td>Shipyard description.</td></tr>
    <tr><td><code>requiredTech</code></td><td>string</td><td>No</td><td>Tech ID required before building.</td></tr>
    <tr><td><code>hull</code></td><td>number (&ge;1)</td><td>No</td><td>Base hit points.</td></tr>
    <tr><td><code>speed</code></td><td>number (&ge;0.1)</td><td>No</td><td>Base travel speed.</td></tr>
    <tr><td><code>orbitalStation</code></td><td>boolean</td><td>No</td><td><code>true</code> for fixed orbital stations.</td></tr>
    <tr><td><code>combat.attackPower</code></td><td>number (0&ndash;1000)</td><td>No</td><td>Strength at a war front; default <code>0</code> (unarmed). Experimental, requires <code>0.8.8c8.7-snapshot1</code> or later.</td></tr>
    <tr><td><code>costs</code> / <code>upkeep</code> / <code>dailyProduction</code></td><td>map</td><td>No</td><td>Resource ID &rarr; amount (supports both vanilla &amp; custom mod resources!).</td></tr>
    <tr><td><code>icon</code></td><td>string</td><td>No</td><td>Optional icon asset path.</td></tr>
  </tbody>
</table>
<h3>In the game</h3>
<p><em>Works in <code>0.8.8c8.7-snapshot1</code> and later.</em></p>
<ul>
  <li><strong>Build and launch:</strong> from the Empire panel, at the home spaceport. The craft then becomes a real body in orbit. A save can hold 1,000 mod craft.</li>
  <li><strong>Travel:</strong> <code>speed</code> is hyperlane jumps per day, and the shortest trip is a quarter of a day. Orbital stations cannot travel.</li>
  <li><strong>Upkeep and production:</strong> both run daily. If the civilization cannot pay upkeep, the craft stops producing, travelling and fighting. Nothing is produced in transit.</li>
  <li><strong>Combat:</strong> an armed craft fights at a war front in its own system. It loses hull in battle, gets weaker as hull falls, and is destroyed at zero. 100 hull equals one standard fleet ship.</li>
</ul>
<pre><code>"combat": { "attackPower": 5 }</code></pre>`,
  },
  {
    id: "registry-species-events-lore",
    group: "Content Registries & JSON",
    title: "Species, Random Events & Lore JSON",
    summary: "Complete schemas and examples for SpeciesDef, RandomEventDef, LoreDef, and RegistryJsonLoader.",
    body: `
<h3>Species — <code>data/species/crystalline.json</code></h3>
<pre><code>{
  "id": "example_content:crystalline",
  "name": "Crystalline",
  "description": "Silicon-based harmonic beings who thrive on barren rock worlds.",
  "accentColor": "#FF00E5FF",
  "zoneFit": { "ocean": 0.05, "land": 0.55, "rock": 1.0 },
  "worldTypeFit": { "rocky": 0.95, "desert": 0.8, "ocean": 0.25, "terran": 0.75 },
  "modifiers": { "SCIENCE_RATE_MULT": 1.15 },
  "resourceNameOverrides": { "solarsim:food": "Crystal Energy" },
  "homeworld": "rocky",
  "people": "example_content:crystalline_folk"
}</code></pre>
<p><strong><code>people</code></strong> (optional) points to a custom appearance defined in <code>data/people/*.json</code>. See <a href="#people">Custom People</a>.</p>
<p><strong><code>homeworld</code></strong> is the kind of world the species starts on: <code>bio</code> (the default), <code>rocky</code>, <code>desert</code>, <code>ocean</code>, <code>terran</code>, <code>ice</code>, <code>lava</code> or <code>toxic</code>. It has farms from the first day, like a bio world. Other worlds of that kind don't. Give the species a good fit for it in <code>zoneFit</code> and <code>worldTypeFit</code>, or its people won't fill it. Galaxies started earlier keep the homeworld they have.</p>
<p><em>New in <code>0.8.8c8.7-snapshot5</code>. Earlier versions ignore the setting, and start the species on a bio world.</em></p>
<h3>Random Events — <code>data/events/anomaly.json</code></h3>
<pre><code>{
  "id": "mymod:ancient_beacon",
  "title": "Ancient Beacon Detected",
  "body": "Deep-space sensors caught a repeating harmonic pulse.",
  "weight": 1.5,
  "minDay": 30,
  "choices": [
    {
      "id": "study",
      "label": "Decode the signal",
      "outcomeText": "Your scientists recovered valuable telemetry.",
      "resourceDeltas": { "solarsim:science": 80 },
      "unlockTech": "example_content:antimatter_drives"
    },
    {
      "id": "salvage",
      "label": "Dismantle for alloy",
      "outcomeText": "Engineers stripped the hull plating.",
      "resourceDeltas": { "solarsim:structurals": 60 }
    }
  ]
}</code></pre>
<h3>Lore / Guidebook Entries — <code>data/lore/*.json</code> &amp; <code>LoreDef</code></h3>
<pre><code>ctx.registries().lore().register(
    ModId.of("mymod:antimatter_guide"),
    new LoreDef(ModId.of("mymod:antimatter_guide"), "Resources", "Antimatter", "Harvested near high-energy stars.")
);</code></pre>
<h3>In the game</h3>
<p><em>Works in <code>0.8.8c8.7-snapshot1</code> and later.</em></p>
<ul>
  <li><strong>Species</strong> from enabled mods appear in the species picker when you create a galaxy. A world can be settled at a fit of 0.5 or more, or at any fit above 0 with the Habitat Domes technology. World types you leave out use the Terrestrial values.</li>
  <li><strong>Events</strong> can appear when a new system is explored on or after <code>minDay</code>, chosen by <code>weight</code>. The player answers in the Empire panel. Each event happens once per save, and only one waits at a time.</li>
  <li><strong>Choices</strong> can use negative <code>resourceDeltas</code> as a cost. A choice the player cannot afford is refused.</li>
  <li><strong>Choices that need a technology</strong> have <code>"requires": "mymod:spears"</code>. They show from the start, but can't be chosen until the technology is known. At least one choice of an event needs none. From snapshot8.</li>
</ul>`,
  },
  {
    id: "registry-gamemodes",
    group: "Content Registries & JSON",
    title: "Game Modes (data/gamemodes/*.json)",
    summary: "Scenarios, rulesets and total conversions: how a galaxy is made, how it starts, what its rules are, and how it is won or lost.",
    body: `
<div class="callout"><strong>Requires <code>0.8.8c8.7-snapshot3</code>.</strong> Older versions ignore these files.</div>
<p>Game modes are data, so they need no Java. Players see a <strong>Game mode</strong> row in New Galaxy when their mods have any. Everything a mode doesn't mention stays the player's choice. They work in single player and co-op, and from snapshot7 in Versus. There, every player starts with what the mode gives, and wins or loses on their own. Everyone is told when that happens, and the others play on.</p>
<h3><code>data/gamemodes/last_stand.json</code></h3>
<pre><code>{
  "id": "mymod:last_stand",
  "name": "Last stand",
  "description": "Hold out for a year with what you have.",
  "setup": { "stars": 120, "habitable": 30, "seed": 77, "rivals": true, "species": "solarsim:robotic" },
  "start": {
    "resources": { "solarsim:credits": 4000 },
    "techs": ["solarsim:ion_drives"],
    "worlds": [{ "jumps": 1, "population": 40, "mine": 1, "spaceport": true }],
    "warships": 7
  },
  "rules": {
    "modifiers": { "SCIENCE_RATE_MULT": 0.5 },
    "off": ["market", "ascension"],
    "lockedTechs": [],
    "only": ["mymod:raid_every_month"],
    "overrides": true
  },
  "victory": [{ "type": "day", "amount": 365 }],
  "defeat": [{ "type": "home_lost" }, { "type": "bankrupt" }]
}</code></pre>
<table>
  <thead><tr><th>Field</th><th>What it does</th></tr></thead>
  <tbody>
    <tr><td><code>name</code>, <code>description</code></td><td>Up to 40 and 400 characters.</td></tr>
    <tr><td><code>setup</code></td><td><code>stars</code> (50 to 2000), <code>habitable</code> and <code>hazards</code> (percent), <code>shape</code>, <code>lanes</code>, <code>seed</code>, <code>rivals</code>, <code>reveal</code>, <code>species</code>, and from snapshot4 <code>worldgen</code>. The player can't change what is set here.</td></tr>
    <tr><td><code>start.resources</code></td><td>Sets these stocks. The others stay as usual.</td></tr>
    <tr><td><code>start.techs</code></td><td>Known from the start.</td></tr>
    <tr><td><code>start.worlds</code></td><td>Colonies on top of the homeworld, each on the nearest free world the species can live on, at least <code>jumps</code> from home. If no world fits, that one is left out.</td></tr>
    <tr><td><code>rules.modifiers</code></td><td><a href="#simulation"><code>ModifierKey</code></a> multipliers, 0.01 to 100.</td></tr>
    <tr><td><code>rules.off</code></td><td>Any of <code>war</code>, <code>demands</code>, <code>pirates</code>, <code>hazards</code>, <code>market</code>, <code>ascension</code>, and from snapshot6 <code>natives</code>.</td></tr>
    <tr><td><code>rules.lockedTechs</code></td><td>Technologies that can't be researched.</td></tr>
    <tr><td><code>rules.only</code></td><td>Your <a href="#declarative-rules">rules</a> that run in this mode and nowhere else.</td></tr>
    <tr><td><code>rules.overrides</code></td><td>Choosing the mode also allows your mod's <a href="#registry-overrides">overrides</a> and replaced calculations. The player is told. This is how a total conversion changes the game's own content.</td></tr>
    <tr><td><code>home</code> <em>(snapshot6)</em></td><td>Begins the game before space travel. See <a href="#ages-atlas-and-official-addons">Ages Before Space</a>.</td></tr>
    <tr><td><code>victory</code></td><td>All of these have to be met. Leave it out to win with the Ascension Gate.</td></tr>
    <tr><td><code>defeat</code></td><td>Any one of these loses the game. The player can go on, but can't win any more.</td></tr>
  </tbody>
</table>
<p>Conditions are <code>day</code>, <code>population</code> (millions), <code>systems</code>, <code>worlds</code>, <code>warships</code>, <code>resource</code> and <code>tech</code> (both with a <code>target</code>), <code>ascension</code>, <code>rivals_gone</code>, <code>home_lost</code> and <code>bankrupt</code>. The first six take an <code>amount</code>; the others don't.</p>
<p>There are more: <code>met</code> and <code>explored</code> (with an <code>amount</code>), <code>at_war</code>, <code>at_peace</code> and <code>quest</code> (with a <code>target</code>), and those for <a href="#ages-atlas-and-official-addons">ages before space</a>.</p>
<p>A file with an unknown field or a number out of range isn't loaded. IDs without a namespace get your mod's, so write <code>solarsim:credits</code> for the game's own.</p>
<h3>On a dedicated server</h3>
<p>Set the mode for a new co-op galaxy in <code>settings.yml</code>. The server doesn't start if none of its mods has that mode.</p>
<pre><code>server:
  game_mode: coop
galaxy:
  scenario: "mymod:last_stand"</code></pre>
<h3>From Java</h3>
<p><code>galaxy.gameMode()</code> tells you which mode is played, and <code>GameModeEndedEvent</code> when it is won or lost. If the mod is off, the galaxy plays by the usual rules.</p>`,
  },
  {
    id: "registry-worldgen",
    group: "Content Registries & JSON",
    title: "World Generation (data/worldgen/*.json)",
    summary: "Your own kinds of galaxy: which stars and worlds there are, what they yield, star systems made by hand, and Java code that shapes the map.",
    body: `
<div class="callout"><strong>New in <code>0.8.8c8.7-snapshot4</code>.</strong> Older versions ignore this.</div>
<p>Players choose it in the <strong>Generation</strong> row of New Galaxy, or a <a href="#registry-gamemodes">game mode</a> does with <code>setup.worldgen</code>. It needs no Java. A copy is saved with the galaxy and sent to everyone who joins, so the galaxy stays the same when your mod changes or is switched off, and consoles see the same map. It works in Versus too.</p>
<h3><code>data/worldgen/frozen_reach.json</code></h3>
<pre><code>{
  "id": "mymod:frozen_reach",
  "name": "Frozen Reach",
  "description": "Dim stars and ice.",
  "stars": { "red_dwarf": 3, "blue_giant": 0 },
  "worlds": { "ice": 5, "lava": 0 },
  "planets": { "min": 1, "max": 5 },
  "moons": 0.5,
  "resources": { "solarsim:volatiles": 2 },
  "names": ["Hoarfrost", "Rime"],
  "systems": [{
    "name": "Cradle", "star": "sun_like", "where": "middle",
    "worlds": ["rocky", { "type": "bio", "moons": 1 }, { "name": "Old Man", "type": "gas", "rings": true, "moons": 4 }]
  }]
}</code></pre>
<table>
  <thead><tr><th>Field</th><th>What it does</th></tr></thead>
  <tbody>
    <tr><td><code>stars</code></td><td>How much likelier each kind is than usual, 0 to 100: <code>red_dwarf</code>, <code>orange_dwarf</code>, <code>sun_like</code>, <code>blue_giant</code>, <code>binary</code>, <code>white_dwarf</code>, <code>pulsar</code>, <code>black_hole</code>. 0 leaves it out. At least one of the first three or <code>binary</code> has to stay, for homeworlds.</td></tr>
    <tr><td><code>worlds</code></td><td>The same for <code>rocky</code>, <code>desert</code>, <code>ocean</code>, <code>terran</code>, <code>ice</code>, <code>lava</code>, <code>toxic</code>, <code>gas</code> and <code>ice_giant</code>, where that type can form. <code>terran</code> worlds only form if you list them. Living worlds follow the player's Life setting.</td></tr>
    <tr><td><code>planets</code></td><td>How many worlds a star gets, 0 to 12. A star without the room gets fewer.</td></tr>
    <tr><td><code>moons</code></td><td>How many of the usual moons stay, 0 to 1.</td></tr>
    <tr><td><code>resources</code></td><td>What every world yields, as a multiple of the usual, 0 to 10. Only the game's own six resources.</td></tr>
    <tr><td><code>names</code></td><td>Up to 2,000 names for ordinary stars, used in random order.</td></tr>
    <tr><td><code>systems</code></td><td>Up to 64 star systems made by hand. Each takes the place of an ordinary star, <code>where</code> it says: <code>anywhere</code>, <code>core</code>, <code>middle</code> or <code>rim</code>. <code>count</code> makes several, and <code>chance</code> leaves some out.</td></tr>
    <tr><td><code>worlds</code> of a system</td><td>Up to 12, from the inside out. Each is a type, now with <code>bio</code> for a living world, or an object with <code>type</code>, <code>name</code>, <code>mass</code>, <code>orbit</code>, <code>rings</code>, <code>moons</code> and <code>resources</code>.</td></tr>
  </tbody>
</table>
<p>The game keeps orbits stable: it moves worlds apart that are too close, limits their mass to what the star can hold (at most 15 for anything but a giant), and leaves out moons that don't fit. The galaxy's centre, hazards and notable systems stay as they are.</p>
<h3>With Java</h3>
<p>Give code for one of your definitions during <code>onLoad</code>.</p>
<pre><code>sim.worldGenerator(ModId.of("mymod:frozen_reach"), (galaxy, random) -&gt; {
    for (GalaxyDraft.Star star : galaxy.systems())
        if (star.editable() &amp;&amp; random.nextInt(10) == 0)
            star.setWorlds(List.of(new WorldGenDef.World("ice"), new WorldGenDef.World("gas")));
});</code></pre>
<p>It runs once, when the galaxy is created, and what it changed is saved. Use only the <code>random</code> it gets. If it throws, the galaxy is made from the JSON alone. Where Java mods can't run, creating a galaxy uses the JSON alone too, but joining one made elsewhere shows everything.</p>
<h3>On a dedicated server</h3>
<pre><code>galaxy:
  worldgen: "mymod:frozen_reach"</code></pre>
<p>This is for a new galaxy, co-op or Versus. The server doesn't start if none of its mods has it.</p>`,
  },
  {
    id: "registry-civilizations",
    group: "Content Registries & JSON",
    title: "Civilizations & Roles (data/civilizations, data/roles)",
    summary: "Computer civilizations with their own name, start and character, and the policies they decide by.",
    body: `
<div class="callout"><strong>New in <code>0.8.8c8.7-snapshot4</code>.</strong> Older versions ignore this.</div>
<p>Both are data and work on every platform, in single player and co-op.</p>
<h3>Roles — <code>data/roles/raider.json</code></h3>
<pre><code>{
  "id": "mymod:raider",
  "name": "Raider",
  "species": ["solarsim:robotic"],
  "weight": 0.5,
  "policy": { "aggression": 5, "warAttitude": 0, "needsRoom": 0, "fleet": 2, "demands": 3 },
  "worlds": { "rocky": 3 }
}</code></pre>
<p>A role says how a civilization decides. With a <code>weight</code>, the game's own civilizations of those <code>species</code> may be given it too; one without a role counts as 1. <code>worlds</code> says how much more they like each type of world, and 0 means never. If your mod is off, they behave as usual.</p>
<table>
  <thead><tr><th>Policy</th><th>Range</th><th>Usual</th><th>Meaning</th></tr></thead>
  <tbody>
    <tr><td><code>expansion</code></td><td>0 to 10</td><td>1</td><td>How often they look for a world to settle, as a multiple</td></tr>
    <tr><td><code>reach</code></td><td>-10 to 50</td><td>0</td><td>Jumps added to how far they settle</td></tr>
    <tr><td><code>worlds</code></td><td>0 to 10</td><td>1</td><td>How many worlds they hold at most, as a multiple</td></tr>
    <tr><td><code>growth</code></td><td>0 to 10</td><td>1</td><td>How fast their people grow, as a multiple</td></tr>
    <tr><td><code>progress</code></td><td>0 to 10</td><td>1</td><td>How fast they advance, as a multiple</td></tr>
    <tr><td><code>fleet</code></td><td>0 to 10</td><td>1</td><td>How many warships they can have, as a multiple</td></tr>
    <tr><td><code>aggression</code></td><td>0 to 100</td><td>1</td><td>How likely they are to start a war when they have a reason, as a multiple</td></tr>
    <tr><td><code>warAttitude</code></td><td>-100 to 100</td><td>-60</td><td>The attitude below which they may start a war</td></tr>
    <tr><td><code>warOdds</code></td><td>0 to 10</td><td>1.5</td><td>How much stronger than you they want to be first</td></tr>
    <tr><td><code>needsRoom</code></td><td>0 to 1</td><td>1</td><td>1: only when their worlds are full. 0: they need no such reason</td></tr>
    <tr><td><code>attitude</code></td><td>-100 to 100</td><td>0</td><td>Added to what they think of you in the long run</td></tr>
    <tr><td><code>offers</code></td><td>0 to 10</td><td>1</td><td>How often they propose something, as a multiple</td></tr>
    <tr><td><code>treaties</code></td><td>-200 to 200</td><td>0</td><td>Added to the attitude they need for treaties</td></tr>
    <tr><td><code>demands</code></td><td>0 to 10</td><td>1</td><td>How often they make demands, as a multiple</td></tr>
  </tbody>
</table>
<h3>Civilizations — <code>data/civilizations/velari.json</code></h3>
<pre><code>{
  "id": "mymod:velari",
  "name": "Velari", "polity": "Concord",
  "species": "solarsim:aquatic",
  "color": "#40C0FF",
  "role": "mymod:raider",
  "start": { "population": 900, "techAge": 2, "warships": 10, "attitude": -40 },
  "spawn": { "day": 200, "distance": 4 }
}</code></pre>
<ul>
  <li>The species is one of the game's own three.</li>
  <li>It takes the place of a civilization the game would have made up. Leave out <code>spawn.day</code> to have it there from the start.</li>
  <li><code>spawn</code> also takes <code>chance</code>, <code>minStars</code>, and <code>only</code>: it then comes only through a quest, an event or your code.</li>
  <li>A galaxy without computer civilizations doesn't get any by itself.</li>
</ul>
<h3>Deciding with Java</h3>
<p>To replace a decision altogether, see <code>RIVAL_EXPANSION</code> and the others in <a href="#simulation-systems">Replaceable systems</a>. <code>rival.setRole(id)</code> changes a role while the game runs, and <code>galaxy.spawnCivilization(id)</code> brings a civilization in.</p>`,
  },
  {
    id: "registry-quests",
    group: "Content Registries & JSON",
    title: "Quests & Effects (data/quests/*.json)",
    summary: "Stories in stages, with goals, choices and time limits, and the effects that quests and events can have.",
    body: `
<div class="callout"><strong>New in <code>0.8.8c8.7-snapshot4</code>.</strong> Older versions ignore this.</div>
<p>Quests are data and work on every platform, in single player and co-op. The player follows them in the Empire panel.</p>
<h3><code>data/quests/signal.json</code></h3>
<pre><code>{
  "id": "mymod:signal",
  "title": "The Signal",
  "start": { "day": 30 },
  "stages": [
    { "id": "prepare", "text": "Something calls from the dark. Build a fleet.",
      "goals": [{ "type": "warships", "amount": 10 }], "days": 120,
      "late": [{ "type": "reputation", "amount": -10 }] },
    { "id": "answer", "text": "They ask for help.",
      "choices": [
        { "label": "Help them", "effects": [{ "type": "civilization", "target": "mymod:velari" }] },
        { "label": "Stay silent", "next": "failed" }
      ] }
  ]
}</code></pre>
<ul>
  <li><strong>Start:</strong> <code>day</code> (-1: only when something starts it), <code>chance</code> each day, <code>conditions</code>, quests it comes <code>after</code>, and <code>repeatEvery</code> days. Without <code>repeatEvery</code> it happens once in a galaxy.</li>
  <li><strong>Stages:</strong> a stage ends when all its <code>goals</code> are met or the player picks one of its <code>choices</code>. With neither, it ends after its <code>days</code>, or at once.</li>
  <li><strong>What follows:</strong> <code>begin</code> happens as a stage starts and <code>effects</code> when it ends. <code>next</code> names the next stage, <code>done</code> or <code>failed</code>; without it, the next in the list follows.</li>
  <li><strong>Time limits:</strong> if a stage with goals or choices runs out of <code>days</code>, <code>late</code> happens and <code>onLate</code> follows, which is <code>failed</code> unless you say otherwise.</li>
</ul>
<p>Goals and conditions are those of <a href="#registry-gamemodes">game modes</a>, and also <code>met</code> (civilizations met), <code>explored</code> (systems visited), <code>at_war</code>, <code>at_peace</code> and <code>quest</code> (its <code>target</code> ended well). Game modes can use these too, and list quests, events, civilizations and roles in <code>rules.only</code>.</p>
<h3>Effects</h3>
<table>
  <thead><tr><th>Type</th><th>What it does</th></tr></thead>
  <tbody>
    <tr><td><code>resource</code></td><td>Adds <code>amount</code> of <code>target</code>. Negative takes it, down to nothing.</td></tr>
    <tr><td><code>tech</code></td><td>Gives the technology <code>target</code>.</td></tr>
    <tr><td><code>modifier</code></td><td>Multiplies <code>key</code>, a <a href="#simulation"><code>ModifierKey</code></a>, by <code>amount</code> (0.01 to 100) from now on.</td></tr>
    <tr><td><code>warships</code>, <code>reputation</code></td><td>Adds <code>amount</code>.</td></tr>
    <tr><td><code>attitude</code></td><td>Adds <code>amount</code> to what the civilization <code>target</code> thinks of the player. Without a target, everyone who has met them.</td></tr>
    <tr><td><code>war</code>, <code>peace</code></td><td>With the civilization <code>target</code>. They are the ones who start the war.</td></tr>
    <tr><td><code>civilization</code></td><td>The civilization <code>target</code> appears, once in a galaxy.</td></tr>
    <tr><td><code>pirates</code></td><td>1 to 5 raiders set out, if the galaxy has a pirate base.</td></tr>
    <tr><td><code>quest</code>, <code>event</code></td><td>Starts the quest <code>target</code>, or offers the event <code>target</code> unless another is waiting.</td></tr>
    <tr><td><code>reveal</code></td><td>Uncovers the map 1 to 50 jumps around the homeworld.</td></tr>
    <tr><td><code>message</code></td><td>Says <code>text</code>. Any other effect can have a <code>text</code> too.</td></tr>
  </tbody>
</table>
<h3>Events</h3>
<p>The choices of <a href="#registry-species-events-lore">random events</a> can have <code>effects</code> too, and <code>spawn</code> says when an event comes up:</p>
<pre><code>"spawn": { "on": "day", "chance": 0.05, "maxDay": 500, "repeatEvery": 60,
           "conditions": [{ "type": "at_war" }] }</code></pre>
<p><code>on</code> is <code>explore</code> (the usual), <code>day</code>, or before space travel <code>heir</code>, when a new head of <a href="#ages-atlas-and-official-addons">the family</a> has taken over.</p>
<h3>From Java</h3>
<p><code>galaxy.quests()</code> gives the stage each quest is at. <code>startQuest(id)</code> and <code>setQuestStage(id, stage)</code> change it, and <code>QuestChangedEvent</code> and <code>CivilizationAppearedEvent</code> tell you what happened.</p>`,
  },
  {
    id: "native-peoples-and-planet-map",
    group: "Content Registries & JSON",
    title: "Native Peoples & Planet Map (data/natives/*.json)",
    summary: "Peoples who can't travel in space yet, and buildings placed exactly on a flat map of a world.",
    body: `
<div class="callout"><strong>Requires <code>0.8.8c8.7-snapshot6</code>.</strong> Native peoples are Experimental, so their numbers may still change.</div>
<h3>Native peoples</h3>
<p>Some worlds of a new galaxy have people who can't travel in space yet. They are on by default, with or without mods, and suit modded species too. Players can study, trade with, ally with or subjugate them. Galaxies made before snapshot6 don't get any.</p>
<h3><code>data/natives/velari.json</code></h3>
<pre><code>{
  "id": "mymod:velari",
  "name": "Velari",
  "species": "solarsim:aquatic",
  "age": "bronze",
  "population": 12,
  "attitude": 20,
  "chance": 0.5,
  "minStars": 100
}</code></pre>
<table>
  <thead><tr><th>Field</th><th>Default</th><th>Meaning</th></tr></thead>
  <tbody>
    <tr><td><code>id</code> <code>name</code> <code>species</code></td><td>Needed</td><td><code>name</code> is the people, as in "the Velari". <code>species</code> is one of the game's, or any mod's. They live on a world that suits it.</td></tr>
    <tr><td><code>age</code></td><td>Any age</td><td><code>stone</code> <code>copper</code> <code>bronze</code> <code>iron</code> <code>ancient</code> <code>medieval</code> <code>early_modern</code> <code>modern</code>, or a number from 0 to 7.99: 2.5 is halfway through the Bronze Age.</td></tr>
    <tr><td><code>population</code></td><td><code>0</code></td><td>Millions, up to 1,000,000. 0 is as many as their age can feed.</td></tr>
    <tr><td><code>attitude</code></td><td>By chance</td><td>What they think of the player, -100 to 100.</td></tr>
    <tr><td><code>chance</code></td><td><code>1</code></td><td>How likely they are to be in a galaxy, 0 to 1. They still need a world that suits them.</td></tr>
    <tr><td><code>minStars</code></td><td><code>0</code></td><td>Not in galaxies with fewer stars.</td></tr>
    <tr><td><code>people</code></td><td>None</td><td>Optional appearance id from <code>data/people/*.json</code>. See <a href="#people">Custom People</a>.</td></tr>
  </tbody>
</table>
<h3>In a script</h3>
<pre><code>on native_met(e) {
  e.people.setAttitude(e.people.attitude + 10)
}</code></pre>
<p><code>galaxy.natives</code> lists them all. <code>native_met</code> comes when the empire finds a people, and <code>native_changed</code> when they enter a new age or become something else to the empire. Both have <code>e.people</code>.</p>
<table>
  <thead><tr><th>A people has</th><th>Meaning</th></tr></thead>
  <tbody>
    <tr><td><code>id</code> <code>name</code> <code>species</code> <code>native</code> <code>system</code> <code>world</code></td><td><code>native</code> is the id of your file, or <code>null</code> if the game made them up.</td></tr>
    <tr><td><code>met</code></td><td>Whether the empire knows of them.</td></tr>
    <tr><td><code>population</code> <code>age</code> <code>ageName</code> <code>attitude</code></td><td>As in the file. <code>age</code> is a number, <code>ageName</code> its name.</td></tr>
    <tr><td><code>unrest</code></td><td>0 to 1 while they are ruled by force. At 1 they rise up.</td></tr>
    <tr><td><code>relation</code></td><td><code>neutral</code> <code>studied</code> <code>trading</code> <code>allied</code> <code>subjugated</code> <code>joined</code>, or <code>ruled_by_others</code> in Versus.</td></tr>
    <tr><td><code>setPopulation(n)</code> <code>setAge(n)</code> <code>setAttitude(n)</code> <code>setUnrest(n)</code></td><td>Change those values.</td></tr>
    <tr><td><code>setRelation(name)</code></td><td>Changes the relation without asking or charging anyone. True if it is now as asked. Only the game sets <code>ruled_by_others</code>.</td></tr>
  </tbody>
</table>
<h3>From Java</h3>
<p><code>GalaxyHandle.natives()</code> gives a <code>NativeHandle</code> for each, with the same values. The events are <code>SimulationEvents.NativesMetEvent</code> and <code>NativesChangedEvent</code>.</p>
<pre><code>ctx.events().subscribe(SimulationEvents.NativesMetEvent.class, e -&gt; {
    if (e.people.age() &lt; 1) e.people.setAttitude(50);
});</code></pre>
<h3>Turning them off</h3>
<p>A <a href="#registry-gamemodes">game mode</a> does it with <code>"rules": { "off": ["natives"] }</code>, and a server with <code>galaxy.native_peoples: false</code> in <a href="#server-amp"><code>settings.yml</code></a>.</p>
<h3>Planet map</h3>
<p>A flat map of a world that wraps around from east to west. Buildings stand exactly where the player puts them, and are seen at the same spot from space. Up to <code>0.8.8c8.8</code> only mods open it: without one, players see no button. Later games have a globe of each world with a button of its own, and the flat map is a view of that.</p>
<p>Open it from Java with <code>ui.openPlanetMap("Kepler b")</code>, or from a script with <code>screens.planetMap("Kepler b")</code>. Without a name (<code>null</code> in Java) it opens the homeworld. Later games also open <a href="#cities-and-family">the globe, a city or a building</a>.</p>
<h3>A building on the map</h3>
<p>Give a file in <code>data/buildings/</code> a <code>map</code> block, and the player places it.</p>
<pre><code>{
  "id": "example_ages:monument",
  "name": "Monument",
  "description": "It stays on the planet in the space ages, and lifts structurals by 2%.",
  "costs": { "solarsim:structurals": 60 },
  "requiredTech": "example_ages:casting",
  "map": {
    "ground": ["home"],
    "shape": "obelisk",
    "size": 2.4,
    "limit": 1,
    "age": "example_ages:bronze",
    "home": { "stability": 6 },
    "legacy": { "STRUCTURALS_INCOME_MULT": 1.02 }
  }
}</code></pre>
<table>
  <thead><tr><th>Field of <code>map</code></th><th>Default</th><th>Meaning</th></tr></thead>
  <tbody>
    <tr><td><code>ground</code></td><td><code>["home"]</code></td><td>Where it can stand: <code>land</code> <code>ocean</code> <code>rock</code> <code>coast</code> (land beside the sea), or <code>home</code>, wherever its people live.</td></tr>
    <tr><td><code>settlement</code></td><td><code>false</code></td><td>People live in it. It holds the land around it, and grows from a camp to a city with its level.</td></tr>
    <tr><td><code>needs</code></td><td>None</td><td>A deposit the region must have: <code>game</code> <code>fish</code> <code>fertile</code> <code>clay</code> <code>stone</code> <code>copper</code> <code>tin</code> <code>iron</code> <code>gold</code> <code>horses</code> <code>coal</code> <code>oil</code>.</td></tr>
    <tr><td><code>limit</code></td><td><code>0</code></td><td>How many a civilization can have. 0 is any number.</td></tr>
    <tr><td><code>spacing</code></td><td><code>2</code></td><td>How far it stays from others, in degrees, 0.2 to 60.</td></tr>
    <tr><td><code>group</code></td><td>None</td><td>Only one building of a group can ever be built, such as one of four kinds of pyramid.</td></tr>
    <tr><td><code>size</code></td><td><code>1</code></td><td>How large it is drawn, 0.25 to 6. A wonder is about 3.</td></tr>
    <tr><td><code>shape</code></td><td><code>house</code></td><td>How it is drawn if it has no icon: <code>house</code> <code>hut</code> <code>field</code> <code>mine</code> <code>smith</code> <code>temple</code> <code>tower</code> <code>wall</code> <code>harbor</code> <code>factory</code> <code>school</code> <code>market</code> <code>pyramid</code> <code>steps</code> <code>ziggurat</code> <code>steep</code> <code>dome</code> <code>obelisk</code> <code>circle</code> <code>mill</code> <code>station</code> <code>palace</code>.</td></tr>
    <tr><td><code>age</code> <code>lastAge</code></td><td>None</td><td>From this age on, and not begun after that one.</td></tr>
    <tr><td><code>workers</code></td><td><code>0</code></td><td>How many people it needs, in the units of the game mode's <code>home</code> block.</td></tr>
    <tr><td><code>home</code></td><td>None</td><td>What it makes before space travel. See <a href="#ages-atlas-and-official-addons">life at home</a>.</td></tr>
    <tr><td><code>legacy</code></td><td>None</td><td><a href="#simulation"><code>ModifierKey</code></a> multipliers that stay in the space ages, 0.9 to 1.1 each.</td></tr>
    <tr><td><code>district</code></td><td>By <code>shape</code></td><td>The part of a city it stands in: <code>homes</code>, <code>trade</code>, <code>industry</code>, <code>farming</code>, <code>learning</code> or <code>parks</code>. It changes where players find it, not what it makes.</td></tr>
    <tr><td><code>interior</code></td><td>By <code>shape</code></td><td>What is seen inside when the building opens in a city: a name from the list below, or a room of your own.</td></tr>
  </tbody>
</table>
<h3><code>interior</code>: what is inside</h3>
<div class="callout"><strong>Needs a game version with cities.</strong> Earlier ones refuse a mod that has it. Without it nothing has to change: the game picks rooms that go with the <code>shape</code>.</div>
<p>Players can go into a city and tap a building to open its front. The people inside sleep, work, learn and visit by the time of day. A name chooses one of the game's interiors, furnished for the age and the kind of world:</p>
<p><code>home</code> <code>workshop</code> <code>market</code> <code>school</code> <code>clinic</code> <code>temple</code> <code>hall</code> <code>farm</code> <code>harbor</code> <code>factory</code> <code>laboratory</code> <code>storehouse</code> <code>mine</code> <code>mill</code> <code>barracks</code> <code>palace</code> <code>tomb</code> <code>shrine</code> <code>theater</code> <code>gardens</code> <code>cave</code> <code>library</code> <code>observatory</code> <code>station</code> <code>power</code> <code>lighthouse</code> <code>launch</code> <code>hut</code> <code>monument</code></p>
<p>With one of the first twelve, up to <code>storehouse</code>, the building also stands in the streets as a building of that kind. The others keep the look of its <code>shape</code>. <code>monument</code> has no inside: people stand around it.</p>
<p>A building without <code>map</code> belongs to its whole colony, and stands in that colony's first city. Its inside follows what it makes each day: a factory for goods, or when it uses up goods to earn credits, and otherwise a farm for food, a market for credits, a laboratory for science, or a hall.</p>
<pre><code>"map": { "shape": "dome", "interior": "observatory" }</code></pre>
<p>For a room of your own, draw it with the shapes of <a href="#people">Custom People</a>, in the same units. The floor is at <code>y = 0</code>, a grown person is about 20 tall, and the room reaches from -40 to 40 in <code>x</code> and up to -34 in <code>y</code>. It is the first room of the building, and <code>rooms</code> says what the others are.</p>
<pre><code>"interior": {
  "rooms": "temple",
  "wall": "#8C7A5C",
  "floor": "#5E5240",
  "shapes": [
    { "polygon": [-3,-3, -2,-24, 0,-28, 2,-24, 3,-3], "color": "#C8854A" },
    { "glow": [0,-24,9], "color": "#FFD890", "alpha": 0.6, "unlit": true }
  ],
  "front": [ { "polygon": [-26,0, -26,-9, -10,-9, -10,0], "color": "#8A5C38" } ],
  "people": [
    { "x": -18, "as": "worker", "item": "book" },
    { "x": 16, "left": true, "as": "visitor" }
  ]
}</code></pre>
<table>
  <thead><tr><th>Field</th><th>Meaning</th></tr></thead>
  <tbody>
    <tr><td><code>rooms</code></td><td>The game's rooms for the rest of the building, by a name from the list above.</td></tr>
    <tr><td><code>wall</code> <code>floor</code></td><td>Colors of the room. Without them, those of the age.</td></tr>
    <tr><td><code>shapes</code></td><td>What stands in it, from back to front, behind the people. Up to 128 shapes together with <code>front</code>. Colors are <code>#RRGGBB</code>, <code>leather</code>, <code>metal</code>, <code>metal2</code>, <code>accent</code>, <code>ink</code>, <code>white</code> or <code>glow</code>.</td></tr>
    <tr><td><code>front</code></td><td>What stands before the people, such as a counter.</td></tr>
    <tr><td><code>people</code></td><td>Up to 6 places. <code>x</code> is -36 to 36 and <code>left</code> the way they look. <code>as</code> is <code>worker</code> (there for the working day), <code>visitor</code> (comes and goes) or <code>pupil</code> (a child). <code>item</code> is one of those of Custom People. A place stays empty when the next one is too close for the bodies of a people.</td></tr>
  </tbody>
</table>`,
  },
  {
    id: "ages-atlas-and-official-addons",
    group: "Content Registries & JSON",
    title: "Ages Before Space & Tree Looks (data/ages, choices, atlas)",
    summary: "Begin a game long before the first rocket, with ages, governments and countries, and give the technology tree a look of its own.",
    body: `
<div class="callout"><strong>Requires <code>0.8.8c8.7-snapshot6</code>.</strong> The <a href="https://github.com/SolarSimCiv/SolarSim-sdk/tree/main/examples/example-ages">example-ages</a> mod has all of this in a few small files. SolarSim: Groundwork is a full game made with it.</div>
<h3>Ages before space</h3>
<p>A game mode can begin on one planet, long before the first rocket. The space game waits at day 0 while settlements, food, knowledge, plagues, revolutions and other countries run on a clock of their own. After the last age, the usual game begins. In snapshot6 this is for one player.</p>
<p><strong>From snapshot7, also in multiplayer:</strong></p>
<ul>
  <li><strong>Co-op:</strong> everyone leads the same people, and any player can place buildings, research, choose and deal with other countries. On a dedicated server, time waits while nobody is connected.</li>
  <li><strong>Versus:</strong> each player leads a people of their own, on their own world, and reaches space when that people is ready. Whoever joins later also begins in the first age. A people waits while its player is away.</li>
  <li>The galaxy's days begin with the first player in space. Nobody can declare war on a people that isn't there yet.</li>
  <li>The host or server runs the ages and checks every action. Set <code>galaxy.scenario</code> to the mode's id to start a server this way.</li>
</ul>
<h3><code>data/ages/hearth.json</code></h3>
<pre><code>{
  "id": "example_ages:hearth",
  "name": "Hearth Age",
  "description": "One fire, one camp, and a field to plant.",
  "from": -8000,
  "to": -3000,
  "minutes": 6,
  "sky": "#2A1C14",
  "accent": "#E0A060",
  "goals": [
    { "type": "tech", "target": "example_ages:farming" },
    { "type": "building", "target": "example_ages:farm", "amount": 1 },
    { "type": "people", "amount": 8 }
  ]
}</code></pre>
<table>
  <thead><tr><th>Field</th><th>Default</th><th>Meaning</th></tr></thead>
  <tbody>
    <tr><td><code>id</code> <code>name</code></td><td>Needed</td><td>A <code>description</code> of up to 600 characters is optional.</td></tr>
    <tr><td><code>from</code> <code>to</code></td><td>Needed</td><td>Years, negative before year 1. <code>to</code> must be later than <code>from</code>. The calendar slows down as it nears <code>to</code>, and never passes it.</td></tr>
    <tr><td><code>minutes</code></td><td><code>30</code></td><td>About how long the age takes at normal speed. This only sets the pace of the calendar.</td></tr>
    <tr><td><code>goals</code></td><td>None</td><td>Up to 8. The age is over when all are met, never by the date alone.</td></tr>
    <tr><td><code>sky</code> <code>accent</code></td><td>Dark blue, orange</td><td>Colors of its screens.</td></tr>
  </tbody>
</table>
<p>Goals take the <a href="#registry-gamemodes">conditions of game modes</a>, and these:</p>
<table>
  <thead><tr><th>Goal</th><th>Met when</th></tr></thead>
  <tbody>
    <tr><td><code>people</code> <code>regions</code> <code>stability</code> <code>health</code></td><td>There are at least <code>amount</code>.</td></tr>
    <tr><td><code>building</code></td><td><code>amount</code> of the building <code>target</code> stand. A group's name counts all of that group.</td></tr>
    <tr><td><code>age</code></td><td>The age <code>target</code> is the present one.</td></tr>
    <tr><td><code>choice</code></td><td><code>target</code> is chosen. A group's name means any choice of that group.</td></tr>
    <tr><td><code>country_war</code></td><td>The player is at war with another country.</td></tr>
    <tr><td><code>tribe_met</code> <code>tribe_unmet</code></td><td>The player has met at least <code>amount</code> of the other tribes, or that many are still to be met. 1 without an amount.</td></tr>
    <tr><td><code>tribe_behind</code></td><td>A tribe they have met could learn from them: it isn't in the player's age, and doesn't dislike them.</td></tr>
  </tbody>
</table>
<p>A technology can name an <code>age</code> too, and is then part of it. For events and quests, use the <code>age</code> condition. A new age sends the event <code>age_began</code> to scripts, with <code>e.age</code>, and <code>SimulationEvents.AgeBeganEvent</code> to Java. The age is <code>solarsim:planetary</code> once the ages are over.</p>
<h3>The game mode</h3>
<p>The <code>home</code> block of a file in <code>data/gamemodes/</code> starts it all:</p>
<pre><code>{
  "id": "example_ages:two_ages",
  "name": "Two Ages",
  "description": "Begin with one camp, learn to farm, and raise a monument. Then the usual game begins.",
  "home": {
    "ages": ["example_ages:hearth", "example_ages:bronze"],
    "people": 4,
    "food": 45,
    "materials": 30,
    "countries": {
      "from": "example_ages:bronze",
      "least": 2,
      "most": 3,
      "names": ["Arda", "Belmar", "Corvane", "Dessa"]
    },
    "words": {
      "ocean": {
        "stage1": "Reef camp",
        "stage2": "Reef village",
        "farm": "Kelp Farm",
        "farming": "Kelp Farming"
      }
    }
  }
}</code></pre>
<table>
  <thead><tr><th>Field of <code>home</code></th><th>Default</th><th>Meaning</th></tr></thead>
  <tbody>
    <tr><td><code>ages</code></td><td>Needed</td><td>1 to 24 ages, in order.</td></tr>
    <tr><td><code>people</code> <code>food</code> <code>materials</code></td><td><code>3</code>, <code>40</code>, <code>20</code></td><td>What there is at first. One of <code>people</code> is a family in the first age and a city district in the last.</td></tr>
    <tr><td><code>countries</code></td><td>None</td><td>Other countries: the age they appear <code>from</code>, the <code>least</code> and <code>most</code> there can be (up to 12), and their <code>names</code>.</td></tr>
    <tr><td><code>tribes</code></td><td>None</td><td>Other tribes nearby: how many (<code>count</code>, up to 6) and their <code>names</code>. See Other tribes, below.</td></tr>
    <tr><td><code>zones</code></td><td>Never</td><td>The age from which players can zone their settlements. See Zoning, below.</td></tr>
    <tr><td><code>family</code></td><td>None</td><td>Those who lead the people grow old, and their children follow them. See The family, below.</td></tr>
    <tr><td><code>words</code></td><td>None</td><td>Other names for technologies, buildings and choices, by species id, or <code>ocean</code> <code>land</code> <code>rock</code> for all others who live there. <code>stage1</code> to <code>stage5</code> name a settlement as it grows.</td></tr>
  </tbody>
</table>
<h3>Life at home</h3>
<p>Buildings, technologies and choices change life before space travel with a <code>home</code> block. The keys are <code>food</code> <code>materials</code> <code>wealth</code> <code>knowledge</code> <code>growth</code> <code>stability</code> <code>health</code> <code>housing</code> <code>defense</code>.</p>
<table>
  <thead><tr><th>Key</th><th>In a building</th><th>In a technology or choice</th></tr></thead>
  <tbody>
    <tr><td><code>food</code> <code>materials</code> <code>wealth</code> <code>knowledge</code> <code>growth</code></td><td>Amount each second at normal speed</td><td>A share: <code>0.1</code> is 10% more</td></tr>
    <tr><td><code>stability</code> <code>health</code></td><td>Points</td><td>Points</td></tr>
    <tr><td><code>housing</code> <code>defense</code></td><td>Points</td><td>Percent: <code>10</code> is 10% more</td></tr>
  </tbody>
</table>
<h3><code>data/choices/chief.json</code></h3>
<p>A government, a belief, or whatever you like. A civilization has at most one of each <code>group</code>. When people overthrow their rulers, <code>government</code> is what has to change.</p>
<pre><code>{
  "id": "example_ages:chief",
  "group": "government",
  "name": "Chief",
  "description": "One voice, quick work.",
  "age": "example_ages:bronze",
  "home": { "materials": 0.1, "stability": -2 },
  "legacy": { "CRAFT_SPEED_MULT": 1.02 }
}</code></pre>
<p>It can also have a <code>lastAge</code>, and a technology it <code>requires</code>. <code>legacy</code> stays in the space ages: <a href="#simulation"><code>ModifierKey</code></a> multipliers, 0.9 to 1.1 each.</p>
<h3>Effects of events and quests</h3>
<p>Before space travel, <a href="#registry-quests">effects</a> can also be:</p>
<table>
  <thead><tr><th>Effect</th><th>What it does</th></tr></thead>
  <tbody>
    <tr><td><code>people</code></td><td>Adds a share of the people: <code>-0.1</code> takes 10%.</td></tr>
    <tr><td><code>stability</code> <code>health</code></td><td>Adds points.</td></tr>
    <tr><td><code>plague</code></td><td>A plague comes, as strong as <code>amount</code>.</td></tr>
    <tr><td><code>revolution</code></td><td>The people rise up.</td></tr>
    <tr><td><code>country_war</code></td><td>Another country attacks.</td></tr>
    <tr><td><code>country_attitude</code></td><td>Every country thinks better or worse of the player by <code>amount</code>.</td></tr>
    <tr><td><code>choose</code></td><td>Makes the choice <code>target</code>.</td></tr>
    <tr><td><code>meet_tribe</code></td><td>Makes contact with the nearest tribe the player hasn't met.</td></tr>
    <tr><td><code>tribe_attitude</code></td><td>The tribe an event is about thinks better or worse of the player by <code>amount</code>. In quests, every tribe they have met.</td></tr>
    <tr><td><code>share_ages</code></td><td>The tribe an event is about enters the player's age, and goes from age to age with them.</td></tr>
    <tr><td><code>tech_hint</code></td><td>Someone shows the player a technology, which then costs the share <code>amount</code> less: <code>0.4</code> is 40%, from <code>0.05</code> to <code>0.9</code>. It is <code>target</code>, or without one, or if they have it already, one they could research now.</td></tr>
  </tbody>
</table>
<h3>Zoning</h3>

<p>With <code>"zones": "mymod:bronze"</code> in the <code>home</code> block, players can go into a settlement from that age on and decide what each of its blocks is for. Homes give room for people, Trade wealth, Industry materials, Farming food, Learning knowledge, and Parks stability and health. A settlement nobody zoned is balanced, and a balanced one changes no number: leaning one way gives some of one thing and takes as much from the others, 10% at the very most. So your ages need no new balance.</p>

<h3>The family</h3>
<p><em>Games up to <code>0.8.8c8.8</code> refuse files that use it.</em></p>
<p>Without a <code>family</code>, the commander the player made leads through all ages. With one, that commander founds a family. A new head takes over <code>heirsPerAge</code> times in each age (1 to 20, usually 5), and looks like both parents. The player picks each partner among three, or leaves it to the family; once tribes and countries are known, some of them come from there. The towns slowly fill with descendants. All of this is about looks: a family changes no number by itself, but events can.</p>
<pre><code>"family": {
  "heirsPerAge": 5,
  "names": {
    "land": ["Aru", "Bren", "Ciro"],
    "ocean": ["Brine", "Coral", "Dulse"]
  }
}</code></pre>
<p><code>names</code> go by species id, <code>ocean</code>, <code>land</code> or <code>rock</code>, like <code>words</code>. Without them the game makes names up.</p>
<p>An event with <code>"spawn": { "on": "heir" }</code> can come up when a new head has just taken over. Texts of events and quests can say <code>{commander}</code>, <code>{partner}</code> and <code>{heir}</code>.</p>
<p>Java and scripts can read the family, choose for it and hear of births, weddings and new heads: see <a href="#cities-and-family">Cities, the Commander &amp; the Family</a>.</p>
<p>Reaching space ends every quest that still waits for something only the ages have, such as a new generation, a tribe, or a technology or building of an age. A stage with <code>days</code> or choices goes on.</p>
<table>
  <thead><tr><th>Condition</th><th>Holds when</th></tr></thead>
  <tbody>
    <tr><td><code>generation</code></td><td>At least <code>amount</code> heads have led, the founder being the first.</td></tr>
    <tr><td><code>heirs</code></td><td>The head has at least <code>amount</code> children.</td></tr>
    <tr><td><code>partner</code> <code>no_partner</code></td><td>The head has a partner, or has none.</td></tr>
    <tr><td><code>partner_tribe</code> <code>partner_country</code></td><td>The partner comes from another tribe, or another country.</td></tr>
  </tbody>
</table>
<table>
  <thead><tr><th>Effect</th><th>What it does</th></tr></thead>
  <tbody>
    <tr><td><code>heir</code></td><td>A child is born to the head, if there is a partner. There can be up to four.</td></tr>
    <tr><td><code>suitor</code></td><td>Someone would like to be the head's partner: from the tribe the event is about, or from any tribe or country on good terms.</td></tr>
    <tr><td><code>wedding</code></td><td>The latest suitor becomes the partner.</td></tr>
    <tr><td><code>change_heir</code></td><td>Another of the children is to follow the head.</td></tr>
    <tr><td><code>succession</code></td><td>The head steps down, and the heir leads from now on.</td></tr>
  </tbody>
</table>

<h3>Other tribes</h3>
<p><em>From <code>0.8.8c8.7-snapshot8</code>. Games up to <code>0.8.8c8.7-snapshot7</code> refuse files that use it.</em></p>
<p>Give the <code>home</code> block <code>"tribes": { "count": 3, "names": ["River Folk", "Salt Folk", "Red Hand"] }</code>, and other tribes live a little way from where the player begins. They stay hidden until there is contact: the player's land reaches theirs, or an event has the effect <code>meet_tribe</code>. From then on they show on the planet map and from space just as native peoples do on other worlds, and the player can trade with them, ally with them and send gifts. Nobody can take their land.</p>
<p>A tribe lives one age behind the player until an event with the condition <code>tribe_behind</code> has it ask to learn, and the player agrees with <code>share_ages</code>. An event is about one tribe: its texts can say <code>{tribe}</code> for the name.</p>
<pre><code>{
  "id": "example_ages:they_ask",
  "title": "The {tribe} Ask to Learn",
  "body": "Their elders have come a long way.",
  "spawn": { "on": "day", "chance": 0.006, "repeatEvery": 400, "conditions": [{ "type": "tribe_behind" }] },
  "choices": [
    {
      "label": "Teach them",
      "outcomeText": "They show you something in return.",
      "effects": [{ "type": "share_ages" }, { "type": "tech_hint", "amount": 0.4 }]
    },
    {
      "label": "Show them your spears",
      "outcomeText": "They leave.",
      "requires": "example_ages:spears",
      "effects": [{ "type": "tribe_attitude", "amount": -25 }]
    }
  ]
}</code></pre>
<h3>When your mod opens</h3>
<p>Before space travel, other mods stay closed until their time comes. That is the earliest age their technologies ask for, or the Planetary Age. Say it yourself with <code>startsAt</code> in <code>mod.json</code>. Species can always be chosen.</p>
<h3>Technology tree looks: <code>data/atlas/*.json</code></h3>
<p>Shows your technologies in the Technology Atlas as something other than a galaxy.</p>
<pre><code>{
  "id": "example_ages:two_ages",
  "name": "Two Ages",
  "layout": "timeline",
  "parts": [
    {
      "name": "Hearth Age",
      "age": "example_ages:hearth",
      "top": "#4A3324",
      "bottom": "#241710",
      "pattern": "cave",
      "ink": "#60E8B080",
      "shape": "circle",
      "fill": "#8A5A38",
      "edge": "#E0A060",
      "line": "curved",
      "lineColor": "#C09070"
    },
    {
      "name": "Bronze Age",
      "age": "example_ages:bronze",
      "top": "#5A4418",
      "bottom": "#2A1E0A",
      "pattern": "bronze",
      "ink": "#58FFE0A0",
      "shape": "custom",
      "outline": [0, -1, 0.9, -0.3, 0.6, 0.9, -0.6, 0.9, -0.9, -0.3],
      "fill": "#A07830",
      "edge": "#F0C870",
      "line": "stepped",
      "lineColor": "#E0C080",
      "dashed": true
    }
  ]
}</code></pre>
<table>
  <thead><tr><th>Field</th><th>Default</th><th>Meaning</th></tr></thead>
  <tbody>
    <tr><td><code>layout</code></td><td><code>timeline</code></td><td><code>timeline</code> (left to right), <code>rings</code> (around a middle), <code>tree</code> (from the bottom up) or <code>custom</code>.</td></tr>
    <tr><td><code>places</code></td><td>None</td><td><code>{ "mymod:fire": [0, 2] }</code>: x and y of single technologies, one step apart being 1. For <code>custom</code>, place them all.</td></tr>
    <tr><td><code>parts</code></td><td>Needed</td><td>1 to 24 parts, in order. A technology belongs to the first part that names it or its age, or else to the last.</td></tr>
  </tbody>
</table>
<table>
  <thead><tr><th>Field of a part</th><th>Default</th><th>Meaning</th></tr></thead>
  <tbody>
    <tr><td><code>name</code> <code>age</code> <code>techs</code></td><td>None</td><td>Its title, and the technologies in it: those of an <code>age</code>, a list of <code>techs</code>, or both.</td></tr>
    <tr><td><code>top</code> <code>bottom</code></td><td>Dark blue, near black</td><td>Background colors, from the top down.</td></tr>
    <tr><td><code>pattern</code> <code>ink</code></td><td><code>none</code>, faint white</td><td>What is drawn over them, and its color: <code>cave</code> <code>clay</code> <code>bronze</code> <code>papyrus</code> <code>manuscript</code> <code>engraving</code> <code>blueprint</code> <code>stars</code> <code>grid</code> <code>waves</code>.</td></tr>
    <tr><td><code>shape</code></td><td><code>circle</code></td><td>Of a technology: <code>circle</code> <code>square</code> <code>hexagon</code> <code>shield</code> <code>arch</code> <code>gear</code> <code>tablet</code> <code>diamond</code> <code>custom</code>.</td></tr>
    <tr><td><code>outline</code></td><td>None</td><td>For the shape <code>custom</code> only: 3 to 64 points as x, y pairs. The shape's edges are at -1 and 1.</td></tr>
    <tr><td><code>fill</code> <code>edge</code></td><td>Blue, white</td><td>Colors of a technology that is known, and of its edge.</td></tr>
    <tr><td><code>line</code> <code>lineColor</code> <code>dashed</code></td><td><code>curved</code>, faint white, <code>false</code></td><td>How technologies are joined: <code>curved</code> <code>straight</code> <code>stepped</code>.</td></tr>
    <tr><td><code>art</code></td><td>None</td><td>Up to 64 more shapes on the background, written like <a href="#visuals">icons made of shapes</a>. Their middle is the middle of the part.</td></tr>
  </tbody>
</table>
<p>Colors are <code>#RRGGBB</code>, or <code>#AARRGGBB</code> to let some of the background through.</p>
<h3>Official add-ons and source code</h3>
<p>SolarSim: Antimatter Frontier and SolarSim: Groundwork are official add-ons: normal <code>.ssmod</code> files with a badge on the mods site. Only the site's staff can give the badge, and uploads or tags can't claim it. Any mod's release can have its source code beside it. See <a href="#mods-api">Publishing</a>.</p>`,
  },
  {
    id: "registry-overrides",
    group: "Content Registries & JSON",
    title: "Vanilla Overrides (data/overrides/**/*.json)",
    summary: "Propose changes to vanilla costs, buildings, output, trade and species, and approve them per save or per server.",
    body: `
<div class="callout"><strong>Requires <code>0.8.8c8.7-snapshot1</code> or later.</strong> The folders <a href="#registry-overrides">added in snapshot2</a>, further down, need <code>0.8.8c8.7-snapshot2</code>. Set <code>minGameVersion</code> to match. This format is experimental and may change before SDK 0.2.0.</div>
<p>An override file is only a proposal. It does nothing until the save owner or server operator approves it. Each file changes one vanilla target.</p>
<h3>Cost overrides</h3>
<pre><code>// data/overrides/craft/station.json
{ "target": "solarsim:station", "buildCosts": { "solarsim:credits": 12 } }

// data/overrides/tech/habitat_domes.json
{ "target": "solarsim:habitat_domes", "scienceCost": 42 }</code></pre>
<p>Remove the <code>//</code> lines from real files. Craft costs accept credits, food, structurals, volatiles and exotics; any you leave out keep their normal cost. All costs must be from 0 to 1,000,000,000. A technology ID is its English name in lowercase with underscores.</p>
<p>Craft targets: <code>station</code>, <code>survey</code>, <code>lab</code>, <code>relay</code>, <code>harvester</code>, <code>solar_mirror</code>, <code>ring_habitat</code>, <code>terraformer</code>, <code>dyson_collector</code>, <code>ascension_gate</code>, <code>starship</code>, <code>hyperspectral_imager</code>, <code>orbital_imager</code>, <code>ring_surveyor</code>, <code>subsurface_radar</code>, <code>starbase</code>, <code>defense_platform</code> (all in the <code>solarsim:</code> namespace).</p>
<h3>Property overrides</h3>
<pre><code>{
  "target": "solarsim:farm",
  "properties": { "creditsPerLevel": 20, "outputMultiplier": 1.5 }
}</code></pre>
<table><thead><tr><th>Folder</th><th>Targets</th><th>Properties</th><th>Range</th></tr></thead><tbody>
<tr><td><code>overrides/building/</code></td><td><code>solarsim:farm</code>, <code>solarsim:mine</code></td><td><code>creditsPerLevel</code>, <code>structuralsPerLevel</code></td><td>0 to 1,000,000,000</td></tr>
<tr><td><code>overrides/building/</code></td><td><code>solarsim:farm</code>, <code>solarsim:mine</code></td><td><code>outputMultiplier</code>, <code>upkeepMultiplier</code></td><td>0 to 100</td></tr>
<tr><td><code>overrides/resource/</code></td><td>Any vanilla resource</td><td><code>colonyOutputMultiplier</code></td><td>0 to 100</td></tr>
<tr><td><code>overrides/economy/</code></td><td><code>solarsim:food</code>, <code>structurals</code>, <code>volatiles</code>, <code>exotics</code></td><td><code>tradeMultiplier</code></td><td>0.01 to 100</td></tr>
<tr><td><code>overrides/species/</code></td><td><code>solarsim:aquatic</code>, <code>terrestrial</code>, <code>robotic</code></td><td><code>oceanFit</code>, <code>landFit</code>, <code>rockFit</code>, and <code>world_</code> plus <code>rocky</code>, <code>desert</code>, <code>ocean</code>, <code>terran</code>, <code>ice</code>, <code>lava</code>, <code>toxic</code>, <code>gas</code>, <code>ice_giant</code>, <code>comet</code> or <code>bio</code></td><td>0 to 1</td></tr>
</tbody></table>
<p>An unknown target or property, or a value out of range, stops the whole mod from loading.</p>
<h3>Added in snapshot2</h3>
<div class="callout"><strong>Requires <code>0.8.8c8.7-snapshot2</code>.</strong> Snapshot1 ignores these folders. The format is experimental and may change before SDK 0.2.0.</div>
<table><thead><tr><th>Folder</th><th>Targets</th><th>Properties</th><th>Range</th></tr></thead><tbody>
<tr><td><code>overrides/spacecraft/</code></td><td>Any craft target listed above</td><td><code>upkeepPerDay</code></td><td>0 to 1,000,000</td></tr>
<tr><td><code>overrides/spacecraft/</code></td><td>Any craft target listed above</td><td><code>launchMass</code> (sets launch fuel)</td><td>0.01 to 1,000</td></tr>
<tr><td><code>overrides/payload/</code></td><td><code>solarsim:mining_rig</code>, <code>settlement_pod</code>, <code>spaceport</code>, <code>telescope_base</code></td><td><code>creditsCost</code>, <code>foodCost</code>, <code>structuralsCost</code>, <code>volatilesCost</code>, <code>exoticsCost</code></td><td>0 to 1,000,000,000</td></tr>
<tr><td><code>overrides/payload/</code></td><td><code>solarsim:telescope_base</code></td><td><code>sciencePerDay</code>, <code>upkeepPerDay</code></td><td>0 to 1,000,000</td></tr>
<tr><td><code>overrides/operation/</code></td><td><code>solarsim:magma_tap</code>, <code>ice_core_drill</code>, <code>deuterium_skimmer</code>, <code>helium_3_scoop</code>, <code>chem_refinery</code>, <code>ring_miner</code>, <code>deep_core_bore</code></td><td><code>creditsCost</code>, <code>foodCost</code>, <code>structuralsCost</code>, <code>volatilesCost</code>, <code>exoticsCost</code> (level 1; each level doubles it)</td><td>0 to 1,000,000,000</td></tr>
<tr><td><code>overrides/operation/</code></td><td>Same as above</td><td><code>creditsPerDay</code>, <code>foodPerDay</code>, <code>structuralsPerDay</code>, <code>volatilesPerDay</code>, <code>exoticsPerDay</code>, <code>sciencePerDay</code>, <code>upkeepPerLevel</code></td><td>0 to 1,000,000</td></tr>
<tr><td><code>overrides/warship/</code></td><td><code>solarsim:warship</code></td><td><code>creditsCost</code>, <code>structuralsCost</code>, <code>volatilesCost</code> (before weapon choice)</td><td>0 to 1,000,000,000</td></tr>
<tr><td><code>overrides/warship/</code></td><td><code>solarsim:warship</code></td><td><code>creditsPerDay</code>, <code>volatilesPerDay</code> (upkeep)</td><td>0 to 1,000,000</td></tr>
<tr><td><code>overrides/diplomacy/</code></td><td><code>solarsim:relations</code></td><td><code>giftCredits</code>, <code>chartsCredits</code>, <code>instituteCredits</code>, <code>instituteStructurals</code></td><td>0 to 1,000,000,000</td></tr>
<tr><td><code>overrides/diplomacy/</code></td><td><code>solarsim:relations</code></td><td><code>instituteResearchBonus</code> (0.08 is 8%)</td><td>0 to 10</td></tr>
<tr><td><code>overrides/npc/</code></td><td><code>solarsim:rivals</code></td><td><code>growthPerDay</code></td><td>0 to 0.1</td></tr>
<tr><td><code>overrides/npc/</code></td><td><code>solarsim:rivals</code></td><td><code>homePopulation</code>, <code>settlerPopulation</code> (millions)</td><td>1 to 1,000,000; 1 to 100,000</td></tr>
<tr><td><code>overrides/npc/</code></td><td><code>solarsim:rivals</code></td><td><code>progressMultiplier</code>, <code>fleetMultiplier</code>, <code>warChanceMultiplier</code></td><td>0 to 100</td></tr>
<tr><td><code>overrides/npc/</code></td><td><code>solarsim:rivals</code></td><td><code>expansionIntervalMultiplier</code></td><td>0.1 to 100</td></tr>
<tr><td><code>overrides/npc/</code></td><td><code>solarsim:rivals</code></td><td><code>maxWorldsBase</code>, <code>maxWorldsPerAge</code></td><td>0 to 100; 0 to 20</td></tr>
<tr><td><code>overrides/npc/</code></td><td><code>solarsim:pirates</code></td><td><code>firstDay</code>, <code>launchIntervalDays</code></td><td>0 to 1,000,000; 1 to 10,000</td></tr>
<tr><td><code>overrides/npc/</code></td><td><code>solarsim:pirates</code></td><td><code>maxRaiders</code>, <code>baseDefense</code></td><td>0 to 20; 0.1 to 10,000</td></tr>
<tr><td><code>overrides/npc/</code></td><td><code>solarsim:pirates</code></td><td><code>raiderBounty</code>, <code>baseBounty</code></td><td>0 to 1,000,000,000</td></tr>
<tr><td><code>overrides/spacecraft/</code></td><td>Any craft target that needs research</td><td><code>requiresResearch</code> (below 0.5 unlocks it from the start)</td><td>0 to 1</td></tr>
<tr><td><code>overrides/spacecraft</code>, <code>payload/</code></td><td>Same targets as above</td><td><code>ironMaterial</code>, <code>titaniumMaterial</code>, <code>silicatesMaterial</code>, <code>rareMetalsMaterial</code>, <code>waterMaterial</code>, <code>helium3Material</code></td><td>0 to 1,000,000,000</td></tr>
<tr><td><code>overrides/vessel/</code></td><td><code>solarsim:freighter</code>, <code>tanker</code>, <code>miner</code>, <code>escort</code></td><td><code>creditsCost</code>, <code>foodCost</code>, <code>structuralsCost</code>, <code>volatilesCost</code>, <code>exoticsCost</code>; the six material properties</td><td>0 to 1,000,000,000</td></tr>
<tr><td><code>overrides/vessel/</code></td><td>Same as above</td><td><code>mass</code></td><td>0.01 to 1,000</td></tr>
<tr><td><code>overrides/hull/</code></td><td><code>solarsim:iron_hull</code>, <code>titanium_hull</code>, <code>composite_hull</code>, <code>rare_metal_hull</code></td><td><code>cargoMultiplier</code>, <code>toughness</code>, <code>massMultiplier</code></td><td>0.01 to 100</td></tr>
<tr><td><code>overrides/weapon/</code></td><td><code>solarsim:point_defence</code>, <code>railgun</code>, <code>missiles</code></td><td><code>creditsCost</code>, <code>foodCost</code>, <code>structuralsCost</code>, <code>volatilesCost</code>, <code>exoticsCost</code>; the six material properties</td><td>0 to 1,000,000,000</td></tr>
<tr><td><code>overrides/weapon/</code></td><td>Same as above</td><td><code>strength</code>; <code>cargoMultiplier</code>; <code>addedMass</code>; <code>raidRiskMultiplier</code>, <code>beltRiskMultiplier</code></td><td>0.01 to 1,000; 0.01 to 100; 0 to 100; 0 to 10</td></tr>
<tr><td><code>overrides/technology/</code></td><td>Any vanilla technology</td><td><code>exoticsCost</code></td><td>0 to 1,000,000,000</td></tr>
<tr><td><code>overrides/technology/</code></td><td>Technologies with a standard percentage or level effect</td><td><code>effectValue</code> (0.1 is 10% for percentages)</td><td>0 to 100; at most 0.95 for reductions</td></tr>
<tr><td><code>overrides/technology/</code></td><td>See the bonus list below</td><td>A named bonus or rule</td><td>See the list</td></tr>
<tr><td><code>overrides/diplomacy/</code></td><td><code>solarsim:relations</code></td><td><code>tradeAttitude</code>, <code>cohabitationAttitude</code>, <code>leaseAttitude</code>, <code>chartsAttitude</code>, <code>instituteAttitude</code>, <code>migrationAttitude</code>, <code>passageAttitude</code>, <code>passageSaleAttitude</code></td><td>-100 to 100</td></tr>
<tr><td><code>overrides/npc/</code></td><td><code>solarsim:rivals</code></td><td><code>minCount</code>, <code>maxCount</code>; <code>starsPerRival</code></td><td>0 to 20; 1 to 10,000</td></tr>
<tr><td><code>overrides/npc/</code></td><td><code>solarsim:rivals</code></td><td><code>reachBase</code> (jumps); <code>crowdingToExpand</code>; <code>minWorldCapacity</code> (millions); <code>lifelessWorldsAge</code></td><td>0 to 50; 0 to 1; 0 to 1,000,000; 0 to 100</td></tr>
<tr><td><code>overrides/technology/</code></td><td>Any vanilla technology</td><td><code>requires</code>: the complete list of technologies needed first (see below)</td><td>Up to 16 technology IDs</td></tr>
<tr><td><code>overrides/technology/</code></td><td>The four space ages: <code>solarsim:orbital_age</code>, <code>solarsim:interplanetary_age</code>, <code>solarsim:interstellar_age</code>, <code>solarsim:ascendant_age</code></td><td><code>previousAgeTechnologies</code> (how many the age asks for)</td><td>0 to every shared technology of that age</td></tr>
<tr><td><code>overrides/technology/</code></td><td>The four space ages, and <code>solarsim:transfer_autopilot</code></td><td><code>requiresGoals</code> (below 0.5 drops the goals)</td><td>0 to 1</td></tr>
<tr><td><code>overrides/vessel</code>, <code>hull</code>, <code>weapon</code>, <code>warship</code></td><td><code>solarsim:miner</code>, <code>escort</code>; every hull but iron; every weapon; <code>warship</code></td><td><code>requiresResearch</code> (below 0.5 drops the technology it needs)</td><td>0 to 1</td></tr>
<tr><td><code>overrides/start/</code></td><td><code>solarsim:homeworld</code></td><td><code>credits</code>, <code>food</code>, <code>structurals</code>, <code>volatiles</code>, <code>exotics</code>, <code>science</code>; the six material properties</td><td>0 to 1,000,000,000</td></tr>
<tr><td><code>overrides/start/</code></td><td><code>solarsim:homeworld</code></td><td><code>population</code> (millions)</td><td>1 to 100,000</td></tr>
<tr><td><code>overrides/species/</code></td><td><code>solarsim:aquatic</code>, <code>terrestrial</code>, <code>robotic</code></td><td><code>craftResearchCost</code>, <code>stationResearchCost</code>, <code>orbiterResearchCost</code>, <code>improvementResearchCost</code>, <code>biologyResearchCost</code>, <code>researchResearchCost</code> (multipliers)</td><td>0.01 to 100</td></tr>
<tr><td><code>overrides/species/</code></td><td>Same as above</td><td><code>needsDomes</code> (below 0.5: no Habitat Domes needed); <code>homeworldStructurals</code>; <code>nativeWayBonus</code>; <code>rivalHomeCapacity</code> (millions)</td><td>0 to 1; 0 to 10; 0 to 10; 0 to 1,000,000</td></tr>
<tr><td><code>overrides/species/</code></td><td><code>solarsim:aquatic</code>, <code>terrestrial</code></td><td><code>openFarmOutput</code>, <code>domeFarmOutput</code>; <code>pollutionCapacityLoss</code></td><td>0 to 10,000; 0 to 1</td></tr>
<tr><td><code>overrides/species/</code></td><td><code>solarsim:robotic</code></td><td><code>powerPlantOutput</code>, <code>structuralsPerPopulation</code>; <code>collectorEnergy</code>, <code>starLiftingStructurals</code>; <code>sphereCapacity</code> (millions)</td><td>0 to 10,000; 0 to 1,000,000; 0 to 1,000,000,000</td></tr>
</tbody></table>
<h4>Technology prerequisites</h4>
<pre><code>// data/overrides/technology/jump_drive.json
{
  "target": "solarsim:jump_drive",
  "properties": { "requires": ["solarsim:ion_drives"] }
}</code></pre>
<ul>
  <li><code>requires</code> replaces the whole list. An empty list removes every prerequisite. The technology still needs its space age.</li>
  <li>Only vanilla technologies can be listed. One from a later age, or that belongs to another species, stops the mod from loading. A space age can only ask for technologies of earlier ages.</li>
  <li>If approved overrides together would make technologies wait for each other, the one that would close the loop keeps its normal prerequisites.</li>
</ul>
<h4>Technology bonuses and rules</h4>
<p>These technologies have a bonus or rule of their own. Use the technology's normal ID as the target. Each entry shows the game's own value, then the allowed range.</p>
<ul>
  <li><code>solarsim:turbopumps_i</code>: <code>chemicalThrustBonus</code> (0.05; 0 to 10)</li>
  <li><code>solarsim:turbopumps_ii</code>: <code>chemicalThrustBonus</code> (0.05; 0 to 10)</li>
  <li><code>solarsim:turbopumps_iii</code>: <code>chemicalThrustBonus</code> (0.05; 0 to 10)</li>
  <li><code>solarsim:engine_clusters_i</code>: <code>chemicalThrustBonus</code> (0.05; 0 to 10)</li>
  <li><code>solarsim:engine_clusters_ii</code>: <code>chemicalThrustBonus</code> (0.05; 0 to 10)</li>
  <li><code>solarsim:engine_clusters_iii</code>: <code>chemicalThrustBonus</code> (0.05; 0 to 10)</li>
  <li><code>solarsim:ion_grids_i</code>: <code>ionEfficiencyBonus</code> (0.1; 0 to 10)</li>
  <li><code>solarsim:ion_grids_ii</code>: <code>ionEfficiencyBonus</code> (0.1; 0 to 10)</li>
  <li><code>solarsim:ion_grids_iii</code>: <code>ionEfficiencyBonus</code> (0.1; 0 to 10)</li>
  <li><code>solarsim:cryogenic_tanks_i</code>: <code>tripFuelReduction</code> (0.04; 0 to 0.15)</li>
  <li><code>solarsim:cryogenic_tanks_ii</code>: <code>tripFuelReduction</code> (0.04; 0 to 0.15)</li>
  <li><code>solarsim:cryogenic_tanks_iii</code>: <code>tripFuelReduction</code> (0.04; 0 to 0.15)</li>
  <li><code>solarsim:propellant_depots_i</code>: <code>tripFuelReduction</code> (0.04; 0 to 0.15)</li>
  <li><code>solarsim:propellant_depots_ii</code>: <code>tripFuelReduction</code> (0.04; 0 to 0.15)</li>
  <li><code>solarsim:propellant_depots_iii</code>: <code>tripFuelReduction</code> (0.04; 0 to 0.15)</li>
  <li><code>solarsim:reusable_boosters</code>: <code>launchFuelMultiplier</code> (0.65; 0.01 to 100)</li>
  <li><code>solarsim:space_elevator</code>: <code>launchFuelMultiplier</code> (0.5; 0.01 to 100)</li>
  <li><code>solarsim:nanofabrication</code>: <code>structuralsCostMultiplier</code> (0.7; 0.01 to 100), <code>materialsMultiplier</code> (0.7; 0.01 to 100)</li>
  <li><code>solarsim:self_replication</code>: <code>structuralsCostMultiplier</code> (0.8; 0.01 to 100), <code>materialsMultiplier</code> (0.8; 0.01 to 100)</li>
  <li><code>solarsim:interplanetary_commerce</code>: <code>creditsMultiplier</code> (1.15; 0.01 to 100), <code>sellPriceMultiplier</code> (0.95; 0.01 to 100)</li>
  <li><code>solarsim:quantum_computing</code>: <code>scienceMultiplier</code> (1.5; 0.01 to 100)</li>
  <li><code>solarsim:automation</code>: <code>upkeepMultiplier</code> (0.7; 0.01 to 100), <code>mineLevels</code> (1; 0 to 10)</li>
  <li><code>solarsim:hydroponics</code>: <code>foodMultiplier</code> (1.25; 0.01 to 100)</li>
  <li><code>solarsim:crop_genetics</code>: <code>foodMultiplier</code> (1.3; 0.01 to 100), <code>farmLevels</code> (1; 0 to 10)</li>
  <li><code>solarsim:habitat_domes</code>: <code>foodMultiplier</code> (1.2; 0.01 to 100), <code>machineCapacityMultiplier</code> (1.25; 0.01 to 100)</li>
  <li><code>solarsim:deep_core_mining</code>: <code>structuralsMultiplier</code> (1.4; 0.01 to 100)</li>
  <li><code>solarsim:prospecting_sensors</code>: <code>mineMultiplier</code> (1.25; 0.01 to 100)</li>
  <li><code>solarsim:fuel_refining</code>: <code>volatilesMultiplier</code> (1.4; 0.01 to 100)</li>
  <li><code>solarsim:vertical_farms</code>: <code>farmUpkeepMultiplier</code> (0.5; 0.01 to 100), <code>farmLevels</code> (1; 0 to 10)</li>
  <li><code>solarsim:synthetic_food</code>: <code>foodNeedMultiplier</code> (0.7; 0.01 to 100)</li>
  <li><code>solarsim:overclocking</code>: <code>foodNeedMultiplier</code> (1.1; 0.01 to 100), <code>outputMultiplier</code> (1.12; 0 to 100)</li>
  <li><code>solarsim:arcologies</code>: <code>capacityMultiplier</code> (1.5; 0.01 to 100)</li>
  <li><code>solarsim:gene_adaptation</code>: <code>capacityMultiplier</code> (1.25; 0.01 to 100), <code>growthMultiplier</code> (2; 0.01 to 100)</li>
  <li><code>solarsim:advanced_medicine</code>: <code>growthMultiplier</code> (1.5; 0.01 to 100)</li>
  <li><code>solarsim:terrace_farming</code>: <code>growthMultiplier</code> (1.1; 0.01 to 100), <code>foodMultiplier</code> (1.2; 0 to 100)</li>
  <li><code>solarsim:nuclear_thermal_rockets</code>: <code>launchDeltaV</code> (8; 0 to 1,000)</li>
  <li><code>solarsim:fusion_torch</code>: <code>launchDeltaV</code> (13; 0 to 1,000), <code>craftDeltaV</code> (4; 0 to 1,000), <code>starshipDaysPerJump</code> (14; 1 to 1,000), <code>hazardRange</code> (70; 0 to 10,000), <code>hazardTravelMultiplier</code> (0.7; 0.01 to 100), <code>reconTimeMultiplier</code> (0.7; 0.01 to 100), <code>engineRiskMultiplier</code> (0.5; 0 to 100), <code>burnDeltaV</code> (4; 0 to 1,000)</li>
  <li><code>solarsim:antimatter_catapult</code>: <code>launchDeltaV</code> (20; 0 to 1,000), <code>jumpRange</code> (2; 1 to 10), <code>hazardRange</code> (80; 0 to 10,000), <code>hazardTravelMultiplier</code> (0.7; 0.01 to 100), <code>reconTimeMultiplier</code> (0.55; 0.01 to 100)</li>
  <li><code>solarsim:ion_drives</code>: <code>craftDeltaV</code> (3; 0 to 1,000), <code>burnDeltaV</code> (2; 0 to 1,000)</li>
  <li><code>solarsim:living_ships</code>: <code>craftDeltaV</code> (2; 0 to 1,000), <code>starshipFoodMultiplier</code> (0; 0 to 100)</li>
  <li><code>solarsim:radiation_hardening</code>: <code>flareOutageMultiplier</code> (0.5; 0 to 100), <code>hazardDamageMultiplier</code> (0.7; 0 to 100), <code>stormRiskMultiplier</code> (0.5; 0 to 100)</li>
  <li><code>solarsim:planetary_shields</code>: <code>hazardDamageMultiplier</code> (0.6; 0 to 100), <code>raidRiskMultiplier</code> (0.7; 0 to 100)</li>
  <li><code>solarsim:torus_megahabs</code>: <code>starBaseCrewMultiplier</code> (1.5; 0.01 to 100)</li>
  <li><code>solarsim:cryo_sleep</code>: <code>starBaseCrewMultiplier</code> (1.2; 0.01 to 100), <code>starshipFoodMultiplier</code> (0.5; 0 to 100), <code>starshipSettlers</code> (60; 1 to 100,000)</li>
  <li><code>solarsim:distributed_mind</code>: <code>researchSlots</code> (1; 0 to 11), <code>researchSpeedBonus</code> (0.1; 0 to 10)</li>
  <li><code>solarsim:continental_grid</code>: <code>creditsMultiplier</code> (1.15; 0 to 100), <code>crowdUnrestMultiplier</code> (0.7; 0 to 100)</li>
  <li><code>solarsim:deep_habitats</code>: <code>capacityMultiplier</code> (1.3; 0.01 to 100)</li>
  <li><code>solarsim:megacities</code>: <code>capacityMultiplier</code> (1.25; 0.01 to 100)</li>
  <li><code>solarsim:deep_space_telescope</code>: <code>sensorRange</code> (2; 1 to 10), <code>sciencePerDay</code> (2; 0 to 1,000,000), <code>interceptChanceReduction</code> (0.08; 0 to 1)</li>
  <li><code>solarsim:recycling</code>: <code>pollutionMultiplier</code> (0.85; 0 to 100)</li>
  <li><code>solarsim:designer_ecosystems</code>: <code>pollutionMultiplier</code> (0.7; 0 to 100)</li>
  <li><code>solarsim:climate_engineering</code>: <code>pollutionMultiplier</code> (0.85; 0 to 100)</li>
  <li><code>solarsim:tidal_power</code>: <code>creditsPerDay</code> (3; 0 to 1,000,000), <code>volatilesPerDay</code> (1; 0 to 1,000,000)</li>
  <li><code>solarsim:exotic_matter_refining</code>: <code>exoticsMultiplier</code> (1; 0 to 100)</li>
  <li><code>solarsim:orbital_lab</code>: <code>swallowedStarScience</code> (150; 0 to 1,000,000)</li>
  <li><code>solarsim:plasma_thrusters</code>: <code>ionEfficiencyBonus</code> (0.1; 0 to 10)</li>
  <li><code>solarsim:obstacle_avoidance</code>: <code>beltRiskMultiplier</code> (0.5; 0 to 100)</li>
  <li><code>solarsim:space_weather_monitors</code>: <code>stormRiskMultiplier</code> (0.5; 0 to 100)</li>
</ul>
<h4>Custom buildings</h4>
<p>Buildings are new content, so they need no approval. They appear under <strong>Mod buildings</strong> in the Empire panel, once for each settled world.</p>
<pre><code>// data/buildings/smelter.json
{
  "id": "mymod:smelter",
  "name": "Orbital Smelter",
  "description": "Turns power into structurals.",
  "costs": { "solarsim:credits": 40 },
  "upkeep": { "solarsim:credits": 1 },
  "dailyProduction": { "solarsim:structurals": 2 },
  "requiredTech": "mymod:smelting",
  "maxLevel": 3
}</code></pre>
<ul>
  <li><code>maxLevel</code> is a whole number from 1 to 20 (default 1). Level 2 costs twice as much as level 1, level 3 three times, and so on. Upkeep and output grow the same way.</li>
  <li>A building that cannot pay its full upkeep makes nothing that day. It never puts the player in debt.</li>
  <li>Buildings are saved with the galaxy. They stop while the mod is disabled and are removed if the world is lost.</li>
  <li>In snapshot6, only the host can build them in co-op. From snapshot7 every co-op and Versus player can.</li>
  <li>There is no Java type for buildings in the SDK yet. Use JSON.</li>
</ul>
<ul>
  <li>Research and doctrine bonuses still apply on top of an overridden value.</li>
  <li><code>homePopulation</code>, <code>minCount</code>, <code>maxCount</code> and <code>starsPerRival</code> only matter when rivals are first placed, so approve them on the server before starting a new galaxy. They do not change rivals already in a save.</li>
  <li>An unused material property defaults to 0. A warship's price includes the standard railgun, so a cheaper <code>railgun</code> lowers it, but never below 0.</li>
  <li>In Versus, every player uses the overrides the host approved. A player without the mod keeps the normal values.</li>
  <li>Starting stock: approving a <code>start</code> override adds the difference once, if the civilization is 30 days old or younger. Revoking it in that time takes back what has not been spent. With a server policy, or in a Versus galaxy whose host approved it, new civilizations start with it.</li>
  <li>In snapshot2, species overrides also apply to rivals of that species. In snapshot1 they only change the player.</li>
  <li>What a technology unlocks stays fixed, apart from the <code>requiresResearch</code> properties. Which species a discovery belongs to, and which goals an age asks for, cannot be changed either.</li>
  <li>Rival and pirate rules do not change players in Versus.</li>
</ul>
<h3>Added in snapshot3</h3>
<div class="callout"><strong>Requires <code>0.8.8c8.7-snapshot3</code>.</strong> Rivals make demands of the player from this version on. Older versions reject a mod that uses these properties.</div>
<table><thead><tr><th>Folder</th><th>Targets</th><th>Properties</th><th>Range</th></tr></thead><tbody>
<tr><td><code>overrides/diplomacy/</code></td><td><code>solarsim:relations</code></td><td><code>demandFrequency</code> (how often rivals make demands; 0 stops them)</td><td>0 to 100</td></tr>
<tr><td><code>overrides/diplomacy/</code></td><td><code>solarsim:relations</code></td><td><code>demandDeadlineDays</code>, <code>demandEmbargoDays</code></td><td>1 to 3600</td></tr>
<tr><td><code>overrides/diplomacy/</code></td><td><code>solarsim:relations</code></td><td><code>demandStallDays</code></td><td>0 to 3600</td></tr>
<tr><td><code>overrides/diplomacy/</code></td><td><code>solarsim:relations</code></td><td><code>demandStallCredits</code></td><td>0 to 1,000,000,000</td></tr>
</tbody></table>
<h3>Approve in a save</h3>
<p>In single-player or as the co-op host, open the <strong>Empire</strong> panel and find <strong>Mod overrides</strong>. Approval applies to that save only.</p>
<h3>Approve on a dedicated server</h3>
<pre><code>mods override list
mods override approve &lt;modId&gt; &lt;category|target&gt; &lt;sha256&gt;
mods override revoke &lt;category|target&gt;</code></pre>
<p>Copy the key and fingerprint exactly as <code>list</code> prints them. Cost overrides use the categories <code>craft_cost</code> and <code>tech_cost</code>. From snapshot3, the list also shows <a href="#simulation-systems">systems a mod wants to replace</a>, with the category <code>system</code> and the fingerprint of the mod's file. The server policy applies to every civilization, replaces any per-save approvals, and is kept across restarts.</p>
<h3>Approval rules</h3>
<ul>
  <li>Only one mod can hold a given category and target. Revoke the current approval before approving another.</li>
  <li>Approval is tied to the file's SHA-256 fingerprint. If the mod author changes the file, revoke the old approval and approve the new version.</li>
  <li>Revoking an override or disabling its mod restores the vanilla value.</li>
</ul>`,
  },
  {
    id: "visuals",
    group: "Content Registries & JSON",
    title: "Ship Art, Icons, Sound & Effects (data/visuals/*.json)",
    summary: "Replace or add ship art, 3D models, animations, icons, sounds, music and particle effects with JSON and files in assets/.",
    body: `
<div class="callout"><strong>Requires <code>0.8.8c8.7-snapshot2</code>.</strong> It does nothing in snapshot1. The format may change before SDK 0.2.0.</div>
<p>A visuals file says which of your <code>assets/</code> files the game uses, and for what. It needs no Java, so it also works on Apple devices and consoles. A file holds one entry, or up to 512 as <code>{"visuals": [...]}</code>.</p>
<pre><code>{
  "visuals": [
    { "type": "ship", "target": "solarsim:station", "layers": [
      { "sprite": "ships/engine.png", "columns": 4, "rows": 1, "fps": 12, "x": -14, "width": 8, "movingOnly": true },
      { "model": "ships/station.obj", "texture": "ships/hull.png", "width": 26, "spin": 20, "tilt": 25 }
    ]},
    { "type": "icon", "target": "solarsim:credits", "image": "icons/coin.png" },
    { "type": "sound", "target": "solarsim:sfx/launch", "file": "sfx/launch.ogg", "volume": 0.8 },
    { "type": "music", "target": "solarsim:music/galaxy", "intro": "music/in.ogg", "loop": "music/loop.ogg", "outro": "music/out.ogg" },
    { "type": "effect", "id": "sparks", "count": 40, "seconds": 1, "speed": 120, "size": 5, "color": "#FFFFD060", "endColor": "#00FF4020" }
  ]
}</code></pre>
<h3>What you can target</h3>
<p>Use your own mod's ids or the game's. You can't change another mod's. If two mods change the same thing, the one loaded last wins, and the other's returns when that mod is unloaded.</p>
<table>
  <thead><tr><th><code>type</code></th><th>Game ids</th></tr></thead>
  <tbody>
    <tr><td><code>ship</code></td><td>Any craft, such as <code>solarsim:station</code> or <code>solarsim:survey</code>, plus <code>solarsim:freighter</code>, <code>tanker</code>, <code>miner</code>, <code>escort</code> and <code>warship</code></td></tr>
    <tr><td><code>icon</code></td><td>Resources (<code>solarsim:credits</code>), technologies (<code>solarsim:ion_drives</code>), species, craft and interface icons (<code>solarsim:ui/gear</code>, <code>solarsim:ui/rocket</code> and so on)</td></tr>
    <tr><td><code>sound</code></td><td><code>solarsim:sfx/</code> followed by <code>launch</code>, <code>burn</code>, <code>orbit</code>, <code>drop</code>, <code>build</code>, <code>done</code>, <code>news</code> or <code>jump</code></td></tr>
    <tr><td><code>music</code></td><td><code>solarsim:music/</code> followed by <code>default</code>, <code>galaxy</code>, <code>black_hole</code> or <code>alert</code></td></tr>
    <tr><td><code>effect</code></td><td>Your own ids only. Java plays them, so they run on Android and desktop.</td></tr>
  </tbody>
</table>
<p>The <code>icon</code> field of a mod's own resources, technologies, species and craft also works.</p>
<h3>Icons made of shapes</h3>
<p><em>New in <code>0.8.8c8.7-snapshot5</code>. Earlier versions refuse a visuals file that has one, so set <code>minGameVersion</code>.</em></p>
<p>Instead of an <code>image</code>, an icon can be a list of <code>shapes</code>. The game draws them itself at the size the icon has on the screen, so it stays sharp when the player zooms in, up to 512 pixels wide (256 on Wii). It looks the same on every platform, and there is no PNG to ship.</p>
<pre><code>{
  "type": "icon",
  "target": "example_content:reactor",
  "shapes": [
    { "disc": [0, 0, 0.98], "color": "#0D1029" },
    { "ring": [0, 0, 0.93], "width": 0.07, "color": "#46D9FF" },
    { "ring": [0, 0, 0.6], "width": 0.08, "from": 180, "to": 300, "color": "#D85AF4" },
    { "curve": [-0.4, 0.3, 0, -0.4, 0.4, 0.3], "width": 0.06, "color": "#FFFFFF" },
    { "glow": [0, 0, 0.4], "power": 1.5, "color": "#C0D85AF4" }
  ]
}</code></pre>
<p>The middle of the icon is <code>0, 0</code> and its edges are at <code>-1</code> and <code>1</code>, with y pointing down. Each shape is drawn over the ones before it.</p>
<p>The game's own technologies have icons of the same kind. To change one, give your icon that technology as its <code>target</code>, for example <code>solarsim:fusion_torch</code>. It then shows in the Research list and in the Technology Atlas.</p>
<table>
  <thead><tr><th>Shape</th><th>Numbers</th><th>Also takes</th></tr></thead>
  <tbody>
    <tr><td><code>disc</code></td><td>x, y, radius</td><td></td></tr>
    <tr><td><code>ring</code></td><td>x, y, radius</td><td><code>width</code>. For an arc, <code>from</code> and <code>to</code> in degrees, clockwise from the right.</td></tr>
    <tr><td><code>curve</code></td><td>2 to 256 <code>x, y</code> pairs</td><td><code>width</code>. The points are joined by straight lines with round ends, so use enough of them.</td></tr>
    <tr><td><code>polygon</code></td><td>3 to 256 <code>x, y</code> pairs</td><td></td></tr>
    <tr><td><code>glow</code></td><td>x, y, radius</td><td><code>power</code>: 1 fades evenly, more gives a smaller core. 2 if left out.</td></tr>
  </tbody>
</table>
<p>Every shape takes a <code>color</code>, as <code>#RRGGBB</code> or <code>#AARRGGBB</code>. An icon has up to 64 shapes and 2,048 points in all. For a technology, start with a disc and a ring as above: it is cut to a circle and gray until researched, like a PNG. Where two polygons share an edge, put one of a similar color behind both, or a thin dark line can show between them.</p>
<h3>Ship layers</h3>
<p>A ship has 1 to 16 layers, drawn back to front. Each layer is one <code>sprite</code>, <code>model</code> or <code>polygon</code>. Sizes are in ship units, and most ships are about 20 long. The nose points along +X.</p>
<table>
  <thead><tr><th>Field</th><th>Applies to</th><th>Meaning</th></tr></thead>
  <tbody>
    <tr><td><code>sprite</code>, <code>columns</code>, <code>rows</code>, <code>frames</code>, <code>fps</code></td><td>Sprites</td><td>A PNG, or a sheet of equal frames that plays in order</td></tr>
    <tr><td><code>model</code>, <code>texture</code>, <code>materials</code>, <code>tilt</code></td><td>Models</td><td>An OBJ file with an optional PNG texture. <code>materials</code> gives each <code>usemtl</code> name a colour. +Z points towards the player.</td></tr>
    <tr><td><code>polygon</code>, <code>fill</code>, <code>stroke</code>, <code>strokeWidth</code></td><td>Polygons</td><td>3 to 256 <code>x, y</code> pairs in one list</td></tr>
    <tr><td><code>x</code>, <code>y</code>, <code>width</code>, <code>height</code>, <code>rotation</code>, <code>alpha</code></td><td>All</td><td>Where and how the layer is drawn</td></tr>
    <tr><td><code>spin</code>, <code>pulse</code></td><td>All</td><td>Degrees turned per second, and how strongly it fades in and out each second</td></tr>
    <tr><td><code>movingOnly</code></td><td>All</td><td>Drawn only while the ship is under way, for engines</td></tr>
  </tbody>
</table>
<p>Models are drawn as shaded 2D pictures from 24 angles, not as live 3D. There are no bones or model animations: use <code>spin</code>, <code>pulse</code> or a sprite sheet.</p>
<h3>Particle effects</h3>
<p>An <code>effect</code> is a burst of particles. All of it is optional.</p>
<table>
  <thead><tr><th>Field</th><th>Default</th><th>Meaning</th></tr></thead>
  <tbody>
    <tr><td><code>count</code> <code>seconds</code></td><td><code>24</code>, <code>0.8</code></td><td>How many particles (1 to 200), and how long they last (0.05 to 10)</td></tr>
    <tr><td><code>speed</code> <code>gravity</code></td><td><code>60</code>, <code>0</code></td><td>How fast they fly off, and how strongly they are pulled down. Negative gravity lifts them.</td></tr>
    <tr><td><code>angle</code> <code>spread</code></td><td><code>0</code>, <code>360</code></td><td>The direction they fly in and how wide they fan out, in degrees. 360 is every way.</td></tr>
    <tr><td><code>size</code> <code>endSize</code></td><td><code>3</code>, <code>0</code></td><td>How large they are at first and at the end</td></tr>
    <tr><td><code>color</code> <code>endColor</code></td><td>White, clear white</td><td>Their color at first and at the end</td></tr>
    <tr><td><code>sprite</code></td><td>None</td><td>A PNG to draw instead of a dot</td></tr>
  </tbody>
</table>
<h3>File formats and limits</h3>
<table>
  <thead><tr><th>File</th><th>Format</th><th>Limit</th></tr></thead>
  <tbody>
    <tr><td>Picture</td><td>PNG</td><td>2048 &times; 2048 and 4 MB; 1024 &times; 1024 on Wii</td></tr>
    <tr><td>Icon</td><td>PNG</td><td>256 &times; 256 and 256 KB</td></tr>
    <tr><td>Model</td><td>OBJ</td><td>2,000 triangles and 512 KB</td></tr>
    <tr><td>Sound</td><td>Ogg Vorbis</td><td>1 MB; on Vita and Wii also about 6 seconds</td></tr>
    <tr><td>Music</td><td>Ogg Vorbis</td><td>12 MB</td></tr>
    <tr><td>Font</td><td>TTF or OTF</td><td>4 MB; Java drawing on Android and desktop only</td></tr>
  </tbody>
</table>
<p>File names must be lowercase. The Gradle plugin's <code>verifyModSandbox</code> task checks every asset and visuals file, so most mistakes are found before you publish.</p>
<h3>Loading, memory and fallback</h3>
<ul>
  <li>Files load when first needed. Loaded pictures may use 64 MB in total, 24 MB on Vita and 6 MB on Wii. The longest unused are let go first.</li>
  <li>If a file is missing, damaged or too big, the game uses its own art or sound and writes the reason to the log once.</li>
  <li>Unloading a mod removes its pictures, sounds, music and effects, and the game's own return.</li>
</ul>
<h3>From Java</h3>
<ul>
  <li><code>client.visuals()</code>: <code>playEffect(id, x, y)</code>, <code>preload(asset)</code>, <code>memoryUsed()</code> and <code>memoryBudget()</code>. Effects don't play while the player has Reduce motion on.</li>
  <li><code>ModCanvas</code> adds <code>rotate</code>, <code>drawPolygon</code>, <code>drawSprite</code>, <code>drawShip</code>, and <code>drawText</code> and <code>measureText</code> with your own font.</li>
  <li><code>client.audio()</code> now plays sounds and music. Alert music still takes priority over a mod's.</li>
</ul>
<h3>Where this has been tested</h3>
<p>On desktop with a real Java mod, and with a data-only mod in a test build of the console and Apple game that draws at Wii, Vita and iPhone sizes. It hasn't been tried on a real phone, console or Apple device yet. The new-galaxy screen doesn't show mod species icons.</p>`,
  },
  {
    id: "people",
    group: "Content Registries & JSON",
    title: "Custom People (data/people/*.json)",
    summary: "Define custom procedural people — proportions, color palettes, era outfits, articulated math-shape parts, and rare named visitors.",
    body: `
<div class="callout"><strong>Needs a game version with the commander creator.</strong> The game draws your people in the creator: whoever picks your species makes their commander from them, and relatives on the homeworld look alike. Players can also choose your people for any species whose body fits: <code>aquatic</code> kinds for sea folk, <code>robot</code> for robots, every other kind for the rest. Parts in <code>far_arm</code>, <code>near_arm</code>, <code>hand</code> and <code>feet</code> are drawn around the joint: <code>(0, 0)</code> is the shoulder, hand or ankle, and <code>+y</code> runs along the limb. A mod that uses <code>people</code> has to ask for the new game version, since older games refuse files with fields they don't know. To try the built-in people and export encoded <code>look</code> strings, grab the standalone <strong>People Creator v1.0</strong> app from <a href="https://solarsim.fun/downloads#people-creator">solarsim.fun/downloads#people-creator</a> (<a href="https://solarsim.fun/people-creator/patch-notes">patch notes</a>).</div>

<p>SolarSim's people are drawn procedurally from plain math shapes at screen size (the same approach used for ships, buildings, and technology icons). There are no sprite sheets to ship — every person stays crisp at every zoom level on Android, desktop, Apple devices, and consoles.</p>

<h3>Two-seed generation &amp; coordinate system</h3>
<p>In <code>PeopleArt</code>, two numbers determine every person deterministically so nothing needs to be saved per citizen:</p>
<ul>
  <li><strong>World seed:</strong> settles what a people has in common (subtype, skin/coat palette family, egg-laying, glow palette).</li>
  <li><strong>Person seed:</strong> settles the individual (height/width variation, markings, hair, outfit roll, held item, idle animation beat).</li>
</ul>
<p>All shapes live in <strong>person units</strong>: origin <code>(0, 0)</code> is the ground directly between the feet, a grown person of average height is roughly <strong>20 units tall</strong>, facing right (<code>+x</code>), with <code>y</code> increasing <strong>downward</strong> (so the head is negative).</p>
<table>
  <thead><tr><th>Anchor</th><th>Approximate Y</th><th>Notes</th></tr></thead>
  <tbody>
    <tr><td>Ground / shadow</td><td><code>0.0</code></td><td>Lower foot rests on the ground shadow oval</td></tr>
    <tr><td>Hips / stride pivot</td><td><code>-8.1</code></td><td>Legs swing around <code>±1.15 * wide</code> (<code>±1.75</code> for Astrolynx)</td></tr>
    <tr><td>Shoulders</td><td><code>-13.5</code></td><td>Arms swing around <code>±2.45 * wide</code> with breathing offset</td></tr>
    <tr><td>Torso top / neck base</td><td><code>-14.2</code></td><td>Cloak collar, scarf, badges, and lapels anchor here</td></tr>
    <tr><td>Head center</td><td><code>-16.9</code></td><td>Children scale body to <code>0.58×</code> and head to <code>1.42×</code></td></tr>
    <tr><td>Top of head</td><td><code>-20.0</code></td><td>Hats, ears, crests, and crowns extend slightly above</td></tr>
  </tbody>
</table>

<h3>Linking a people definition</h3>
<p>Point a species or native people at your file using the optional <code>people</code> field:</p>
<ul>
  <li><code>data/species/*.json</code>: <code>"people": "example_content:crystalline_folk"</code></li>
  <li><code>data/natives/*.json</code>: <code>"people": "example_content:crystalline_folk"</code></li>
</ul>
<p>Leaving <code>people</code> out keeps the built-in procedural look.</p>

<h3>Complete example — <code>data/people/crystalline_folk.json</code></h3>
<pre><code>{
  "id": "example_content:crystalline_folk",
  "name": "Crystalline Folk",
  "kind": "human",
  "body": {
    "tallMin": 0.96, "tallMax": 1.12,
    "wideMin": 0.84, "wideMax": 1.02,
    "scaly": false, "eggs": false, "shoes": false
  },
  "palettes": [
    {
      "skin": "#B8E6F2", "belly": "#E6FAFF",
      "mark": "#3898C8", "hair": "#5C4CC4",
      "eye": "#00E5FF", "glow": "#64F4FF"
    }
  ],
  "clothes": {
    "medieval": {
      "tops": ["sleeveless", "long"],
      "bottoms": ["robe", "skirt"],
      "extras": ["sash", "cloak"],
      "items": ["staff", "lantern", "book"],
      "hats": ["none", "headband"],
      "colors": ["#1E2850", "#2C3E6E"],
      "trimColors": ["#64F4FF", "#E8B84C"]
    },
    "space": {
      "tops": ["long", "short"],
      "bottoms": ["trousers"],
      "extras": ["zip", "badge", "sash"],
      "items": ["tablet", "orbs"],
      "hats": ["none"],
      "colors": ["#18223C", "#2A3660"],
      "trimColors": ["#00E5FF", "#C88CFF"]
    }
  },
  "parts": [
    {
      "slot": "behind",
      "detail": "always",
      "sway": 3.0,
      "shapes": [
        { "glow": [-3.6, -12.8, 2.2], "alpha": 0.28, "color": "glow", "unlit": true },
        { "polygon": [-3.6, -16.0, -2.5, -13.0, -3.6, -10.2, -4.7, -13.0], "color": "mark" }
      ]
    },
    {
      "slot": "head",
      "detail": "normal",
      "shapes": [
        { "polygon": [-1.2, -2.8, 0.0, -5.0, 1.0, -2.8], "color": "glow", "unlit": true }
      ]
    }
  ],
  "named": [
    {
      "name": "Prism",
      "oneIn": 250,
      "palette": {
        "skin": "#EEF8FF", "belly": "#FFFFFF",
        "mark": "#00D4FF", "hair": "#C878FF",
        "eye": "#FFFFFF", "glow": "#7CF8FF"
      },
      "extraParts": [
        {
          "slot": "head",
          "detail": "fine",
          "shapes": [
            { "arc": [0.0, -4.0, 2.6, 0.7], "from": 0, "sweep": 360, "width": 0.24, "color": "glow", "unlit": true }
          ]
        }
      ]
    }
  ]
}</code></pre>

<h3>Base <code>kind</code> &amp; built-in <code>sub</code> types</h3>
<table>
  <thead><tr><th><code>kind</code></th><th>Valid <code>sub</code> values</th></tr></thead>
  <tbody>
    <tr><td><code>human</code></td><td><code>human</code></td></tr>
    <tr><td><code>animal</code></td><td><code>cat</code>, <code>dog</code>, <code>fox</code>, <code>wolf</code>, <code>rabbit</code>, <code>bear</code>, <code>mouse</code>, <code>deer</code>, <code>raccoon</code>, <code>goat</code>, <code>lion</code>, <code>red_panda</code>, <code>hamster</code>, <code>snow_leopard</code>, <code>desert_fox</code></td></tr>
    <tr><td><code>reptile</code></td><td><code>gecko</code>, <code>iguana</code>, <code>snake</code>, <code>frog</code>, <code>crocodile</code>, <code>chameleon</code>, <code>turtle</code>, <code>horned_lizard</code>, <code>frilled_lizard</code>, <code>newt</code></td></tr>
    <tr><td><code>aquatic</code></td><td><code>reef_fish</code>, <code>shark</code>, <code>axolotl</code>, <code>angler</code>, <code>seal</code>, <code>orca</code>, <code>dolphin</code>, <code>walrus</code></td></tr>
    <tr><td><code>robot</code></td><td><code>robot</code></td></tr>
    <tr><td><code>insect</code></td><td><code>moth</code>, <code>butterfly</code></td></tr>
    <tr><td><code>astro</code></td><td><code>astrolynx</code></td></tr>
    <tr><td><code>avian</code></td><td><code>corvid</code>, <code>jay</code>, <code>parrot</code>, <code>cockatoo</code>, <code>cardinal</code></td></tr>
    <tr><td><code>custom</code></td><td><em>None</em> — build the entire body from <code>parts</code></td></tr>
  </tbody>
</table>

<h3><code>body</code> traits &amp; proportions</h3>
<p>All fields in <code>body</code> are optional; omitted booleans inherit from the base <code>kind</code> and <code>sub</code>.</p>
<table>
  <thead><tr><th>Field</th><th>Range / Type</th><th>Default</th><th>Meaning</th></tr></thead>
  <tbody>
    <tr><td><code>tallMin</code>, <code>tallMax</code></td><td><code>0.5</code> to <code>1.6</code></td><td><code>0.91</code>, <code>1.07</code></td><td>Random height multiplier range (<code>tallMin &lt;= tallMax</code>)</td></tr>
    <tr><td><code>wideMin</code>, <code>wideMax</code></td><td><code>0.5</code> to <code>1.6</code></td><td><code>0.86</code>, <code>1.18</code></td><td>Random build width multiplier range (<code>wideMin &lt;= wideMax</code>)</td></tr>
    <tr><td><code>digitigrade</code></td><td>Boolean</td><td>By kind</td><td>Three-segment animal-style bent legs</td></tr>
    <tr><td><code>scaly</code></td><td>Boolean</td><td>By kind</td><td>Adds scale spots on bare limbs when drawn at <code>fine</code> detail</td></tr>
    <tr><td><code>eggs</code></td><td>Boolean</td><td>By kind</td><td>Species trait metadata for egg-laying peoples</td></tr>
    <tr><td><code>shoes</code></td><td>Boolean</td><td>By kind</td><td>Draws sandals/boots instead of bare feet/paws</td></tr>
    <tr><td><code>extraArms</code></td><td>Boolean</td><td>By kind</td><td>Adds the secondary smaller arm pair (like insect-like peoples)</td></tr>
  </tbody>
</table>

<h3><code>palettes</code> &amp; color tokens</h3>
<p>A definition can list up to <strong>32</strong> palettes. Each palette may specify any subset of <code>skin</code>, <code>belly</code>, <code>mark</code>, <code>hair</code>, <code>eye</code>, and <code>glow</code> as <code>#RRGGBB</code> or <code>#AARRGGBB</code> hex strings (omitted keys keep the kind's default tone). Inside <code>parts</code>, any shape's <code>color</code> can be a hex color or one of these 21 dynamic tokens:</p>
<p><code>skin</code>, <code>skin_shade</code>, <code>skin_bright</code>, <code>belly</code>, <code>belly_shade</code>, <code>mark</code>, <code>mark_shade</code>, <code>hair</code>, <code>hair_shade</code>, <code>hair_bright</code>, <code>eye</code>, <code>glow</code>, <code>top</code>, <code>legs</code>, <code>trim</code>, <code>leather</code>, <code>metal</code>, <code>metal2</code>, <code>accent</code>, <code>ink</code>, <code>white</code></p>

<h3><code>clothes</code> per era</h3>
<p>Keys can be <code>default</code>, <code>stone</code>, <code>ancient</code>, <code>medieval</code>, <code>modern</code>, or <code>space</code>. Each entry defines optional wardrobe pools and hex color lists:</p>
<table>
  <thead><tr><th>Field</th><th>Allowed values</th></tr></thead>
  <tbody>
    <tr><td><code>tops</code></td><td><code>bare</code>, <code>one_shoulder</code>, <code>sleeveless</code>, <code>short</code>, <code>long</code>, <code>armor</code> (plates on an Astrolynx, a suit of metal on anyone else)</td></tr>
    <tr><td><code>bottoms</code></td><td><code>loincloth</code>, <code>skirt</code>, <code>robe</code>, <code>shorts</code>, <code>trousers</code></td></tr>
    <tr><td><code>extras</code></td><td><code>belt</code>, <code>buttons</code>, <code>lapels</code>, <code>zip</code>, <code>stripes</code>, <code>cloak</code>, <code>scarf</code>, <code>beads</code>, <code>apron</code>, <code>fur_trim</code>, <code>sash</code>, <code>vest</code>, <code>badge</code>, <code>coat_tails</code></td></tr>
    <tr><td><code>items</code></td><td><code>none</code>, <code>spear</code>, <code>staff</code>, <code>basket</code>, <code>book</code>, <code>lantern</code>, <code>tablet</code>, <code>hammer</code>, <code>jar</code>, <code>flower</code>, <code>fish</code>, <code>fruit</code>, <code>seed</code>, <code>orbs</code></td></tr>
    <tr><td><code>hats</code></td><td><code>none</code>, <code>headband</code>, <code>straw</code>, <code>hood</code>, <code>cap</code></td></tr>
    <tr><td><code>colors</code>, <code>trimColors</code></td><td>Lists of <code>#RRGGBB</code> / <code>#AARRGGBB</code> hex strings</td></tr>
  </tbody>
</table>

<h3>Articulated <code>parts</code> slots &amp; LOD tiers</h3>
<p>Parts attach to the character's animated skeleton in back-to-front order so custom tails, crowns, armor, or floating shards follow breathing, walking, and head scale automatically. Each part takes <code>slot</code>, optional <code>replace</code> (<code>true</code> replaces the base slot art), optional <code>detail</code>, optional <code>sway</code> (<code>-45</code> to <code>45</code> degrees), and <code>1</code> to <code>64</code> <code>shapes</code>.</p>
<ul>
  <li><strong>Slots:</strong> <code>behind</code>, <code>tail</code>, <code>torso</code>, <code>head_behind</code>, <code>head</code>, <code>hat</code>, <code>far_arm</code>, <code>near_arm</code>, <code>hand</code>, <code>feet</code></li>
  <li><strong>Detail (LOD) tiers:</strong> <code>always</code> (every size), <code>normal</code> (shown when height ≥ 22 px, matching <code>!plain</code>), <code>fine</code> (shown when height ≥ 44 px, matching <code>PeopleArt.fine</code>)</li>
</ul>

<h3>Shape primitives &amp; budgets</h3>
<p>Every shape object uses exactly one shape key plus optional <code>width</code> (default <code>0.25</code>, <code>0.01–10</code>), <code>from</code> / <code>sweep</code> (degrees, <code>-720–720</code>), <code>alpha</code> (default <code>1</code>, <code>0–1</code>), <code>color</code> (default <code>"skin"</code>), and <code>unlit</code> (<code>true</code> stays bright at night instead of darkening with <code>night</code> tint).</p>
<table>
  <thead><tr><th>Shape</th><th>Numbers</th><th>Notes</th></tr></thead>
  <tbody>
    <tr><td><code>disc</code></td><td><code>[x, y, radius]</code></td><td>Filled circle (<code>radius &gt; 0</code>)</td></tr>
    <tr><td><code>oval</code></td><td><code>[x, y, rx, ry]</code></td><td>Filled ellipse (<code>rx, ry &gt; 0</code>)</td></tr>
    <tr><td><code>polygon</code></td><td><code>[x0, y0, x1, y1, …]</code></td><td>3 to 64 <code>(x, y)</code> pairs, sharp corners</td></tr>
    <tr><td><code>blob</code></td><td><code>[x0, y0, x1, y1, …]</code></td><td>3 to 64 <code>(x, y)</code> pairs, smooth curved contour</td></tr>
    <tr><td><code>line</code></td><td><code>[x0, y0, x1, y1]</code></td><td>Round-capped stroke of thickness <code>width</code></td></tr>
    <tr><td><code>arc</code></td><td><code>[x, y, rx, ry]</code></td><td>Stroked elliptical arc from <code>from</code> spanning <code>sweep</code> degrees</td></tr>
    <tr><td><code>limb</code></td><td><code>[x0, y0, r0, x1, y1, r1]</code></td><td>Tapered round-ended capsule between two radii</td></tr>
    <tr><td><code>glow</code></td><td><code>[x, y, radius]</code></td><td>Soft radial halo; pair with <code>"unlit": true</code></td></tr>
  </tbody>
</table>
<p><strong>Limits:</strong> coordinates in <code>[-40, 40]</code>, up to <strong>32</strong> parts, <strong>64</strong> shapes per part, <strong>128</strong> total shapes, <strong>2,048</strong> total points, <strong>32</strong> palettes, and <strong>64</strong> named entries per file. With <code>variants</code>, these count what one person has at the most: the parts everyone has, and the largest option of each variant. The whole file may hold 256 parts, 1,024 shapes and 16,384 points.</p>

<h3><code>variants</code>: crowns, tails and other parts of which there are several</h3>
<p>Without variants, everyone of a people has the same parts. A variant lists several versions of something, and each person has one of them. It stays theirs, is saved with a commander, can be chosen under Looks in the commander creator, and a child has it from either parent.</p>
<pre><code>"variants": [
  {
    "id": "crown",
    "name": "Crown",
    "options": [
      { "id": "crest", "name": "Crest", "weight": 3 },
      { "id": "halo", "name": "Halo" }
    ]
  }
],
"parts": [
  { "slot": "head_behind", "variant": "crown.crest", "shapes": [ { "polygon": [-2, -3, -3, -7, 0, -3], "color": "mark" } ] },
  { "slot": "head_behind", "variant": "crown.halo", "shapes": [ { "arc": [0, -4, 3, 3], "sweep": 360, "color": "glow" } ] },
  { "slot": "head", "replace": true, "shapes": [ { "oval": [0, 0, 2.6, 3], "color": "skin" } ] },
  { "slot": "head", "variant": "crown.crest", "shapes": [ { "polygon": [-1, -2.5, 0, -6, 1, -2.5], "color": "hair" } ] }
]</code></pre>
<ul>
  <li>A part with <code>variant</code> set to <code>"variant.option"</code> belongs to that option. An option can have several parts, or none. Parts are drawn in the order of the file, whoever they belong to.</li>
  <li><code>weight</code> (0 to 1000, default 1) is how common an option is beside the others. With 0, only someone who chooses it has it.</li>
  <li>Up to 8 variants with 2 to 32 options each. IDs are 1 to 24 of <code>a-z</code>, <code>0-9</code> and <code>_</code>. Keep them once your mod is out: a look the game can't find an option for shows the first one.</li>
  <li>The <code>extraParts</code> of a <code>named</code> entry can't have a variant. Its <code>look</code> can say which option it has, as <code>variants=crown.halo;</code>.</li>
</ul>

<h3><code>named</code> characters &amp; rare visitors</h3>
<p>Just like the built-in rare visitors (Oli, Molly, and Alu), a people can list special named individuals. Each entry accepts <code>name</code>, <code>oneIn</code> (rarity: <code>0</code> for preset-only, or <code>1</code> in N individuals), an optional <code>look</code> string (exported from the standalone <strong>People Creator v1.0</strong> using <code>key=value;...</code> syntax, up to 4,096 chars), an optional <code>palette</code> override, and optional <code>extraParts</code>.</p>

<p>A complete people with a family, towns and a script is in <a href="https://github.com/SolarSimCiv/SolarSim-sdk/tree/main/examples/example-family">example-family</a>.</p>

<h3>From Java (<code>ModData</code> &amp; <code>PersonDef</code>)</h3>
<pre><code>PersonDef folk = new PersonDef(
    data.id("crystalline_folk"),
    "Crystalline Folk",
    "human",
    null,
    PersonDef.Body.DEFAULT,
    List.of(new PersonDef.Palette(0xFFB8E6F2, 0xFFE6FAFF, 0xFF3898C8, 0xFF5C4CC4, 0xFF00E5FF, 0xFF64F4FF)),
    Map.of(),
    List.of(new PersonDef.Part("head", false, "normal", 0.0, List.of(
        new PersonDef.Shape(PersonDef.Shape.Form.POLYGON, List.of(-1.2, -2.8, 0.0, -5.0, 1.0, -2.8), 0.25, 0.0, 180.0, 1.0, "glow", true)
    ))),
    List.of()
);
data.person(folk);</code></pre>
<p><code>verifyModSandbox</code> automatically validates every <code>data/people/*.json</code> file against <code>RegistryJsonLoader.parsePerson</code> during build, and the IntelliJ plugin provides completion and validation via <code>people.schema.json</code>.</p>`,
  },
  {
    id: "scripts",
    group: "Scripts & Data Generation",
    title: "Scripts (scripts/*.solar)",
    summary: "One small language that runs on every platform: events, saved data, chance, replaced calculations, screens and displays.",
    body: `
<div class="callout"><strong>New in <code>0.8.8c8.7-snapshot4</code>.</strong> Older versions ignore scripts.</div>
<p>Java only runs on Android, desktop and dedicated servers. Scripts run there <strong>and</strong> on iPhone, iPad, Apple TV, Xbox, PS Vita and Wii, and give the same results on all of them. Put <code>.solar</code> files in <code>src/main/resources/scripts/</code>; <code>validateMod</code> checks them and names the file and line of a mistake. A mod can be scripts and data alone, or have Java as well.</p>
<h3>A first script: <code>scripts/main.solar</code></h3>
<pre><code>let bonus = 25

on galaxy_created(e) {
    save("days", 0)
    plan("market", 10, 30)          // in 10 days, then every 30
}

on day(e) {
    save("days", load("days", 0) + 1)
    if e.day % 100 == 0 and empire.colonies.size &gt; 3 {
        empire.add("solarsim:credits", bonus)
        say("Festival! +" + bonus + " credits")
    }
}

on war(e) {
    if empire.day &lt; 50 { e.cancel("Too early for a war") }
}

task market(day) {
    if chance(0.5) { empire.add("crystal", random(1, 6)) }
}

replace upkeep "Half the usual upkeep" (e, usual) { return usual / 2 }
</code></pre>
<h3>What a file can hold</h3>
<table>
  <thead><tr><th>Part</th><th>What it does</th></tr></thead>
  <tbody>
    <tr><td><code>let name = value</code></td><td>A value all your scripts share. It starts afresh whenever the mod starts; use <code>save</code> to keep something with the galaxy.</td></tr>
    <tr><td><code>fn name(a, b) { }</code></td><td>A function, usable from every file of the mod.</td></tr>
    <tr><td><code>on event(e) { }</code></td><td>Runs when something happens. <code>on started(e)</code> runs once, as the mod starts.</td></tr>
    <tr><td><code>task name(day) { }</code></td><td>Runs on the day you <code>plan</code> it.</td></tr>
    <tr><td><code>replace system "what it does" (e, usual) { }</code></td><td>Gives another answer to one of the game's <a href="#simulation-systems">calculations</a>. The galaxy's owner or the server's operator allows it first. Return <code>null</code> for the game's own answer.</td></tr>
    <tr><td><code>screen name "Title" (ui) { }</code></td><td>A screen of your own.</td></tr>
    <tr><td><code>display name(d) { }</code></td><td>A small picture over the game.</td></tr>
  </tbody>
</table>
<p>Inside: <code>if</code>, <code>else</code>, <code>while</code>, <code>for x in list</code>, <code>break</code>, <code>continue</code>, <code>return</code>, <code>and</code>, <code>or</code>, <code>not</code>, <code>a ? b : c</code>, lists <code>[1, 2]</code>, maps <code>{a: 1}</code> and <code>//</code> comments. All numbers are of one kind. An id without a namespace is your mod's: <code>"crystal"</code> means <code>mymod:crystal</code>. These examples expect a <a href="#registry-resources">resource</a> of that name.</p>
<h3>Built in</h3>
<table>
  <thead><tr><th>Names</th><th>What they do</th></tr></thead>
  <tbody>
    <tr><td><code>abs</code> <code>floor</code> <code>ceil</code> <code>round</code> <code>sqrt</code> <code>exp</code> <code>log</code> <code>sin</code> <code>cos</code> <code>pow</code> <code>atan2</code> <code>min</code> <code>max</code> <code>clamp</code></td><td>Maths, the same to the last digit everywhere.</td></tr>
    <tr><td><code>text</code> <code>number</code> <code>range</code> <code>size</code></td><td>Turn things into text or a number, count, and measure.</td></tr>
    <tr><td><code>say(text)</code> <code>print(text)</code></td><td>Show the player a message; write to the log.</td></tr>
    <tr><td><code>save(key, value)</code> <code>load(key, otherwise)</code></td><td>Keep numbers, texts, lists and maps with the galaxy.</td></tr>
    <tr><td><code>plan(task, days, every)</code> <code>unplan(task)</code></td><td>Run a task later, once or again and again. Saved with the galaxy.</td></tr>
    <tr><td><code>random()</code> <code>random(from, to)</code> <code>chance(part)</code></td><td>Chance that comes out the same from the same save.</td></tr>
    <tr><td><code>supports("screens")</code></td><td>Whether this platform can do something. See the table below.</td></tr>
    <tr><td><code>mod</code></td><td><code>mod.id</code>, <code>mod.version</code>, and <code>mod.host</code>: true where the galaxy is played, false for a player who joined.</td></tr>
  </tbody>
</table>
<h3>Reading and changing the galaxy</h3>
<p><code>galaxy</code> and <code>empire</code> do what the <a href="#simulation">Java handles</a> do. A few examples:</p>
<table>
  <thead><tr><th>Object</th><th>Some of what it has</th></tr></thead>
  <tbody>
    <tr><td><code>empire</code></td><td><code>day</code> <code>species</code> <code>colonies</code> <code>craft</code> <code>techs</code> <code>population</code> <code>warships</code>, from games after <code>0.8.8c8.8</code> <a href="#cities-and-family"><code>commander</code> <code>family</code> <code>cities</code></a>, <code>resource(id)</code>, <code>add(id, amount)</code>, <code>spend(id, amount)</code>, <code>hasTech(id)</code>, <code>unlockTech(id)</code>, <code>setModifier(id, key, value)</code>, <code>sendCargoShip(name, system)</code></td></tr>
    <tr><td><code>galaxy</code></td><td><code>name</code> <code>systems</code> <code>rivals</code> <a href="#native-peoples-and-planet-map"><code>natives</code></a> <code>quests</code> <code>gameMode</code>, <code>find(name)</code>, <code>startQuest(id)</code>, <code>setQuestStage(id, stage)</code>, <code>spawnCivilization(id)</code>, <code>setField(id, system, {body, x, y, pull, drag, radius})</code></td></tr>
    <tr><td>a colony</td><td><code>name</code> <code>population</code> <code>morale</code> <code>supplied</code> <code>pollution</code>, <code>level(building)</code>, <code>setLevel(building, n)</code>, <code>setMorale(n)</code>, <code>setRate(resource, perDay)</code></td></tr>
    <tr><td>a craft</td><td><code>id</code> <code>type</code> <code>system</code> <code>fuel</code> <code>hull</code> <code>motion</code>, <code>push(x, y)</code>, <code>setFuel(n)</code></td></tr>
    <tr><td>a rival</td><td><code>name</code> <code>attitude</code> <code>relation</code> <code>atWar</code> <code>techAge</code> <code>warships</code> <code>role</code>, <code>setAttitude(n)</code>, <code>setTreaty(treaty, on)</code>, <code>startWar(youAttack)</code>, <code>makePeace()</code></td></tr>
    <tr><td>a system, a world</td><td><code>name</code> <code>x</code> <code>y</code> <code>starType</code> <code>worlds</code> <code>neighbors</code>; <code>name</code> <code>type</code> <code>mass</code> <code>radius</code> <code>orbit</code> <code>colony</code></td></tr>
  </tbody>
</table>
<h3>Events</h3>
<p>These can be stopped with <code>e.cancel("why")</code>: <code>research</code> <code>launch</code> <code>battle</code> <code>war</code> <code>peace</code> <code>demand</code> <code>raid</code> <code>hazard</code> <code>build</code> <code>trade</code> <code>treaty</code>. These tell you afterwards: <code>galaxy_created</code> <code>galaxy_loaded</code> <code>galaxy_saving</code> <code>day</code> <code>colony_founded</code> <code>colony_captured</code> <code>colony_lost</code> <code>researched</code> <code>craft_arrived</code> <code>craft_destroyed</code> <code>relations</code> <code>demand_answered</code> <code>goal</code> <code>victory</code> <code>mode_ended</code> <code>quest</code> <code>civilization</code>, and from snapshot6 <code>native_met</code> <code>native_changed</code> <code>age_began</code>. Games after <code>0.8.8c8.8</code> add <code>city_founded</code> and <code>family_changed</code>. What <code>e</code> holds is named after the event: <code>e.day</code>, <code>e.tech</code>, <code>e.colony</code>, <code>e.system</code>. A wrong name is an error that lists the right ones in the log.</p>
<h3>Screens and displays</h3>
<pre><code>on started(e) {
    if supports("screens") {
        screens.button("game", "Crystals", "stock")
        screens.display("bar", "top_right", 150, 40)
    }
}

screen stock "Crystal stock" (ui) {
    ui.text("You have " + round(empire.resource("crystal")) + " crystals.")
    let much = ui.slider("How many", load("much", 5), 1, 20, 1)
    if mod.host { save("much", much) }
    if ui.mainButton("Make " + much, "From nothing", mod.host) { empire.add("crystal", much) }
}

display bar(d) {
    d.rect(0, 0, d.width, d.height, "#C0101830", 8)
    d.text("Crystal " + round(empire.resource("crystal")), 8, 24, 13, "#FFFFFF", true)
}
</code></pre>
<p>The game lays a screen out, so touch, mouse, keyboard and controller all work. The screen's code runs again whenever it is drawn, and a button answers <code>true</code> once when it is pressed.</p>
<table>
  <thead><tr><th>Object</th><th>What it has</th></tr></thead>
  <tbody>
    <tr><td><code>ui</code></td><td><code>width</code> <code>compact</code>, <code>heading</code>, <code>text</code>, <code>caption</code>, <code>space</code>, <code>divider</code>, <code>button</code> and <code>mainButton(label, line, enabled)</code>, <code>buttons([labels])</code>, <code>toggle(label, on)</code>, <code>slider(label, value, min, max, step)</code>, <code>field(label, text)</code>, <code>progress(label, part)</code>, <code>image(asset, height, about)</code>, <code>picture(display, height, about)</code></td></tr>
    <tr><td><code>d</code></td><td><code>width</code> <code>height</code>, <code>rect</code>, <code>circle</code>, <code>ring</code>, <code>line</code>, <code>polygon</code>, <code>text</code>, <code>textWidth</code>, <code>image</code>. Colors are <code>"#RRGGBB"</code> or <code>"#AARRGGBB"</code>.</td></tr>
    <tr><td><code>screens</code></td><td><code>open</code>, <code>close</code>, <code>current</code>, <code>button(place, label, screen, line)</code> with the place <code>title</code>, <code>pause</code>, <code>options</code> or <code>game</code>, <code>display(name, corner, width, height)</code>, <code>hide</code>, <code>replace(gameScreen, screen)</code>, <code>restore</code>, <code>goTo</code>, <code>planetMap(world)</code>, <a href="#cities-and-family"><code>globe</code>, <code>city</code>, <code>building</code></a>, <code>hideItem</code>, <code>showItem</code>, <code>message(title, text)</code>, <code>theme({accent: "#66C8FF"})</code></td></tr>
  </tbody>
</table>
<h3>What each platform can do</h3>
<p>There are two ways to handle a platform that lacks something. If your mod can do without it, ask <code>supports("...")</code>. If it can't, name it in <code>capabilities</code> in <code>mod.json</code>: platforms that lack it then refuse the mod and tell the player why.</p>
<table>
  <thead><tr><th>Capability</th><th>Android, desktop</th><th>Dedicated server</th><th>iOS, tvOS, Xbox</th><th>Vita, Wii</th></tr></thead>
  <tbody>
    <tr><td><code>data</code> <code>assets</code> <code>scripts</code></td><td>Yes</td><td>Yes</td><td>Yes</td><td>Yes</td></tr>
    <tr><td><code>heavy_scripts</code>: ten times the steps</td><td>Yes</td><td>Yes</td><td>Yes</td><td>No</td></tr>
    <tr><td><code>screens</code></td><td>Yes</td><td>Shown to players, not on the server</td><td>Yes</td><td>No</td></tr>
    <tr><td><code>java</code> <code>commands</code> <code>network</code> <code>world_generator_code</code></td><td>Yes</td><td>Yes</td><td>No</td><td>No</td></tr>
  </tbody>
</table>
<p><code>validateMod</code> stops a mod that lists Wii or Vita and uses screens without asking first.</p>
<h3>Limits and mistakes</h3>
<ul>
  <li>An event, a task and the top of the files get 200,000 steps each; a calculation or a drawn screen gets 20,000. <code>heavy_scripts</code> gives ten times that. The limit counts steps, not time, so a script stops at the same place on every device.</li>
  <li>At most 64 files and 256 KB together.</li>
  <li>A mistake ends that one event, not the game. The log names the file and line. A mod that keeps failing is switched off, as with Java.</li>
  <li>Scripts reach the game only: no files, no internet, no clock.</li>
</ul>
<h3>Playing together</h3>
<p>The host's copy changes the galaxy. For a player who joined, <code>mod.host</code> is false: scripts there can read, show things and refuse that player's own actions, and changes do nothing. A server sends its script mods to console and Apple players as well, after they agree.</p>
<h3>How far this is tested</h3>
<p>The same 60 days, played by the same mod, gave the same results to the last digit on the PC and in the console game built for Wii, PS Vita and Xbox. The Wii ran in the Dolphin emulator, the Vita in Vita3K, and the Xbox build on a Windows PC. iPhone and Apple TV were only tried as the console game on a PC. Nothing of this has run on a real console, phone or Apple device yet.</p>`,
  },
  {
    id: "data-generation",
    group: "Scripts & Data Generation",
    title: "Generating Files (src/datagen/java)",
    summary: "Let Java write your JSON, scripts and translations when the mod is built, as in Fabric and NeoForge. The result runs everywhere.",
    body: `
<div class="callout"><strong>New in <code>0.8.8c8.7-snapshot4</code>.</strong> It needs SDK <code>0.2.0-0.8.8c8.7-snapshot4</code>.</div>
<p>If you have twenty similar technologies, write a loop instead of twenty files. The generator runs on your PC when you build. It isn't packed into the mod: players get the JSON and scripts it wrote, so a generated mod works on every platform.</p>
<h3><code>src/datagen/java/com/example/datagen/MyData.java</code></h3>
<pre><code>package com.example.datagen;

import java.util.List;
import java.util.Map;
import net.notaglitch.solarsim.api.data.ModData;
import net.notaglitch.solarsim.api.data.ModDataGenerator;
import net.notaglitch.solarsim.api.registry.TechDef;
import net.notaglitch.solarsim.api.sim.ModifierKey;

public class MyData implements ModDataGenerator {
    @Override public void generate(ModData out) {
        for (int level = 1; level &lt;= 5; level++) {
            out.tech(new TechDef(out.id("drills_" + level), "Drills " + level, "Better mines.", level, 40 * level,
                    level == 1 ? List.of() : List.of(out.id("drills_" + (level - 1))),
                    Map.of(ModifierKey.STRUCTURALS_INCOME_MULT, 1 + 0.05 * level), List.of(), null));
        }
        out.script("welcome", "on galaxy_created(e) { say(\\"Drills are ready to research\\") }");
        out.texts("de", Map.of("Drills 1", "Bohrer 1"));
    }
}
</code></pre>
<h3><code>build.gradle.kts</code></h3>
<pre><code>solarsim {
    dataGenerator.set("com.example.datagen.MyData")   // several: separate them with commas
}</code></pre>
<p><code>./gradlew buildMod</code> runs it when something changed, and <code>./gradlew generateModData</code> runs it alone.</p>
<h3>What <code>ModData</code> writes</h3>
<table>
  <thead><tr><th>Method</th><th>Writes</th></tr></thead>
  <tbody>
    <tr><td><code>resource</code> <code>tech</code> <code>craft</code> <code>species</code> <code>event</code> <code>lore</code> <code>rule</code> <code>gameMode</code> <code>worldGen</code> <code>role</code> <code>civilization</code> <code>quest</code></td><td>One definition each, to its folder in <code>data/</code>. It is read back at once and compared, so a value the game would read differently stops the build.</td></tr>
    <tr><td><code>script(name, text)</code></td><td><code>scripts/name.solar</code>. All scripts are checked together.</td></tr>
    <tr><td><code>texts(language, map)</code></td><td>A translation file.</td></tr>
    <tr><td><code>json(path, value)</code></td><td>Any other JSON under <code>data/</code>, such as overrides, from maps and lists.</td></tr>
    <tr><td><code>file(path, text or bytes)</code></td><td>Anything else, such as pictures your code draws.</td></tr>
    <tr><td><code>id(path)</code> <code>modId()</code></td><td>An id in your mod's namespace; the mod's id.</td></tr>
  </tbody>
</table>
<p>A generated file with the same path as one of yours in <code>src/main/resources</code> is an error, so neither hides the other.</p>`,
  },
  {
    id: "cities-and-family",
    group: "Simulation & Server",
    title: "Cities, the Commander & the Family",
    summary: "Read and change cities, zones and roads, found cities, follow the ruling family, and open the globe, a city or a building.",
    body: `
<div class="callout"><strong>Needs game version <code>0.9.0</code>.</strong> Older games throw <code>UnsupportedOperationException</code> for the Java calls, and say that the name is unknown in scripts. Set <code>minGameVersion</code> to <code>0.9.0</code>.</div>
<p>All of this goes through the same checks as a player's own orders. A mod pays what a player pays, and can't zone what a player couldn't. Whatever changes something answers with <code>done</code> and a <code>message</code>, which says why when it wasn't done. In co-op only the host's copy can change things; for everyone else <code>done</code> is false. In Versus each player's copy changes their own civilization.</p>
<h3>The commander</h3>
<p><code>empire.commander</code>, or <code>commander()</code> in Java, is a <code>Person</code>. Before space travel it is the head of the family, where there is one.</p>
<table>
  <thead><tr><th>A person has</th><th>Meaning</th></tr></thead>
  <tbody>
    <tr><td><code>id</code></td><td>Tells the members of a family apart. 0 for a commander who isn't of one.</td></tr>
    <tr><td><code>name</code></td><td>Empty while nobody has named them.</td></tr>
    <tr><td><code>kind</code> <code>sub</code></td><td>The body, with the names of <a href="#people">Custom People</a>: <code>"animal"</code>, <code>"fox"</code>.</td></tr>
    <tr><td><code>people</code></td><td>The id of the file in <code>data/people/</code> they are of, or <code>null</code>.</td></tr>
    <tr><td><code>from</code></td><td>The tribe or country they come from, or empty for one of the player's own.</td></tr>
  </tbody>
</table>
<h3>Cities</h3>
<p><code>empire.cities</code> lists the cities on all worlds, <code>colony.cities</code> those of one. The capital comes first. Before space travel they are the settlements. A city is looked up by its name each time, so you can keep the object. If the city is gone, its values are empty.</p>
<table>
  <thead><tr><th>A city has</th><th>Meaning</th></tr></thead>
  <tbody>
    <tr><td><code>name</code> <code>system</code> <code>world</code> <code>longitude</code> <code>latitude</code></td><td>Where it is. Longitude goes from 0 to 360 eastward, latitude from -90 in the south to 90 in the north. Java has <code>place()</code>.</td></tr>
    <tr><td><code>country</code> <code>capital</code> <code>founded</code></td><td><code>founded</code>: by a player or a mod, rather than there from the beginning.</td></tr>
    <tr><td><code>population</code> <code>size</code></td><td>In the same unit as the colony's. The size is <code>camp</code>, <code>village</code>, <code>town</code>, <code>city</code> or <code>great_city</code>.</td></tr>
    <tr><td><code>canBeZoned</code></td><td>False before the age a game mode names in <code>zones</code>.</td></tr>
    <tr><td><code>districts</code></td><td>What each part of the city is for: <code>homes</code> <code>trade</code> <code>industry</code> <code>farming</code> <code>learning</code> <code>parks</code>, or <code>""</code> while a founded city waits.</td></tr>
    <tr><td><code>lots</code></td><td>Each with <code>id</code>, <code>column</code>, <code>row</code>, <code>side</code>, <code>district</code> (-1 beyond the city), <code>zone</code> and <code>built</code> (0 to 1).</td></tr>
    <tr><td><code>roads</code> <code>roadLimit</code></td><td>The roads somebody drew, and how many there may be. <code>drawnRoads()</code> in Java.</td></tr>
  </tbody>
</table>
<table>
  <thead><tr><th>Call</th><th>What it does</th></tr></thead>
  <tbody>
    <tr><td><code>city.zoneDistricts(["homes", "", "parks"])</code></td><td>Zones whole parts, the first being the center. <code>""</code> leaves a part as it is.</td></tr>
    <tr><td><code>city.zoneLots("trade", [id, id])</code></td><td>Zones single lots. Lots beyond the city can be <code>"any"</code>, which leaves them to the city.</td></tr>
    <tr><td><code>city.balance()</code></td><td>What the player's <em>Zone it for me</em> does. A balanced city changes no number.</td></tr>
    <tr><td><code>city.drawRoads([{across: true, column: 3, row: 0}])</code></td><td>Draws pieces of road, each one block long. They have to meet a road that is there. They cost something, all of them or none.</td></tr>
    <tr><td><code>city.removeRoads(city.roads)</code></td><td>Removes drawn roads. The city's own stay.</td></tr>
    <tr><td><code>colony.findCityPlace(longitude, latitude)</code></td><td>The nearest place where a city can stand, or <code>null</code>.</td></tr>
    <tr><td><code>colony.foundCity(longitude, latitude)</code></td><td>Founds one for <code>colony.cityCost</code>. It spreads people out and creates none.</td></tr>
  </tbody>
</table>
<p>Zoning moves a civilization's numbers by 10% at the very most, whoever does it. A zone that isn't one of the names above is a mistake in the mod, and stops the script or throws <code>IllegalArgumentException</code>.</p>
<h3>The family</h3>
<p><code>empire.family</code> is <code>null</code> (an empty <code>Optional</code> in Java) unless the <a href="#ages-atlas-and-official-addons">game mode has a family</a>. It is remembered in the space ages, when <code>leads</code> is false and nothing more happens in it.</p>
<table>
  <thead><tr><th>A family has</th><th>Meaning</th></tr></thead>
  <tbody>
    <tr><td><code>leads</code> <code>generation</code> <code>timeGone</code></td><td>The founder is generation 1. <code>timeGone</code> is how much of the head's time has passed, 0 to 1.</td></tr>
    <tr><td><code>heads</code> <code>partner</code> <code>children</code> <code>heir</code> <code>suitors</code></td><td>People, as above. <code>heads</code> begins with the founder and ends with the one who leads now.</td></tr>
    <tr><td><code>choosePartner(id)</code> <code>letFamilyChoose()</code> <code>chooseHeir(id)</code></td><td>With the id of a suitor or a child. The player can do the same.</td></tr>
  </tbody>
</table>
<h3>Events</h3>
<pre><code>on city_founded(e) {
    if e.city.canBeZoned { e.city.zoneDistricts(["homes", "parks"]) }
}

on family_changed(e) {              // "birth", "wedding" or "new_head"
    if e.change == "birth" {
        say(e.person.name + " is born")
        e.family.chooseHeir(e.person.id)
    }
}</code></pre>
<p>In Java they are <code>SimulationEvents.CityFoundedEvent</code> and <code>FamilyChangedEvent</code>.</p>
<h3>Opening a place</h3>
<table>
  <thead><tr><th>Script</th><th>Java (<code>ModUi</code>)</th><th>Opens</th></tr></thead>
  <tbody>
    <tr><td><code>screens.globe(world)</code></td><td><code>openGlobe(body)</code></td><td>A world as a globe</td></tr>
    <tr><td><code>screens.city(world, city)</code></td><td><code>openCity(body, city)</code></td><td>A city's map</td></tr>
    <tr><td><code>screens.building(building, world, city)</code></td><td><code>openBuilding(body, city, building)</code></td><td>The street with a building, and what is inside it</td></tr>
  </tbody>
</table>
<p>In scripts, leave out what doesn't matter from the end; in Java pass <code>null</code>. Without a world it is the homeworld, without a city the first that fits. The world has to be in the system the player is looking at. The answer is <code>false</code>, and nothing changes on the screen, if there is no such place. The game's own buildings are <code>solarsim:spaceport</code>, <code>farm</code>, <code>mine</code>, <code>telescope</code> and <code>dockyard</code>.</p>
<p>From a screen of your own, call <code>screens.close()</code> first: the place opens behind it. A button that leads there fits best in the <code>pause</code> menu, because <code>game</code> buttons hide while the globe or planet map is open.</p>
<h3>From Java</h3>
<pre><code>ctx.events().subscribe(SimulationEvents.CityFoundedEvent.class, e -&gt; {
    OrderResult r = e.city.zoneDistricts(List.of("industry", "", "parks"));
    if (!r.done()) ctx.logger().info(r.message());
});

ColonyHandle home = empire.colonies().get(0);
home.findCityPlace(new MapPoint(120, -10)).ifPresent(home::foundCity);</code></pre>
<p>The whole of it at work: <a href="https://github.com/SolarSimCiv/SolarSim-sdk/tree/main/examples/example-family">example-family</a>.</p>`,
  },
  {
    id: "client-ui-audio",
    group: "Client UI, Rendering & Audio",
    title: "Client UI, ModCanvas, Overlays, Audio & Assets",
    summary: "Platform-neutral UI widgets, panels, body actions, galaxy map layers, 2D canvas drawing, OGG audio, and assets.",
    body: `
<p>All client APIs are <strong>platform-neutral</strong> — they run identically on Android <code>Canvas</code> and Desktop Java2D with zero <code>android.*</code> or <code>java.awt.*</code> imports.</p>
<div class="callout"><strong>Requires <code>0.8.8c8.7-snapshot2</code>.</strong> In snapshot1 and earlier, <code>ctx.client()</code> is always empty, so none of this page works. <code>galaxy()</code> and <code>primaryEmpire()</code> are always empty before snapshot3. See <a href="#simulation-systems">Simulation Handles &amp; Replaceable Systems</a>.</div>
<h3>How it behaves in snapshot2</h3>
<ul>
  <li><strong>IDs</strong> must use your mod's own namespace. Any other namespace throws <code>IllegalArgumentException</code>.</li>
  <li><strong>Widgets</strong> show in a galaxy while no game menu or window is open. Widgets in the same corner stack. Drawing is cut off at the widget's edges. Coordinates passed to <code>render</code> are screen positions; those passed to <code>onTap</code> start at the widget's top left.</li>
  <li><strong>Taps</strong> are sent when the finger or mouse goes down. Return <code>true</code> to keep the tap, or <code>false</code> to let the game have it.</li>
  <li><strong>Panels</strong> get a title bar and close button from the game. The player can also close one with Back or by tapping outside it. One panel can be open at a time, and it closes when the screen changes.</li>
  <li><strong>Planet buttons</strong> appear in a row under the game's own, at most four. <code>bodyIndex</code> identifies a planet within its system and is not its distance from the star. It is -1 for stars and moons. The accent color is not used yet.</li>
  <li><strong>Galaxy overlays</strong>: a map point is at <code>(x - panX) * zoom + width / 2</code> on screen, and the same for <code>y</code> with <code>height</code>. The map rotates slowly.</li>
  <li><strong>Events</strong>: <code>ClientStartedEvent</code>, <code>ScreenChangedEvent</code>, <code>HudRenderEvent</code>, <code>WorldRenderEvent</code>, <code>GalaxyMapRenderEvent</code> and <code>InputPointerEvent</code>. Cancel an <code>ACTION_DOWN</code> to keep the whole press from the game. Cancelling a move or release does nothing.</li>
  <li><strong>Errors</strong>: a panel that fails to draw is closed. A widget or overlay that fails five times in a row is removed.</li>
</ul>
<h3>Screens, menus, themes and input (snapshot2)</h3>
<p>New in snapshot2 and tested on desktop. Set <code>minGameVersion</code> to <code>0.8.8c8.7-snapshot2</code>: older games throw <code>UnsupportedOperationException</code> for all of it. The game draws the frame, scrolling and close button, so a player can always get out of a mod's screen.</p>
<pre><code>public class LabMod implements SolarSimMod {
    private boolean autoFire;

    @Override public void onLoad(ModContext ctx) {
        ClientHandle client = ctx.client().orElse(null);
        if (client == null) return; // a dedicated server
        ModUi ui = client.ui();
        ModTexts words = client.texts(); // assets/lang/en_us.json, de.json, ...

        CustomScreen lab = new CustomScreen() {
            @Override public ModId id() { return ModId.of("labmod:lab"); }
            @Override public String title() { return words.get("lab.title"); }
            @Override public void build(UiLayout u) { // called every frame
                u.text(words.get("lab.intro"));
                u.columns(220, List.of(
                    c -&gt; c.card(k -&gt; k.progress("Charge", 0.4f)),
                    c -&gt; c.card(k -&gt; k.toggle("auto", "Auto fire", autoFire, on -&gt; autoFire = on))));
                u.button("fire", "Fire", UiLayout.ButtonStyle.PRIMARY, () -&gt; ui.showDialog(
                    ModDialog.confirm(ModId.of("labmod:sure"), "Fire?", "", "Fire", () -&gt; ui.toast("Boom"), "Cancel")));
            }
        };
        ui.addMenuButton(new ModMenuButton(ModId.of("labmod:tab"), GameScreen.GAME, "Lab", "", () -&gt; ui.openScreen(lab)));
        ui.registerInput(new ModInputAction(ModId.of("labmod:open"), "Open lab", ModInputAction.Scope.MAPS,
            ModKeys.function(9), ModInputAction.PadButton.P1, false, () -&gt; ui.openScreen(lab), null));
    }
}</code></pre>
<h4>Screens</h4>
<ul>
  <li><code>openScreen</code> and <code>closeScreen</code> work as a stack for each mod. All mod screens close when the game changes screen.</li>
  <li><code>replaceScreen(GameScreen, screen)</code> takes the place of <code>TITLE</code>, <code>CREATE</code>, <code>SAVES</code>, <code>OPTIONS</code>, <code>GUIDE</code>, <code>PAUSE</code>, <code>EMPIRE</code>, <code>FLEET</code>, <code>SUPPLY</code>, <code>RESEARCH</code>, <code>DIPLOMACY</code> or <code>GOALS</code>. The last mod to replace one wins. An <strong>Original screen</strong> button always brings the game's own back. Extend the maps with widgets and overlays instead.</li>
  <li>On a replaced menu, <code>pressMenuItem(item)</code> does what the game's button does. It only works while the player is pressing something of your mod's.</li>
  <li><code>openGameScreen(screen)</code> goes to one of the game's screens and returns <code>false</code> if it can't be reached. It never takes a player out of a galaxy.</li>
  <li><code>transition()</code> is <code>FADE</code>, <code>SLIDE</code> or <code>NONE</code>. Override <code>onBack()</code> to handle Back yourself. The close button skips it.</li>
</ul>
<h4>Layout</h4>
<p><code>UiLayout</code> has <code>heading</code>, <code>text</code>, <code>caption</code>, <code>space</code>, <code>divider</code>, <code>button</code>, <code>toggle</code>, <code>slider</code>, <code>textField</code>, <code>progress</code>, <code>image</code>, <code>canvas</code>, <code>card</code> and <code>columns</code>. Text wraps, columns move under each other on narrow screens, and everything follows the player's UI scale. Anything that can be pressed is at least 48 dp high and works with touch, mouse, keyboard and controller. Keep ids the same from frame to frame. <code>image</code> and <code>ModCanvas.drawImage</code> show PNG files from your assets, up to 2 MB and 2048 pixels a side.</p>
<h4>Menus</h4>
<ul>
  <li><code>addMenuButton</code> adds a row to <code>TITLE</code>, <code>PAUSE</code> or <code>OPTIONS</code>, or a tab next to Empire and Research with <code>GAME</code>. At most six rows show in a menu and three tabs in a galaxy, for all mods together.</li>
  <li><code>hideMenuItem</code> hides one of the game's buttons. Options, Mods, Quit, Resume and Save &amp; Quit can't be hidden.</li>
  <li><strong>Client-only mods</strong> (<code>"side": "client"</code>) that are on for every galaxy also run on the title screen. If the game stops while they start, it leaves them off the next time.</li>
</ul>
<h4>Dialogs</h4>
<p><code>showDialog</code> shows one box at a time, with up to three buttons and your own layout if you want. Every button closes it before its action runs. Back and the close button run <code>onDismiss</code>.</p>
<h4>Themes, languages and accessibility</h4>
<ul>
  <li><code>setTheme</code> recolors mod screens and many of the game's menus and buttons. In-game panels keep most of their own colors. Text needs a contrast of 4.5 to 1, or <code>ModTheme</code> throws <code>IllegalArgumentException</code>. The last theme set wins.</li>
  <li><code>client.texts()</code> reads <code>assets/lang/&lt;language&gt;.json</code>, such as <code>pt_br.json</code>, then <code>pt.json</code>, <code>en_us.json</code> and <code>en.json</code>. It follows the device's language. The game's own text stays English.</li>
  <li><code>client.accessibility()</code> gives the UI scale and the new <strong>Reduce motion</strong> and <strong>High contrast</strong> options. Mod screens follow them by themselves. Screen readers are not supported.</li>
</ul>
<h4>Input actions</h4>
<ul>
  <li><code>registerInput</code> adds a named action to the controls page, where the player can change its key and controller button. The game's own controls come first: a default that is already used stays empty.</li>
  <li>The scope is <code>MAPS</code>, <code>CUSTOM_SCREEN</code> (your own screens) or <code>BOTH</code>. <code>touchButton</code> adds an on-screen button to the maps for touch players, at most four for all mods.</li>
  <li>VR controllers count as controllers. There are no motion or pointing inputs for mods.</li>
  <li><code>InputKeyEvent</code> is sent for keys in a galaxy while no mod screen is open. Cancel it to keep the key from the game. Back and the game menu are never sent.</li>
</ul>
<h4>Navigation events and unloading</h4>
<p>Cancel <code>ScreenOpeningEvent</code> to keep the player where they are. The title screen, the galaxy, the pause menu and Options always open. When a mod is turned off, its screens, dialogs, buttons, theme and controls go away and the game's own come back. A screen that fails is closed, and a failed replacement gives way to the original.</p>
<h3><code>ClientHandle</code> &amp; <code>ModUi</code></h3>
<ul>
  <li><code>ClientHandle</code>: <code>currentScreen()</code>, <code>galaxy()</code>, <code>primaryEmpire()</code>, <code>ui()</code>, <code>audio()</code>, and in snapshot2 <code>texts()</code> and <code>accessibility()</code>.</li>
  <li><code>ModUi</code>: <code>registerHudWidget(w)</code>, <code>unregisterHudWidget(id)</code>, <code>registerBodyAction(btn)</code>, <code>registerMapOverlay(layer)</code>, <code>openPanel(panel)</code>, <code>closePanel()</code>, <code>toast(msg)</code>.</li>
</ul>
<h3><code>ModHudWidget</code> Anchors</h3>
<p><code>TOP_LEFT</code>, <code>TOP_RIGHT</code>, <code>BOTTOM_LEFT</code>, <code>BOTTOM_RIGHT</code>, <code>TOP_CENTER</code>. Implement <code>id()</code>, <code>anchor()</code>, <code>widthDp()</code>, <code>heightDp()</code>, <code>render(canvas, x, y, w, h, density)</code>, and optional <code>onTap(localX, localY, w, h)</code>.</p>
<h3><code>ModPanel</code>, <code>ModActionButton</code> &amp; <code>MapOverlayLayer</code></h3>
<ul>
  <li><code>ModPanel</code>: <code>id()</code>, <code>title()</code>, <code>render(canvas, left, top, w, h, d)</code>, optional <code>onTap(...)</code>.</li>
  <li><code>ModActionButton</code>: adds contextual buttons on planets/bodies (<code>id()</code>, <code>label()</code>, <code>accentArgb()</code>, <code>visibleForBody(sysId, bodyIdx)</code>, <code>onClick(sysId, bodyIdx)</code>).</li>
  <li><code>MapOverlayLayer</code>: custom overlays on Galaxy or System maps (<code>renderGalaxyOverlay(...)</code>, <code>renderSystemOverlay(...)</code>, <code>onTapGalaxy(screenX, screenY)</code>).</li>
</ul>
<h3>Basic <code>ModCanvas</code> Drawing Primitives</h3>
<ul>
  <li>State: <code>save()</code>, <code>restore()</code>, <code>translate(dx, dy)</code>, <code>scale(sx, sy)</code>, <code>clipRect(l, t, r, b)</code></li>
  <li>Shapes: <code>drawRect(l, t, r, b, argb, fill, strokeWidth)</code>, <code>drawRoundRect(l, t, r, b, radius, argb, fill, strokeWidth)</code>, <code>drawCircle(cx, cy, r, argb, fill, strokeWidth)</code>, <code>drawLine(x1, y1, x2, y2, argb, strokeWidth)</code></li>
  <li>Text &amp; Images: <code>drawText(text, x, y, size, argb, bold)</code>, <code>measureText(text, size, bold)</code>, <code>drawImage(assetId, l, t, r, b, alpha)</code></li>
</ul>
<h3><code>ModAudio</code> &amp; <code>ModAssets</code></h3>
<ul>
  <li><code>ModAudio</code>: <code>playSfx(soundId, volume)</code>, <code>playMusic(trackId, loop, volume)</code>, <code>stopMusic()</code>, <code>overrideSound(vanillaId, replacementAssetId)</code>.</li>
  <li><code>ModAssets</code>: <code>open(relPath)</code>, <code>readText(relPath)</code>, <code>readBytes(relPath)</code>, <code>assetId(relPath)</code> — reads from <code>assets/&lt;relPath&gt;</code> inside your <code>.ssmod</code>.</li>
</ul>
<p><code>ModAudio</code> isn't connected in snapshot1. It works from snapshot2. See <a href="#visuals">Ship Art, Icons, Sound &amp; Effects</a>.</p>`,
  },
  {
    id: "sandbox",
    group: "Security, Multiplayer & Hosting",
    title: "Two-Layer Anti-RCE Sandbox & Allowed APIs",
    summary: "Exact allowlist of permitted Java 17 classes/methods, blocked APIs with SDK replacements, and CrashIsolator.",
    body: `
<p>SolarSim enforces a <strong>default-deny two-layer anti-RCE sandbox</strong> on every client and server-pushed mod:</p>
<ol>
  <li><strong>Layer 1 — Static Bytecode Verifier (<code>:solarsim-sandbox</code>):</strong> Parses every JVM <code>.class</code> constant pool and every Android <code>.dex</code> <code>type_ids</code>/<code>field_ids</code>/<code>method_ids</code>/<code>class_defs</code> before loading.</li>
  <li><strong>Layer 2 — Runtime Allowlisting ClassLoader:</strong> <code>JvmModClassLoader</code> (Desktop/Server) and <code>InMemoryDexClassLoader</code> (Android API 26+, read-only cache on API 21–25) block disallowed delegation lookups at runtime. Verified JVM <code>invokedynamic</code> bootstraps (lambdas, string concat, records, pattern switches) run cleanly while direct calls to <code>LambdaMetafactory</code> / <code>MethodHandles</code> remain blocked.</li>
</ol>
<h3>Allowed Java 17 Standard Library APIs</h3>
<ul>
  <li><code>net.notaglitch.solarsim.api.*</code> (entire public SDK).</li>
  <li>Safe <code>java.lang.*</code>: <code>Object</code>, <code>String</code>, <code>StringBuilder</code>, <code>StringBuffer</code>, <code>Math</code>, <code>StrictMath</code>, primitives/wrappers, <code>Enum</code>, <code>Record</code>, collections interfaces, standard exceptions, and annotations.</li>
  <li>Restricted <code>java.lang.System</code>: <strong>only</strong> <code>currentTimeMillis</code>, <code>nanoTime</code>, <code>arraycopy</code>, <code>identityHashCode</code>, <code>lineSeparator</code> (no <code>exit</code>, <code>getenv</code>, <code>in/out/err</code>, or <code>load*</code>).</li>
  <li>Restricted <code>java.lang.Class</code>: <strong>only</strong> <code>getName</code>, <code>getSimpleName</code>, <code>getCanonicalName</code>, <code>getTypeName</code>, <code>isInstance</code>, <code>isAssignableFrom</code>, <code>cast</code>, <code>isEnum</code>, <code>isInterface</code>, <code>isArray</code>, <code>isPrimitive</code>, <code>getEnumConstants</code>, <code>getSuperclass</code>, <code>desiredAssertionStatus</code>.</li>
  <li>In-memory <code>java.io.*</code>: <code>ByteArray*</code>, <code>Data*</code>, <code>InputStream/OutputStream</code>, <code>Buffered*</code>, <code>Reader/Writer</code>, <code>String*</code>, <code>IOException</code>, <code>Closeable</code>, <code>Flushable</code>, <code>Serializable</code> (no <code>File</code> or <code>Object*Stream</code>).</li>
  <li><code>java.util.*</code> (excluding <code>ServiceLoader</code>, <code>ResourceBundle</code>, <code>Timer</code>, <code>Properties</code>, <code>jar/</code>, <code>logging/</code>, <code>prefs/</code>, <code>spi/</code>, <code>Executors</code>/<code>*Pool</code>, <code>zip/Zip*</code>).</li>
  <li><code>java.math.*</code>, <code>java.time.*</code>, <code>java.text.*</code>, <code>java.nio.charset.*</code>, heap <code>java.nio.*Buffer</code> (<code>allocateDirect</code> blocked), and <code>org.json.*</code>.</li>
</ul>
<h3>Stricter in snapshot4</h3>
<p>None of the published mods are affected.</p>
<ul>
  <li><strong>Packages:</strong> <code>packages</code> in <code>mod.json</code> can't name a package of Java, Android or the game, and neither can a mod's own classes.</li>
  <li><strong>Files:</strong> <code>java.util.Formatter</code> can write files, so it is blocked. Use <code>String.format</code>.</li>
  <li><strong>Threads:</strong> the <code>...Async</code> methods of <code>CompletableFuture</code> and its timeouts are blocked. Use <code>ctx.scheduler()</code>, and <code>thenApply</code> or <code>thenAccept</code>.</li>
  <li><strong>The whole game:</strong> <code>Locale.setDefault</code> and <code>TimeZone.setDefault</code> are blocked. Pass a locale where you need one.</li>
  <li><strong>Archives:</strong> two files with the same name in one archive are refused.</li>
</ul>
<h3>Blocked APIs &amp; SDK Replacements</h3>
<table>
  <thead><tr><th>Blocked API</th><th>Replacement</th></tr></thead>
  <tbody>
    <tr><td><code>java.io.File</code>, <code>java.nio.file.*</code></td><td><code>ctx.storage()</code> (<code>ModStorage</code>)</td></tr>
    <tr><td><code>ObjectInputStream</code> / <code>ObjectOutputStream</code></td><td><code>ModJson</code></td></tr>
    <tr><td><code>Runtime.exec</code>, <code>ProcessBuilder</code>, <code>native</code></td><td>Forbidden (pure Java 17 only)</td></tr>
    <tr><td><code>java.lang.reflect.*</code>, <code>MethodHandles</code>, <code>Class.forName</code></td><td>Typed <code>net.notaglitch.solarsim.api.*</code></td></tr>
    <tr><td><code>java.net.*</code>, <code>javax.net.*</code>, <code>java.net.http.*</code></td><td><code>ctx.network()</code> or server-admin <code>server.http()</code></td></tr>
    <tr><td><code>Thread</code>, <code>Timer</code>, <code>Executors</code></td><td><code>ctx.scheduler()</code> (<code>ModScheduler</code>)</td></tr>
    <tr><td><code>android.*</code>, <code>java.awt.*</code>, <code>javax.swing.*</code></td><td><code>ModCanvas</code>, <code>ModUi</code>, <code>ModAudio</code></td></tr>
    <tr><td><code>javax.script.*</code>, <code>javax.naming.*</code>, <code>java.rmi.*</code>, <code>java.sql.*</code></td><td>Forbidden (RCE risk)</td></tr>
  </tbody>
</table>
<p><strong>Crash Isolation:</strong> Every mod callback runs inside <code>CrashIsolator</code>; repeated exceptions disable only the offending mod without crashing the game or server.</p>`,
  },
  {
    id: "multiplayer",
    group: "Security, Multiplayer & Hosting",
    title: "Multiplayer Push & Per-Save Mods",
    summary: "Vanilla compatibility, consent-based temporary server-to-client mod push, and Hytale-style per-save mod selection.",
    body: `
<ul>
  <li><strong>Server-Only Mods:</strong> Vanilla clients join with zero downloads. Modding requires <strong>SolarSim Civ <code>0.8.8c8.6</code></strong> (<code>Net.PROTO = 78</code>); vanilla <code>civ25</code> saves remain intact.</li>
  <li><strong>Temporary Server-to-Client Push Protocol:</strong>
    <ol>
      <li><code>MOD_OFFER</code> — server sends list of active <code>UNIVERSAL</code> mods (ID, name, version, size, SHA-256, Ed25519 signature status, compatible <code>platforms</code>).</li>
      <li><strong>Consent Dialog</strong> — player sees exact size, Ed25519 fingerprint, platforms, and sandbox badge; declining disconnects cleanly.</li>
      <li><code>MOD_ACCEPT</code> &rarr; chunked <code>MOD_CHUNK</code> frames (48 KB raw / ~64 KB base64 per frame).</li>
      <li>Client verifies SHA-256, Ed25519 signature, platform compatibility, and Layer 1 static bytecode sandbox before loading.</li>
      <li><code>MOD_READY</code> — ephemeral session folder is <strong>automatically wiped on disconnect</strong>.</li>
    </ol>
  </li>
  <li><strong>Mod content in multiplayer:</strong> in <code>0.8.8c8.7-snapshot4</code> (<code>Net.PROTO = 82</code>), only the co-op host can research, build, trade or choose events for mod content. Dedicated-server players and Versus games cannot use these actions there; from snapshot7 they can. The host sends mod resources, research, events and approved overrides to clients.</li>
  <li><strong>Who decides (from snapshot3):</strong> the host. In co-op, a player's own copy of the mod is asked first and the host's copy has the last word. In Versus only the host's copy is asked, also about the hosting player; from snapshot7, the player's own copy is asked first there too. If it says no, the action is undone, its cost is returned and the player sees the reason. It is asked about research, launches, construction, trades, treaties, war and peace. Everything else a mod does on a player's device is for show: it can draw, play sounds and send packets, but not change the shared galaxy.</li>
  <li id="versus-mods"><strong>Mods in Versus (from snapshot7):</strong> each player's game runs their own civilization, and the host's mods run in it: resources, research, craft, buildings, events, quests, rules, species, game modes, and Java and script access to the simulation.
    <ul>
      <li>The host checks what every player's game sends, keeps a copy and refuses what its mods don't allow or make possible. While a mod with Java or scripts is on, the host can't tell how something was come by, only whether it can exist.</li>
      <li>A mod's events, scheduled tasks and saved data are per civilization. Only the host's mods can change anything; a player's own client-only mods can't.</li>
      <li>Mods with <code>"side": "server"</code> stay on the server. They hear of each player's days, research and launches when these reach the server, every couple of seconds, with <code>sim.empire()</code> as that player's. Their metadata isn't sent to players.</li>
      <li>On a dedicated server, <code>sim.galaxy()</code> outside of such an event is the galaxy itself. It has its own metadata and scheduled tasks, but no empire.</li>
      <li>For players on consoles and Apple devices, the host runs a mod's Java code. A mod that is only Java can't be joined from those devices.</li>
    </ul>
  </li>
  <li><strong>Same mods for everyone (from snapshot3):</strong>
    <ul>
      <li>The host lists its mods in the order they start: each after those it needs, otherwise by id. Every player starts them in that order.</li>
      <li>An exact copy the player already has is used; the rest is downloaded. Nothing starts before all of it has arrived and been checked.</li>
      <li>The player's own universal mods, and other versions of the host's, are off during the game. Mods from the host stop when they leave.</li>
      <li>A player can't join if a mod isn't made for their device, is too big for it, or the server doesn't send it and they don't have that version. They are told which one.</li>
    </ul>
  </li>
  <li><strong>What joined players share (from snapshot3):</strong> everything the civilization has now reaches every player, including warships, launch orders, hazard charts and rigs, and overcrowding. Before that, joined players may not see it when the host's mod changes these.</li>
  <li><strong>Per-Save Mod Picker (Hytale-style):</strong> Each save slot records its own enabled mod IDs in <code>mods.slot.&lt;id&gt;</code> and custom state in <code>civ.mods.&lt;id&gt;</code>.</li>
  <li><strong>In-Game Mods Manager:</strong> Supports Desktop file picker, Android SAF <code>.ssmod</code>/<code>.jar</code> import, and Browse Online (filtered automatically to the current platform via <code>mods.solarsim.fun</code>).</li>
</ul>`,
  },
  {
    id: "mods-api",
    group: "Security, Multiplayer & Hosting",
    title: "mods.solarsim.fun Publishing & REST API",
    summary: "Creator Dashboard, Not a Glitch OAuth, full /v1/* REST API, Modrinth v2 /v2/*, AMP /amp/store.json, and CI uploads.",
    body: `
<h3>Publishing in the Browser</h3>
<p>Visit <a href="https://mods.solarsim.fun">mods.solarsim.fun</a> &rarr; <strong>Sign in</strong> with your Not a Glitch account &rarr; open <strong>Creator Dashboard</strong> to create projects, select compatible platforms, upload <code>.ssmod</code> / <code>.jar</code> releases, delete versions, and mint API tokens for CI.</p>
<p>A mod's page can also have up to 15 screenshots, 3 of them on its Overview, and each release can have its source code to read. Official add-ons have a badge that only the site's staff can give.</p>
<h3>SolarSim Native API (<code>https://mods.solarsim.fun/v1</code>)</h3>
<table>
  <thead><tr><th>Method &amp; Path</th><th>Auth</th><th>Description</th></tr></thead>
  <tbody>
    <tr><td><code>GET /v1/health</code></td><td>Public</td><td>Service health &amp; enabled APIs (<code>v1</code>, <code>v2-modrinth</code>, <code>amp-store</code>).</td></tr>
    <tr><td><code>GET /v1/search</code></td><td>Public</td><td>Search the catalog, with any of <code>q</code>, <code>side</code>, <code>platform</code>, <code>category</code>, <code>gameVersion</code>, <code>official</code>, <code>sort</code>, <code>limit</code> and <code>offset</code> (<code>platform=android|desktop|server</code>, <code>sort=downloads|updated|newest|name</code>, <code>official=true</code> for official add-ons only).</td></tr>
    <tr><td><code>GET /v1/mods/:slugOrId</code></td><td>Public</td><td>Project metadata, <code>official</code>, + the latest version that runs on <code>?gameVersion=</code> (or the <code>X-SolarSim-Game-Version</code> header). Without one, the current full release is assumed; <code>any</code> turns the check off.</td></tr>
    <tr><td><code>GET /v1/mods/:slugOrId/versions</code></td><td>Public</td><td>All uploaded versions, or only those that run on <code>?gameVersion=</code>. A release runs on the game version it was uploaded for and anything newer. <code>sourceCode</code> has the name, size, SHA-256 and address of its source code, or is <code>null</code>.</td></tr>
    <tr><td><code>GET /v1/versions/:versionId/download</code></td><td>Public</td><td>Streams archive with <code>X-SolarSim-SHA256</code> &amp; <code>ETag</code>.</td></tr>
    <tr><td><code>GET /v1/versions/:versionId/source</code></td><td>Public</td><td>The release's source code as a ZIP, if it has one. Games never download it, and it doesn't count as a download of the mod.</td></tr>
    <tr><td><code>GET /v1/mods/:slugOrId/gallery</code></td><td>Public</td><td>Screenshots: <code>url</code>, <code>caption</code>, <code>width</code>, <code>height</code>, and <code>featured</code> for those on the Overview page.</td></tr>
    <tr><td><code>GET /v1/auth/status</code></td><td>Optional</td><td>Returns signed-in NAG user &amp; <code>nagEnabled</code>.</td></tr>
    <tr><td><code>GET /v1/my/mods</code></td><td>Auth</td><td>Lists projects owned by current user with versions.</td></tr>
    <tr><td><code>POST /v1/mods</code></td><td>Auth</td><td>Create project (<code>slug</code>, <code>name</code>, <code>side</code>, <code>platforms</code>, <code>summary</code>, <code>description</code>, <code>license</code>, <code>sourceUrl</code>).</td></tr>
    <tr><td><code>POST /v1/mods/:slug/versions</code></td><td>Auth</td><td>Upload raw ZIP body (up to 64 MB). The archive goes through the game's sandbox check first, and is refused with the reasons if it fails. Version, API version, platforms, dependencies and signature are read from the archive, and its <code>id</code> must be the project's slug. Optional headers: <code>X-SolarSim-Filename</code>, <code>X-SolarSim-Changelog</code>, <code>X-SolarSim-Game-Version</code> (default: <code>minGameVersion</code>), and <code>X-SolarSim-Version</code>, which must match the archive.</td></tr>
    <tr><td><code>POST / DELETE /v1/mods/:slug/versions/:verId/source</code></td><td>Auth</td><td>Add, replace or remove a release's source code: a normal ZIP of up to 32 MB, as the raw body.</td></tr>
    <tr><td><code>POST /v1/mods/:slug/gallery</code></td><td>Auth</td><td>Add a screenshot: a PNG of up to 8 MB and 4096 &times; 4096, as the raw body. <code>X-SolarSim-Caption</code> is its caption, URL-encoded, up to 300 characters. At most 15 for each mod.</td></tr>
    <tr><td><code>PATCH / DELETE /v1/mods/:slug/gallery/:imageId</code></td><td>Auth</td><td>Change <code>caption</code> or <code>featured</code> (at most 3) as JSON, or remove the screenshot.</td></tr>
    <tr><td><code>DELETE /v1/mods/:slug</code> / <code>.../versions/:verId</code></td><td>Auth</td><td>Delete project or release &amp; stored artifact.</td></tr>
    <tr><td><code>GET / POST / DELETE /v1/tokens</code></td><td>Auth</td><td>List, mint (<code>ssmod_...</code>), or revoke Bearer API tokens.</td></tr>
  </tbody>
</table>
<h3>Upload from CI / GitHub Actions</h3>
<pre><code>curl -X POST "https://mods.solarsim.fun/v1/mods/my_mod/versions" \\
  -H "Authorization: Bearer \${SOLARSIM_MODS_TOKEN}" \\
  -H "X-SolarSim-Filename: my_mod-1.0.0.ssmod" \\
  --data-binary "@build/libs/my_mod-1.0.0.ssmod"</code></pre>
<p>Answers: <code>201</code> published, <code>409</code> this version is already published, <code>422</code> refused, with <code>reasons</code>, and <code>503</code> the check couldn't run, so try again later.</p>
<h3>Modrinth v2 &amp; AMP Store Catalog</h3>
<ul>
  <li><code>GET /v2/search</code>, <code>GET /v2/project/:idOrSlug</code>, <code>GET /v2/project/:idOrSlug/version</code>, <code>GET /v2/version/:id</code>, <code>GET /v2/version_file/:sha256Or512</code></li>
  <li><code>GET /amp/store.json</code> — CubeCoders AMP catalog manifest with SHA-256 hashes, <code>platforms</code>, <code>gameVersions</code>, and target install directory <code>solarsim-server-data/mods/</code>.</li>
</ul>`,
  },
  {
    id: "server-amp",
    group: "Security, Multiplayer & Hosting",
    title: "Dedicated Server, AMP & Full Examples",
    summary: "settings.yml reference, SolarSimServer.jar CLI, Server Panel, AMP 2.8.0.4 template, and complete mod examples.",
    body: `
<h3>Dedicated Server <code>settings.yml</code></h3>
<p>Put two spaces before each setting, below its section, as in the <code>mods</code> example. An unknown setting stops the server from starting, so leave out what your version doesn't have. Most <code>galaxy</code> settings only apply to a new or reset galaxy.</p>
<h4><code>server</code></h4>
<table>
  <thead><tr><th>Setting</th><th>Default</th><th>Meaning</th></tr></thead>
  <tbody>
    <tr><td><code>mode</code></td><td><code>dedicated</code></td><td><code>dedicated</code> hosts a galaxy and a relay, <code>relay</code> only a relay.</td></tr>
    <tr><td><code>game_mode</code></td><td><code>vs</code></td><td><code>vs</code>: a civilization for each player. <code>coop</code>: one for all.</td></tr>
    <tr><td><code>account_mode</code></td><td><code>online</code></td><td><code>online</code> asks for a Not a Glitch account, <code>offline</code> lets guests in.</td></tr>
    <tr><td><code>offline_registration</code></td><td><code>true</code></td><td>In <code>offline</code> mode, players register a name and password of their own for this server.</td></tr>
    <tr><td><code>name</code> <code>password</code></td><td>SolarSim Galaxy, none</td><td>Up to 80 characters, and a password to join.</td></tr>
    <tr><td><code>visibility</code></td><td><code>public</code></td><td><code>private</code> stays out of the server list. Players join with the code.</td></tr>
    <tr><td><code>relay_address</code></td><td>Empty</td><td>Another relay to host through, as <code>host</code> or <code>host:port</code>. Empty uses the server's own.</td></tr>
    <tr><td><code>data_dir</code></td><td>Own folder</td><td>Where galaxies, players and mods are kept: <code>solarsim-server-data</code> unless you say otherwise.</td></tr>
    <tr><td><code>port</code></td><td><code>47620</code></td><td>1024 to 65534, or from 1025 with the web map on.</td></tr>
    <tr><td><code>max_players</code></td><td><code>256</code></td><td>1 to 256.</td></tr>
    <tr><td><code>speed_index</code></td><td><code>3</code></td><td>0 to 6: 0.25&times;, 0.5&times;, 0.75&times;, 1&times;, 1.5&times;, 2&times;, 4&times;.</td></tr>
    <tr><td><code>pause_when_empty</code></td><td><code>false</code></td><td>Stops the clock while nobody plays.</td></tr>
    <tr><td><code>autosave_seconds</code></td><td><code>300</code></td><td>30 to 86400.</td></tr>
    <tr><td><code>log_retention_days</code></td><td><code>30</code></td><td>1 to 365.</td></tr>
  </tbody>
</table>
<h4><code>galaxy</code></h4>
<table>
  <thead><tr><th>Setting</th><th>Default</th><th>Meaning</th></tr></thead>
  <tbody>
    <tr><td><code>seed</code></td><td><code>random</code></td><td><code>random</code>, or 0 to 999999.</td></tr>
    <tr><td><code>shape</code></td><td><code>spiral</code></td><td><code>spiral</code> <code>barred_spiral</code> <code>elliptical</code> <code>ring</code> <code>irregular</code></td></tr>
    <tr><td><code>stars</code></td><td><code>330</code></td><td>50 to 2000, in steps of 10.</td></tr>
    <tr><td><code>habitable_percentage</code></td><td><code>50</code></td><td>Stars with living worlds: 0 to 100, in steps of 5.</td></tr>
    <tr><td><code>hyperlanes</code></td><td><code>normal</code></td><td><code>sparse</code> <code>normal</code> <code>dense</code> <code>very_dense</code></td></tr>
    <tr><td><code>hazard_percentage</code></td><td><code>30</code></td><td>Hazard stars: 0 to 50, in steps of 10.</td></tr>
    <tr><td><code>reveal_map</code></td><td><code>false</code></td><td>The whole map is known from the start.</td></tr>
    <tr><td><code>fog_of_war</code></td><td><code>false</code></td><td>Hides other civilizations' territory from players without diplomatic access to it.</td></tr>
    <tr><td><code>computer_civilizations</code></td><td><code>true</code></td><td>Computer-run civilizations to meet, trade with and fight.</td></tr>
    <tr><td><code>native_peoples</code></td><td><code>true</code></td><td>From snapshot6, Experimental: <a href="#native-peoples-and-planet-map">peoples</a> who can't travel in space yet.</td></tr>
    <tr><td><code>scenario</code></td><td>Empty</td><td>A mod's <a href="#registry-gamemodes">game mode</a>, such as <code>mymod:last_stand</code>. Co-op only in snapshot6; from snapshot7 for Versus servers too. From snapshot8, a server where this is empty begins in the ages of an installed mod that has them; <code>none</code> begins in space.</td></tr>
    <tr><td><code>worldgen</code></td><td>Empty</td><td>A mod's <a href="#registry-worldgen">galaxy type</a>, such as <code>mymod:frozen_reach</code>.</td></tr>
  </tbody>
</table>
<h4><code>map</code></h4>
<table>
  <thead><tr><th>Setting</th><th>Default</th><th>Meaning</th></tr></thead>
  <tbody>
    <tr><td><code>enabled</code> <code>public</code></td><td>true, true</td><td>A read-only web map on the port below the server's, and whether other computers can open it.</td></tr>
  </tbody>
</table>
<h4><code>relay</code></h4>
<table>
  <thead><tr><th>Setting</th><th>Default</th><th>Meaning</th></tr></thead>
  <tbody>
    <tr><td><code>public</code></td><td><code>false</code></td><td>Lets players list the public rooms of this relay.</td></tr>
    <tr><td><code>connections_per_ip</code></td><td><code>256</code></td><td>8 to 1024, for players who share an address.</td></tr>
    <tr><td><code>no_browser</code> <code>no_upnp</code></td><td>true, true</td><td>Don't open the panel in a browser, and don't ask the router to open the port.</td></tr>
  </tbody>
</table>
<h4><code>mods</code></h4>
<pre><code>mods:
  enabled: true
  push_client_mods: true   # send players the UNIVERSAL mods they don't have
  max_push_mb: 32          # all mods sent to one player together
  allowed_http_hosts: ""   # hosts for server.http(), with commas between
  trusted_mods: ""         # id=sha256 of mods that run even if the sandbox check refuses them

  # from 0.8.8c8.7-snapshot3
  blocked_mods: ""         # ids of mods that never start here
  denied_permissions: ""   # such as some_mod:players, *:http
  command_access: ""       # such as gift=operator, some_mod:motd=nobody
  max_packets_per_second: 40       # from the mods of one player
  max_packet_kb_per_second: 512
  max_tasks: 1024          # scheduled tasks one mod can have waiting
  max_tick_ms: 0           # stop a mod that takes longer of each tick; 0 = no limit</code></pre>
<h3>CLI &amp; Live Console Commands (AMP &amp; Server Panel)</h3>
<pre><code>java -jar SolarSimServer.jar mods list
java -jar SolarSimServer.jar mods search antimatter
java -jar SolarSimServer.jar mods install antimatter_frontier
java -jar SolarSimServer.jar mods remove antimatter_frontier
java -jar SolarSimServer.jar mods sync antimatter_frontier,example_server_admin

# Live inside the running server console:
mods list
mods reload

# 0.8.8c8.7-snapshot3 and later:
kick &lt;id or name&gt; [reason]
ban &lt;id or name&gt; [reason]
unban &lt;name&gt;
bans

# 0.8.8c8.7-snapshot1 and later:
mods override list
mods override approve &lt;modId&gt; &lt;category|target&gt; &lt;sha256&gt;
mods override revoke &lt;category|target&gt;</code></pre>
<p>See <a href="#registry-overrides">Vanilla Overrides</a> for how approval works.</p>
<h3>Complete Example 1: Server Admin Mod</h3>
<pre><code>public class ServerAdminMod implements SolarSimMod {
    @Override
    public void onLoad(ModContext ctx) {
        ctx.commands().registerOperator("gift", "Grant credits", "/gift &lt;amount&gt;", cmd -&gt; {
            double amt = cmd.args().isEmpty() ? 500.0 : Double.parseDouble(cmd.args().get(0));
            cmd.sender().flatMap(PlayerHandle::empire).ifPresentOrElse(emp -&gt; {
                emp.addResource(VanillaIds.RES_CREDITS, amt);
                cmd.reply("Granted " + amt + " Credits.");
            }, () -&gt; cmd.error("No active empire."));
        });
        ctx.events().subscribe(ServerEvents.PlayerJoinEvent.class, e -&gt;
            e.player.sendMessage("[MOTD] Welcome, " + e.player.displayName() + "!"));
    }
}</code></pre>
<h3>Complete Example 2: Client Telemetry HUD Widget</h3>
<pre><code>public class TelemetryHudMod implements SolarSimMod {
    @Override
    public void onLoad(ModContext ctx) {
        ctx.client().ifPresent(client -&gt; client.ui().registerHudWidget(new ModHudWidget() {
            @Override public ModId id() { return ModId.of("example_client_hud:telemetry"); }
            @Override public Anchor anchor() { return Anchor.TOP_RIGHT; }
            @Override public float widthDp() { return 148f; }
            @Override public float heightDp() { return 44f; }
            @Override public void render(ModCanvas c, float x, float y, float w, float h, float d) {
                c.drawRoundRect(x, y, x + w, y + h, 8f * d, 0xBB0B1626, true, 0f);
                c.drawRoundRect(x, y, x + w, y + h, 8f * d, 0xFF39A0FF, false, 1.2f * d);
                String day = client.primaryEmpire().map(e -&gt; "DAY " + Math.round(e.day())).orElse("SANDBOX");
                String sys = client.galaxy().map(g -&gt; g.systemCount() + " STARS").orElse("");
                c.drawText(day, x + 10f * d, y + 18f * d, 11f * d, 0xFFE6F4FF, true);
                c.drawText(sys, x + 10f * d, y + 34f * d, 9.5f * d, 0xFF8CC4FF, false);
            }
        }));
    }
}</code></pre>
<h3>Web Server Panel &amp; CubeCoders AMP Template</h3>
<p>Open <strong><a href="https://solarsim.fun/server-panel">solarsim.fun/server-panel</a> &rarr; Mods</strong> to search server-compatible mods, install/remove verified archives, and reload live. New galaxy options there also cover native peoples, a mod's game mode and a mod's galaxy type on servers that support them. On CubeCoders AMP, the matching template settings come once the stable server version supports them; until then the console takes <code>mods install</code>, <code>mods remove</code> and <code>mods sync</code>.</p>`,
  },
  {
    id: "console-idevice-modding",
    group: "Consoles & Apple",
    title: "Console & iDevice Modding (8 Platforms)",
    summary: "Run verified declarative mods, assets, and rules across iOS/iPadOS, tvOS, Xbox UWP, PS Vita, and Nintendo Wii.",
    body: `
<p><strong>Public:</strong> SolarSim Civ <code>0.9.0c2</code> (<code>Net.PROTO = 87</code>) with SDK <code>0.3.0</code> is the default download. Civ <code>0.8.8c8.6</code> introduced declarative mods on the 8 platform IDs. In both, JVM/DEX still skip on TeaVM, and a hybrid archive must play from JSON on every native platform it advertises.</p>
<div class="callout"><strong>Why Consoles &amp; iDevices Run Declarative Mods Only:</strong> Ports built with TeaVM-C AOT have no JVM/JIT runtime and must comply with Apple App Store, Xbox UWP, and Wii/Vita memory limits. On those 5 targets, mods execute <strong>only</strong> SHA-256 / Ed25519 verified declarative content (<code>data/{resources,techs,craft,species,events,lore,rules}/*.json</code>, plus <code>data/overrides/**/*.json</code> in the snapshot) and <code>assets/*</code> — zero dynamic code execution.</div>
<div class="callout"><strong>New in <code>0.8.8c8.7-snapshot4</code>:</strong> <a href="#scripts">scripts</a> run on all five as well, inside the game's own interpreter and only on the game. iOS, tvOS and Xbox also get mods' screens. Java stays limited to Android, desktop and dedicated servers. Apple's and Microsoft's store rules on downloaded scripts haven't been checked; today's builds are sideloaded.</div>
<h3>Granular 8-Platform Matrix</h3>
<table>
  <thead><tr><th>Platform ID</th><th>Runtime</th><th>Execution Model</th><th>Persistent <code>mods/</code> Path</th><th>Max Decompressed Mod Heap Budget</th></tr></thead>
  <tbody>
    <tr><td><code>android</code></td><td>ART / DEX</td><td><code>classes.dex</code> + data + rules + assets</td><td><code>/sdcard/Android/data/net.notaglitch.SolarSim/files/mods/</code></td><td>64 MB</td></tr>
    <tr><td><code>desktop</code></td><td>JVM 17+</td><td><code>.class</code> + data + rules + assets</td><td><code>~/.solarsim/mods/</code></td><td>64 MB</td></tr>
    <tr><td><code>server</code></td><td>JVM 17+</td><td><code>.class</code> + data + rules + assets</td><td><code>&lt;data&gt;/mods/</code></td><td>64 MB</td></tr>
    <tr><td><code>ios</code></td><td>TeaVM-C (Metal)</td><td>data + rules + assets</td><td><code>Documents/mods/</code> (visible in Apple Files app)</td><td>24 MB</td></tr>
    <tr><td><code>tvos</code></td><td>TeaVM-C (Metal)</td><td>data + rules + assets</td><td><code>Library/Caches/mods/</code></td><td>24 MB</td></tr>
    <tr><td><code>xbox</code></td><td>TeaVM-C (D3D11 UWP)</td><td>data + rules + assets</td><td><code>LocalFolder/mods/</code></td><td>24 MB</td></tr>
    <tr><td><code>vita</code></td><td>TeaVM-C (vita2d/GXM)</td><td>data + rules + assets</td><td><code>ux0:data/SolarSimCiv/mods/</code></td><td>24 MB</td></tr>
    <tr><td><code>wii</code></td><td>TeaVM-C (libogc GX)</td><td>data + rules + assets</td><td><code>sd:/apps/solarsimciv/mods/</code> (or USB HDD)</td><td>4 MB</td></tr>
  </tbody>
</table>
<h3>Hybrid Mod Packaging</h3>
<p>A single <code>.ssmod</code> archive can target <strong>all 8 platforms simultaneously</strong>:</p>
<pre><code>solarsim {
    modId.set("antimatter_frontier")
    side.set("universal")
    platforms.set(listOf("android", "desktop", "server", "ios", "tvos", "xbox", "vita", "wii"))
    entrypoint.set("com.example.content.AntimatterMod") // runs on Android/Desktop/Server
}</code></pre>
<p>When loaded on Android, Desktop, or Server, the sandbox runs both the Java bytecode entrypoint and all declarative JSON files. When loaded on iOS, tvOS, Xbox, PS Vita, or Wii, the TeaVM-C loader verifies <code>META-INF/SOLARSIM.MF</code> (SHA-256) and optional <code>META-INF/SOLARSIM.SIG</code> (pure-Java RFC 8032 Ed25519), skips Java bytecode, and runs all <code>data/*.json</code>, <code>data/rules/*.json</code>, and <code>assets/*</code> natively.</p>
<h3>Multiplayer Server Push on Consoles</h3>
<p>When joining a modded server on Wii, Vita, Xbox, iOS, or tvOS, the Consent Dialog inspects each offered mod's <code>platforms</code> list. Compatible data/rules/asset mods are downloaded into memory (ephemeral, wiped on disconnect). If a server requires a JVM/DEX-only mod not compatible with that console, the client clearly explains why and cancels cleanly.</p>
<p>A mod with both Java and data can be joined. The console or Apple player runs its data, and from snapshot3 the host applies its Java rules to what they do.</p>`,
  },
  {
    id: "declarative-rules",
    group: "Consoles & Apple",
    title: "Declarative Rules (data/rules/*.json)",
    summary: "Complete RuleDef schema: triggers, conditions, actions, and console-safe scripting across all 8 platforms.",
    body: `
<p>Place declarative rule files in <code>src/main/resources/data/rules/*.json</code>. Rules are designed to execute consistently on <strong>Android, Desktop, Server, iOS/iPadOS, tvOS, Xbox, PS Vita, and Nintendo Wii</strong> — no Java bytecode required.</p>
<h3>Supported Triggers</h3>
<ul>
  <li><code>day_elapsed</code> — Evaluated whenever a simulation day passes.</li>
  <li><code>colony_founded</code> — Evaluated when a new colony is established.</li>
  <li><code>tech_researched</code> — Evaluated when a technology is unlocked.</li>
  <li><code>craft_launched</code> — Evaluated when a spacecraft is launched.</li>
  <li><code>galaxy_loaded</code> — Evaluated when a new or saved galaxy finishes loading.</li>
</ul>
<h3>Condition Object</h3>
<table>
  <thead><tr><th>Field</th><th>Type</th><th>Description</th></tr></thead>
  <tbody>
    <tr><td><code>everyDays</code></td><td>integer</td><td>If &gt; 0, only fire when <code>day &gt; 0 &amp;&amp; day % everyDays == 0</code>.</td></tr>
    <tr><td><code>minDay</code></td><td>integer</td><td>Minimum elapsed day before the rule may trigger.</td></tr>
    <tr><td><code>techId</code></td><td>string</td><td>Optional matching/required tech ID (default namespace = mod ID).</td></tr>
    <tr><td><code>craftId</code></td><td>string</td><td>Optional matching craft ID for <code>craft_launched</code>.</td></tr>
    <tr><td><code>speciesId</code></td><td>string</td><td>Optional species identifier filter.</td></tr>
  </tbody>
</table>
<h3>Supported Actions</h3>
<table>
  <thead><tr><th>Action <code>type</code></th><th>Fields Used</th><th>Effect</th></tr></thead>
  <tbody>
    <tr><td><code>add_resource</code></td><td><code>targetId</code>, <code>amount</code></td><td>Adds <code>amount</code> to the civilization's custom mod resource (stored in <code>civ.mods.&lt;slot&gt;</code>).</td></tr>
    <tr><td><code>add_modifier</code></td><td><code>modifierKey</code>, <code>amount</code></td><td>Applies a multiplier under the rule's ID in <code>ModCivState</code>.</td></tr>
    <tr><td><code>unlock_tech</code></td><td><code>targetId</code></td><td>Unlocks a custom technology ID in <code>ModCivState</code>.</td></tr>
    <tr><td><code>toast</code></td><td><code>message</code></td><td>Displays an in-game notification toast to the player.</td></tr>
    <tr><td><code>broadcast</code></td><td><code>message</code></td><td>Broadcasts a message to server players (or displays locally in single-player).</td></tr>
  </tbody>
</table>
<h3>Example Rule (<code>data/rules/antimatter_stipend.json</code>)</h3>
<pre><code>{
  "id": "example_content:antimatter_stipend",
  "name": "Antimatter Stipend",
  "trigger": "day_elapsed",
  "condition": {
    "everyDays": 15,
    "minDay": 15
  },
  "actions": [
    {
      "type": "add_resource",
      "targetId": "example_content:antimatter",
      "amount": 2.0
    },
    {
      "type": "toast",
      "message": "Antimatter containment yielded +2 AM"
    }
  ]
}</code></pre>`,
  },
];
