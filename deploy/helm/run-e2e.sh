#!/usr/bin/env bash
set -euo pipefail

# ANSI color codes
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
CYAN='\033[0;36m'
NC='\033[0m'

info()    { echo -e "${CYAN}[INFO]${NC} $*"; }
success() { echo -e "${GREEN}[OK]${NC}   $*"; }
warn()    { echo -e "${YELLOW}[WARN]${NC} $*"; }
error()   { echo -e "${RED}[ERR]${NC}  $*" >&2; }

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/../.." && pwd)"

BASE_URL="${BASE_URL:-http://localhost:30000}"
MAX_WAIT=120
INTERVAL=5

# ── Wait for the app to be reachable ────────────────────────────────────────
info "Waiting for $BASE_URL to become available (max ${MAX_WAIT}s) …"
elapsed=0
until curl -sf --max-time 5 "$BASE_URL" > /dev/null 2>&1; do
  if [ "$elapsed" -ge "$MAX_WAIT" ]; then
    error "Timed out after ${MAX_WAIT}s waiting for $BASE_URL"
    exit 1
  fi
  warn "  Not ready yet (${elapsed}s elapsed) — retrying in ${INTERVAL}s …"
  sleep "$INTERVAL"
  elapsed=$(( elapsed + INTERVAL ))
done
success "$BASE_URL is reachable after ${elapsed}s"

# ── Install E2E dependencies ─────────────────────────────────────────────────
info "Installing E2E dependencies …"
cd "$PROJECT_ROOT/e2e"
npm ci
success "npm ci done"

# ── Install Playwright browsers ──────────────────────────────────────────────
info "Installing Playwright Chromium …"
npx playwright install --with-deps chromium
success "Playwright Chromium installed"

# ── Run tests ────────────────────────────────────────────────────────────────
info "Running Playwright tests against $BASE_URL …"
TEST_EXIT=0
CI=true BASE_URL="$BASE_URL" npx playwright test || TEST_EXIT=$?

# ── Results summary ──────────────────────────────────────────────────────────
if [ "$TEST_EXIT" -eq 0 ]; then
  success "All E2E tests passed."
else
  error "E2E tests finished with exit code $TEST_EXIT — check playwright-report/ for details."
  exit "$TEST_EXIT"
fi
