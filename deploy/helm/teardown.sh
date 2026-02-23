#!/usr/bin/env bash
set -euo pipefail

# ANSI color codes
RED='\033[0;31m'
GREEN='\033[0;32m'
CYAN='\033[0;36m'
NC='\033[0m'

info()    { echo -e "${CYAN}[INFO]${NC} $*"; }
success() { echo -e "${GREEN}[OK]${NC}   $*"; }
error()   { echo -e "${RED}[ERR]${NC}  $*" >&2; }

# ── Helm uninstall ───────────────────────────────────────────────────────────
info "Uninstalling Helm release 'kubemanager' (if present) …"
if helm status kubemanager -n kubemanager > /dev/null 2>&1; then
  helm uninstall kubemanager -n kubemanager
  success "Helm release removed"
else
  info "Helm release 'kubemanager' not found — skipping"
fi

# ── Delete namespace ─────────────────────────────────────────────────────────
info "Deleting namespace 'kubemanager' (if present) …"
if kubectl get namespace kubemanager > /dev/null 2>&1; then
  kubectl delete namespace kubemanager
  success "Namespace 'kubemanager' deleted"
else
  info "Namespace 'kubemanager' not found — skipping"
fi

success "Teardown complete"
