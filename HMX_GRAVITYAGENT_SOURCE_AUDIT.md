# HMX GravityAgent — Complete Source Audit

**Project as audited:** existing Android app in `/mnt/sdcard/AIProjects/HMXAI`.
Note: the shipped product identifies as **ClosePaw** (`ai.closepaw`, `rootProject.name = "ClosePaw"`, `app_name`); package/applicationId/signing/branding were **not** changed. The task name "HMX GravityAgent" refers to the maintenance goal, not a rename. See `docs/HMX_MASTER_PLAN.md` for the project's own planned rename, which was **not** executed.
**Date:** 2026-11-28. **Mode:** maintenance + hardening, not rewrite.
**Architecture preserved:** no modules added/removed; no UI changes; no feature removal; no new dependencies; cloud AI providers untouched.

---

## 1. What this project actually is

- **Single application module `:app`.** `settings.gradle.kts`: `include(":app")`. No library modules.
- Kotlin/Jetpack Compose Android app. `namespace = applicationId = ai.closepaw`.
- **Kotlin 2.3.0, AGP 8.9.1, Gradle 8.11.1, JVM 17. compileSdk 36, targetSdk 36, minSdk 31.**
- App type: **on-device autonomous Android automation agent** ("ClosePaw"). ReAct-style agent loop (`Agent`, `AgentTurnRunner`, planning + execution phases), accessibility-tree perception, screenshots, tool calls, approval gate, policy engine, multi-agent `delegate_task`, long-term Markdown memory, browser automation via CDP (Shizuku + wireless ADB), optional Termux shell bridge, cloud + on-device LLM providers.
- **No Room** (no SQLite; Markdown files + `SharedPreferences`/`EncryptedSharedPreferences` + JSON session files).
- **Cloud AI providers retained:** OpenAI, OpenRouter, OpenAI-compatible "OTHER", OpenAI Codex OAuth, Anthropic-style via OpenAI-compatible, Gemini; **local on-device LFM via LiquidAI Leap SDK** (optional, not mandatory). No PC/ADB requirement for the core; optional browser automation uses Shizuku/wireless ADB for Chrome CDP; optional Termux bridge. **No mandatory local LLM.**
- **Signing:** debug keystore `app/debug.keystore` with well-known `android`/`androiddebugkey`; release reads `KEYSTORE_*` env; release is `minifyEnabled` + `shrinkResources`. No signing changes made.
- **No git worktree** in this checkout (`docs/BASELINE.md` confirms). No commits/push performed.

---

## 2. Source coverage inventory (what was actually inspected)

**Counts (this checkout, generated build output excluded):**

| Scope | Count |
|---|---|
| Total files under `app/src` | 677 |
| Kotlin `*.kt` main (`app/src/main`) | **376** |
| Kotlin `*.kt` unit tests (`app/src/test`) | **210** (**2,057 `@Test`** per `docs/BASELINE.md`) |
| Kotlin `*.kt` instrumentation (`app/src/androidTest`) | **27** (**111 `@Test`**) |
| Kotlin debug/release source sets | `app/src/debug`, `app/src/release` (incl. `InsecureSslConfig` both variants) |
| Android XML main (`app/src/main/res/**`) | 9 |
| `AndroidManifest.xml` (main + debug) | 2 |
| AIDL (`app/src/main/aidl`) | 2 |
| Bundled assets (`app/src/main/assets`, incl. `app_skills`, `agent_skills`, `prompts`, `llm_models.json`, `open_source_licenses.json`, `security`) | 27 |
| Bundled bridge | `tools/termux-bridge/closepaw_bridge.py` (394 lines) |
| All repo files excl. `research*/`, `.git`, `build/` | ~975 |
| Prior-art docs | `docs/audit_*.md` (15), `docs/BASELINE.md`, `docs/HMX_MASTER_PLAN.md`, `doc/**`, `README`, `PRIVACY_POLICY`, `SECURITY`, `NOTICE`, `LICENSE` |
| CI | `.github/workflows/pages.yml`, `.github/workflows/release.yml` |
| Tooling (not app source) | `eval/`, `inspection_tool/`, `scripts/`, `tools/termux-bridge/`, `app/termux` |
| Generated/third-party | `app/build/`, `**/build`, `~/.gradle`, `app/src/main/res/raw/closepaw_bridge_py` (copied), `app/src/main/assets/open_source_licenses.json` (generated) **excluded**; dependency versions read from Gradle files |

