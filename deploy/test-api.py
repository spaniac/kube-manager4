#!/usr/bin/env python3
"""KubeManager Comprehensive API Test Script"""

import json
import sys
import time
import requests

BASE = "http://localhost:18080"
TOKEN = None
CLUSTER_ID = None

results = {"pass": 0, "fail": 0, "skip": 0, "details": []}


def test(method, path, expected_status, label, body=None, params=None, auth=True, accept=None):
    headers = {"Content-Type": "application/json"}
    if auth and TOKEN:
        headers["Authorization"] = f"Bearer {TOKEN}"
    if accept:
        headers["Accept"] = accept
    url = f"{BASE}{path}"
    try:
        resp = requests.request(method, url, json=body, params=params, headers=headers, timeout=10)
        status = resp.status_code
        ok = status == expected_status
        results["pass" if ok else "fail"] += 1
        mark = "PASS" if ok else "FAIL"
        detail = ""
        if not ok:
            try:
                detail = f" | got {status} | {resp.json().get('data', {}).get('message', resp.text[:100])}"
            except Exception:
                detail = f" | got {status} | {resp.text[:100]}"
        results["details"].append(f"[{mark}] {method:6s} {path} -> {expected_status} {label}{detail}")
        return resp
    except requests.exceptions.Timeout:
        results["fail"] += 1
        results["details"].append(f"[FAIL] {method:6s} {path} -> TIMEOUT {label}")
        return None
    except Exception as e:
        results["fail"] += 1
        results["details"].append(f"[FAIL] {method:6s} {path} -> ERROR {label} | {e}")
        return None


def skip(method, path, label, reason="unavailable"):
    results["skip"] += 1
    results["details"].append(f"[SKIP] {method:6s} {path} {label} | {reason}")


# Default pagination params
PG = {"page": 1, "size": 20}

print("=" * 70)
print("KubeManager API Integration Test")
print("=" * 70)

# ========================================
# 1. AUTH SERVICE
# ========================================
print("\n--- Auth Service ---")

resp = test("POST", "/api/v1/auth/login", 200, "Login",
            body={"username": "admin", "password": "admin123!"}, auth=False)
if resp and resp.status_code == 200:
    TOKEN = resp.json()["data"]["accessToken"]
    refresh = resp.json()["data"]["refreshToken"]
    test("POST", "/api/v1/auth/token/refresh", 200, "Token refresh",
         body={"refreshToken": refresh}, auth=False)

test("GET", "/api/v1/users/me", 200, "Get current user")
test("GET", "/api/v1/users", 200, "List users", params=PG)
test("GET", "/api/v1/users/1", 200, "Get user by ID")
test("GET", "/api/v1/users/1/permissions", 200, "Get user permissions")
test("GET", "/api/v1/roles", 200, "List roles")

role_name = f"test-viewer-{int(time.time())}"
resp = test("POST", "/api/v1/roles", 200, "Create role",
            body={"name": role_name, "scope": "WORKSPACE", "displayName": "Test Viewer",
                  "description": "Test role", "permissions": [{"resource": "pods", "actions": ["view"]}]})
test_role_id = None
if resp and resp.status_code == 200:
    test_role_id = resp.json()["data"]["id"]

test("GET", "/api/v1/role-bindings", 200, "List role bindings", params={"userId": 1})

if test_role_id:
    test("DELETE", f"/api/v1/roles/{test_role_id}", 200, "Delete test role")

# ========================================
# 2. CLUSTER SERVICE
# ========================================
print("\n--- Cluster Service ---")

resp = test("GET", "/api/v1/clusters", 200, "List clusters", params=PG)
if resp and resp.status_code == 200:
    data = resp.json().get("data", {})
    items = data.get("items", data.get("content", []))
    if isinstance(items, list) and items:
        CLUSTER_ID = items[0]["id"]
    print(f"  Cluster ID: {CLUSTER_ID}")

test("GET", "/api/v1/clusters/summary", 200, "Cluster summary")

if CLUSTER_ID:
    test("GET", f"/api/v1/clusters/{CLUSTER_ID}", 200, "Get cluster detail")
    test("POST", f"/api/v1/clusters/{CLUSTER_ID}/health-check", 200, "Cluster health check")
    test("GET", f"/api/v1/clusters/{CLUSTER_ID}/nodes", 200, "List nodes")

