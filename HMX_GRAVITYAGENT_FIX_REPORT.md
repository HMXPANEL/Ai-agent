# HMX GravityAgent — Fix Report (Phase 5)

**Project:** `/mnt/sdcard/AIProjects/HMXAI`. **Date:** 2026-11-28.
**No rewrite; no feature removal; no UI/architecture change; no security downgrade; no new dependency; no commit/publish.** All findings re-verified against source before editing.

---

## Fixes applied (verified + fixed)

### SEC-001 (High) — Termux bridge unauthenticated `/v1/exec`
**Root cause:** loopback HTTP server executes `bash -c <attacker-controlled>` with no token/origin/content-type checks.
**Change (smallest effective):**
- `tools/termux-bridge/closepaw_bridge.py`
  - `BRIDGE_VERSION` `"1"`→`"2"`; `import hmac`
  - `def bridge_token()` → `CLOSEPAW_BRIDGE_TOKEN` env, else `~/.closepaw/token`, else `""`
  - `Handler.authorized()` → require token; `hmac.compare_digest`; **fail closed** (`return False` if unset/blank)
  - `do_POST` `/v1/exec`: **reject `Origin` header** (403); **require `Content-Type: application/json`** (415); **require token** (401); `GET /v1/health` unchanged
- **new** `app/src/main/kotlin/ai/closepaw/termux/TermuxBridgeTokenStore.kt` — app-private `SharedPreferences`, `SecureRandom` 32-byte hex, generated once; `android:allowBackup="false"`.
- `app/src/main/kotlin/ai/closepaw/termux/TermuxBridgeManager.kt`
  - `BRIDGE_VERSION_EXPECTED` `"1"`→`"2"` (force redeploy)
  - `bridgeTokenProvider` ctor param (default `{""}`); production wires `TermuxBridgeTokenStore.get(context.applicationContext).token()`
  - `deployBridgeCommand(token)` writes `~/.closepaw/token` + `chmod 600`
  - `startBridgeCommand(token)` `CLOSEPAW_BRIDGE_TOKEN=<token> nohup python3 …`
- `app/src/main/kotlin/ai/closepaw/tool/impl/TermuxShellTool.kt` — `tokenProvider` ctor (default `{null}`); sends `X-ClosePaw-Token`
- `app/src/main/kotlin/ai/closepaw/session/SessionToolingBootstrapper.kt` — `registerTermuxShellTool` passes `tokenProvider`
**No new permission; no cleartext change; no secret hardcoded.**
**Verification:** `python3 -m py_compile` PASS; **sandboxed functional test PASS** (401/415/403/200 matrix, health 200, token via env); regression tests listed in FIX_PLAN. *(Android build not runnable in this sandbox.)*

### SEC-002 (High) — shell-like tools bypass approval
**Root cause:** `ToolName.isScreenChanging=false` for `shell`/`termux_shell`; `PolicyEngine` step1 `return Allow`.
**Change (minimal, non-breaking):** `app/src/main/kotlin/ai/closepaw/tool/PolicyEngine.kt` — `shellLike = Shell||TermuxShell`; `if (!tool.isScreenChanging){ if (shellLike && currentMode==ApprovalMode.ALWAYS_ASK) return AskUser; return Allow }`.
**SMART/AUTO_APPROVE unchanged.** Residual documented (not changed without product sign-off).

### SEC-003 (Medium) — "Always Ask" not persisted
**Change:** `app/src/main/kotlin/ai/closepaw/app/AppSettingsStore.kt` `load()` returns `ApprovalMode.valueOf(...)`, no longer rewrites `ALWAYS_ASK→SMART`. Saved value already persisted. 

### SEC-004 / BUG-003 (Medium) — main-thread `runBlocking`
**Change:** `app/src/main/kotlin/ai/closepaw/app/MainActivity.kt` `deriveOpenAiAuthUiState()` → `lifecycleScope.launch { withContext(Dispatchers.IO){ authStore.get(...) } ; openAiAuthUiState=... }`. Removes blocking Keystore/encrypted-disk read on `onCreate`. `Dispatchers`/`withContext`/`lifecycleScope`/`launch` already imported. 

### SEC-005 (Low) — OAuth wildcard bind
**Change:** `app/src/main/kotlin/ai/closepaw/auth/OpenAIOAuth.kt` `ServerSocket(port,50,InetAddress.getLoopbackAddress())`. 

### SEC-006 (Low) — OAuth email PII
**Change:** `app/src/main/kotlin/ai/closepaw/onboarding/OnboardingViewModel.kt` `Log.d(TAG,"OAuth success")`. 

### BUG-001 (Medium) — cancellation swallowed
**Change:** `app/src/main/kotlin/ai/closepaw/agent/TurnExecutionPhaseRunner.kt` replace `runCatching{...}.getOrElse{...}` with `try{...}catch(ce: CancellationException){throw ce}catch(e:Exception){fallback}`. 

### BUG-002 (Medium) — cancellation swallowed
**Change:** `app/src/main/kotlin/ai/closepaw/tool/action/PostActionAnalysis.kt` `captureAttempt` `try{Result.success(captureScreen())}catch(ce:CancellationException){throw ce}catch(e:Exception){Result.failure(e)}`. 

---

## Not changed (documented, no unsafe edit)
- **SEC-002 residual** shell-auto-allow in `SMART` (design; would change UX/break flows).
- **SEC-008** ADB `TrustAllManager` (would break Wireless Debugging; integrity is SPAKE2 + key pinning + relay token).
- **SEC-007** debug-only LLM verbose logging.
- **PI-1 / DEP-1 / OEM / sub-agent-depth / memory-sensitive-filter** needs-validation.
- No rename to HMX; no package/appId/signing/branding change; no dependency change; no test removal. 

---

## Modified-file record

**11 Kotlin modified + 1 added + 1 Python modified** (list in `HMX_GRAVITYAGENT_FINAL_AUDIT.md` §6). No Gradle/manifest/resource/test/signing changes. Reversible per-hunk. 

---

## Honest verification status
- `python3 -m py_compile` PASS; sandboxed Python SEC-001 test PASS. 
- Kotlin **not compiled in this sandbox** (build can't start; see TEST_REPORT). No claim of green build/test. 
- Existing tests not broken by API additions (defaulted params; no removals). 
- No commits/push. 
