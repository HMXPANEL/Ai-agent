# HMX GravityAgent — Final Audit

**Project:** `/mnt/sdcard/AIProjects/HMXAI` (`ai.closepaw`, ClosePaw; single `:app`; minSdk 31 / targetSdk 36 / compileSdk 36; Kotlin 2.3.0 / AGP 8.9.1 / Gradle 8.11.1 / JVM17).
**Date:** 2026-11-28. **No rewrite; no feature removal; no architecture/UI change; no branding/appId/signing change; no new dependency; no commit/publish.**

---

## 1. Totals

| Metric | Value |
|---|---|
| Total source files discovered (`app/src`) | **677** |
| Kotlin `*.kt` main | **376** (+ 1 new added = 377 in tree) |
| Kotlin `*.kt` unit tests | **210** |
| Kotlin `*.kt` instrumentation | **27** |
| Kotlin `*.kt` total | **615** (+1) |
| Android XML main | 9 |
| Manifests (main+debug) | 2 |
| AIDL | 2 |
| Assets | 27 |
| CI workflows | 2 |
| Termux bridge | `tools/termux-bridge/closepaw_bridge.py` (394→398) |
| Modules | 1 (`:app`) |
| Unit `@Test` (declared; **not executed here**) | ~2,057 |
| Instrumentation `@Test` (declared; **not executed**) | ~111 |

**Files & modules actually inspected:** see `HMX_GRAVITYAGENT_SOURCE_AUDIT.md` §2. **Not claiming 100% line-by-line**; lists full-read vs sampled vs excluded. `research*/`, `docs/audit_*` read but **not trusted**; findings re-verified against source. No generated `build/`, `~/.gradle`, or third-party generated files treated as source.

---

## 2. Status vocabulary used

