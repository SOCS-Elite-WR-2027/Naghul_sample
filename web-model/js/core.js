'use strict';

/* ============================================================
   SwitchControl – browser working model
   Core: data, settings, simulated runtime, scanning, routing.
   Mirrors the Android app (Kotlin + Compose + Material 3).
   No network, no telephony, no real hardware, no real devices.
   ============================================================ */

/* ----------------------------- icons ----------------------------- */

const ICON_PATHS = {
  touch: '<path d="M9 11V6a2 2 0 1 1 4 0v5"/><path d="M13 9a2 2 0 1 1 4 0v4"/><path d="M17 11a2 2 0 1 1 4 0v4a7 7 0 0 1-7 7h-2a7 7 0 0 1-6.2-3.8L4 15.5a2 2 0 0 1 3.5-1.9L9 16"/>',
  radar: '<circle cx="12" cy="12" r="9"/><circle cx="12" cy="12" r="5"/><circle cx="12" cy="12" r="1.2" fill="currentColor"/><path d="M12 12l6-6"/>',
  check_circle: '<circle cx="12" cy="12" r="9"/><path d="M8 12.5l2.5 2.5L16 9"/>',
  radio_unchecked: '<circle cx="12" cy="12" r="9"/>',
  keyboard: '<rect x="2" y="6" width="20" height="12" rx="2"/><path d="M6 10h.01M10 10h.01M14 10h.01M18 10h.01M8 14h8"/>',
  speed: '<path d="M4 17a8 8 0 1 1 16 0"/><path d="M12 13l4-5"/><circle cx="12" cy="13" r="1.4"/>',
  call: '<path d="M5 3h4l2 5-2.5 1.5a12 12 0 0 0 6 6L16 13l5 2v4a1 1 0 0 1-1 1A16 16 0 0 1 4 4a1 1 0 0 1 1-1z"/>',
  chat: '<path d="M4 5h16v11H9l-5 4V5z"/>',
  play_circle: '<circle cx="12" cy="12" r="9"/><path d="M10 8.5l6 3.5-6 3.5z"/>',
  home: '<path d="M3 11l9-8 9 8"/><path d="M5 10v10h14V10"/>',
  emergency: '<path d="M12 2v20M2 12h20M5 5l14 14M19 5L5 19"/>',
  settings: '<circle cx="12" cy="12" r="3"/><path d="M12 2v3M12 19v3M2 12h3M19 12h3M4.9 4.9l2.1 2.1M17 17l2.1 2.1M19.1 4.9L17 7M7 17l-2.1 2.1"/>',
  help: '<circle cx="12" cy="12" r="9"/><path d="M9.5 9a2.5 2.5 0 1 1 3.8 2.1c-.8.5-1.3 1-1.3 2"/><circle cx="12" cy="17" r=".7" fill="currentColor"/>',
  pause: '<rect x="6" y="5" width="4" height="14" rx="1"/><rect x="14" y="5" width="4" height="14" rx="1"/>',
  play: '<path d="M7 4.5l13 7.5-13 7.5z"/>',
  stop: '<rect x="6" y="6" width="12" height="12" rx="1.5"/>',
  refresh: '<path d="M20 11a8 8 0 0 0-14.6-4.2L4 8"/><path d="M4 4v4h4"/><path d="M4 13a8 8 0 0 0 14.6 4.2L20 16"/><path d="M20 20v-4h-4"/>',
  voice: '<circle cx="9" cy="7" r="3"/><path d="M3 21a6 6 0 0 1 12 0"/><path d="M16 8a4 4 0 0 1 0 8M19 5a8 8 0 0 1 0 14"/>',
  lock: '<rect x="5" y="11" width="14" height="10" rx="2"/><path d="M8 11V7a4 4 0 0 1 8 0v4"/>',
  lock_open: '<rect x="5" y="11" width="14" height="10" rx="2"/><path d="M8 11V7a4 4 0 0 1 7.5-2"/>',
  volume_up: '<path d="M4 9v6h4l5 4V5L8 9H4z"/><path d="M16 8a5 5 0 0 1 0 8M19 5a9 9 0 0 1 0 14"/>',
  volume_down: '<path d="M4 9v6h4l5 4V5L8 9H4z"/><path d="M16 9a4 4 0 0 1 0 6"/>',
  volume_off: '<path d="M4 9v6h4l5 4V5L8 9H4z"/><path d="M17 9l5 6M22 9l-5 6"/>',
  vibration: '<rect x="8" y="4" width="8" height="16" rx="2"/><path d="M4 8v8M2 10v4M20 8v8M22 10v4"/>',
  palette: '<path d="M12 3a9 9 0 1 0 0 18c1.5 0 2-1 2-2s-.7-2-.7-3c0-1 .8-2 2.2-2H18a3 3 0 0 0 3-3c0-4.5-4-8-9-8z"/><circle cx="7.5" cy="11" r="1" fill="currentColor"/><circle cx="10" cy="7.5" r="1" fill="currentColor"/><circle cx="14.5" cy="7.5" r="1" fill="currentColor"/>',
  person: '<circle cx="12" cy="8" r="4"/><path d="M4 21a8 8 0 0 1 16 0"/>',
  info: '<circle cx="12" cy="12" r="9"/><path d="M12 11v6"/><circle cx="12" cy="7.5" r=".7" fill="currentColor"/>',
  restart: '<path d="M4 5v6h6"/><path d="M4.5 11A8 8 0 1 1 7 18.5"/>',
  accessibility: '<circle cx="12" cy="4.5" r="2"/><path d="M4 8.5l8 1.5 8-1.5"/><path d="M12 10v5l-3 6M12 15l3 6"/>',
  gamepad: '<path d="M7 8h10a5 5 0 0 1 5 5v1a3 3 0 0 1-5.5 1.7L15 14H9l-1.5 1.7A3 3 0 0 1 2 14v-1a5 5 0 0 1 5-5z"/><path d="M7.5 11v2M6.5 12h2M16 11h.01M18 13h.01"/>',
  usb: '<path d="M12 21V7"/><path d="M12 3l3 4h-6z"/><circle cx="12" cy="17" r="1.5"/><path d="M12 13l-4-3M12 11l4-3"/>',
  cloud_off: '<path d="M3 3l18 18"/><path d="M8 8a6 6 0 0 0-3 11h11M10 5a6 6 0 0 1 10 5 4 4 0 0 1 1 6"/>',
  cloud: '<path d="M7 18a5 5 0 0 1 .8-9.9A6 6 0 0 1 19 10a4 4 0 0 1 0 8H7z"/>',
  notifications: '<path d="M6 17V11a6 6 0 0 1 12 0v6l2 2H4z"/><path d="M10 21h4"/>',
  contrast: '<circle cx="12" cy="12" r="9"/><path d="M12 3a9 9 0 0 1 0 18z" fill="currentColor"/>',
  animation: '<circle cx="12" cy="12" r="3"/><path d="M12 2v4M12 18v4M2 12h4M18 12h4"/><circle cx="12" cy="12" r="9"/>',
  format_size: '<path d="M3 18L7.5 6 12 18M4.5 14h6"/><path d="M14 18l3.5-8 3.5 8M15.2 15.5h4.6" />',
  music_note: '<path d="M9 18V5l11-2v13"/><circle cx="6.5" cy="18" r="2.5"/><circle cx="17.5" cy="16" r="2.5"/>',
  queue_music: '<path d="M3 6h12M3 10h12M3 14h8"/><path d="M15 18V8l6-1v10"/><circle cx="13" cy="18" r="2"/><circle cx="19" cy="17" r="2"/>',
  skip_next: '<path d="M5 5l9 7-9 7z"/><path d="M19 5v14"/>',
  skip_previous: '<path d="M19 5l-9 7 9 7z"/><path d="M5 5v14"/>',
  lightbulb: '<path d="M9 18h6M10 21h4"/><path d="M12 3a6 6 0 0 0-4 10.5c.8.7 1 1.5 1 2.5h6c0-1 .2-1.8 1-2.5A6 6 0 0 0 12 3z"/>',
  air: '<path d="M3 8h11a3 3 0 1 0-3-3M3 12h16a3 3 0 1 1-3 3M3 16h7a2.5 2.5 0 1 1-2.5 2.5"/>',
  ac_unit: '<path d="M12 2v20M2 12h20M4.9 4.9l14.2 14.2M19.1 4.9L4.9 19.1"/>',
  power: '<path d="M12 3v9"/><path d="M6.5 6.5a8 8 0 1 0 11 0"/>',
  send: '<path d="M3 11l18-8-8 18-2-7z"/><path d="M11 14l10-11"/>',
  edit: '<path d="M4 20h4L20 8l-4-4L4 16v4z"/><path d="M14 6l4 4"/>',
  warning: '<path d="M12 3l10 18H2z"/><path d="M12 9v5"/><circle cx="12" cy="17.5" r=".7" fill="currentColor"/>',
  badge: '<rect x="4" y="5" width="16" height="15" rx="2"/><circle cx="12" cy="10" r="2.5"/><path d="M8 17a4 4 0 0 1 8 0"/>',
  storage: '<path d="M4 6c0-1.7 3.6-3 8-3s8 1.3 8 3-3.6 3-8 3-8-1.3-8-3z"/><path d="M4 6v6c0 1.7 3.6 3 8 3s8-1.3 8-3V6"/><path d="M4 12v6c0 1.7 3.6 3 8 3s8-1.3 8-3v-6"/>',
  arrow_back: '<path d="M20 12H4M10 6l-6 6 6 6"/>',
  tune: '<path d="M4 6h10M18 6h2M4 12h2M10 12h10M4 18h8M16 18h4"/><circle cx="16" cy="6" r="2"/><circle cx="8" cy="12" r="2"/><circle cx="14" cy="18" r="2"/>',
  dialpad: '<circle cx="6" cy="6" r="1.4" fill="currentColor"/><circle cx="12" cy="6" r="1.4" fill="currentColor"/><circle cx="18" cy="6" r="1.4" fill="currentColor"/><circle cx="6" cy="12" r="1.4" fill="currentColor"/><circle cx="12" cy="12" r="1.4" fill="currentColor"/><circle cx="18" cy="12" r="1.4" fill="currentColor"/><circle cx="12" cy="18" r="1.4" fill="currentColor"/>',
  contact_phone: '<rect x="4" y="3" width="16" height="18" rx="2"/><circle cx="12" cy="10" r="2.5"/><path d="M8 17a4 4 0 0 1 8 0"/>',
  backspace: '<path d="M9 5h11v14H9l-6-7z"/><path d="M12 9l5 6M17 9l-5 6"/>',
  chevron_right: '<path d="M9 5l7 7-7 7"/>',
  dashboard: '<rect x="3" y="3" width="8" height="8" rx="1.5"/><rect x="13" y="3" width="8" height="5" rx="1.5"/><rect x="13" y="10" width="8" height="11" rx="1.5"/><rect x="3" y="13" width="8" height="8" rx="1.5"/>',
  translate: '<path d="M4 5h9M8.5 3v2M6 5c0 4 3 8 7 9M11 5c0 3-2 6-5 8"/><path d="M13 21l4-10 4 10M14.5 17h5"/>',
  visibility: '<path d="M2 12s4-7 10-7 10 7 10 7-4 7-10 7S2 12 2 12z"/><circle cx="12" cy="12" r="3"/>',
  visibility_off: '<path d="M3 3l18 18"/><path d="M10.6 5.2A10.6 10.6 0 0 1 12 5c6 0 10 7 10 7a17 17 0 0 1-3.2 4.1M6.4 6.7A17.4 17.4 0 0 0 2 12s4 7 10 7c2.2 0 4.2-.9 5.8-2.1"/><path d="M9.9 9.9a3 3 0 0 0 4.2 4.2"/>',
  delete: '<path d="M6 7h12M9 7V4h6v3M8 7l1 13h6l1-13"/>',
  check: '<path d="M5 12l5 5L20 7"/>',
  cloud_upload: '<path d="M7 18a5 5 0 0 1 .8-9.9A6 6 0 0 1 19 10a4 4 0 0 1 0 8h-2"/><path d="M12 20V11M8.5 14L12 10.5l3.5 3.5"/>',
  flash: '<path d="M13 2L4 14h7l-1 8 9-12h-7z"/>',
  arrow_down: '<path d="M12 4v16M6 14l6 6 6-6"/>',
  cloud_queue: '<path d="M7 18a5 5 0 0 1 .8-9.9A6 6 0 0 1 19 10a4 4 0 0 1 0 8H7z"/>',
  help_outline: '<circle cx="12" cy="12" r="9"/><path d="M9.5 9a2.5 2.5 0 1 1 3.8 2.1c-.8.5-1.3 1-1.3 2"/><circle cx="12" cy="17" r=".7" fill="currentColor"/>',
  volunteer_activism: '<path d="M12 21s-7-4.4-7-9.5A4 4 0 0 1 12 8a4 4 0 0 1 7 3.5C19 16.6 12 21 12 21z"/><path d="M8 11h3l1-1 1 1h3"/>',
  phone_android: '<rect x="6" y="2" width="12" height="20" rx="2.5"/><path d="M10 5h4M11 18.5h2"/>',
  ac_unit: '<path d="M12 2v20M2 12h20M4.9 4.9l14.2 14.2M19.1 4.9L4.9 19.1"/><path d="M9 4l3 2 3-2M9 20l3-2 3 2M4 9l2 3-2 3M20 9l-2 3 2 3"/>'
};

