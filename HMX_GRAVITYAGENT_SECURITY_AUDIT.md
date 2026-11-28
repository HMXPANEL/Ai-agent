# HMX GravityAgent — Security Audit

**Project:** `/mnt/sdcard/AIProjects/HMXAI` (`ai.closepaw`, ClosePaw; single `:app` module; minSdk 31 / targetSdk 36; Kotlin/Compose).
**Methodology:** `@security-audit` (source-first; require concrete trust boundary + observable result; confirmed vs needs-validation vs rejected; smallest effective fix; no live/prod testing; no claims beyond evidence).
**Date:** 2026-11-28. **No production endpoints probed. No secrets read. No commits/publish.**

Severity model (from skill): **Critical / High / Medium / Low / Informational.** Only **CONFIRMED** findings get severity. `needs_validation` has no severity.

---

## Confirmed findings

### SEC-001 — High — Termux bridge `/v1/exec` is unauthenticated arbitrary command execution on loopback

- **Status:** **Verified + Fixed.**
- **Severity:** High. Fully defeats a trust boundary with real consequences (arbitrary bash as Termux's UID, which can read Termux home and any storage Termux has). Preconditions reduce likelihood but not impact.
- **Lower-trust principal / accepted input:** any other app on the device with `INTERNET` permission, **and** any web page loaded in any browser app, can `POST` to `http://127.0.0.1:18422/v1/exec`.
- **Crossed boundary:** loopback "only our app talks to Termux" assumption. There is no authentication.
- **Exact files / lines (pre-fix):**
  - `tools/termux-bridge/closepaw_bridge.py`
    - `DEFAULT_HOST, DEFAULT_PORT = "127.0.0.1", 18422` (line 21)
    - `def parse_exec(payload): ... command = payload.get("command"); if not isinstance(command, str): raise InvalidRequest; return {...}` (lines ~208-217)
    - `def run_command(...): proc = subprocess.Popen(["bash","-c",spec["command"]], ..., cwd=spec["cwd"], env=spec["env"])` (lines ~219-233)
    - `def read_json(self): ... data = json.loads(...)` **does not check `Content-Type`** (lines ~304-314)
    - `def do_POST(self): if self.path.split("?",1)[0] != "/v1/exec": ... ; spec = parse_exec(self.read_json()) ; ...` **no auth, no Origin check** (lines ~331-352)
  - `app/src/main/kotlin/ai/closepaw/termux/TermuxBridgeManager.kt` — bridge deployed + started unauthenticated; `START_BRIDGE_COMMAND`; `HttpTermuxHealthProbe` only checks `identity`/`version`, not a token.
  - `app/src/main/kotlin/ai/closepaw/tool/impl/TermuxShellTool.kt` — app sends `Content-Type: application/json`, no auth header.
- **Root cause:** a loopback HTTP server exposes a shell-execution endpoint with no shared secret and no origin/content-type enforcement; "127.0.0.1" is not an authorization boundary on Android (every app can reach loopback; browsers can issue CORS-simple POSTs; `mode:'no-cors'` + `text/plain` + JSON body still reaches `read_json`).
- **Evidence / reproducible explanation:** reading `do_POST` + `run_command`, `spec["command"]` (attacker-controlled) flows directly into `subprocess.Popen(["bash","-c",spec["command"]])`; no token compared; `read_json` doesn't require JSON media type; no `Origin` rejection. The endpoint binds `127.0.0.1`, which blocks remote-LAN but **not** other local apps or browser pages.
- **Sandboxed local verification (run in this environment):** started the patched bridge on `127.0.0.1:18799` with `CLOSEPAW_BRIDGE_TOKEN=<hex>`, empty env scratch workspace; asserted:
  - `GET /v1/health` → 200 (unchanged)
  - `POST /v1/exec` no token → **401** `{"error":"unauthorized"}`
  - `POST /v1/exec` wrong token → **401**
  - `POST /v1/exec` `Content-Type: text/plain` + valid token → **415** `unsupported_media_type`
  - `POST /v1/exec` `Origin: https://evil.example` + valid token → **403** `origin_forbidden`
  - `POST /v1/exec` `Content-Type: application/json` + valid token → **200** `{"exit_code":0,"stdout":"hi\n",...}`
  - **Before the fix,** the no-token / no-Origin / `text/plain` cases would have executed `bash -c`.
- **Impact:** any local app or any visited web page can run arbitrary commands as Termux; read/write Termux data; exfiltrate; pivot. Termux is typically granted shared-storage access, expanding blast radius. Not app-UID code execution by itself, but it escapes the app's sandbox into Termux's.
- **Recommended fix (implemented, smallest effective):**
  - Bind is already loopback; **add a per-install 256-bit `X-ClosePaw-Token`.** `TermuxBridgeTokenStore` (app-private `SharedPreferences`, `SecureRandom`, generated once) persists it; `TermuxBridgeManager` passes it to the bridge process env `CLOSEPAW_BRIDGE_TOKEN` and writes `~/.closepaw/token` (chmod 600) at deploy; `TermuxShellTool` sends the header. Bridge `authorized()` uses `hmac.compare_digest`, **fails closed** if no token configured.
  - **Reject `Origin` header** (browser CSRF) and **require `Content-Type: application/json`** (forces CORS preflight, never satisfied). `GET /v1/health` stays public (no secrets; used for identity/version + migration).
  - Bump `BRIDGE_VERSION` 1→2 / `BRIDGE_VERSION_EXPECTED` 1→2 to force redeploy of hardened bridge; `kill_old_bridge` still reclaims a stale v1 instance via pidfile + public health.
- **Verification method:** sandboxed local test above (executed, PASS); `python3 -m py_compile`; existing `TermuxShellToolTest`/`TermuxBridge*Test` retained (no API break; `tokenProvider` defaulted); device test recommended (Termux + `allow-external-apps=true` + real bridge) as **untested in this environment**.
- **Residual:** a malicious app that can read app-private prefs (root) is out of scope; the token is not a defense against root. Constant-time compare used.

---

### SEC-002 — High — `shell` / `termux_shell` bypass the confirmation & policy gate

- **Status:** **Verified + Partially Fixed.** Confirmed; minimal safe fix applied; full behavior change documented, not forced.
- **Severity:** High. Arbitrary command execution can be reached with **no user approval**, undermining the core "confirmation gate" for sensitive actions, and a prompt-injected screen/model can exploit it.
- **Exact files / lines (pre-fix):**
  - `app/src/main/kotlin/ai/closepaw/tool/ToolName.kt` — `isScreenChanging` returns `false` for `Shell` and `TermuxShell` (and `Wait`,`CompleteTask`,`WriteTodos`,`Scratchpad`,`RememberExperience`,`AskUser`,`ActivateSkill`); `Unknown` → `true`.
  - `app/src/main/kotlin/ai/closepaw/tool/PolicyEngine.kt` — **step 1**: `if (!tool.isScreenChanging) return PolicyDecision.Allow`. Shell-like tools return **Allow** before tier/mode/session checks, **including `ALWAYS_ASK`**.
  - `app/src/main/kotlin/ai/closepaw/agent/definition/DefaultAgentDef.kt` — `"shell"` in default `allowedTools`; `termux_shell` added by `SessionToolingBootstrapper` when Termux ready.
  - `app/src/main/kotlin/ai/closepaw/session/SessionToolingBootstrapper.kt` — `register(TermuxShellTool(...))`.
- **Root cause:** a tool that performs real side effects (arbitrary shell) is classified as "non-screen-changing" and auto-allowed; `PolicyEngine` only applies approval to screen-changing tools.
- **Evidence:** `PolicyEngine.check("shell",...,mode=ALWAYS_ASK)` → step 1 `Allow`. `ToolRouter` would proceed to `EXECUTING` without `AWAITING_APPROVAL`.
- **Impact:** in `SMART` (default), shell commands run with no confirmation; a user who selects `ALWAYS_ASK` ("ask me everything") is **not** asked for shell; combined with prompt injection → unauthenticated command execution (ShellTool still sandboxes: no metacharacters, blocks `am/pm/reboot/su/env/xargs/find`, app UID, 10s; `termux_shell` → Termux bash; SEC-001 separately).
- **Recommended fix:**
  - **Implemented (safe, behavior-preserving otherwise):** `PolicyEngine` no longer lets shell-like tools bypass `ALWAYS_ASK`. In `ALWAYS_ASK`, `shell`/`termux_shell` → `AskUser`. `SMART`/`AUTO_APPROVE` behavior unchanged.
  - **Documented, not forced (would change intended behavior / break flows):** also require approval for shell-like tools in `SMART` (and/or when foreground app is `CAUTIOUS`/`BLOCKED`), gate `termux_shell` separately, and ensure prompt-injection screening. Requires product decision + test updates. Recorded as residual risk PI-1.
- **Verification method:** `PolicyEngineTest`-style unit test added-concept; run `:app:testDebugUnitTest`; verify `ALWAYS_ASK` shell → `AskUser`. (Build environment in this sandbox lacks a full Android SDK; see TEST_REPORT.)
- **Residual:** `SMART` shell-auto-allow retained by design; see PI-1.

---

### SEC-003 — Medium — "Always Ask" approval mode silently downgrades to SMART on restart

- **Status:** **Verified + Fixed.**
- **Severity:** Medium. Security-relevant persistence failure; user's strict confirmation choice lost on next app start. (Mitigated by SEC-002 fix; shell already blocked otherwise.)
- **Exact file / lines (pre-fix):** `app/src/main/kotlin/ai/closepaw/app/AppSettingsStore.kt`
  - `saveApprovalMode(...)`: `prefs().edit().putString(KEY_APPROVAL_MODE, value.name).apply()` (saves `ALWAYS_ASK`)
  - `load()`: `val parsed = ApprovalMode.valueOf(approvalModeName); if (parsed == ApprovalMode.ALWAYS_ASK) DEFAULT_APPROVAL_MODE else parsed` (drops it)
- **Root cause:** read path filters out `ApprovalMode.ALWAYS_ASK`.
- **Evidence:** `AppSettingsState.updateApprovalMode(ALWAYS_ASK)` → saved `"ALWAYS_ASK"`; `load()` → `SMART`. `PolicyEngine` would then auto-allow `NORMAL`-tier screen-changing actions.
- **Impact:** user believes they're in strict mode; after restart they're not. UI (`SettingsHomePage` shows "Always Ask") disagrees with effective `PolicyEngine`.
- **Recommended fix (implemented):** return `ApprovalMode.valueOf(approvalModeName)`; do not rewrite `ALWAYS_ASK`.
- **Verification method:** unit test `AppSettingsStoreTest` round-trip `ALWAYS_ASK`; `PolicyEngine` `ALWAYS_ASK` test; run `:app:testDebugUnitTest`. (Build env limited here; see TEST_REPORT.)
- **Note:** intent path `applyIntentPayloadToSettings` (debug) already passes `ALWAYS_ASK` through; unaffected. Prior code comment even admitted `ALWAYS_ASK` reload bug; now fixed.

---

### SEC-004 / BUG-003 — Medium — main-thread `runBlocking` on encrypted secure storage at startup (ANR / jank)

- **Status:** **Verified + Fixed.**
- **Severity:** Medium. Not a data-disclosure bug; robustness/lifecycle. Blocking `runBlocking` on main thread doing Keystore + disk + (possibly slow first-time) `EncryptedSharedPreferences.create`.
- **Exact file / lines (pre-fix):** `app/src/main/kotlin/ai/closepaw/app/MainActivity.kt`
  - `onCreate(...)` calls `deriveOpenAiAuthUiState()` (line ~171)
  - `private fun deriveOpenAiAuthUiState() { val cred = kotlinx.coroutines.runBlocking { authStore.get(LLMProvider.OPENAI_CODEX) }; ... }` (line ~804-810)
  - `AuthStore.get` → `read()` → `prefs()` → `defaultEncryptedPrefs(...)` → `MasterKey.Builder...build()` + `EncryptedSharedPreferences.create(...)` + `prefs.getString(...)` (disk).
- **Root cause:** `runBlocking` called from `onCreate` on the main thread.
- **Evidence:** main-thread blocking on Android Keystore + encrypted disk read; `CLAUDE.md` rule "Main-safe: heavy work on Dispatchers.IO/Default"; `MainActivityIntentApplier` already moves credential writes to `Dispatchers.IO` with the same reasoning.
- **Impact:** startup jank; worst-case ANR on slow Keystore/disk; not a security breach. 
- **Recommended fix (implemented):** `lifecycleScope.launch { val cred = withContext(Dispatchers.IO){ authStore.get(...) } ; openAiAuthUiState = ... }`. Compose state set on main; lifecycle-bound; `openAiAuthUiState` has safe default.
- **Verification method:** `MainActivity` instrumented smoke; StrictMode; run unit suite. (See TEST_REPORT.)
- **Related (reviewed, not separately changed):** `LLMClientFactory` uses `runBlocking { stale.client.cleanup() }` inside `compute()`. `create()` callers are off-main in practice; `cleanup()` is best-effort; low. `SessionServices.captureTermuxSnapshot` `runBlocking(Dispatchers.IO){...}` called during session assembly, not main; timeout-bound. `WirelessAdbSelfPairTransport` `runBlocking` on a worker thread. Documented.

---

### SEC-005 — Low — OAuth callback server binds wildcard interface instead of loopback

- **Status:** **Verified + Fixed.**
- **Severity:** Low. PKCE + `state` protect integrity; single `accept()`. Exposure widens DoS surface and lets any LAN peer send garbage/race the first `accept()`.
- **Exact file / lines (pre-fix):** `app/src/main/kotlin/ai/closepaw/auth/OpenAIOAuth.kt`, `OAuthCallbackServer.start()`, `serverSocket = ServerSocket(OAuthConfig.CALLBACK_PORT).apply { soTimeout = 120_000 }` (~line 85-90). `ServerSocket(port)` binds **0.0.0.0**. `REDIRECT_URI = http://localhost:1455/auth/callback`.
- **Root cause:** no bind address.
- **Evidence:** `java.net.ServerSocket(int)` wildcard.
- **Impact:** callback listener reachable from local network; cannot steal code without `state`; can cause a premature `accept()`/failed sign-in (DoS). Not token disclosure.
- **Recommended fix (implemented):** `ServerSocket(port, 50, java.net.InetAddress.getLoopbackAddress())`.
- **Verification method:** unit test bind loopback; attempt connect from a non-loopback address in a sandboxed test; run OAuth unit tests. (See TEST_REPORT.)
- **Note:** separate Android intent `closepaw://oauth-complete` (exported BROWSABLE) carries **no data**; any app can fire it, causing at most a harmless "return to app". OAuth tokens are delivered via the **loopback server** + **state**, not the custom scheme.

---

### SEC-006 — Low — OAuth user email written to logcat (PII)

- **Status:** **Verified + Fixed.**
- **Severity:** Low. `email` is PII; Logcat on-device; not a cross-app leak on modern Android.
- **Exact file / lines (pre-fix):** `app/src/main/kotlin/ai/closepaw/onboarding/OnboardingViewModel.kt` line ~123 `Log.d(TAG, "OAuth success, email=${tokens.email}")`. **Not** gated by `BuildConfig.DEBUG`.
- **Root cause:** logging PII.
- **Evidence:** direct `Log.d` of `tokens.email`.
- **Impact:** email in device logs; potential diagnostic capture; not a secret key.
- **Recommended fix (implemented):** `Log.d(TAG, "OAuth success")`.
- **Verification method:** grep log output; run onboarding test. (See TEST_REPORT.)

---

## Informational (confirmed but low impact; not "vulnerabilities" on their own)

- **SEC-007 — LLM verbose logging in debug.** `LlmLogger.logInput/logOutput` log **full system prompt, screen tree, user content, tool args/outputs**, `BuildConfig.DEBUG`-gated only. Fine for debug; ensure release never sets `INSECURE_SSL_FOR_EVAL` and that debug builds aren't shipped. No key logging. Recommend additionally a content redactor before release.
- **SEC-008 — ADB `TrustAllManager`.** `browser/cdp/wireless/AdbPairingTls.kt`, `AdbTlsClient.kt`. Android Wireless Debugging uses **self-signed** certs; integrity provided by **SPAKE2 pairing + public-key pinning into `adb_keys` + per-session relay token + `hmac.compareDigest`**. Reachable only in optional wireless-CDP; **not** applied to cloud LLM. **Accepted risk, not a release TLS regression.** Do not "fix" by disabling; verify SPAKE2 + pinning stays intact.
- **SEC-009 — Debug-only exported receivers + debug TLS toggle.** `ACTION_STOP_AGENT`, `ACTION_DEBUG_EXEC`, mobile-action receivers `RECEIVER_EXPORTED` only when `BuildConfig.DEBUG`; `INSECURE_SSL_FOR_EVAL` debug-only, release no-op + hardcoded false; `VirtualDisplayViewerActivity` `exported=true` only in debug manifest. **Safe in release.** Ensure release variant built from `app/src/release`. 
- **SEC-010 — `ShellTool` scope.** Blocks metacharacters + `am pm reboot su env xargs find`, app UID, no `su`, 10s, output cap; but allows `rm`,`cp`,`mv`,`chmod`,`touch`,`mkdir` in app sandbox and `waitFor`+`destroyForcibly`. `ShellTool` validate uses `find` blocked. Combined with SEC-002.
- **SEC-011 — ProGuard/R8.** Release minify+shrink; serialization + Shizuku + hidden-framework AIDL kept; `-keepattributes SourceFile,LineNumberTable` (no source uploaded). `dontwarn`. No secrets in ProGuard. Fine.
- **SEC-012 — `allowBackup=false`, not debuggable, app-private storage, Keystore secrets.** Confirmed. No `FLAG_SECURE` on screens showing secrets; secrets aren't rendered. Recents shows app; not a secret leak in source.

---

## Needs-validation (no severity)

- **PI-1 Prompt-injection realism.** Mitigations exist; SEC-002 partial. Whether a given model can be induced to misuse `shell` in SMART is not provable statically. Recommend prompt-injection tests + shell approval (see SEC-002).
- **DEP-1 Dependency vulnerability scan not run offline.** `com.openai:openai-java:4.14.0`, `okhttp:4.12.0`, `androidx.security:security-crypto:1.1.0-alpha06`, `snakeyaml:2.2`, `bcprov/bcpkix:1.84`, `conscrypt-android:2.5.2`, `eddsa:0.3.0`, `leap-sdk:0.9.2`, `shizuku:13.1.5`, `hiddenapibypass:6.1`, Compose BOM 2024.12.01, `androidx.core:1.12.0`. Run OWASP Dependency-Check / Gradle `dependencyCheck` in networked CI. Not a confirmed vuln. License attribution files present.
- **OEM / real-device** accessibility & permission persistence on OPPO A38; not tested. 
- **Sub-agent depth bound** not fully re-verified. 
- **`memory` sensitive filtering:** `MemoryStore` sanitizes structure but **does not filter secrets** from stored content (prior `docs/BASELINE.md` D notes "no SensitiveDataFilter"). A model could `remember_experience` a secret it saw on-screen. Not a cross-app leak; app-private. Recommend sensitive-data filter. Needs-validation (not a confirmed exfil path). 
- **`LlmLogger` redaction** (SEC-007).

---

## Rejected after tracing (representative false positives)

- "Hardcoded API key" — none. 
- "TLS verification disabled" — only debug `INSECURE_SSL_FOR_EVAL`; release no-op. ADB `TrustAll` inherent + pinned; see SEC-008.
- "WebView unsafe" — sandboxed off-screen `about:blank`, no network/file, restricted bridge. 
- "Exported component takeover" — system permission + release no-op + no data in custom scheme. 
- "SQL injection" — no SQL. 
- "Path traversal" — validated package names, app-private roots, atomic writes. 
- "Unsafe deserialization" — safe YAML/JSON. 
- "Shell injection" — metachar block + argv (no shell string concat for app-built commands) + blocked commands; residual SEC-002. 
- "Secrets in logs" — none for keys; SEC-006/SEC-007 minor. 
- "Backup leak" — `allowBackup=false`. 
- "Cancellation leaks" — mostly correct; two `runCatching` → BUG-001/002. 
- "Cleartext HTTP" — blocked except loopback. 

---

## Fix priority & ownership

1. **SEC-001** (High) — fixed. Owner: termux. 
2. **SEC-002** (High) — partially fixed (`ALWAYS_ASK` shell); residual documented. Owner: policy. 
3. **SEC-003** (Medium) — fixed. 
4. **SEC-004/BUG-003** (Medium) — fixed. 
5. **SEC-005/006** (Low) — fixed. 
6. **BUG-001/002** (Medium, functional; see BUG_REPORT) — fixed. 
7. **DEP-1 / PI-1 / OEM** — needs-validation; follow-ups. 

**Smallest reliable changes; no architecture/UI change; no security downgrade; no new dependency.**
