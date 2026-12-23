#!/usr/bin/env bash
set -euo pipefail
root=$(mktemp -d)
trap 'rm -rf "$root"' EXIT
export HOME="$root/home"
mkdir -p "$HOME" "$HOME/.local/bin"
export PATH="$HOME/.local/bin:/usr/bin:/bin"
export AGY_LOG="$root/agy.log"
export PI_LOG="$root/pi.log"

cat > "$HOME/.local/bin/curl" <<'FAKE'
#!/bin/sh
cat >/dev/null 2>&1 || true
exit 0
FAKE
cat > "$HOME/.local/bin/agy" <<'FAKE'
#!/bin/sh
printf '%s\n' "$@" > "$AGY_LOG"
echo 'agy test output'
FAKE
cat > "$HOME/.local/bin/pi" <<'FAKE'
#!/bin/sh
printf '%s\n' "$@" > "$PI_LOG"
echo 'pi test output'
FAKE
chmod +x "$HOME/.local/bin/curl" "$HOME/.local/bin/agy" "$HOME/.local/bin/pi"

runner=app/src/main/assets/linux/buddy-run
bash -n "$runner"
bash "$runner" token ask sid agy 'hello agy' >/dev/null
grep -qx -- '-p' "$AGY_LOG"
grep -qx -- 'hello agy' "$AGY_LOG"

bash "$runner" token ask sid antigravity 'hello alias' >/dev/null
grep -qx -- 'hello alias' "$AGY_LOG"

bash "$runner" token ask sid pi 'hello pi' >/dev/null
grep -qx -- '--mode' "$PI_LOG"
grep -qx -- 'json' "$PI_LOG"
grep -qx -- '--' "$PI_LOG"
grep -qx -- 'hello pi' "$PI_LOG"

echo 'buddy-run offline tests passed'
