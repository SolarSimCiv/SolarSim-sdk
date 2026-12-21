export const DOC_SECTIONS = [
  {
    id: "multiplatform",
    group: "Getting Started",
    title: "Multiplatform Support & Compatibility",
    summary: "Windows, Linux, macOS, Android, dedicated servers, iOS/iPadOS, Apple TV, Xbox, PS Vita and Wii: runtimes, release status, cross-play and testing.",
    body: `
<div class="callout callout-info"><strong>[CURRENTLY BROKEN] Release status:</strong> SolarSim Civ Alpha 0.8.8c8.6 (protocol 78) introduces official mod support and the SolarSim SDK. Platform compatibility and mod capabilities may vary by runtime.</div>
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
<p>Use declarative JSON resources, technologies, crafting, species, events, lore and rules plus assets for the broadest compatibility. Java entrypoints execute only on JVM/DEX targets; native targets skip executable bytecode. A hybrid archive must remain functional without its Java entrypoint on every native target it advertises. See <a href="#console-idevice-modding">native modding</a> and <a href="#declarative-rules">declarative rules</a>.</p>
<h3>Multiplayer and saves</h3>
<p>Clients and servers must use compatible network protocols. A c8.5 client cannot be assumed compatible with a protocol-78 server. Required universal mods must support the joining client's platform; review the consent dialog and test rejection of incompatible mods. Server-only mods do not require client Java execution. Back up worlds before changing versions or mod sets; cross-platform save portability should be tested rather than assumed.</p>
<h3>Input, rendering and resource budgets</h3>
<p>Test touch, mouse/keyboard and controller navigation as appropriate, including focus, back/cancel, small displays, text clipping and scrolling. Use the platform's documented mod memory budget, especially the Wii's 4 MB limit; keep assets small and avoid relying on desktop-only APIs. See <a href="#client-ui-audio">client UI and audio</a> for API details.</p>
<h3>Platform validation</h3>
<p>Alpha 0.8.8c8.6 builds are available through the official downloads page. Native console and Apple builds remain experimental; successful builds do not establish full gameplay or mod compatibility on physical hardware. Test mods on each advertised target.</p>
<p>Use <a href="https://solarsim.fun/downloads">official downloads</a> for released builds and <a href="https://mods.solarsim.fun">the mod hub</a> for published mod compatibility. No retail console store availability is implied.</p>`,
  },
  {
    id: "quickstart",
    group: "Getting Started",
    title: "Quick Start & Project Setup",
    summary: "Everything you need to create, build, sandbox-verify, DEX-compile, and run your first SolarSim Civ mod across JVM, Android and native console targets.",
    body: `
<p>The <strong>SolarSim Modding SDK</strong> packages a hybrid <code>.ssmod</code>: declarative JSON (and assets) for every advertised platform, plus optional Java 17 bytecode (JVM <code>.class</code> + Android <code>classes.dex</code>) for Android, Desktop, and Dedicated Server — with <strong>zero Android SDK required</strong>.</p>
<div class="callout"><strong>Public release:</strong> SolarSim Civ <code>0.8.8c8.6</code> (<code>Net.PROTO = 78</code>) and SDK <code>0.1.0-0.8.8c8.6</code> on the CDN. Older game versions cannot load mods.</div>
<div class="callout"><strong>In development (this checkout):</strong> SDK <code>0.1.1-0.8.8c8.7-snapshot1</code> targets Civ <code>0.8.8c8.7-snapshot1</code> (<code>Net.PROTO = 79</code>). The New Project wizard only lists that snapshot until the next one ships the same hybrid loader. CDN Downloads stay on 0.1.0 until this SDK is published.</div>
<p>For Windows, Linux, macOS, Apple devices and console targets, see <a href="#multiplatform">Multiplatform support</a> before choosing your manifest and runtime. Native ports use declarative content rather than executable Java mods.</p><h3>Requirements</h3>
<ul>
  <li><strong>JDK 17+</strong> (JDK 21 recommended for the IntelliJ plugin; compiled mod bytecode always targets Java 17).</li>
  <li><strong>Gradle 8/9</strong> (included via <code>./gradlew</code> wrapper).</li>
  <li><strong>Optional:</strong> IntelliJ IDEA 2024.2+ or Android Studio (<code>sinceBuild = "242"</code>) for the visual SDK plugin.</li>
  <li><strong>No Android SDK needed:</strong> <code>solarsim-gradle-plugin</code> bundles <code>com.android.tools:r8:8.7.18</code> and runs D8 in-process.</li>
</ul>
<h3>Option 1: IntelliJ IDEA / Android Studio Plugin</h3>
<ol>
  <li>For the published SDK, install the ZIP from <a href="https://docs.solarsim.fun/downloads">SDK Downloads</a>. For this in-development 0.1.1 checkout, run <code>:solarsim-intellij-plugin:buildPlugin</code> and install the ZIP from <code>solarsim-intellij-plugin/build/distributions/</code> via <strong>Settings &rarr; Plugins &rarr; Gear &rarr; Install Plugin from Disk</strong>.</li>
  <li>Open <strong>File &rarr; New &rarr; Project &rarr; SolarSim Mod</strong>.</li>
  <li>Pick <strong>game version</strong> (currently only <code>0.8.8c8.7-snapshot1</code> — the first hybrid JSON loader), <strong>target side</strong> (universal / client / dedicated server), and a <strong>platform preset</strong> (all 8, JVM+Android, consoles &amp; Apple, or custom checkboxes). The wizard always writes a hybrid JSON pack under <code>data/</code>; Java is optional and skipped on TeaVM consoles.</li>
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
    id("net.notaglitch.solarsim.mod") version "0.1.1-0.8.8c8.7-snapshot1"
}

group = "com.example.mymod"
version = "1.0.0"

solarsim {
    modId.set("my_mod")
    modName.set("My SolarSim Mod")
    modVersion.set("1.0.0")
    minGameVersion.set("0.8.8c8.7-snapshot1")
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
<p>The SDK repository builds cleanly on <code>ubuntu-latest</code> with Temurin Java 21 + Node 22 and zero Android SDK. Tagging <code>v*</code> publishes <code>solarsim-api</code>, <code>solarsim-sandbox</code>, and <code>solarsim-gradle-plugin</code> to GitHub Packages and attaches JARs, the IntelliJ plugin ZIP, and the AMP template ZIP to a GitHub Release.</p>`,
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
    <tr><td><code>apiVersion</code></td><td>string</td><td>No</td><td><code>"0.1.0"</code></td><td>Target SolarSim SDK API version (<code>ModContext.API_VERSION</code>).</td></tr>
    <tr><td><code>minGameVersion</code></td><td>string</td><td>No</td><td><code>"0.8.8c8.6"</code> if omitted from the archive; Gradle/wizard default in SDK 0.1.1 is <code>"0.8.8c8.7-snapshot1"</code></td><td>Minimum SolarSim Civ version. Hybrid JSON on consoles requires the snapshot1 loader.</td></tr>
    <tr><td><code>side</code></td><td>string</td><td>No</td><td><code>"universal"</code></td><td><code>"universal"</code>, <code>"server"</code>, or <code>"client"</code>.</td></tr>
    <tr><td><code>platforms</code></td><td>string[]</td><td>No</td><td>From <code>side</code></td><td>Explicit non-empty subset of the 8 granular platforms: <code>["android", "desktop", "server", "ios", "tvos", "xbox", "vita", "wii"]</code>.</td></tr>
    <tr><td><code>description</code></td><td>string</td><td>No</td><td><code>""</code></td><td>Short summary shown in Mods Manager &amp; consent dialog.</td></tr>
    <tr><td><code>authors</code></td><td>string[]</td><td>No</td><td><code>[]</code></td><td>Author or studio names.</td></tr>
    <tr><td><code>entrypoint</code></td><td>string</td><td>No</td><td><code>null</code></td><td>Shared <code>SolarSimMod</code> implementation class name.</td></tr>
    <tr><td><code>clientEntrypoint</code></td><td>string</td><td>No</td><td><code>null</code></td><td>Optional client-only override class (takes priority when running on Android/Desktop).</td></tr>
    <tr><td><code>serverEntrypoint</code></td><td>string</td><td>No</td><td><code>null</code></td><td>Optional server-only override class (takes priority on Dedicated Servers).</td></tr>
    <tr><td><code>packages</code></td><td>string[]</td><td>No</td><td><code>[]</code></td><td>Mod-owned Java package prefixes allowed by the bytecode sandbox verifier.</td></tr>
    <tr><td><code>downloadUrl</code></td><td>string (URI)</td><td>No</td><td><code>null</code></td><td>Optional canonical download URL.</td></tr>
    <tr><td><code>capabilities</code></td><td>string[]</td><td>No</td><td><code>[]</code></td><td>Optional declared capability hints.</td></tr>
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
  "minGameVersion": "0.8.8c8.7-snapshot1",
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
    <tr><td><code>sdkVersion</code></td><td><code>Property&lt;String&gt;</code></td><td><code>"0.1.1-0.8.8c8.7-snapshot1"</code></td><td>SDK artifact version used for the <code>compileOnly</code> dependency. Published CDN coordinates remain <code>0.1.0-0.8.8c8.6</code> until this version is released.</td></tr>
    <tr><td><code>apiVersion</code></td><td><code>Property&lt;String&gt;</code></td><td><code>"0.1.0"</code></td><td>Target runtime API compatibility version declared in the mod manifest; independent of the SDK artifact version.</td></tr>
    <tr><td><code>minGameVersion</code></td><td><code>Property&lt;String&gt;</code></td><td><code>"0.8.8c8.7-snapshot1"</code></td><td>Minimum compatible SolarSim Civ version for new Gradle projects in this SDK.</td></tr>
    <tr><td><code>side</code></td><td><code>Property&lt;String&gt;</code></td><td><code>"universal"</code></td><td><code>"universal"</code>, <code>"server"</code>, or <code>"client"</code>.</td></tr>
    <tr><td><code>platforms</code></td><td><code>ListProperty&lt;String&gt;</code></td><td>from <code>side</code></td><td>Any non-empty subset of <code>android</code>, <code>desktop</code>, <code>server</code>, <code>ios</code>, <code>tvos</code>, <code>xbox</code>, <code>vita</code>, <code>wii</code>.</td></tr>
    <tr><td><code>description</code></td><td><code>Property&lt;String&gt;</code></td><td><code>""</code></td><td>Description written into <code>mod.json</code>.</td></tr>
    <tr><td><code>authors</code></td><td><code>ListProperty&lt;String&gt;</code></td><td><code>[]</code></td><td>Author list.</td></tr>
    <tr><td><code>entrypoint</code></td><td><code>Property&lt;String&gt;</code></td><td>unset</td><td>Common entrypoint class.</td></tr>
    <tr><td><code>clientEntrypoint</code></td><td><code>Property&lt;String&gt;</code></td><td>unset</td><td>Client-only entrypoint override.</td></tr>
    <tr><td><code>serverEntrypoint</code></td><td><code>Property&lt;String&gt;</code></td><td>unset</td><td>Server-only entrypoint override.</td></tr>
    <tr><td><code>allowedPackages</code></td><td><code>ListProperty&lt;String&gt;</code></td><td><code>[]</code></td><td>Allowed internal package prefixes for bytecode verifier.</td></tr>
    <tr><td><code>downloadUrl</code></td><td><code>Property&lt;String&gt;</code></td><td>unset</td><td>Optional download URL written to <code>mod.json</code>.</td></tr>
    <tr><td><code>archiveFormat</code></td><td><code>Property&lt;String&gt;</code></td><td><code>"ssmod"</code></td><td>Primary output format wired to <code>build</code> (<code>"ssmod"</code> or <code>"jar"</code>).</td></tr>
    <tr><td><code>alsoBuildJar</code></td><td><code>Property&lt;Boolean&gt;</code></td><td><code>false</code></td><td>Emit <code>.jar</code> alongside <code>.ssmod</code> when running <code>buildMod</code>.</td></tr>
    <tr><td><code>dexEnabled</code></td><td><code>Property&lt;Boolean&gt;</code></td><td><code>true</code></td><td>Enable in-process D8 compilation (automatically skipped when <code>android</code> is not targeted).</td></tr>
    <tr><td><code>minAndroidApi</code></td><td><code>Property&lt;Int&gt;</code></td><td><code>21</code></td><td>D8 <code>minApiLevel</code> (Android 5.0–16).</td></tr>
    <tr><td><code>addApiDependency</code></td><td><code>Property&lt;Boolean&gt;</code></td><td><code>true</code></td><td>Auto-add <code>compileOnly("net.notaglitch.solarsim:solarsim-api:...")</code>.</td></tr>
  </tbody>
</table>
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
  <li><strong>New Project Wizard:</strong> <em>File &rarr; New &rarr; Project &rarr; SolarSim Mod</em> chooses game version (<code>0.8.8c8.7-snapshot1</code>), side (universal / client / server), and all eight platforms, then always scaffolds a hybrid JSON pack plus an optional Java entrypoint for JVM/Android hosts.</li>
  <li><strong>Live Sandbox Violation Inspector:</strong> Highlights disallowed imports/calls (e.g. <code>java.io.File</code>, <code>Runtime.exec</code>, <code>Thread</code>, <code>native</code>) right in the Java editor using the exact same <code>SandboxPolicy</code> rules as the game loader, with Quick-Fixes (remove <code>native</code> modifier, show SDK replacement hint).</li>
  <li><strong>6 Bundled JSON Schemas:</strong> Full validation &amp; autocomplete for <code>mod.json</code>, <code>data/techs/*.json</code>, <code>data/craft/*.json</code>, <code>data/species/*.json</code>, <code>data/resources/*.json</code>, and <code>data/events/*.json</code>.</li>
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
    <tr><td><code>client()</code></td><td><code>Optional&lt;ClientHandle&gt;</code></td><td>Present on Android and Desktop clients.</td></tr>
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
    title: "Event System (All 38 Events)",
    summary: "Complete reference for EventBus, EventPriority, CancellableEvent, and all 9 ServerEvents, 21 SimulationEvents, and 8 ClientEvents.",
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
<h3><code>SimulationEvents</code> (21 Events)</h3>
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
    <tr><td><code>GoalCompletedEvent</code></td><td>No</td><td><code>EmpireHandle empire</code>, <code>int goalIndex</code>, <code>String goalName</code></td></tr>
    <tr><td><code>AscensionVictoryEvent</code></td><td>No</td><td><code>EmpireHandle empire</code>, <code>long day</code></td></tr>
    <tr><td><code>PirateRaidEvent</code></td><td>Yes</td><td><code>StarSystemHandle system</code>, <code>double severity</code></td></tr>
    <tr><td><code>HazardTriggeredEvent</code></td><td>Yes</td><td><code>StarSystemHandle system</code>, <code>String hazardType</code></td></tr>
  </tbody>
</table>
<h3><code>ClientEvents</code> (8 Events)</h3>
<table>
  <thead><tr><th>Event</th><th>Cancellable</th><th>Fields &amp; Methods</th></tr></thead>
  <tbody>
    <tr><td><code>ClientStartedEvent</code></td><td>No</td><td><code>ClientHandle client</code></td></tr>
    <tr><td><code>ScreenChangedEvent</code></td><td>No</td><td><code>int previousScreen</code>, <code>int newScreen</code></td></tr>
    <tr><td><code>HudRenderEvent</code></td><td>No</td><td><code>ModCanvas canvas</code>, <code>float width</code>, <code>float height</code>, <code>float density</code></td></tr>
    <tr><td><code>WorldRenderEvent</code></td><td>No</td><td><code>ModCanvas canvas</code>, <code>float width</code>, <code>float height</code>, <code>int currentSystemId</code></td></tr>
    <tr><td><code>GalaxyMapRenderEvent</code></td><td>No</td><td><code>ModCanvas canvas</code>, <code>float width</code>, <code>float height</code>, <code>float panX</code>, <code>float panY</code>, <code>float zoom</code></td></tr>
    <tr><td><code>InputKeyEvent</code></td><td>Yes</td><td><code>int keyCode</code>, <code>char keyChar</code>, <code>boolean pressed</code></td></tr>
    <tr><td><code>InputPointerEvent</code></td><td>Yes</td><td><code>int action</code> (<code>ACTION_DOWN=0</code>, <code>ACTION_MOVE=1</code>, <code>ACTION_UP=2</code>), <code>float x</code>, <code>float y</code>, <code>int pointerId</code></td></tr>
    <tr><td><code>SoundPlayEvent</code></td><td>Yes</td><td><code>soundId()</code>, <code>setSoundId(id)</code>, <code>volume()</code>, <code>setVolume(0..2)</code></td></tr>
  </tbody>
</table>`,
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
<h3><code>ModScheduler</code> (Replaces <code>Thread</code> / <code>Timer</code> / <code>Executors</code>)</h3>
<p>All scheduled tasks are automatically cancelled when a mod disables, unloads, or a multiplayer session ends.</p>
<ul>
  <li><code>ScheduledTask runLater(long delayTicks, Runnable task)</code></li>
  <li><code>ScheduledTask runRepeating(long initialDelayTicks, long periodTicks, Runnable task)</code></li>
  <li><code>ScheduledTask runAsync(Runnable task)</code></li>
  <li><code>ScheduledTask</code>: <code>cancel()</code>, <code>isCancelled()</code></li>
</ul>`,
  },
  {
    id: "simulation",
    group: "Simulation & Server",
    title: "Simulation Facades, Modifiers & VanillaIds",
    summary: "Complete method tables for Galaxy, StarSystem, Body, Empire, Colony, Craft, all 14 ModifierKey values, and VanillaIds.",
    body: `
<h3><code>GalaxyHandle</code></h3>
<p><code>name()</code>, <code>seed()</code>, <code>systemCount()</code>, <code>systems()</code>, <code>system(id)</code>, <code>findSystemByName(name)</code>, <code>metadata(key)</code>, <code>setMetadata(key, value)</code></p>
<h3><code>StarSystemHandle</code></h3>
<p><code>id()</code>, <code>name()</code>, <code>setName(name)</code>, <code>starType()</code>, <code>isHazard()</code>, <code>isVisited()</code>, <code>setVisited(visited)</code>, <code>bodies()</code>, <code>hyperlaneNeighbors()</code></p>
<h3><code>BodyHandle</code></h3>
<p><code>index()</code>, <code>systemId()</code>, <code>name()</code>, <code>planetType()</code>, <code>mass()</code>, <code>radius()</code>, <code>orbitRadius()</code>, <code>colony()</code></p>
<h3><code>EmpireHandle</code></h3>
<p><code>name()</code>, <code>speciesId()</code>, <code>day()</code>, <code>hasWon()</code>, <code>resource(id)</code>, <code>setResource(id, amt)</code>, <code>addResource(id, delta)</code>, <code>consumeResource(id, amt)</code>, <code>allResources()</code>, <code>totalPopulation()</code>, <code>colonySystems()</code>, <code>colonies()</code>, <code>craft()</code>, <code>hasTech(id)</code>, <code>unlockTech(id)</code>, <code>addModifier(sourceId, key, mult)</code>, <code>removeModifier(sourceId, key)</code>, <code>modifier(key)</code></p>
<h3><code>ColonyHandle</code></h3>
<p><code>systemId()</code>, <code>bodyIndex()</code>, <code>bodyName()</code>, <code>population()</code>, <code>addPopulation(delta)</code>, <code>maxPopulation()</code>, <code>morale()</code>, <code>setMorale(morale)</code>, <code>customDailyRates()</code>, <code>setCustomDailyRate(resourceId, rate)</code></p>
<h3><code>CraftHandle</code></h3>
<p><code>id()</code>, <code>kindId()</code>, <code>systemId()</code>, <code>targetBodyIndex()</code>, <code>fuel()</code>, <code>hull()</code>, <code>setHull(hull)</code>, <code>isStation()</code></p>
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
<h3><code>PlayerHandle</code></h3>
<p><code>seatId()</code>, <code>accountId()</code>, <code>displayName()</code>, <code>isOperator()</code>, <code>empire()</code>, <code>sendMessage(msg)</code>, <code>sendToast(msg)</code>, <code>sendPacket(channel, payload)</code>, <code>kick(reason)</code></p>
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
  </tbody>
</table>`,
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
</table>`,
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
    <tr><td><code>costs</code> / <code>upkeep</code> / <code>dailyProduction</code></td><td>map</td><td>No</td><td>Resource ID &rarr; amount (supports both vanilla &amp; custom mod resources!).</td></tr>
    <tr><td><code>icon</code></td><td>string</td><td>No</td><td>Optional icon asset path.</td></tr>
  </tbody>
</table>`,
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
  "resourceNameOverrides": { "solarsim:food": "Crystal Energy" }
}</code></pre>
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
);</code></pre>`,
  },
  {
    id: "client-ui-audio",
    group: "Client UI, Rendering & Audio",
    title: "Client UI, ModCanvas, Overlays, Audio & Assets",
    summary: "Platform-neutral UI widgets, panels, body actions, galaxy map layers, 2D canvas drawing, OGG audio, and assets.",
    body: `
<p>All client APIs are <strong>platform-neutral</strong> — they run identically on Android <code>Canvas</code> and Desktop Java2D with zero <code>android.*</code> or <code>java.awt.*</code> imports.</p>
<h3><code>ClientHandle</code> &amp; <code>ModUi</code></h3>
<ul>
  <li><code>ClientHandle</code>: <code>currentScreen()</code>, <code>galaxy()</code>, <code>primaryEmpire()</code>, <code>ui()</code>, <code>audio()</code>.</li>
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
<h3>All 12 <code>ModCanvas</code> Drawing Primitives</h3>
<ul>
  <li>State: <code>save()</code>, <code>restore()</code>, <code>translate(dx, dy)</code>, <code>scale(sx, sy)</code>, <code>clipRect(l, t, r, b)</code></li>
  <li>Shapes: <code>drawRect(l, t, r, b, argb, fill, strokeWidth)</code>, <code>drawRoundRect(l, t, r, b, radius, argb, fill, strokeWidth)</code>, <code>drawCircle(cx, cy, r, argb, fill, strokeWidth)</code>, <code>drawLine(x1, y1, x2, y2, argb, strokeWidth)</code></li>
  <li>Text &amp; Images: <code>drawText(text, x, y, size, argb, bold)</code>, <code>measureText(text, size, bold)</code>, <code>drawImage(assetId, l, t, r, b, alpha)</code></li>
</ul>
<h3><code>ModAudio</code> &amp; <code>ModAssets</code></h3>
<ul>
  <li><code>ModAudio</code>: <code>playSfx(soundId, volume)</code>, <code>playMusic(trackId, loop, volume)</code>, <code>stopMusic()</code>, <code>overrideSound(vanillaId, replacementAssetId)</code>.</li>
  <li><code>ModAssets</code>: <code>open(relPath)</code>, <code>readText(relPath)</code>, <code>readBytes(relPath)</code>, <code>assetId(relPath)</code> — reads from <code>assets/&lt;relPath&gt;</code> inside your <code>.ssmod</code>.</li>
</ul>`,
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
  <li><code>java.util.*</code> (excluding <code>ServiceLoader</code>, <code>Timer</code>, <code>Properties</code>, <code>jar/</code>, <code>logging/</code>, <code>prefs/</code>, <code>spi/</code>, <code>Executors</code>/<code>*Pool</code>, <code>zip/Zip*</code>).</li>
  <li><code>java.math.*</code>, <code>java.time.*</code>, <code>java.text.*</code>, <code>java.nio.charset.*</code>, heap <code>java.nio.*Buffer</code> (<code>allocateDirect</code> blocked), and <code>org.json.*</code>.</li>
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
<h3>SolarSim Native API (<code>https://mods.solarsim.fun/v1</code>)</h3>
<table>
  <thead><tr><th>Method &amp; Path</th><th>Auth</th><th>Description</th></tr></thead>
  <tbody>
    <tr><td><code>GET /v1/health</code></td><td>Public</td><td>Service health &amp; enabled APIs (<code>v1</code>, <code>v2-modrinth</code>, <code>amp-store</code>).</td></tr>
    <tr><td><code>GET /v1/search?q=&amp;side=&amp;platform=&amp;category=&amp;sort=&amp;limit=&amp;offset=</code></td><td>Public</td><td>Search catalog (<code>platform=android|desktop|server</code>, <code>sort=downloads|updated|newest|name</code>).</td></tr>
    <tr><td><code>GET /v1/mods/:slugOrId</code></td><td>Public</td><td>Project metadata + latest version.</td></tr>
    <tr><td><code>GET /v1/mods/:slugOrId/versions</code></td><td>Public</td><td>All uploaded versions.</td></tr>
    <tr><td><code>GET /v1/versions/:versionId/download</code></td><td>Public</td><td>Streams archive with <code>X-SolarSim-SHA256</code> &amp; <code>ETag</code>.</td></tr>
    <tr><td><code>GET /v1/auth/status</code></td><td>Optional</td><td>Returns signed-in NAG user &amp; <code>nagEnabled</code>.</td></tr>
    <tr><td><code>GET /v1/my/mods</code></td><td>Auth</td><td>Lists projects owned by current user with versions.</td></tr>
    <tr><td><code>POST /v1/mods</code></td><td>Auth</td><td>Create project (<code>slug</code>, <code>name</code>, <code>side</code>, <code>platforms</code>, <code>summary</code>, <code>description</code>, <code>license</code>, <code>sourceUrl</code>).</td></tr>
    <tr><td><code>POST /v1/mods/:slug/versions</code></td><td>Auth</td><td>Upload raw ZIP body (up to 64 MB). Headers: <code>X-SolarSim-Version</code>, <code>X-SolarSim-Game-Version</code>, <code>X-SolarSim-Platforms</code>, <code>X-SolarSim-Filename</code>, <code>X-SolarSim-Signed</code>, <code>X-SolarSim-Signer-Fingerprint</code>, <code>X-SolarSim-Signer-Label</code>.</td></tr>
    <tr><td><code>DELETE /v1/mods/:slug</code> / <code>.../versions/:verId</code></td><td>Auth</td><td>Delete project or release &amp; stored artifact.</td></tr>
    <tr><td><code>GET / POST / DELETE /v1/tokens</code></td><td>Auth</td><td>List, mint (<code>ssmod_...</code>), or revoke Bearer API tokens.</td></tr>
  </tbody>
</table>
<h3>Upload from CI / GitHub Actions</h3>
<pre><code>curl -X POST "https://mods.solarsim.fun/v1/mods/my_mod/versions" \\
  -H "Authorization: Bearer \${SOLARSIM_MODS_TOKEN}" \\
  -H "X-SolarSim-Version: 1.0.0" \\
  -H "X-SolarSim-Game-Version: 0.8.8c8.6" \\
  -H "X-SolarSim-Platforms: android,desktop,server" \\
  -H "X-SolarSim-Filename: my_mod-1.0.0.ssmod" \\
  --data-binary "@build/libs/my_mod-1.0.0.ssmod"</code></pre>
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
<pre><code>mods:
  enabled: true
  dir: ""                  # optional custom path (defaults to &lt;data&gt;/mods)
  push_client_mods: true   # offer UNIVERSAL mods to joining 0.8.8c8.6+ clients
  max_push_mb: 32
  allowed_http_hosts: ""   # comma-separated HTTPS host whitelist for server.http()
  trusted_mods: ""         # comma-separated id=sha256 pins for local server-only mods</code></pre>
<h3>CLI &amp; Live Console Commands (AMP &amp; Server Panel)</h3>
<pre><code>java -jar SolarSimServer.jar mods list
java -jar SolarSimServer.jar mods search antimatter
java -jar SolarSimServer.jar mods install antimatter_frontier
java -jar SolarSimServer.jar mods remove antimatter_frontier
java -jar SolarSimServer.jar mods sync antimatter_frontier,example_server_admin

# Live inside the running server console:
mods list
mods reload</code></pre>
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
<p>Open <strong><a href="https://solarsim.fun/server-panel">solarsim.fun/server-panel</a> &rarr; Mods</strong> to search server-compatible mods, install/remove verified archives, and reload live. Drop-in files for CubeCoders AMP 2.8.0.4 live in <code>SolarSim-sdk/amp-template/</code>.</p>`,
  },
  {
    id: "console-idevice-modding",
    group: "Consoles & Apple",
    title: "Console & iDevice Modding (8 Platforms)",
    summary: "Run verified declarative mods, assets, and rules across iOS/iPadOS, tvOS, Xbox UWP, PS Vita, and Nintendo Wii.",
    body: `
<p><strong>Public:</strong> SolarSim Civ <code>0.8.8c8.6</code> (<code>Net.PROTO = 78</code>) introduced declarative mods on the 8 platform IDs. <strong>In development:</strong> Civ <code>0.8.8c8.7-snapshot1</code> (<code>Net.PROTO = 79</code>) with SDK <code>0.1.1</code> is the hybrid JSON wizard target — JVM/DEX still skip on TeaVM, and a hybrid archive must play from JSON on every native platform it advertises.</p>
<div class="callout"><strong>Why Consoles &amp; iDevices Run Declarative Mods Only:</strong> Ports built with TeaVM-C AOT have no JVM/JIT runtime and must comply with Apple App Store, Xbox UWP, and Wii/Vita memory limits. On those 5 targets, mods execute <strong>only</strong> SHA-256 / Ed25519 verified declarative content (<code>data/{resources,techs,craft,species,events,lore,rules}/*.json</code>) and <code>assets/*</code> — zero dynamic code execution.</div>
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
<p>When joining a modded server on Wii, Vita, Xbox, iOS, or tvOS, the Consent Dialog inspects each offered mod's <code>platforms</code> list. Compatible data/rules/asset mods are downloaded into memory (ephemeral, wiped on disconnect). If a server requires a JVM/DEX-only mod not compatible with that console, the client clearly explains why and cancels cleanly.</p>`,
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
