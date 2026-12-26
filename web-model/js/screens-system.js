'use strict';

/* ============================================================
   SwitchControl browser model – system screens
   Dashboard, onboarding, settings hub, scan controls, scan speed,
   switch input, accessibility setup, appearance, help, about.
   Mirrors the Android Compose screens.
   ============================================================ */

/* ------------------------- shared helpers ------------------------ */

function summaryRow(label, value) {
  return `<div class="summary-row"><span class="summary-label">${esc(label)}</span><span class="summary-value">${esc(value)}</span></div>`;
}

function titleSmall(text) {
  return `<div style="font-size:.875rem;font-weight:500;line-height:1.35">${esc(text)}</div>`;
}

function smallNote(text, extraClass = '') {
  return `<p class="small ${extraClass}" style="margin:0">${esc(text)}</p>`;
}

function mediumNote(text, muted = true) {
  return `<p class="body-text ${muted ? 'muted' : ''}" style="margin:0">${text}</p>`;
}

function bulletRow(text) {
  return `<div class="row nowrap" style="align-items:flex-start;gap:10px;padding:3px 0">
    <span style="color:var(--primary);flex:none;display:inline-flex;margin-top:2px">${icon('check_circle', 18)}</span>
    <span class="body-text" style="flex:1;min-width:0">${esc(text)}</span>
  </div>`;
}

function feedbackSummary() {
  return [settings.soundFeedback && 'Sound', settings.vibrationFeedback && 'Vibration', settings.audioGuidance && 'Speech']
    .filter(Boolean).join(', ') || 'Off';
}

function directionLabel(dir) {
  return dir === 'BACKWARD' ? 'Backward' : 'Forward';
}

/* --------------------------- sliders ----------------------------- */

function num(v, min, max, digits = 2) {
  const n = Number(v);
  const clamped = clamp(n, min, max);
  return Number(clamped.toFixed(digits));
}

registerSlider('scanIntervalSec', {
  format: (v) => formatSeconds(Math.round(v * 1000)),
  commit: (v) => setScanInterval(Math.round(v * 1000))
});
registerSlider('rowColumnColumns', {
  format: (v) => `${Math.round(v)}`,
  commit: (v) => updateSettings((s) => Object.assign(s, { rowColumnColumns: clamp(Math.round(v), 1, 4) }))
});
registerSlider('groupSize', {
  format: (v) => `${Math.round(v)}`,
  commit: (v) => updateSettings((s) => Object.assign(s, { groupSize: clamp(Math.round(v), 2, 8) }))
});
registerSlider('debounceMs', {
  format: (v) => `${Math.round(v)} ms`,
  commit: (v) => updateSettings((s) => Object.assign(s, { debounceMs: clamp(Math.round(v), 150, 1500) }))
});
registerSlider('fontScale', {
  format: (v) => `${Math.round(v * 100)}%`,
  commit: (v) => updateSettings((s) => Object.assign(s, { fontScale: num(v, 0.85, 1.6) }))
});
registerSlider('buttonScale', {
  format: (v) => `${Math.round(v * 100)}%`,
  commit: (v) => updateSettings((s) => Object.assign(s, { buttonScale: num(v, 0.85, 1.4) }))
});
registerSlider('highlightThicknessDp', {
  format: (v) => `${Math.round(v)} dp`,
  commit: (v) => updateSettings((s) => Object.assign(s, { highlightThicknessDp: clamp(Math.round(v), 1, 8) }))
});
registerSlider('speechRate', {
  format: (v) => `${Number(v).toFixed(1)}×`,
  commit: (v) => updateSettings((s) => Object.assign(s, { speechRate: num(v, 0.5, 2) }))
});
registerSlider('speechVolume', {
  format: (v) => `${Math.round(v * 100)}%`,
  commit: (v) => updateSettings((s) => Object.assign(s, { speechVolume: num(v, 0, 1, 1) }))
});

/* ------------------------ scan speed preview --------------------- */

let previewTimer = null;
let previewIntervalMs = 0;

function startPreviewTimer() {
  stopPreviewTimer();
  state.previewIndex = 0;
  previewIntervalMs = settings.scanIntervalMs;
  if (state.current !== 'scan_speed') return;
  previewTimer = setInterval(() => {
    if (state.current !== 'scan_speed' || modal) return;
    const step = settings.scanDirection === 'BACKWARD' ? -1 : 1;
    state.previewIndex = ((state.previewIndex + step) % 4 + 4) % 4;
    updatePreviewDom();
  }, settings.scanIntervalMs);
}

function stopPreviewTimer() {
  if (previewTimer) clearInterval(previewTimer);
  previewTimer = null;
  previewIntervalMs = 0;
}

function updatePreviewDom() {
  for (let i = 0; i < 4; i++) {
    const tile = document.getElementById(`preview-tile-${i}`);
    const label = document.getElementById(`preview-tile-label-${i}`);
    const active = i === state.previewIndex;
    if (tile) tile.classList.toggle('now', active);
    if (label) label.textContent = active ? 'Now' : 'Option';
  }
}

function syncPreviewTimer() {
  if (state.current !== 'scan_speed' || modal) {
    if (previewTimer) { clearInterval(previewTimer); previewTimer = null; }
    return;
  }
  if (!previewTimer) { startPreviewTimer(); return; }
  if (previewIntervalMs !== settings.scanIntervalMs) {
    // Speed changed: restart the delay like Android's LaunchedEffect key.
    clearInterval(previewTimer);
    previewIntervalMs = settings.scanIntervalMs;
    previewTimer = setInterval(() => {
      if (state.current !== 'scan_speed' || modal) return;
      const step = settings.scanDirection === 'BACKWARD' ? -1 : 1;
      state.previewIndex = ((state.previewIndex + step) % 4 + 4) % 4;
      updatePreviewDom();
    }, settings.scanIntervalMs);
  }
}

addAfterRender(syncPreviewTimer);

/* ---------------------------- dashboard -------------------------- */

const DASHBOARD_FEATURES = [
  { title: 'Faster scan', iconName: 'speed', special: 'faster' },
  { title: 'Slower scan', iconName: 'speed', special: 'slower' },
  { title: 'Phone calls', subtitle: 'Call a contact or emergency number', iconName: 'call', route: 'calls' },
  { title: 'Messages', subtitle: 'Preset and custom text messages', iconName: 'chat', route: 'messages' },
  { title: 'Media control', subtitle: 'Play, pause, next, volume', iconName: 'play_circle', route: 'media' },
  { title: 'Smart home', subtitle: 'Lights, fans, AC and plugs', iconName: 'home', route: 'smarthome' },
  { title: 'Emergency', subtitle: 'Call for help with confirmation', iconName: 'emergency', route: 'emergency' },
  { title: 'Switch settings', subtitle: 'Input, scanning and accessibility', iconName: 'settings', route: 'settings' }
];

