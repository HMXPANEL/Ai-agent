# ANDROID_AGENT_ARCHITECTURE.md

**Research date:** 2026-11-28. Android-native autonomous agent architecture for HMX GravityAgent Android Edition. [V]/[C]/[UV]/[A]. **Not implementation.** Builds on verified findings + strict no-PC rule. 

---

## 1. Core principle

**An actual Android app contains the device-interaction runtime.** The phone alone can **start agent, receive instructions, understand screen, interact, execute permitted actions, keep local memory, show status, stop task.** **Cloud inference optional**; phone talks **directly** to cloud; **no PC/laptop; no mandatory PC Gateway; no mandatory ADB; no mandatory local LLM; no mandatory backend.** Kotlin + Jetpack Compose native; ARM64; low-RAM. 

---

## 2. Autonomous intelligence (§C) — what's verified vs to-build

**Verified Android-native (Mika + others):** goal-based execution; multi-step; **task decomposition**; **dynamic replanning**; **error detection**; **self-correction**; **execution verification**; **failure recovery**; **reusable workflows/triggers**; **human takeover**; **`Stop`**. 
**Mika [V]:** `AgentLoop`,`TaskStages`,`StopRules`,`OutcomeJudge`,`AnswerReview`,`BeforeAccept`,`StuckAdvice`,`RetryPolicy`,`ContextRecovery`,`safety.verify.Verifier`,`EvidenceLedger`,`Grounding`,`StopSummary`, `core.trigger`,`proactive`. 
**Droidance [V]:** `CompletionGroundingGate`,`CompletionReviewGate`,`CompletionRejectionCycleGuard`,`AgentProcessRecoveryCoordinator`,`EvidenceExtractorAgent`,`AgentTurnLedger`,`CompletionCoverage`. 
**MobiAgent [C/V]:** `Planner/Decider/Grounder/Reflector`, `AgentRR`, `MobiMem`. 

### Planner–Executor–Verifier (implemented, not research-only)
A real triple **can** be built/verified on Android:
- **Planner:** `core.agent` task decomposition + `core.trigger.PlanEditor` + `TaskStages` + (MobiAgent `Planner` [C]); cloud model. 
- **Executor:** `core.action.ActionExecutor` + `MikaAccessibilityService` + `core.screen` + `core.tool`; (MobiAgent `Decider`+`Grounder` [C]). 
- **Verifier:** `safety.verify.Verifier` + `EvidenceLedger` + `Grounding` + `OutcomeJudge` + `BeforeAccept` + `AnswerReview` + (`CompletionGroundingGate`,`CompletionReviewGate`,`EvidenceExtractorAgent`,`Reflector`). 
**Honest:** Mika verifies strongly but isn't a hard-coded named P/E/V triple; MobiAgent names it [C]; **HMX should implement explicit P/E/V**. 

---

## 3. Multi-agent intelligence (§D) — what's genuinely implemented

**Verified Android-native:** MobiAgent **multi-agent** [C/V]; Droidance **`EvidenceExtractorAgent`** + completion gates; Mika **`frontdesk`+`PersonalAgent`+MCP+`OutcomeJudge`** but **no explicit subagent supervisor found [UV]**; zafiro `agent-runtime`; Open Jarvis claims app-chaining [C]. 

**Investigated roles (implemented where noted; else to-build):** **Supervisor** (MobiAgent `Planner`[C]; HMX build); **Planner** (Mika `core.trigger`,`TaskStages`; MobiAgent `Planner`[C]); **Research** (Mika web search `core.search`,`info-research` skill; HMX); **Android operator** (`MikaAccessibilityService`,`core.action`,`core.screen`,`core.cap`,`core.capability`; MobiAgent `Decider`+`Grounder`[C]; DroidPilot tools); **Vision** (`core.screen.vision`,`visual`,`ScreenElementTable`,`Grounder`; pure-visual Droidance); **Memory** (`core.learn.memory`,`profile-mem`,`MemoryAgent`-style HMX build); **Verification** (`Verifier`,`EvidenceLedger`,`CompletionGroundingGate`,`OutcomeJudge`,`Reflector`,`BeforeAccept`); **Dynamic agent delegation** **[UV]**; **Specialized agent collaboration** **[partial UV].** 

