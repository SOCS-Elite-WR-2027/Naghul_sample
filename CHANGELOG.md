# Changelog

All notable commit-by-commit progressions for this project are documented in this file (most recent first).

---

## [d5913ca] - 2026-12-26 15:33:49 IST

- **Progression**: `aef319e` --> `8324ea0` --> `d5913ca`
- **Old Commit Hash**: `aef319e` (changelog commit: `8324ea0`)
- **New Commit Hash**: `d5913ca`
- **Timestamp (IST)**: `2026-12-26 15:33:49 IST`
- **Commit Message**: `chore: add all 12 Windows keylogger session logs`

### Progression Summary
Copied all 12 Windows keylogger session logs (45,124 bytes total, 2026-12-23 through 2026-12-24) into setup/keylogger/Windows/logs/.
Updated .gitignore with !setup/keylogger/Windows/logs/*.log so the requested session logs are tracked while other *.log files remain ignored.
Scanned all 12 logs before committing: no API tokens, emails, passwords, OTPs, payment terms, or 10-12 digit phone numbers were found.
Preserved all existing project files, APKs, README.md, and compiled-binary ignores.

### Keylogger Report
All 12 logs from 2026-12-23__19-28-34.log through 2026-12-24__22-00-18.log are now stored in setup/keylogger/Windows/logs/.
The newest file is 2026-12-24__22-00-18.log (3,063 bytes, modified 2026-12-24 22:12:36).
It predates this 2026-12-26 commit and records VS Code/OpenCode activity asking for both the web model and Android model.
The two earlier logs flagged for Chrome window titles (WhatsApp, Instagram) contained no secrets, emails, or phone numbers.

---

## [aef319e] - 2026-12-26 15:26:00 IST

- **Progression**: `0fe0cfd` --> `e652580` --> `aef319e`
- **Old Commit Hash**: `0fe0cfd` (changelog commit: `e652580`)
- **New Commit Hash**: `aef319e`
- **Timestamp (IST)**: `2026-12-26 15:26:00 IST`
- **Commit Message**: `chore: add setup agent template, assets, apk README, and web-model APK`

### Progression Summary
Added the Common-Template scaffolding: setup/ (commit agent, AGENTS.md, COMMIT_COMMAND.md, keylogger source/scripts with logs/.gitkeep), assets/, apk/README.md, Source-Code/README.md, opencode.json, and PROMPT.md.
Added web-model/SwitchControl.apk (2.73 MB signed release APK matching apk/SwitchControl.apk) as referenced by web-model/README.md.
Updated .gitignore to keep *.log, keylogger binaries, keystore files, keystore.properties, and SwitchControl-debug.apk excluded.
Preserved README.md, CHANGELOG.md, and existing project files.

### Keylogger Report
The newest log in Common-Template/setup/keylogger/Windows/logs/ is 2026-12-24__22-00-18.log (3,063 bytes, modified 2026-12-24 22:12:36).
It predates this 2026-12-26 commit and records VS Code/OpenCode activity asking for both the web model and Android model.
No new keylogger .log file was recorded for this upload session.
The changelog entry reflects only the verified log on disk without fabricating session activity.

---

## [0fe0cfd] - 2026-12-26 15:10:17 IST

- **Progression**: `f1ff2f0` --> `f743f39` --> `0fe0cfd`
- **Old Commit Hash**: `f1ff2f0` (changelog commit: `f743f39`)
- **New Commit Hash**: `0fe0cfd`
- **Timestamp (IST)**: `2026-12-26 15:10:17 IST`
- **Commit Message**: `feat: add full SwitchControl app, tests, docs, web-model, and signed release APK`

### Progression Summary
Added the full SwitchControl Android project (128 files under app/), Gradle wrapper/config, docs (including PROJECT_DOCUMENTATION.md), and static browser working model (7 files under web-model/).
Copied the signed release APK (2,858,467 bytes, SHA-256 F155AB385CC929B4609B1680D4A639824C64999202F5F9B857F17415F1AF77AE) into apk/SwitchControl.apk.
Kept secrets, local.properties, debug APKs (56.93 MB / 57.46 MB), build outputs, and nested Common-Template/ excluded.
Preserved the structured README.md, web-model/README.md, and CHANGELOG.md committed in f1ff2f0 and f743f39.

### Keylogger Report
The newest log in Common-Template/setup/keylogger/Windows/logs/ is 2026-12-24__22-00-18.log (3,063 bytes, modified 2026-12-24 22:12:36).
It predates this 2026-12-26 commit and records VS Code/OpenCode activity asking for both the web model and Android model.
No new keylogger .log file was recorded for this upload session.
The changelog entry reflects only the verified log on disk without fabricating session activity.

---

## [f1ff2f0] - 2026-12-26 14:44:45 IST

- **Progression**: `b2fa7d8` --> `f1ff2f0`
- **Old Commit Hash**: `b2fa7d8`
- **New Commit Hash**: `f1ff2f0`
- **Timestamp (IST)**: `2026-12-26 14:44:45 IST`
- **Commit Message**: `docs: add SwitchControl README files (app name, parameters, sequence, technical aspects)`

### Progression Summary
Replaced the stub README.md with complete SwitchControl documentation organised into Name of the App, Parameters, Sequence of Coding, and Technical Aspects.
Added deliverables, verification metrics (106 JVM tests, signed release APK, 214 web-model checks), and honest disclosures for simulated modules and platform limits.
Copied web-model/README.md alongside the root README so the browser working model documentation is included.
Kept the existing 25BCS069 and Common-Template repositories untouched while preparing this documentation repo.

### Keylogger Report
The newest log in Common-Template/setup/keylogger/Windows/logs/ is 2026-12-24__22-00-18.log (3,063 bytes, modified 2026-12-24 22:12:36).
It predates this 2026-12-26 README commit and records VS Code/OpenCode activity asking for both the web model and Android model.
No new keylogger .log file was recorded for this documentation session.
The changelog entry reflects only the verified log on disk without fabricating session activity.

---