function icon(name, size = 24, extraClass = '') {
  const path = ICON_PATHS[name] || ICON_PATHS.info;
  return `<svg class="ic ${extraClass}" width="${size}" height="${size}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">${path}</svg>`;
}

/* ----------------------------- data ------------------------------ */

const SETTINGS_KEY = 'switchcontrol.webmodel.settings.v1';

const SCAN_DEFAULTS = {
  MIN_INTERVAL_MS: 500,
  MAX_INTERVAL_MS: 10000,
  INTERVAL_STEP_MS: 250,
  DEFAULT_INTERVAL_MS: 2000,
  LONG_PRESS_MS: 700,
  DEFAULT_DEBOUNCE_MS: 500,
  MIN_DEBOUNCE_MS: 150,
  MAX_DEBOUNCE_MS: 1500,
  INTERVAL_PRESETS_MS: [1000, 2000, 3000, 5000],
  MIN_FONT_SCALE: 0.85,
  MAX_FONT_SCALE: 1.6,
  MIN_BUTTON_SCALE: 0.85,
  MAX_BUTTON_SCALE: 1.4,
  MIN_GROUP_SIZE: 2,
  MAX_GROUP_SIZE: 8,
  MIN_SPEECH_RATE: 0.5,
  MAX_SPEECH_RATE: 2,
  MIN_SPEECH_VOLUME: 0,
  MAX_SPEECH_VOLUME: 1
};

const SWITCH_SOURCES = [
  { id: 'KEYBOARD', label: 'Keyboard / built-in', requiresExternalHardware: false },
  { id: 'BLUETOOTH', label: 'Bluetooth switch', requiresExternalHardware: false },
  { id: 'USB', label: 'USB switch', requiresExternalHardware: false },
  { id: 'BREATH', label: 'Breath switch (HID)', requiresExternalHardware: true },
  { id: 'HEAD_TAP', label: 'Head-tap switch (HID)', requiresExternalHardware: true },
  { id: 'ON_SCREEN', label: 'On-screen controls', requiresExternalHardware: false }
];

const SWITCH_KEYS = [
  { code: 62, label: 'Space' },
  { code: 66, label: 'Enter' },
  { code: 23, label: 'D-pad center' },
  { code: 96, label: 'Gamepad A' },
  { code: 97, label: 'Button 1' },
  { code: 131, label: 'F1' },
  { code: 114, label: 'Volume down' }
];

const SWITCH_STRATEGIES = [
  { id: 'SEQUENTIAL', label: 'One by one' },
  { id: 'ROW_COLUMN', label: 'Row then item' },
  { id: 'GROUP', label: 'Group then item' }
];

const HIGHLIGHT_COLORS = [
  { name: 'Blue', argb: 0xFF2563EB, hex: '#2563EB' },
  { name: 'Teal', argb: 0xFF14B8A6, hex: '#14B8A6' },
  { name: 'Amber', argb: 0xFFF59E0B, hex: '#F59E0B' },
  { name: 'Red', argb: 0xFFDC2626, hex: '#DC2626' },
  { name: 'Purple', argb: 0xFF7C3AED, hex: '#7C3AED' },
  { name: 'Black', argb: 0xFF111827, hex: '#111827' }
];

const EMERGENCY_MESSAGES = [
  'I need help. This is an emergency. Please call me.',
  'I have fallen and cannot get up. Please come.',
  'I am not feeling well. Please check on me.'
];

const RAIL = [
  { id: 'dashboard', label: 'Home', icon: 'dashboard' },
  { id: 'calls', label: 'Calls', icon: 'call' },
  { id: 'messages', label: 'Messages', icon: 'chat' },
  { id: 'media', label: 'Media', icon: 'play_circle' },
  { id: 'smarthome', label: 'Smart home', icon: 'home' },
  { id: 'settings', label: 'Settings', icon: 'settings' }
];

const TOP_LEVEL = ['dashboard', 'calls', 'messages', 'media', 'smarthome', 'settings'];

const SCREENS_WITHOUT_INPAGE_SCANNER = [
  'scan_control', 'scan_speed', 'appearance', 'accessibility_setup', 'help', 'about', 'switch_config'
];

const GLOBAL_TARGETS = [
  'Phone', 'Messages', 'Camera', 'Chrome', 'Settings',
  'Back', 'Home', 'Recents', 'Notifications'
];

/* --------------------------- settings ---------------------------- */

function defaultSettings() {
  return {
    displayName: '',
    pinSalt: '',
    pinHash: '',
    scanIntervalMs: SCAN_DEFAULTS.DEFAULT_INTERVAL_MS,
    scanMode: 'AUTO',
    scanStrategy: 'SEQUENTIAL',
    scanDirection: 'FORWARD',
    rowColumnColumns: 2,
    groupSize: 4,
    appScanningEnabled: true,
    highlightColorArgb: 0xFF2563EB,
    highlightThicknessDp: 3,
    soundFeedback: true,
    vibrationFeedback: true,
    audioGuidance: false,
    speechRate: 1,
    speechVolume: 1,
    themeMode: 'SYSTEM',
    fontScale: 1,
    buttonScale: 1,
    highContrast: false,
    reducedMotion: false,
    switchKeyCode: 62,
    switchKeyLabel: 'Space',
    switchSource: 'KEYBOARD',
    debounceMs: SCAN_DEFAULTS.DEFAULT_DEBOUNCE_MS,
    onboardingCompleted: false,
    emergencyContactName: '',
    emergencyContactNumber: '',
    favoriteNumbers: [],
    customPhrases: [],
    favoritePhrases: [],
    smartHomeUrl: '',
    smartHomeToken: '',
    smartHomeDemoMode: true
  };
}