# ========================================
# 3. RESOURCE SERVICE
# ========================================
print("\n--- Resource Service ---")

if CLUSTER_ID:
    test("GET", f"/api/v1/clusters/{CLUSTER_ID}/k8s/namespaces", 200, "List namespaces")
    test("GET", f"/api/v1/clusters/{CLUSTER_ID}/k8s/persistent-volumes", 200, "List PVs")
    test("GET", f"/api/v1/clusters/{CLUSTER_ID}/k8s/storage-classes", 200, "List StorageClasses")

    ns = "default"
    for res in ["pods", "deployments", "services", "configmaps", "secrets",
                "ingresses", "daemonsets", "statefulsets", "jobs", "cronjobs",
                "persistent-volume-claims", "network-policies"]:
        test("GET", f"/api/v1/clusters/{CLUSTER_ID}/k8s/namespaces/{ns}/{res}", 200, f"List {res}")

    # kube-system pods
    resp = test("GET", f"/api/v1/clusters/{CLUSTER_ID}/k8s/namespaces/kube-system/pods", 200,
                "List kube-system pods")
    if resp and resp.status_code == 200:
        pods_data = resp.json().get("data", [])
        pod_items = pods_data if isinstance(pods_data, list) else pods_data.get("items", [])
        if pod_items:
            pod_name = pod_items[0].get("metadata", {}).get("name", "")
            if pod_name:
                test("GET",
                     f"/api/v1/clusters/{CLUSTER_ID}/k8s/namespaces/kube-system/pods/{pod_name}/logs",
                     200, f"Pod logs ({pod_name[:30]})", params={"tailLines": 5})

    test("POST", f"/api/v1/clusters/{CLUSTER_ID}/k8s/access-review", 200, "Access review",
         body={"namespace": "default", "resource": "pods", "verb": "list", "group": ""})

    test("POST", f"/api/v1/clusters/{CLUSTER_ID}/k8s/dry-run", 200, "Dry-run YAML",
         body={"yaml": "apiVersion: v1\nkind: ConfigMap\nmetadata:\n  name: test-cm\n  namespace: default\ndata:\n  key: value"})

# ========================================
# 4. WORKSPACE SERVICE
# ========================================
print("\n--- Workspace Service ---")

ws_name = f"test-ws-{int(time.time())}"
resp = test("POST", "/api/v1/workspaces", 201, "Create workspace",
            body={"name": ws_name, "displayName": "Test Workspace",
                  "description": "API test workspace", "ownerId": 1})
ws_id = None
if resp and resp.status_code == 201:
    ws_id = resp.json()["data"]["id"]

test("GET", "/api/v1/workspaces", 200, "List workspaces", params=PG)

if ws_id:
    test("GET", f"/api/v1/workspaces/{ws_id}", 200, "Get workspace detail")
    test("PUT", f"/api/v1/workspaces/{ws_id}", 200, "Update workspace",
         body={"displayName": "Updated Workspace", "description": "Updated"})
    test("GET", f"/api/v1/workspaces/{ws_id}/members", 200, "List workspace members")
    test("GET", f"/api/v1/workspaces/{ws_id}/namespaces", 200, "List namespace bindings")
    test("GET", f"/api/v1/workspaces/{ws_id}/quota", 200, "Get workspace quota")
    if CLUSTER_ID:
        test("POST", f"/api/v1/workspaces/{ws_id}/namespaces", 201, "Bind namespace",
             body={"clusterId": CLUSTER_ID, "namespace": f"ns-test-{int(time.time())}"})
    test("DELETE", f"/api/v1/workspaces/{ws_id}", 204, "Delete workspace")

# ========================================
# 5. MONITORING SERVICE
# ========================================
print("\n--- Monitoring Service ---")

test("GET", "/api/v1/monitoring/presets", 200, "Get metric presets")
test("GET", "/api/v1/monitoring/dashboards", 200, "List dashboards", params=PG)
test("GET", "/api/v1/monitoring/alert-rules", 200, "List alert rules", params=PG)

