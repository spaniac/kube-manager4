#!/usr/bin/env bash
set -euo pipefail

# ANSI color codes
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
CYAN='\033[0;36m'
NC='\033[0m' # No Color

info()    { echo -e "${CYAN}[INFO]${NC} $*"; }
success() { echo -e "${GREEN}[OK]${NC}   $*"; }
warn()    { echo -e "${YELLOW}[WARN]${NC} $*"; }
error()   { echo -e "${RED}[ERR]${NC}  $*" >&2; }

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/../.." && pwd)"

SERVICES=(
  km-auth
  km-gateway
  km-cluster
  km-resource
  km-workspace
  km-monitor
  km-logging
  km-notification
  km-devops
  km-appstore
  km-edge
)

# ── Build backend images ────────────────────────────────────────────────────
info "Building backend service images in parallel (4 at a time)…"

build_backend() {
  local svc="$1"
  info "  Building $svc:local …"
  if docker build \
      --build-arg SERVICE="$svc" \
      -t "$svc:local" \
      -f "$PROJECT_ROOT/deploy/Dockerfile.service" \
      "$PROJECT_ROOT" \
      > /tmp/docker-build-"$svc".log 2>&1; then
    success "  $svc:local built"
  else
    error "  Failed to build $svc — see /tmp/docker-build-$svc.log"
    return 1
  fi
}
export -f build_backend info success error
export PROJECT_ROOT
export CYAN GREEN RED YELLOW NC

printf '%s\n' "${SERVICES[@]}" | xargs -P 4 -I{} bash -c 'build_backend "$@"' _ {}

# ── Build frontend image ────────────────────────────────────────────────────
info "Building km-console:local …"
if docker build \
    -t km-console:local \
    -f "$PROJECT_ROOT/deploy/Dockerfile.console" \
    "$PROJECT_ROOT" \
    > /tmp/docker-build-km-console.log 2>&1; then
  success "km-console:local built"
else
  error "Failed to build km-console — see /tmp/docker-build-km-console.log"
  exit 1
fi

# ── Create namespace ────────────────────────────────────────────────────────
info "Ensuring namespace 'kubemanager' exists …"
kubectl create namespace kubemanager --dry-run=client -o yaml | kubectl apply -f -
success "Namespace ready"

# ── Helm deploy ─────────────────────────────────────────────────────────────
info "Running helm upgrade --install …"
helm upgrade --install kubemanager "$SCRIPT_DIR/kubemanager" \
  -n kubemanager \
  --wait \
  --timeout 10m
success "Helm release 'kubemanager' deployed"

# ── Status ──────────────────────────────────────────────────────────────────
info "Pod status in namespace 'kubemanager':"
kubectl get pods -n kubemanager