function migrateSettings(raw) {
  const out = Object.assign(defaultSettings(), raw || {});
  if (raw) {
    if (raw.theme && !raw.themeMode) {
      out.themeMode = String(raw.theme).toUpperCase();
    }
    if (typeof raw.autoMode === 'boolean' && !raw.scanMode) {
      out.scanMode = raw.autoMode ? 'AUTO' : 'MANUAL';
    }
    if (raw.switchKey && !raw.switchKeyCode) {
      const label = raw.switchKey === 'Enter' ? 'Enter' : 'Space';
      const key = SWITCH_KEYS.find((k) => k.label === label);
      out.switchKeyLabel = key.label;
      out.switchKeyCode = key.code;
    }
    if (raw.direction && !raw.scanDirection) {
      out.scanDirection = String(raw.direction).toUpperCase();
    }
    if (typeof raw.sound === 'boolean' && typeof raw.soundFeedback !== 'boolean') {
      out.soundFeedback = raw.sound;
    }
  }
  delete out.theme;
  delete out.autoMode;
  delete out.switchKey;
  delete out.direction;
  delete out.sound;
  if (!Array.isArray(out.favoriteNumbers)) out.favoriteNumbers = [];
  if (!Array.isArray(out.customPhrases)) out.customPhrases = [];
  if (!Array.isArray(out.favoritePhrases)) out.favoritePhrases = [];
  if (!['AUTO', 'MANUAL'].includes(out.scanMode)) out.scanMode = 'AUTO';
  if (!['SEQUENTIAL', 'ROW_COLUMN', 'GROUP'].includes(out.scanStrategy)) out.scanStrategy = 'SEQUENTIAL';
  if (!['FORWARD', 'BACKWARD'].includes(out.scanDirection)) out.scanDirection = 'FORWARD';
  if (!['SYSTEM', 'LIGHT', 'DARK'].includes(out.themeMode)) out.themeMode = 'SYSTEM';
  if (!SWITCH_SOURCES.some((s) => s.id === out.switchSource)) out.switchSource = 'KEYBOARD';
  out.scanIntervalMs = clamp(Math.round(Number(out.scanIntervalMs) || 2000), SCAN_DEFAULTS.MIN_INTERVAL_MS, SCAN_DEFAULTS.MAX_INTERVAL_MS);
  if (!SWITCH_KEYS.some((k) => k.code === Number(out.switchKeyCode))) {
    const known = SWITCH_KEYS.find((k) => k.label === out.switchKeyLabel);
    if (known) out.switchKeyCode = known.code;
  }
  out.switchKeyCode = Number(out.switchKeyCode) || 62;
  out.rowColumnColumns = clamp(Math.round(Number(out.rowColumnColumns) || 2), 1, 4);
  out.groupSize = clamp(Math.round(Number(out.groupSize) || 4), 2, 8);
  out.debounceMs = clamp(Math.round(Number(out.debounceMs) || 500), 150, 1500);
  out.fontScale = clamp(Number(out.fontScale) || 1, SCAN_DEFAULTS.MIN_FONT_SCALE, SCAN_DEFAULTS.MAX_FONT_SCALE);
  out.buttonScale = clamp(Number(out.buttonScale) || 1, SCAN_DEFAULTS.MIN_BUTTON_SCALE, SCAN_DEFAULTS.MAX_BUTTON_SCALE);
  out.speechRate = clamp(Number(out.speechRate) || 1, SCAN_DEFAULTS.MIN_SPEECH_RATE, SCAN_DEFAULTS.MAX_SPEECH_RATE);
  out.speechVolume = clamp(Number.isFinite(Number(out.speechVolume)) ? Number(out.speechVolume) : 1, 0, 1);
  out.highlightThicknessDp = clamp(Math.round(Number(out.highlightThicknessDp) || 3), 1, 8);
  out.highlightColorArgb = Number(out.highlightColorArgb) >>> 0 || 0xFF2563EB;
  return out;
}

function loadSettings() {
  try {
    const raw = JSON.parse(localStorage.getItem(SETTINGS_KEY) || 'null');
    return migrateSettings(raw);
  } catch {
    return defaultSettings();
  }
}

let settings = loadSettings();

function saveSettings() {
  try {
    localStorage.setItem(SETTINGS_KEY, JSON.stringify(settings));
  } catch { /* private mode / storage disabled */ }
}

function updateSettings(transform, options = {}) {
  const next = transform(clone(settings));
  settings = migrateSettings(next);
  saveSettings();
  applySettings();
  if (options.render !== false) render();
}

function resetAllSettings() {
  const onboarding = settings.onboardingCompleted;
  settings = Object.assign(defaultSettings(), { onboardingCompleted: onboarding });
  saveSettings();
  applySettings();
  render();
}

function resetProfileSettings() {
  updateSettings((s) => Object.assign(s, { displayName: '', customPhrases: [] }));
}

function setScanInterval(ms) {
  updateSettings((s) => Object.assign(s, {
    scanIntervalMs: clamp(Math.round(Number(ms) || SCAN_DEFAULTS.DEFAULT_INTERVAL_MS), SCAN_DEFAULTS.MIN_INTERVAL_MS, SCAN_DEFAULTS.MAX_INTERVAL_MS)
  }));
}

function sourceById(id) {
  return SWITCH_SOURCES.find((s) => s.id === id) || SWITCH_SOURCES[0];
}

function strategyById(id) {
  return SWITCH_STRATEGIES.find((s) => s.id === id) || SWITCH_STRATEGIES[0];
}

function themeLabel(mode) {
  return mode === 'LIGHT' ? 'Light' : mode === 'DARK' ? 'Dark' : 'System';
}

function applySettings() {
  const systemDark = !!(window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches);
  const dark = settings.themeMode === 'DARK' || (settings.themeMode === 'SYSTEM' && systemDark);
  document.body.classList.toggle('dark', dark);
  document.body.classList.toggle('high-contrast', !!settings.highContrast);
  document.body.classList.toggle('reduced-motion', !!settings.reducedMotion);
  const rootStyle = document.documentElement.style;
  rootStyle.setProperty('--font-scale', String(settings.fontScale));
  rootStyle.setProperty('--control-scale', String(settings.buttonScale));
  const color = HIGHLIGHT_COLORS.find((c) => c.argb === (settings.highlightColorArgb >>> 0));
  rootStyle.setProperty('--highlight-color', color ? color.hex : '#2563EB');
  rootStyle.setProperty('--highlight-thickness', `${settings.highlightThicknessDp}px`);
}

/* ----------------------------- runtime --------------------------- */

const runtime = {
  unlocked: false,
  serviceEnabled: false,
  notificationsAllowed: true,
  callPermission: false,
  contactsPermission: false,
  smsPermission: false,
  lastInput: null
};

const globalScan = {
  status: 'IDLE',
  index: 0,
  targets: [],
  message: null,
  timer: null
};

function globalState() {
  const available = runtime.serviceEnabled;
  const current = globalScan.targets[globalScan.index] || null;
  return {
    available,
    status: globalScan.status,
    currentLabel: current,
    position: globalScan.targets.length ? globalScan.index + 1 : 0,
    total: globalScan.targets.length,
    message: globalScan.message
  };
}

function globalStart() {
  if (!runtime.serviceEnabled) return;
  globalScan.targets = GLOBAL_TARGETS.slice();
  globalScan.index = 0;
  globalScan.status = 'SCANNING';
  globalScan.message = null;
  restartGlobalTimer();
  tickFeedback();
  render();
}

function globalPause() {
  if (globalScan.status !== 'SCANNING') return;
  globalScan.status = 'PAUSED';
  restartGlobalTimer();
  render();
}

function globalResume() {
  if (globalScan.status !== 'PAUSED') return;
  globalScan.status = 'SCANNING';
  globalScan.message = null;
  restartGlobalTimer();
  tickFeedback();
  render();
}

function globalStop() {
  globalScan.status = 'IDLE';
  globalScan.targets = [];
  globalScan.index = 0;
  globalScan.message = null;
  restartGlobalTimer();
  render();
}

function globalToggle() {
  if (globalScan.status === 'SCANNING') globalPause();
  else if (globalScan.status === 'PAUSED') globalResume();
  else globalStart();
}

function globalAdvance(delta, fromTimer = false) {
  if (!runtime.serviceEnabled) return;
  if (!globalScan.targets.length) {
    if (globalScan.status === 'IDLE') return;
    globalScan.targets = GLOBAL_TARGETS.slice();
    globalScan.index = 0;
  }
  const n = globalScan.targets.length;
  globalScan.index = ((globalScan.index + delta) % n + n) % n;
  if (globalScan.status === 'PAUSED' && !fromTimer) globalScan.status = 'SCANNING';
  if (fromTimer && globalScan.status !== 'SCANNING') return;
  tickFeedback();
  if (state.current === 'scan_control' && !modal) render();
}

function globalNext() {
  if (!runtime.serviceEnabled) return;
  if (!globalScan.targets.length) {
    globalScan.targets = GLOBAL_TARGETS.slice();
    globalScan.index = 0;
  }
  const n = globalScan.targets.length;
  globalScan.index = (globalScan.index + 1) % n;
  if (globalScan.message) globalScan.message = null;
  tickFeedback();
  if (state.current === 'scan_control' && !modal) render();
}

function globalPrevious() {
  if (!runtime.serviceEnabled) return;
  if (!globalScan.targets.length) {
    globalScan.targets = GLOBAL_TARGETS.slice();
    globalScan.index = 0;
  }
  const n = globalScan.targets.length;
  globalScan.index = ((globalScan.index - 1) % n + n) % n;
  tickFeedback();
  if (state.current === 'scan_control' && !modal) render();
}

function globalSelect() {
  if (!runtime.serviceEnabled) return;
  if (globalScan.status === 'IDLE') { globalStart(); return; }
  if (globalScan.status === 'PAUSED') { globalResume(); return; }
  const label = globalScan.targets[globalScan.index];
  globalScan.message = label
    ? `Simulated: "${label}" would be activated in the accessibility overlay. Nothing outside this page changed.`
    : 'Nothing highlighted yet.';
  confirmFeedback();
  if (state.current === 'scan_control' && !modal) render();
}

function restartGlobalTimer() {
  clearInterval(globalScan.timer);
  globalScan.timer = null;
  if (!runtime.serviceEnabled || globalScan.status !== 'SCANNING') return;
  if (settings.scanMode !== 'AUTO' || !globalScan.targets.length) return;
  globalScan.timer = setInterval(() => {
    if (!runtime.serviceEnabled || globalScan.status !== 'SCANNING' || settings.scanMode !== 'AUTO') return;
    globalAdvance(1, true);
  }, settings.scanIntervalMs);
}

function setServiceEnabled(enabled) {
  runtime.serviceEnabled = !!enabled;
  if (!runtime.serviceEnabled) {
    globalScan.status = 'IDLE';
    globalScan.targets = [];
    globalScan.index = 0;
    globalScan.message = null;
  }
  restartGlobalTimer();
}

/* -------------------------- app state ---------------------------- */

