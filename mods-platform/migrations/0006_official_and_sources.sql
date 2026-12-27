-- Official add-ons (set only by signed-in site staff) and optional extra files of a release, such as its source code.
-- Extra files are kept apart from mod_versions, so nothing that looks up a mod's own file can find them.
ALTER TABLE mods ADD COLUMN official INTEGER NOT NULL DEFAULT 0;
CREATE TABLE IF NOT EXISTS mod_version_files (
 id TEXT PRIMARY KEY, version_id TEXT NOT NULL REFERENCES mod_versions(id) ON DELETE CASCADE,
 kind TEXT NOT NULL CHECK (kind IN ('source')), name TEXT NOT NULL, r2_key TEXT NOT NULL UNIQUE,
 file_size INTEGER NOT NULL, sha256 TEXT NOT NULL, created_at INTEGER NOT NULL,
 UNIQUE (version_id, kind)
);
