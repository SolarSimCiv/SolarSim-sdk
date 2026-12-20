// Secrets (NAG_CLIENT_SECRET) live in .env in this folder (never commit .env).
module.exports = {
  apps: [{
    name: "solarsim-mods",
    script: "src/server-pluto.mjs",
    cwd: __dirname,
    instances: 1,
    exec_mode: "fork",
    node_args: "--disable-warning=ExperimentalWarning",
    env: {
      NODE_ENV: "production",
      PORT: 3011,
      DATA_DIR: "/mnt/plex/solarsim-mods",
      PUBLIC_BASE_URL: "https://mods.solarsim.fun",
      ACCOUNTS_URL: "https://accounts.notaglitch.net",
      ACCOUNTS_INTERNAL_URL: "http://127.0.0.1:3007",
      NAG_CLIENT_ID: "solarsim-mods",
    },
    max_memory_restart: "256M",
    time: true,
  }],
};