const state = {
  current: 'login',
  navStack: [],
  modal: null,
  modalSeq: 0,
  statusMessage: null,
  epoch: 0,
  // sign-in
  loginPin: '',
  loginError: '',
  loginResetOpen: false,
  // onboarding
  onboardingIndex: 0,
  // pin setup
  pinDraft: '',
  pinFirst: null,
  pinError: '',
  pinBusy: false,
  loginBusy: false,
  // profile
  nameDraft: '',
  // transient screen flags (dialogs, editors)
  flags: {},
  // scan speed preview
  previewIndex: 0,
  // switch config
  listening: false,
  listenTimer: null,
  adapterLast: {},
  // messages
  messageText: 'Hello.',
  recipient: { name: '', number: '' },
  phraseQuery: '',
  conversations: [],
  demoMode: false,
  openConversation: null,
  conversationBusy: false,
  sending: false,
  messageResult: null,
  // calls
  callsQuery: '',
  dialNumber: '',
  pendingContact: null,
  callsMessage: null,
  callState: { status: 'idle', name: '', number: '', message: '' },
  // media
  media: { demoMode: false, playing: false, track: 0, position: 0, volume: 8, maxVolume: 15, muted: false, message: null },
  // smart home
  devices: [],
  smartHome: { status: 'DEMO', error: '', message: null },
  smartHomeExpanded: false,
  smartHomeDemoDraft: true,
  smartHomeUrlDraft: '',
  smartHomeTokenDraft: '',
  // emergency
  emergency: {
    editing: false,
    messageIndex: 0,
    draftName: '',
    draftNumber: '',
    practiceMode: false,
    practiceCall: { status: 'idle', name: '', number: '', message: '' },
    resultMessage: null
  }
};

// Shorthand used by the scanner and keyboard handlers for the open modal.
Object.defineProperty(window, 'modal', { get: () => state.modal });

/* ----------------------------- helpers --------------------------- */

const $ = (sel, root = document) => root.querySelector(sel);
const $$ = (sel, root = document) => Array.from(root.querySelectorAll(sel));

function clone(value) { return JSON.parse(JSON.stringify(value)); }

function esc(value) {
  return String(value == null ? '' : value).replace(/[&<>"']/g, (c) => ({
    '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
  }[c]));
}

function clamp(n, min, max) { return Math.min(max, Math.max(min, n)); }

function roundTo(n, step) { return Math.round(n / step) * step; }

/** Mirror of Formatters.kt init ialsOf. */
function initials(name) {
  const parts = String(name || '').trim().split(/[\s,._-]+/).filter(Boolean);
  let out = '';
  for (const part of parts) {
    const letters = part.replace(/[^A-Za-z]/g, '');
    if (letters) { out += letters[0].toUpperCase(); if (out.length >= 2) break; }
  }
  return out || '#';
}

/** Mirror of Formatters.kt formatSeconds. */
function formatSeconds(ms) {
  return ms % 1000 === 0 ? `${ms / 1000} s` : `${(ms / 1000).toFixed(1)} s`;
}

/** Mirror of Formatters.kt formatDuration (takes milliseconds). */
function formatDuration(ms) {
  const totalSeconds = Math.max(0, Math.floor(ms / 1000));
  return `${Math.floor(totalSeconds / 60)}:${String(totalSeconds % 60).padStart(2, '0')}`;
}

/** Mirror of Formatters.kt formatPhoneNumber. */
function formatPhoneNumber(number) {
  const raw = String(number || '');
  const digits = raw.split('').filter((c) => /[0-9+]/.test(c));
  return digits.length < 7 ? raw : raw.trim();
}

function normalizeNumber(number) {
  const raw = String(number || '').trim();
  const digits = raw.replace(/[^0-9]/g, '');
  if (raw.startsWith('+')) return `+${digits}`;
  return digits;
}

function percent(scale) { return `${Math.round(scale * 100)}%`; }

function labelOf(el) {
  if (!el) return '';
  const own = el.getAttribute('data-label');
  if (own != null) return own;
  const bigLabel = el.querySelector ? el.querySelector('.big-label') : null;
  if (bigLabel) return (bigLabel.textContent || '').replace(/\s+/g, ' ').trim();
  return (el.textContent || '').replace(/\s+/g, ' ').trim();
}

/* --------------------------- local PIN --------------------------- */

function newSalt() {
  const bytes = new Uint8Array(16);
  if (window.crypto && crypto.getRandomValues) crypto.getRandomValues(bytes);
  else for (let i = 0; i < bytes.length; i++) bytes[i] = Math.floor(Math.random() * 256);
  return Array.from(bytes).map((b) => b.toString(16).padStart(2, '0')).join('');
}

function fallbackHash(text) {
  let hash = 2166136261;
  for (let i = 0; i < text.length; i++) {
    hash ^= text.charCodeAt(i);
    hash = Math.imul(hash, 16777619);
  }
  return (hash >>> 0).toString(16).padStart(8, '0');
}

async function hashPin(pin, salt) {
  const input = `${salt}${pin}`;
  if (window.crypto && crypto.subtle && window.TextEncoder) {
    try {
      const digest = await crypto.subtle.digest('SHA-256', new TextEncoder().encode(input));
      return Array.from(new Uint8Array(digest)).map((b) => b.toString(16).padStart(2, '0')).join('');
    } catch { /* fall through to non-crypto hash */ }
  }
  return fallbackHash(input);
}

function isValidPin(pin) { return /^\d{4,8}$/.test(pin); }

/* --------------------------- feedback ---------------------------- */

let audioContext = null;

function beep(frequency, duration) {
  if (!settings.soundFeedback) return;
  try {
    audioContext = audioContext || new (window.AudioContext || window.webkitAudioContext)();
    if (audioContext.state === 'suspended') audioContext.resume();
    const osc = audioContext.createOscillator();
    const gain = audioContext.createGain();
    osc.frequency.value = frequency;
    gain.gain.value = 0.035;
    osc.connect(gain);
    gain.connect(audioContext.destination);
    osc.start();
    osc.stop(audioContext.currentTime + duration);
  } catch { /* audio unavailable */ }
}

function tickFeedback() { beep(660, 0.04); }
function confirmFeedback() { beep(880, 0.06); }

function vibratePulse() {
  if (!settings.vibrationFeedback) return;
  try { if (navigator.vibrate) navigator.vibrate(12); } catch { /* unsupported */ }
}

function speak(text, rateOverride, volumeOverride) {
  const message = String(text == null ? '' : text);
  if (!message || !('speechSynthesis' in window)) return;
  try {
    const utterance = new SpeechSynthesisUtterance(message);
    utterance.rate = rateOverride != null ? rateOverride : settings.speechRate;
    utterance.volume = volumeOverride != null ? volumeOverride : settings.speechVolume;
    window.speechSynthesis.cancel();
    window.speechSynthesis.speak(utterance);
  } catch { /* speech unavailable */ }
}

/* -------------------------- scan engines ------------------------- */

class SequentialEngine {
  constructor(count) { this.count = Math.max(0, count | 0); this.index = 0; }
  highlight() {
    if (!this.count) return { indices: new Set(), phase: 'ITEM' };
    return { indices: new Set([this.index]), phase: 'ITEM' };
  }
  next() { if (this.count) this.index = (this.index + 1) % this.count; }
  previous() { if (this.count) this.index = (this.index - 1 + this.count) % this.count; }
  select() { return this.count ? this.index : null; }
  reset() { this.index = 0; }
  resize(count) { this.count = Math.max(0, count | 0); this.index = this.count ? Math.min(this.index, this.count - 1) : 0; }
}

class RowColumnEngine {
  constructor(count, columns = 2) {
    this.columns = Math.max(1, columns | 0);
    this.count = Math.max(0, count | 0);
    this.rows = this.buildRows();
    this.phase = 'ROW'; this.row = 0; this.column = 0;
  }
  buildRows() {
    const rows = [];
    for (let i = 0; i < this.count; i += this.columns) {
      rows.push({ first: i, last: Math.min(i + this.columns, this.count) - 1 });
    }
    return rows;
  }
  size(row) { return row ? row.last - row.first + 1 : 0; }
  highlight() {
    const row = this.rows[this.row];
    if (!row) return { indices: new Set(), phase: this.phase };
    if (this.phase === 'ROW') {
      const indices = new Set();
      for (let i = row.first; i <= row.last; i++) indices.add(i);
      return { indices, phase: 'ROW', row: this.row, column: -1 };
    }
    if (this.phase === 'COLUMN') {
      const c = clamp(this.column, 0, this.size(row) - 1);
      return { indices: new Set([row.first + c]), phase: 'COLUMN', row: this.row, column: c };
    }
    return { indices: new Set([row.first]), phase: 'ITEM' };
  }
  next() {
    const row = this.rows[this.row];
    if (!row) return;
    if (this.phase === 'ROW') this.row = (this.row + 1) % this.rows.length;
    else if (this.phase === 'COLUMN') this.column = (this.column + 1) % this.size(row);
  }
  previous() {
    const row = this.rows[this.row];
    if (!row) return;
    if (this.phase === 'ROW') this.row = (this.row - 1 + this.rows.length) % this.rows.length;
    else if (this.phase === 'COLUMN') this.column = (this.column - 1 + this.size(row)) % this.size(row);
  }
  select() {
    const row = this.rows[this.row];
    if (!row) return null;
    if (this.phase === 'ROW') { this.phase = 'COLUMN'; this.column = 0; return null; }
    if (this.phase === 'COLUMN') return row.first + clamp(this.column, 0, this.size(row) - 1);
    return row.first;
  }
  reset() { this.phase = 'ROW'; this.row = 0; this.column = 0; }
  resize(count) {
    this.count = Math.max(0, count | 0);
    this.rows = this.buildRows();
    this.row = this.rows.length ? clamp(this.row, 0, this.rows.length - 1) : 0;
    const row = this.rows[this.row];
    this.column = row ? clamp(this.column, 0, this.size(row) - 1) : 0;
    if (this.phase === 'COLUMN' && !row) this.phase = 'ROW';
  }
}

