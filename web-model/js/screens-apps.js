'use strict';

/* ============================================================
   SwitchControl browser model - feature screens
   Phone calls, messages, media, smart home and emergency.
   Mirrors the Android Compose screens. Everything here runs in
   memory in the browser: no call, SMS, media key or Home
   Assistant request ever leaves this page.
   ============================================================ */

/* ============================ shared ============================ */

function gap(px) { return `<div style="height:${px}px"></div>`; }

const HONEST_NO_CALL = 'This browser model cannot place phone calls. No call was made.';
const HONEST_NO_SMS = 'This static browser model has no SMS transport. The message was not sent.';
const HONEST_NO_HA = 'This static browser model cannot contact Home Assistant, so no request was sent and no devices were changed.';
const HONEST_NO_MEDIA = 'This browser model has no active media session, so no media key was sent.';

function footerNote(text) {
  return `<p class="small" style="margin:0">${esc(text)}</p>`;
}

function progressBar(fraction) {
  const pct = Math.round(clamp(Number(fraction) || 0, 0, 1) * 100);
  return `<div class="progress" role="progressbar" aria-valuemin="0" aria-valuemax="100" aria-valuenow="${pct}"><div style="width:${pct}%"></div></div>`;
}

function modalShell({ title, message = '', extra = '', body = '', scan = true, dialogClass = '' }) {
  return `<div class="backdrop" data-action="backdrop-dismiss">
    <div class="dialog ${dialogClass}" role="dialog" aria-modal="true" aria-labelledby="dialog-title">
      <h2 id="dialog-title">${esc(title)}</h2>
      ${message ? `<p class="dialog-msg">${esc(message)}</p>` : ''}
      ${extra}
      ${scan ? scanBarSlot() : ''}
      ${body}
    </div>
  </div>`;
}

/* ============================ calls ============================= */

const PHONE_CONTACTS = [
  { id: 1, name: 'Sam Carter', number: '+1 555 010 0101' },
  { id: 2, name: 'Care team', number: '+1 555 010 0202' },
  { id: 3, name: 'Jordan Lee', number: '+1 555 010 0303' },
  { id: 4, name: 'Emergency contact', number: '+1 555 010 0999' }
];

const DIAL_KEYS = ['1', '2', '3', '4', '5', '6', '7', '8', '9', '*', '0', '#', 'Delete', 'Call', 'Cancel'];

function contactsVisible() {
  return runtime.contactsPermission ? PHONE_CONTACTS : [];
}

/** Mirror of ContactsRepository.normalizeNumber: digits only, last 10. */
function contactKey(number) {
  return String(number == null ? '' : number).replace(/[^0-9]/g, '').slice(-10);
}

function contactIsFavourite(number) {
  const key = contactKey(number);
  return (settings.favoriteNumbers || []).some((saved) => contactKey(saved) === key);
}

function callsItems() {
  const query = state.callsQuery;
  const blank = String(query || '').trim() === '';
  const filtered = contactsVisible().filter((contact) =>
    blank ||
    contact.name.toLowerCase().includes(String(query).toLowerCase()) ||
    contact.number.includes(query)
  );
  const favourites = filtered.filter((contact) => contactIsFavourite(contact.number));
  const others = filtered
    .filter((contact) => !contactIsFavourite(contact.number))
    .slice(0, 40);
  const out = [];
  favourites.forEach((contact) => {
    out.push({
      title: contact.name,
      subtitle: `Favourite · ${contact.number}`,
      number: contact.number,
      contact
    });
  });
  others.forEach((contact) => {
    out.push({
      title: contact.name,
      subtitle: contact.number,
      number: contact.number,
      contact
    });
  });
  out.push({
    title: 'Dial pad',
    subtitle: 'Type any number',
    number: '',
    contact: null
  });
  return out;
}

function openDialPad() {
  state.dialNumber = '';
  openModal({
    type: 'dial',
    scanEnabled: true,
    onDismiss() { state.dialNumber = ''; }
  });
}

function openCallConfirm(contact) {
  state.flags.pendingCall = contact;
  const favourite = contactIsFavourite(contact.number);
  openDialog({
    title: `Call ${contact.name}?`,
    message: contact.number,
    options: ['Cancel', `Call ${contact.name}`, favourite ? 'Remove from favourites' : 'Add to favourites'],
    onDismiss() { state.flags.pendingCall = null; },
    onSelect(index) {
      const pending = state.flags.pendingCall || contact;
      state.flags.pendingCall = null;
      if (index === 1) {
        state.callState = {
          status: 'active',
          name: pending.name,
          number: pending.number,
          message: ''
        };
        render();
        return;
      }
      if (index === 2) {
        const isFav = contactIsFavourite(pending.number);
        updateSettings((s) => {
          const numbers = Array.isArray(s.favoriteNumbers) ? s.favoriteNumbers.slice() : [];
          const next = isFav
            ? numbers.filter((n) => n !== pending.number)
            : numbers.concat([pending.number]);
          return Object.assign(s, { favoriteNumbers: next });
        }, { render: false });
        state.callsMessage = isFav
          ? `${pending.name} removed from favourites.`
          : `${pending.name} added to favourites.`;
      }
      render();
    }
  });
}

function callsContactCard(item, index) {
  if (!item.contact) {
    return accessibleCard({
      title: item.title,
      subtitle: item.subtitle,
      iconName: 'dialpad',
      action: 'calls-item',
      data: { index },
      label: item.title
    });
  }
  return accessibleCard({
    title: item.title,
    subtitle: item.subtitle,
    initials: initials(item.contact.name),
    action: 'calls-item',
    data: { index },
    label: item.title
  });
}

function callsStatusCard() {
  const status = state.callState;
  if (!status || status.status === 'idle') return '';
  if (status.status === 'active') {
    return sectionCard({
      title: 'Simulated call',
      subtitle: status.name || status.number,
      iconName: 'call',
      body: `<p class="body-text" style="margin:0;color:var(--on-surface-variant)">Development simulation: no call is being placed and nobody is contacted.</p>
        ${gap(12)}
        ${bigButton({ label: 'Cancel call', iconName: 'call', action: 'calls-cancel-call', style: 'error', scan: false })}`
    });
  }
  return sectionCard({
    title: 'Call status',
    iconName: 'call',
    body: `<p class="body-text" style="margin:0">${esc(status.message || '')}</p>
      ${gap(12)}
      ${bigButton({ label: 'Dismiss', action: 'calls-dismiss-status', style: 'surface', scan: false })}`
  });
}

function screenCalls() {
  const items = callsItems();
  const permission = runtime.contactsPermission;

  const contactsBody = permission
    ? `${field({
      id: 'calls-query',
      label: 'Search contacts',
      value: state.callsQuery,
      placeholder: 'Name or number',
      bind: 'callsQuery'
    })}
      ${!runtime.callPermission ? `${gap(10)}${bigButton({
        label: 'Allow one-press calling',
        subtitle: 'Without it, calls open in your dialer',
        iconName: 'call',
        action: 'calls-allow-call',
        scan: false
      })}` : ''}`
    : `<p class="body-text" style="margin:0;color:var(--on-surface-variant)">SwitchControl only reads your contacts to show them as large call cards. Nothing is copied or uploaded.</p>
      ${gap(12)}
      ${bigButton({ label: 'Allow contacts access', iconName: 'person', action: 'calls-allow-contacts', scan: false })}`;

  const messageCard = state.callsMessage != null
    ? sectionCard({
      body: `<p class="body-text" style="margin:0">${esc(state.callsMessage)}</p>
        ${gap(8)}
        ${bigButton({ label: 'Dismiss', action: 'calls-dismiss-message', style: 'surface', scan: false })}`
    })
    : '';

  const body = `<div class="page">
    ${sectionCard({
      title: 'Contacts',
      subtitle: permission
        ? `${PHONE_CONTACTS.length} contacts available`
        : 'Permission needed to show your contacts',
      iconName: 'person',
      body: contactsBody
    })}
    ${messageCard}
    ${callsStatusCard()}
    ${scanBarSlot()}
    ${items.map((item, index) => callsContactCard(item, index)).join('')}
    ${footerNote('Direct calls need the phone permission. Without it Android opens the dialer so you can confirm.')}
  </div>`;
  return screenScaffold('Phone calls', body);
}

function dialDialogView() {
  const number = state.dialNumber || '';
  const blank = number.trim() === '';
  const keys = DIAL_KEYS.map((action) => {
    const scanLabel = action === 'Delete' ? 'Delete last digit'
      : action === 'Call' ? (blank ? 'Call' : `Call ${number}`)
        : action;
    const style = action === 'Cancel' ? 'surface' : action === 'Call' ? 'tonal' : '';
    return bigButton({
      label: action,
      action: 'dial-key',
      data: { key: action },
      style,
      enabled: action !== 'Call' || !blank,
      labelAttr: scanLabel
    });
  }).join('');
  return modalShell({
    title: 'Dial pad',
    message: '',
    extra: `<p class="body-large ${blank ? 'muted' : ''}" style="margin:6px 0 0;overflow-wrap:anywhere">${esc(number || 'Enter a number')}</p>${gap(8)}`,
    body: `<div class="dial-keys">${keys}</div>`
  });
}