function dashboardFeatures() {
  return DASHBOARD_FEATURES.map((f) => Object.assign({}, f, {
    subtitle: f.subtitle || `Now ${formatSeconds(settings.scanIntervalMs)}`
  }));
}

function screenDashboard() {
  const features = dashboardFeatures();
  const connected = runtime.lastInput != null;
  const source = sourceById(settings.switchSource);
  const statusText = !runtime.serviceEnabled ? 'Setup needed'
    : globalScan.status === 'SCANNING' ? 'Scanning other apps'
      : globalScan.status === 'PAUSED' ? 'Scanning paused' : 'Ready';
  const g = globalState();
  const actionLabel = !g.available ? 'Set up scanning'
    : globalScan.status === 'SCANNING' ? 'Pause scanning'
      : globalScan.status === 'PAUSED' ? 'Resume scanning' : 'Start scanning';
  const actionIcon = globalScan.status === 'SCANNING' ? 'pause'
    : globalScan.status === 'PAUSED' ? 'play' : 'touch';

  const header = `<header class="topbar">
    <div class="brand-title">${logo(34)}<span>SwitchControl</span></div>
    <button type="button" class="icon-btn" data-action="go-help" aria-label="Help and tutorial" title="Help and tutorial">${icon('help_outline', 24)}</button>
    <button type="button" class="icon-btn" data-action="go-settings" aria-label="Settings" title="Settings">${icon('settings', 24)}</button>
  </header>`;

  const body = `<div class="page">
    <section class="hero">
      <div class="hero-kicker">Welcome back</div>
      <h1>Your phone, one press at a time</h1>
      <div style="height:16px"></div>
      <div><span class="chip">${esc(statusText)}</span></div>
      <div style="height:16px"></div>
      <button type="button" class="big-btn" data-action="dashboard-hero-action">
        ${icon(actionIcon, 26)}
        <span class="btn-text"><span class="big-label">${esc(actionLabel)}</span></span>
      </button>
      <div class="hero-links">
        <button type="button" class="text-btn" data-action="open-scan-control">Scan controls</button>
        ${globalScan.status !== 'IDLE' ? `<button type="button" class="text-btn" data-action="stop-global-scan">Stop scanning</button>` : ''}
      </div>
    </section>

    <div class="row">
      ${statusChip(runtime.serviceEnabled ? 'Accessibility on' : 'Accessibility off', runtime.serviceEnabled ? 'good' : 'warn', 'accessibility')}
      ${statusChip(source.label, 'neutral')}
    </div>

    ${switchStatusIndicator({
      connected,
      sourceLabel: settings.switchKeyLabel,
      lastInputLabel: runtime.lastInput ? `last press ${runtime.lastInput.keyLabel}` : null
    })}

    ${scanBarSlot()}

    ${features.map((f, i) => accessibleCard({
      title: f.title, subtitle: f.subtitle, iconName: f.iconName,
      action: 'dashboard-feature', data: { index: i }, label: f.title
    })).join('')}

    <p class="small" style="margin:4px 0 0">${esc(settings.appScanningEnabled
      ? 'Press your switch when a card is highlighted to open it.'
      : 'In-app scanning is off. Turn it on in Settings, or use touch.')}</p>
  </div>`;

  return header + body;
}

/* --------------------------- onboarding -------------------------- */

const ONBOARDING_INTRO = [
  { iconName: 'touch', title: 'Built for one switch', body: 'Use a Bluetooth switch, a keyboard key, or any device that acts like a keyboard. No gestures, no tiny targets.' },
  { iconName: 'radar', title: 'Automatic scanning', body: 'Options light up one at a time. The highlight moves on its own at the speed you choose.' },
  { iconName: 'check_circle', title: 'One press to select', body: 'When the option you want is highlighted, press your switch once. A short cooldown prevents accidental double presses.' }
];

function onboardingActions() {
  const i = state.onboardingIndex;
  if (i === 0) return ['Next', 'Skip'];
  if (i === 1 || i === 2) return ['Next', 'Back'];
  if (i === 3) {
    return [`Switch key: ${settings.switchKeyLabel}`, `Scan speed: ${formatSeconds(settings.scanIntervalMs)}`, 'Next', 'Back'];
  }
  return ['Start using SwitchControl', 'Open accessibility settings', 'Back'];
}

function onboardingContent() {
  const i = state.onboardingIndex;
  if (i < 3) {
    const page = ONBOARDING_INTRO[i];
    return `<div class="onboarding-circle">${icon(page.iconName, 64)}</div>
      <h2 class="onboarding-title" style="margin:0">${esc(page.title)}</h2>
      <p class="onboarding-text">${esc(page.body)}</p>`;
  }
  if (i === 3) {
    return `<div class="onboarding-circle">${icon('keyboard', 64)}</div>
      <h2 class="onboarding-title" style="margin:0">Test and tune</h2>
      <p class="onboarding-text">A keyboard key works as a switch. Press your switch (or Space/Enter) when an option is highlighted - this page is the test. Change the key and speed below.</p>
      <p class="onboarding-text" style="color:var(--primary);font-weight:500;margin-top:12px">Last switch press: ${esc(runtime.lastInput ? runtime.lastInput.keyLabel : 'none yet')}</p>`;
  }
  return `<div class="onboarding-circle done">${icon('check_circle', 64)}</div>
    <h2 class="onboarding-title" style="margin:0">You're ready</h2>
    <p class="onboarding-text">Switch: ${esc(settings.switchKeyLabel)} · Speed: ${esc(formatSeconds(settings.scanIntervalMs))} · Theme: ${esc(settings.themeMode.toLowerCase())}</p>
    <p class="small" style="margin-top:8px;max-width:34em">You can change every preference later in Settings.</p>`;
}

function screenOnboarding() {
  const actions = onboardingActions();
  const finishPage = 4;
  const dots = Array.from({ length: finishPage + 1 }, (_, dot) =>
    `<span class="${dot === state.onboardingIndex ? 'active' : ''}"></span>`).join('');
  return `<div class="onboarding-page" style="min-height:100vh;display:flex;flex-direction:column">
    <div class="onboarding-top">
      ${logo(44)}
      <button type="button" class="text-btn" data-action="onboarding-skip">Skip</button>
    </div>
    <div style="height:20px"></div>
    <div class="onboarding-body">${onboardingContent()}</div>
    <div class="onboarding-dots">${dots}</div>
    ${scanBarSlot()}
    <div style="height:10px"></div>
    <div class="onboarding-actions">
      ${actions.map((label, i) => bigButton({
        label, action: 'onboarding-action', data: { index: i }, labelAttr: label
      })).join('')}
    </div>
  </div>`;
}