class GroupEngine {
  constructor(count, groupSize = 4) {
    this.groupSize = Math.max(1, groupSize | 0);
    this.count = Math.max(0, count | 0);
    this.groups = this.buildGroups();
    this.phase = 'ROW'; this.group = 0; this.item = 0;
  }
  buildGroups() {
    const groups = [];
    for (let i = 0; i < this.count; i += this.groupSize) {
      groups.push({ first: i, last: Math.min(i + this.groupSize, this.count) - 1 });
    }
    return groups;
  }
  size(group) { return group ? group.last - group.first + 1 : 0; }
  highlight() {
    const group = this.groups[this.group];
    if (!group) return { indices: new Set(), phase: this.phase };
    if (this.phase === 'ROW') {
      const indices = new Set();
      for (let i = group.first; i <= group.last; i++) indices.add(i);
      return { indices, phase: 'ROW', group: this.group, column: -1 };
    }
    if (this.phase === 'COLUMN') {
      const i = clamp(this.item, 0, this.size(group) - 1);
      return { indices: new Set([group.first + i]), phase: 'COLUMN', group: this.group, column: i };
    }
    return { indices: new Set([group.first]), phase: 'ITEM', group: this.group };
  }
  next() {
    const group = this.groups[this.group];
    if (!group) return;
    if (this.phase === 'ROW') this.group = (this.group + 1) % this.groups.length;
    else if (this.phase === 'COLUMN') this.item = (this.item + 1) % this.size(group);
  }
  previous() {
    const group = this.groups[this.group];
    if (!group) return;
    if (this.phase === 'ROW') this.group = (this.group - 1 + this.groups.length) % this.groups.length;
    else if (this.phase === 'COLUMN') this.item = (this.item - 1 + this.size(group)) % this.size(group);
  }
  select() {
    const group = this.groups[this.group];
    if (!group) return null;
    if (this.phase === 'ROW') { this.phase = 'COLUMN'; this.item = 0; return null; }
    if (this.phase === 'COLUMN') return group.first + clamp(this.item, 0, this.size(group) - 1);
    return group.first;
  }
  reset() { this.phase = 'ROW'; this.group = 0; this.item = 0; }
  resize(count) {
    this.count = Math.max(0, count | 0);
    this.groups = this.buildGroups();
    this.group = this.groups.length ? clamp(this.group, 0, this.groups.length - 1) : 0;
    const group = this.groups[this.group];
    this.item = group ? clamp(this.item, 0, this.size(group) - 1) : 0;
    if (this.phase === 'COLUMN' && !group) this.phase = 'ROW';
  }
}

function createEngine(strategy, count, columns, groupSize) {
  if (strategy === 'ROW_COLUMN') return new RowColumnEngine(count, columns);
  if (strategy === 'GROUP') return new GroupEngine(count, groupSize);
  return new SequentialEngine(count);
}

/* --------------------------- scanner ----------------------------- */

const scanner = {
  hasScanner: false,
  enabled: false,
  items: [],
  labels: [],
  intervalMs: 2000,
  auto: true,
  direction: 'FORWARD',
  paused: false,
  engine: null,
  engineKey: '',
  highlight: { indices: new Set(), phase: 'ITEM' },
  timer: null,
  lastSpokenKey: '',
  container: null
};

function defaultScanEnabled(route) {
  if (route === 'onboarding') return true;
  return !!settings.appScanningEnabled;
}

function scanBarHtml() {
  const total = scanner.items.length;
  const indices = Array.from(scanner.highlight.indices).sort((a, b) => a - b);
  const idx = indices.length ? indices[0] : null;
  const label = idx != null ? (scanner.labels[idx] || `Option ${idx + 1}`) : 'Nothing to scan';
  const phaseLabel = scanner.highlight.phase === 'ROW' ? 'Choose a row'
    : scanner.highlight.phase === 'COLUMN' ? 'Choose an item' : 'Choose an option';
  const title = !scanner.enabled ? 'Scanning off'
    : scanner.paused ? 'Scanning paused'
      : idx == null ? 'Nothing to scan' : label;
  let sub;
  if (!scanner.enabled) sub = 'Enable scanning in Settings';
  else {
    sub = `${phaseLabel} · every ${formatSeconds(scanner.intervalMs)}`;
    if (idx != null && total > 0) sub += ` · ${idx + 1} of ${total}`;
  }
  const active = scanner.enabled && !scanner.paused;
  const progress = (idx != null && total > 0) ? Math.round(((idx + 1) / total) * 100) : 0;
  return `<div class="scanbar" role="status" aria-live="polite">
    <div class="scanbar-main">
      <span class="scanbar-dot ${active ? 'active' : ''}" id="scan-dot" aria-hidden="true"></span>
      <div class="scanbar-info">
        <span class="scanbar-title" id="scan-label">${esc(title)}</span>
        <span class="scanbar-sub" id="scan-sub">${esc(sub)}</span>
      </div>
      <div class="scanbar-actions">
        <button type="button" class="icon-btn" id="scan-pause" data-action="scanbar-pause"
          aria-label="${scanner.paused ? 'Resume scanning' : 'Pause scanning'}"
          title="${scanner.paused ? 'Resume scanning' : 'Pause scanning'}" ${scanner.enabled ? '' : 'disabled'}>
          ${icon(scanner.paused ? 'play' : 'pause', 22)}
        </button>
        <button type="button" class="icon-btn" data-action="scanbar-restart"
          aria-label="Restart scanning from the first option" title="Restart scanning from the first option"
          ${scanner.enabled ? '' : 'disabled'}>${icon('refresh', 22)}</button>
        <button type="button" class="icon-btn" data-action="scanbar-read"
          aria-label="Read the highlighted option aloud" title="Read the highlighted option aloud"
          ${scanner.enabled ? '' : 'disabled'}>${icon('voice', 22)}</button>
      </div>
    </div>
    ${scanner.enabled && total > 0 ? `<div class="scanbar-progress" aria-hidden="true">
      <div id="scan-progress" class="${active ? 'active' : ''}" style="width:${progress}%"></div>
    </div>` : ''}
  </div>`;
}

function setupScanner() {
  clearInterval(scanner.timer);
  scanner.timer = null;
  const container = modal ? document.querySelector('#modal-root .dialog') : document.getElementById('screen');
  scanner.container = container || null;
  if (!container) {
    scanner.hasScanner = false;
    scanner.items = [];
    scanner.labels = [];
    return;
  }
  const bars = $$('[data-scanbar]', container);
  scanner.hasScanner = bars.length > 0;
  const items = $$('[data-scan]', container);
  scanner.items = items;
  scanner.labels = items.map(labelOf);
  scanner.intervalMs = settings.scanIntervalMs;
  scanner.auto = settings.scanMode === 'AUTO';
  scanner.direction = settings.scanDirection;
  const enabled = scanner.hasScanner && (modal ? modal.scanEnabled !== false : defaultScanEnabled(state.current));
  scanner.enabled = enabled;
  if (!scanner.hasScanner) return;
  const scopeKey = modal ? `modal:${modal.id}` : `screen:${state.current}`;
  const engineKey = [scopeKey, settings.scanStrategy, settings.rowColumnColumns, settings.groupSize, items.length].join('|');
  if (engineKey !== scanner.engineKey) {
    scanner.engineKey = engineKey;
    scanner.engine = createEngine(settings.scanStrategy, items.length, settings.rowColumnColumns, settings.groupSize);
    scanner.highlight = scanner.engine.highlight();
    scanner.paused = false;
    scanner.lastSpokenKey = '';
  }
  paintScanner(true);
  restartScanTimer();
}

function paintScanner(forceSpeak = false) {
  if (!scanner.container) return;
  const set = scanner.highlight.indices;
  scanner.items.forEach((el, i) => el.classList.toggle('highlighted', set.has(i)));
  const html = scanBarHtml();
  $$('[data-scanbar]', scanner.container).forEach((bar) => { bar.innerHTML = html; });
  const indices = Array.from(set).sort((a, b) => a - b);
  const topEl = indices.length ? scanner.items[indices[0]] : null;
  if (topEl && !isTypingTarget(document.activeElement)) {
    try { topEl.scrollIntoView({ block: 'nearest', inline: 'nearest' }); } catch { /* ignore */ }
  }
  announceHighlight(forceSpeak);
}

function announceHighlight(force = false) {
  if (!settings.audioGuidance || !scanner.enabled && !modal) return;
  const indices = Array.from(scanner.highlight.indices).sort((a, b) => a - b);
  if (!indices.length) return;
  const idx = indices[0];
  const key = `${scanner.engineKey}|${Array.from(scanner.highlight.indices).join(',')}|${scanner.highlight.phase}`;
  if (!force && key === scanner.lastSpokenKey) return;
  scanner.lastSpokenKey = key;
  const prefix = scanner.highlight.phase === 'ROW' ? 'Row. '
    : scanner.highlight.phase === 'COLUMN' ? 'Item. ' : '';
  const label = scanner.labels[idx];
  if (label) speak(prefix + label);
}

function restartScanTimer() {
  clearInterval(scanner.timer);
  scanner.timer = null;
  if (!scanner.hasScanner || !scanner.enabled || scanner.paused || !scanner.auto) return;
  if (!scanner.items.length) return;
  scanner.timer = setInterval(() => {
    if (!scanner.enabled || scanner.paused || !scanner.auto) return;
    advanceScanner(scanner.direction === 'BACKWARD' ? -1 : 1);
  }, settings.scanIntervalMs);
}

function advanceScanner(delta) {
  if (!scanner.engine || !scanner.enabled || scanner.paused) return;
  if (delta >= 0) scanner.engine.next(); else scanner.engine.previous();
  scanner.highlight = scanner.engine.highlight();
  paintScanner();
  tickFeedback();
  vibratePulse();
}

function scannerSelect() {
  if (!scanner.engine || !scanner.enabled || scanner.paused) return;
  const before = state.epoch;
  const selected = scanner.engine.select();
  scanner.highlight = scanner.engine.highlight();
  if (selected != null) {
    const el = scanner.items[selected];
    confirmFeedback();
    vibratePulse();
    if (el) activateElement(el);
  } else {
    tickFeedback();
  }
  if (state.epoch === before) paintScanner();
}

function scannerResumeFromPress() {
  if (!scanner.enabled) return false;
  if (scanner.paused) {
    scanner.paused = false;
    tickFeedback();
    paintScanner();
    restartScanTimer();
    return true;
  }
  return false;
}

