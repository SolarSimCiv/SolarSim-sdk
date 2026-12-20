module.exports = {
  apps: [{
    name: "solarsim-docs",
    script: "src/server-pluto.mjs",
    cwd: __dirname,
    instances: 1,
    exec_mode: "fork",
    env: { NODE_ENV: "production", PORT: 3008 },
    max_memory_restart: "128M",
    time: true,
  }],
};
