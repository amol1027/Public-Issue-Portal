// portal.js — Client-side enhancements + theme toggle

/* ─── Theme Toggle ─────────────────────────────────────── */
const SUN_ICON = `<svg xmlns="http://www.w3.org/2000/svg" width="17" height="17" viewBox="0 0 24 24"
  fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
  <circle cx="12" cy="12" r="4"/>
  <path d="M12 2v2M12 20v2M4.93 4.93l1.41 1.41M17.66 17.66l1.41 1.41M2 12h2M20 12h2M6.34 17.66l-1.41 1.41M19.07 4.93l-1.41 1.41"/>
</svg>`;

const MOON_ICON = `<svg xmlns="http://www.w3.org/2000/svg" width="17" height="17" viewBox="0 0 24 24"
  fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
  <path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"/>
</svg>`;

function updateThemeIcon() {
  const btn = document.getElementById('theme-toggle');
  if (!btn) return;
  const isDark = document.documentElement.classList.contains('dark');
  // Show sun (go light) when dark; show moon (go dark) when light
  btn.innerHTML = isDark ? SUN_ICON : MOON_ICON;
  btn.title = isDark ? 'Switch to light mode' : 'Switch to dark mode';
}

// Make toggleTheme globally accessible (called from navbar onclick)
window.toggleTheme = function toggleTheme() {
  const isDark = document.documentElement.classList.toggle('dark');
  localStorage.setItem('pip-theme', isDark ? 'dark' : 'light');
  updateThemeIcon();
}

/* ─── DOMContentLoaded ──────────────────────────────────── */
document.addEventListener('DOMContentLoaded', () => {

  // Render theme icon on load
  updateThemeIcon();

  // ── Flash message auto-dismiss ──
  document.querySelectorAll('.alert-auto-dismiss').forEach(el => {
    setTimeout(() => {
      el.style.transition = 'opacity 0.5s';
      el.style.opacity = '0';
      setTimeout(() => el.remove(), 500);
    }, 4000);
  });

  // ── Copy to clipboard (data-copy attr) ──
  document.querySelectorAll('[data-copy]').forEach(el => {
    el.style.cursor = 'pointer';
    el.title = 'Click to copy';
    el.addEventListener('click', () => {
      navigator.clipboard.writeText(el.dataset.copy).then(() => {
        const orig = el.textContent;
        el.textContent = 'Copied!';
        setTimeout(() => (el.textContent = orig), 1500);
      });
    });
  });

  // ── Confirm dialogs ──
  document.querySelectorAll('[data-confirm]').forEach(el => {
    el.addEventListener('click', e => {
      if (!confirm(el.dataset.confirm)) e.preventDefault();
    });
  });

  // ── Char counter for textareas with maxlength ──
  document.querySelectorAll('textarea[maxlength]').forEach(ta => {
    const max = ta.getAttribute('maxlength');
    const counter = document.createElement('div');
    counter.className = 'form-hint text-right mt-1';
    counter.textContent = `0 / ${max}`;
    ta.parentNode.insertBefore(counter, ta.nextSibling);
    ta.addEventListener('input', () => {
      counter.textContent = `${ta.value.length} / ${max}`;
    });
  });

  // ── Animate table rows staggered ──
  document.querySelectorAll('.data-table tbody tr').forEach((row, i) => {
    row.style.animationDelay = `${i * 0.035}s`;
    row.classList.add('fade-up');
    row.style.opacity = '0';
  });

  // ── Category card selection (submit form) ──
  document.querySelectorAll('.cat-btn input[type="radio"]').forEach(radio => {
    const updateSelected = () => {
      document.querySelectorAll('.cat-btn').forEach(b => b.classList.remove('selected'));
      if (radio.checked) radio.closest('.cat-btn').classList.add('selected');
    };
    radio.addEventListener('change', updateSelected);
    if (radio.checked) updateSelected();
  });

});
