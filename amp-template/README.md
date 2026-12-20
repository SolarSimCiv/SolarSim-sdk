# SolarSim Civ — CubeCoders AMP 2.8.0.4+ Template Integration

Drop-in additions aligned with `E:\Projects\Gate\github\AMPTemplates\solarsim-civ.*`.

**First moddable version:** `0.8.8c8.6` (`Net.PROTO = 78`). Server installs filter for mods compatible with `platform=server`.

## AMP Store (Beta) Compatibility Finding
In AMP 2.8.0.4's Generic Module (`solarsim-civ.kvp`), `App.StoresSupported` currently accepts only:
- `None`
- `CurseForge` (requires `CurseForgeGameId`)
- `SteamWorkshop`

Modrinth integration is currently hardcoded inside AMP's C# `MinecraftModule`. To cover **both today and future AMP releases**:
1. **Works Today (AMP Console, Pre-Start, & Tasks):**
   ```text
   mods list
   mods search antimatter
   mods install antimatter_frontier
   mods remove antimatter_frontier
   mods sync antimatter_frontier,example_server_admin
   mods reload
   ```
   Or standalone before startup:
   ```bash
   java -jar SolarSimServer.jar mods sync antimatter_frontier,example_server_admin
   ```
2. **Ready for Future AMP Generic Module Modrinth/Custom Store Support:**
   - Modrinth v2 API: `https://mods.solarsim.fun/v2`
   - AMP Store Catalog JSON: `https://mods.solarsim.fun/amp/store.json`
   - Target directory: `{{$FullBaseDir}}solarsim-server-data/mods`

## Applying to `AMPTemplates`
1. Merge `solarsim-civsettings.yml` into `solarsim-civsettings.yml` (adds `mods:` YAML block).
2. Append entries from `solarsim-civconfig-mods-patch.json` into `solarsim-civconfig.json`.
3. Bump `Meta.ConfigVersion` in `solarsim-civ.kvp`.