/* ------------------------- settings hub -------------------------- */

function settingsHubActions() {
  const source = sourceById(settings.switchSource);
  const strategy = strategyById(settings.scanStrategy);
  const strategyDetail = settings.scanStrategy === 'SEQUENTIAL' ? 'single switch'
    : settings.scanStrategy === 'ROW_COLUMN' ? `${settings.rowColumnColumns} columns`
      : `${settings.groupSize} per group`;
  const dir = directionLabel(settings.scanDirection);
  return [
    { title: 'Switch input', subtitle: `${settings.switchKeyLabel} · ${source.label} · debounce ${settings.debounceMs} ms`, iconName: 'keyboard' },
    { title: 'Accessibility service', subtitle: runtime.serviceEnabled ? 'Enabled · scans other apps' : 'Not enabled · needed to scan other apps', iconName: 'accessibility' },
    { title: 'Scanning speed', subtitle: `Highlight moves every ${formatSeconds(settings.scanIntervalMs)}`, iconName: 'speed' },
    { title: 'Scan strategy', subtitle: `${strategy.label} · ${strategyDetail} · ${dir}`, iconName: 'radar' },
    { title: 'In-app scanning', subtitle: settings.appScanningEnabled ? 'On · cards are scannable' : 'Off · touch only', iconName: 'touch' },
    { title: 'Sound feedback', subtitle: settings.soundFeedback ? 'On · tone when the highlight moves' : 'Off', iconName: 'volume_up' },
    { title: 'Vibration feedback', subtitle: settings.vibrationFeedback ? 'On · haptic pulse' : 'Off', iconName: 'vibration' },
    { title: 'Audio guidance', subtitle: settings.audioGuidance ? 'On · speaks highlighted items' : 'Off', iconName: 'voice' },
    { title: 'Profile & preferences', subtitle: 'Display name, stored preferences and profile reset', iconName: 'person' },
    { title: 'Appearance & accessibility', subtitle: 'Theme, text and button size, contrast, motion, feedback', iconName: 'palette' },
    {
      title: 'Smart home connection',
      subtitle: settings.smartHomeDemoMode ? 'Demo mode · simulated devices'
        : (settings.smartHomeUrl.trim() || 'Not configured'),
      iconName: 'home'
    },
    {
      title: 'Emergency contact',
      subtitle: [settings.emergencyContactName, settings.emergencyContactNumber].filter((v) => v.trim() !== '').join(' · ') || 'Not configured',
      iconName: 'emergency'
    },
    { title: 'Help & tutorial', subtitle: 'Scanning, hardware and permissions', iconName: 'help_outline' },
    { title: 'About & privacy', subtitle: 'Version, data handling and limits', iconName: 'info' },
    { title: 'Reset settings', subtitle: 'Restore every preference to its default', iconName: 'restart' }
  ];
}

function strategyFooter() {
  const base = settings.scanStrategy === 'SEQUENTIAL'
    ? 'Sequential scanning: the highlight visits every option in order.'
    : settings.scanStrategy === 'ROW_COLUMN'
      ? 'Row-column scanning: first pick a row, then an item inside it.'
      : 'Group scanning: first pick a block of options, then an item inside it.';
  return `${base} Direction: ${directionLabel(settings.scanDirection).toLowerCase()}.`;
}

function screenSettingsHub() {
  const actions = settingsHubActions();
  const source = sourceById(settings.switchSource);
  const body = `<div class="page">
    ${switchStatusIndicator({
      connected: runtime.lastInput != null,
      sourceLabel: source.label,
      lastInputLabel: runtime.lastInput ? runtime.lastInput.keyLabel : null
    })}
    ${scanBarSlot()}
    ${actions.map((a, i) => accessibleCard({
      title: a.title, subtitle: a.subtitle, iconName: a.iconName,
      action: 'settings-card', data: { index: i }, label: a.title
    })).join('')}
    <p class="small" style="margin:0">${esc(strategyFooter())}</p>
  </div>`;
  return screenScaffold('Settings', body);
}

function openResetSettingsDialog() {
  state.flags.confirmReset = true;
  openDialog({
    title: 'Reset all settings?',
    message: 'Theme, scanning speed, switch key, contacts favourites and the smart-home connection will be restored to defaults. This cannot be undone.',
    options: ['Cancel', 'Reset everything'],
    destructiveIndex: 1,
    onDismiss() { state.flags.confirmReset = false; render(); },
    onSelect(index) {
      state.flags.confirmReset = false;
      if (index === 1) resetAllSettings();
      else render();
    }
  });
}

/* -------------------------- scan control ------------------------- */

