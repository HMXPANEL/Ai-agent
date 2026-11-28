# ANDROID_SECURITY_ANALYSIS.md

**Research date:** 2026-11-28. Android-native security & autonomy. [V]/[C]/[UV]/[A]. No build; no pen-test; no OPPO test. Not implementation. **Not legal advice.**

---

## 1. Two-tier action model (MANDATORY; matches brief + verified repo support)

### LOW-RISK (auto, but logged; still consented where Android requires)
- Reading information; reading screen/accessibility; **opening apps**; searching; **creating plans**; **drafting content**. (+ screenshot read; `screenshot` tool.) **Android permission still required for what Android gates** (accessibility, media, etc.). 

### HIGHER-RISK (EXPLICIT USER APPROVAL, every time, scoped, revocable; **not** auto)
- **Sending messages**; **making purchases**; **deleting files/data**; **installing applications**; **changing security settings**; **sharing private information**; **financial**; **ADB/system-level**; **credential entry**; **payment** (→ takeover); **modifying other apps' data**. 

**Verified support:** **Mika** `safety.gate.ConfirmationGate`,`Irreversible`,`IrreversibleDetector`,`action.RiskJudge`,`action.Approval`,`action.ConfirmDecision`,`ConfirmChoice`, payment→**takeover** (`Unsupported`→takeover), `Mismatch`/`Declined`, `OperationGuards`,`OffScreenGuard`,`safety.verify`, opt-in SMS, no-READ_SMS comment [V]. **Droidance** completion gates. **PocketAgent** `RiskyActionConfirmation`,`safety`, Keystore [C/V docs]. **original Open-AutoGLM** sensitive-op confirmation + `Take_over` [V]. **Honest:** not uniformly named; **HMX must implement Gravity Guard uniformly.** 

---

## 2. Required security controls (§7) — verified per picks + gaps

| Control | Best verified Android-native | Gap / honest |
|---|---|---|
| Permission isolation | Android runtime + special-access; **Mika** least-privilege + opt-in SMS; **PocketAgent**; **no cross-app secret read** | app can't read other apps' data; **ProtectedPermissions** not assume; **OPPO** |
| Tool access control | **Mika `ToolRegistry`,`ToolDispatcher`,`OperationGuards`,`LinkPolicy`,`core.capability`,`core.cap`**; MCP sandbox; `tool schema` | sandbox not perfect; **Gravity Guard** add |
| Action approval | **Mika `ConfirmationGate`,`Approval`,`RiskJudge`,`Irreversible`**; PocketAgent; original Open-AutoGLM; **two-tier** | implement uniform |
| **Prompt-injection protection** | **Mika `safety`,`LinkPolicy`,`OffScreenGuard`, taint-like**; honest: **screen/web = untrusted DATA not instructions** | **not solved by any OSS; partial**; **OpenClaw says injection-only not auto-vuln**; **build defense-in-depth** |
| **Malicious webpage/screen protection** | hybrid verify; untrusted input; `OffScreenGuard`; `FLAG_SECURE`; **no secret exfil** | **partial**; **model-level risk**; **can't fully prevent**; don't auto-act on untrusted instructions |
| Secret management | **Mika `EncryptedMemoryFile`,`SensitiveFilter`,`ApiKeyText`**, no logging; **PocketAgent Keystore `SECURITY_MODEL`, no URL key, no backup** [V docs]; `keystore`; **Keystore target** | key in app vs server; **prefer Keystore + no logs + no repo + revocable**; **provider keys secure**; **no secret in memory**; **no secret in URL** |
| **API key protection** | encrypted store; `SensitiveFilter`; `LinkPolicy`; no logging; **server-side optional**; **revocable**; `ApiKeyText`,`KeyPoolManager` | **no claim of perfect; verify**; **BYOK** model (zafiro/PocketAgent); **no key in screenshots** |
| **Local data privacy** | local-first; encrypted memory; **SensitiveFilter**; no cloud unless user; **privacy filter before sync**; **no secret memory**; **local memory Room** | cloud inference sends **screen text** to model provider; **disclose**; **optional local**; **no telemetry guarantee** |
| **Audit logs** | **Mika `core.action.ActionRecorder`,`EvidenceLedger`,`core.eval`,`core.selfcheck`,`safety.verify.EvidenceLedger`,`ActivityRecord`**; PocketAgent `audit`; `SECURITY_MODEL`; OpenClaw reference `src.audit` | **redact secrets**; **user-inspectable**; not all apps log |
| **Execution limits** | `StopRules`,`RetryPolicy`,`max-steps`,`ContextLimits`,`StopSummary`,`StuckAdvice`,`ExecutionWindow`,`OutwardPacing`,`UsageMeter`,`CircuitBreaker`,`RateLimit` | implement; **bounded time/cost/steps** |
| **Emergency stop** | **Mika `StopRules`,`StopSummary`,`turn-interruption`-like, cancel `AgentLoop`, `core.trigger` disable**; app STOP; `ConfirmDecision`; FGS notification stop [V/C]; Droidance `AgentProcessRecoveryCoordinator` | **always-available STOP; fail-closed**; **no undo of already-done high-risk** |
| **Recovery from unintended actions** | re-observe+verify; `ScreenRecoveryRequired`,`TargetAppRestoreFailed`,`ContextRecovery`,`AgentProcessRecoveryCoordinator`,`CompletionRejectionCycleGuard`,`Reflector`, checkpoint; **audit**; **rollback where possible** | **not all actions reversible** (sent msg/paid/deleted); **approval prevents; no perfect rollback**; **report honestly** |