**Honest:** no Android-native OSS verified with **full dynamic agent creation + isolated supervisor/worker + A2A + durable per-worker checkpointing**; **build in Gravity Multi-Agent**; reference MobiAgent/OpenClaw-patterns. 

---

## 4. Agent execution loop (Android-native; recommended Gravity loop)

```
[User voice/text/share/scheduled/notification event]  (no PC)
   → GravityCore.createTask(Goal)   [Kotlin app; foreground UI; emergency-stop]
   → GravityGuard.sanitize + policy + consent
   → GravityMemory.recall(scope)    [on-device encrypted + optional sync]
   → GravityPlanner.decompose → Plan (preconditions + success criteria + verification + checkpoints)
   → LOOP {
        GravityBrain.decide  → cloud model DIRECT (Anthropic/Gemini/OpenAI-compatible; router+fallback; no PC)
           [untrusted screen/web = DATA, not instructions]
        → observe: GravityVision.capture (accessibility + screenshot + parse + OCR) → ScreenState
        → GravityGuard.check(action, riskTier)
             LOW → proceed + audit
             HIGH → Approval UI → user approve/deny (scoped, revocable)
        → GravityActions.execute (Accessibility/intents/app-launch; no ADB; no PC) → ActionResult
        → GravityVision.verify(expected)   [re-observe]
        → GravityMemory.remember(episodic/semantic/procedural)
        → Checkpoint (durable; resume after process death)
        → replan if needed → GravityMultiAgent.delegate if helpful
     }
   → Verifier.confirm(success)   [no false "done"]
   → GravityLearning.update (preferences/procedural; never weaken Guard)
   → GravityObservability + audit → user report   [STOP always available]
```

**Mapping to verified Mika loop [V] + Droidance [V].** 

---

## 5. Android-native module mapping (14 Gravity modules → Android reality)

Keep **clean boundaries**; can reuse Mika `core`. 