function activateElement(el) {
  if (!el || el.disabled || el.getAttribute('aria-disabled') === 'true') return;
  const action = el.getAttribute('data-action');
  if (action) {
    handleAction(action, Object.assign({}, el.dataset), el);
  } else {
    el.click();
  }
}

function scannerReset() {
  if (!scanner.engine) return;
  scanner.engine.reset();
  scanner.highlight = scanner.engine.highlight();
  scanner.paused = false;
  paintScanner();
  restartScanTimer();
}

function scannerTogglePause() {
  if (!scanner.enabled) return;
  scanner.paused = !scanner.paused;
  if (!scanner.paused) tickFeedback();
  paintScanner();
  restartScanTimer();
}

function scannerReadAloud() {
  if (!scanner.enabled) { speak('Scanning is off.'); return; }
  if (scanner.paused) { speak('Scanning paused.'); return; }
  const indices = Array.from(scanner.highlight.indices).sort((a, b) => a - b);
  if (!indices.length) { speak('Nothing to scan.'); return; }
  const idx = indices[0];
  const label = scanner.labels[idx] || `Option ${idx + 1}`;
  speak(`Option ${idx + 1} of ${scanner.items.length}: ${label}.`);
}

/* ------------------------ switch key codes ----------------------- */

const KEYCODE_BY_CODE = {
  Space: 62, Enter: 66, NumpadEnter: 66, Escape: 111, Tab: 61, Backspace: 67, Delete: 112,
  ArrowUp: 19, ArrowDown: 20, ArrowLeft: 21, ArrowRight: 22,
  F1: 131, F2: 132, F3: 133, F4: 134, F5: 135, F6: 136, F7: 137, F8: 138, F9: 139, F10: 140, F11: 141, F12: 142,
  Comma: 55, Period: 56, Minus: 69, Equal: 70, Slash: 76, Semicolon: 74, Quote: 75,
  Backquote: 68, BracketLeft: 71, BracketRight: 72, Backslash: 73,
  Numpad0: 144, Numpad1: 145, Numpad2: 146, Numpad3: 147, Numpad4: 148,
  Numpad5: 149, Numpad6: 150, Numpad7: 151, Numpad8: 152, Numpad9: 153,
  NumpadMultiply: 155, NumpadAdd: 157, NumpadSubtract: 156, NumpadDecimal: 158, NumpadDivide: 154, NumpadEnterAlt: 160
};

for (let i = 0; i < 26; i++) {
  KEYCODE_BY_CODE[`Key${String.fromCharCode(65 + i)}`] = 29 + i;
}
for (let i = 0; i < 10; i++) {
  KEYCODE_BY_CODE[`Digit${i}`] = 7 + i;
}

const KEYCODE_LABELS = {
  3: 'Home', 4: 'Back', 19: 'Up', 20: 'Down', 21: 'Left', 22: 'Right', 23: 'D-pad center',
  24: 'Volume up', 25: 'Volume down', 61: 'Tab', 62: 'Space', 66: 'Enter', 67: 'Delete',
  96: 'Gamepad A', 97: 'Button 1', 111: 'Escape', 112: 'Forward Delete', 114: 'Volume down',
  131: 'F1', 132: 'F2', 133: 'F3', 134: 'F4', 135: 'F5', 136: 'F6', 137: 'F7',
  138: 'F8', 139: 'F9', 140: 'F10', 141: 'F11', 142: 'F12',
  55: ',', 56: '.', 68: '`', 69: '-', 70: '=', 71: '[', 72: ']', 73: '\\',
  74: ';', 75: "'", 76: '/'
};
for (let i = 0; i < 26; i++) KEYCODE_LABELS[29 + i] = String.fromCharCode(65 + i);
for (let i = 0; i < 10; i++) KEYCODE_LABELS[7 + i] = String(i);

function keyCodeFromEvent(event) {
  if (event.code && KEYCODE_BY_CODE[event.code] != null) return KEYCODE_BY_CODE[event.code];
  if (event.key && event.key.length === 1) {
    const upper = event.key.toUpperCase();
    if (/[A-Z]/.test(upper)) return 29 + (upper.charCodeAt(0) - 65);
    if (/[0-9]/.test(upper)) return 7 + Number(upper);
    if (event.key === ' ') return 62;
  }
  return 9000 + (event.keyCode || 0);
}

function keyLabelFor(code) {
  const option = SWITCH_KEYS.find((k) => k.code === code);
  if (option) return option.label;
  if (KEYCODE_LABELS[code] != null) return KEYCODE_LABELS[code];
  return `Key ${code}`;
}

/* -------------------------- switch input ------------------------- */

let pendingPress = null;
let lastPressAcceptedAt = 0;

function isTypingTarget(target) {
  if (!target || !target.closest) return false;
  if (target.isContentEditable) return true;
  const el = target.closest('input, textarea, select');
  if (!el) return false;
  if (el.tagName === 'INPUT') {
    const type = (el.getAttribute('type') || 'text').toLowerCase();
    return !['range', 'checkbox', 'radio', 'button', 'submit'].includes(type);
  }
  return el.tagName === 'TEXTAREA' || el.tagName === 'SELECT';
}

function isRangeTarget(target) {
  return !!(target && target.closest && target.closest('input[type="range"]'));
}

function isSwitchKeyEvent(event) {
  if (event.ctrlKey || event.altKey || event.metaKey) return false;
  if (event.code === 'Space' && settings.switchKeyCode === 62) return true;
  return keyCodeFromEvent(event) === Number(settings.switchKeyCode);
}

function processSwitchPress(heldMs) {
  const now = performance.now();
  if (now - lastPressAcceptedAt < settings.debounceMs) return;
  lastPressAcceptedAt = now;
  runtime.lastInput = {
    keyLabel: settings.switchKeyLabel,
    sourceLabel: sourceById(settings.switchSource).label
  };
  const manual = settings.scanMode === 'MANUAL';
  const command = manual ? (heldMs >= SCAN_DEFAULTS.LONG_PRESS_MS ? 'Select' : 'Next') : 'Select';
  const beforeEpoch = state.epoch;

  if (modal) {
    if (scanner.hasScanner && scanner.enabled) {
      if (scannerResumeFromPress()) return;
      if (command === 'Select') scannerSelect();
      else advanceScanner(1);
    }
  } else if (scanner.hasScanner && scanner.enabled) {
    if (scannerResumeFromPress()) return;
    if (command === 'Select') scannerSelect();
    else advanceScanner(1);
  } else if (state.current === 'scan_control' || runtime.serviceEnabled) {
    // Global accessibility scanner (simulated).
    if (globalScan.status === 'IDLE') globalStart();
    else if (globalScan.status === 'PAUSED') globalResume();
    else if (command === 'Select') globalSelect();
    else globalNext();
  }

  if (state.epoch === beforeEpoch && !modal && ['dashboard', 'settings', 'onboarding', 'switch_config'].includes(state.current)) {
    render(true);
  }
}

window.addEventListener('keydown', (event) => {
  // Switch input listening box on the Switch input screen.
  if (state.listening && state.current === 'switch_config' && !modal) {
    event.preventDefault();
    event.stopPropagation();
    if (event.repeat) return;
    if (event.code === 'Escape' || event.key === 'Escape') {
      stopListening();
      return;
    }
    const code = keyCodeFromEvent(event);
    const label = keyLabelFor(code);
    state.listening = false;
    clearTimeout(state.listenTimer);
    state.listenTimer = null;
    runtime.lastInput = { keyLabel: label, sourceLabel: 'Switch test' };
    updateSettings((s) => Object.assign(s, { switchKeyCode: code, switchKeyLabel: label }));
    return;
  }

  if (isTypingTarget(event.target)) return;

  // Escape closes the dialog (Android Back dismisses a Dialog).
  if (event.key === 'Escape' && modal) {
    event.preventDefault();
    dismissModal();
    return;
  }

  const activeScannerAvailable = scanner.hasScanner && scanner.enabled;

  if (!isRangeTarget(event.target)) {
    if (event.code === 'ArrowRight' || event.code === 'ArrowDown') {
      if (modal) {
        if (activeScannerAvailable && !scanner.paused) { event.preventDefault(); advanceScanner(1); }
      } else if (activeScannerAvailable && !scanner.paused) {
        event.preventDefault(); advanceScanner(1);
      } else if (!activeScannerAvailable && (state.current === 'scan_control' || runtime.serviceEnabled)) {
        event.preventDefault(); globalNext();
      }
      return;
    }
    if (event.code === 'ArrowLeft' || event.code === 'ArrowUp') {
      if (modal) {
        if (activeScannerAvailable && !scanner.paused) { event.preventDefault(); advanceScanner(-1); }
      } else if (activeScannerAvailable && !scanner.paused) {
        event.preventDefault(); advanceScanner(-1);
      } else if (!activeScannerAvailable && (state.current === 'scan_control' || runtime.serviceEnabled)) {
        event.preventDefault(); globalPrevious();
      }
      return;
    }
  }

  if (isSwitchKeyEvent(event)) {
    event.preventDefault();
    event.stopPropagation();
    if (event.repeat) return;
    pendingPress = { at: performance.now(), code: event.code || event.key };
  }
}, true);

window.addEventListener('keyup', (event) => {
  if (!pendingPress) return;
  if (state.listening) return;
  if (isTypingTarget(event.target)) return;
  const code = event.code || event.key;
  if (code !== pendingPress.code) return;
  event.preventDefault();
  event.stopPropagation();
  const held = performance.now() - pendingPress.at;
  pendingPress = null;
  processSwitchPress(held);
}, true);

window.addEventListener('blur', () => { pendingPress = null; });

/* --------------------------- modals ------------------------------ */

function openModal(modal) {
  modal.id = ++state.modalSeq;
  state.modal = modal;
  render();
}

function closeModal() {
  state.modal = null;
  render();
}

function dismissModal() {
  if (!state.modal) return;
  const m = state.modal;
  const before = state.epoch;
  state.modal = null;
  if (typeof m.onDismiss === 'function') m.onDismiss();
  if (state.epoch === before) render();
}

function openConfirm(modal) {
  openModal(modal);
}

/* --------------------------- navigation -------------------------- */

