-- SolarSim Mods Platform (mods.solarsim.fun) — D1 Schema v1

CREATE TABLE IF NOT EXISTS users (
  id TEXT PRIMARY KEY,
  username TEXT NOT NULL,
  avatar_url TEXT NOT NULL DEFAULT '',
  created_at INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS mods (
  id TEXT PRIMARY KEY,
  slug TEXT NOT NULL UNIQUE,
  name TEXT NOT NULL,
  summary TEXT NOT NULL DEFAULT '',
  description_md TEXT NOT NULL DEFAULT '',
  side TEXT NOT NULL DEFAULT 'universal',
  platforms_json TEXT NOT NULL DEFAULT '["android","desktop","server"]',
  categories_json TEXT NOT NULL DEFAULT '[]',
  author_id TEXT NOT NULL,
  author_name TEXT NOT NULL,
  icon_key TEXT,
  license TEXT NOT NULL DEFAULT 'MIT',
  source_url TEXT,
  downloads INTEGER NOT NULL DEFAULT 0,
  featured INTEGER NOT NULL DEFAULT 0,
  status TEXT NOT NULL DEFAULT 'published',
  created_at INTEGER NOT NULL,
  updated_at INTEGER NOT NULL,
  FOREIGN KEY (author_id) REFERENCES users(id)
);

CREATE INDEX IF NOT EXISTS idx_mods_slug ON mods(slug);
CREATE INDEX IF NOT EXISTS idx_mods_side ON mods(side);
CREATE INDEX IF NOT EXISTS idx_mods_downloads ON mods(downloads DESC);
CREATE INDEX IF NOT EXISTS idx_mods_updated ON mods(updated_at DESC);

CREATE TABLE IF NOT EXISTS mod_versions (
  id TEXT PRIMARY KEY,
  mod_id TEXT NOT NULL,
  version TEXT NOT NULL,
  api_version TEXT NOT NULL DEFAULT '0.1.0',
  game_versions_json TEXT NOT NULL DEFAULT '["0.8.8c8.6"]',
  platforms_json TEXT NOT NULL DEFAULT '["android","desktop","server"]',
  changelog_md TEXT NOT NULL DEFAULT '',
  file_name TEXT NOT NULL,
  r2_key TEXT NOT NULL,
  file_size INTEGER NOT NULL,
  sha256 TEXT NOT NULL,
  sha512 TEXT NOT NULL DEFAULT '',
  signed INTEGER NOT NULL DEFAULT 0,
  signer_fingerprint TEXT,
  signer_label TEXT,
  sandbox_verified INTEGER NOT NULL DEFAULT 1,
  dependencies_json TEXT NOT NULL DEFAULT '[]',
  downloads INTEGER NOT NULL DEFAULT 0,
  created_at INTEGER NOT NULL,
  FOREIGN KEY (mod_id) REFERENCES mods(id) ON DELETE CASCADE,
  UNIQUE(mod_id, version)
);

CREATE INDEX IF NOT EXISTS idx_versions_mod ON mod_versions(mod_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_versions_sha256 ON mod_versions(sha256);
CREATE INDEX IF NOT EXISTS idx_versions_sha512 ON mod_versions(sha512);

CREATE TABLE IF NOT EXISTS api_tokens (
  id TEXT PRIMARY KEY,
  user_id TEXT NOT NULL,
  name TEXT NOT NULL,
  token_hash TEXT NOT NULL UNIQUE,
  scopes_json TEXT NOT NULL DEFAULT '["publish","delete"]',
  created_at INTEGER NOT NULL,
  last_used_at INTEGER,
  revoked_at INTEGER,
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_tokens_hash ON api_tokens(token_hash);

CREATE TABLE IF NOT EXISTS sessions (
  token_hash TEXT PRIMARY KEY,
  user_id TEXT NOT NULL,
  profile_json TEXT,
  access_token TEXT NOT NULL,
  refresh_token TEXT,
  access_expires INTEGER NOT NULL,
  refreshed_at INTEGER NOT NULL,
  expires_at INTEGER NOT NULL,
  created_at INTEGER NOT NULL,
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_sessions_user ON sessions(user_id);

CREATE TABLE IF NOT EXISTS oauth_flows (
  state TEXT PRIMARY KEY,
  verifier TEXT NOT NULL,
  return_to TEXT NOT NULL,
  expires_at INTEGER NOT NULL
);