function screenScanControl() {
  const enabled = runtime.serviceEnabled;
  const g = globalState();
  const currentLabel = g.currentLabel;
  const statusTitle = !g.available ? 'Accessibility service off'
    : g.status === 'SCANNING' ? 'Scanning'
      : g.status === 'PAUSED' ? 'Paused' : 'Ready';
  const bodyText = currentLabel != null ? currentLabel
    : (g.available ? 'Nothing highlighted yet' : 'Enable the SwitchControl accessibility service to scan other apps.');

  let primaryTile;
  if (g.status === 'SCANNING') {
    primaryTile = controlTile({ label: 'Pause', iconName: 'pause', action: 'global-pause', enabled: g.available });
  } else if (g.status === 'PAUSED') {
    primaryTile = controlTile({ label: 'Resume', iconName: 'play', action: 'global-resume', enabled: g.available });
  } else {
    primaryTile = controlTile({ label: 'Start', iconName: 'play', action: 'global-start', enabled: g.available });
  }

  const panel = `<div class="row" style="gap:8px;flex-wrap:nowrap">
      <span style="flex:none;display:inline-flex;color:${g.available ? 'var(--secondary)' : 'var(--outline)'}">${icon(g.available ? 'check_circle' : 'radio_unchecked', 22)}</span>
      <span class="grow" style="font-size:.875rem;font-weight:600">${esc(statusTitle)}</span>
      ${g.total > 0 ? `<span style="font-size:.875rem;font-weight:500;color:var(--on-surface-variant);flex:none">${esc(`${g.position} / ${g.total}`)}</span>` : ''}
    </div>
    <div style="height:8px"></div>
    <p class="body-large" style="margin:0">${esc(bodyText)}</p>
    ${g.message ? `<div style="height:8px"></div><p class="body-text" style="margin:0;color:var(--error)">${esc(g.message)}</p>` : ''}
    <div style="height:16px"></div>
    <div class="row" style="gap:10px;align-items:stretch;flex-wrap:nowrap">
      <div class="grow" style="display:flex">${primaryTile}</div>
      <div class="grow" style="display:flex">${controlTile({ label: 'Next', iconName: 'touch', action: 'global-next', enabled: g.available })}</div>
      <div class="grow" style="display:flex">${controlTile({ label: 'Stop', iconName: 'stop', action: 'global-stop', enabled: g.available, errorTint: true })}</div>
    </div>
    <div style="height:10px"></div>
    ${bigButton({ label: 'Select highlighted', iconName: 'touch', action: 'global-select', enabled: g.available })}`;

  const body = `<div class="page">
    <div class="row">
      ${enabled ? statusChip('Accessibility on', 'good', 'accessibility') : statusChip('Accessibility off', 'warn', 'accessibility')}
      ${statusChip(`${formatSeconds(settings.scanIntervalMs)} · ${strategyById(settings.scanStrategy).label}`, 'neutral')}
    </div>

    ${!enabled ? sectionCard({
      title: 'Enable the service first',
      subtitle: 'Android requires your explicit consent',
      iconName: 'accessibility',
      body: `<p class="body-text muted" style="margin:0">SwitchControl can only scan other apps while its accessibility service is enabled in system settings.</p>
        <div style="height:12px"></div>
        ${bigButton({ label: 'Open accessibility setup', iconName: 'accessibility', action: 'open-accessibility-setup' })}`
    }) : ''}

    ${sectionCard({
      title: 'Cross-app scanning',
      subtitle: 'Highlights elements in any app',
      iconName: 'radar',
      body: panel
    })}

    ${sectionCard({
      title: 'Tuning',
      iconName: 'speed',
      body: settingNavRow({
        title: 'Scanning speed and strategy',
        description: `${formatSeconds(settings.scanIntervalMs)} · ${strategyById(settings.scanStrategy).label}`,
        action: 'open-scan-speed'
      })
    })}

    ${sectionCard({
      title: 'How this works',
      iconName: 'info',
      body: `<p class="body-text muted" style="margin:0">The highlight is drawn over the current app and the switch activates the highlighted element. System Back, Home, Recents and Notifications are always part of the scan. Protected screens cannot be controlled.</p>`
    })}

    <p class="small" style="margin:0">Buttons on this screen also work with touch, so a helper can start scanning for you.</p>
  </div>`;
  return screenScaffold('Scan controls', body);
}

/* --------------------------- scan speed -------------------------- */

const STRATEGY_DESCRIPTIONS = {
  SEQUENTIAL: 'One by one: every option is highlighted in order. Simple and predictable.',
  ROW_COLUMN: 'Row then item: the scanner first highlights a whole row. One press locks it, the next press picks an item. Best for grids.',
  GROUP: 'Group then item: related options are highlighted as a block first, then a press picks inside the block. Fewer presses on long lists.'
};

function screenScanSpeed() {
  const presets = SCAN_DEFAULTS.INTERVAL_PRESETS_MS;
  const tiles = Array.from({ length: 4 }, (_, i) => {
    const active = i === state.previewIndex;
    return `<div class="speed-tile ${active ? 'now' : ''}" id="preview-tile-${i}">
      <div class="speed-tile-num">${i + 1}</div>
      <div class="speed-tile-label" id="preview-tile-label-${i}">${active ? 'Now' : 'Option'}</div>
    </div>`;
  }).join('');

  const body = `<div class="page">
    ${sectionCard({
      title: 'Live preview',
      subtitle: `Highlight moves every ${formatSeconds(settings.scanIntervalMs)}`,
      iconName: 'speed',
      body: `<div class="speed-tiles">${tiles}</div>`
    })}

    ${sectionCard({
      title: 'Speed presets',
      iconName: 'speed',
      body: presets.map((preset) => {
        const selected = settings.scanIntervalMs === preset;
        return `<div style="margin-bottom:8px">${bigButton({
          label: formatSeconds(preset),
          action: 'scan-speed-preset',
          data: { ms: preset },
          style: selected ? '' : 'surface'
        })}</div>`;
      }).join('') + settingSlider({
        title: 'Custom interval', valueLabel: formatSeconds(settings.scanIntervalMs),
        setting: 'scanIntervalSec', min: 0.5, max: 10, step: 0.25,
        value: settings.scanIntervalMs / 1000
      })
    })}

    ${sectionCard({
      title: 'Scan strategy',
      iconName: 'radar',
      body: `${segmented({
        name: 'strategy',
        options: SWITCH_STRATEGIES.map((s) => ({ value: s.id, label: s.label })),
        value: settings.scanStrategy,
        action: 'scan-speed-strategy'
      })}
      <div style="height:10px"></div>
      <p class="body-text muted" style="margin:0">${esc(STRATEGY_DESCRIPTIONS[settings.scanStrategy])}</p>
      ${settings.scanStrategy === 'ROW_COLUMN' ? `<div style="height:12px"></div>${settingSlider({
        title: 'Columns', valueLabel: `${settings.rowColumnColumns}`,
        setting: 'rowColumnColumns', min: 1, max: 4, step: 1, value: settings.rowColumnColumns
      })}` : ''}
      ${settings.scanStrategy === 'GROUP' ? `<div style="height:12px"></div>${settingSlider({
        title: 'Items per group', valueLabel: `${settings.groupSize}`,
        setting: 'groupSize', min: 2, max: 8, step: 1, value: settings.groupSize
      })}` : ''}
      <div style="height:14px"></div>
      ${titleSmall('Direction')}
      <div style="height:6px"></div>
      ${segmented({
        name: 'direction',
        options: [{ value: 'FORWARD', label: 'Forward' }, { value: 'BACKWARD', label: 'Backward' }],
        value: settings.scanDirection,
        action: 'scan-speed-direction'
      })}`
    })}

    ${sectionCard({
      title: 'Mode',
      body: `${segmented({
        name: 'mode',
        options: [{ value: 'AUTO', label: 'Automatic' }, { value: 'MANUAL', label: 'Manual' }],
        value: settings.scanMode,
        action: 'scan-speed-mode'
      })}
      <div style="height:8px"></div>
      <p class="small" style="margin:0">${esc(settings.scanMode === 'AUTO'
        ? 'Automatic: the highlight moves by itself; your switch selects.'
        : 'Manual: each press moves the highlight; hold the switch to select.')}</p>`
    })}
  </div>`;
  return screenScaffold('Scanning', body);
}

/* -------------------------- switch input ------------------------- */

const INPUT_ADAPTERS = [
  {
    id: 'sim-breath', label: 'Breath switch', kindLabel: 'Breath sensor', simulated: true, supported: false,
    reason: 'No breath sensor detected. Real breath switches need compatible hardware and drivers.'
  },
  {
    id: 'sim-head', label: 'Head-tap switch', kindLabel: 'Head-tap / head movement', simulated: true, supported: false,
    reason: 'No head-tap or head-movement sensor detected. Compatible hardware and drivers are required.'
  }
];

