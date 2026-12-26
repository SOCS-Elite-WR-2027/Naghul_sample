'use strict';

/* ============================================================
   SwitchControl – browser working model
   A UI demonstration of the Android app's single-switch flow.
   No network, no telephony and no real smart-home connection.
   ============================================================ */

/* ----------------------------- data ----------------------------- */

const RAIL = [
  { id: 'dashboard', label: 'Home', icon: '⌂' },
  { id: 'calls', label: 'Calls', icon: '☎' },
  { id: 'messages', label: 'Messages', icon: '✉' },
  { id: 'media', label: 'Media', icon: '▶' },
  { id: 'smarthome', label: 'Smart home', icon: '⌂' },
  { id: 'settings', label: 'Settings', icon: '⚙' }
];

const FEATURES = [
  { screen: 'calls', icon: '☎', title: 'Phone calls', sub: 'Call a contact or emergency number' },
  { screen: 'messages', icon: '✉', title: 'Messages', sub: 'Preset and custom text messages' },
  { screen: 'media', icon: '▶', title: 'Media control', sub: 'Play, pause, next, volume' },
  { screen: 'smarthome', icon: '⌂', title: 'Smart home', sub: 'Lights, fans, climate and plugs' },
  { screen: 'emergency', icon: '!', title: 'Emergency', sub: 'Call for help with confirmation' },
  { screen: 'settings', icon: '⚙', title: 'Settings', sub: 'Input, scanning and accessibility' }
];

const PHRASE_GROUPS = {
  Greetings: ['Hello.', 'Good morning.', 'Thank you.', 'Goodbye.'],
  Help: ['I need help.', 'Please call me.', "I don't understand.", 'Can you help me?'],
  Emergency: ['I need medical help.', 'Call 112.', 'I am not safe.'],
  'Daily needs': ['I am hungry.', 'I am thirsty.', 'I need the toilet.', 'I am tired.', 'Please turn off the light.']
};

const VOCAB = [
  'hello', 'help', 'please', 'thanks', 'thank', 'you', 'call', 'need', 'want',
  'water', 'food', 'hungry', 'thirsty', 'tired', 'toilet', 'light', 'home',
  'morning', 'afternoon', 'evening', 'good', 'bad', 'yes', 'no', 'maybe',
  'mother', 'father', 'friend', 'carer', 'doctor', 'nurse', 'medicine',
  'pain', 'safe', 'unsafe', 'emergency', 'message', 'phone', 'today',
  'tomorrow', 'now', 'later', 'more', 'less', 'stop', 'start', 'open',
  'close', 'turn', 'can', 'could', 'would', 'should', 'will', 'am', 'is',
  'are', 'not', 'the', 'and'
].filter((v, i, a) => a.indexOf(v) === i).sort();

const SENTENCES = [
  'Hello, how are you?',
  'I need help, please.',
  'Please call me.',
  'Thank you very much.',
  'I would like some water.',
  'I am not feeling well.'
];

const CONTACTS = [
  { name: 'Sam Carter', number: '+1 555 010 0101' },
  { name: 'Care team', number: '+1 555 010 0202' },
  { name: 'Jordan Lee', number: '+1 555 010 0303' },
  { name: 'Emergency contact', number: '+1 555 010 0999' }
];

const EMERGENCY_MESSAGES = [
  'I need help. This is an emergency. Please call me.',
  'I have fallen and cannot get up. Please come.',
  'I am not feeling well. Please check on me.'
];

const SEED_CONVERSATIONS = [
  {
    address: '+1 555 010 0101', name: 'Sam (demo)',
    messages: [
      { body: 'Hi! Are you free for lunch?', fromMe: false },
      { body: 'I can come by at noon.', fromMe: true }
    ]
  },
  {
    address: '+1 555 010 0202', name: 'Care team (demo)',
    messages: [{ body: 'Your appointment is confirmed for Friday.', fromMe: false }]
  },
  {
    address: '+1 555 010 0303', name: 'Jordan (demo)',
    messages: [{ body: 'Thanks for your help yesterday!', fromMe: false }]
  }
];

const SEED_DEVICES = [
  { id: 'light.living', name: 'Living room light', type: 'light', on: true, brightness: 70 },
  { id: 'light.bedroom', name: 'Bedroom light', type: 'light', on: false, brightness: 40 },
  { id: 'fan.ceiling', name: 'Ceiling fan', type: 'fan', on: false, speed: 30 },
  { id: 'climate.ac', name: 'Air conditioner', type: 'climate', on: false, temperature: 24 },
  { id: 'switch.plug', name: 'Smart plug', type: 'switch', on: true }
];

const TRACKS = [
  { title: 'Morning Light', artist: 'Demo artist', duration: 180 },
  { title: 'Quiet Path', artist: 'Demo artist', duration: 210 },
  { title: 'Evening Song', artist: 'Demo artist', duration: 165 }
];

const PRESETS = [
  { id: 'evening', label: 'Evening', description: 'Lights on, fan on', actions: { light: true, fan: true } },
  { id: 'away', label: 'Away', description: 'Everything off', actions: { light: false, fan: false, climate: false, switch: false } },
  { id: 'comfort', label: 'Comfort', description: 'Fan on, climate on', actions: { fan: true, climate: true } }
];

/* --------------------------- settings --------------------------- */

const SETTINGS_KEY = 'switchcontrol.webmodel.settings.v1';

const DEFAULTS = {
  theme: 'system',
  fontScale: 1,
  buttonScale: 1,
  highContrast: false,
  reducedMotion: false,
  scanIntervalMs: 2000,
  autoMode: true,
  switchKey: 'Space',
  direction: 'Forward',
  sound: true,
  audioGuidance: false,
  speechRate: 1,
  speechVolume: 1,
  displayName: '',
  customPhrases: [],
  favoritePhrases: [],
  pinSalt: '',
  pinHash: '',
  emergencyContactName: '',
  emergencyContactNumber: ''
};

function loadSettings() {
  try {
    const raw = JSON.parse(localStorage.getItem(SETTINGS_KEY) || '{}');
    const merged = Object.assign({}, DEFAULTS, raw);
    if (!Array.isArray(merged.customPhrases)) merged.customPhrases = [];
    if (!Array.isArray(merged.favoritePhrases)) merged.favoritePhrases = [];
    return merged;
  } catch {
    return Object.assign({}, DEFAULTS);
  }
}

let settings = loadSettings();

function saveSettings() {
  try { localStorage.setItem(SETTINGS_KEY, JSON.stringify(settings)); } catch { /* private mode */ }
}

function applySettings() {
  const systemDark = window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches;
  const dark = settings.theme === 'dark' || (settings.theme === 'system' && systemDark);
  document.body.classList.toggle('dark', dark);
  document.body.classList.toggle('high-contrast', settings.highContrast);
  document.body.classList.toggle('reduced-motion', settings.reducedMotion);
  document.documentElement.style.setProperty('--font-scale', String(settings.fontScale));
  document.documentElement.style.setProperty('--control-scale', String(settings.buttonScale));
  restartScanTimer();
}

/* ---------------------------- state ---------------------------- */

let current = 'dashboard';
let modal = null;
let statusMessage = null;
let conversationAddress = '';

let messageText = 'Hello.';
let recipient = { number: '', name: '' };
let demoMode = true;
let conversations = clone(SEED_CONVERSATIONS);
let phraseQuery = '';

let unlocked = false;
let loginPin = '';
let loginError = '';

let devices = clone(SEED_DEVICES);
let dialNumber = '';

const media = { track: 0, playing: false, position: 0, volume: 6, maxVolume: 15, muted: false };
let mediaTimer = null;

let call = { state: 'idle', name: '', number: '', message: '' };

/* --------------------------- helpers --------------------------- */

const $ = (sel) => document.querySelector(sel);

function clone(value) { return JSON.parse(JSON.stringify(value)); }

function esc(value) {
  return String(value ?? '').replace(/[&<>"']/g, (c) => ({
    '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
  }[c]));
}