function clearListenState() {
  state.listening = false;
  if (state.listenTimer) { clearTimeout(state.listenTimer); state.listenTimer = null; }
}

function resetScreenTransientState(route) {
  state.flags = {};
  state.statusMessage = null;
  if (route !== 'switch_config') clearListenState();
  if (route === 'onboarding') state.onboardingIndex = 0;
  if (route === 'scan_speed') startPreviewTimer();
  else stopPreviewTimer();
  if (route === 'profile') state.nameDraft = settings.displayName;
  if (route === 'messages') { state.openConversation = null; }
  if (route === 'emergency') {
    state.emergency.editing = false;
    state.emergency.messageIndex = 0;
    state.emergency.draftName = settings.emergencyContactName;
    state.emergency.draftNumber = settings.emergencyContactNumber;
    state.emergency.practiceMode = false;
    state.emergency.practiceCall = { status: 'idle', name: '', number: '', message: '' };
    state.emergency.resultMessage = null;
  }
  if (route === 'smarthome') {
    state.smartHomeExpanded = false;
    state.smartHomeDemoDraft = !!settings.smartHomeDemoMode;
    state.smartHomeUrlDraft = settings.smartHomeUrl;
    state.smartHomeTokenDraft = settings.smartHomeToken;
    refreshSmartHomeForRoute();
  }
  if (route === 'login') { state.loginPin = ''; state.loginError = ''; state.loginBusy = false; }
  if (route === 'pin_setup') { state.pinDraft = ''; state.pinFirst = null; state.pinError = ''; state.pinBusy = false; }
  if (route === 'media') updateMediaRuntime(); else stopMediaTicker();
  if (route === 'calls') {
    state.callsQuery = '';
    state.dialNumber = '';
    state.pendingContact = null;
    state.callsMessage = null;
    state.callState = { status: 'idle', name: '', number: '', message: '' };
  }
  if (route === 'messages') {
    state.messageText = 'Hello.';
    state.recipient = { name: '', number: '' };
    state.phraseQuery = '';
    state.demoMode = false;
    state.conversations = [];
    state.openConversation = null;
    state.sending = false;
    state.conversationBusy = false;
    state.messageResult = null;
  }
  if (typeof appRouteReset === 'function') appRouteReset(route);
}

function go(route, options = {}) {
  if (!options.replace && route !== state.current) state.navStack.push(state.current);
  if (options.clearStack) state.navStack = [];
  state.current = route;
  state.modal = null;
  resetScreenTransientState(route);
  applySettings();
  window.scrollTo(0, 0);
  render();
}

function goBack(fallback = 'dashboard') {
  const previous = state.navStack.pop();
  state.current = previous || fallback;
  state.modal = null;
  resetScreenTransientState(state.current);
  applySettings();
  window.scrollTo(0, 0);
  render();
}

function railNavigate(route) {
  state.navStack = [];
  state.current = route;
  state.modal = null;
  resetScreenTransientState(route);
  applySettings();
  window.scrollTo(0, 0);
  render();
}

function finishOnboarding() {
  settings = migrateSettings(Object.assign(clone(settings), { onboardingCompleted: true }));
  saveSettings();
  state.current = 'dashboard';
  state.navStack = [];
  state.modal = null;
  state.onboardingIndex = 0;
  resetScreenTransientState('dashboard');
  window.scrollTo(0, 0);
  render();
}

function onUnlocked() {
  runtime.unlocked = true;
  state.current = settings.onboardingCompleted ? 'dashboard' : 'onboarding';
  state.navStack = [];
  state.modal = null;
  resetScreenTransientState(state.current);
  if (state.current === 'onboarding') state.onboardingIndex = 0;
  stopPreviewTimer();
  applySettings();
  window.scrollTo(0, 0);
  render();
}

function signOutToLogin() {
  runtime.unlocked = false;
  state.current = 'login';
  state.navStack = [];
  state.modal = null;
  state.loginPin = '';
  state.loginError = '';
  stopPreviewTimer();
  resetScreenTransientState('login');
  applySettings();
  window.scrollTo(0, 0);
  render();
}

/* --------------------------- top bars ---------------------------- */

function topBar(title, { back = null, right = '' } = {}) {
  return `<header class="topbar">
    ${back ? `<button type="button" class="icon-btn" data-action="back" aria-label="Back" title="Back">${icon('arrow_back', 24)}</button>` : ''}
    <h1 class="title">${esc(title)}</h1>
    ${right}
  </header>`;
}

function screenScaffold(title, body, { back = true, right = '' } = {}) {
  return `${topBar(title, { back, right })}${body}`;
}

function page(html, gapClass = '') {
  return `<div class="page ${gapClass}">${html}</div>`;
}

/* ------------------------- shared components --------------------- */

function logo(size = 34) {
  return `<span class="logo" style="width:${size}px;height:${size}px" aria-hidden="true">${icon('touch', Math.round(size / 2))}</span>`;
}

function statusChip(text, tone = 'neutral', iconName = null) {
  return `<span class="chip ${tone}">${iconName ? icon(iconName, 16) : ''}${esc(text)}</span>`;
}

function sectionCard({ title = '', subtitle = '', iconName = null, body = '', iconSize = 20, head = true }) {
  const hasHead = title || subtitle || iconName;
  return `<section class="section">
    ${hasHead && head ? `<div class="section-head">
      ${iconName ? `<span class="section-icon">${icon(iconName, iconSize)}</span>` : ''}
      <div class="section-titles">
        ${title ? `<h2 class="section-title">${esc(title)}</h2>` : ''}
        ${subtitle ? `<div class="section-sub">${esc(subtitle)}</div>` : ''}
      </div>
    </div>` : ''}
    ${body}
  </section>`;
}

function accessibleCard({ title, subtitle = '', iconName = null, initials = null, action = '', data = {}, label = null, extraClass = '', highlightedColor = '', scan = true }) {
  const dataAttrs = Object.entries(data).map(([k, v]) => `data-${k}="${esc(v)}"`).join(' ');
  return `<button type="button" class="acard ${extraClass}" ${scan ? 'data-scan' : ''}
    ${label != null ? `data-label="${esc(label)}"` : ''} data-action="${esc(action)}" ${dataAttrs}>
    ${initials != null ? `<span class="acard-icon" aria-hidden="true">${esc(initials)}</span>`
      : iconName ? `<span class="acard-icon" aria-hidden="true">${icon(iconName, 26)}</span>` : ''}
    <span class="acard-body">
      <span class="acard-title">${esc(title)}</span>
      ${subtitle ? `<span class="acard-sub ${extraClass.includes('on-highlight') ? '' : ''}">${esc(subtitle)}</span>` : ''}
    </span>
  </button>`;
}

function bigButton({ label, subtitle = null, iconName = null, action = '', data = {}, style = '', enabled = true, labelAttr = null, extraClass = '', scan = true }) {
  const dataAttrs = Object.entries(data).map(([k, v]) => `data-${k}="${esc(v)}"`).join(' ');
  return `<button type="button" class="big-btn ${style} ${extraClass}" ${scan ? 'data-scan' : ''}
    ${labelAttr != null ? `data-label="${esc(labelAttr)}"` : ''}
    data-action="${esc(action)}" ${dataAttrs} ${enabled ? '' : 'disabled'}>
    ${iconName ? icon(iconName, 26) : ''}
    <span class="btn-text">
      <span class="big-label">${esc(label)}</span>
      ${subtitle ? `<span class="big-sub">${esc(subtitle)}</span>` : ''}
    </span>
  </button>`;
}

function controlTile({ label, iconName, action, data = {}, enabled = true, errorTint = false }) {
  const dataAttrs = Object.entries(data).map(([k, v]) => `data-${k}="${esc(v)}"`).join(' ');
  return `<button type="button" class="control-tile ${errorTint ? 'error-tint' : ''}" data-action="${esc(action)}" ${dataAttrs} ${enabled ? '' : 'disabled'}>
    ${icon(iconName, 30)}
    <span class="tile-label">${esc(label)}</span>
  </button>`;
}

function settingToggleRow({ title, description = null, checked, action, data = {}, iconName = null }) {
  const dataAttrs = Object.entries(data).map(([k, v]) => `data-${k}="${esc(v)}"`).join(' ');
  return `<button type="button" class="toggle-row" role="switch" aria-checked="${checked ? 'true' : 'false'}"
    data-action="${esc(action)}" ${dataAttrs}>
    ${iconName ? icon(iconName, 24) : ''}
    <span class="row-text">
      <span class="row-title">${esc(title)}</span>
      ${description ? `<span class="row-desc">${esc(description)}</span>` : ''}
    </span>
    <span class="switch ${checked ? 'on' : ''}" aria-hidden="true"></span>
  </button>`;
}

function settingNavRow({ title, description = null, action = '', data = {}, iconName = null, trailing = null, label = null }) {
  const dataAttrs = Object.entries(data).map(([k, v]) => `data-${k}="${esc(v)}"`).join(' ');
  return `<button type="button" class="nav-row" data-action="${esc(action)}" ${label != null ? `data-label="${esc(label)}"` : ''} ${dataAttrs}>
    ${iconName ? icon(iconName, 24, 'row-icon') : ''}
    <span class="row-text">
      <span class="row-title">${esc(title)}</span>
      ${description ? `<span class="row-desc">${esc(description)}</span>` : ''}
    </span>
    ${trailing != null ? `<span class="trailing">${esc(trailing)}</span>` : ''}
    ${icon('chevron_right', 24, 'chev')}
  </button>`;
}

function segmented({ name, options, value, action }) {
  return `<div class="segmented" role="group">
    ${options.map((option) => `<button type="button" class="seg-option ${option.value === value ? 'selected' : ''}"
      data-action="${esc(action)}" data-value="${esc(option.value)}"
      aria-pressed="${option.value === value ? 'true' : 'false'}">${esc(option.label)}</button>`).join('')}
  </div>`;
}

