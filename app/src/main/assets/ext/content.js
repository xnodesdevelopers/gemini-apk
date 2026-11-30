
(() => {
  'use strict';

  // Viewport: edge-to-edge, no pinch/input zoom
  const setViewport = () => {
    let m = document.querySelector('meta[name=viewport]');
    if (!m) { m = document.createElement('meta'); m.name = 'viewport'; document.head?.appendChild(m); }
    m.content = 'width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no,viewport-fit=cover';
    let t = document.querySelector('meta[name=theme-color]');
    if (!t) { t = document.createElement('meta'); t.name = 'theme-color'; document.head?.appendChild(t); }
    t.content = getComputedStyle(document.body || document.documentElement).backgroundColor || '#131314';
  };

  // Native-feel CSS
  const css = `
    html, body { overscroll-behavior: none !important; -webkit-font-smoothing: antialiased; -moz-osx-font-smoothing: grayscale; text-rendering: optimizeLegibility; }
    * { -webkit-tap-highlight-color: transparent !important; }
    html { -webkit-text-size-adjust: 100%; }
    body { padding-top: env(safe-area-inset-top); padding-bottom: env(safe-area-inset-bottom); padding-left: env(safe-area-inset-left); padding-right: env(safe-area-inset-right); -webkit-touch-callout: none; }
    button, a, [role=button], [role=menuitem], [role=tab] { touch-action: manipulation; user-select: none; -webkit-user-select: none; transition: transform .12s cubic-bezier(.2,.8,.2,1), opacity .12s; }
    button:active, [role=button]:active, [role=menuitem]:active { transform: scale(.94); opacity: .85; }
    textarea, input, [contenteditable=true], .ql-editor, p, pre, code, message-content, .markdown { user-select: text; -webkit-user-select: text; }
    input, textarea, [contenteditable=true] { font-size: 16px !important; }
    * { scrollbar-width: none; } *::-webkit-scrollbar { display: none; }
  `;
  const style = document.createElement('style');
  style.textContent = css;
  (document.head || document.documentElement).appendChild(style);

  // Haptics on tap
  const vib = () => navigator.vibrate && navigator.vibrate(8);
  document.addEventListener('pointerdown', e => {
    if (e.target.closest('button,[role=button],[role=menuitem],[role=tab],a')) vib();
  }, { passive: true, capture: true });

  // Focus prompt box
  const input = () => document.querySelector('rich-textarea .ql-editor, .ql-editor[contenteditable=true], textarea');
  document.addEventListener('keydown', e => {
    const typing = /INPUT|TEXTAREA/.test(document.activeElement?.tagName) || document.activeElement?.isContentEditable;
    if (((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === 'k') || (e.key === '/' && !typing)) {
      e.preventDefault(); input()?.focus();
    }
  });

  // Apply once DOM is ready, auto-focus prompt
  const ready = () => { setViewport(); setTimeout(() => input()?.focus(), 600); };
  document.readyState === 'loading' ? document.addEventListener('DOMContentLoaded', ready) : ready();

  // Re-apply on SPA navigation
  let last = location.href;
  new MutationObserver(() => {
    if (location.href !== last) { last = location.href; setViewport(); }
  }).observe(document.documentElement, { childList: true, subtree: true });
})();