if CLUSTER_ID:
    # Prometheus not configured - expect 503
    test("GET", f"/api/v1/monitoring/clusters/{CLUSTER_ID}/overview", 503, "Cluster overview (no Prometheus)")
    test("GET", "/api/v1/monitoring/alerts", 503, "Active alerts (no Prometheus)",
         params={"clusterId": CLUSTER_ID})

    dash_name = f"test-dash-{int(time.time())}"
    resp = test("POST", "/api/v1/monitoring/dashboards", 201, "Create dashboard",
                body={"name": dash_name, "description": "Test", "clusterId": CLUSTER_ID,
                      "isDefault": False, "panels": [], "createdBy": 1})
    dash_id = None
    if resp and resp.status_code == 201:
        dash_id = resp.json()["data"]["id"]
        test("GET", f"/api/v1/monitoring/dashboards/{dash_id}", 200, "Get dashboard")
        test("DELETE", f"/api/v1/monitoring/dashboards/{dash_id}", 204, "Delete dashboard")

# ========================================
# 6. LOGGING SERVICE
# ========================================
print("\n--- Logging Service ---")

test("GET", "/api/v1/audit-logs", 200, "Search audit logs", params=PG)
test("GET", "/api/v1/audit-logs/histogram", 200, "Audit logs histogram",
     params={"startTime": "2026-01-01T00:00:00Z", "endTime": "2026-12-31T23:59:59Z", "interval": "day"})

# ========================================
# 7. NOTIFICATION SERVICE
# ========================================
print("\n--- Notification Service ---")

test("GET", "/api/v1/notifications/me", 200, "List my notifications", params=PG)
test("GET", "/api/v1/notifications/me/unread-count", 200, "Unread notification count")
test("GET", "/api/v1/notifications/channels", 200, "List notification channels", params=PG)
test("GET", "/api/v1/notifications/subscriptions", 200, "List subscriptions")
test("GET", "/api/v1/notifications/history", 200, "Notification history", params=PG)

# ========================================
# 8. DEVOPS SERVICE
# ========================================
print("\n--- DevOps Service ---")

test("GET", "/api/v1/devops/git-repositories", 200, "List git repos", params=PG)
test("GET", "/api/v1/devops/credentials", 200, "List credentials", params=PG)
test("GET", "/api/v1/devops/pipelines", 200, "List pipelines", params=PG)

# ========================================
# 9. APPSTORE SERVICE
# ========================================
print("\n--- AppStore Service ---")

test("GET", "/api/v1/appstore/repositories", 200, "List chart repos")
test("GET", "/api/v1/appstore/categories", 200, "List app categories")
test("GET", "/api/v1/appstore/catalog", 200, "Search app catalog", params=PG)
test("GET", "/api/v1/appstore/releases", 200, "List app releases", params=PG)

# ========================================
# 10. EDGE SERVICE
# ========================================
print("\n--- Edge Service ---")

if CLUSTER_ID:
    test("GET", "/api/v1/edge/nodes", 200, "List edge nodes", params={"clusterId": CLUSTER_ID})
    test("GET", "/api/v1/edge/devices", 200, "List devices", params={"clusterId": CLUSTER_ID, "namespace": "default"})
    test("GET", "/api/v1/edge/device-models", 200, "List device models", params={"clusterId": CLUSTER_ID, "namespace": "default"})

# ========================================
# RESULTS
# ========================================
print("\n" + "=" * 70)
print("TEST RESULTS")
print("=" * 70)

for d in results["details"]:
    if "[FAIL]" in d:
        print(f"\033[91m{d}\033[0m")
    elif "[SKIP]" in d:
        print(f"\033[93m{d}\033[0m")
    else:
        print(f"\033[92m{d}\033[0m")

total = results["pass"] + results["fail"] + results["skip"]
tested = results["pass"] + results["fail"]
print(f"\n{'=' * 70}")
print(f"Total: {total} | Pass: {results['pass']} | Fail: {results['fail']} | Skip: {results['skip']}")
print(f"Pass rate: {results['pass'] / max(tested, 1) * 100:.1f}% (of {tested} tested)")
print(f"{'=' * 70}")

sys.exit(0 if results["fail"] == 0 else 1)
