'use strict';

/* ============================================================
   SwitchControl browser model - profile screens
   Sign in, optional local PIN setup, profile and stored preferences.
   Mirrors the Android Compose screens.
   ============================================================ */

function loginGreeting() {
  return settings.displayName.trim() === ''
    ? 'SwitchControl runs entirely on this device.'
    : `Hi ${settings.displayName}. SwitchControl runs entirely on this device.`;
}

/**
 * Scannable PIN keypad: digits 1-9 in a 3x3 grid, then 0, Delete and the
 * screen's extra action. DOM order matches the Android scan index order.
 */
function pinPadHtml({ extraLabel, extraAction, digitAction, deleteAction }) {
  const digit = (value) => bigButton({
    label: value,
    action: digitAction,
    data: { key: value },
    labelAttr: value
  });
  const digits = ['1', '2', '3', '4', '5', '6', '7', '8', '9'].map(digit).join('');
  return `<div class="pin-grid">
    ${digits}
    ${digit('0')}
    ${bigButton({ label: 'Delete', action: deleteAction, labelAttr: 'Delete' })}
    ${bigButton({ label: extraLabel, action: extraAction, labelAttr: extraLabel })}
  </div>`;
}

/* ----------------------------- login ----------------------------- */

function screenLogin() {
  const hasPin = settings.pinHash.trim() !== '';
  const cardBody = `<p class="body-text" style="margin:0">${esc(loginGreeting())}</p>
    <div style="height:10px"></div>
    ${hasPin ? `<div class="pin-dots">${esc('•'.repeat(state.loginPin.length) || 'Enter PIN')}</div>
      <div class="small">${esc(`${state.loginPin.length} of 8 digits`)}</div>
      ${state.loginError ? `<p class="small" style="margin:0;color:var(--error)">${esc(state.loginError)}</p>` : ''}`
    : `<p class="small" style="margin:0">No PIN is set. Continue as a guest, or create a PIN to lock the app at launch.</p>`}`;

  const actionPart = hasPin
    ? `${pinPadHtml({
      extraLabel: 'Unlock',
      extraAction: 'login-unlock',
      digitAction: 'login-key',
      deleteAction: 'login-del'
    })}
      ${accessibleCard({
        title: 'Reset app lock',
        subtitle: 'Forgot the PIN? Removes the lock but keeps your data.',
        iconName: 'lock_open',
        action: 'login-reset',
        data: { index: 12 },
        label: 'Reset app lock'
      })}`
    : `${bigButton({
      label: 'Continue without a PIN',
      subtitle: 'Opens the app as a guest',
      iconName: 'lock_open',
      action: 'login-guest',
      data: { index: 0 },
      labelAttr: 'Continue without a PIN'
    })}
      ${bigButton({
        label: 'Create a PIN',
        subtitle: 'Ask for it at launch',
        iconName: 'lock',
        action: 'login-create-pin',
        data: { index: 1 },
        labelAttr: 'Create a PIN'
      })}`;

  const body = `<div class="page">
    ${sectionCard({
      title: 'Welcome back',
      subtitle: 'Local profile · no account',
      iconName: 'lock',
      body: cardBody
    })}
    ${scanBarSlot()}
    ${actionPart}
    <p class="small" style="margin:0">This is a local convenience lock, not encryption. It keeps the interface closed but does not encrypt the app's files. The PIN is stored only as a salted hash.</p>
  </div>`;
  return screenScaffold('Sign in', body, { back: false });
}

async function loginTryUnlock() {
  if (state.loginBusy) return;
  const pin = state.loginPin;
  const expected = settings.pinHash;
  const salt = settings.pinSalt;
  state.loginBusy = true;
  const digest = await hashPin(pin, salt);
  if (state.current !== 'login') return;
  state.loginBusy = false;
  if (digest === expected) {
    runtime.unlocked = true;
    onUnlocked();
    return;
  }
  state.loginError = 'That PIN is not correct. Try again.';
  state.loginPin = '';
  render();
}

function openResetAppLockDialog() {
  openDialog({
    title: 'Reset app lock?',
    message: 'The PIN will be removed and the app will open without it. Your settings and messages are kept.',
    options: ['Cancel', 'Reset app lock'],
    destructiveIndex: 1,
    onSelect(index) {
      if (index === 1) {
        // Clearing the lock opens the app at once, exactly like the Android screen.
        updateSettings((s) => Object.assign(s, { pinHash: '', pinSalt: '' }), { render: false });
        runtime.unlocked = true;
        onUnlocked();
      } else {
        render();
      }
    }
  });
}

