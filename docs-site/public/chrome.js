/**
 * SolarSim Modding SDK Docs (docs.solarsim.fun) — shared navbar + footer,
 * adapted from SolarSimCiv-website/js/chrome.js.
 */
(function () {
  var themes = [
    ["solarsim", "🪐 SolarSim (Default)"],
    ["nag-studio", "🟣 NAG Studio"],
    ["nag-studio-pink", "💖 NAG Studio (Pink)"],
    ["nag-records", "🎧 NAG Records"],
    ["dark-cyber", "Cyber Neon"],
    ["dark-midnight", "Midnight Blue"],
    ["dark-forest", "Emerald Forest"],
    ["dark-sunset", "Sunset Crimson"],
    ["light-original", "Daylight"],
  ];

  var local = /^(localhost|127\.0\.0\.1)$/.test(location.hostname);
  var ACCOUNTS = local ? "http://localhost:3007" : "https://accounts.notaglitch.net";
  var signIn = "/auth/nag/start?return_to=" + encodeURIComponent(location.pathname + location.search);

  var nav = document.getElementById("site-nav");
  if (nav) {
    nav.outerHTML =
      '<nav class="custom-navbar">' +
        '<a href="/" class="nav-brand">' +
          '<img class="brand-icon" src="/images/solarsim-icon-192.png" alt="" width="46" height="46">' +
          '<span class="brand-stack">SolarSim Docs<span class="brand-by">by Not a Glitch Studios</span></span>' +
        '</a>' +
        '<div class="nav-links">' +
          '<a href="https://solarsim.fun">SolarSim Civ</a>' +
          '<a href="/downloads">SDK Downloads</a>' +
          '<a href="https://mods.solarsim.fun">Mods</a>' +
          '<a href="https://solarsim.fun/server-panel">Server Panel</a>' +
          '<div class="nav-dropdown">' +
            '<button type="button" class="nav-dropdown-trigger" aria-expanded="false" aria-controls="sites-menu">Sites ▾</button>' +
            '<div class="nav-dropdown-menu" id="sites-menu">' +
              '<a href="https://www.notaglitch.net" target="_blank" rel="noopener">Not a Glitch Studios</a>' +
              '<a href="https://games.notaglitch.net" target="_blank" rel="noopener">Not a Glitch Games</a>' +
              '<a href="https://solarsim.fun" target="_blank" rel="noopener">SolarSim Civ</a>' +
              '<a href="https://docs.solarsim.fun">Modding SDK Docs</a>' +
              '<a href="https://mods.solarsim.fun">SolarSim Mods</a>' +
              '<a href="https://music.notaglitch.net" target="_blank" rel="noopener">Not a Glitch Records</a>' +
              '<a href="https://notaglitchrecords.bandcamp.com/" target="_blank" rel="noopener">Records Bandcamp</a>' +
              '<a href="https://shop.notaglitch.net" target="_blank" rel="noopener">Merch Shop</a>' +
              '<a href="https://accounts.notaglitch.net" target="_blank" rel="noopener">Accounts</a>' +
              '<a href="https://meta-achievements.org" target="_blank" rel="noopener">Meta-Achievements.org</a>' +
              '<a href="https://epicachievements.org" target="_blank" rel="noopener">EpicAchievements.org</a>' +
              '<a href="https://www.andromedacat.net" target="_blank" rel="noopener">Andromeda\'s Projects</a>' +
              '<a href="https://support.notaglitch.net" target="_blank" rel="noopener">Support</a>' +
            '</div>' +
          '</div>' +
          '<a href="' + signIn + '" class="nav-account" id="navAccount" data-nag-account data-me-url="/api/me" data-signout-url="/api/logout" data-signin-href="' + signIn + '">Sign in</a>' +
          '<div class="theme-dropdown">' +
            '<button id="themeBtn" class="theme-btn" title="Switch Theme" type="button">🎨 Theme</button>' +
            '<div id="themeMenu" class="theme-menu">' +
              themes.map(function (t) { return '<button class="theme-opt" type="button" data-theme="' + t[0] + '">' + t[1] + '</button>'; }).join("") +
            '</div>' +
          '</div>' +
        '</div>' +
        '<div class="nav-toggle"><span></span><span></span><span></span></div>' +
      '</nav>';
  }

  var foot = document.getElementById("site-footer");
  if (foot) {
    foot.outerHTML =
      '<footer class="custom-footer">' +
        '<a href="https://games.notaglitch.net" target="_blank" rel="noopener"><img src="/images/nag-games-wordmark.png" alt="Not a Glitch Games" class="footer-logo footer-logo-games"></a>' +
        '<p class="footer-copy" style="margin-bottom:4px">SolarSim Civ is a Not a Glitch Studios game. Created by FerretLife.</p>' +
        '<div class="footer-links">' +
          '<a href="https://solarsim.fun">SolarSim Civ</a>' +
          '<a href="/">SDK Docs</a>' +
          '<a href="/downloads">SDK Downloads</a>' +
          '<a href="https://mods.solarsim.fun">Mods</a>' +
          '<a href="https://solarsim.fun/server-panel">Server Panel</a>' +
          '<a href="https://www.notaglitch.net" target="_blank" rel="noopener">Not a Glitch Studios</a>' +
          '<a href="https://support.notaglitch.net" target="_blank" rel="noopener">Support</a>' +
          '<a href="mailto:contact@notaglitch.net">contact@notaglitch.net</a>' +
          '<a href="https://solarsim.fun/privacy">Privacy Policy</a>' +
          '<a href="https://solarsim.fun/terms">Terms of Service</a>' +
        '</div>' +
        '<p class="footer-copy">&copy; 2026 Not a Glitch Studios. All rights reserved.</p>' +
      '</footer>';
  }
  if (nav && !window.__ssAccountWidget) {
    window.__ssAccountWidget = true;
    var css = document.createElement("link");
    css.rel = "stylesheet";
    css.href = ACCOUNTS + "/nag-account.css?v=1";
    document.head.appendChild(css);
    var js = document.createElement("script");
    js.src = ACCOUNTS + "/nag-account.js?v=1";
    js.defer = true;
    document.head.appendChild(js);
  }
})();