function stopListening() {
  state.listening = false;
  if (state.listenTimer) { clearTimeout(state.listenTimer); state.listenTimer = null; }
}

function startListening() {
  stopListening();
  state.listening = true;
  state.listenTimer = setTimeout(() => {
    state.listening = false;
    state.listenTimer = null;
    render();
  }, 10000);
  render();
}

function hardwareNoteFor(source) {
  return source.requiresExternalHardware
    ? 'This input requires compatible external hardware that presents itself as a keyboard/HID device. Pair it in Android Bluetooth/USB settings, then press it here to test.'
    : 'Most switches present themselves as a keyboard. Press yours here to test it.';
}

function adapterRowHtml(adapter) {
  const connected = state.current === 'switch_config';
  const simulated = adapter.simulated;
  let statusText;
  if (simulated && connected) statusText = 'Simulated · active';
  else if (simulated) statusText = 'Simulated';
  else if (!adapter.supported) statusText = 'Not supported';
  else if (connected) statusText = 'Connected';
  else statusText = 'Not connected';
  let tone = 'neutral';
  if (simulated) tone = 'good-teal';
  else if (!adapter.supported) tone = 'bad';
  else if (connected) tone = 'good';
  const lastCommand = state.adapterLast[adapter.id];
  return `<div style="padding:8px 0">
    <div class="row nowrap" style="align-items:center;gap:12px">
      <span style="color:var(--primary);flex:none;display:inline-flex">${icon('gamepad', 24)}</span>
      <div class="col" style="flex:1;min-width:0">
        <span style="font-size:.875rem;font-weight:500">${esc(adapter.label)}</span>
        <span class="small">${esc(adapter.kindLabel)}</span>
      </div>
      ${statusChip(statusText, tone)}
    </div>
    ${adapter.reason ? `<div style="height:4px"></div><p class="small" style="margin:0">${esc(adapter.reason)}</p>` : ''}
    ${simulated ? `<div class="row" style="gap:4px;margin-top:2px">
      <button type="button" class="text-btn" style="min-height:40px;padding:8px 12px" data-action="adapter-test" data-id="${esc(adapter.id)}" data-command="Select">Test select</button>
      <button type="button" class="text-btn" style="min-height:40px;padding:8px 12px" data-action="adapter-test" data-id="${esc(adapter.id)}" data-command="Next">Test next</button>
      <button type="button" class="text-btn" style="min-height:40px;padding:8px 12px" disabled>Calibrate</button>
    </div>
    <p class="small" style="margin:0">${esc(lastCommand != null ? `Last simulated activation: ${lastCommand}` : 'No test activation yet.')}</p>` : ''}
  </div>`;
}

function screenSwitchConfig() {
  const source = sourceById(settings.switchSource);
  const listening = state.listening;
  const lastInput = runtime.lastInput;

  const focusBox = `<div class="focus-box ${listening ? 'listening' : ''}">
      ${icon('keyboard', 36)}
      <div style="height:10px"></div>
      <div class="focus-box-title">${esc(listening ? 'Press your switch now…' : 'Press to test your switch')}</div>
      <div class="focus-box-sub">${esc(listening ? 'Waiting up to 10 seconds. Back cancels.' : 'Any key can be the switch: Space, Enter, a gamepad button…')}</div>
    </div>
    <div style="height:12px"></div>
    ${bigButton({ label: listening ? 'Listening…' : 'Detect key', action: 'switch-detect' })}
    <div style="height:8px"></div>
    <div class="row" style="gap:8px;flex-wrap:nowrap">
      <div class="grow">${bigButton({ label: 'Use Space', action: 'switch-use-space', style: 'surface' })}</div>
      <div class="grow">${bigButton({ label: 'Use Enter', action: 'switch-use-enter', style: 'surface' })}</div>
    </div>
    <div style="height:10px"></div>
    <p class="small" style="margin:0">${esc(lastInput ? `Last press: ${lastInput.keyLabel} · ${lastInput.sourceLabel}` : 'No switch press seen yet.')}</p>`;

  const sourceRows = SWITCH_SOURCES.map((s) => `<button type="button" class="radio-row ${settings.switchSource === s.id ? 'selected' : ''}"
      data-action="switch-source" data-source="${esc(s.id)}" role="radio" aria-checked="${settings.switchSource === s.id ? 'true' : 'false'}">
      <span class="radio-mark" aria-hidden="true"></span>
      <span class="col" style="flex:1;min-width:0">
        <span style="font-size:.875rem;font-weight:500">${esc(s.label)}</span>
        ${s.requiresExternalHardware ? `<span class="small">Requires compatible external hardware</span>` : ''}
      </span>
    </button>`).join('');

  const body = `<div class="page">
    ${sectionCard({
      title: 'Your switch key',
      subtitle: `Currently ${settings.switchKeyLabel}`,
      iconName: 'keyboard',
      body: focusBox
    })}

    ${sectionCard({
      title: 'Input source',
      subtitle: 'Describes the hardware you use',
      iconName: 'usb',
      body: `${sourceRows}
        <div style="height:8px"></div>
        <p class="small" style="margin:0">${esc(hardwareNoteFor(source))}</p>`
    })}

    ${sectionCard({
      title: 'Activation',
      subtitle: 'How one switch drives the scan',
      iconName: 'speed',
      body: `${segmented({
        name: 'scanMode',
        options: [{ value: 'AUTO', label: 'Automatic' }, { value: 'MANUAL', label: 'Manual' }],
        value: settings.scanMode,
        action: 'switch-mode'
      })}
      <div style="height:8px"></div>
      <p class="small" style="margin:0">${esc(settings.scanMode === 'AUTO'
        ? 'Automatic: the highlight moves on its own; a press selects it.'
        : 'Manual: a short press moves the highlight; hold to select.')}</p>
      <div style="height:14px"></div>
      ${settingSlider({
        title: 'Debounce', valueLabel: `${settings.debounceMs} ms`,
        setting: 'debounceMs', min: 150, max: 1500, step: 150, value: settings.debounceMs
      })}
      <p class="small" style="margin:8px 0 0">Presses closer together than this are ignored to prevent accidental double activation.</p>`
    })}

    ${sectionCard({
      title: 'Input adapters',
      subtitle: INPUT_ADAPTERS.length ? `${INPUT_ADAPTERS.length} available` : 'None registered',
      iconName: 'gamepad',
      body: `${INPUT_ADAPTERS.map(adapterRowHtml).join('')}
        <div style="height:8px"></div>
        <p class="small" style="margin:0">Unsupported adapters stay visible so you can see what is missing. Nothing here claims to talk to hardware that is not connected.</p>`
    })}

    ${sectionCard({
      title: 'Connected input devices',
      subtitle: 'None detected',
      iconName: 'gamepad',
      body: `<p class="body-text muted" style="margin:0">Pair your Bluetooth switch first, or connect it with USB/OTG. It will appear here as a keyboard.</p>`
    })}
  </div>`;
  return screenScaffold('Switch input', body);
}

