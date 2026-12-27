# SolarSim Civ on CubeCoders AMP

The AMP template isn't kept here. It is in the `AMPTemplates` repository, as `solarsim-civ.kvp` and the
`solarsim-civ*.json` and `solarsim-civsettings.yml` files beside it. Its **Mods** settings cover `mods.enabled`,
`mods.push_client_mods`, `mods.max_push_mb`, `mods.allowed_http_hosts` and `mods.trusted_mods`.

AMP servers download their settings layout from `https://solarsim.fun/cdn/server/AMP_settings.yml`. That file has to be the
same as `solarsim-civsettings.yml`, and may only have settings the version in `cdn/server/latest` knows: a server doesn't
start with a setting it doesn't know.

## Mods from the AMP console

```text
mods list
mods search antimatter
mods install antimatter_frontier
mods remove antimatter_frontier
mods sync antimatter_frontier,another_mod
mods reload
```

Mods are kept in `solarsim-server-data/mods`. AMP's own mod store can't list them: its Generic module knows only CurseForge
and Steam Workshop.
