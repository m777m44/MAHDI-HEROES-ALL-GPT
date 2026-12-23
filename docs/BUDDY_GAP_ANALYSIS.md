# Buddy ↔ HEROESGPT feature comparison

## Already present in HEROESGPT

| Buddy capability | HEROESGPT implementation | Status |
|---|---|---|
| Setup and appearance | `BuddyControlActivity`, `BuddyTheme` | Present |
| Floating bubble and phone control | `FloatingBubbleService`, `BuddyAccessibilityService`, `BuddyTools` | Present |
| Notification listener and rules | `BuddyNotificationService`, `BuddyDb` | Present |
| Local Linux and MCP | `LinuxSandbox`, `BuddyMcpServer` | Present |
| Offline GGUF model downloads | `BuddyEnvManager` | Present |
| Sketchware, Android APK and HTML5 builders | `SketchwareBuilder`, `ProjectPackager` | Present |
| Background browser and approved shell | `BuddyBrowser`, `ShellRunner`, `BuddyGuard` | Present; approval required |
| Wireless ADB guidance | `BuddyControlActivity` | Present as guidance; requires user-enabled Android developer option |
| Saved routines and notification rules | `BuddyDb`, `BuddyControlActivity` | Present; routines support run/edit/delete confirmation and team-mode selection |
| CLI agent adapters | `HeroesCliRunner`, `OpCodeRunner` delegation, `linux/buddy-run` | Present for installed CLIs: claude, codex, opencode, agy, grok, copilot, pi, vibe, muse, hermes; Vibe/Muse use restricted prompt-file invocation |
| AntiGem source assets, themes and pet packs | `repos/antigem-ecosystem-bundle.tar.xz`, `ThemeCatalog`, `FloatingBubbleService` | Present; verified by `tests/antigem-assets-test.py` |
| Sessions, source vault and encrypted backup | `Sessions`, `VaultStore`, `SecureBackup` | Present |

## Gaps against the latest Buddy source

| Buddy capability | HEROESGPT status | Required work |
|---|---|---|
| Hermes agent runtime | CLI adapter present using `hermes chat -q`; automatic installation is not supported on Alpine PRoot | Install or repair the official Hermes CLI inside the sandbox, then verify with `hermes --version` |
| Antigravity runtime | Installed-CLI adapter and aliases are present; automatic installation is not configured | Install/authenticate the official `agy` CLI first; the app verifies it and falls back without claiming a connection |
| Vibe and Muse runtimes | Installed-CLI adapters use prompt files and restricted tools; full Buddy MCP/session parity is not implemented | Install/authenticate the official runtime and add reviewed MCP configuration only if full phone-tool parity is required |
| Qwen4 35B on-phone engine | Not integrated | Requires a native inference engine and a multi-GB model; separate large feature |
| Pi sign-in flow | Not integrated | Add only through the official Pi authentication flow |
| Tailscale remote sessions | Not integrated | Requires Tailscale runtime and explicit user consent |
| SSH server from Termux | Not integrated | Requires a reviewed SSH runtime and per-command approval |
| OnPhone/Parakeet NPU engine | Not integrated | Requires device-specific native code and benchmarking |
| Codex remote session | Partial | Existing remote/ADB support does not prove Codex app-server parity |

## Antigravity

Antigravity is supported as an installed CLI agent through `HeroesCliRunner` (`agy -p`, with `antigravity`/`antigravity-cli` aliases) and the corrected `linux/buddy-run` path. It is not the same as installing or embedding the Antigravity desktop IDE. The CLI must be installed and authenticated by the user; automatic installation is not configured, and the app must not claim a successful connection without verifying it.

## Safe parity pack

- `TeamActivity` now exposes each hero's provider/model selection while retaining `auto` as the default.
- `Orchestrator` validates explicit providers and restricts automatic rotation to ready free providers; an explicitly selected provider still requires usable credentials.
- Routines support run, edit, team-mode selection, and delete with a second confirmation. Routine text receives the same high-confidence secret check as other user text.
- Vibe/Muse installed-CLI adapters use temporary prompt files, no auto-approve, and restrictive tool flags; they do not install or authenticate the runtime automatically.
- Offline tests cover CLI aliases/commands, `buddy-run`, installer behavior, and the AntiGem source bundle. CI runs these checks before the Android build.

## Safety boundaries

- Shell, device control, installs, messages, purchases and deletions keep explicit Approve/Deny/Change cards.
- Passwords, OTP, CVV and card data are never requested or typed by the agent.
- The app does not self-modify its core prompt or bypass its own Reviewer/Guard checks.
- External deployment requires explicit user approval and valid user credentials.