/* --------------------------- PIN setup --------------------------- */

function screenPinSetup() {
  const firstStep = state.pinFirst == null;
  const extraLabel = firstStep ? 'Continue' : 'Save PIN';
  const cardBody = `<div class="pin-dots">${esc('•'.repeat(state.pinDraft.length) || 'Enter PIN')}</div>
    <div class="small">${esc(firstStep
    ? 'This PIN is asked for at launch. You can reset it later if you forget it.'
    : 'Enter the same PIN again to save it.')}</div>
    ${state.pinError ? `<p class="small" style="margin:0;color:var(--error)">${esc(state.pinError)}</p>` : ''}`;

  const body = `<div class="page">
    ${sectionCard({
      title: firstStep ? 'Choose a PIN' : 'Confirm your PIN',
      subtitle: '4 to 8 digits',
      iconName: 'lock',
      body: cardBody
    })}
    ${scanBarSlot()}
    ${pinPadHtml({
      extraLabel,
      extraAction: 'pin-extra',
      digitAction: 'pin-digit',
      deleteAction: 'pin-del'
    })}
    ${accessibleCard({
      title: 'Cancel',
      subtitle: 'Leave the PIN unchanged',
      iconName: 'lock',
      action: 'pin-cancel',
      data: { index: 12 },
      label: 'Cancel'
    })}
    <p class="small" style="margin:0">The PIN is stored only as a salted hash. This is a convenience lock, not encryption of the app's data.</p>
  </div>`;
  return screenScaffold('App lock', body);
}

async function pinSetupProceed() {
  if (state.pinBusy) return;
  const pin = state.pinDraft;
  if (!isValidPin(pin)) {
    state.pinError = 'Use 4 to 8 digits.';
    render();
    return;
  }
  if (state.pinFirst == null) {
    state.pinFirst = pin;
    state.pinDraft = '';
    state.pinError = '';
    render();
    return;
  }
  if (state.pinFirst !== pin) {
    state.pinError = 'The PINs do not match. Enter the first PIN again.';
    state.pinFirst = null;
    state.pinDraft = '';
    render();
    return;
  }
  state.pinBusy = true;
  const salt = newSalt();
  const hash = await hashPin(pin, salt);
  if (state.current !== 'pin_setup') return;
  state.pinBusy = false;
  updateSettings((s) => Object.assign(s, { pinSalt: salt, pinHash: hash }), { render: false });
  runtime.unlocked = true;
  // Android pops back to Profile or Sign in; the saved PIN takes effect there.
  goBack();
}

/* ---------------------------- profile ---------------------------- */

function screenProfile() {
  const displayName = settings.displayName.trim() === '' ? 'Your profile' : settings.displayName;
  const avatarName = settings.displayName.trim() === '' ? 'SwitchControl user' : settings.displayName;
  const source = sourceById(settings.switchSource);
  const strategy = strategyById(settings.scanStrategy);
  const theme = themeLabel(settings.themeMode);
  const nameDraft = state.nameDraft;

  const actions = [
    {
      title: 'Save display name',
      subtitle: nameDraft.trim() || 'No name entered',
      iconName: 'badge'
    },
    {
      title: 'Appearance & accessibility',
      subtitle: 'Theme, text and button size, contrast, motion',
      iconName: 'palette'
    },
    {
      title: 'Switch input',
      subtitle: `${settings.switchKeyLabel} · ${source.label}`,
      iconName: 'touch'
    },
    {
      title: 'Scanning',
      subtitle: `${formatSeconds(settings.scanIntervalMs)} · ${strategy.label}`,
      iconName: 'speed'
    },
    {
      title: 'Set or change PIN',
      subtitle: settings.pinHash.trim() === '' ? 'No app lock yet' : 'App lock is on',
      iconName: 'lock'
    },
    {
      title: 'Remove app lock',
      subtitle: settings.pinHash.trim() === '' ? 'No PIN is set' : 'Open the app without a PIN',
      iconName: 'lock'
    },
    {
      title: 'Lock now',
      subtitle: settings.pinHash.trim() === '' ? 'Set a PIN first' : 'Ask for the PIN again',
      iconName: 'lock'
    },
    {
      title: 'Reset profile',
      subtitle: 'Clears the display name and saved phrases',
      iconName: 'restart'
    }
  ];

  const body = `<div class="page">
    ${sectionCard({
      body: `<div class="row nowrap" style="gap:16px">
        <div class="avatar" aria-hidden="true">${esc(initials(avatarName))}</div>
        <div class="col" style="gap:2px;flex:1;min-width:0">
          <div style="font-size:1.375rem;font-weight:600;line-height:1.3;overflow-wrap:anywhere">${esc(displayName)}</div>
          <div class="small">Stored only on this device</div>
        </div>
      </div>`
    })}

    ${sectionCard({
      title: 'Display name',
      iconName: 'person',
      body: field({
        id: 'profile-name',
        label: 'Name',
        value: nameDraft,
        bind: 'profileName',
        supporting: 'Used for the greeting and avatar. Nothing is uploaded.'
      })
    })}

    ${sectionCard({
      title: 'Stored preferences',
      iconName: 'storage',
      body: `${summaryRow('Switch input', `${settings.switchKeyLabel} · ${source.label}`)}
        ${summaryRow('Scanning', `${formatSeconds(settings.scanIntervalMs)} · ${strategy.label} · ${directionLabel(settings.scanDirection)}`)}
        ${summaryRow('Saved phrases', `${settings.customPhrases.length} custom`)}
        ${summaryRow('Theme', theme)}
        ${summaryRow('Text size', `${Math.trunc(settings.fontScale * 100)}%`)}
        ${summaryRow('Feedback', feedbackSummary())}
        <div style="height:8px"></div>
        <p class="small" style="margin:0">These preferences are saved with Android DataStore and survive app restarts.</p>`
    })}

    ${scanBarSlot()}

    ${actions.map((action, index) => accessibleCard({
      title: action.title,
      subtitle: action.subtitle,
      iconName: action.iconName,
      action: 'profile-action',
      data: { index },
      label: action.title
    })).join('')}
  </div>`;
  return screenScaffold('Profile', body);
}