/* ----------------------- accessibility setup --------------------- */

function screenAccessibilitySetup() {
  const enabled = runtime.serviceEnabled;
  const notifications = runtime.notificationsAllowed;
  const body = `<div class="page">
    <div class="row">
      ${enabled ? statusChip('Service enabled', 'good', 'check_circle') : statusChip('Service off', 'warn', 'warning')}
      ${notifications ? statusChip('Notifications on', 'good', 'notifications') : ''}
    </div>

    ${sectionCard({
      title: 'What the service does',
      subtitle: 'Enabled by you in Android settings',
      iconName: 'accessibility',
      body: `${[
        'Reads the interactive elements of the active screen.',
        'Draws the scanning highlight as an overlay.',
        'Activates the highlighted element for you.',
        'Receives key presses from your USB/Bluetooth switch.'
      ].map(bulletRow).join('')}
      <div style="height:12px"></div>
      ${bigButton({ label: enabled ? 'Open accessibility settings' : 'Enable SwitchControl', iconName: 'accessibility', action: 'access-open-settings' })}
      <div style="height:8px"></div>
      <p class="small" style="margin:0">In the system list, choose SwitchControl scanning and turn it on. Android shows its own confirmation.</p>`
    })}

    ${sectionCard({
      title: 'Scanning notification',
      subtitle: 'Keeps scanning alive in other apps',
      iconName: 'notifications',
      body: `<p class="body-text muted" style="margin:0">The ongoing notification offers Pause, Select and Stop, reachable with your switch or touch.</p>
        ${!notifications ? `<div style="height:12px"></div>${bigButton({ label: 'Allow notifications', iconName: 'notifications', action: 'access-allow-notifications' })}` : ''}`
    })}

    ${sectionCard({
      title: 'Honest limits',
      iconName: 'info',
      body: [
        'Without the service, SwitchControl cannot scan other apps - only its own screens.',
        'Screens that block accessibility services (lock screen, secure fields, some system dialogs) cannot be controlled.',
        'Android does not let any app control other apps arbitrarily; everything here uses the APIs you enable.'
      ].map(bulletRow).join('')
    })}

    ${sectionCard({
      title: 'Privacy',
      iconName: 'lock',
      body: `<p class="body-text muted" style="margin:0">Screen content is processed in memory and is never stored or uploaded. Settings stay on this device.</p>`
    })}

    ${resultCard()}
  </div>`;
  return screenScaffold('Accessibility setup', body);
}

/* ---------------------- appearance & accessibility --------------- */

function screenAppearance() {
  const source = sourceById(settings.switchSource);
  const summary = [
    ['Theme', themeLabel(settings.themeMode)],
    ['Text size', `${Math.round(settings.fontScale * 100)}%`],
    ['Button size', `${Math.round(settings.buttonScale * 100)}%`],
    ['Contrast', settings.highContrast ? 'High' : 'Standard'],
    ['Motion', settings.reducedMotion ? 'Reduced' : 'Full'],
    ['Scan speed', formatSeconds(settings.scanIntervalMs)],
    ['Switch', `${settings.switchKeyLabel} · ${source.label}`],
    ['Feedback', feedbackSummary()]
  ];

  const swatches = HIGHLIGHT_COLORS.map((c) => {
    const selected = (settings.highlightColorArgb >>> 0) === (c.argb >>> 0);
    return `<button type="button" class="swatch ${selected ? 'selected' : ''}" style="background:${c.hex}"
      data-action="appearance-color" data-argb="${c.argb}" aria-label="${esc(c.name)} highlight colour"
      aria-pressed="${selected ? 'true' : 'false'}" title="${esc(c.name)}"></button>`;
  }).join('');

  const body = `<div class="page">
    ${sectionCard({
      title: 'Theme',
      iconName: 'palette',
      body: segmented({
        name: 'theme',
        options: [{ value: 'SYSTEM', label: 'System' }, { value: 'LIGHT', label: 'Light' }, { value: 'DARK', label: 'Dark' }],
        value: settings.themeMode,
        action: 'appearance-theme'
      })
    })}

    ${sectionCard({
      title: 'Current preferences',
      iconName: 'tune',
      body: summary.map(([k, v]) => summaryRow(k, v)).join('')
    })}

    ${sectionCard({
      title: 'Text & controls',
      iconName: 'format_size',
      body: `${settingSlider({
        title: 'Text scale', valueLabel: `${Math.round(settings.fontScale * 100)}%`,
        setting: 'fontScale', min: 0.85, max: 1.6, step: 0.05, value: settings.fontScale
      })}
      <div style="height:12px"></div>
      ${settingSlider({
        title: 'Button size', valueLabel: `${Math.round(settings.buttonScale * 100)}%`,
        setting: 'buttonScale', min: 0.85, max: 1.4, step: 0.05, value: settings.buttonScale
      })}
      <div style="height:8px"></div>
      <p class="small" style="margin:0">Text and controls scale independently. Large targets never shrink below the 48dp accessibility minimum.</p>`
    })}

    ${sectionCard({
      title: 'Contrast',
      iconName: 'contrast',
      body: settingToggleRow({
        title: 'High contrast',
        description: 'Pure black/white surfaces and a strong yellow focus colour',
        checked: settings.highContrast,
        action: 'appearance-toggle', data: { key: 'highContrast' }
      })
    })}

    ${sectionCard({
      title: 'Motion',
      iconName: 'animation',
      body: settingToggleRow({
        title: 'Reduce motion',
        description: 'Removes fades and transitions; content appears instantly',
        checked: settings.reducedMotion,
        action: 'appearance-toggle', data: { key: 'reducedMotion' }
      })
    })}

    ${sectionCard({
      title: 'Scan highlight',
      iconName: 'palette',
      body: `${titleSmall('Colour')}
      <div style="height:10px"></div>
      <div class="swatches">${swatches}</div>
      <div style="height:16px"></div>
      ${settingSlider({
        title: 'Thickness', valueLabel: `${settings.highlightThicknessDp} dp`,
        setting: 'highlightThicknessDp', min: 1, max: 8, step: 1, value: settings.highlightThicknessDp
      })}
      <p class="small" style="margin:8px 0 0">Opening the accessibility service settings enables the overlay used when scanning other apps.</p>`
    })}

    ${sectionCard({
      title: 'Feedback',
      iconName: 'volume_up',
      body: `${settingToggleRow({
        title: 'Sound feedback', iconName: 'volume_up',
        description: 'A short tone when the highlight moves or is selected',
        checked: settings.soundFeedback, action: 'appearance-toggle', data: { key: 'soundFeedback' }
      })}
      ${settingToggleRow({
        title: 'Vibration feedback', iconName: 'vibration',
        description: 'A short haptic pulse',
        checked: settings.vibrationFeedback, action: 'appearance-toggle', data: { key: 'vibrationFeedback' }
      })}
      ${settingToggleRow({
        title: 'Audio guidance', iconName: 'voice',
        description: 'Speaks the label of the highlighted option',
        checked: settings.audioGuidance, action: 'appearance-toggle', data: { key: 'audioGuidance' }
      })}`
    })}

    ${sectionCard({
      title: 'Voice assistance',
      iconName: 'voice',
      body: `${settingSlider({
        title: 'Speaking speed', valueLabel: `${settings.speechRate.toFixed(1)}×`,
        setting: 'speechRate', min: 0.5, max: 2, step: 0.25, value: settings.speechRate
      })}
      <div style="height:10px"></div>
      ${settingSlider({
        title: 'Speech volume', valueLabel: `${Math.round(settings.speechVolume * 100)}%`,
        setting: 'speechVolume', min: 0, max: 1, step: 0.1, value: settings.speechVolume
      })}
      <div style="height:12px"></div>
      ${bigButton({ label: 'Preview voice', iconName: 'voice', action: 'appearance-preview-voice' })}
      <div style="height:8px"></div>
      ${settingNavRow({
        title: 'System voice',
        description: 'Pick the installed voice in Android settings',
        iconName: 'voice',
        action: 'appearance-system-voice'
      })}
      <p class="small" style="margin:8px 0 0">Voice output is optional. Turn spoken feedback off under Feedback; basic operation never depends on it. If no text-to-speech engine is installed, these controls stay silent.</p>`
    })}

    ${resultCard()}

    ${sectionCard({
      title: 'Preview',
      subtitle: 'How a highlighted card looks',
      body: `<div class="preview-card">
        <span class="preview-badge">1</span>
        <div class="col" style="gap:2px;min-width:0">
          <span style="font-size:1rem;font-weight:500">Highlighted option</span>
          <span class="small">Thick border plus fill, never colour alone</span>
        </div>
      </div>`
    })}
  </div>`;
  return screenScaffold('Appearance & accessibility', body);
}

