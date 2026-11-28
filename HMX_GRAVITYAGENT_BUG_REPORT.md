# HMX GravityAgent — Functional & Code-Quality Bug Report

**Project:** `/mnt/sdcard/AIProjects/HMXAI`. **Date:** 2026-11-28. **Only verified defects listed.** Cross-references security items where applicable.

---

## Confirmed bugs (fixed)

### BUG-001 — Medium — `CancellationException` swallowed in `TurnExecutionPhaseRunner`

- **Status:** Verified + Fixed.
- **Severity:** Medium. Coroutine-cancellation correctness; a cancelled agent/turn could keep producing a fallback observation and continue.
- **Exact file / lines (pre-fix):** `app/src/main/kotlin/ai/closepaw/agent/TurnExecutionPhaseRunner.kt`, `captureObservationOrText` ~line 214:
```
return runCatching { captureObservationWithSnapshot() }
    .getOrElse { e -> ... ObservationCapture(TextOutput(formatToolResult(toolResult)), null) }
```
`captureObservationWithSnapshot()` is `suspend` and calls `delay(POST_ACTION_SETTLE_MS)` then `services.platform.captureScreen()`. Kotlin's `runCatching` catches `Throwable`, **including `CancellationException`**.
- **Root cause:** `runCatching` does not rethrow `CancellationException`.
- **Execution path:** cancel agent/turn (Stop, shutdown, `job.cancel`, timeout) during the post-action settle delay or capture → `CancellationException` thrown → caught → fallback `ObservationCapture` returned → turn continues instead of promptly cancelling.
- **Impact:** cancellation latency; work after cancellation; possible "agent doesn't stop immediately". No crash; no data corruption. 
- **Fix (implemented):** replace with `try { ... } catch (ce: kotlinx.coroutines.CancellationException) { throw ce } catch (e: Exception) { fallback }`.
- **Verification:** `AgentRunLoopTest`/`TurnExecutionPhaseRunnerTest` cancellation tests; run `:app:testDebugUnitTest`. (Build env limited; see TEST_REPORT.)

### BUG-002 — Medium — `CancellationException` swallowed in `PostActionAnalysis`

- **Status:** Verified + Fixed.
- **Severity:** Medium. Same class as BUG-001.
- **Exact file / lines (pre-fix):** `app/src/main/kotlin/ai/closepaw/tool/action/PostActionAnalysis.kt`, `captureAttempt(...)` ~line 88:
```
delay(delayMs)
val result = runCatching { platform.captureScreen() }
return CaptureAttempt(snapshot=result.getOrNull(), failureMessage=result.exceptionOrNull()?.message)
```
`platform.captureScreen()` is `suspend`. `delay(delayMs)` before it correctly propagates; but cancellation **during** `captureScreen()` is caught by `runCatching` → treated as "capture failed" (`snapshot=null`) instead of cancelling.
- **Root cause:** `runCatching` around a suspending call without `CancellationException` rethrow.
- **Impact:** post-action analysis proceeds on cancellation; degraded stop responsiveness. 
- **Fix (implemented):** `try { Result.success(platform.captureScreen()) } catch (ce: CancellationException){ throw ce } catch (e: Exception){ Result.failure(e) }`.
- **Verification:** `PostActionAnalysisTest` + cancellation; run `:app:testDebugUnitTest`.

### BUG-003 — Medium — `runBlocking` on main thread (see SEC-004)

- Duplicate cross-ref. `MainActivity.deriveOpenAiAuthUiState`. **Verified + Fixed.** Full detail in `HMX_GRAVITYAGENT_SECURITY_AUDIT.md` SEC-004.

---

## Verified correct-by-design (not bugs)

