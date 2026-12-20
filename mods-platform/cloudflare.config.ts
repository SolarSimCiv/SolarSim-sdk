// Cloudflare CLI (cf) configuration for mods.solarsim.fun (Workers + Static Assets + D1 + R2)
// Secrets (set via `npx wrangler secret put` or `cf deploy --secrets-file`):
//   NAG_CLIENT_ID, NAG_CLIENT_SECRET, SESSION_SECRET
export default {
  name: "solarsim-mods-platform",
  main: "src/worker.js",
  compatibility_date: "2026-12-19",
  observability: {
    enabled: true,
    traces: {
      enabled: true,
    },
  },
  assets: {
    directory: "./public",
    binding: "ASSETS",
    not_found_handling: "single-page-application",
  },
  d1_databases: [
    {
      binding: "DB",
      database_name: "solarsim-mods",
      database_id: "REPLACE_WITH_D1_DATABASE_ID",
    },
  ],
  r2_buckets: [
    {
      binding: "MODS_BUCKET",
      bucket_name: "solarsim-mods-artifacts",
    },
  ],
  vars: {
    PUBLIC_BASE_URL: "https://mods.solarsim.fun",
    ACCOUNTS_URL: "https://accounts.notaglitch.net",
  },
  routes: [
    { pattern: "mods.solarsim.fun", custom_domain: true },
  ],
};