/* =========================== messages =========================== */

const MSG_DEFAULTS = [
  ['GREETINGS', 'Greetings', ['Hello.', 'Good morning.', 'Thank you.', 'Goodbye.']],
  ['HELP', 'Help', ['I need help.', 'Please call me.', "I don't understand.", 'Can you help me?']],
  ['EMERGENCY', 'Emergency', ['I need medical help.', 'Call 112.', 'I am not safe.']],
  ['DAILY_NEEDS', 'Daily needs', ['I am hungry.', 'I am thirsty.', 'I need the toilet.', 'I am tired.', 'Please turn off the light.']]
];

const WORD_VOCABULARY = [
  'hello', 'help', 'please', 'thanks', 'thank', 'you', 'call', 'need', 'want',
  'water', 'food', 'hungry', 'thirsty', 'tired', 'toilet', 'light', 'home',
  'morning', 'afternoon', 'evening', 'good', 'bad', 'yes', 'no', 'maybe',
  'mother', 'father', 'friend', 'carer', 'doctor', 'nurse', 'medicine',
  'pain', 'safe', 'unsafe', 'emergency', 'message', 'phone', 'today',
  'tomorrow', 'now', 'later', 'more', 'less', 'stop', 'start', 'open',
  'close', 'turn', 'can', 'could', 'would', 'should', 'will', 'am', 'is',
  'are', 'not', 'the', 'and'
].filter((v, i, all) => all.indexOf(v) === i).sort();

const WORD_SENTENCES = [
  'Hello, how are you?',
  'I need help, please.',
  'Please call me.',
  'Thank you very much.',
  'I would like some water.',
  'I am not feeling well.'
];

let webDemoStore = null;

function appRouteReset(route) {
  if (route === 'messages') webDemoStore = null;
  if (route === 'media') {
    state.media.demoMode = false;
    state.media.playing = false;
    state.media.track = 0;
    state.media.position = 0;
    state.media.message = null;
    stopMediaTicker();
  }
}

/* ------------------------ phrase bank --------------------------- */

function sanitizeCustomPhrases(custom) {
  const seen = new Set();
  const out = [];
  for (const raw of (custom || [])) {
    const phrase = String(raw == null ? '' : raw).trim().slice(0, 200);
    if (!phrase || seen.has(phrase)) continue;
    seen.add(phrase);
    out.push(phrase);
    if (out.length >= 50) break;
  }
  return out.sort();
}

function phraseBaseGroups() {
  const groups = MSG_DEFAULTS.map(([id, label, phrases]) => ({ id, label, phrases: phrases.slice() }));
  const custom = sanitizeCustomPhrases(settings.customPhrases);
  if (custom.length) groups.push({ id: 'MY_PHRASES', label: 'My phrases', phrases: custom });
  return groups;
}

function phraseGroupsWithFavourites() {
  const base = phraseBaseGroups();
  const favorites = Array.isArray(settings.favoritePhrases) ? settings.favoritePhrases : [];
  const favPhrases = [];
  const seen = new Set();
  for (const group of base) {
    for (const phrase of group.phrases) {
      if (favorites.includes(phrase) && !seen.has(phrase)) {
        seen.add(phrase);
        favPhrases.push(phrase);
      }
    }
  }
  if (!favPhrases.length) return base;
  const rest = base
    .map((group) => Object.assign({}, group, {
      phrases: group.phrases.filter((phrase) => !favorites.includes(phrase))
    }))
    .filter((group) => group.phrases.length > 0);
  return [{ id: 'FAVOURITES', label: 'Favourites', phrases: favPhrases }].concat(rest);
}

function phraseSearchGroups(groups, query) {
  const trimmed = String(query == null ? '' : query).trim();
  if (!trimmed) return groups;
  const lower = trimmed.toLowerCase();
  const out = [];
  for (const group of groups) {
    const matches = group.phrases.filter((phrase) => phrase.toLowerCase().includes(lower));
    if (matches.length) out.push(Object.assign({}, group, { phrases: matches }));
  }
  return out;
}

function currentPhraseGroups() {
  return phraseSearchGroups(phraseGroupsWithFavourites(), state.phraseQuery);
}

function currentPhrases() {
  return currentPhraseGroups().flatMap((group) => group.phrases);
}

/* ------------------------- word assist -------------------------- */