function settingSlider({ title, valueLabel, setting, min, max, step, value, iconName = null, action = 'slider-input' }) {
  return `<div class="slider-block">
    <div class="slider-head">
      ${iconName ? icon(iconName, 22) : ''}
      <span class="slider-title">${esc(title)}</span>
      <span class="slider-value" id="slider-val-${esc(setting)}">${esc(valueLabel)}</span>
    </div>
    <input type="range" min="${min}" max="${max}" step="${step}" value="${value}"
      data-slider="${esc(setting)}" aria-label="${esc(title)}">
  </div>`;
}

function field({ id = '', label, value = '', placeholder = '', bind = '', type = 'text', multiline = false, supporting = '', attrs = '', action = '' }) {
  const inputAttrs = `id="${esc(id)}" class="field" ${bind ? `data-bind="${esc(bind)}"` : ''}
    ${action ? `data-action="${esc(action)}"` : ''} ${attrs}
    ${multiline ? '' : `type="${esc(type)}"`} placeholder="${esc(placeholder)}"
    ${multiline ? '' : `value="${esc(value)}"`} aria-label="${esc(label)}"`;
  return `<div class="field-wrap">
    ${label ? `<label class="field-label" ${id ? `for="${esc(id)}"` : ''}>${esc(label)}</label>` : ''}
    ${multiline ? `<textarea ${inputAttrs}>${esc(value)}</textarea>` : `<input ${inputAttrs}>`}
    ${supporting ? `<div class="field-support">${esc(supporting)}</div>` : ''}
  </div>`;
}

function resultCard() {
  if (!state.statusMessage) return '';
  return `<section class="section" role="status">
    <p class="body-large" style="color:var(--on-surface-variant)">${esc(state.statusMessage)}</p>
    <div style="height:12px"></div>
    ${bigButton({ label: 'Dismiss', action: 'dismiss-result', style: 'surface' })}
  </section>`;
}

function switchStatusIndicator({ connected, sourceLabel, lastInputLabel = null }) {
  return `<div class="switch-status">
    <span class="dot ${connected ? 'connected' : ''}" aria-hidden="true"></span>
    <span>${esc(connected ? 'Switch connected' : 'Switch not detected')} · ${esc(sourceLabel)}${lastInputLabel ? ` · ${esc(lastInputLabel)}` : ''}</span>
  </div>`;
}

function scanBarSlot() {
  return `<div data-scanbar></div>`;
}

function setResult(message) {
  state.statusMessage = message;
  render();
}

/* --------------------------- rail view --------------------------- */

function railView() {
  return `<div style="margin-bottom:8px">${logo(44)}</div>` + RAIL.map((item) => `
    <button type="button" class="rail-item" data-action="rail-nav" data-screen="${item.id}"
      ${state.current === item.id ? 'aria-current="page"' : ''}>
      ${icon(item.icon, 24)}
      <span>${esc(item.label)}</span>
    </button>`).join('');
}

/* ------------------------- generic rendering --------------------- */

function render() {
  state.epoch++;
  applySettings();
  const locked = state.current === 'login';
  document.body.classList.toggle('locked', locked);
  const showRail = !locked && TOP_LEVEL.includes(state.current);
  $('#rail').innerHTML = showRail ? railView() : '';
  $('#screen').innerHTML = screenView();
  const modalRoot = $('#modal-root');
  modalRoot.innerHTML = state.modal ? modalView() : '';
  setupScanner();
  afterRender();
}

function renderPreservingFocus() {
  const active = document.activeElement;
  let selector = null;
  let start = null;
  let end = null;
  if (active && active.dataset) {
    if (active.dataset.bind) selector = `[data-bind="${active.dataset.bind}"]`;
    else if (active.id) selector = `#${active.id}`;
  }
  try {
    if (active && typeof active.selectionStart === 'number') {
      start = active.selectionStart;
      end = active.selectionEnd;
    }
  } catch { /* not a text field */ }
  const scrollY = window.scrollY;
  render();
  try { window.scrollTo(0, scrollY); } catch { /* ignore */ }
  if (selector) {
    const el = document.querySelector(selector);
    if (el) {
      try { el.focus({ preventScroll: true }); } catch { /* ignore */ }
      if (start != null && typeof el.setSelectionRange === 'function') {
        try { el.setSelectionRange(start, end); } catch { /* ignore */ }
      }
    }
  }
}

function afterRender() {
  for (const hook of AFTER_RENDER) {
    try { hook(); } catch (err) { console.error(err); }
  }
}

function screenView() {
  switch (state.current) {
    case 'onboarding': return screenOnboarding();
    case 'dashboard': return screenDashboard();
    case 'settings': return screenSettingsHub();
    case 'scan_control': return screenScanControl();
    case 'scan_speed': return screenScanSpeed();
    case 'switch_config': return screenSwitchConfig();
    case 'accessibility_setup': return screenAccessibilitySetup();
    case 'appearance': return screenAppearance();
    case 'help': return screenHelp();
    case 'about': return screenAbout();
    case 'login': return screenLogin();
    case 'pin_setup': return screenPinSetup();
    case 'profile': return screenProfile();
    case 'calls': return screenCalls();
    case 'messages': return screenMessages();
    case 'media': return screenMedia();
    case 'smarthome': return screenSmartHome();
    case 'emergency': return screenEmergency();
    default: return screenDashboard();
  }
}

function modalView() {
  const m = state.modal;
  if (!m) return '';
  switch (m.type) {
    case 'dialog': return dialogView(m);
    case 'dial': return dialDialogView(m);
    case 'keyboard': return keyboardDialogView(m);
    case 'smart-device': return smartDeviceDialogView(m);
    case 'smart-preset': return smartPresetDialogView(m);
    case 'demo-track': return demoTrackDialogView(m);
    case 'contact-pick': return contactPickDialogView(m);
    default: return '';
  }
}

function dialogOptionList(options, destructiveIndex, onSelectAction = 'dialog-select') {
  return `<div class="dialog-actions">
    ${options.map((option, i) => `<button type="button" class="dialog-option ${i === destructiveIndex ? 'destructive' : ''}"
      data-scan data-action="${esc(onSelectAction)}" data-index="${i}">
      <span class="grow">${esc(option)}</span>
    </button>`).join('')}
  </div>`;
}

function dialogView(m) {
  return `<div class="backdrop" data-action="backdrop-dismiss">
    <div class="dialog" role="dialog" aria-modal="true" aria-labelledby="dialog-title">
      <h2 id="dialog-title">${esc(m.title)}</h2>
      <p class="dialog-msg">${esc(m.message)}</p>
      ${scanBarSlot()}
      ${dialogOptionList(m.options, m.destructiveIndex == null ? null : m.destructiveIndex)}
    </div>
  </div>`;
}

/* ------------------------ interaction layer --------------------- */

const ACTIONS = Object.create(null);
const BINDINGS = Object.create(null);
const SLIDERS = Object.create(null);
const AFTER_RENDER = [];

function registerActions(map) { Object.assign(ACTIONS, map); }
function registerBinding(name, setter) { BINDINGS[name] = setter; }
function registerSlider(name, spec) { SLIDERS[name] = spec; }
function addAfterRender(fn) { AFTER_RENDER.push(fn); }

function openDialog(config) {
  openModal(Object.assign({ type: 'dialog', scanEnabled: true }, config));
}

function handleAction(action, data, el) {
  data = data || {};
  switch (action) {
    case 'back':
      if (state.current === 'pin_setup' && ACTIONS['pin-cancel']) ACTIONS['pin-cancel']();
      else goBack();
      return;
    case 'rail-nav':
      railNavigate(data.screen);
      return;
    case 'scanbar-pause':
      scannerTogglePause();
      return;
    case 'scanbar-restart':
      scannerReset();
      return;
    case 'scanbar-read':
      scannerReadAloud();
      return;
    case 'dismiss-result':
      state.statusMessage = null;
      render();
      return;
    case 'dialog-select': {
      const m = state.modal;
      if (!m) return;
      const idx = Number(data.index);
      const before = state.epoch;
      state.modal = null;
      if (typeof m.onSelect === 'function') m.onSelect(idx, m);
      else render();
      if (state.epoch === before) render();
      return;
    }
    case 'backdrop-dismiss':
      dismissModal();
      return;
    default:
      break;
  }
  const fn = ACTIONS[action];
  if (fn) fn(data, el);
}

document.addEventListener('click', (event) => {
  const target = event.target;
  if (!target || !target.closest) return;
  const el = target.closest('[data-action]');
  if (!el) return;
  if (el.disabled || el.getAttribute('aria-disabled') === 'true') return;
  const action = el.getAttribute('data-action');
  if (action === 'backdrop-dismiss') {
    // Only a click on the dimmed backdrop itself closes the dialog.
    if (event.target !== el) return;
    dismissModal();
    return;
  }
  handleAction(action, Object.assign({}, el.dataset), el);
});

document.addEventListener('input', (event) => {
  const t = event.target;
  if (!t) return;
  if (t.matches && t.matches('input[type="range"][data-slider]')) {
    const spec = SLIDERS[t.dataset.slider];
    if (spec && typeof spec.format === 'function') {
      const label = document.getElementById(`slider-val-${t.dataset.slider}`);
      if (label) label.textContent = spec.format(Number(t.value));
    }
    return;
  }
  if (t.dataset && t.dataset.bind) {
    const setter = BINDINGS[t.dataset.bind];
    if (setter) {
      setter(t.value);
      renderPreservingFocus();
    }
  }
});

document.addEventListener('change', (event) => {
  const t = event.target;
  if (!t || !t.matches) return;
  if (t.matches('input[type="range"][data-slider]')) {
    const spec = SLIDERS[t.dataset.slider];
    if (spec && typeof spec.commit === 'function') {
      const before = state.epoch;
      spec.commit(Number(t.value));
      if (state.epoch === before) render();
    }
  }
});

/* --------------------------- boot -------------------------------- */

function boot() {
  applySettings();
  resetScreenTransientState('login');
  render();
}

document.addEventListener('DOMContentLoaded', boot);

if (window.matchMedia) {
  try {
    const mq = window.matchMedia('(prefers-color-scheme: dark)');
    const onChange = () => { applySettings(); if (settings.themeMode === 'SYSTEM') render(true); };
    if (mq.addEventListener) mq.addEventListener('change', onChange);
    else if (mq.addListener) mq.addListener(onChange);
  } catch { /* ignore */ }
}