function initials(name) {
  const parts = String(name || '').trim().split(/[\s,._-]+/).filter(Boolean).slice(0, 2);
  let out = parts.map((p) => (p[0] || '').toUpperCase()).join('');
  if (!/[A-Z]/.test(out)) out = '#';
  return out;
}

function formatSeconds(ms) {
  return ms % 1000 === 0 ? `${ms / 1000} s` : (ms / 1000).toFixed(1) + ' s';
}

function formatDuration(seconds) {
  const s = Math.max(0, Math.floor(seconds));
  return `${Math.floor(s / 60)}:${String(s % 60).padStart(2, '0')}`;
}

function settingLabel(key) {
  switch (key) {
    case 'fontScale': return `${Math.round(settings.fontScale * 100)}%`;
    case 'buttonScale': return `${Math.round(settings.buttonScale * 100)}%`;
    case 'scanIntervalMs': return formatSeconds(settings.scanIntervalMs);
    case 'speechRate': return `${settings.speechRate.toFixed(1)}×`;
    case 'speechVolume': return `${Math.round(settings.speechVolume * 100)}%`;
    default: return String(settings[key] ?? '');
  }
}

/* ------------------------- local PIN lock ----------------------- */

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
  return (hash >>> 0).toString(16);
}

async function hashPin(pin, salt) {
  const input = `${salt}:${pin}`;
  if (window.crypto && crypto.subtle && window.TextEncoder) {
    try {
      const digest = await crypto.subtle.digest('SHA-256', new TextEncoder().encode(input));
      return Array.from(new Uint8Array(digest)).map((b) => b.toString(16).padStart(2, '0')).join('');
    } catch { /* fall through */ }
  }
  return fallbackHash(input);
}

function isValidPin(pin) {
  return /^\d{4,8}$/.test(pin);
}

/* --------------------------- feedback --------------------------- */

let audioContext = null;

function beep(frequency, duration) {
  if (!settings.sound) return;
  try {
    audioContext = audioContext || new (window.AudioContext || window.webkitAudioContext)();
    const osc = audioContext.createOscillator();
    const gain = audioContext.createGain();
    osc.frequency.value = frequency;
    gain.gain.value = 0.04;
    osc.connect(gain);
    gain.connect(audioContext.destination);
    osc.start();
    osc.stop(audioContext.currentTime + duration);
  } catch { /* no audio available */ }
}

function speak(text) {
  if (!('speechSynthesis' in window) || !text) return;
  try {
    const utterance = new SpeechSynthesisUtterance(text);
    utterance.rate = settings.speechRate;
    utterance.volume = settings.speechVolume;
    window.speechSynthesis.cancel();
    window.speechSynthesis.speak(utterance);
  } catch { /* speech unsupported */ }
}

/* --------------------------- scanner --------------------------- */

const scanner = { items: [], index: 0, timer: null, paused: false };

function scanStep() { return settings.direction === 'Backward' ? -1 : 1; }

function scanContainer() {
  return modal ? document.querySelector('#modal-root .modal') : document.getElementById('screen');
}

function setupScanner() {
  clearInterval(scanner.timer);
  scanner.timer = null;
  const container = scanContainer();
  scanner.items = container ? Array.from(container.querySelectorAll('[data-scan]')) : [];
  scanner.index = 0;
  paintScan();
  restartScanTimer();
}

function restartScanTimer() {
  clearInterval(scanner.timer);
  scanner.timer = null;
  if (!settings.autoMode || scanner.paused || !scanner.items.length) return;
  scanner.timer = setInterval(() => advance(scanStep()), settings.scanIntervalMs);
}

function advance(step) {
  if (scanner.paused || !scanner.items.length) return;
  const n = scanner.items.length;
  scanner.index = (scanner.index + step + n) % n;
  paintScan();
  beep(660, 0.04);
}

function labelOf(el) {
  if (!el) return '';
  const own = el.dataset.label || el.getAttribute('aria-label');
  if (own) return own;
  return el.textContent.trim().replace(/\s+/g, ' ').slice(0, 70);
}

function paintScan() {
  scanner.items.forEach((el, i) => {
    el.classList.toggle('scan-active', !scanner.paused && i === scanner.index);
  });
  const el = scanner.items[scanner.index];
  const label = labelOf(el);
  $('#scan-label').textContent = scanner.paused
    ? 'Scanning paused'
    : scanner.items.length ? label : 'Nothing to scan';
  $('#scan-sub').textContent = scanner.items.length
    ? `${scanner.index + 1} of ${scanner.items.length} · ${formatSeconds(settings.scanIntervalMs)} · ${settings.autoMode ? 'automatic' : 'manual'} · ${settings.direction}`
    : 'No options on this screen.';
  $('#scan-progress').style.width = scanner.items.length
    ? `${((scanner.index + 1) / scanner.items.length) * 100}%` : '0%';
  $('#scan-pause').textContent = scanner.paused ? 'Resume' : 'Pause';
  const dot = $('#scan-dot');
  dot.className = 'dot' + (scanner.paused ? ' paused' : scanner.items.length ? ' active' : '');
  if (!scanner.paused && settings.audioGuidance && el) speak(label);
}

function activateHighlighted() {
  const el = scanner.items[scanner.index];
  if (el) { beep(880, 0.06); el.click(); }
}

/* ------------------------- switch input ------------------------- */

function isTyping(target) {
  if (!target || !target.closest) return false;
  const el = target.closest('input, textarea, select, [contenteditable="true"]');
  if (!el) return false;
  if (el.tagName === 'INPUT') {
    const type = (el.type || 'text').toLowerCase();
    return !['range', 'checkbox', 'radio', 'button', 'submit'].includes(type);
  }
  return true;
}

function isSwitchKey(event) {
  if (settings.switchKey === 'Enter') return event.code === 'Enter' || event.code === 'NumpadEnter';
  return event.code === 'Space';
}

let pressStartedAt = 0;

document.addEventListener('keydown', (event) => {
  if (isTyping(event.target)) return;
  if (event.code === 'ArrowRight') { event.preventDefault(); advance(1); return; }
  if (event.code === 'ArrowLeft') { event.preventDefault(); advance(-1); return; }
  if (!isSwitchKey(event)) return;
  event.preventDefault();
  if (event.repeat) return;
  pressStartedAt = Date.now();
});

document.addEventListener('keyup', (event) => {
  if (isTyping(event.target)) return;
  if (!isSwitchKey(event)) return;
  event.preventDefault();
  const held = Date.now() - pressStartedAt;
  if (scanner.paused) {
    scanner.paused = false;
    paintScan();
    restartScanTimer();
    return;
  }
  if (settings.autoMode || held >= 700) activateHighlighted();
  else advance(scanStep());
});

/* --------------------------- routing --------------------------- */

function go(screen) {
  current = screen;
  modal = null;
  statusMessage = null;
  render();
}

function render(keepScan = false) {
  const previousCount = scanner.items.length;
  const previousIndex = scanner.index;

  document.body.classList.toggle('locked', current === 'login');
  $('#rail').innerHTML = current === 'login' ? '' : railView();
  $('#screen').innerHTML = `${statusBanner()}${backButton()}${screenView()}`;
  $('#modal-root').innerHTML = modal ? modalView() : '';

  setupScanner();
  if (keepScan && scanner.items.length === previousCount) {
    scanner.index = previousIndex;
    paintScan();
  }
  updateMediaTimer();
  updateWindowHint();
}

function railView() {
  return RAIL.map((d) => `
    <button class="rail-item" data-action="nav" data-screen="${d.id}"
      ${current === d.id ? 'aria-current="page"' : ''}>
      <span class="rail-icon" aria-hidden="true">${d.icon}</span>${esc(d.label)}
    </button>`).join('');
}