function openRemoveAppLockDialog() {
  openDialog({
    title: 'Remove app lock?',
    message: 'The PIN will be deleted and the app will open without it. Your other settings are kept.',
    options: ['Cancel', 'Remove app lock'],
    destructiveIndex: 1,
    onSelect(index) {
      if (index === 1) {
        updateSettings((s) => Object.assign(s, { pinHash: '', pinSalt: '' }));
      } else {
        render();
      }
    }
  });
}

function openResetProfileDialog() {
  openDialog({
    title: 'Reset profile?',
    message: 'The display name and every saved phrase will be cleared. Accessibility settings stay as they are.',
    options: ['Cancel', 'Reset profile'],
    destructiveIndex: 1,
    onSelect(index) {
      if (index === 1) {
        state.nameDraft = '';
        resetProfileSettings();
      } else {
        render();
      }
    }
  });
}

/* --------------------------- bindings ---------------------------- */

registerBinding('profileName', (value) => {
  state.nameDraft = value;
});

/* ---------------------------- actions ---------------------------- */

registerActions({
  'login-key': (data) => {
    if (state.loginBusy) return;
    if (state.loginPin.length >= 8) return;
    state.loginPin += String(data.key || '');
    state.loginError = '';
    render();
  },
  'login-del': () => {
    if (state.loginBusy) return;
    state.loginPin = state.loginPin.slice(0, -1);
    render();
  },
  'login-unlock': () => { loginTryUnlock(); },
  'login-reset': () => { openResetAppLockDialog(); },
  'login-guest': () => {
    runtime.unlocked = true;
    onUnlocked();
  },
  'login-create-pin': () => { go('pin_setup'); },

  'pin-digit': (data) => {
    if (state.pinBusy) return;
    if (state.pinDraft.length >= 8) return;
    state.pinDraft += String(data.key || '');
    state.pinError = '';
    render();
  },
  'pin-del': () => {
    if (state.pinBusy) return;
    state.pinDraft = state.pinDraft.slice(0, -1);
    render();
  },
  'pin-extra': () => { pinSetupProceed(); },
  'pin-cancel': () => {
    if (state.pinBusy) return;
    goBack();
  },

  'profile-action': (data) => {
    const index = Number(data.index);
    switch (index) {
      case 0:
        updateSettings((s) => Object.assign(s, { displayName: state.nameDraft.trim() }));
        break;
      case 1:
        go('appearance');
        break;
      case 2:
        go('switch_config');
        break;
      case 3:
        go('scan_speed');
        break;
      case 4:
        go('pin_setup');
        break;
      case 5:
        openRemoveAppLockDialog();
        break;
      case 6:
        if (settings.pinHash.trim() === '') go('pin_setup');
        else signOutToLogin();
        break;
      case 7:
        openResetProfileDialog();
        break;
      default:
        break;
    }
  }
});
