# HMX GravityAgent — Fix Plan

**Project:** `/mnt/sdcard/AIProjects/HMXAI`. **Date:** 2026-11-28.
**Principle:** smallest reliable change; preserve architecture + UI/UX; remove nothing; no new dependency; no security downgrade; no branding/appId/signing change. Fix order = user's priority.

---

## Verified findings → fixes

| ID | Sev | Type | Fix | Status |
|---|---|---|---|---|
| SEC-001 | High | Termux bridge unauth `/v1/exec` | per-install `X-ClosePaw-Token`; loopback already; reject `Origin`; require `application/json`; `hmac.compare_digest`; fail-closed; deploy token (0600); env pass; bump bridge v1→v2; `TermuxBridgeTokenStore`. | **Fixed + sandbox-tested** |
| SEC-002 | High | shell-like bypass approval | `PolicyEngine`: shell-like can't bypass `ALWAYS_ASK`. | **Partial** (SMART unchanged; residual PI-1 documented) |
| SEC-003 | Medium | ALWAYS_ASK not persisted | `AppSettingsStore.load` no longer drops `ALWAYS_ASK`. | **Fixed** |
| SEC-004/BUG-003 | Medium | main-thread `runBlocking` | `MainActivity.deriveOpenAiAuthUiState` → `lifecycleScope.launch` + `withContext(Dispatchers.IO)`. | **Fixed** |
| SEC-005 | Low | OAuth wildcard bind | `ServerSocket(port,50,InetAddress.getLoopbackAddress())`. | **Fixed** |
| SEC-006 | Low | OAuth email PII log | `Log.d(TAG,"OAuth success")`. | **Fixed** |
| BUG-001 | Medium | Cancellation swallowed (TurnExecution) | `try/catch` rethrow `CancellationException`. | **Fixed** |
| BUG-002 | Medium | Cancellation swallowed (PostActionAnalysis) | `try/catch` rethrow `CancellationException`. | **Fixed** |

**Informational** (SEC-007..SEC-012): no code change; documented. **Needs-validation** (PI-1, DEP-1, OEM, sub-agent depth, memory sensitive filter): documented; no unsafe change.

---

## Phase ordering (actual)

1. **Phase 0/1:** inventory; read manifest, Gradle, proguard, network security, CI; trace tool/policy/auth/network/file paths; cross-cutting greps; re-verify prior `docs/audit_*`. 
2. **Phase 2/3:** security + functional audit; mark safe/rejected/needs-validation. 
3. **Phase 4:** emit `HMX_GRAVITYAGENT_SOURCE_AUDIT.md`, `..._SECURITY_AUDIT.md`, `..._BUG_REPORT.md`, `..._FIX_PLAN.md`. 
4. **Phase 5:** apply minimal edits + 1 new file; `python3 -m py_compile`; sandboxed Python functional test. 
5. **Phase 6:** attempt Gradle `compile`/`test`/`lint`/`assemble` in a networked sandbox; **report exact environment limits honestly**. 
6. **Phase 7:** emit `..._FINAL_AUDIT.md`, `..._FIX_REPORT.md`, `..._TEST_REPORT.md`. 

---

## Specific edits

### SEC-001
- `tools/termux-bridge/closepaw_bridge.py`: `BRIDGE_VERSION` "1"→"2"; `import hmac`; `def bridge_token()` (env `CLOSEPAW_BRIDGE_TOKEN` → `~/.closepaw/token`); `Handler.authorized()`; `do_POST` reject `Origin`, require `application/json`, require token; (health public). 
- **new** `app/src/main/kotlin/ai/closepaw/termux/TermuxBridgeTokenStore.kt`. 
- `TermuxBridgeManager.kt`: `BRIDGE_VERSION_EXPECTED` "1"→"2"; `bridgeTokenProvider` ctor param (default `{""}`); `deployBridgeCommand(token)` (write `~/.closepaw/token` 0600); `startBridgeCommand(token)` (`CLOSEPAW_BRIDGE_TOKEN=...`); production wiring to `TermuxBridgeTokenStore`. 
- `TermuxShellTool.kt`: `tokenProvider` ctor param (default `{null}`); add `X-ClosePaw-Token` header. 
- `SessionToolingBootstrapper.kt`: `registerTermuxShellTool` passes `tokenProvider`. 
- **Regression tests to add/run:** `POST` no token→401; wrong→401; no-origin vs `Origin`→403; `text/plain`→415; valid→200; health public; v1→v2 migration redeploy; `TermuxShellTool` sends header. **Sandbox Python test executed (PASS).**

### SEC-002
- `PolicyEngine.kt`: compute `shellLike`; `if (!tool.isScreenChanging) { if (shellLike && currentMode==ALWAYS_ASK) AskUser; return Allow }`. 
- **Tests:** `ALWAYS_ASK`+`shell`→`AskUser`; `SMART`+`shell`→`Allow` (unchanged); `AUTO_APPROVE`+`shell`→`Allow`. **Residual PI-1.**

### SEC-003
- `AppSettingsStore.kt`: `ApprovalMode.valueOf(approvalModeName)`. **Test:** round-trip `ALWAYS_ASK`.

### SEC-004/BUG-003
- `MainActivity.kt`. 

### SEC-005
- `OpenAIOAuth.kt`. 

### SEC-006
- `OnboardingViewModel.kt`. 

### BUG-001
- `TurnExecutionPhaseRunner.kt`. 

### BUG-002
- `PostActionAnalysis.kt`. 

---

## Things intentionally NOT changed (would change intended behavior / unsafe without product sign-off)

- **SEC-002 residual:** requiring approval for `shell`/`termux_shell` in `SMART`. Currently default agent + system prompt treat shell as a utility for read-only file inspection; `PolicyEngine` marks it non-screen-changing. Changing would alter UX and could break eval/QA. **Documented.** 
- **SEC-008 ADB TrustAll** not "fixed" (would break Wireless Debugging; integrity is SPAKE2+pinning). 
- **SEC-007** debug logging not removed (debug-only). 
- **Memory sensitive filter** not added (feature; needs-validation). 
- **No rename** to HMX GravityAgent; **no package/appId/signing/branding change.** 
- **No dependency bumps** (offline; would risk regressions); DEP-1 scan recommended. 
- **No tests removed/silenced.** 
- **`applyIntentPayloadToSettings` debug-only** unchanged. 

---

## Risk / rollback

- SEC-001: bridge restarts redeploy v2 + token; app + bridge shipped together; if token missing bridge `/v1/exec` returns 401 (fail-closed) rather than executing; health unaffected; `kill_old_bridge` reclaims stale v1. Rollback = revert those hunks + `BRIDGE_VERSION`. 
- SEC-003: strictly more honoring user choice. 
- SEC-002: only tightens `ALWAYS_ASK`. 
- BUG-001/002: only restores proper cancellation. 
- All edits localized; no schema/persistence migration; no UI change. 
- **Could not fully build/test in this offline sandbox** (see TEST_REPORT); recommend CI `./gradlew clean assembleDebug lint test`.