function screenView() {
  switch (current) {
    case 'calls': return screenCalls();
    case 'messages': return screenMessages();
    case 'media': return screenMedia();
    case 'smarthome': return screenSmartHome();
    case 'emergency': return screenEmergency();
    case 'settings': return screenSettings();
    case 'profile': return screenProfile();
    case 'login': return screenLogin();
    case 'conversation': return screenConversation(conversationAddress);
    default: return screenDashboard();
  }
}

/**
 * Way back from any sub-screen. The side rail already navigates on wide
 * windows, but on a phone the dashboard is the hub and needs an explicit
 * return control (also usable with one switch).
 */
function backButton() {
  if (['dashboard', 'login', 'conversation'].includes(current)) return '';
  return `<button class="ghost" style="margin-bottom:12px" data-scan
    data-action="nav" data-screen="dashboard">← Back to dashboard</button>`;
}

function statusBanner() {
  if (!statusMessage) return '';
  return `<div class="section" role="status" style="margin-bottom:12px">
    <p>${esc(statusMessage)}</p>
    <button class="ghost" data-scan data-action="dismiss-status">Dismiss</button>
  </div>`;
}

function showStatus(message) {
  statusMessage = message;
  render(true);
}

/* --------------------------- modals ---------------------------- */

function openDialog({ title, message, options, onSelect }) {
  modal = { type: 'dialog', title, message, options, onSelect };
  render();
}

function modalView() {
  if (!modal) return '';
  if (modal.type === 'keyboard') return keyboardModal();
  if (modal.type === 'dial') return dialModal();
  if (modal.type === 'pin') return pinModal();

  return `<div class="backdrop">
    <div class="modal" role="dialog" aria-modal="true" aria-labelledby="dialog-title">
      <h2 id="dialog-title">${esc(modal.title)}</h2>
      <p class="muted">${esc(modal.message)}</p>
      ${modal.options.map((option, i) => `
        <button class="btn ${i === 0 ? 'secondary' : ''} dialog-option" data-scan
          data-action="modal-option" data-index="${i}">${esc(option)}</button>`).join('')}
    </div>
  </div>`;
}

/* ------------------------- dashboard --------------------------- */

function screenDashboard() {
  return `
  <div class="stack">
    <section class="hero">
      <div>
        <div class="small">Welcome back${settings.displayName ? `, ${esc(settings.displayName)}` : ''}</div>
        <h1>Your phone, one press at a time</h1>
      </div>
      <div class="row">
        <span class="chip good">Web model active</span>
        <span class="chip">Switch: ${esc(settings.switchKey)}</span>
        <span class="chip">Scan: ${formatSeconds(settings.scanIntervalMs)}</span>
      </div>
      <div class="hero-actions">
        <button class="btn" data-scan data-action="scan-pause">
          ${scanner.paused ? 'Resume scanning' : 'Pause scanning'}
        </button>
        <button class="ghost" data-scan data-action="nav" data-screen="settings">Scan settings</button>
      </div>
    </section>

    <div class="row">
      <button class="btn secondary" style="flex:1" data-scan data-action="scan-faster">
        Faster scan · ${formatSeconds(settings.scanIntervalMs)}
      </button>
      <button class="btn secondary" style="flex:1" data-scan data-action="scan-slower">
        Slower scan · ${formatSeconds(settings.scanIntervalMs)}
      </button>
    </div>

    ${FEATURES.map((f) => `
      <button class="card" data-scan data-action="nav" data-screen="${f.screen}">
        <span class="card-icon" aria-hidden="true">${f.icon}</span>
        <span class="card-body">
          <span class="card-title">${esc(f.title)}</span>
          <span class="card-sub">${esc(f.sub)}</span>
        </span>
      </button>`).join('')}
  </div>`;
}

/* -------------------------- messages --------------------------- */

function phraseGroups() {
  const base = Object.entries(PHRASE_GROUPS).map(([label, phrases]) => ({ label, phrases: phrases.slice() }));
  const custom = (settings.customPhrases || []).filter(Boolean);
  if (custom.length) base.push({ label: 'My phrases', phrases: custom });

  const favourites = settings.favoritePhrases || [];
  const favouritePhrases = [...new Set(base.flatMap((g) => g.phrases).filter((p) => favourites.includes(p)))];
  let groups = base;
  if (favouritePhrases.length) {
    groups = [{ label: 'Favourites', phrases: favouritePhrases }].concat(
      base
        .map((g) => ({ label: g.label, phrases: g.phrases.filter((p) => !favourites.includes(p)) }))
        .filter((g) => g.phrases.length)
    );
  }

  const query = phraseQuery.trim().toLowerCase();
  if (query) {
    groups = groups
      .map((g) => ({ label: g.label, phrases: g.phrases.filter((p) => p.toLowerCase().includes(query)) }))
      .filter((g) => g.phrases.length);
  }
  return groups;
}

function screenMessages() {
  return `
  <div class="stack">
    <h1>Messages</h1>

    <button class="card" data-scan data-action="pick-contact">
      <span class="card-icon" aria-hidden="true">☎</span>
      <span class="card-body">
        <span class="card-title">Recipient</span>
        <span class="card-sub">${recipient.number
          ? esc(`${recipient.name} ${recipient.number}`.trim())
          : 'Choose from contacts or type a number'}</span>
      </span>
    </button>

    <div class="section">
      <label class="small" for="recipient-number">Phone number</label>
      <input id="recipient-number" class="field" data-bind="recipientNumber"
        value="${esc(recipient.number)}" inputmode="tel" placeholder="+1 555 010 0101">
    </div>

    <div class="section">
      <div class="section-head">
        <span class="card-icon" aria-hidden="true">✎</span>
        <div><h2>Message preview</h2><div class="section-sub">Compose with touch, keyboard or one switch</div></div>
      </div>
      <textarea class="field" data-bind="messageText" aria-label="Message">${esc(messageText)}</textarea>
      <input id="phrase-search" class="field" data-bind="phraseQuery" value="${esc(phraseQuery)}"
        placeholder="Search phrases" aria-label="Search phrases">
      <button class="btn secondary" data-scan data-action="keyboard-open">⌨ Type with keyboard</button>
    </div>

    ${phraseGroups().map((group) => `
      <div class="group-label">${esc(group.label)}</div>
      ${group.phrases.map((phrase) => `
        <button class="card" data-scan data-action="phrase" data-text="${esc(phrase)}">
          <span class="card-icon" aria-hidden="true">✉</span>
          <span class="card-body">
            <span class="card-title">${settings.favoritePhrases.includes(phrase) ? '★ ' : ''}${esc(phrase)}</span>
            <span class="card-sub">${esc(group.label)}</span>
          </span>
        </button>`).join('')}`).join('')}

    <button class="btn" data-scan data-action="send-confirm">Send message</button>
    <button class="btn secondary" data-scan data-action="demo-toggle">
      Demo messaging: ${demoMode ? 'on' : 'off'}
    </button>
    <button class="btn secondary" data-scan data-action="save-phrase">Save message as my phrase</button>
    <button class="btn secondary" data-scan data-action="clear-phrases">Clear my phrases</button>
    <button class="btn secondary" data-scan data-action="fav-toggle">
      ${settings.favoritePhrases.includes(messageText.trim()) ? 'Remove from favourites' : 'Favourite this message'}
    </button>

    <div class="group-label">Conversations</div>
    ${conversations.length ? conversations.map((conversation) => `
      <button class="card" data-scan data-action="conversation" data-address="${esc(conversation.address)}">
        <span class="card-icon" aria-hidden="true">${esc(initials(conversation.name || conversation.address))}</span>
        <span class="card-body">
          <span class="card-title">${esc(conversation.name || conversation.address)}</span>
          <span class="card-sub">${esc(conversation.messages.at(-1)?.body || '')}</span>
        </span>
      </button>`).join('')
      : '<p class="small">No conversations yet.</p>'}
  </div>`;
}

