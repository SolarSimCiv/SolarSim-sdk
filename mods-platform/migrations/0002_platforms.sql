-- SolarSim Mods Platform (mods.solarsim.fun) — D1 Schema v2: per-mod platform compatibility (0.8.8c8.6 / proto 78)

ALTER TABLE mods ADD COLUMN platforms_json TEXT NOT NULL DEFAULT '["android","desktop","server"]';
ALTER TABLE mod_versions ADD COLUMN platforms_json TEXT NOT NULL DEFAULT '["android","desktop","server"]';