/* ------------------------------ help ----------------------------- */

function infoCard(title, text, iconName = null, extraHtml = '') {
  return sectionCard({
    title,
    iconName,
    body: `<p class="body-text" style="margin:0">${esc(text)}</p>${extraHtml}`
  });
}

function screenHelp() {
  const steps = [
    ['Pair your switch', 'Bluetooth or USB/OTG. Most switches act like a keyboard.'],
    ['Detect the key', 'Settings → Switch input → Detect key, then press your switch.'],
    ['Enable accessibility', 'Settings → Accessibility service. Android asks for your consent.'],
    ['Start scanning', 'Open Scan controls and press your switch.']
  ];
  const stepRows = steps.map(([t, d], i) => `<div class="row nowrap" style="align-items:flex-start;gap:12px;padding:6px 0">
      <span style="color:var(--primary);flex:none;display:inline-flex;margin-top:1px">${icon('check_circle', 22)}</span>
      <div class="col" style="gap:2px;flex:1;min-width:0">
        <span style="font-size:.875rem;font-weight:500">${i + 1}. ${esc(t)}</span>
        <span class="small">${esc(d)}</span>
      </div>
    </div>`).join('');

  const body = `<div class="page">
    ${sectionCard({
      title: 'Getting started', subtitle: 'Four steps', iconName: 'help_outline', body: stepRows
    })}
    ${infoCard('Inside the app', 'Every app screen shows a scanning bar when in-app scanning is on. The highlight moves automatically; press your switch to open the highlighted card. In row-column mode, the first press locks a row and the second picks an item.')}
    ${infoCard('In other apps', 'With the accessibility service enabled, SwitchControl highlights real buttons and fields in any app that exposes them. Back, Home, Recents and Notifications are always included.')}
    ${infoCard('Switch hardware', 'Supported today: any switch, keyboard, gamepad or breath/head-tap device that Android sees as a keyboard/HID device. Pair it in Android settings first.', null, `<div style="height:8px"></div><p class="small" style="margin:0">The phone cannot sense breath or head taps by itself, and SwitchControl does not claim to. A vendor SDK can be added through the AssistiveInputSource interface.</p>`)}
    ${infoCard('What it cannot do', 'SwitchControl does not control the lock screen, secure password fields, some system dialogs, or apps that block accessibility. It cannot place calls or send messages without the matching Android permission, and it never bypasses a system confirmation.')}
    ${sectionCard({
      title: 'Tips for reliability',
      body: `<p class="body-text" style="margin:0;white-space:pre-line">${esc('• Increase debounce if a switch bounces.\n• Slow the scan down if it moves too fast.\n• Turn on sound or vibration feedback as a second cue.\n• Keep the phone charged: scanning uses the CPU continuously.')}</p>`
    })}
  </div>`;
  return screenScaffold('Help & tutorial', body);
}

/* ------------------------------ about ---------------------------- */