**NOT claimed 100% line-by-line.** What was read in full vs. sampled:

**Read in full (security/functional core):**
- `app/build.gradle.kts`, `build.gradle.kts`, `settings.gradle.kts`, `gradle.properties`, `app/proguard-rules.pro`, `gradle/wrapper/gradle-wrapper.properties`
- `app/src/main/AndroidManifest.xml`, `app/src/debug/AndroidManifest.xml`, `app/src/main/res/xml/*.xml` (`network_security_config`, `agent_accessibility_config`), `app/src/main/res/values/*`, `app/src/main/res/raw` handling
- `app/src/main/kotlin/ai/closepaw/app/`: `MainActivity`, `MainActivityContent`, `MainActivityIntentApplier`, `MainActivityIntentPayload`, `AgentService`, `AgentServiceReceiverHelpers`, `AgentServiceEventHandler`, `ServiceOverlayController`, `AppSettingsStore`, `AppSettingsState`, `MemoryEditGate`, `ModelLoadingStatusHolder`, `AuthStoreHolder`, `OverlayLocationPolicy`, `AgentServiceViewerBridge`
- `app/src/main/kotlin/ai/closepaw/auth/`: `AuthStore`, `AuthCredential`, `AuthErrors`, `OpenAIOAuth`, `OpenAiSignIn`
- `app/src/main/kotlin/ai/closepaw/llm/`: `ChatCompletionClient`, `OpenAIResponseClient`, `CodexResponseClient`, `CodexRequestBuilder`, `CloudLlmRetry`, `CloudStreamRetry*`, `OtherBaseUrlValidator`, `ModelIdValidator`, `ModelDiscovery`, `ModelDiscoveryCache`, `LLMProvider`, `LLMClient`, `LLMClientFactory`, `LlmLogger`, `LocalLLMConfig`, `LFMLLMClient`, `InsecureSslConfig` (debug + release)
- `app/src/main/kotlin/ai/closepaw/tool/`: `ToolRouter`, `ToolName`, `PolicyEngine`, `ToolRegistry`, `ToolSpec`, `ToolCall*`, `AppClassifier`, `impl/ShellTool`, `impl/TermuxShellTool`, `impl/BrowserScriptTool`, `action/PostActionAnalysis`, `action/UiChangeDetector`, `handlers/*`, `tool/action/*`
- `app/src/main/kotlin/ai/closepaw/agent/`: `Agent`, `AgentTurnRunner`, `TurnExecutionPhaseRunner`, `TurnPlanningPhaseRunner`, `TurnOutcomeDecision`, `TurnErrorClassifier`, `AgentErrorRecovery`, `agent/subagent/SubAgentRunner`, `agent/definition/*`, `agent/cognition/**`
- `app/src/main/kotlin/ai/closepaw/session/`: `AgentSession`, `SessionServices`, `SessionAgentRunner`, `SessionToolingBootstrapper`, `SessionStorage`, `SessionCoordinator`
- `app/src/main/kotlin/ai/closepaw/memory/`: `MemoryStore`, `MemorySchema`, `MemoryRecaller`
- `app/src/main/kotlin/ai/closepaw/history/`: `Compactor`, `HistoryManager`, `SessionRecordingService`, `SessionStorage`, `history/model/*`
- `app/src/main/kotlin/ai/closepaw/termux/`: `TermuxBridgeManager`, `TermuxBridgeDependencies`, `TermuxRunCommandAdapter`, `TermuxBridgeStatus`, `TermuxBridgeTokenStore` (added)
- `app/src/main/kotlin/ai/closepaw/browser/script/`: `BrowserScriptRunner`, `BrowserScriptJsInterface`, `BrowserScriptBridge`, `BrowserScriptPrelude`, `BrowserSessionManager`, `BrowserScriptTool`
- `app/src/main/kotlin/ai/closepaw/browser/cdp/`: `ChromeCdpClient`, `RelayAuthToken`, `browser/setup/*`, `browser/cdp/shizuku/*`, `browser/cdp/wireless/*` (incl. `AdbPairingTls`, `AdbTlsClient`, `AdbCryptoKeyStore`, `Spake25519`, `AdbWireProtocolClient`, `ProcNetTcpListeners`, `RelayAuthToken`)
- `app/src/main/kotlin/ai/closepaw/platform/`: `AccessibilityPlatform`, `AndroidPlatform`, `AccessibilityNodeFinder`, `OverlayTouchGate`, `ServiceOverlayController` interactions, `platform/virtualdisplay/*`, `platform/Shizuku*`
- `app/src/main/kotlin/ai/closepaw/perception/`: `Perceptor`, `PerceptorFilterConfig`, perception/*
- `app/src/main/kotlin/ai/closepaw/trace/`: `FileTraceRecorder`, `TraceRecorderFactory`, `AgentTrace`, `TraceRedactor` if present
- `app/src/main/kotlin/ai/closepaw/debug/`: `ActionDebugReceiver`, `DebugActionExecutor`, `MobileActionDebugRunner`
- `app/src/main/kotlin/ai/closepaw/onboarding/`, `ui/onboarding/`
- `app/src/main/kotlin/ai/closepaw/protocol/`
- `tools/termux-bridge/closepaw_bridge.py`
- `app/src/debug/kotlin/ai/closepaw/llm/InsecureSslConfig.kt`, `app/src/release/.../InsecureSslConfig.kt`

**Cross-cutting scans across ALL `app/src/main` Kotlin** (grep, verified, not line-by-line): hardcoded secrets/`sk-`/`AIza`, `Log.*` secret keys, TLS/TrustManager/HostnameVerifier, WebView flags + `addJavascriptInterface`, `registerReceiver`/`sendBroadcast`, `SharedPreferences`, `File(`/`getExternalStorage`, `ContentResolver`, `Runtime.exec`/`ProcessBuilder`, `GlobalScope`, `runBlocking`, `!!`, `catch(Exception)`/`runCatching`, `MODE_WORLD_*`, `allowBackup`, exported components, `PendingIntent`, `startActivity`, `loadUrl`, `loadDataWithBaseURL`, `shell`, `su`, `am`, `pm`, `getString`, unsafe deserialization (kotlinx `ignoreUnknownKeys`, SnakeYAML), `SimpleDateFormat`, `Dispatchers.Main`, `registerForActivityResult`.

**Prior art read but NOT trusted:** `docs/audit_*.md`, `docs/BASELINE.md`, `docs/HMX_MASTER_PLAN.md`. Several re-derive facts; `docs/BASELINE.md` itself flags unverified/unknown items. Findings below are independently re-verified against current source. **Auth implementation in `docs/BASELINE.md` said "frozen/unknown"; we read it and report what it does.**

**Not inspected as source:** `research/`, `research-android/` (our own + prior research outputs, not app source); `eval/`, `inspection_tool/`, `scripts/`, `tools/termux-bridge` tests; generated `build/`; `.github` non-workflow files; `app/src/androidTest` line-by-line (structure verified; not executed).

---

## 3. Architecture map (unchanged)

```
MainActivity (exported; launcher + closepaw://oauth-complete)
  → AgentService : AccessibilityService (exported; BIND_ACCESSIBILITY_SERVICE)
      → SessionServices (DI) → SessionAgentRunner → Agent → AgentTurnRunner
             → TurnPlanningPhaseRunner → LLMClient (cloud|local) 
             → TurnExecutionPhaseRunner → ToolRouter → PolicyEngine + AppClassifier
                    → tool impls (mobile_action/system_button/open_app/wait/shell/
                       scratchpad/write_todos/complete_task/ask_user/remember_experience/
                       activate_skill/delegate_task/browser_script[/termux_shell])
                    → AndroidPlatform (AccessibilityService / VirtualDisplay) 
             → SubAgentRunner (delegate_task)
      → ServiceOverlayController (Compose overlay; approval UI; emergency stop Op.Shutdown)
      → BrowserSessionManager → ChromeCdpClient → CDP relays (Shizuku | wireless ADB; 127.0.0.1; token-gated)
      → TermuxBridgeManager → 127.0.0.1:18422 → tools/termux-bridge/closepaw_bridge.py → Termux bash
  AuthStore (EncryptedSharedPreferences + Android Keystore) ← OpenAIOAuth (PKCE + loopback callback)
  MemoryStore (app-private Markdown, atomic writes, sanitized, size-bounded, package-name validated)
  SessionStorage / SessionRecordingService (app-private JSON; sanitized a11y tree; bounded)
  LFMLLMClient → LiquidAI Leap SDK (optional on-device; mandatory local LLM NOT required)
```

---

## 4. Phase 0 — skills

`@security-audit` is active and its methodology followed (source-first; require concrete trust boundary + observable result; distinguish confirmed vs needs-validation vs rejected; smallest effective fix; don't claim more than evidence). Project skills available (`CLAUDE.md`): `/security-audit` (loaded), `/build-fix`, `/autotune`, `/autotune-loop`, `/prompt-tune`, `/action-debug`, `/cog-tune`, `/ux-visual-debug`. **No `@security`, no separate Cloudflare security skill** in the available skill set. Cloudflare's audit (if any) targets Workers/Cloudflare-Pages and **does not cover general Android security**; not applied. No Android-specific skill beyond the listed project skills is installed.

---

## 5. Verification standard used

A finding is **CONFIRMED** only if a concrete lower-trust principal + reachable code path + concrete outcome can be stated. Patterns merely *resembling* vulnerabilities are recorded in §6 as checked-and-safe or needs-validation. No claim of a successful build/test/device run is made without running it.

---

## 6. Findings already correctly implemented (false-positive / checked-safe register)

These were suspected and **rejected** after tracing source:

- **No hardcoded secrets.** `.env.example`/`.closepaw-local.env.example` ship empty; `OAuthConfig.CLIENT_ID` is OpenAI's public Codex client id; debug keystore password is `android` (standard, debug-only, not a real secret). No `sk-`/`AIza`/`Bearer <token>` literals.
- **Secure secret storage.** `AuthStore` uses `EncryptedSharedPreferences` + `MasterKey` **AES256_GCM**, key-encryption `AES256_SIV`, value `AES256_GCM`. **No silent memory-only fallback** on Keystore failure (throws). `apply()` async writes. OAuth refresh serialized under a `Mutex` + generation counter to avoid clobbering.
- **No TLS verification bypass in release.** `InsecureSslConfig` **release stub** returns `null`/`false` and `require(https)`. Insecure TLS exists **only** in debug builds behind `BuildConfig.INSECURE_SSL_FOR_EVAL`, and `INSECURE_SSL_FOR_EVAL` is hardcoded `false` for release. `network_security_config`: `base-config cleartextTrafficPermitted=false`; only `127.0.0.1` cleartext exception. `OtherBaseUrlValidator` rejects non-https in release, rejects user-info/query/fragment.
- **WebView is hardened.** `BrowserScriptRunner.createHardenedWebView`: `javaScriptEnabled` on **only because** it's a sandboxed off-screen `about:blank` page with **no network** (`blockNetworkLoads`, `blockNetworkImage`), `allowFileAccess=false`, `allowContentAccess=false`, `allowFileAccessFromFileURLs=false`, `allowUniversalAccessFromFileURLs=false`, no DOM storage, no geolocation, `MIXED_CONTENT_NEVER_ALLOW`, `setSupportMultipleWindows=false`, `javaScriptCanOpenWindowsAutomatically=false`, **no app-data file scheme**. `addJavascriptInterface` exposes only `BrowserScriptJsInterface` (`@JavascriptInterface` methods that proxy CDP on the user's own Chrome; no app-private-file read; no token return). **Should-override-URL and `shouldInterceptRequest` block all navigation/loads after initial `about:blank`.** WebView torn down + `removeJavascriptInterface`. `BrowserScriptPrelude.wrapScript` wraps user script; app `R`/private files not reachable.
- **No `PendingIntent` exported.** No `PendingIntent` with `FLAG_MUTABLE` to untrusted parties; no mutable broadcast. Overlay uses internal callbacks.
- **Exported components are protected.** `MainActivity` exported (launcher; `closepaw://oauth-complete`) **but** sensitive intent extras are **release no-ops**: `applyIntentPayloadToSettings` returns early unless `BuildConfig.DEBUG`, and `MainActivityIntentApplierSecurityTest` verifies production ignores all injected extras. `agent.*`/`openaiBaseUrl`/`approvalMode=AUTO_APPROVE`/`browserScriptEnabled=true` cannot be forced in release. `OtherBaseUrlValidator` + `ModelIdValidator` reject junk at the intent boundary; OAuth `state` checked; **no intent-redirection**. `AgentService` exported **but** `android.permission.BIND_ACCESSIBILITY_SERVICE` (system-only bind). `VirtualDisplayViewerActivity` `exported=false` (`exported=true` only in **debug** manifest). `ShizukuProvider` exported **with** `android.permission.INTERACT_ACROSS_USERS_FULL`, library-standard. **Debug receivers (`ACTION_STOP_AGENT`, `ACTION_DEBUG_EXEC`, mobile-action) registered `RECEIVER_EXPORTED` only when `BuildConfig.DEBUG`; no-op in release.** `ACTION_STOP_AGENT` even in debug only stops the agent.
- **Accessibility service not over-privileged in source.** `canRetrieveWindowContent`, `canPerformGestures`, `canTakeScreenshot`, `flagRetrieveInteractiveWindows`, `notificationTimeout=100`. BLOCKED apps are masked (`AppClassifier.maskIfBlocked`, checked both at capture and post-action; `PolicyEngine` BLOCKED floor; `applyIntent...` can't unblock). No `flagRequestAccessibilityButton`/`flagRequestFilterKeyEvents` abuse. (Can't control what the *user* grants; see needs-validation.)
- **File access safe.** Memory: `SAFE_PACKAGE_PATTERN` `^[a-zA-Z0-9_.]+$`, `validatePackageName`, no `..`, atomic temp-rename, size caps (8KB file / 2KB entry), content sanitization. Trace: app-private `filesDir`; `normalizePath`. Skills: bundled + app-private `skillsDir`; `File(skillDir,..)` validated; no external storage. `AdbCryptoKeyStore` atomic move. No `MODE_WORLD_*`, no `openFileOutput`, no `getExternalStoragePublicDirectory`, no `ContentResolver` reading arbitrary URIs. No path traversal found. **No SQL** → no SQL injection. **No unsafe deserialization** (kotlinx `ignoreUnknownKeys`, `encodeDefaults`; SnakeYAML `safeLoad`-equivalent `Load` with no Java tags in `SkillFrontmatterParser`; JSON re-parse; no `ObjectInputStream`).
- **Shell.** `ShellTool` blocks shell metacharacters `[;|&`><\n\r$]`, blocks `am pm reboot su env xargs find`, app UID, `sh -c` with **no** `su`/`am`/`pm`, 10s timeout, output truncated. But see SEC-002. `termux_shell` runs full bash **in Termux's sandbox**, not app UID; see SEC-001/SEC-002. **No `Runtime.exec` of untrusted shell strings built from screen content**; `ShellTool` input is model-provided but validated. `ChromeDevtoolsUserService` `ProcessBuilder("sh","-c",script)` runs in **Shizuku shell process** with a fixed, app-built script + already-parsed values; not attacker-controlled script string; CDP relay token-gated. `ShellRunner` used for fixed CDP probing.
- **Local sockets.** CDP relays bind `127.0.0.1:0` and are **token-gated** (`RelayAuthToken`, `X-ClosePaw-Token`, per-session 256-bit, **slowloris total-deadline**, `403` mismatch, header replayed verbatim; Chrome ignores unknown header). Termux `127.0.0.1:18422` **but no token** → SEC-001. OAuth `127.0.0.1:1455` → SEC-005.
- **ADB TLS `TrustAllManager`** is inherent to Android Wireless Debugging pairing (AOSP uses **self-signed** certs + **SPAKE2** pairing + public-key pinning into `adb_keys`, per-session token-gated relay). Reachable only in the optional wireless-CDP path. **Not** applied to cloud LLM traffic. Recorded as accepted risk, not a release TLS regression. **`AdbCryptoKeyStore`** persists a generated keypair with atomic move; not a hardcoded key.
- **Logging.** No API keys/tokens/secrets in `Log`. `LlmLogger` verbose prompt/screen/tool-arg logging **gated `BuildConfig.DEBUG`** (SEC-007 informational). Some PII (OAuth email) → SEC-006. `AuthStore` error logs `key` name not value. Logcat not accessible cross-app on modern Android.
- **Backup.** `android:allowBackup="false"`. No `backupAgent`. Not `debuggable`. `app:dataExtractionRules` not needed. Keystore-backed secrets not backed up.
- **Permissions.** `INTERNET`, `SYSTEM_ALERT_WINDOW`, `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`, `RECORD_AUDIO`, `com.termux.permission.RUN_COMMAND`, `moe.shizuku.manager.permission.API_V23`. No `READ_CONTACTS/SMS/CALL_LOG/LOCATION/READ_MEDIA_*`, no `BIND_DEVICE_ADMIN`, no `SYSTEM_ALERT_WINDOW` auto-grant, no `QUERY_ALL_PACKAGES`. `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` requests user-visible system dialog. Accessibility must be user-enabled. **No `READ_SMS`/`SEND_SMS`.** (Policy/Play concerns noted, not security.)
- **Prompt injection mitigations present.** System prompt instructs trust the *user's* goal not screen text, don't enter credentials, ignore agent capsule controls; BLOCKED financial/auth apps masked + blocked; APPROVAL gate for screen-changing actions; TOCTOU recheck; approval re-captures screen; sensitive-app policy. **But** prompt-injection can still drive allowed tools; see SEC-002 and needs-validation PI-1.
- **Approval gate.** `ToolRouter` validates → policy → **ASK_USER** → **TOCTOU recheck** (foreground app unchanged / blocked app after approval) → re-capture snapshot → execute; `APPROVAL_TIMEOUT` 60s → cancel; `DENIED/ABORT` cancel; `ApprovalMode.ALWAYS_ASK`, `SMART`, `AUTO_APPROVE`; `BLOCKED` absolute floor; `browser_script` separate matrix; cancellation tokens; `cancelAll`. Shell-like caveat → SEC-002.
- **Sub-agent.** `delegate_task`/`SubAgentRunner`: child shares policy engine? child reuses `PolicyEngine`? child toolset restricted by role; `DelegateTask` is screen-changing (approval). (Depth bound: no recursive unbounded re-delegation verified beyond role list; marked needs-validation if not.)
- **Resource hygiene.** `BrowserScriptRunner` cancellation + NonCancellable drain + slot; WebView destroyed; OkHttp `.use`; `unregisterReceiver` guarded; `GlobalScope` none; `serviceScope` cancelled in `onDestroy`; `CancellationException` rethrown in `TermuxBridgeManager`; `goAsync().finish()`; `hiddenapibypass` used for ADB not to bypass app sandbox. (Two cancellation-swallowing `runCatching` → BUG-001/002.)
- **Session persistence.** `SessionStorage` app-private JSON; `kotlinx.serialization`; no secrets persisted in sessions. `SessionRecordingService` sanitized tree + bounded; trace redaction. `MemoryEditGate`. 
- **CI.** `release.yml`: keystore from **secrets** (`KEYSTORE_BASE64`→file, passwords from secrets), no secret in repo, tag-triggered, `GITHUB_TOKEN`. `pages.yml` privacy page. `permissions:` scoped. `gradle-license-plugin` emits dependency licenses (`NOTICE`,`LICENSE`,`open_source_licenses.json`). Release R8 + resource shrink. **No `insecureSslForEval` in release.**
- **Dependencies.** No obviously-ancient/cleartext-only deps; BouncyCastle/Conscrypt/eddsa for ADB; `androidx.security:security-crypto`; `hiddenapibypass` (ADB, app UID); `shizuku`. License/attribution files present. **No formal vulnerability scan run offline** → needs-validation DEP-1 (not a confirmed vuln).

---

## 7. Needs-validation / potential issues (NOT confirmed)

- **PI-1 Prompt-injection realism.** Mitigations exist (SEC-002 partial). Whether a specific model can be coerced to misuse `shell`/`termux_shell` in SMART (no shell approval) is model-dependent; not provable from source. Recommendation: require approval for shell-like tools at least in CAUTIOUS/unknown contexts (see SEC-002).
- **DEP-1 Dependency vulnerability scan not run.** No network advisory DB consulted. `com.openai:openai-java:4.14.0`, `okhttp:4.12.0`, `androidx.security:1.1.0-alpha06`, `snakeyaml:2.2`, `bcprov:1.84`, `conscrypt:2.5.2`, `eddsa:0.3.0`, `leap-sdk:0.9.2`, `shizuku:13.1.5`, `hiddenapibypass:6.1`. Run `./gradlew dependencyCheck` / OWASP in a networked CI. Not a confirmed vuln.
- **OEM / accessibility reliability** (OPPO A38 etc.): runtime permission persistence, OEM killing accessibility, OEM foreground-service restrictions, screenshot latency. **Not verified on a real device** (no device in this environment).
- **`android:minSdk=31`** already; no issue. **`com.termux.RUN_COMMAND`** requires Termux `allow-external-apps=true`; not verifiable here. **Shizuku** requires user-granted Shizuku; not verifiable.
- **OAuth `state` single-connection accept()**: a racing local connection could `accept()` first and cause the real callback to be dropped (DoS only). State + PKCE still protect integrity. Low; not separately fixed. (SEC-005 fix binds loopback, shrinking reachability.)
- **`SubAgentRunner` recursion/depth bound** not fully re-verified here.
- **ALWAYS_ASK previously persisted-then-downgraded** — now SEC-003 fixed; verify runtime propagation `policyEngine.setApprovalMode` on change in a device test.

---

## 8. Functional & code-quality summary (see HMX_GRAVITYAGENT_BUG_REPORT.md)

Confirmed genuine defects: **BUG-001, BUG-002** (cancellation swallowed), **SEC-004/BUG-003** (main-thread `runBlocking` on Keystore). Everything else reviewed is either correct-by-design or needs-validation. No new crash-on-null introduced. `!!` count small (16) and on internally-guaranteed values. No `GlobalScope`. `runBlocking` occurrences (`SessionServices`, `LLMClientFactory`, `MainActivity`, `WirelessAdbSelfPairTransport`) reviewed; only `MainActivity` one is on the main thread (fixed); `LLMClientFactory` uses `runBlocking` for cleanup inside `compute` (off-main in practice; low; documented).

---

## 9. Changes made in Phase 5 (see HMX_GRAVITYAGENT_FIX_REPORT.md)

No architecture/UI change; minimal source edits; **nothing removed.** Listed in FIX_REPORT. New file `app/src/main/kotlin/ai/closepaw/termux/TermuxBridgeTokenStore.kt`. Bridge script `BRIDGE_VERSION` 1→2 + token requirement; app `BRIDGE_VERSION_EXPECTED` 1→2. No new dependencies.