function screenConversation(address) {
  const conversation = conversations.find((c) => c.address === address);
  if (!conversation) return screenMessages();
  return `
  <div class="stack">
    <button class="ghost" data-scan data-action="nav" data-screen="messages">← Back to messages</button>
    <h1>${esc(conversation.name || conversation.address)}</h1>
    <div class="section">
      ${conversation.messages.map((m) => `
        <div class="summary-row">
          <span>${m.fromMe ? 'You' : esc(conversation.name || 'Them')}</span>
          <span>${esc(m.body)}</span>
        </div>`).join('')}
    </div>
  </div>`;
}

/* --------------------------- keyboard -------------------------- */

function currentWord(text) {
  const match = String(text).match(/[A-Za-z']+$/);
  return match ? match[0] : '';
}

function levenshtein(a, b) {
  if (a === b) return 0;
  if (!a.length) return b.length;
  if (!b.length) return a.length;
  let previous = Array.from({ length: b.length + 1 }, (_, i) => i);
  for (let i = 1; i <= a.length; i++) {
    const current = [i];
    for (let j = 1; j <= b.length; j++) {
      const cost = a[i - 1] === b[j - 1] ? 0 : 1;
      current[j] = Math.min(previous[j] + 1, current[j - 1] + 1, previous[j - 1] + cost);
    }
    previous = current;
  }
  return previous[b.length];
}

function spellingSuggestion(word) {
  const lower = word.toLowerCase();
  if (lower.length < 3 || VOCAB.includes(lower)) return null;
  let best = null;
  let bestDistance = 99;
  for (const candidate of VOCAB) {
    const distance = levenshtein(candidate, lower);
    if (distance >= 1 && distance <= 2 && distance < bestDistance) {
      best = candidate;
      bestDistance = distance;
    }
  }
  return best;
}

function wordPredictions(prefix, limit = 4) {
  const word = prefix.toLowerCase();
  if (!word) return [];
  return VOCAB.filter((v) => v.startsWith(word) && v !== word).slice(0, limit);
}

function suggestions(text, limit = 4) {
  const word = currentWord(text);
  const out = [];
  const seen = new Set();
  const push = (label, insert, kind) => {
    if (!label || seen.has(label)) return;
    seen.add(label);
    out.push({ label, insert, kind });
  };

  const fix = spellingSuggestion(word);
  if (fix) push(`Fix: ${fix}`, fix, 'spelling');
  if (!word || /\s$/.test(text)) {
    SENTENCES.forEach((sentence) => {
      if (!text.includes(sentence)) push(sentence, sentence, 'sentence');
    });
  }
  wordPredictions(word).forEach((predicted) => push(predicted, predicted, 'word'));
  return out.slice(0, limit);
}

function applySuggestion(text, suggestion) {
  if (suggestion.kind === 'sentence') {
    return text.trim() ? `${text}${suggestion.insert} ` : suggestion.insert;
  }
  const word = currentWord(text);
  return text.slice(0, text.length - word.length) + suggestion.insert + ' ';
}

function applyComposerKey(text, key, shift) {
  if (key === 'Space') return !text || /\s$/.test(text) ? text : `${text} `;
  if (key === 'Delete') return text.slice(0, -1);
  return text + (shift ? key.toUpperCase() : key);
}

function keyboardModal() {
  const letters = 'abcdefghijklmnopqrstuvwxyz'.split('');
  const actions = ['Shift', 'Space', 'Delete', 'Speak', 'Done'];
  const suggestionList = suggestions(messageText, 4);
  const slots = Array.from({ length: 4 }, (_, i) => suggestionList[i] || null);
  const shift = !!modal.shift;

  return `<div class="backdrop">
    <div class="modal" role="dialog" aria-modal="true" aria-label="Message keyboard">
      <h2>Message keyboard</h2>
      <p class="muted" style="min-height:2.4em">${esc(messageText) || 'Message is empty'}</p>

      <div class="suggestion-grid">
        ${slots.map((suggestion, i) => `
          <button class="key" data-scan data-action="kbd-suggest" data-index="${i}"
            ${suggestion ? '' : 'disabled'}>${esc(suggestion ? suggestion.label : '–')}</button>`).join('')}
      </div>

      <div class="key-grid">
        ${letters.map((letter) => `
          <button class="key" data-scan data-action="kbd-letter" data-key="${letter}">
            ${shift ? letter.toUpperCase() : letter}
          </button>`).join('')}
      </div>

      <div class="row">
        ${actions.map((action) => `
          <button class="key" style="flex:1" data-scan data-action="kbd-action" data-key="${action}">
            ${action === 'Shift' && shift ? 'SHIFT' : action}
          </button>`).join('')}
      </div>

      <p class="small">Suggestions are optional. Speak uses the browser text-to-speech engine when available.</p>
    </div>
  </div>`;
}

/* ---------------------------- calls ---------------------------- */

function callStatusCard() {
  if (call.state === 'idle') return '';
  if (call.state === 'active') {
    return `<div class="section">
      <h2>Simulated call</h2>
      <p>${esc(call.name)} · ${esc(call.number)}</p>
      <p class="small">This is a working model: no call is being placed.</p>
      <button class="btn danger" data-scan data-action="call-cancel">Cancel call</button>
    </div>`;
  }
  return `<div class="section">
    <h2>Call status</h2>
    <p>${esc(call.message)}</p>
    <button class="btn secondary" data-scan data-action="call-dismiss">Dismiss</button>
  </div>`;
}

function screenCalls() {
  return `
  <div class="stack">
    <h1>Phone calls</h1>
    ${callStatusCard()}
    <div class="group-label">Contacts</div>
    ${CONTACTS.map((contact, i) => `
      <button class="card" data-scan data-action="call-contact" data-index="${i}">
        <span class="card-icon" aria-hidden="true">${esc(initials(contact.name))}</span>
        <span class="card-body">
          <span class="card-title">${esc(contact.name)}</span>
          <span class="card-sub">${esc(contact.number)}</span>
        </span>
      </button>`).join('')}
    <button class="btn secondary" data-scan data-action="dial-open">Open dial pad</button>
    <p class="small">The web model has no telephony. Calls are simulated and clearly labelled.</p>
  </div>`;
}

function dialModal() {
  const keys = ['1', '2', '3', '4', '5', '6', '7', '8', '9', '*', '0', '#'];
  return `<div class="backdrop">
    <div class="modal" role="dialog" aria-modal="true" aria-label="Dial pad">
      <h2>Dial pad</h2>
      <p style="font-size:1.6rem;font-weight:800;min-height:1.4em">${esc(dialNumber) || 'Enter a number'}</p>
      <div class="key-grid">
        ${keys.map((key) => `<button class="key" data-scan data-action="dial-key" data-key="${key}">${key}</button>`).join('')}
      </div>
      <div class="row">
        <button class="key" style="flex:1" data-scan data-action="dial-key" data-key="del">Delete</button>
        <button class="key" style="flex:1" data-scan data-action="dial-call">Call</button>
        <button class="key" style="flex:1" data-scan data-action="modal-close">Cancel</button>
      </div>
    </div>
  </div>`;
}

/* --------------------------- PIN modals ------------------------ */

function pinModal() {
  const m = modal;
  const extra = m.stage === 'enter' ? 'Continue' : 'Save PIN';
  return `<div class="backdrop">
    <div class="modal" role="dialog" aria-modal="true" aria-label="Set PIN">
      <h2>${m.stage === 'enter' ? 'Choose a PIN' : 'Confirm your PIN'}</h2>
      <p class="small">4 to 8 digits. Asked for at launch to unlock the app.</p>
      <p style="font-size:1.5rem;letter-spacing:.3em;min-height:1.4em">${'•'.repeat(m.pin.length) || 'Enter PIN'}</p>
      ${m.error ? `<p class="chip bad">${esc(m.error)}</p>` : ''}
      <div class="key-grid">
        ${[...'1234567890'].map((key) => `<button class="key" data-scan data-action="pin-modal-digit" data-key="${key}">${key}</button>`).join('')}
      </div>
      <div class="row">
        <button class="key" style="flex:1" data-scan data-action="pin-modal-delete">Delete</button>
        <button class="key" style="flex:1" data-scan data-action="pin-modal-next">${extra}</button>
        <button class="key" style="flex:1" data-scan data-action="modal-close">Cancel</button>
      </div>
      <p class="small">A local convenience lock, not encryption. Only a salted hash is stored.</p>
    </div>
  </div>`;
}

async function unlockWithPin() {
  if (!isValidPin(loginPin)) {
    loginError = 'Use 4 to 8 digits.';
    render(true);
    return;
  }
  const hash = await hashPin(loginPin, settings.pinSalt);
  if (hash === settings.pinHash) {
    unlocked = true;
    loginPin = '';
    loginError = '';
    go('dashboard');
  } else {
    loginError = 'That PIN is not correct.';
    loginPin = '';
    render(true);
  }
}

async function advancePinSetup() {
  if (!modal || modal.type !== 'pin') return;
  if (!isValidPin(modal.pin)) {
    modal.error = 'Use 4 to 8 digits.';
    render(true);
    return;
  }
  if (modal.stage === 'enter') {
    modal.first = modal.pin;
    modal.pin = '';
    modal.stage = 'confirm';
    modal.error = '';
    render(true);
    return;
  }
  if (modal.pin !== modal.first) {
    modal.error = 'The PINs do not match. Start again.';
    modal.stage = 'enter';
    modal.first = '';
    modal.pin = '';
    render(true);
    return;
  }
  const salt = newSalt();
  const hash = await hashPin(modal.pin, salt);
  settings.pinSalt = salt;
  settings.pinHash = hash;
  saveSettings();
  unlocked = true;
  modal = null;
  showStatus('PIN saved. It will be asked for at launch.');
}

/* ------------------------- smart home -------------------------- */

function typeLabel(type) {
  return { light: 'Light', fan: 'Fan', climate: 'Climate', switch: 'Plug' }[type] || 'Device';
}

function deviceState(device) {
  const state = device.on ? 'On' : 'Off';
  if (device.type === 'light') return `${state} · ${device.brightness}% light`;
  if (device.type === 'fan') return `${state} · ${device.speed}% speed`;
  if (device.type === 'climate') return `${state} · ${device.temperature}°C`;
  return state;
}

function screenSmartHome() {
  const groups = {};
  devices.forEach((device) => {
    (groups[typeLabel(device.type)] = groups[typeLabel(device.type)] || []).push(device);
  });
  return `
  <div class="stack">
    <h1>Smart home</h1>
    <div class="row">
      <span class="chip good">Simulated devices</span>
      <span class="chip">${devices.filter((d) => d.on).length} on</span>
    </div>
    ${Object.entries(groups).map(([label, list]) => `
      <div class="group-label">${esc(label)}</div>
      ${list.map((device) => `
        <button class="card" data-scan data-action="device-open" data-id="${esc(device.id)}">
          <span class="card-icon" aria-hidden="true">${device.type === 'light' ? '☀' : device.type === 'fan' ? '✳' : device.type === 'climate' ? '❄' : '⏻'}</span>
          <span class="card-body">
            <span class="card-title">${esc(device.name)}</span>
            <span class="card-sub">Simulated · ${esc(deviceState(device))}</span>
          </span>
        </button>`).join('')}`).join('')}
    <div class="group-label">Automation presets</div>
    ${PRESETS.map((preset) => `
      <button class="card" data-scan data-action="preset" data-id="${preset.id}">
        <span class="card-icon" aria-hidden="true">⚡</span>
        <span class="card-body">
          <span class="card-title">${esc(preset.label)}</span>
          <span class="card-sub">${esc(preset.description)}</span>
        </span>
      </button>`).join('')}
  </div>`;
}

/* ---------------------------- media ---------------------------- */

function screenMedia() {
  const track = TRACKS[media.track];
  return `
  <div class="stack">
    <h1>Media control</h1>
    <div class="section">
      <div class="media-art" aria-hidden="true">♪</div>
      <h2>${esc(track.title)}</h2>
      <p class="small">${esc(track.artist)} · demo playback (no audio)</p>
      <div class="progress" aria-hidden="true"><div id="media-progress" style="width:${(media.position / track.duration) * 100}%"></div></div>
      <p class="small" id="media-time">${formatDuration(media.position)} / ${formatDuration(track.duration)}${media.playing ? ' · playing' : ' · paused'}</p>
    </div>

    <button class="btn" data-scan data-action="media-play">${media.playing ? 'Pause' : 'Play'}</button>
    <button class="btn secondary" data-scan data-action="media-prev">Previous track</button>
    <button class="btn secondary" data-scan data-action="media-next">Next track</button>

    <div class="section">
      <h2>Volume</h2>
      <div class="progress" aria-hidden="true"><div style="width:${(media.volume / media.maxVolume) * 100}%"></div></div>
      <p class="small">${media.volume} of ${media.maxVolume}${media.muted ? ' · muted' : ''}</p>
    </div>
    <button class="btn secondary" data-scan data-action="media-vol-up">Volume up</button>
    <button class="btn secondary" data-scan data-action="media-vol-down">Volume down</button>
    <button class="btn secondary" data-scan data-action="media-mute">${media.muted ? 'Unmute' : 'Mute'}</button>
    <p class="small">The demo player simulates progress. On Android the real controls are media keys sent to the active media session.</p>
  </div>`;
}

function updateMediaTimer() {
  clearInterval(mediaTimer);
  mediaTimer = null;
  if (current !== 'media' || !media.playing) return;
  mediaTimer = setInterval(() => {
    const track = TRACKS[media.track];
    media.position += 1;
    if (media.position >= track.duration) {
      media.position = 0;
      media.track = (media.track + 1) % TRACKS.length;
      render(true);
      return;
    }
    const progress = document.getElementById('media-progress');
    const time = document.getElementById('media-time');
    if (progress) progress.style.width = `${(media.position / track.duration) * 100}%`;
    if (time) {
      time.textContent = `${formatDuration(media.position)} / ${formatDuration(track.duration)} · playing`;
    }
  }, 1000);
}

/* -------------------------- emergency -------------------------- */

function screenEmergency() {
  const hasContact = !!settings.emergencyContactNumber.trim();
  return `
  <div class="stack">
    <h1>Emergency</h1>
    <div class="section">
      <h2>Deliberate by design</h2>
      <p class="small">Every action asks first, and Cancel is always the first option.</p>
    </div>

    <button class="btn ${hasContact ? 'danger' : ''}" data-scan data-action="emergency-call">
      ${hasContact ? `Call ${esc(settings.emergencyContactName || 'emergency contact')}` : 'Set emergency contact'}
    </button>

    <div class="section">
      <label class="small" for="em-name">Contact name</label>
      <input id="em-name" class="field" data-bind="setting:emergencyContactName"
        value="${esc(settings.emergencyContactName)}" placeholder="Name">
      <label class="small" for="em-number">Phone number</label>
      <input id="em-number" class="field" data-bind="setting:emergencyContactNumber"
        value="${esc(settings.emergencyContactNumber)}" inputmode="tel" placeholder="+1 555 010 0999">
    </div>

    <div class="section">
      <div class="section-head">
        <span class="card-icon" aria-hidden="true">✉</span>
        <div><h2>Message preview</h2><div class="section-sub">Predefined emergency message</div></div>
      </div>
      <p>${esc(EMERGENCY_MESSAGES[emergencyIndex])}</p>
      <button class="btn secondary" data-scan data-action="emergency-cycle">Change message</button>
      <button class="btn" data-scan data-action="emergency-send">Send emergency message</button>
    </div>

    <button class="btn secondary" data-scan data-action="emergency-practice">
      Practice mode: ${practiceMode ? 'on' : 'off'}
    </button>

    ${practiceMode && call.state === 'active' ? `
      <div class="section">
        <h2>Practice call</h2>
        <p>Simulated call to ${esc(call.name || call.number)}. Nothing is dialled.</p>
        <button class="btn danger" data-scan data-action="call-cancel">Cancel simulated call</button>
      </div>` : ''}

    <p class="small">For public emergencies use your phone's emergency dialer. The web model never contacts anyone, and practice mode stays on this device.</p>
  </div>`;
}

/* --------------------------- settings -------------------------- */

function toggleRow({ action, key, title, description, checked }) {
  return `<button class="toggle-row" data-scan data-action="${action}" ${key ? `data-key="${key}"` : ''}>
    <span class="card-body">
      <span class="card-title">${esc(title)}</span>
      <span class="card-sub">${esc(description)}</span>
    </span>
    <span class="switch-track ${checked ? 'on' : ''}" aria-hidden="true"></span>
  </button>`;
}

function screenSettings() {
  return `
  <div class="stack">
    <h1>Settings</h1>

    <div class="section">
      <div class="section-head"><span class="card-icon">Aa</span><div><h2>Theme</h2><div class="section-sub">Light and dark follow the system by default</div></div></div>
      <div class="row">
        ${['system', 'light', 'dark'].map((theme) => `
          <button class="ghost" data-scan data-action="set-theme" data-theme="${theme}"
            aria-pressed="${settings.theme === theme}">
            ${theme[0].toUpperCase() + theme.slice(1)}${settings.theme === theme ? ' ✓' : ''}
          </button>`).join('')}
      </div>
    </div>

    <div class="section">
      <div class="section-head"><span class="card-icon">Aa</span><div><h2>Text & controls</h2></div></div>
      <label class="small" for="font-scale">Text size <span data-label-for="fontScale">${settingLabel('fontScale')}</span></label>
      <input id="font-scale" type="range" min="0.85" max="1.6" step="0.05"
        value="${settings.fontScale}" data-bind="setting:fontScale">
      <label class="small" for="button-scale">Button size <span data-label-for="buttonScale">${settingLabel('buttonScale')}</span></label>
      <input id="button-scale" type="range" min="0.85" max="1.4" step="0.05"
        value="${settings.buttonScale}" data-bind="setting:buttonScale">
    </div>

    <div class="section">
      <div class="section-head"><span class="card-icon">◐</span><div><h2>Accessibility</h2></div></div>
      ${toggleRow({ action: 'toggle-setting', key: 'highContrast', title: 'High contrast', description: 'Pure black and white with strong yellow focus', checked: settings.highContrast })}
      ${toggleRow({ action: 'toggle-setting', key: 'reducedMotion', title: 'Reduce motion', description: 'Removes transitions and animations', checked: settings.reducedMotion })}
    </div>

    <div class="section">
      <div class="section-head"><span class="card-icon">⌨</span><div><h2>Switch & scanning</h2></div></div>
      ${toggleRow({ action: 'toggle-setting', key: 'switchKey', title: 'Switch key', description: settings.switchKey, checked: settings.switchKey === 'Enter' })}
      ${toggleRow({ action: 'toggle-setting', key: 'autoMode', title: 'Automatic scanning', description: settings.autoMode ? 'The highlight moves by itself' : 'Press the switch to move the highlight', checked: settings.autoMode })}
      ${toggleRow({ action: 'toggle-setting', key: 'direction', title: 'Scan direction', description: settings.direction, checked: settings.direction === 'Backward' })}
      <label class="small" for="scan-interval">Scan speed <span data-label-for="scanIntervalMs">${settingLabel('scanIntervalMs')}</span></label>
      <input id="scan-interval" type="range" min="500" max="10000" step="500"
        value="${settings.scanIntervalMs}" data-bind="setting:scanIntervalMs">
    </div>

    <div class="section">
      <div class="section-head"><span class="card-icon">🔊</span><div><h2>Voice feedback</h2></div></div>
      ${toggleRow({ action: 'toggle-setting', key: 'audioGuidance', title: 'Speak highlighted options', description: 'Uses the browser text-to-speech engine when available', checked: settings.audioGuidance })}
      ${toggleRow({ action: 'toggle-setting', key: 'sound', title: 'Sound feedback', description: 'Short tone when the highlight moves', checked: settings.sound })}
      <label class="small" for="speech-rate">Speaking speed <span data-label-for="speechRate">${settingLabel('speechRate')}</span></label>
      <input id="speech-rate" type="range" min="0.5" max="2" step="0.1"
        value="${settings.speechRate}" data-bind="setting:speechRate">
      <label class="small" for="speech-volume">Speech volume <span data-label-for="speechVolume">${settingLabel('speechVolume')}</span></label>
      <input id="speech-volume" type="range" min="0" max="1" step="0.1"
        value="${settings.speechVolume}" data-bind="setting:speechVolume">
      <button class="btn secondary" data-scan data-action="preview-voice">Preview voice</button>
    </div>

    <button class="btn secondary" data-scan data-action="nav" data-screen="profile">Profile & stored preferences</button>
  </div>`;
}

/* ---------------------------- login ---------------------------- */

function screenLogin() {
  const hasPin = !!settings.pinHash;
  return `
  <div class="stack">
    <h1>Sign in</h1>
    <div class="section">
      <h2>Welcome back${settings.displayName ? `, ${esc(settings.displayName)}` : ''}</h2>
      ${hasPin ? `
        <p class="small">Enter your PIN to unlock the working model.</p>
        <p style="font-size:1.5rem;letter-spacing:.3em;min-height:1.4em">${'•'.repeat(loginPin.length) || 'Enter PIN'}</p>
        <p class="small">${loginPin.length} of 8 digits</p>
        ${loginError ? `<p class="chip bad">${esc(loginError)}</p>` : ''}
      ` : `
        <p class="small">No PIN is set. Continue as a guest, or create a PIN to lock the app at launch.</p>
      `}
    </div>
    ${hasPin ? `
      <div class="key-grid">
        ${[...'1234567890'].map((key) => `<button class="key" data-scan data-action="pin-digit" data-key="${key}">${key}</button>`).join('')}
      </div>
      <button class="btn secondary" data-scan data-action="pin-delete">Delete</button>
      <button class="btn" data-scan data-action="pin-unlock">Unlock</button>
      <button class="btn secondary" data-scan data-action="pin-reset">Reset app lock</button>
    ` : `
      <button class="btn" data-scan data-action="guest-continue">Continue without a PIN</button>
      <button class="btn secondary" data-scan data-action="pin-setup">Create a PIN</button>
    `}
    <p class="small">A local convenience lock, not encryption. The PIN is stored only as a salted hash.</p>
  </div>`;
}

/* ---------------------------- profile -------------------------- */

function screenProfile() {
  return `
  <div class="stack">
    <h1>Profile</h1>
    <div class="section">
      <div class="row">
        <span class="card-icon" style="width:64px;height:64px;font-size:1.3rem" aria-hidden="true">
          ${esc(initials(settings.displayName || 'SwitchControl user'))}
        </span>
        <div>
          <h2>${esc(settings.displayName || 'Your profile')}</h2>
          <p class="small">Stored only in this browser</p>
        </div>
      </div>
      <label class="small" for="display-name">Display name</label>
      <input id="display-name" class="field" data-bind="setting:displayName"
        value="${esc(settings.displayName)}" placeholder="Your name">
    </div>

    <div class="section">
      <h2>Stored preferences</h2>
      <div class="summary-row"><span>Switch key</span><span>${esc(settings.switchKey)}</span></div>
      <div class="summary-row"><span>Scan speed</span><span>${formatSeconds(settings.scanIntervalMs)}</span></div>
      <div class="summary-row"><span>Strategy</span><span>${settings.autoMode ? 'Automatic' : 'Manual'} · ${settings.direction}</span></div>
      <div class="summary-row"><span>Theme</span><span>${esc(settings.theme)}</span></div>
      <div class="summary-row"><span>Text size</span><span>${Math.round(settings.fontScale * 100)}%</span></div>
      <div class="summary-row"><span>Button size</span><span>${Math.round(settings.buttonScale * 100)}%</span></div>
      <div class="summary-row"><span>Saved phrases</span><span>${settings.customPhrases.length}</span></div>
      <div class="summary-row"><span>App lock</span><span>${settings.pinHash ? 'PIN at launch' : 'Off'}</span></div>
      <p class="small">Saved with localStorage and restored on the next visit.</p>
    </div>

    <button class="btn secondary" data-scan data-action="pin-setup">Set or change PIN</button>
    <button class="btn secondary" data-scan data-action="pin-remove">Remove app lock</button>
    <button class="btn secondary" data-scan data-action="lock-now">Lock now</button>
    <button class="btn danger" data-scan data-action="profile-reset">Reset profile</button>
  </div>`;
}

/* --------------------------- bindings -------------------------- */

document.addEventListener('input', (event) => {
  const el = event.target.closest('[data-bind]');
  if (!el) return;
  const bind = el.dataset.bind;
  const value = el.type === 'range' || el.type === 'number' ? Number(el.value) : el.value;

  if (bind === 'messageText') { messageText = value; return; }
  if (bind === 'recipientNumber') { recipient.number = value; return; }
  if (bind === 'phraseQuery') {
    phraseQuery = value;
    render(true);
    const search = document.getElementById('phrase-search');
    if (search) {
      search.focus();
      search.setSelectionRange(search.value.length, search.value.length);
    }
    return;
  }

  if (bind.startsWith('setting:')) {
    const key = bind.slice('setting:'.length);
    settings[key] = value;
    saveSettings();
    applySettings();
    document.querySelectorAll(`[data-label-for="${key}"]`).forEach((node) => {
      node.textContent = settingLabel(key);
    });
  }
});

/* --------------------------- actions --------------------------- */

document.addEventListener('click', (event) => {
  const el = event.target.closest('[data-action]');
  if (!el) return;
  handleAction(el.dataset.action, el.dataset, el);
});

function handleAction(action, data, el) {
  switch (action) {
    case 'nav':
      go(data.screen);
      break;

    case 'scan-pause':
      scanner.paused = !scanner.paused;
      render(true);
      break;

    case 'scan-restart':
      scanner.paused = false;
      scanner.index = 0;
      render(true);
      break;

    case 'dismiss-status':
      statusMessage = null;
      render(true);
      break;

    case 'phrase':
      messageText = data.text;
      showStatus(`Message set to “${data.text}”`);
      break;

    case 'keyboard-open':
      modal = { type: 'keyboard', shift: false };
      render();
      break;

    case 'kbd-letter':
      messageText = applyComposerKey(messageText, data.key, !!modal?.shift);
      render(true);
      break;

    case 'kbd-action':
      if (data.key === 'Shift') { modal.shift = !modal.shift; render(true); }
      else if (data.key === 'Space' || data.key === 'Delete') {
        messageText = applyComposerKey(messageText, data.key, !!modal.shift);
        render(true);
      } else if (data.key === 'Speak') {
        speak(messageText || 'Nothing to speak yet.');
      } else if (data.key === 'Done') {
        modal = null;
        render();
      }
      break;

    case 'kbd-suggest': {
      const suggestion = suggestions(messageText, 4)[Number(data.index)];
      if (suggestion) { messageText = applySuggestion(messageText, suggestion); render(true); }
      break;
    }

    case 'send-confirm':
      if (!recipient.number.trim()) {
        openDialog({ title: 'Recipient needed', message: 'Choose a recipient or type a number first.', options: ['OK'], onSelect: () => {} });
      } else {
        openDialog({
          title: 'Send this message?',
          message: `To ${recipient.name || recipient.number}: “${messageText}”`,
          options: ['Cancel', 'Send'],
          onSelect: (index) => { if (index === 1) sendMessage(); }
        });
      }
      break;

    case 'demo-toggle':
      demoMode = !demoMode;
      showStatus(demoMode ? 'Demo messaging on: messages stay in this browser.' : 'Demo messaging off.');
      break;

    case 'save-phrase': {
      const phrase = messageText.trim();
      if (!phrase) { showStatus('Type a message first.'); break; }
      if (!settings.customPhrases.includes(phrase)) settings.customPhrases.push(phrase);
      saveSettings();
      showStatus('Saved to My phrases.');
      break;
    }

    case 'clear-phrases':
      settings.customPhrases = [];
      saveSettings();
      showStatus('My phrases cleared.');
      break;

    case 'pick-contact':
      openDialog({
        title: 'Choose recipient',
        message: 'Press your switch when the right contact is highlighted.',
        options: [...CONTACTS.map((c) => `${c.name} · ${c.number}`), 'Cancel'],
        onSelect: (index) => {
          const contact = CONTACTS[index];
          if (contact) recipient = { name: contact.name, number: contact.number };
          render();
        }
      });
      break;

    case 'conversation': {
      const conversation = conversations.find((c) => c.address === data.address);
      if (conversation) {
        recipient = { name: conversation.name || '', number: conversation.address };
        conversationAddress = conversation.address;
        current = 'conversation';
        render();
      }
      break;
    }

    case 'dial-open':
      dialNumber = '';
      modal = { type: 'dial' };
      render();
      break;

    case 'dial-key':
      dialNumber = data.key === 'del' ? dialNumber.slice(0, -1) : dialNumber + data.key;
      render(true);
      break;

    case 'dial-call':
      if (dialNumber.trim()) {
        modal = null;
        confirmCall('Dialled number', dialNumber);
      }
      break;

    case 'call-contact': {
      const contact = CONTACTS[Number(data.index)];
      if (contact) confirmCall(contact.name, contact.number);
      break;
    }

    case 'call-cancel':
      call = { state: 'done', name: call.name, number: call.number, message: 'Simulated call cancelled.' };
      render();
      break;

    case 'call-dismiss':
      call = { state: 'idle', name: '', number: '', message: '' };
      render();
      break;

    case 'device-open': {
      const device = devices.find((d) => d.id === data.id);
      if (!device) break;
      const options = ['Cancel', device.on ? 'Turn off' : 'Turn on'];
      if (device.type === 'light') options.push('Brighter', 'Dimmer');
      if (device.type === 'fan') options.push('Faster', 'Slower');
      if (device.type === 'climate') options.push('Warmer', 'Cooler');
      openDialog({
        title: device.name,
        message: `${typeLabel(device.type)} · ${deviceState(device)} · Simulated`,
        options,
        onSelect: (index) => {
          if (index === 1) device.on = !device.on;
          if (index === 2 || index === 3) {
            const step = index === 2 ? 10 : -10;
            if (device.type === 'light') device.brightness = Math.min(100, Math.max(5, device.brightness + step));
            if (device.type === 'fan') device.speed = Math.min(100, Math.max(1, device.speed + step));
            if (device.type === 'climate') device.temperature = Math.min(30, Math.max(16, device.temperature + (step > 0 ? 1 : -1)));
          }
          showStatus(`Demo: “${device.name}” updated locally. No real device changed.`);
        }
      });
      break;
    }

    case 'preset': {
      const preset = PRESETS.find((p) => p.id === data.id);
      if (!preset) break;
      let changed = 0;
      devices.forEach((device) => {
        if (preset.actions[device.type] !== undefined) {
          device.on = preset.actions[device.type];
          changed++;
        }
      });
      showStatus(`Demo: ${preset.label} applied to ${changed} simulated devices.`);
      break;
    }

    case 'media-play':
      media.playing = !media.playing;
      render(true);
      break;

    case 'media-next':
    case 'media-prev': {
      const step = action === 'media-next' ? 1 : -1;
      media.track = (media.track + step + TRACKS.length) % TRACKS.length;
      media.position = 0;
      render(true);
      break;
    }

    case 'media-vol-up':
      media.volume = Math.min(media.maxVolume, media.volume + 1);
      media.muted = false;
      render(true);
      break;

    case 'media-vol-down':
      media.volume = Math.max(0, media.volume - 1);
      render(true);
      break;

    case 'media-mute':
      media.muted = !media.muted;
      showStatus(media.muted ? 'Media muted.' : 'Media unmuted.');
      break;

    case 'emergency-call': {
      if (!settings.emergencyContactNumber.trim()) {
        showStatus('Add an emergency contact number first.');
        break;
      }
      openDialog({
        title: 'Call emergency contact?',
        message: `${settings.emergencyContactName || 'Emergency contact'} · ${settings.emergencyContactNumber}`,
        options: ['Cancel', 'Call now'],
        onSelect: (index) => {
          if (index !== 1) return;
          if (practiceMode) {
            call = { state: 'active', name: settings.emergencyContactName, number: settings.emergencyContactNumber, message: '' };
            render();
          } else {
            showStatus('Web model: no telephony. Nothing was called.');
          }
        }
      });
      break;
    }

    case 'emergency-send': {
      if (!settings.emergencyContactNumber.trim()) {
        showStatus('Add an emergency contact number first.');
        break;
      }
      openDialog({
        title: 'Send emergency message?',
        message: `To ${settings.emergencyContactName || settings.emergencyContactNumber}: “${EMERGENCY_MESSAGES[emergencyIndex]}”`,
        options: ['Cancel', 'Send now'],
        onSelect: (index) => {
          if (index === 1) {
            showStatus(practiceMode
              ? 'Practice mode: message saved locally. Nothing was sent.'
              : 'Web model: no SMS transport. Nothing was sent.');
          }
        }
      });
      break;
    }

    case 'emergency-cycle':
      emergencyIndex = (emergencyIndex + 1) % EMERGENCY_MESSAGES.length;
      render(true);
      break;

    case 'emergency-practice':
      practiceMode = !practiceMode;
      showStatus(practiceMode ? 'Practice mode on: nothing leaves this device.' : 'Practice mode off.');
      break;

    case 'set-theme':
      settings.theme = data.theme;
      saveSettings();
      applySettings();
      render(true);
      break;

    case 'toggle-setting': {
      const key = data.key;
      if (key === 'switchKey') settings.switchKey = settings.switchKey === 'Space' ? 'Enter' : 'Space';
      else if (key === 'direction') settings.direction = settings.direction === 'Forward' ? 'Backward' : 'Forward';
      else settings[key] = !settings[key];
      saveSettings();
      applySettings();
      render(true);
      break;
    }

    case 'preview-voice':
      speak('This is how SwitchControl will speak.');
      break;

    case 'profile-reset':
      openDialog({
        title: 'Reset profile?',
        message: 'The display name and saved phrases will be cleared. Accessibility settings stay as they are.',
        options: ['Cancel', 'Reset profile'],
        onSelect: (index) => {
          if (index === 1) {
            settings.displayName = '';
            settings.customPhrases = [];
            saveSettings();
            showStatus('Profile reset.');
          }
        }
      });
      break;

    case 'scan-faster':
      settings.scanIntervalMs = Math.max(500, settings.scanIntervalMs - 500);
      saveSettings();
      applySettings();
      render(true);
      break;

    case 'scan-slower':
      settings.scanIntervalMs = Math.min(10000, settings.scanIntervalMs + 500);
      saveSettings();
      applySettings();
      render(true);
      break;

    case 'read-aloud': {
      const el = scanner.items[scanner.index];
      const spoken = scanner.paused
        ? 'Scanning paused.'
        : scanner.items.length
          ? `Option ${scanner.index + 1} of ${scanner.items.length}: ${labelOf(el)}.`
          : 'Nothing to scan.';
      speak(spoken);
      break;
    }

    case 'fav-toggle': {
      const phrase = messageText.trim();
      if (!phrase) { showStatus('Type a message first.'); break; }
      settings.favoritePhrases = settings.favoritePhrases.includes(phrase)
        ? settings.favoritePhrases.filter((p) => p !== phrase)
        : [...settings.favoritePhrases, phrase];
      saveSettings();
      showStatus(
        settings.favoritePhrases.includes(phrase)
          ? 'Added to favourites.'
          : 'Removed from favourites.'
      );
      break;
    }

    case 'guest-continue':
      unlocked = true;
      go('dashboard');
      break;

    case 'pin-digit':
      if (loginPin.length < 8) {
        loginPin += data.key;
        loginError = '';
        render(true);
      }
      break;

    case 'pin-delete':
      loginPin = loginPin.slice(0, -1);
      render(true);
      break;

    case 'pin-unlock':
      unlockWithPin();
      break;

    case 'pin-reset':
      openDialog({
        title: 'Reset app lock?',
        message: 'The PIN will be removed and the app will open without it. Your settings are kept.',
        options: ['Cancel', 'Reset app lock'],
        onSelect: (index) => {
          if (index === 1) {
            settings.pinHash = '';
            settings.pinSalt = '';
            saveSettings();
            unlocked = true;
            loginPin = '';
            go('dashboard');
          }
        }
      });
      break;

    case 'pin-modal-digit':
      if (modal && modal.type === 'pin' && modal.pin.length < 8) {
        modal.pin += data.key;
        modal.error = '';
        render(true);
      }
      break;

    case 'pin-modal-delete':
      if (modal && modal.type === 'pin') {
        modal.pin = modal.pin.slice(0, -1);
        render(true);
      }
      break;

    case 'pin-modal-next':
      advancePinSetup();
      break;

    case 'pin-setup':
      modal = { type: 'pin', stage: 'enter', first: '', pin: '', error: '' };
      render();
      break;

    case 'pin-remove':
      openDialog({
        title: 'Remove app lock?',
        message: 'The PIN will be deleted and the app will open without it.',
        options: ['Cancel', 'Remove app lock'],
        onSelect: (index) => {
          if (index === 1) {
            settings.pinHash = '';
            settings.pinSalt = '';
            saveSettings();
            showStatus('App lock removed.');
          }
        }
      });
      break;

    case 'lock-now':
      if (settings.pinHash) {
        unlocked = false;
        loginPin = '';
        loginError = '';
        go('login');
      } else {
        modal = { type: 'pin', stage: 'enter', first: '', pin: '', error: '' };
        render();
      }
      break;

    case 'modal-option': {
      const callback = modal && modal.onSelect;
      const index = Number(data.index);
      modal = null;
      if (callback) callback(index);
      render();
      break;
    }

    case 'modal-close':
      modal = null;
      render();
      break;

    default:
      break;
  }
}

function confirmCall(name, number) {
  openDialog({
    title: `Call ${name}?`,
    message: number,
    options: ['Cancel', 'Call now'],
    onSelect: (index) => {
      if (index !== 1) return;
      call = { state: 'active', name, number, message: '' };
      render();
    }
  });
}

function sendMessage() {
  if (demoMode) {
    let conversation = conversations.find((c) => c.address === recipient.number);
    const entry = { body: messageText, fromMe: true };
    if (conversation) conversation.messages.push(entry);
    else {
      conversation = { address: recipient.number, name: recipient.name || recipient.number, messages: [entry] };
      conversations.unshift(conversation);
    }
    showStatus('Demo mode: message saved in this browser only. Nothing was sent.');
  } else {
    showStatus('Web model: no SMS transport is available here. Turn on Demo messaging to try the flow.');
  }
}

/* --------------------------- transient state ---------------- */

let emergencyIndex = 0;
let practiceMode = false;

/* ---------------------------- startup -------------------------- */

function updateWindowHint() {
  const width = window.innerWidth;
  const klass = width >= 840 ? 'expanded' : width >= 600 ? 'medium' : 'compact';
  const hint = document.getElementById('window-size');
  if (hint) hint.textContent = `${width}px · ${klass}`;
}

window.addEventListener('resize', updateWindowHint);
const darkScheme = window.matchMedia
  ? window.matchMedia('(prefers-color-scheme: dark)')
  : null;
if (darkScheme && darkScheme.addEventListener) {
  darkScheme.addEventListener('change', applySettings);
}

applySettings();
current = 'login';
render();
