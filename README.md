# SolarSim Modding SDK

Official Java 17 modding SDK, security sandbox, Gradle plugin (with zero-Android-SDK D8 packaging), and IntelliJ IDEA / Android Studio plugin for **SolarSim Civ**.

## Modules

- **`:solarsim-api`** — Pure Java 17 public modding API (events, commands, registries, custom resources, UI/canvas, audio, assets, storage, networking, scheduler).
- **`:solarsim-sandbox`** — Pure Java 17 pre-load JVM `.class` + Android `.dex` bytecode allowlist verifier, SHA-256 manifest verifier, and RFC 8032 Ed25519 signing/verification library.
- **`:solarsim-gradle-plugin`** — Gradle plugin (`net.notaglitch.solarsim.mod`) for building universal `.ssmod` (and optional `.jar`) archives with in-process R8/D8 compilation.
- **`:solarsim-intellij-plugin`** — IntelliJ IDEA & Android Studio plugin (`2024.2+`) with Project Wizard, Live Sandbox Violation Inspector & Quick-Fixes, `mod.json` schema/completion/gutter icons, Server/Desktop/Android Run Configurations, Tool Window, and Visual Content Designers.
- **`:examples`** — Reference Server, Universal Content, and Client HUD mods.

## Quick Commands

```powershell
# Run API, sandbox, and Gradle plugin tests + build examples + publish locally
.\gradlew.bat :solarsim-api:test :solarsim-sandbox:test :solarsim-gradle-plugin:test :examples:example-server-admin:buildMod :examples:example-universal-content:buildMod :examples:example-client-hud:buildMod publishToMavenLocal

# Test and build the IntelliJ IDEA / Android Studio plugin
.\gradlew.bat :solarsim-intellij-plugin:test :solarsim-intellij-plugin:buildPlugin
```

See [PLAN.md](PLAN.md) for the complete architecture specification.