- **`ToolRouter` lifecycle** correct: validate → policy → approval(+timeout, +TOCTOU) → execute → terminal + `cleanupCall` in `finally`; `pendingApprovals`/`cancellationTokens` removed; `cancel`/`cancelAll`; `APPROVAL_TIMEOUT` → cancel; `onApprovalRequired` null → timeout→cancel. 
- **`PolicyEngine`** canonical order; `BLOCKED` floor; `isValidPackageName`; `isEscape`; `browserScriptDecision`. 
- **`Agent` pause/resume/stop** uses `stopRequested` + `Mutex` + `CompletableDeferred`, cancels turn scope; `shouldContinue` checks `stopRequested`. (Not re-run on device.) 
- **Coroutine cancellation rethrown** in `Agent`, `TermuxBridgeManager`, `ToolRouter`, `OpenAiSignIn`, `SessionServices`, `BrowserScriptRunner`, `AgentService` shutdown. 
- **No `GlobalScope`.** `serviceScope` cancelled in `onDestroy`. `lifecycleScope` used. `collectAsStateWithLifecycle`. `Flow` collectors cancelled. 
- **BrowserScriptRunner** cancellation + `NonCancellable` drain + slot; `destroyWebView`. 
- **WebView/Termux/CDP teardown** balanced. `unregisterReceiver` guarded. `goAsync().finish()`. 
- **Compose** keys/remember reviewed; no static `Context`. (Can't fully prove recomposition-free; not a confirmed bug.) 
- **No `!!` on nullable model output;** model output parsed defensively; `opt*`; `getOrNull`. 
- **No `SimpleDateFormat` shared mutation;** `DateTimeFormatter`. `Synchronized`/`Atomic*`/`ConcurrentHashMap` where needed. 
- **`ShellTool`** reads process output concurrently; `waitFor(timeout)`; `destroyForcibly`; async cancelled. 
- **Streaming LLM** `CloudStreamRetry*` bounded `MAX_RETRIES=5`, `CloudStreamRetryPolicy`, `OpenAIErrorClassifier`, `ContextWindowExceededException` → compaction; no infinite retry. **Stop rules** `StopRules`, `OutcomeJudge`, `LoopDetectionPolicy`, `TurnToolPolicy`, eval turn budget safety net. (Functional quality not device-proven; no infinite-loop bug found.) 
- **`MemoryStore`** atomic write; size caps; `@Synchronized`; `apply`. 
- **`SessionRecordingService`** bounded; sanitized. 
- **`AppSettingsStore`** concurrency `Mutex`; `apply`. `AppSettingsState`. 
- **`LLMClientFactory`** `ConcurrentHashMap.compute`, generation check, stale cleanup. 

---

## Needs-validation / potential (not confirmed bugs)

- **Sub-agent (`delegate_task`) recursion depth / tool isolation** not fully re-verified. 
- **OEM accessibility/screenshot reliability** on real devices (OPPO A38). 
- **`runBlocking` in `LLMClientFactory`** inside `compute()` for stale `cleanup()`; correct in practice but `runBlocking` inside `compute` is a smell; no main-thread caller confirmed. 
- **`runCatching` around other suspending calls** (`SessionServices`,`SubAgentRunner`,`AgentModelResolver`,`TermuxShellTool`) — reviewed; no `CancellationException` loss found in agent-control paths, but not exhaustive across 376 files. 
- **`ApprovalMode.ALWAYS_ASK` runtime propagation** `policyEngine.setApprovalMode` on change — SEC-003 fixed persistence; propagation not device-tested. 
- **`memory` sensitive-data filter** absent (see SEC needs-validation). 
- **`ShellTool` blocked-command list** completeness (e.g. `chmod`,`rm` allowed in sandbox); design. 

---

## Environment / testing status

- **No connected Android device/emulator.** 
- **Android build could not be completed in this sandbox** (see `HMX_GRAVITYAGENT_TEST_REPORT.md` for exact environment limits); Kotlin edits verified by source inspection; **`python3 -m py_compile` passed; sandboxed Python functional test of SEC-001 passed.** 
- **No claim** that `./gradlew test`/`assembleDebug`/lint passed here.
