# Deploying mods.solarsim.fun on pluto

Copy `mods-platform/` to `/home/www/SolarSimMods` (`Z:\www\SolarSimMods`).

## 0. Build the upload checker

Every upload goes through the game's own sandbox check, so the site needs Java 17 or later and one extra file:

```bash
./gradlew :solarsim-sandbox:checkerJar   # writes mods-platform/checker/mod-check.jar
```

Copy `checker/` along with the rest. Without it, or without Java, the site keeps working but refuses uploads.
Build and copy it again whenever `solarsim-sandbox` or `solarsim-api` changes. The check runs as `nobody`, so the
file must be readable by everyone. `MOD_CHECK_JAR` and `JAVA_BIN` in `.env` override where the two are.

To check every published release again without changing anything: `node src/recheck.mjs /mnt/plex/solarsim-mods`.

## 1. Prepare `/mnt/plex/solarsim-mods` storage & `.env`

```bash
sudo mkdir -p /mnt/plex/solarsim-mods/artifacts
sudo chown -R "$USER:$USER" /mnt/plex/solarsim-mods

cd /home/www/SolarSimMods
cp .env.example .env
# Edit .env and set NAG_CLIENT_SECRET from accounts.notaglitch.net
```

Register an OAuth 2 confidential client on `accounts.notaglitch.net`:
- **Client ID:** `solarsim-mods`
- **Redirect URI:** `https://mods.solarsim.fun/auth/nag/callback`

## 2. Start with pm2 & nginx

```bash
cd /home/www/SolarSimMods
pm2 start ecosystem.config.cjs
pm2 save
sudo cp deploy/mods.solarsim.fun.conf /etc/nginx/sites-available/mods.solarsim.fun
sudo ln -s /etc/nginx/sites-available/mods.solarsim.fun /etc/nginx/sites-enabled/
sudo nginx -t && sudo systemctl reload nginx
```

Point Cloudflare DNS `mods.solarsim.fun` (orange cloud / tunnel) to `http://localhost:2591`.

- SQLite database: `/mnt/plex/solarsim-mods/mods.db` (WAL mode, auto-creates & migrates `platforms_json`, `sessions`, and `oauth_flows` on startup).
- `.ssmod` / `.jar` artifacts: `/mnt/plex/solarsim-mods/artifacts/`.
- Optional Cloudflare Workers deployment: apply `migrations/0001_initial.sql` (or `0002_platforms.sql` + `0003_sessions.sql` on existing D1 DBs), set `NAG_CLIENT_SECRET` via secret, and run `cf deploy` using `cloudflare.config.ts`. Workers can't run the Java check, so uploads are refused there.
- Requests that don't name a game version count as the CDN's default release, read from the `/srv/solarsim-cdn/latest` link (at most once a minute). Override with `CURRENT_GAME_VERSION` or `CDN_LATEST_LINK` in `.env`.
