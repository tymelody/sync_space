<template>
  <div id="app" class="app-shell">
    <router-view />
  </div>
</template>

<script setup>
</script>

<style>
:root {
  color-scheme: dark;
  --bg-primary: #0b1220;
  --bg-secondary: #111a2c;
  --bg-tertiary: #172235;
  --surface: rgba(17, 25, 40, 0.78);
  --surface-strong: rgba(17, 25, 40, 0.92);
  --border: rgba(148, 163, 184, 0.2);
  --text-primary: #e7edf7;
  --text-secondary: rgba(231, 237, 247, 0.78);
  --text-muted: rgba(203, 213, 225, 0.62);
  --accent: #60a5fa;
  --accent-strong: #3b82f6;
  --accent-warm: #2563eb;
  --shadow-soft: 0 16px 40px rgba(2, 8, 20, 0.26);
  --radius: 14px;
  --radius-lg: 18px;
  --space: 16px;

  --el-color-primary: #3b82f6;
  --el-color-primary-light-3: #60a5fa;
  --el-color-primary-light-5: #93c5fd;
  --el-border-radius-base: 10px;
  --el-fill-color-blank: rgba(15, 23, 42, 0.96);
  --el-bg-color-overlay: rgba(15, 23, 42, 0.96);
  --el-border-color: rgba(148, 163, 184, 0.28);
}

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html {
  scroll-behavior: smooth;
}

body {
  font-family: 'PingFang SC', 'Microsoft YaHei', 'Segoe UI', sans-serif;
  background: linear-gradient(180deg, var(--bg-primary) 0%, var(--bg-secondary) 100%);
  color: var(--text-primary);
  min-height: 100vh;
  text-rendering: optimizeLegibility;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

#app {
  min-height: 100vh;
}

.app-shell {
  min-height: 100vh;
  position: relative;
  isolation: isolate;
}

.app-shell::before {
  content: '';
  position: fixed;
  inset: 0;
  pointer-events: none;
  background-image: linear-gradient(rgba(148, 163, 184, 0.05) 1px, transparent 1px),
    linear-gradient(90deg, rgba(148, 163, 184, 0.05) 1px, transparent 1px);
  background-size: 72px 72px;
  mask-image: radial-gradient(circle at center, black 45%, transparent 90%);
  opacity: 0.18;
  z-index: -1;
}

a {
  text-decoration: none;
  color: inherit;
}

button,
input,
textarea,
select {
  font: inherit;
}

::selection {
  background: rgba(59, 130, 246, 0.35);
  color: #fff;
}

::-webkit-scrollbar {
  width: 10px;
  height: 10px;
}

::-webkit-scrollbar-track {
  background: rgba(255, 255, 255, 0.04);
}

::-webkit-scrollbar-thumb {
  background: linear-gradient(180deg, rgba(96, 165, 250, 0.78), rgba(59, 130, 246, 0.72));
  border-radius: 999px;
  border: 2px solid transparent;
  background-clip: padding-box;
}

/* Minimal visual system for all pages */
.home,
.login-page,
.register-page {
  background: linear-gradient(180deg, var(--bg-primary) 0%, var(--bg-secondary) 100%) !important;
}

.ambient-bg,
.bg-gradient-orbs,
.floating-shapes,
.particles,
.gradient-orb,
.floating-particles {
  display: none !important;
}

.glass-header,
.category-strip {
  background: rgba(11, 18, 32, 0.88) !important;
  backdrop-filter: blur(10px) !important;
  -webkit-backdrop-filter: blur(10px) !important;
  border-color: var(--border) !important;
  box-shadow: none !important;
}

.glass-card,
.sidebar-card,
.note-card,
.search-container,
.notification-panel,
.glass-dropdown {
  background: var(--surface) !important;
  border: 1px solid var(--border) !important;
  border-radius: var(--radius-lg) !important;
  box-shadow: var(--shadow-soft) !important;
  backdrop-filter: blur(8px) !important;
  -webkit-backdrop-filter: blur(8px) !important;
}

.feature-showcase,
.features-panel {
  opacity: 0.92;
}

.btn-register,
.login-btn,
.register-btn,
.cta-btn,
.feed-tab.active {
  background: linear-gradient(135deg, var(--accent), var(--accent-strong)) !important;
  border-color: transparent !important;
  box-shadow: 0 8px 22px rgba(37, 99, 235, 0.32) !important;
}

.btn-login,
.feed-tab,
.category-btn,
.search-box,
.nav-btn,
.tag-option,
.social-btn,
.load-more-btn {
  background: rgba(15, 23, 42, 0.62) !important;
  border: 1px solid var(--border) !important;
  color: var(--text-secondary) !important;
}

.brand,
.brand-name,
.features-header h2,
.stat-value {
  background: none !important;
  -webkit-text-fill-color: currentColor !important;
  color: var(--text-primary) !important;
}

* {
  transition-duration: 0.18s !important;
}

@media (prefers-reduced-motion: reduce) {
  *,
  *::before,
  *::after {
    animation: none !important;
    transition: none !important;
  }
}
</style>