1. **Gravity Core** — `core`,`frontdesk`,`PersonalAgent`, lifecycle, `Gravity Protocol`, emergency stop; **app not PC.** 
2. **Gravity Brain** — `core.model`,`ModelRouter`,`ModelPool`,`Failover`, cloud **direct**; no secrets to model; untrusted-input aware. 
3. **Gravity Planner** — `core.trigger`,`TaskStages`,`PlanEditor`,`TaskState`; P/E/V; adaptive; checkpoints. 
4. **Gravity Memory** — `core.learn.memory`,`EncryptedMemoryFile`,`ProfileStore`,`TaskMemory`,`SensitiveFilter`,`MemoryExtractor`,`MemoryIndex`,`learn.skills`,`learn.replay`,`learn.teach`,`learn.knowledge`; **on-device + optional sync**; **Room/SQLite target** (Mika uses encrypted file [V]; HMX can add Room). 
5. **Gravity Vision** — `core.screen.*`,`MikaAccessibilityService`,`ScreenAccessibility`,`ScreenElementTable`,`Grounder`, pure-visual fallback, **cloud VLM**, verification. 
6. **Gravity Actions** — `core.action`,`core.cap`,`core.capability`,`core.device`,`core.tool`,`MikaAccessibilityService`, app launch/intents/deep-links; **no ADB/PC; approved.** 
7. **Gravity Multi-Agent** — build supervisor/worker + dynamic + delegation + isolation; ref MobiAgent/Droidance/Mika-MCP; **not verified in Mika [UV].** 
8. **Gravity Skills** — `core.tool.ToolRegistry`,`PluginTool`,`plugins`,`core.mcp`,`skills`, `learn.skills`, `core.capability`, **MCP + Skills**; sandbox; (zafiro native shell/Python optional **not security-free**). 
9. **Gravity Learning** — `core.learn`,`learn.skills`,`learn.replay`,`learn.teach`,`LearnGate`,`LearnBuffer`,`MemoryExtractor`,`TaskMemoryRecorder`; `proactive`; preferences; procedural; replay; **never weaken Guard.** 
10. **Gravity Scheduler** — `core.proactive`,`core.trigger`,`NoticeListenerService`,`ScheduleAdmin`, `SCHEDULE_EXACT_ALARM`,`RECEIVE_BOOT_COMPLETED`, **Android WorkManager + ForegroundService + FCM + user-approved + OPPO**; (Mika FGS+alarm [V]; not uniform WorkManager). 
11. **Gravity Guard** — `core.safety`,`ConfirmationGate`,`Irreversible`,`RiskJudge`,`Approval`,`safety.guard`,`safety.verify`, `SensitiveFilter`, `EncryptedMemoryFile`, `WRITE_SECURE_SETTINGS`-not-assume, **Keystore**, **two-tier**, **prompt-injection**, audit, limits, **emergency stop**, rollback. 
12. **Gravity Cloud Gateway** *(cloud, optional; **not** a PC)* — model routing + secrets + fallback; phone→cloud **direct**; **not** mandatory separate PC Gateway; can be app-internal router (Mika `ModelRouter`) **or** optional remote (not required). **No secret leakage.** 
13. **Gravity Android Runtime** — native; `MikaAccessibilityService`,`NoticeListenerService`,`ScreenAccessibility`,`core.screen`,`core.action`,`core.device`, **FGS + WorkManager + Keystore + permissions + ARM64 + low-RAM**; OPPO tuning. 
14. **Gravity Observability** — `core.action.ActionRecorder`,`EvidenceLedger`,`core.eval`,`core.selfcheck`,`app...`, audit, secret redaction, replay; **MCP**; not breaking agent. 

---

## 6. Cloud AI replaces local LLM (explicit)

**No mandatory local LLM; no local GPU; no on-device 9B/32B.** Cloud **Anthropic/Gemini/OpenAI-compatible/Qwen/DeepSeek/...** direct; **router + fallback + retry + rate-limit + cost**; **screenshot downscale**; **optional local (Ollama-style) NOT required and NOT on OPPO A38; optional MobiAgent 2B W8A8 [C/UV] not mandatory.** **App remains installable + usable; only network + provider key + user permissions needed.** **Offline degrade.** 

---

## 7. Persistent autonomous execution + recovery (Android-correct)

- **Checkpoint + resume**; **idempotent**; **no duplicate high-risk**; **re-observe + verify**; **bounded**; **emergency stop**; **no silent partial**; **no false done**. (Mika `TaskState`,`StopSummary`,`ContextRecovery`,`safety.verify`,`ActionRecorder`; Droidance `AgentProcessRecoveryCoordinator`,`AgentTurnLedger`,`CompletionRejectionCycleGuard`; MobiAgent `Reflector`.) 
- **Android process death + background kill → reschedule + resume**; **notification**; **human takeover**. **[UV Android-policy; OPPO.]** 

---

## 8. Honest gaps for HMX to build (Android-native OSS doesn't fully provide)

Explicit **Gravity Guard** policy + **high-risk approval**; **prompt-injection**; **production multi-agent supervisor + dynamic creation + isolated workers + durable per-worker checkpoints**; **Room/SQLite + encrypted memory + temporal knowledge graph**; **cloud GUI-VLM routing**; **Android-correct scheduler** (WorkManager/FGS/FCM); **OPPO A38** tuning; **proprietary product**; **no-PC proof on device**; **benchmark**. (D8-style; adapted Android-only.) 

**Reference-only (not primary):** OpenClaw (mandatory Gateway), Mobilerun/original Open-AutoGLM/Mobile-Agent/mobile-use (Python+ADB), DroidPilot (needs MCP agent), OmniParser/GUI-Owl/AutoGLM/MobiMind (models/components). 