- **Verified + Fixed** — confirmed in source; minimal change applied; verification method stated.
- **Verified + Not Fixed** — confirmed; intentionally not changed (would alter intended behavior / needs product sign-off / can't test); documented.
- **Potential issue — needs more evidence** — source-grounded hypothesis; specific missing fact named; **no severity**.
- **Not tested because of environment limitations** — couldn't run here; honest.
- **False positive / rejected** — traced and ruled out.

---

## 3. Security findings by severity

### Confirmed

| ID | Sev | Title | Status |
|---|---|---|---|
| SEC-001 | **High** | Termux bridge `/v1/exec` unauthenticated arbitrary bash on loopback | **Verified + Fixed** (+ sandbox-tested) |
| SEC-002 | **High** | `shell`/`termux_shell` bypass confirmation & policy gate (incl. `ALWAYS_ASK`) | **Verified + Partially Fixed**; residual documented |
| SEC-003 | Medium | "Always Ask" silently downgrades to SMART on restart | **Verified + Fixed** |
| SEC-004 / BUG-003 | Medium | main-thread `runBlocking` on Keystore/encrypted disk at startup | **Verified + Fixed** |
| SEC-005 | Low | OAuth callback server binds wildcard (`0.0.0.0`) | **Verified + Fixed** |
| SEC-006 | Low | OAuth user email in logcat (PII) | **Verified + Fixed** |
| SEC-007 | Informational | Debug-only full LLM prompt/screen/tool-arg logging | no change (documented) |
| SEC-008 | Informational | ADB Wireless-Debugging `TrustAllManager` | accepted risk (SPAKE2+pinning+token; not applied to cloud LLM) |
| SEC-009 | Informational | Debug-only exported receivers + debug TLS toggle | safe in release (documented) |
| SEC-010 | Informational | `ShellTool` sandbox scope | documented; residual SEC-002 |
| SEC-011 | Informational | R8/ProGuard release config | fine |
| SEC-012 | Informational | `allowBackup=false`, not debuggable, app-private+Keystore | confirmed |

**Critical:** none. **High:** SEC-001, SEC-002. 

### Needs-validation (no severity)
PI-1 (prompt-injection realism given SEC-002); DEP-1 (offline; no advisory scan; dependency list); OEM/real-device on OPPO A38; sub-agent recursion bound; memory sensitive-data filter absence; `LLMClientFactory` `runBlocking` inside `compute`; `ALWAYS_ASK` runtime propagation; completeness of `ShellTool` blocklist.

### False positives / rejected (verified safe)
No hardcoded secrets; secure Keystore storage + no silent fallback; no release TLS bypass; hardened sandboxed WebView + restricted bridge; no exported-component takeover; no SQL; no path traversal; safe (de)serialization; no shell injection in app-built argv; no key logging; backup disabled; scoped permissions; balanced resource/cancellation; token-gated CDP relays + slowloris defense. (Full list in SECURITY_AUDIT §6.)

---

## 4. Functional bugs discovered (verified)

| ID | Sev | Title | Status |
|---|---|---|---|
| BUG-001 | Medium | `CancellationException` swallowed (`runCatching` around suspending `captureObservationWithSnapshot` incl. `delay`) | **Verified + Fixed** |
| BUG-002 | Medium | `CancellationException` swallowed (`runCatching { captureScreen() }`) | **Verified + Fixed** |
| BUG-003 | Medium | `runBlocking` on main thread | **Verified + Fixed** |

**Checked & correct-by-design:** `ToolRouter`, `PolicyEngine`, `Agent` pause/resume/stop, cancellation rethrow, no `GlobalScope`, lifecycle, `BrowserScriptRunner`, bounded retries, `MemoryStore`, etc. (BUG_REPORT.)

---

## 5. Confirmed issues fixed (Phase 5)

**8 findings + new store.** SEC-001, SEC-002(partial), SEC-003, SEC-004, SEC-005, SEC-006, BUG-001, BUG-002 + `TermuxBridgeTokenStore`. See `HMX_GRAVITYAGENT_FIX_REPORT.md`.

**Verified-not-fixed:** SEC-002 residual (SMART shell auto-allow; `ALWAYS_ASK` tightened only); SEC-008; SEC-007; needs-validation items; PI-1; DEP-1; memory sensitive filter; no device testing. 

---

## 6. Files modified (exact)

```
app/src/main/kotlin/ai/closepaw/agent/TurnExecutionPhaseRunner.kt            BUG-001
app/src/main/kotlin/ai/closepaw/app/AppSettingsStore.kt                      SEC-003
app/src/main/kotlin/ai/closepaw/app/MainActivity.kt                          SEC-004/BUG-003
app/src/main/kotlin/ai/closepaw/auth/OpenAIOAuth.kt                          SEC-005
app/src/main/kotlin/ai/closepaw/onboarding/OnboardingViewModel.kt            SEC-006
app/src/main/kotlin/ai/closepaw/session/SessionToolingBootstrapper.kt        SEC-001 wiring
app/src/main/kotlin/ai/closepaw/termux/TermuxBridgeManager.kt                SEC-001
app/src/main/kotlin/ai/closepaw/tool/action/PostActionAnalysis.kt            BUG-002
app/src/main/kotlin/ai/closepaw/tool/impl/TermuxShellTool.kt                 SEC-001
app/src/main/kotlin/ai/closepaw/tool/PolicyEngine.kt                         SEC-002
tools/termux-bridge/closepaw_bridge.py                                       SEC-001
```

**Added:** `app/src/main/kotlin/ai/closepaw/termux/TermuxBridgeTokenStore.kt`.
**Reports added (repo root):** `HMX_GRAVITYAGENT_SOURCE_AUDIT.md`, `HMX_GRAVITYAGENT_SECURITY_AUDIT.md`, `HMX_GRAVITYAGENT_BUG_REPORT.md`, `HMX_GRAVITYAGENT_FIX_PLAN.md`, `HMX_GRAVITYAGENT_FINAL_AUDIT.md`, `HMX_GRAVITYAGENT_FIX_REPORT.md`, `HMX_GRAVITYAGENT_TEST_REPORT.md`.
**Not modified:** manifest, `network_security_config`, signing, ProGuard, Gradle, branding, package, app id, auth persistence model, UI, tests. **No feature removed. No dependency added.**

---

## 7. Tests executed & results (this sandbox)

- **Python `python3 -m py_compile tools/termux-bridge/closepaw_bridge.py`** → **PASS.**
- **Sandboxed Python functional test of SEC-001** (bridge on `127.0.0.1:18799`, temp workspace, `CLOSEPAW_BRIDGE_TOKEN`, no network): health 200; exec no-token 401; wrong-token 401; `text/plain`+token 415; `Origin`+token 403; `application/json`+token 200 (`exit_code=0, stdout="hi\n"`). **PASS.**
- **Kotlin/JVM unit tests `./gradlew :app:testDebugUnitTest`** → **NOT RUN; build cannot start in this sandbox.** Exact reasons in TEST_REPORT.
- **Kotlin compile `:app:compileDebugKotlin`** → **NOT verified**; build cannot start (environment). Edits source-verified.
- **`./gradlew lint`, `assembleDebug`, dependency checks, instrumentation** → **NOT RUN.**
- **No device/emulator; no OPPO A38.** No OPPO A38 compatibility claim.

---

## 8. Build result

**NOT a successful build.** Not claimed. `:app:compileDebugKotlin` failed at Gradle **configuration** stage, **not** on my source:
```
> Failed to find Build Tools revision 35.0.0
```
Environment limits (see TEST_REPORT for full list): no committed Android SDK; no `sdkmanager`; host **aarch64** vs Google's x86_64 build-tools; constructed stub SDK lacks a complete/licensed build-tools 35.0.0 (`d8`, full `aidl`, …); **compileSdk 36 platform** obtained locally; AGP would need network+license acceptance; **no connected device.** No claim of `./gradlew test`/`assembleDebug`/lint success. **Recommended:** in networked CI with Android SDK 35+36 + build-tools + `sdkmanager --licenses`, run `./gradlew clean assembleDebug lint test`.

---

## 9. Known limitations

- No Android SDK/emulator/device here; no compiled APK; no instrumented test; no OPPO A38. 
- Kotlin edits verified by source inspection; only Python hardening sandbox-executed. 
- Dependency advisory scan not run (offline); not legal advice. 
- `SMART` shell auto-allow retained (SEC-002 residual). 
- Prompt-injection cannot be fully proven closed. 
- No 100% line-by-line coverage; inventory in SOURCE_AUDIT. 
- Product currently named ClosePaw; HMX rename in `docs/HMX_MASTER_PLAN.md` not executed. 

---

## 10. Recommended next steps

1. CI build `clean assembleDebug lint test` + `assembleRelease` on proper Android SDK; re-run `connectedDebugAndroidTest`. 
2. Add regression tests for SEC-001/002/003, BUG-001/002, `TermuxShellTool` header, `ALWAYS_ASK`. 
3. Consider SEC-002 full shell approval (product decision). 
4. Run OWASP Dependency-Check + secret scan; license audit. 
5. Real OPPO A38 + real-app testing; prompt-injection testing; `pi_check`. 
6. (Optional, separate task) HMX GravityAgent rename per `docs/HMX_MASTER_PLAN.md` — **not** this maintenance task. 
7. Revisit `LLMClientFactory` `runBlocking`, memory sensitive filter.
