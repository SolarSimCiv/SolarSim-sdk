export const DOC_SECTIONS = [
  {
    id: "quickstart",
    group: "Getting Started",
    title: "Quick Start",
    summary: "Create, verify, DEX-compile, and run your first cross-platform SolarSim Civ mod in minutes.",
    body: `
<p>The <strong>SolarSim Modding SDK</strong> lets you write a single <strong>Java 17</strong> mod that compiles into a universal <code>.ssmod</code> archive (JVM <code>.class</code> + Android <code>classes.dex</code>) running on <strong>Desktop</strong>, <strong>Dedicated Server</strong>, and <strong>Android</strong> (API 21–36) without needing the Android SDK installed.</p>
<h3>Option 1: IntelliJ IDEA / Android Studio Plugin</h3>
<ol>
  <li>Install the SolarSim Modding SDK plugin (<code>solarsim-intellij-plugin-0.1.0.zip</code>) in IntelliJ IDEA 2024.2+ or Android Studio.</li>
  <li>Select <strong>File &rarr; New &rarr; Project &rarr; SolarSim Mod</strong>.</li>
  <li>Choose your Mod Name, lowercase Mod ID, reverse-domain package group, minimum game version (<code>0.8.8c8.6</code> / proto <code>78</code>), target side (<code>universal</code>, <code>server</code>, or <code>client</code>), and compatible platforms (<code>android</code>, <code>desktop</code>, <code>server</code>).</li>
  <li>Use the built-in <strong>SolarSim Mods</strong> tool window to build <code>.ssmod</code> / <code>.jar</code>, run a dev server, launch Desktop, or push to Android via ADB.</li>
</ol>
<h3>Option 2: Gradle Plugin DSL</h3>
<pre><code>plugins {
    id("net.notaglitch.solarsim.mod") version "0.1.0"
}

solarsim {
    modId.set("antimatter_frontier")
    modName.set("Antimatter Frontier")
    modVersion.set("1.0.0")
    minGameVersion.set("0.8.8c8.6")
    side.set("universal") // universal | server | client
    platforms.set(listOf("android", "desktop", "server")) // skip "android" to omit classes.dex
    entrypoint.set("com.example.antimatter.AntimatterMod")
    allowedPackages.set(listOf("com.example.antimatter"))
    alsoBuildJar.set(true) // optional .jar alongside .ssmod
}</code></pre>
<p>Run <code>./gradlew buildMod</code> to compile Java 17, run the static anti-RCE sandbox verifier, compile Android <code>classes.dex</code> in-process with D8, generate <code>META-INF/SOLARSIM.MF</code> (SHA-256 digests), and package your archive.</p>`,
  },
  {
    id: "gradle-signing",
    group: "Getting Started",
    title: "Packaging & Ed25519 Signing",
    summary: "Universal .ssmod format, optional .jar output, zero-Android-SDK D8, and RFC 8032 Ed25519 signatures.",
    body: `
<p>A <code>.ssmod</code> file is a standard ZIP archive containing:</p>
<ul>
  <li><code>mod.json</code> — metadata, <code>minGameVersion</code> (<code>0.8.8c8.6+</code>), target side, explicit compatible <code>platforms</code> (<code>["android", "desktop", "server"]</code>), entrypoints, dependencies, allowed packages.</li>
  <li>JVM <code>*.class</code> bytecode (Java 17) for Desktop &amp; Dedicated Server.</li>
  <li>Android <code>classes.dex</code> (compiled by bundled R8/D8, <code>minApi = 21</code>) for Android ART.</li>
  <li><code>data/{resources,techs,craft,species,events,lore}/*.json</code> — declarative game content.</li>
  <li><code>assets/</code> — icons, textures, OGG SFX/music, and text assets.</li>
  <li><code>META-INF/SOLARSIM.MF</code> — canonical SHA-256 digest of every entry.</li>
  <li><code>META-INF/SOLARSIM.SIG</code> — optional pure-Java RFC 8032 Ed25519 author signature.</li>
</ul>
<h3>Signing Your Releases</h3>
<pre><code>./gradlew generateSigningKey   # creates solarsim-author.key + .pub (never commit .key!)</code></pre>
<pre><code>solarsim {
    signing {
        keyFile.set("solarsim-author.key")
        signerLabel.set("Your Studio Name")
    }
}</code></pre>
<p>Signed mods display a verified <strong>Ed25519 key fingerprint</strong> inside the in-game Mods Manager, the temporary Server-Push Consent Dialog, and on <a href="https://mods.solarsim.fun">mods.solarsim.fun</a>.</p>`,
  },
  {
    id: "sandbox",
    group: "Security",
    title: "Two-Layer Anti-RCE Sandbox",
    summary: "Mandatory JVM & DEX bytecode allowlist verification protecting players and servers from RCE.",
    body: `
<p>Because Java's <code>SecurityManager</code> is removed in JDK 24/25 and does not exist on Android ART, SolarSim enforces a <strong>two-layer default-deny sandbox</strong> before any mod code executes:</p>
<ol>
  <li><strong>Static Pre-Load Bytecode Verifier (<code>:solarsim-sandbox</code>):</strong> Parses every <code>.class</code> constant pool on JVM and every <code>.dex</code> <code>type_ids</code>/<code>field_ids</code>/<code>method_ids</code>/<code>class_defs</code> on Android before loading.</li>
  <li><strong>Isolated Allowlisting ClassLoader:</strong> Blocks any disallowed parent delegation lookup at runtime. On Android API 26+, verified DEX bytes execute straight from RAM via <code>InMemoryDexClassLoader</code>.</li>
</ol>
<table>
  <thead><tr><th>Blocked API</th><th>SDK Replacement</th></tr></thead>
  <tbody>
    <tr><td><code>java.io.File</code>, <code>java.nio.file.*</code></td><td><code>ctx.storage()</code> (<code>ModStorage</code>)</td></tr>
    <tr><td><code>ObjectInputStream</code> / <code>ObjectOutputStream</code></td><td><code>ModJson</code></td></tr>
    <tr><td><code>Runtime.exec</code>, <code>ProcessBuilder</code></td><td>Forbidden (no OS process spawning)</td></tr>
    <tr><td><code>java.lang.reflect.*</code>, <code>MethodHandles</code>, <code>Class.forName</code></td><td>Typed <code>net.notaglitch.solarsim.api.*</code></td></tr>
    <tr><td><code>java.net.*</code>, <code>javax.net.*</code>, <code>java.net.http.*</code></td><td><code>ctx.network()</code> or server-admin <code>server.http()</code></td></tr>
    <tr><td><code>Thread</code>, <code>Timer</code>, <code>Executors</code></td><td><code>ctx.scheduler()</code> (<code>ModScheduler</code>)</td></tr>
    <tr><td><code>android.*</code>, <code>java.awt.*</code>, <code>javax.swing.*</code></td><td><code>ModCanvas</code>, <code>ModUi</code>, <code>ModAudio</code></td></tr>
    <tr><td><code>native</code> (JNI) methods, <code>System.exit/getenv/load*</code></td><td>Pure Java 17 only</td></tr>
  </tbody>
</table>
<p><strong>Server Admin Opt-In Only:</strong> On Dedicated Servers, administrators may explicitly whitelist outbound HTTPS hosts via <code>mods.allowed_http_hosts</code> in <code>settings.yml</code> (exposed through <code>server.http()</code>) or pin a local server-only mod hash under <code>mods.trusted_mods</code>. Clients have zero bypass switches.</p>`,
  },
  {
    id: "api-reference",
    group: "Java 17 API",
    title: "Core, Events, Commands & Registries",
    summary: "Complete overview of net.notaglitch.solarsim.api.* entrypoints, events, facades, and registries.",
    body: `
<h3>Mod Entrypoint</h3>
<pre><code>public class MyMod implements SolarSimMod {
    @Override
    public void onLoad(ModContext ctx) {
        ctx.events().subscribe(SimulationEvents.DayElapsedEvent.class, e -> {
            if (e.day % 10 == 0 &amp;&amp; e.empire != null) {
                e.empire.addResource(ModId.of("mymod:antimatter"), 1.0);
            }
        });
        ctx.commands().register("ping", "Ping the mod", cmd -> cmd.reply("Pong!"));
    }
}</code></pre>
<h3>API Packages</h3>
<ul>
  <li><strong><code>api.event</code></strong> — <code>ServerEvents</code> (lifecycle, pre-join/join/leave, chat, DM, commands), <code>SimulationEvents</code> (galaxy gen, tick, day, colony, tech, craft, combat, diplomacy, goals, pirates, hazards), <code>ClientEvents</code> (screen, HUD/world/map render, input, audio).</li>
  <li><strong><code>api.server</code></strong> — <code>ServerHandle</code>, <code>PlayerHandle</code>, <code>CommandRegistry</code>, <code>@Command</code>, admin-gated <code>ModHttpClient</code>.</li>
  <li><strong><code>api.sim</code></strong> — <code>GalaxyHandle</code>, <code>StarSystemHandle</code>, <code>BodyHandle</code>, <code>EmpireHandle</code>, <code>ColonyHandle</code>, <code>CraftHandle</code>, <code>ModifierKey</code>.</li>
  <li><strong><code>api.registry</code></strong> — Extensible registries for <code>ResourceTypeDef</code>, <code>TechDef</code>, <code>CraftDef</code>, <code>SpeciesDef</code>, <code>RandomEventDef</code>, and <code>LoreDef</code> (both Java &amp; <code>data/*.json</code>).</li>
  <li><strong><code>api.client</code></strong> — Platform-neutral <code>ModCanvas</code>, <code>ModUi</code>, <code>ModHudWidget</code>, <code>ModPanel</code>, <code>ModActionButton</code>, <code>MapOverlayLayer</code>, <code>ModAudio</code>, <code>ModAssets</code>.</li>
  <li><strong><code>api.storage / net / scheduler</code></strong> — Scoped persistence, 256 KB namespaced packet channels, and auto-cancelled tick/async tasks.</li>
</ul>`,
  },
  {
    id: "multiplayer",
    group: "Java 17 API",
    title: "Multiplayer Push & Per-Save Picker",
    summary: "Vanilla compatibility for server-only mods, temporary consent-based server push, and Hytale-style world mods.",
    body: `
<ul>
  <li><strong>Server-Only Mods:</strong> Vanilla clients (including Console/iOS/unmodded Android &amp; Desktop) join immediately with zero downloads. Modding begins in <strong>SolarSim Civ <code>0.8.8c8.6</code></strong> (<code>Net.PROTO = 78</code>); <code>civ25</code> saves remain fully compatible.</li>
  <li><strong>Temporary Server-to-Client Push:</strong> Universal mods trigger <code>MOD_OFFER</code> on join &rarr; players see a <strong>Consent Dialog</strong> with size, Ed25519 signature status, and sandbox badge &rarr; chunked <code>MOD_CHUNK</code> transfer &rarr; SHA-256 + Ed25519 + static bytecode sandbox verification &rarr; ephemeral session cache automatically wiped on disconnect.</li>
  <li><strong>Per-Save Mod Picker:</strong> Each galaxy save slot stores its own selected mods in <code>mods.slot.&lt;id&gt;</code> and extension state in <code>civ.mods.&lt;id&gt;</code>, keeping vanilla slots clean.</li>
</ul>`,
  },
  {
    id: "mods-api",
    group: "Platform API",
    title: "mods.solarsim.fun REST API",
    summary: "Native /v1/* endpoints, Modrinth v2-compatible /v2/* endpoints, and AMP Store (Beta) catalog.",
    body: `
<p>The hosted registry at <code>https://mods.solarsim.fun</code> exposes both SolarSim's native REST API and a <strong>Modrinth v2-compatible</strong> layer so third-party tools, launchers, and CubeCoders AMP Panel integrate cleanly.</p>
<h3>SolarSim Native API (<code>/v1</code>)</h3>
<ul>
  <li><code>GET /v1/search?q=&amp;side=&amp;category=&amp;sort=&amp;limit=&amp;offset=</code></li>
  <li><code>GET /v1/mods/:slugOrId</code> &amp; <code>GET /v1/mods/:slugOrId/versions</code></li>
  <li><code>GET /v1/versions/:versionId/download</code> (streams from R2 with <code>X-SolarSim-SHA256</code>)</li>
  <li><code>POST /v1/mods</code>, <code>POST /v1/mods/:slug/versions</code>, <code>DELETE /v1/mods/:slug</code> (Not a Glitch OAuth or Bearer API token)</li>
  <li><code>GET / POST / DELETE /v1/tokens</code> — creator/CI/panel token management</li>
</ul>
<h3>Modrinth v2 &amp; AMP Store (Beta)</h3>
<ul>
  <li><code>GET /v2/search</code>, <code>GET /v2/project/:idOrSlug</code>, <code>GET /v2/project/:idOrSlug/version</code>, <code>GET /v2/version/:id</code>, <code>GET /v2/version_file/:hash</code></li>
  <li><code>GET /amp/store.json</code> — CubeCoders AMP Store (Beta) manifest with direct URLs, SHA-256 hashes, and target install path <code>solarsim-server-data/mods/</code>.</li>
</ul>`,
  },
  {
    id: "server-amp",
    group: "Hosting & Panels",
    title: "Server Panel & AMP Panel Setup",
    summary: "Managing server mods via solarsim.fun/server-panel, SolarSimServer.jar CLI, and CubeCoders AMP.",
    body: `
<h3>Dedicated Server <code>settings.yml</code></h3>
<pre><code>mods:
  enabled: true
  push_client_mods: true
  max_push_mb: 32
  allowed_http_hosts: ""
  trusted_mods: ""</code></pre>
<h3>CLI &amp; Console Commands (Works in AMP &amp; Server Panel)</h3>
<pre><code>java -jar SolarSimServer.jar mods list
java -jar SolarSimServer.jar mods search antimatter
java -jar SolarSimServer.jar mods install antimatter_frontier
java -jar SolarSimServer.jar mods remove antimatter_frontier

# Live inside the running server console:
mods list
mods install antimatter_frontier
mods remove antimatter_frontier
mods reload</code></pre>
<h3>Web Server Panel &amp; CubeCoders AMP Template</h3>
<p>In <strong>https://solarsim.fun/server-panel</strong>, open the <strong>Mods</strong> tab to browse <code>mods.solarsim.fun</code>, install/remove verified archives, and reload live. For CubeCoders AMP, import the template in <code>SolarSim-sdk/amp-template/</code> — it connects to <code>https://mods.solarsim.fun/v2</code> and <code>/amp/store.json</code> and targets <code>solarsim-server-data/mods/</code>.</p>`,
  },
];
