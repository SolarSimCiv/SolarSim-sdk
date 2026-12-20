# SolarSim Java Modding SDK, IntelliJ Plugin & Cross-Platform Mod Loader — Implementation Plan

## Goal Description

Design and build an official, end-to-end **Java 17 Modding Ecosystem** for **SolarSim Civ** across **Android**, **Desktop (Windows/macOS/Linux)**, and **Dedicated Server**, composed of two coordinated repositories:

1. **`e:\Projects\SolarSim\SolarSim-sdk`** (standalone multi-project Gradle repo, group `net.notaglitch.solarsim`):
   - **`:solarsim-api`** — Pure Java 17 public modding API (zero external runtime dependencies) covering Server & Multiplayer, Simulation Events & Facades, Platform-Neutral Client UI/Map/Audio/Assets, Extensible Content Registries (Techs, Craft/Structures, Species, Events/Lore), and Custom Resource Types.
   - **`:solarsim-sandbox`** — Pure Java 17 pre-load **JVM `.class` + Android `.dex` bytecode allowlist verifier**, SHA-256 integrity verifier, and pure-Java RFC 8032 **Ed25519 author signing/verification** library shared by the game runtime, Gradle plugin, and IntelliJ plugin.
   - **`:solarsim-gradle-plugin`** — Modder build toolchain (`net.notaglitch.solarsim.mod`) compiling Java 17, running build-time sandbox verification, invoking `com.android.tools:r8` (**D8**) in-process to produce Android `classes.dex` **without requiring the Android SDK**, packaging universal `.ssmod` (and optional `.jar`) archives, optionally signing with Ed25519, and providing `runDevServer`, `runDevDesktop`, and `deployDevAndroid` tasks.
   - **`:solarsim-intellij-plugin`** — IntelliJ IDEA & Android Studio plugin (`sinceBuild = "242"`, IntelliJ Platform Gradle Plugin 2.x) featuring a New Project Wizard, **Live Sandbox Violation Inspector + Quick-Fixes**, `mod.json` schema/completions/gutter icons, Server/Desktop/Android ADB Run & Debug Configurations + Tool Window, and **Visual Content Designers** for JSON Techs, Craft, Species, Resources, and Events.
   - **`:examples`** — Three runnable reference mods (`example-server-admin`, `example-universal-content`, `example-client-hud`).
2. **`game.git` Runtime Integration** on clean feature branches:
   - **`SolarSimCiv` (`feat/mod-sdk-android`)** — Android `:app` (both `standalone` and `play` variants) + Dedicated `:server`.
   - **`SolarSimCiv-windows` (`feat/mod-sdk-desktop`)** — Desktop `:desktop` + Dedicated `:server`.
   - Implements the **two-layer default-deny sandbox loader**, **temporary server-to-client `.ssmod` push with user consent and automatic disconnect wipe**, **extensible content & custom resource registries** preserving `civ25` vanilla save compatibility, a **Main-Menu Mods Manager** (Desktop file dialog & Android SAF import), **crash isolation / safe mode**, and a **Hytale-style Per-Save / Per-World Mod Picker**.

## Security Architecture (Two-Layer Anti-RCE Sandbox)

Java's legacy `SecurityManager` is deprecated in JDK 17, removed in JDK 24/25, and absent on Android ART. Security against RCE and out-of-game access is enforced by:

1. **Pre-Load Bytecode Allowlist Verifier (`:solarsim-sandbox`):** Parses every `.class` (JVM) and `.dex` (Android) *before* defining any class, rejecting `ACC_NATIVE` (JNI), reflection (`java.lang.reflect`, `MethodHandles.lookup`, `Class.forName`), `Unsafe`/`java.lang.foreign`, `Process`/`Runtime`, direct filesystem (`java.io.File*`, `java.nio.file.*`, `ObjectInputStream`/`ObjectOutputStream`), direct networking (`java.net.*`, `javax.net.*`, `java.net.http.*`), scripting/JNDI/RMI/SQL, `android.*`/`androidx.*`, `java.awt.*`/`javax.swing.*`, `sun.*`/`com.sun.*`/`jdk.*`, and dangerous `System.*` methods (`exit`, `halt`, `load*`, `getenv`, `getProperty`/`getProperties`, `set*`, `console`, `gc`). Standard compiler lambdas (`LambdaMetafactory`) and `StringConcatFactory` are permitted strictly in `BootstrapMethods`.
2. **Allowlisting Isolated ClassLoader:** Every mod loads in an isolated `ClassLoader` (`SandboxJvmClassLoader` on JVM; `InMemoryDexClassLoader` on Android API 26+ / read-only `codeCacheDir` `DexClassLoader` on Android API 21–25) enforcing the exact same allowlist on parent delegation. All I/O, networking, scheduling, UI, and audio go strictly through scoped SDK handles (`ModStorage`, `ModNetwork`, `ModScheduler`, `ModUi`, `ModAudio`).
3. **Server Admin Opt-In Only:** Clients have zero bypass switches. On Dedicated Servers only, an admin may configure `mods.allowed_http_hosts` (for SDK `ModHttpClient`) or pin local server-only mods by `modId=sha256` in `mods.trusted_mods` in `settings.yml`.

