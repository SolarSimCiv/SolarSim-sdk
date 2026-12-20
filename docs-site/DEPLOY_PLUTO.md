# Deploying docs.solarsim.fun on pluto

Copy `docs-site/` to `/home/www/SolarSimDocs` (`Z:\www\SolarSimDocs`):

```bash
cd /home/www/SolarSimDocs
pm2 start ecosystem.config.cjs
pm2 save
sudo cp deploy/docs.solarsim.fun.conf /etc/nginx/sites-available/docs.solarsim.fun
sudo ln -s /etc/nginx/sites-available/docs.solarsim.fun /etc/nginx/sites-enabled/
sudo nginx -t && sudo systemctl reload nginx
```
Point Cloudflare DNS `docs.solarsim.fun` (orange cloud / tunnel) to `http://localhost:2590`.
(Optional: deploy directly to Cloudflare Workers with `cf deploy` using `cloudflare.config.ts`.)