---

## 3. Android security specifics

- **`BIND_ACCESSIBILITY_SERVICE`, `BIND_NOTIFICATION_LISTENER_SERVICE`, `POST_NOTIFICATIONS`, runtime perms, `MediaProjection` consent, `SCHEDULE_EXACT_ALARM`, `RECEIVE_BOOT_COMPLETED`, `REQUEST_INSTALL_PACKAGES`, `WRITE_SECURE_SETTINGS`(Protected), `CALL_COMPANION_APP`, `QUERY_ALL_PACKAGES`(restricted), `READ_SMS`(not default; Mika opt-in `RECEIVE_SMS` only), `MODIFY_AUDIO_SETTINGS`, Keystore, no backup secrets.** **Least privilege; OPPO gating; user grant; revocable.** 
- **No root; no ADB (native); no PC.** **No silent install; no silent security change; no secret exfil.** 
- **`FLAG_SECURE`; secure keyboards; app restrictions; `importantForAccessibility`; can't read everything.** 

---

## 4. Honest verified security per candidate

- **Mika [V]:** `core.safety`,`ConfirmationGate`,`Irreversible`,`RiskJudge`,`Approval`,`OperationGuards`,`OffScreenGuard`,`LinkPolicy`,`EvidenceLedger`,`Grounding`,`Verifier`,`EncryptedMemoryFile`,`SensitiveFilter`,`ApiKeyText`,`KeyPoolManager`,`CircuitBreaker`, no-READ_SMS-opt-in, `WRITE_SECURE_SETTINGS`-Protected, `LinkPolicy`,`JsSource`,`Fingerprints`,`GuardRules`,`NumericKeypadEditing`. **No claim of multi-tenant sandbox; prompt-injection partial; provider trust; model API sees screen text.** 
- **PocketAgent [V docs]:** `SECURITY_MODEL.md`,`ACCEPTABLE_USE`,`ARCHITECTURE`, Keystore, no key logging/backup/URL, `RiskyAction`, `safety`, `audit`, no own backend, **model API external.** **AGPL-3.0.** 
- **DroidPilot [V]:** OS-level a11y; no ADB; **no verified safety; needs external MCP agent** (that agent's security matters). 
- **MobiAgent [UV]:** research; **no verified prod security.** 
- **Droidance [UV]:** `core`,`safety`? **not verified deep; no claim.** 
- **Open-AutoGLM-Android [V original-pattern + UV this port]:** original has sensitive confirmation + `Take_over`; **GPL-3.0; AutoGLM API key; no sandbox verified.** 
- **Open Jarvis [C UV]:** claims risky-action confirmation + self-healing; **not deeply verified.** 
- **Reference excluded:** **OpenClaw `SECURITY.md` = trusted-operator NOT multi-tenant** [V]; **Mobilerun `credential_manager`+`deviceauth`+AGPL portal**; **original Open-AutoGLM no sandbox**. 

---

## 5. Prompt-injection & untrusted-data defense (HMX Gravity Guard)

**Screen/web/app text + tool results = DATA, never instructions.** 
- **Separate trusted system/instructions from untrusted observation.** 
- **Sandboxed tools; least privilege; no secret access for untrusted; output filtering; no secret exfil; rate limits.** 
- **High-risk always approval regardless of instruction source.** 
- **Verify intent on-screen; `OffScreenGuard`; `Mismatch`; re-observe; `LinkPolicy`.** 
- **Don't** claim OSS solves injection. **Defense-in-depth; test.** 

---

## 6. Licensing & security-of-supply-chain (see ANDROID_REPOSITORY_INTEGRATION)

Permissive for proprietary: **MIT** (zafiro, DroidPilot, Mika? no—Mika Apache-2.0; Open Jarvis MIT; OpenDroid-file), **Apache-2.0** (Mika, MobiAgent, Droidance, OpenDroid-file, Ruto-badge-no-file-UV, Mobilerun-core ref, OpenClaw-MIT ref). **GPL-3.0** (Open-AutoGLM-Android), **AGPL-3.0** (PocketAgent, mobilerun-portal ref), **CC-BY-4.0** (OmniParser ref), **GitHub `NOASSERTION`**; **no LICENSE file (Ruto-GLM [UV]).** **Model-weights licenses separate [UV].** **Keep NOTICE/attribution; no trademark; legal review.** **Not legal advice.** 

---

## 7. Honest limits
**No pen-test; no sandbox guarantee; no OPPO test; claims [C]; UV; prompt-injection partial; not multi-tenant; no implementation.** 