## Archive Format & Signing

- Default format: `.ssmod` ZIP containing:
  - `mod.json`
  - JVM `.class` files
  - Android `classes.dex` (compiled via in-process R8/D8 targeting `minApi 21`)
  - `data/{resources,techs,craft,species,events,lore}/*.json`
  - `assets/` (images, icons, `.ogg` audio/music, strings)
  - `META-INF/SOLARSIM.MF` (canonical SHA-256 digests of every entry)
  - Optional `META-INF/SOLARSIM.SIG` (pure-Java RFC 8032 Ed25519 signature + public key fingerprint + signer label)
- Optional `.jar` output supported via `solarsim-gradle-plugin` (`alsoBuildJar` / `buildModJar` / `archiveFormat = "jar"`), and accepted by the in-game loader.

## Android Compatibility Notes

- Pure-Java RFC 8032 Ed25519 verifier/signer works identically on Android API 21–36 and JVM 17–25 (no dependency on Android API 33+ JCA Ed25519).
- Uses `InMemoryDexClassLoader` on Android API 26+ (avoiding Android 14+ writable-DEX `SecurityException`) and read-only `codeCacheDir` `DexClassLoader` on API 21–25.
- Enabled on both `standalone` and `play` Android variants behind `BuildConfig.ENABLE_ANDROID_DEX_MODS = true`.

## Multiplayer Negotiation & Temporary Server-to-Client Push

- Vanilla `Net.PROTO = 77` and `civ25` saves remain 100% compatible.
- Server-only modded servers allow completely vanilla clients (including Console/iOS/unmodded Android/Desktop) to join without mods.
- Universal/required mods use:
  1. Backward-compatible `HELLO` trailing capability token
  2. `MOD_OFFER` (JSON manifest, sizes, SHA-256, Ed25519 signer info)
  3. Client Consent Dialog (Accept & Join / Decline)
  4. `MOD_ACCEPT` -> chunked `MOD_CHUNK`
  5. SHA-256 + Ed25519 + static bytecode sandbox verification before loading into ephemeral session classloader
  6. `MOD_READY` -> `MOD_REG_SYNC` -> `MOD_PKT` custom channels
  7. Automatic unload and recursive deletion of `<cache>/server-mods/<sessionId>/` on disconnect/exit

## In-Game Mod UX

- **Main Menu -> Mods (`SCREEN_MODS`):** Installed list with Side, Ed25519 Signature, Sandbox, and Crash/Error badges, global client-mod toggles, Import `.ssmod`/`.jar` (Desktop file dialog / Android SAF), Delete, Open Folder (Desktop).
- **Crash Isolation / Safe Mode:** Guarded execution boundaries isolate and disable offending mods cleanly instead of crashing the app/server.
- **Clean Session Reload + Server `/mods` & `/mods reload`.**
- **Hytale-style Per-Save / Per-World Mod Picker:** Available on Create New Galaxy (`screen == 2`) and Saved Games (`screen == 3`), storing `mods.slot.<id>` and `civ.mods.<id>` without modifying `civ25`.

## Verification Plan

1. `SolarSim-sdk`:
   - `.\gradlew.bat :solarsim-api:test :solarsim-sandbox:test`
   - `.\gradlew.bat :solarsim-gradle-plugin:test :examples:example-server-admin:buildMod :examples:example-universal-content:buildMod :examples:example-client-hud:buildMod publishToMavenLocal`
   - `.\gradlew.bat :solarsim-intellij-plugin:test :solarsim-intellij-plugin:buildPlugin`
2. `SolarSimCiv` (`feat/mod-sdk-android`):
   - `.\gradlew.bat :server:test :app:testStandaloneDebugUnitTest :app:assembleStandaloneDebug :app:assemblePlayDebug`
3. `SolarSimCiv-windows` (`feat/mod-sdk-desktop`):
   - `.\gradlew.bat :server:test :desktop:test :desktop:jar`
