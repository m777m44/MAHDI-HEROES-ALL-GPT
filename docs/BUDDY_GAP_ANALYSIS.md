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
| Saved routines and notification rules | `BuddyDb`, `BuddyControlActivity` | Present |
| Sessions, source vault and encrypted backup | `Sessions`, `VaultStore`, `SecureBackup` | Present |

## Gaps against the latest Buddy source

| Buddy capability | HEROESGPT status | Required work |
|---|---|---|
| Hermes agent runtime | CLI adapter present in `HeroesCliRunner` and `OpCodeRunner` using `hermes chat -q`; automatic installation is not supported on Alpine PRoot | Install or repair the official Hermes CLI inside the sandbox, then verify with `hermes --version` |
| Qwen4 35B on-phone engine | Not integrated | Requires a native inference engine and a multi-GB model; separate large feature |
| Pi sign-in flow | Not integrated | Add only through the official Pi authentication flow |
| Tailscale remote sessions | Not integrated | Requires Tailscale runtime and explicit user consent |
| SSH server from Termux | Not integrated | Requires a reviewed SSH runtime and per-command approval |
| OnPhone/Parakeet NPU engine | Not integrated | Requires device-specific native code and benchmarking |
| Codex remote session | Partial | Existing remote/ADB support does not prove Codex app-server parity |

## Antigravity

Antigravity is referenced as a CLI agent in `BuddyControlActivity`, `HeroesCloudBridge`, `AutoTools` and `OpCodeRunner`. It is not the same as installing or embedding the Antigravity desktop IDE. The CLI must be installed and authenticated by the user; the app must not claim a successful connection without verifying it.

## Safety boundaries

- Shell, device control, installs, messages, purchases and deletions keep explicit Approve/Deny/Change cards.
- Passwords, OTP, CVV and card data are never requested or typed by the agent.
- The app does not self-modify its core prompt or bypass its own Reviewer/Guard checks.
- External deployment requires explicit user approval and valid user credentials.
