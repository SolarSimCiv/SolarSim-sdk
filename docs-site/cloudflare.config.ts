// Cloudflare CLI (cf) configuration for docs.solarsim.fun
export default {
  name: "solarsim-docs",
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
  routes: [
    { pattern: "docs.solarsim.fun", custom_domain: true },
  ],
};
