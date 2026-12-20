/**
 * Not a Glitch Studios - Navigation & Theme Engine
 * Backbone from MusicSite nav.js / mynotaglitch main.js.
 *
 * Each page declares its own default via <html data-default-theme="...">.
 * The main site (www/root) defaults to nag-studio; the shop defaults to
 * nag-shop. Saved preferences are scoped per default theme so the two
 * subdomains (www.notaglitch.net vs shop.notaglitch.net) keep independent
 * theme choices even if a cookie is shared across *.notaglitch.net.
 */

(function () {
  function getCookie(name) {
    const nameEQ = name + "=";
    const ca = document.cookie.split(';');
    for (let i = 0; i < ca.length; i++) {
      let c = ca[i];
      while (c.charAt(0) === ' ') c = c.substring(1);
      if (c.indexOf(nameEQ) === 0) return decodeURIComponent(c.substring(nameEQ.length));
    }
    return null;
  }

  const pageDefault = document.documentElement.getAttribute('data-default-theme') || 'nag-studio';
  // Per-page storage key so www and shop don't overwrite each other's choice.
  const storageKey = 'siteTheme:' + pageDefault;
  // Expose for the switcher below.
  window.__NAG_THEME_KEY = storageKey;
  window.__NAG_THEME_DEFAULT = pageDefault;

  const savedTheme = localStorage.getItem(storageKey) || getCookie(storageKey) || pageDefault;
  if (savedTheme) {
    document.documentElement.setAttribute('data-theme', savedTheme);
  }
})();

document.addEventListener('DOMContentLoaded', () => {
  // Hide Sites entries already linked elsewhere in the navbar or matching this site.
  (function filterSitesDropdown() {
    const nav = document.querySelector('.custom-navbar');
    if (!nav) return;
    const dropdown = Array.from(nav.querySelectorAll('.nav-dropdown')).find(el => {
      const trigger = el.querySelector('.nav-dropdown-trigger');
      return trigger && /^Sites\b/i.test(trigger.textContent.trim());
    });
    if (!dropdown) return;
    const menu = dropdown.querySelector('.nav-dropdown-menu');
    if (!menu) return;
    function siteKey(href) {
      try {
        const url = new URL(href, window.location.href);
        if (!/^https?:$/.test(url.protocol)) return null;
        const host = url.hostname.toLowerCase().replace(/^www\./, '');
        if (host === 'go.notaglitch.net' && /^\/bandcamp(?:\/|$)/i.test(url.pathname)) {
          return 'notaglitchrecords.bandcamp.com';
        }
        return host;
      } catch (_) { return null; }
    }
    const existing = new Set([siteKey(window.location.href)]);
    nav.querySelectorAll('a[href]').forEach(link => {
      if (dropdown.contains(link)) return;
      const key = siteKey(link.getAttribute('href'));
      if (key) existing.add(key);
    });
    menu.querySelectorAll('a[href]').forEach(link => {
      const key = siteKey(link.getAttribute('href'));
      if (key && existing.has(key)) link.remove();
      else if (key) existing.add(key);
    });
  })();
  // 1. Mobile navigation menu toggle
  const navToggle = document.querySelector('.nav-toggle');
  const navLinks = document.querySelector('.nav-links');

  if (navToggle && navLinks) {
    navToggle.addEventListener('click', (e) => {
      e.stopPropagation();
      navLinks.classList.toggle('active');
      navToggle.classList.toggle('active');
    });

    document.addEventListener('click', (e) => {
      if (!navLinks.contains(e.target) && !navToggle.contains(e.target) && navLinks.classList.contains('active')) {
        navLinks.classList.remove('active');
        navToggle.classList.remove('active');
      }
    });
  }

  // Sites menu is a disclosure, not a navigation link.
  const sitesTrigger = document.querySelector('button.nav-dropdown-trigger');
  if (sitesTrigger) {
    const dropdown = sitesTrigger.closest('.nav-dropdown');
    const setOpen = open => {
      dropdown.classList.toggle('is-open', open);
      sitesTrigger.setAttribute('aria-expanded', String(open));
    };
    sitesTrigger.addEventListener('click', () => setOpen(!dropdown.classList.contains('is-open')));
    document.addEventListener('click', e => { if (!dropdown.contains(e.target)) setOpen(false); });
    document.addEventListener('keydown', e => {
      if (e.key === 'Escape' && dropdown.classList.contains('is-open')) { setOpen(false); sitesTrigger.focus(); }
    });
    if (navToggle) navToggle.addEventListener('click', () => setOpen(false));
  }

  // 2. Theme Switcher Engine
  const themeBtn = document.getElementById('themeBtn');
  const themeMenu = document.getElementById('themeMenu');

  if (themeBtn && themeMenu) {
    themeBtn.addEventListener('click', (e) => {
      e.stopPropagation();
      // A navigation dropdown must never remain open beneath another one.
      const profile = document.querySelector('.ss-profile-wrap');
      if (profile) {
        const drawer = profile.querySelector('.ss-profile-drawer');
        const trigger = profile.querySelector('.nav-account');
        if (drawer) drawer.hidden = true;
        if (trigger) trigger.setAttribute('aria-expanded', 'false');
        profile.classList.remove('open');
      }
      themeMenu.classList.toggle('show');
    });

    document.addEventListener('click', () => {
      themeMenu.classList.remove('show');
    });

    themeMenu.querySelectorAll('.theme-opt').forEach(opt => {
      opt.addEventListener('click', () => {
        const theme = opt.getAttribute('data-theme');
        if (theme) {
          const key = window.__NAG_THEME_KEY || 'siteTheme';
          document.documentElement.setAttribute('data-theme', theme);
          localStorage.setItem(key, theme);
          document.cookie = `${key}=${encodeURIComponent(theme)};path=/;max-age=31536000`;
          themeMenu.classList.remove('show');
        }
      });
    });
  }

  // 3. Navbar scroll glow effect
  window.addEventListener('scroll', () => {
    const navbar = document.querySelector('.custom-navbar');
    if (navbar) {
      if (window.scrollY > 40) {
        navbar.style.boxShadow = '0 8px 30px rgba(0, 0, 0, 0.7)';
        navbar.style.borderBottomColor = 'var(--accent-color)';
      } else {
        navbar.style.boxShadow = '0 4px 20px rgba(0, 0, 0, 0.4)';
        navbar.style.borderBottomColor = 'var(--border-color)';
      }
    }
  });
});