function waCurrentWord(text) {
  const m = /[\p{L}']+$/u.exec(String(text == null ? '' : text));
  return m ? m[0] : '';
}

function waLevenshtein(a, b) {
  if (a === b) return 0;
  if (!a.length) return b.length;
  if (!b.length) return a.length;
  let previous = Array.from({ length: b.length + 1 }, (_, i) => i);
  for (let i = 1; i <= a.length; i++) {
    const current = new Array(b.length + 1);
    current[0] = i;
    for (let j = 1; j <= b.length; j++) {
      const cost = a[i - 1] === b[j - 1] ? 0 : 1;
      current[j] = Math.min(previous[j] + 1, current[j - 1] + 1, previous[j - 1] + cost);
    }
    previous = current;
  }
  return previous[b.length];
}

function waSpellingSuggestion(word) {
  const lower = String(word || '').toLowerCase();
  if (lower.length < 3 || WORD_VOCABULARY.includes(lower)) return null;
  let best = null;
  let bestDistance = Infinity;
  for (const candidate of WORD_VOCABULARY) {
    const distance = waLevenshtein(candidate, lower);
    if (distance >= 1 && distance <= 2 && distance < bestDistance) {
      best = candidate;
      bestDistance = distance;
    }
  }
  return best;
}

function waPredictions(prefix, limit = 4) {
  const word = String(prefix || '').toLowerCase();
  if (!word) return [];
  return WORD_VOCABULARY
    .filter((candidate) => candidate.startsWith(word) && candidate !== word)
    .slice(0, limit);
}

function wordAssistSuggestions(text, limit = 4) {
  const raw = String(text == null ? '' : text);
  const word = waCurrentWord(raw);
  const out = [];
  const seen = new Set();
  const add = (suggestion) => {
    const key = `${suggestion.kind}|${suggestion.label}|${suggestion.insertText}`;
    if (seen.has(key)) return;
    seen.add(key);
    out.push(suggestion);
  };
  const fix = waSpellingSuggestion(word);
  if (fix) add({ label: `Fix: ${fix}`, insertText: fix, kind: 'SPELLING' });
  if (word === '' || raw.endsWith(' ')) {
    for (const sentence of WORD_SENTENCES) {
      if (!raw.includes(sentence)) add({ label: sentence, insertText: sentence, kind: 'SENTENCE' });
    }
  }
  for (const predicted of waPredictions(word)) {
    add({ label: predicted, insertText: predicted, kind: 'WORD' });
  }
  return out.slice(0, limit);
}

function wordAssistApply(text, suggestion) {
  const raw = String(text == null ? '' : text);
  if (suggestion.kind === 'SENTENCE') {
    return raw.trim() === '' ? suggestion.insertText : `${raw}${suggestion.insertText} `;
  }
  return raw.slice(0, raw.length - waCurrentWord(raw).length) + suggestion.insertText + ' ';
}

function applyComposerKey(text, key, shift) {
  const raw = String(text == null ? '' : text);
  if (key === 'Space') return raw === '' || raw.endsWith(' ') ? raw : `${raw} `;
  if (key === 'Delete') return raw.slice(0, -1);
  return raw + (shift ? key.toUpperCase() : key);
}

/* ---------------------- demo messaging ------------------------- */

function demoSeedStore() {
  const now = Date.now();
  const ago = (minutes) => now - minutes * 60000;
  return [
    {
      address: '+1 555 010 0101',
      displayName: 'Sam (demo)',
      messages: [
        { body: 'Hi! Are you free for lunch?', timestamp: ago(35), fromMe: false },
        { body: 'I can come by at noon.', timestamp: ago(30), fromMe: true }
      ]
    },
    {
      address: '+1 555 010 0202',
      displayName: 'Care team (demo)',
      messages: [
        { body: 'Your appointment is confirmed for Friday.', timestamp: ago(120), fromMe: false }
      ]
    },
    {
      address: '+1 555 010 0303',
      displayName: 'Jordan (demo)',
      messages: [
        { body: 'Thanks for your help yesterday!', timestamp: ago(360), fromMe: false }
      ]
    }
  ];
}

function ensureDemoStore() {
  if (!webDemoStore) webDemoStore = demoSeedStore();
  return webDemoStore;
}

function conversationLastMessage(conversation) {
  const messages = conversation && conversation.messages ? conversation.messages : [];
  return messages.length ? messages[messages.length - 1].body : '';
}

function conversationTimestamp(conversation) {
  const messages = conversation && conversation.messages ? conversation.messages : [];
  return messages.length ? messages[messages.length - 1].timestamp : 0;
}

function demoLoadConversations(limit = 30) {
  return ensureDemoStore()
    .slice()
    .sort((a, b) => conversationTimestamp(b) - conversationTimestamp(a))
    .slice(0, limit)
    .map((conversation) => clone(conversation));
}

function demoStoreSend(address, text) {
  const entry = { body: text, timestamp: Date.now(), fromMe: true };
  const updated = ensureDemoStore().map((conversation) => clone(conversation));
  const index = updated.findIndex((conversation) => conversation.address === address);
  if (index >= 0) {
    updated[index].messages = updated[index].messages.concat([entry]);
  } else {
    updated.unshift({ address, messages: [entry] });
  }
  webDemoStore = updated;
  return updated;
}

/* ---------------------- messages actions ------------------------ */

function messagesSetRecipient(number, name = '') {
  state.recipient = { name: name || '', number: String(number == null ? '' : number) };
}

function messagesOpenPicker() {
  if (!runtime.contactsPermission) return;
  state.flags.messagesPicker = true;
  openModal({
    type: 'contact-pick',
    scanEnabled: true,
    onDismiss() { state.flags.messagesPicker = false; },
    onSelect(index) {
      state.flags.messagesPicker = false;
      const contacts = contactsVisible().slice(0, 12);
      const contact = contacts[index];
      if (contact) messagesSetRecipient(contact.number, contact.name);
      render();
    }
  });
}

function messagesOpenConfirm() {
  if (String(state.recipient.number || '').trim() === '') {
    if (runtime.contactsPermission) messagesOpenPicker();
    return;
  }
  openDialog({
    title: 'Send this message?',
    message: `To ${state.recipient.name.trim() || state.recipient.number}: "${state.messageText}"`,
    options: ['Cancel', 'Send'],
    onSelect(index) {
      if (index === 1) messagesSend();
    }
  });
}

function messagesSend() {
  const snapshot = clone({
    recipient: state.recipient,
    text: state.messageText,
    demoMode: state.demoMode
  });
  state.sending = true;
  state.messageResult = null;
  const address = String(snapshot.recipient.number || '').trim();
  let outcome = null;
  if (snapshot.demoMode) {
    if (address === '') {
      outcome = { ok: false, message: 'Choose a recipient first.' };
    } else if (String(snapshot.text || '').trim() === '') {
      outcome = { ok: false, message: 'The message is empty.' };
    } else {
      const updated = demoStoreSend(address, snapshot.text);
      state.conversations = clone(updated);
      const opened = updated.find((conversation) => conversation.address === address);
      state.openConversation = opened ? clone(opened) : null;
      outcome = { ok: true, message: 'Demo mode: message saved on this device only. Nothing was sent.' };
    }
  } else {
    if (address === '') outcome = { ok: false, message: 'Choose a recipient first.' };
    else if (String(snapshot.text || '').trim() === '') outcome = { ok: false, message: 'The message is empty.' };
    else outcome = { ok: false, message: HONEST_NO_SMS };
  }
  state.sending = false;
  state.messageResult = outcome.message;
  render();
}

function messagesSetDemoMode(enabled) {
  if (state.demoMode === !!enabled) return;
  state.demoMode = !!enabled;
  state.conversations = [];
  state.openConversation = null;
  state.messageResult = enabled ? 'Demo messaging: messages stay on this device.' : null;
  if (enabled) {
    state.conversations = demoLoadConversations();
    state.openConversation = null;
    state.messageResult = null;
  } else {
    state.conversations = [];
    state.openConversation = null;
    state.messageResult = 'No conversations could be read. Reading SMS may require granting permission or being the default messaging app.';
  }
  state.sending = false;
  render();
}

function messagesToggleFavourite() {
  const phrase = String(state.messageText || '').trim();
  if (!phrase) return;
  updateSettings((s) => {
    const favorites = Array.isArray(s.favoritePhrases) ? s.favoritePhrases.slice() : [];
    const next = favorites.includes(phrase)
      ? favorites.filter((p) => p !== phrase)
      : favorites.concat([phrase]);
    return Object.assign(s, { favoritePhrases: next });
  });
}

function messagesSavePhrase() {
  if (String(state.messageText || '').trim() === '') return;
  const phrase = state.messageText.trim();
  updateSettings((s) => {
    const phrases = Array.isArray(s.customPhrases) ? s.customPhrases.slice() : [];
    if (!phrases.includes(phrase)) phrases.push(phrase);
    return Object.assign(s, { customPhrases: phrases });
  });
}

function messagesClearPhrases() {
  updateSettings((s) => Object.assign(s, { customPhrases: [] }));
}

/* ---------------------- messages screen ------------------------ */

function messageConversationRow(conversation) {
  const contact = contactsVisible().find((c) => contactKey(c.number) === contactKey(conversation.address)) || null;
  const title = contact ? contact.name : (conversation.displayName || conversation.address);
  const last = conversationLastMessage(conversation);
  const count = conversation.messages ? conversation.messages.length : 0;
  return `<button type="button" class="device-row" data-action="messages-open-conversation" data-address="${esc(conversation.address)}">
    <span class="acard-icon" aria-hidden="true">${icon('chat', 22)}</span>
    <span style="flex:1;min-width:0;display:flex;flex-direction:column;text-align:left">
      <span class="row-title">${esc(title)}</span>
      <span class="small" style="overflow:hidden;text-overflow:ellipsis;white-space:nowrap">${esc(last)}</span>
    </span>
    <span class="small">${esc(String(count))}</span>
  </button>`;
}

function screenMessages() {
  const groups = currentPhraseGroups();
  const phrases = groups.flatMap((group) => group.phrases);
  const phraseCount = phrases.length;
  const recipientIndex = 0;
  const keyboardIndex = 1 + phraseCount;
  const sendIndex = keyboardIndex + 1;
  const demoIndex = sendIndex + 1;
  const savePhraseIndex = demoIndex + 1;
  const clearPhrasesIndex = savePhraseIndex + 1;
  const favouriteIndex = clearPhrasesIndex + 1;
  const text = state.messageText;
  const textBlank = String(text || '').trim() === '';
  const messageIsFavourite = (settings.favoritePhrases || []).includes(String(text || '').trim());
  const recipientNumber = String(state.recipient.number || '');

  const recipientSubtitle = recipientNumber.trim() !== ''
    ? [state.recipient.name, state.recipient.number].filter((v) => String(v || '').trim() !== '').join(' · ')
    : runtime.contactsPermission
      ? 'Choose from your contacts'
      : 'Allow contacts access, or type a number below';

  const numberButtons = [];
  if (!runtime.contactsPermission) {
    numberButtons.push(`<div class="grow">${bigButton({ label: 'Allow contacts', action: 'messages-allow-contacts', scan: false })}</div>`);
  }
  if (!state.demoMode && !runtime.smsPermission) {
    numberButtons.push(`<div class="grow">${bigButton({ label: 'Allow SMS', action: 'messages-allow-sms', scan: false })}</div>`);
  }

  let phraseHtml = '';
  let phraseIndex = 0;
  for (const group of groups) {
    phraseHtml += `<h3 class="title-small" style="margin:12px 0 4px;color:var(--primary);font-size:.875rem">${esc(group.label)}</h3>`;
    for (const phrase of group.phrases) {
      const index = phraseIndex;
      phraseIndex++;
      const isFav = (settings.favoritePhrases || []).includes(phrase);
      const selected = text === phrase;
      phraseHtml += accessibleCard({
        title: `${isFav ? '★ ' : ''}${selected ? '✓ ' : ''}${phrase}`,
        subtitle: group.label,
        iconName: selected ? 'check_circle' : 'chat',
        action: 'messages-phrase',
        data: { index },
        label: phrase
      });
    }
  }

  const resultCardHtml = state.messageResult != null
    ? sectionCard({
      body: `<p class="body-text" style="margin:0">${esc(state.messageResult)}</p>
        ${gap(10)}
        ${bigButton({ label: 'Dismiss', action: 'messages-dismiss-result', style: 'surface', scan: false })}`
    })
    : '';

  let conversationsBody;
  if (state.conversations.length === 0) {
    conversationsBody = `<p class="body-text" style="margin:0;color:var(--on-surface-variant)">${esc(state.demoMode
      ? 'No demo conversations yet. Send a message to start one.'
      : 'SMS history is not requested: reading the inbox is restricted and optional. Turn on Demo messaging above to explore conversations.')}</p>`;
  } else {
    conversationsBody = state.conversations.slice(0, 5).map(messageConversationRow).join('');
  }

  const open = state.openConversation;
  const openHtml = open
    ? sectionCard({
      title: 'Conversation history',
      subtitle: open.displayName ? open.displayName : open.address,
      iconName: 'chat',
      body: (open.messages || []).map((message) =>
        `<p class="body-text" style="margin:0 0 6px">${esc((message.fromMe ? 'You: ' : 'Them: ') + message.body)}</p>`).join('')
    })
    : '';

  const body = `<div class="page">
    ${scanBarSlot()}
    ${accessibleCard({
      title: 'Recipient',
      subtitle: recipientSubtitle,
      iconName: 'contact_phone',
      action: 'messages-recipient',
      label: 'Choose recipient'
    })}
    ${sectionCard({
      title: 'Or type a number',
      iconName: 'chat',
      body: `${field({
        id: 'message-recipient-number',
        label: 'Phone number',
        value: state.recipient.number,
        bind: 'messageRecipientNumber',
        type: 'tel'
      })}
        ${numberButtons.length ? `${gap(10)}<div class="row nowrap" style="gap:10px;align-items:stretch">${numberButtons.join('')}</div>` : ''}`
    })}
    ${phraseHtml}
    ${sectionCard({
      title: 'Custom message',
      iconName: 'send',
      body: `${field({
        id: 'message-text',
        label: 'Message',
        value: state.messageText,
        bind: 'messageText',
        multiline: true,
        supporting: 'While typing, the switch key types normally instead of scanning.'
      })}
        ${gap(10)}
        ${field({
          id: 'message-phrase-query',
          label: 'Search phrases',
          value: state.phraseQuery,
          placeholder: 'Filter by words',
          bind: 'phraseQuery'
        })}`
    })}
    ${bigButton({
      label: 'Type with keyboard',
      subtitle: 'Scan-friendly A-Z keyboard',
      iconName: 'keyboard',
      action: 'messages-keyboard',
      labelAttr: 'Type with keyboard'
    })}
    ${bigButton({
      label: state.sending ? 'Sending…' : 'Send message',
      subtitle: 'Asks for confirmation first',
      iconName: 'send',
      action: 'messages-send',
      enabled: !state.sending,
      labelAttr: state.sending ? 'Sending…' : 'Send message',
      data: { index: sendIndex }
    })}
    ${accessibleCard({
      title: state.demoMode ? 'Demo messaging: on' : 'Demo messaging: off',
      subtitle: 'Local demo conversations; nothing is sent',
      iconName: 'chat',
      action: 'messages-toggle-demo',
      label: state.demoMode ? 'Demo messaging: on' : 'Demo messaging: off'
    })}
    ${accessibleCard({
      title: 'Save message as my phrase',
      subtitle: textBlank ? 'Type a message first' : String(text).slice(0, 60),
      iconName: 'chat',
      action: 'messages-save-phrase',
      label: 'Save message as my phrase'
    })}
    ${accessibleCard({
      title: 'Clear my phrases',
      subtitle: `${(settings.customPhrases || []).length} saved`,
      iconName: 'chat',
      action: 'messages-clear-phrases',
      label: 'Clear my phrases'
    })}
    ${accessibleCard({
      title: messageIsFavourite ? 'Remove from favourites' : 'Favourite this message',
      subtitle: textBlank ? 'Type a message first' : String(text).slice(0, 60),
      iconName: 'chat',
      action: 'messages-toggle-favourite',
      label: messageIsFavourite ? 'Remove from favourites' : 'Favourite this message'
    })}
    ${resultCardHtml}
    ${sectionCard({
      title: 'Conversations',
      subtitle: state.demoMode ? 'Local demo conversations' : 'Reads received SMS when allowed',
      iconName: 'chat',
      body: conversationsBody
    })}
    ${openHtml}
    ${footerNote("Sending uses Android's SMS APIs and only reports success when the network accepts the message. Without the SMS permission your messaging app is opened instead. Demo mode never leaves this device.")}
  </div>`;
  return screenScaffold('Messages', body);
}

function contactPickDialogView() {
  const contacts = contactsVisible().slice(0, 12);
  const options = contacts.map((contact) => `${contact.name} · ${contact.number}`).concat(['Cancel']);
  const message = contacts.length === 0
    ? 'No contacts found. Type a number on the previous screen.'
    : 'Press your switch when the right contact is highlighted.';
  return modalShell({
    title: 'Choose recipient',
    message,
    body: dialogOptionList(options, null)
  });
}

function keyboardDialogView() {
  const text = String(state.messageText == null ? '' : state.messageText);
  const blank = text.trim() === '';
  const shift = !!state.keyboardShift;
  const suggestions = wordAssistSuggestions(text, 4);
  const letters = 'abcdefghijklmnopqrstuvwxyz'.split('');
  const suggestionHtml = Array.from({ length: 4 }, (_, slot) => {
    const suggestion = suggestions[slot] || null;
    const scanLabel = suggestion ? suggestion.label : 'No suggestion';
    return `<button type="button" class="suggestion" data-scan data-label="${esc(scanLabel)}"
      data-action="keyboard-suggestion" data-index="${slot}" ${suggestion ? '' : 'disabled'}>${esc(suggestion ? suggestion.label : '–')}</button>`;
  }).join('');
  const letterHtml = letters.map((letter) => `<button type="button" class="key" data-scan data-label="${esc(letter)}"
    data-action="keyboard-key" data-key="${esc(letter)}">${esc(shift ? letter.toUpperCase() : letter)}</button>`).join('');
  const actions = [
    { key: 'Shift', label: shift ? 'SHIFT' : 'Shift', scanLabel: shift ? 'Shift on' : 'Shift' },
    { key: 'Space', label: 'Space', scanLabel: 'Space' },
    { key: 'Delete', label: 'Delete', scanLabel: 'Delete' },
    { key: 'Speak', label: 'Speak', scanLabel: 'Speak' },
    { key: 'Done', label: 'Done', scanLabel: 'Done' }
  ];
  const actionHtml = actions.map((action) => `<button type="button" class="key-action ${action.key === 'Shift' && shift ? 'active' : ''}"
    data-scan data-label="${esc(action.scanLabel)}" data-action="keyboard-key" data-key="${esc(action.key)}">${esc(action.label)}</button>`).join('');
  return modalShell({
    title: 'Message keyboard',
    message: '',
    extra: `<div class="keyboard-preview ${blank ? '' : 'has-text'}">${esc(blank ? 'Message is empty' : text)}</div>${gap(8)}`,
    body: `<h3 class="title-small" style="margin:2px 0 0;font-size:.875rem">Suggestions</h3>
      <div class="suggestions">${suggestionHtml}</div>
      <div class="key-grid">${letterHtml}</div>
      <div style="display:grid;grid-template-columns:repeat(5,minmax(0,1fr));gap:6px;margin-top:6px">${actionHtml}</div>`
  });
}

function openKeyboardModal() {
  state.keyboardShift = false;
  openModal({
    type: 'keyboard',
    scanEnabled: true,
    onDismiss() { state.keyboardShift = false; }
  });
}

/* ============================ media ============================= */

const DEMO_TRACKS = [
  { title: 'Morning Light', artist: 'Demo artist', durationMs: 180000 },
  { title: 'Quiet Path', artist: 'Demo artist', durationMs: 210000 },
  { title: 'Evening Song', artist: 'Demo artist', durationMs: 165000 }
];

let mediaTicker = null;

function currentDemoTrack() {
  return DEMO_TRACKS[state.media.track] || null;
}

function demoProgress() {
  const track = currentDemoTrack();
  if (!track || !(track.durationMs > 0)) return 0;
  return clamp(state.media.position / track.durationMs, 0, 1);
}

function stopMediaTicker() {
  if (mediaTicker) {
    clearInterval(mediaTicker);
    mediaTicker = null;
  }
}

function updateMediaRuntime() {
  stopMediaTicker();
  if (state.current !== 'media' || !state.media.demoMode || !state.media.playing) return;
  mediaTicker = setInterval(() => {
    if (state.current !== 'media' || !state.media.demoMode || !state.media.playing) {
      stopMediaTicker();
      return;
    }
    mediaTick(1000);
  }, 1000);
}

function mediaTick(elapsedMs) {
  const media = state.media;
  if (!media.playing) return;
  const track = currentDemoTrack();
  if (!track) return;
  const nextPosition = media.position + elapsedMs;
  if (nextPosition >= track.durationMs && DEMO_TRACKS.length > 1) {
    media.track = (media.track + 1) % DEMO_TRACKS.length;
    media.position = 0;
  } else {
    media.position = Math.min(nextPosition, track.durationMs);
  }
  if (state.current === 'media') render();
}

function mediaDemoSelect(index) {
  if (index >= 0 && index < DEMO_TRACKS.length) {
    state.media.track = index;
    state.media.position = 0;
  }
}

function screenMedia() {
  const media = state.media;
  const track = currentDemoTrack();
  const volumePct = media.maxVolume === 0 ? 0 : clamp(media.volume / media.maxVolume, 0, 1);
  const volumeText = media.muted
    ? `${media.volume} of ${media.maxVolume} · muted`
    : `${media.volume} of ${media.maxVolume}`;
  const playTitle = media.demoMode && media.playing ? 'Pause' : 'Play / Pause';
  const muteTitle = media.muted ? 'Unmute' : 'Mute';
  const demoTitle = media.demoMode ? 'Demo playback: on' : 'Demo playback: off';
  const actions = [
    { title: playTitle, subtitle: media.demoMode ? 'Demo player' : 'Active media app', iconName: media.demoMode && media.playing ? 'pause' : 'play', action: 'media-play-pause' },
    { title: 'Next track', subtitle: media.demoMode ? 'Demo playlist' : 'Active media app', iconName: 'skip_next', action: 'media-next' },
    { title: 'Previous track', subtitle: media.demoMode ? 'Demo playlist' : 'Active media app', iconName: 'skip_previous', action: 'media-previous' },
    { title: 'Volume up', subtitle: 'Media volume', iconName: 'volume_up', action: 'media-volume-up' },
    { title: 'Volume down', subtitle: 'Media volume', iconName: 'volume_down', action: 'media-volume-down' },
    { title: muteTitle, subtitle: 'Media volume', iconName: media.muted ? 'volume_up' : 'volume_off', action: 'media-mute' },
    { title: demoTitle, subtitle: 'Use the local demo player', iconName: 'music_note', action: 'media-toggle-demo' },
    { title: 'Choose demo track', subtitle: track ? track.title : 'No track', iconName: 'queue_music', action: 'media-choose-track' }
  ];

  const demoSection = media.demoMode
    ? sectionCard({
      title: 'Demo player',
      subtitle: 'Simulated playback - no audio is produced',
      iconName: 'music_note',
      body: `<div class="body-large" style="font-weight:600">${esc(track ? track.title : 'No track')}</div>
        <div class="small">${esc(track ? track.artist : '')}</div>
        ${gap(10)}
        ${progressBar(demoProgress())}
        ${gap(8)}
        <div class="small">${esc(`${formatDuration(media.position)} / ${formatDuration(track ? track.durationMs : 0)} · ${media.playing ? 'playing' : 'paused'}`)}</div>`
    })
    : '';

  const body = `<div class="page">
    ${sectionCard({
      title: 'Volume',
      iconName: 'volume_up',
      body: `${progressBar(volumePct)}
        ${gap(8)}
        <p class="body-text" style="margin:0;color:var(--on-surface-variant)">${esc(volumeText)}</p>`
    })}
    ${demoSection}
    ${scanBarSlot()}
    ${actions.map((action, index) => accessibleCard({
      title: action.title,
      subtitle: action.subtitle,
      iconName: action.iconName,
      action: action.action,
      data: { index },
      label: action.title
    })).join('')}
    ${media.message != null ? sectionCard({
      body: `<p class="body-text" style="margin:0">${esc(media.message)}</p>`
    }) : ''}
    ${footerNote('Play, pause and track controls are sent as standard media keys to whichever app owns the active media session. If nothing is playing, Android ignores them. The demo player simulates playback locally and is clearly labelled. Volume and mute are adjusted directly.')}
  </div>`;
  return screenScaffold('Media control', body);
}

function demoTrackDialogView() {
  const options = DEMO_TRACKS.map((track) => track.title).concat(['Cancel']);
  return modalShell({
    title: 'Choose demo track',
    message: 'Simulated playlist - no audio is played.',
    body: dialogOptionList(options, null)
  });
}

/* ========================== smart home ========================== */

const SMART_DEVICE_GROUPS = {
  light: 'Lights',
  fan: 'Fans',
  climate: 'Climate',
  switch: 'Plugs',
  input_boolean: 'Plugs'
};

const AUTOMATION_PRESETS = [
  {
    id: 'evening',
    label: 'Evening',
    description: 'Lights on, fan on',
    actions: [
      { domain: 'light', turnOn: true, description: 'Lights on' },
      { domain: 'fan', turnOn: true, description: 'Fan on' }
    ]
  },
  {
    id: 'away',
    label: 'Away',
    description: 'Everything off',
    actions: [
      { domain: 'switch', turnOn: false, description: 'Plugs off' },
      { domain: 'fan', turnOn: false, description: 'Fans off' },
      { domain: 'light', turnOn: false, description: 'Lights off' },
      { domain: 'climate', turnOn: false, description: 'Climate off' }
    ]
  },
  {
    id: 'comfort',
    label: 'Comfort',
    description: 'Fan on, climate on',
    actions: [
      { domain: 'fan', turnOn: true, description: 'Fan on' },
      { domain: 'climate', turnOn: true, description: 'Climate on' }
    ]
  }
];

function smartDefaultDevices() {
  return [
    { entityId: 'light.living_room', name: 'Living room light', domain: 'light', state: 'on', simulated: true, brightness: 70 },
    { entityId: 'light.bedroom', name: 'Bedroom light', domain: 'light', state: 'off', simulated: true, brightness: 40 },
    { entityId: 'fan.ceiling', name: 'Ceiling fan', domain: 'fan', state: 'off', simulated: true, fanSpeed: 30 },
    { entityId: 'climate.ac', name: 'Air conditioner', domain: 'climate', state: 'off', simulated: true, temperature: 24 },
    { entityId: 'switch.smart_plug', name: 'Smart plug', domain: 'switch', state: 'on', simulated: true }
  ];
}

let simSmartDevices = smartDefaultDevices();

function smartIsOn(device) {
  return ['on', 'playing', 'heat', 'cool', 'auto', 'dry', 'fan_only'].includes(String(device.state || '').toLowerCase());
}

function smartIsAvailable(device) {
  return device.state !== 'unavailable' && device.state !== 'unknown';
}

function smartStateLabel(device) {
  const state = String(device.state == null ? '' : device.state);
  let out = smartIsAvailable(device)
    ? (state ? state.charAt(0).toUpperCase() + state.slice(1) : '')
    : 'Unavailable';
  if (device.brightness != null) out += ` · ${device.brightness}% light`;
  if (device.fanSpeed != null) out += ` · ${device.fanSpeed}% speed`;
  if (device.temperature != null) out += ` · ${Math.trunc(Number(device.temperature))}°C`;
  return out;
}

function smartGroupLabel(domain) {
  return SMART_DEVICE_GROUPS[domain] || 'Other';
}

function smartDeviceTypeLabel(domain) {
  return domain === 'light' ? 'Light'
    : domain === 'fan' ? 'Fan'
      : domain === 'climate' ? 'Climate'
        : (domain === 'switch' || domain === 'input_boolean') ? 'Plug'
          : 'Device';
}

function smartIconFor(domain) {
  return domain === 'light' ? 'lightbulb'
    : domain === 'fan' ? 'air'
      : domain === 'climate' ? 'ac_unit'
        : domain === 'switch' ? 'power'
          : 'home';
}

function smartIsConfigured(saved) {
  return String(saved.smartHomeUrl || '').trim() !== '' && String(saved.smartHomeToken || '').trim() !== '';
}

function smartUsesSimulation(saved) {
  return !!saved.smartHomeDemoMode || !smartIsConfigured(saved);
}

function smartOrderedDevices() {
  const groups = [];
  const byLabel = new Map();
  for (const device of state.devices) {
    const label = smartGroupLabel(device.domain);
    if (!byLabel.has(label)) {
      const group = { label, devices: [] };
      byLabel.set(label, group);
      groups.push(group);
    }
    byLabel.get(label).devices.push(device);
  }
  return groups;
}

/** Mirrors SmartHomeRepository.refresh. Never performs network requests. */
function smartRefresh(saved) {
  if (smartUsesSimulation(saved)) {
    state.devices = clone(simSmartDevices);
    state.smartHome = Object.assign({}, state.smartHome, { status: 'DEMO', error: '' });
    return;
  }
  state.devices = [];
  state.smartHome = Object.assign({}, state.smartHome, { status: 'ERROR', error: HONEST_NO_HA });
}

function refreshSmartHomeForRoute() {
  smartRefresh(settings);
}

function smartUpdateSim(entityId, transform) {
  simSmartDevices = simSmartDevices.map((device) =>
    device.entityId === entityId ? transform(Object.assign({}, device)) : device);
  state.devices = clone(simSmartDevices);
}

function smartSetPower(device, on) {
  if (!smartIsAvailable(device)) {
    state.smartHome.message = `${device.name} is unavailable right now.`;
    return;
  }
  if (device.simulated) {
    smartUpdateSim(device.entityId, (target) => {
      if (target.domain === 'light') {
        target.state = on ? 'on' : 'off';
        if (on) target.brightness = target.brightness != null ? target.brightness : 100;
      } else if (target.domain === 'fan') {
        target.state = on ? 'on' : 'off';
        if (on) target.fanSpeed = target.fanSpeed != null ? target.fanSpeed : 40;
      } else if (target.domain === 'climate') {
        target.state = on ? 'heat' : 'off';
      } else {
        target.state = on ? 'on' : 'off';
      }
      return target;
    });
    state.smartHome.message = `Demo: "${device.name}" turned ${on ? 'on' : 'off'} locally. No real device changed.`;
    return;
  }
  state.smartHome.message = HONEST_NO_HA;
}

function smartAdjustBrightness(device, delta) {
  const target = clamp((device.brightness != null ? device.brightness : 50) + delta, 5, 100);
  if (!device.simulated) {
    state.smartHome.message = HONEST_NO_HA;
    return;
  }
  smartUpdateSim(device.entityId, (d) => Object.assign({}, d, { brightness: clamp(target, 1, 100), state: 'on' }));
  state.smartHome.message = `Demo: brightness of "${device.name}" set to ${target}%.`;
}

function smartAdjustFanSpeed(device, delta) {
  const target = clamp((device.fanSpeed != null ? device.fanSpeed : 50) + delta, 1, 100);
  if (!device.simulated) {
    state.smartHome.message = HONEST_NO_HA;
    return;
  }
  smartUpdateSim(device.entityId, (d) => Object.assign({}, d, { fanSpeed: clamp(target, 1, 100), state: 'on' }));
  state.smartHome.message = `Demo: fan speed of "${device.name}" set to ${target}%.`;
}

function smartAdjustTemperature(device, delta) {
  const target = clamp((device.temperature != null ? Number(device.temperature) : 22) + delta, 16, 30);
  if (!device.simulated) {
    state.smartHome.message = HONEST_NO_HA;
    return;
  }
  smartUpdateSim(device.entityId, (d) => Object.assign({}, d, { temperature: clamp(target, 16, 30), state: 'heat' }));
  state.smartHome.message = `Demo: temperature of "${device.name}" set to ${Math.trunc(target)}°C.`;
}

function smartApplyPreset(preset, saved) {
  if (smartUsesSimulation(saved)) {
    let changed = 0;
    for (const action of preset.actions) {
      simSmartDevices = simSmartDevices.map((device) => {
        if (device.domain !== action.domain) return device;
        changed++;
        const next = Object.assign({}, device);
        if (!action.turnOn) {
          next.state = 'off';
        } else if (device.domain === 'climate') {
          next.state = 'heat';
          next.temperature = device.temperature != null ? device.temperature : 22;
        } else if (device.domain === 'light') {
          next.state = 'on';
          next.brightness = device.brightness != null ? device.brightness : 100;
        } else if (device.domain === 'fan') {
          next.state = 'on';
          next.fanSpeed = device.fanSpeed != null ? device.fanSpeed : 40;
        } else {
          next.state = 'on';
        }
        return next;
      });
    }
    state.devices = clone(simSmartDevices);
    state.smartHome.message = `Demo: ${preset.label} applied to ${changed} simulated devices.`;
    return;
  }
  state.smartHome.message = `${preset.label} was not sent: this static browser model cannot contact Home Assistant. No devices were changed.`;
}

function smartHandleDeviceChoice(device, choice) {
  if (choice === 1) smartSetPower(device, !smartIsOn(device));
  else if (choice === 2) {
    if (device.domain === 'light') smartAdjustBrightness(device, 10);
    else if (device.domain === 'fan') smartAdjustFanSpeed(device, 10);
    else if (device.domain === 'climate') smartAdjustTemperature(device, 1);
  } else if (choice === 3) {
    if (device.domain === 'light') smartAdjustBrightness(device, -10);
    else if (device.domain === 'fan') smartAdjustFanSpeed(device, -10);
    else if (device.domain === 'climate') smartAdjustTemperature(device, -1);
  }
}

function screenSmartHome() {
  const smart = state.smartHome;
  const status = smart.status;
  const draftDemo = !!state.smartHomeDemoDraft;
  const groups = smartOrderedDevices();
  const orderedDevices = groups.flatMap((group) => group.devices);
  const presetIndex = orderedDevices.length;

  let chip;
  if (status === 'CONNECTED') chip = statusChip('Home Assistant', 'good', 'cloud_queue');
  else if (status === 'LOADING') chip = statusChip('Connecting…', 'neutral');
  else if (status === 'ERROR') chip = statusChip('Connection error', 'bad', 'cloud_off');
  else chip = statusChip('Demo mode', 'warn', 'cloud_off');

  const chipRow = `<div class="row" style="gap:8px">${chip}${draftDemo ? '<span class="small">Devices are simulated</span>' : ''}</div>`;

  const messageCard = smart.message != null
    ? sectionCard({
      body: `<p class="body-text" style="margin:0">${esc(smart.message)}</p>
        ${gap(10)}
        ${bigButton({ label: 'Dismiss', action: 'smart-clear-message', style: 'surface', scan: false })}`
    })
    : '';

  let devicesHtml = '';
  if (state.devices.length > 0) {
    const onCount = state.devices.filter(smartIsOn).length;
    const domainCounts = [
      ['light', 'lights'],
      ['fan', 'fans'],
      ['climate', 'climate'],
      ['switch', 'plugs']
    ].map(([domain, label]) => `${state.devices.filter((d) => d.domain === domain).length} ${label}`).join(' · ');

    let cards = '';
    for (const group of groups) {
      cards += `<h3 class="title-small" style="margin:12px 0 4px;color:var(--primary);font-size:.875rem">${esc(group.label)}</h3>`;
      for (const device of group.devices) {
        cards += accessibleCard({
          title: device.name,
          subtitle: `${device.simulated ? 'Simulated' : 'Home Assistant'} · ${smartStateLabel(device)}`,
          iconName: smartIconFor(device.domain),
          action: 'smart-device',
          data: { entity: device.entityId },
          label: device.name,
          extraClass: smartIsOn(device) ? 'on-highlight' : ''
        });
      }
    }
    cards += accessibleCard({
      title: 'Automation presets',
      subtitle: AUTOMATION_PRESETS.map((preset) => preset.label).join(', '),
      iconName: 'home',
      action: 'smart-presets',
      label: 'Automation presets'
    });

    devicesHtml = `${sectionCard({
      title: 'Overview',
      iconName: 'home',
      body: `<p class="body-large" style="margin:0;font-weight:600">${esc(`${state.devices.length} devices · ${onCount} on`)}</p>
        ${gap(4)}
        <p class="small" style="margin:0">${esc(domainCounts)}</p>
        ${gap(4)}
        <p class="small" style="margin:0">${esc(status === 'DEMO'
          ? 'All devices are simulated; no real home is controlled.'
          : 'Devices come from your Home Assistant server.')}</p>`
    })}
      ${scanBarSlot()}
      ${cards}`;
  } else {
    const emptyText = status === 'LOADING'
      ? 'Contacting Home Assistant…'
      : status === 'ERROR'
        ? (smart.error || HONEST_NO_HA)
        : 'No devices yet. Press refresh.';
    devicesHtml = sectionCard({
      body: `<p class="body-text" style="margin:0">${esc(emptyText)}</p>
        ${gap(12)}
        ${bigButton({ label: 'Refresh devices', iconName: 'refresh', action: 'smart-refresh', scan: false })}`
    });
  }

  const configHtml = state.smartHomeExpanded
    ? `${gap(14)}
      ${field({
        id: 'smart-url',
        label: 'Home Assistant address',
        value: state.smartHomeUrlDraft,
        placeholder: 'https://homeassistant.local:8123',
        bind: 'smartHomeUrl',
        type: 'url',
        supporting: 'Use https whenever the server is reachable outside your home.'
      })}
      ${gap(10)}
      ${field({
        id: 'smart-token',
        label: 'Long-lived access token',
        value: state.smartHomeTokenDraft,
        bind: 'smartHomeToken',
        type: 'password',
        supporting: "Create it in Home Assistant: Profile → Security. Stored only in this app's private storage."
      })}
      ${gap(12)}
      ${bigButton({ label: 'Save connection', action: 'smart-save', scan: false })}`
    : '';

  const connectionSubtitle = settings.smartHomeDemoMode
    ? 'Demo mode is on'
    : String(settings.smartHomeUrl || '').trim() === ''
      ? 'Not configured'
      : settings.smartHomeUrl;

  const body = `<div class="page">
    ${chipRow}
    ${messageCard}
    ${devicesHtml}
    ${sectionCard({
      title: 'Connection',
      subtitle: connectionSubtitle,
      iconName: 'settings',
      body: `${settingToggleRow({
        title: 'Demo mode',
        description: 'Simulated devices, nothing is sent to a real home',
        checked: draftDemo,
        action: 'smart-draft-demo'
      })}
        ${gap(8)}
        ${bigButton({
          label: state.smartHomeExpanded ? 'Hide connection settings' : 'Configure Home Assistant',
          action: 'smart-toggle-config',
          style: 'surface',
          scan: false
        })}
        ${configHtml}`
    })}
    ${footerNote("Home Assistant integration uses its REST API directly from this phone. The token is kept in app-private DataStore; use a restricted, revocable token and HTTPS. Demo cards are clearly marked and never claim a real device changed.")}
  </div>`;
  return screenScaffold('Smart home', body);
}

function smartDeviceDialogView() {
  const device = state.flags.pendingSmartDevice;
  if (!device) return '';
  const options = ['Cancel', smartIsOn(device) ? 'Turn off' : 'Turn on'];
  if (device.domain === 'light') options.push('Brighter', 'Dimmer');
  else if (device.domain === 'fan') options.push('Faster', 'Slower');
  else if (device.domain === 'climate') options.push('Warmer', 'Cooler');
  const message = `${smartDeviceTypeLabel(device.domain)} · ${smartStateLabel(device)} · ${device.simulated ? 'Simulated' : 'Home Assistant'}`;
  return modalShell({
    title: device.name,
    message,
    body: dialogOptionList(options, null)
  });
}

function smartPresetDialogView() {
  const options = AUTOMATION_PRESETS.map((preset) => `${preset.label} · ${preset.description}`).concat(['Cancel']);
  const message = state.smartHomeDemoDraft
    ? 'Applied to simulated devices only.'
    : 'Sent to your Home Assistant devices.';
  return modalShell({
    title: 'Automation presets',
    message,
    body: dialogOptionList(options, null)
  });
}

/* ========================== emergency =========================== */

function emergencyHasContact() {
  return String(settings.emergencyContactNumber || '').trim() !== '';
}

function emergencyContactNameOr() {
  const name = String(settings.emergencyContactName || '');
  return name.trim() === '' ? 'emergency contact' : name;
}

function emergencyCurrentMessage() {
  const index = ((Number(state.emergency.messageIndex) || 0) % EMERGENCY_MESSAGES.length + EMERGENCY_MESSAGES.length) % EMERGENCY_MESSAGES.length;
  return EMERGENCY_MESSAGES[index];
}

function emergencyOptions() {
  const hasContact = emergencyHasContact();
  const editing = !!state.emergency.editing;
  const practiceMode = !!state.emergency.practiceMode;
  return [
    hasContact ? `Call ${emergencyContactNameOr()}` : 'Set emergency contact',
    'Send emergency message',
    editing ? 'Close contact editor' : 'Edit emergency contact',
    'Change emergency message',
    practiceMode ? 'Practice mode: on' : 'Practice mode: off'
  ];
}

function openEmergencyCallConfirm() {
  openDialog({
    title: 'Call emergency contact?',
    message: `${String(settings.emergencyContactName || '').trim() === '' ? 'Emergency contact' : settings.emergencyContactName} · ${settings.emergencyContactNumber}`,
    options: ['Cancel', 'Call now'],
    destructiveIndex: 1,
    onSelect(index) {
      if (index === 1) {
        if (state.emergency.practiceMode) {
          state.emergency.practiceCall = {
            status: 'active',
            name: settings.emergencyContactName,
            number: settings.emergencyContactNumber,
            message: ''
          };
          state.emergency.resultMessage = 'Practice mode: simulated call started. Nothing was dialled.';
        } else {
          state.emergency.resultMessage = HONEST_NO_CALL;
        }
      }
      render();
    }
  });
}

function openEmergencyMessageConfirm() {
  const messageText = emergencyCurrentMessage();
  const to = String(settings.emergencyContactName || '').trim() === ''
    ? settings.emergencyContactNumber
    : settings.emergencyContactName;
  openDialog({
    title: 'Send emergency message?',
    message: `To ${to}: "${messageText}"`,
    options: ['Cancel', 'Send now'],
    destructiveIndex: 1,
    onSelect(index) {
      if (index === 1) {
        state.emergency.resultMessage = state.emergency.practiceMode
          ? 'Practice mode: message saved locally. Nothing was sent.'
          : HONEST_NO_SMS;
      }
      render();
    }
  });
}

function screenEmergency() {
  const em = state.emergency;
  const hasContact = emergencyHasContact();
  const options = emergencyOptions();
  const messageText = emergencyCurrentMessage();
  const contactSummary = [em.draftName, em.draftNumber]
    .filter((value) => String(value || '').trim() !== '')
    .join(' · ') || 'Name and number are stored only on this phone';
  const practice = em.practiceCall;
  const practiceActive = practice && practice.status === 'active';

  const editingHtml = em.editing
    ? sectionCard({
      title: 'Emergency contact',
      iconName: 'emergency',
      body: `${field({
        id: 'emergency-name',
        label: 'Contact name',
        value: em.draftName,
        bind: 'emergencyName'
      })}
        ${gap(10)}
        ${field({
          id: 'emergency-number',
          label: 'Phone number',
          value: em.draftNumber,
          bind: 'emergencyNumber',
          type: 'tel'
        })}
        ${gap(12)}
        ${bigButton({ label: 'Save contact', action: 'emergency-save', scan: false })}`
    })
    : '';

  const allowCallHtml = !runtime.callPermission
    ? bigButton({
      label: 'Allow one-press calling',
      subtitle: 'Without it, calls open in your dialer',
      action: 'emergency-allow-call',
      style: 'surface',
      scan: false
    })
    : '';

  const resultHtml = em.resultMessage != null
    ? sectionCard({
      body: `<p class="body-text" style="margin:0">${esc(em.resultMessage)}</p>
        ${gap(10)}
        ${bigButton({ label: 'Dismiss', action: 'emergency-dismiss-result', style: 'surface', scan: false })}`
    })
    : '';

  const practiceHtml = (em.practiceMode && practice && practice.status !== 'idle')
    ? sectionCard({
      title: 'Practice call status',
      iconName: 'call',
      body: `<p class="body-text" style="margin:0">${esc(practiceActive
        ? `Simulated call to ${practice.name || practice.number}. No call is being placed.`
        : (practice.message || ''))}</p>
        ${gap(10)}
        ${bigButton({
          label: practiceActive ? 'Cancel simulated call' : 'Dismiss',
          action: 'emergency-practice-action',
          style: 'surface',
          scan: false
        })}`
    })
    : '';

  const body = `<div class="page">
    ${sectionCard({
      title: 'Deliberate by design',
      subtitle: 'Every emergency action asks first',
      iconName: 'warning',
      body: `<p class="body-text" style="margin:0;color:var(--on-surface-variant)">A confirmation appears before anything is called or sent, and Cancel is the first option so an accidental press cannot trigger it.</p>`
    })}
    ${scanBarSlot()}
    ${bigButton({
      label: options[0],
      subtitle: hasContact ? settings.emergencyContactNumber : 'No contact configured yet',
      iconName: 'call',
      action: 'emergency-action',
      data: { index: 0 },
      style: 'error'
    })}
    ${bigButton({
      label: options[1],
      subtitle: messageText,
      iconName: 'send',
      action: 'emergency-action',
      data: { index: 1 }
    })}
    ${accessibleCard({
      title: options[2],
      subtitle: contactSummary,
      iconName: 'edit',
      action: 'emergency-action',
      data: { index: 2 },
      label: options[2]
    })}
    ${accessibleCard({
      title: options[3],
      subtitle: `Cycles through ${EMERGENCY_MESSAGES.length} predefined messages`,
      iconName: 'edit',
      action: 'emergency-action',
      data: { index: 3 },
      label: options[3]
    })}
    ${accessibleCard({
      title: options[4],
      subtitle: 'Simulated call and local message; nothing leaves this phone',
      iconName: 'warning',
      action: 'emergency-action',
      data: { index: 4 },
      label: options[4]
    })}
    ${sectionCard({
      title: 'Message preview',
      iconName: 'send',
      body: `<p class="body-large" style="margin:0">${esc(messageText)}</p>`
    })}
    ${editingHtml}
    ${allowCallHtml}
    ${resultHtml}
    ${practiceHtml}
    ${footerNote("This screen calls and messages a person you choose. For public emergency services, use your phone's emergency dialer. SwitchControl cannot contact emergency services on its own.")}
  </div>`;
  return screenScaffold('Emergency', body);
}

/* =========================== bindings =========================== */

registerBinding('callsQuery', (value) => {
  state.callsQuery = value;
});

registerBinding('messageRecipientNumber', (value) => {
  state.recipient = { name: '', number: value };
});

registerBinding('messageText', (value) => {
  state.messageText = value;
});

registerBinding('phraseQuery', (value) => {
  state.phraseQuery = value;
});

registerBinding('smartHomeUrl', (value) => {
  state.smartHomeUrlDraft = value;
});

registerBinding('smartHomeToken', (value) => {
  state.smartHomeTokenDraft = value;
});

registerBinding('emergencyName', (value) => {
  state.emergency.draftName = value;
});

registerBinding('emergencyNumber', (value) => {
  state.emergency.draftNumber = value;
});

/* ============================ actions =========================== */

registerActions({
  /* calls */
  'calls-item': (data) => {
    const item = callsItems()[Number(data.index)];
    if (!item) return;
    if (!item.contact) openDialPad();
    else openCallConfirm(item.contact);
  },
  'calls-allow-contacts': () => {
    runtime.contactsPermission = true;
    state.callsMessage = 'Contacts access is simulated in this browser model. Example contacts are shown; nothing was read from your device.';
    render();
  },
  'calls-allow-call': () => {
    runtime.callPermission = true;
    state.callsMessage = 'One-press calling is now allowed.';
    render();
  },
  'calls-dismiss-message': () => {
    state.callsMessage = null;
    render();
  },
  'calls-dismiss-status': () => {
    state.callState = { status: 'idle', name: '', number: '', message: '' };
    render();
  },
  'calls-cancel-call': () => {
    const active = state.callState;
    if (!active || active.status !== 'active') return;
    const who = active.name || active.number;
    state.callState = {
      status: 'finished',
      name: '',
      number: '',
      message: `Simulated call to ${who} cancelled.`
    };
    render();
  },
  'dial-key': (data) => {
    const key = data.key;
    if (key === 'Delete') {
      state.dialNumber = String(state.dialNumber || '').slice(0, -1);
      render();
      return;
    }
    if (key === 'Cancel') {
      state.dialNumber = '';
      closeModal();
      return;
    }
    if (key === 'Call') {
      const raw = String(state.dialNumber || '');
      if (raw.trim() === '') return;
      const contact = { id: -1, name: formatPhoneNumber(raw), number: raw };
      state.dialNumber = '';
      state.modal = null;
      openCallConfirm(contact);
      return;
    }
    state.dialNumber = String(state.dialNumber || '') + key;
    render();
  },

  /* messages */
  'messages-recipient': () => {
    if (runtime.contactsPermission) messagesOpenPicker();
  },
  'messages-phrase': (data) => {
    const phrase = currentPhrases()[Number(data.index)];
    if (phrase == null) return;
    state.messageText = phrase;
    render();
  },
  'messages-allow-contacts': () => {
    runtime.contactsPermission = true;
    render();
  },
  'messages-allow-sms': () => {
    runtime.smsPermission = true;
    render();
  },
  'messages-keyboard': () => {
    openKeyboardModal();
  },
  'messages-send': () => {
    messagesOpenConfirm();
  },
  'messages-toggle-demo': () => {
    messagesSetDemoMode(!state.demoMode);
  },
  'messages-save-phrase': () => {
    messagesSavePhrase();
  },
  'messages-clear-phrases': () => {
    messagesClearPhrases();
  },
  'messages-toggle-favourite': () => {
    messagesToggleFavourite();
  },
  'messages-dismiss-result': () => {
    state.messageResult = null;
    render();
  },
  'messages-open-conversation': (data) => {
    const address = data.address;
    const conversation = state.conversations.find((item) => item.address === address);
    if (!conversation) return;
    state.recipient = { name: conversation.displayName || '', number: conversation.address };
    state.openConversation = clone(conversation);
    render();
  },
  'keyboard-suggestion': (data) => {
    const suggestion = wordAssistSuggestions(state.messageText, 4)[Number(data.index)];
    if (!suggestion) return;
    state.messageText = wordAssistApply(state.messageText, suggestion);
    render();
  },
  'keyboard-key': (data) => {
    const key = data.key;
    if (key === 'Shift') {
      state.keyboardShift = !state.keyboardShift;
      render();
      return;
    }
    if (key === 'Speak') {
      speak(String(state.messageText || '').trim() === '' ? 'Nothing to speak yet.' : state.messageText, settings.speechRate, settings.speechVolume);
      return;
    }
    if (key === 'Done') {
      state.keyboardShift = false;
      closeModal();
      return;
    }
    state.messageText = applyComposerKey(String(state.messageText || ''), key, !!state.keyboardShift);
    if (state.keyboardShift && key !== 'Space' && key !== 'Delete') state.keyboardShift = false;
    render();
  },

  /* media */
  'media-play-pause': () => {
    if (state.media.demoMode) {
      state.media.playing = !state.media.playing;
      updateMediaRuntime();
    } else {
      state.media.message = HONEST_NO_MEDIA;
    }
    render();
  },
  'media-next': () => {
    if (state.media.demoMode) {
      if (DEMO_TRACKS.length > 0) {
        state.media.track = (state.media.track + 1) % DEMO_TRACKS.length;
        state.media.position = 0;
      }
    } else {
      state.media.message = HONEST_NO_MEDIA;
    }
    render();
  },
  'media-previous': () => {
    if (state.media.demoMode) {
      if (DEMO_TRACKS.length > 0) {
        state.media.track = (state.media.track - 1 + DEMO_TRACKS.length) % DEMO_TRACKS.length;
        state.media.position = 0;
      }
    } else {
      state.media.message = HONEST_NO_MEDIA;
    }
    render();
  },
  'media-volume-up': () => {
    state.media.volume = clamp(state.media.volume + 1, 0, state.media.maxVolume);
    state.media.message = `Media volume: ${state.media.volume} of ${state.media.maxVolume}`;
    render();
  },
  'media-volume-down': () => {
    state.media.volume = clamp(state.media.volume - 1, 0, state.media.maxVolume);
    state.media.message = `Media volume: ${state.media.volume} of ${state.media.maxVolume}`;
    render();
  },
  'media-mute': () => {
    state.media.muted = !state.media.muted;
    state.media.message = state.media.muted ? 'Media muted.' : 'Media unmuted.';
    render();
  },
  'media-toggle-demo': () => {
    state.media.demoMode = !state.media.demoMode;
    updateMediaRuntime();
    render();
  },
  'media-choose-track': () => {
    openModal({
      type: 'demo-track',
      scanEnabled: true,
      onSelect(index) {
        mediaDemoSelect(Number(index));
        render();
      }
    });
  },

  /* smart home */
  'smart-device': (data) => {
    const device = state.devices.find((item) => item.entityId === data.entity);
    if (!device) return;
    const snapshot = clone(device);
    state.flags.pendingSmartDevice = snapshot;
    openModal({
      type: 'smart-device',
      scanEnabled: true,
      onDismiss() { state.flags.pendingSmartDevice = null; },
      onSelect(index) {
        const pending = state.flags.pendingSmartDevice || snapshot;
        state.flags.pendingSmartDevice = null;
        if (index >= 1) smartHandleDeviceChoice(pending, index);
        render();
      }
    });
  },
  'smart-presets': () => {
    openModal({
      type: 'smart-preset',
      scanEnabled: true,
      onSelect(index) {
        const preset = AUTOMATION_PRESETS[index];
        if (preset) smartApplyPreset(preset, settings);
        render();
      }
    });
  },
  'smart-clear-message': () => {
    state.smartHome.message = null;
    render();
  },
  'smart-refresh': () => {
    smartRefresh(settings);
    render();
  },
  'smart-draft-demo': () => {
    state.smartHomeDemoDraft = !state.smartHomeDemoDraft;
    render();
  },
  'smart-toggle-config': () => {
    state.smartHomeExpanded = !state.smartHomeExpanded;
    render();
  },
  'smart-save': () => {
    const demo = !!state.smartHomeDemoDraft;
    updateSettings((s) => Object.assign(s, {
      smartHomeUrl: String(state.smartHomeUrlDraft || '').trim(),
      smartHomeToken: String(state.smartHomeTokenDraft || '').trim(),
      smartHomeDemoMode: demo
    }), { render: false });
    state.smartHomeDemoDraft = !!settings.smartHomeDemoMode;
    state.smartHomeUrlDraft = settings.smartHomeUrl;
    state.smartHomeTokenDraft = settings.smartHomeToken;
    smartRefresh(settings);
    render();
  },

  /* emergency */
  'emergency-action': (data) => {
    const index = Number(data.index);
    const hasContact = emergencyHasContact();
    if (index === 0) {
      if (hasContact) openEmergencyCallConfirm();
      else { state.emergency.editing = true; render(); }
      return;
    }
    if (index === 1) {
      if (hasContact) openEmergencyMessageConfirm();
      else { state.emergency.editing = true; render(); }
      return;
    }
    if (index === 2) state.emergency.editing = !state.emergency.editing;
    else if (index === 3) state.emergency.messageIndex = (state.emergency.messageIndex + 1) % EMERGENCY_MESSAGES.length;
    else if (index === 4) state.emergency.practiceMode = !state.emergency.practiceMode;
    render();
  },
  'emergency-save': () => {
    updateSettings((s) => Object.assign(s, {
      emergencyContactName: String(state.emergency.draftName || '').trim(),
      emergencyContactNumber: String(state.emergency.draftNumber || '').trim()
    }), { render: false });
    state.emergency.draftName = settings.emergencyContactName;
    state.emergency.draftNumber = settings.emergencyContactNumber;
    state.emergency.editing = false;
    state.emergency.resultMessage = 'Emergency contact saved.';
    render();
  },
  'emergency-allow-call': () => {
    runtime.callPermission = true;
    state.emergency.resultMessage = 'One-press calling is allowed.';
    render();
  },
  'emergency-dismiss-result': () => {
    state.emergency.resultMessage = null;
    render();
  },
  'emergency-practice-action': () => {
    const practice = state.emergency.practiceCall;
    if (!practice) return;
    if (practice.status === 'active') {
      const who = practice.name || practice.number;
      state.emergency.practiceCall = {
        status: 'finished',
        name: '',
        number: '',
        message: `Simulated call to ${who} cancelled.`
      };
    } else {
      state.emergency.practiceCall = { status: 'idle', name: '', number: '', message: '' };
    }
    render();
  }
});