function screenAbout() {
  const body = `<div class="page">
    <div style="display:flex;flex-direction:column;align-items:center;text-align:center;gap:14px;padding-top:8px">
      ${logo(88)}
      <div style="font-size:1.5rem;line-height:1.3">SwitchControl</div>
      <div class="body-large muted" style="margin-top:-10px">One Switch. More Independence.</div>
      <div class="small">Version 2.0.0 (2)</div>
    </div>
    <div style="height:8px"></div>
    ${sectionCard({
      title: 'Privacy', iconName: 'lock',
      body: `<p class="body-text" style="margin:0">Settings, favourites, emergency contact and the optional Home Assistant token are stored only in this app's private storage. Screen content is processed in memory. There is no analytics and no account.</p>
        <div style="height:8px"></div>
        <p class="small" style="margin:0">The only network requests are the ones you configure for Home Assistant. Calls and SMS are handed to Android's own telephony APIs.</p>`
    })}
    ${infoCard('Designed for independence', 'SwitchControl is a single-switch accessibility app: large targets, strong focus cues, no time limits, no gestures required, and confirmations before consequential actions.', 'volunteer_activism')}
    ${infoCard('Built with', 'Kotlin, Jetpack Compose and Material 3, Android accessibility APIs, DataStore and the Home Assistant REST API. No third-party SDKs.', 'phone_android')}
    ${sectionCard({
      title: 'Not a medical device',
      body: `<p class="small" style="margin:0">SwitchControl is an assistive tool, not a medical device, and it cannot contact emergency services by itself. For public emergencies, use your phone's emergency dialer.</p>`
    })}
  </div>`;
  return screenScaffold('About', body);
}

/* ---------------------------- actions ---------------------------- */

registerActions({
  /* dashboard */
  'go-help': () => go('help'),
  'go-settings': () => go('settings'),
  'open-scan-control': () => go('scan_control'),
  'open-accessibility-setup': () => go('accessibility_setup'),
  'open-scan-speed': () => go('scan_speed'),
  'stop-global-scan': () => globalStop(),
  'dashboard-hero-action': () => {
    if (runtime.serviceEnabled) globalToggle();
    else go('scan_control');
  },
  'dashboard-feature': (data) => {
    const i = Number(data.index);
    if (i === 0) {
      setScanInterval(Math.max(SCAN_DEFAULTS.MIN_INTERVAL_MS, Math.trunc(settings.scanIntervalMs / 1.5)));
    } else if (i === 1) {
      setScanInterval(Math.min(SCAN_DEFAULTS.MAX_INTERVAL_MS, Math.trunc(settings.scanIntervalMs * 1.5)));
    } else {
      const feature = DASHBOARD_FEATURES[i];
      if (feature && feature.route) go(feature.route);
    }
  },

  /* onboarding */
  'onboarding-skip': () => finishOnboarding(),
  'onboarding-action': (data) => {
    const i = state.onboardingIndex;
    const index = Number(data.index);
    if (i === 0) {
      if (index === 0) { state.onboardingIndex = 1; render(); }
      else finishOnboarding();
    } else if (i === 1 || i === 2) {
      state.onboardingIndex = index === 0 ? i + 1 : i - 1;
      render();
    } else if (i === 3) {
      if (index === 0) {
        const useSpace = settings.switchKeyCode !== 62;
        updateSettings((s) => Object.assign(s, {
          switchKeyCode: useSpace ? 62 : 66,
          switchKeyLabel: useSpace ? 'Space' : 'Enter'
        }));
      } else if (index === 1) {
        const presets = SCAN_DEFAULTS.INTERVAL_PRESETS_MS;
        const current = Math.max(0, presets.indexOf(settings.scanIntervalMs));
        setScanInterval(presets[(current + 1) % presets.length]);
      } else if (index === 2) {
        state.onboardingIndex = 4; render();
      } else {
        state.onboardingIndex = 2; render();
      }
    } else {
      if (index === 0) finishOnboarding();
      else if (index === 1) go('appearance');
      else { state.onboardingIndex = 3; render(); }
    }
  },

  /* settings hub */
  'settings-card': (data) => {
    const i = Number(data.index);
    const s = settings;
    switch (i) {
      case 0: go('switch_config'); break;
      case 1: go('accessibility_setup'); break;
      case 2: go('scan_speed'); break;
      case 3: {
        const order = ['SEQUENTIAL', 'ROW_COLUMN', 'GROUP'];
        const next = order[(Math.max(0, order.indexOf(s.scanStrategy)) + 1) % order.length];
        updateSettings((cur) => Object.assign(cur, { scanStrategy: next }));
        break;
      }
      case 4: updateSettings((cur) => Object.assign(cur, { appScanningEnabled: !cur.appScanningEnabled })); break;
      case 5: updateSettings((cur) => Object.assign(cur, { soundFeedback: !cur.soundFeedback })); break;
      case 6: updateSettings((cur) => Object.assign(cur, { vibrationFeedback: !cur.vibrationFeedback })); break;
      case 7: updateSettings((cur) => Object.assign(cur, { audioGuidance: !cur.audioGuidance })); break;
      case 8: go('profile'); break;
      case 9: go('appearance'); break;
      case 10: go('smarthome'); break;
      case 11: go('emergency'); break;
      case 12: go('help'); break;
      case 13: go('about'); break;
      case 14: openResetSettingsDialog(); break;
      default: break;
    }
  },

  /* scan controls (global scanner) */
  'global-start': () => {
    if (runtime.serviceEnabled) globalStart();
    else go('accessibility_setup');
  },
  'global-pause': () => globalPause(),
  'global-resume': () => globalResume(),
  'global-stop': () => globalStop(),
  'global-next': () => globalNext(),
  'global-select': () => globalSelect(),

  /* scan speed */
  'scan-speed-preset': (data) => setScanInterval(Number(data.ms)),
  'scan-speed-strategy': (data) => updateSettings((s) => Object.assign(s, { scanStrategy: data.value })),
  'scan-speed-direction': (data) => updateSettings((s) => Object.assign(s, { scanDirection: data.value })),
  'scan-speed-mode': (data) => updateSettings((s) => Object.assign(s, { scanMode: data.value })),

  /* switch input */
  'switch-detect': () => {
    if (state.listening) { stopListening(); render(); }
    else startListening();
  },
  'switch-use-space': () => updateSettings((s) => Object.assign(s, { switchKeyCode: 62, switchKeyLabel: 'Space' })),
  'switch-use-enter': () => updateSettings((s) => Object.assign(s, { switchKeyCode: 66, switchKeyLabel: 'Enter' })),
  'switch-source': (data) => updateSettings((s) => Object.assign(s, { switchSource: data.source })),
  'switch-mode': (data) => updateSettings((s) => Object.assign(s, { scanMode: data.value })),
  'adapter-test': (data) => {
    state.adapterLast[data.id] = data.command === 'Next' ? 'Next' : 'Select';
    render();
  },

  /* accessibility setup */
  'access-open-settings': () => {
    if (!runtime.serviceEnabled) {
      runtime.serviceEnabled = true;
      restartGlobalTimer();
      setResult('Simulated: accessibility service enabled for this browser model. Android asks for your explicit consent on a real device.');
    } else {
      setResult('Android accessibility settings would open here. The simulated service is already enabled.');
    }
  },
  'access-allow-notifications': () => {
    runtime.notificationsAllowed = true;
    setResult('Notifications allowed for this browser model.');
  },

  /* appearance */
  'appearance-theme': (data) => updateSettings((s) => Object.assign(s, { themeMode: data.value })),
  'appearance-toggle': (data) => {
    const key = data.key;
    if (!['highContrast', 'reducedMotion', 'soundFeedback', 'vibrationFeedback', 'audioGuidance'].includes(key)) return;
    updateSettings((s) => Object.assign(s, { [key]: !s[key] }));
  },
  'appearance-color': (data) => updateSettings((s) => Object.assign(s, { highlightColorArgb: Number(data.argb) >>> 0 })),
  'appearance-preview-voice': () => speak('This is how SwitchControl will speak.', settings.speechRate, settings.speechVolume),
  'appearance-system-voice': () => setResult("System voice settings live in Android. This browser model cannot open them; it speaks with the browser's built-in speech synthesis when available.")
});
