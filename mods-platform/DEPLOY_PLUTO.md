# Deploying mods.solarsim.fun on pluto

Copy `mods-platform/` to `/home/www/SolarSimMods` (`Z:\www\SolarSimMods`):

```bash
cd /home/www/SolarSimMods
pm2 start ecosystem.config.js
pm2 save
sudo cp deploy/mods.solarsim.fun.conf /etc/nginx/sites-available/mods.solarsim.fun
sudo ln -s /etc/nginx/sites-available/mods.solarsim.fun /etc/nginx/sites-enabled/
sudo nginx -t && sudo systemctl reload nginx
```
Point Cloudflare DNS `mods.solarsim.fun` (orange cloud / tunnel) to `http://localhost:2589`.
SQLite DB lives in `data/mods.db` and `.ssmod`/`.jar` artifacts live in `data/artifacts/`.
(Optional: deploy to Cloudflare Workers + D1 + R2 with `cf deploy` using `cloudflare.config.ts`.)
