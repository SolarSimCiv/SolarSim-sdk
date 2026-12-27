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

  // Age ratings (IARC and the national boards), under the copyright line of every page.
  var ratings = [
    ['esrb-e.svg', 'ESRB - Everyone', '', 'The Americas'],
    ['pegi-3.svg', 'PEGI 3', '', 'Europe'],
    ['grac-15.svg', 'GRAC - Ages 15+', 'Crime', 'South Korea'],
    ['dgsc-15.jpg', 'DGSC - PG 15', 'Anti-society', 'Taiwan'],
    ['russia-16.svg', 'Russia - 16+', 'Violence', 'Russia'],
    ['acb-m.png', 'ACB - Mature', 'Mature Themes, Online Interactivity and Chat', 'Australia'],
    ['iarc-3.svg', 'IARC - 3+', '', 'Other Regions'],
    ['usk-0.svg', 'USK - Everyone', '', 'Germany'],
    ['classind-l.svg', 'ClassInd - All ages', '', 'Brazil']
  ];
  function ratingsRow() {
    return '<div class="iarc-footer-bar"><div class="iarc-row">' + ratings.map(function (r) {
      var says = r[1] + '. ' + (r[2] ? 'Descriptors: ' + r[2] + '. ' : '') + 'Region: ' + r[3] + '. Interactive: Users Interact.';
      return '<div class="iarc-item" tabindex="0" role="img" aria-label="' + says + '">' +
        '<img src="/images/ratings/' + r[0] + '" alt="" height="68" loading="lazy">' +
        '<div class="iarc-tooltip">' +
          '<div class="iarc-tooltip-header">' + r[1] + '</div>' +
          (r[2] ? '<div class="iarc-tooltip-desc">Descriptors: ' + r[2] + '</div>' : '') +
          '<div class="iarc-tooltip-meta">Region: ' + r[3] + '</div>' +
          '<div class="iarc-tooltip-meta">Interactive: Users Interact</div>' +
        '</div></div>';
    }).join('') + '</div></div>';
  }
  // Keeps every rating's tooltip inside the window, also while hidden: it would widen the page on a phone.
  function placeRatings() {
    var wide = document.documentElement.clientWidth, half = 118;
    document.querySelectorAll('.iarc-item').forEach(function (item) {
      var at = item.getBoundingClientRect(), middle = at.left + at.width / 2;
      item.style.setProperty('--iarc-shift', Math.max(half - middle, Math.min(0, wide - half - middle)) + 'px');
    });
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
        ratingsRow() +
      '</footer>';
    placeRatings();
    window.addEventListener('resize', placeRatings);
    document.querySelectorAll('.iarc-item img').forEach(function (img) { img.addEventListener('load', placeRatings); });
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
