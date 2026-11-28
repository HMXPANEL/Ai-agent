# ANDROID_REPOSITORY_COMPARISON.md

**Research date:** 2026-11-28. **Android-only.** **10 serious native-Android candidates** + **excluded reference-only** section. **Desktop-only projects are NOT ranked.** License + minSdk + services verified from `LICENSE`, `AndroidManifest.xml`, `build.gradle*`. **Not built; not OPPO-A38-tested; tests inspected not run.** [V]/[C]/[UV]/[A]. **Unknown = UV, not scored.**

---

## Scoring (exactly as briefed)

**Weights (100):** Native Android application **15** · Autonomous task execution **15** · Android device control **15** · Visual intelligence **10** · Memory architecture **10** · Multi-agent intelligence **10** · Error recovery & verification **10** · Security & permissions **5** · **OPPO A38** compatibility **5** · Maintenance & licensing **5**. **0–10 each.** Weighted = Σ(w·s)/Σ(w known). **UV not invented.** Keys below: N,A,D,V,M,C,R,S,H,K.

---

## Android-native ranking + weighted score

| # | Project | Repo | Lic | Lang | N | A | D | V | M | C | R | S | H | K | **Score** |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| **1** | **Mika** | `wangzan101/Mika` | Apache-2.0 [V] | Kotlin/Compose | 10 | 9 | 9 | 8 | 8 | 6 | 9 | 8 | 8 | 9 | **8.55** |
| **2** | **MobiAgent (app)** | `IPADS-SAI/MobiAgent` | Apache-2.0 [V] | Kotlin/Java + Py | 8 | 8 | 8 | 8 | 8 | 9 | 7 | 5 | 7 | 8 | **7.80** |
| **3** | **zafiro** | `niki914/zafiro` | MIT [V] | Kotlin | 9 | 8 | 8 | 7 | 8 | 6 | 7 | 7 | 7 | 9 | **7.70** |
| **4** | **Droidance** | `ybblab/Droidance` | Apache-2.0 [V] | Kotlin | 9 | 8 | 8 | 9 | 6 | 5 | 8 | 6 | 7 | 8 | **7.60** |
| **5** | **Open Jarvis** | `tokenarc/open-jarvis` | MIT [V] | Kotlin 1.9 | 9 | 7 | 7 | 7 | 7 | 5 | 7 | 7 | 6 | 7 | **7.05** |
| **6** | **PocketAgent** | `ManojDevarajulu/PocketAgent` | AGPL-3.0 [V] | Kotlin | 9 | 8 | 8 | 7 | 6 | 4 | 7 | 7 | 6 | 5 | **7.05** |
| **7** | **OpenDroid** | `JMAN730/opendroid` | Apache-2.0 file [V]; GH `NOASSERTION` | Kotlin | 9 | 8 | 8 | 6 | 5 | 5 | 6 | 5 | 7 | 7 | **6.90** |
| **8** | **Open-AutoGLM-Android** | `xinzezhu/Open-AutoGLM-Android` | GPL-3.0 [V] | Kotlin | 9 | 7 | 8 | 8 | 4 | 3 | 5 | 5 | 6 | 6 | **6.45** |
| **9** | **Ruto-GLM** | `iamr0s/Ruto-GLM` | Apache-2.0 badge; **no LICENSE file [UV]** | Kotlin | 9 | 7 | 8 | 8 | 4 | 4 | 5 | 5 | 6 | 4 | **6.45** |
| **10** | **DroidPilot** | `youichi-uda/droidpilot` | MIT [V] | Kotlin | 9 | 3 | 9 | 6 | 2 | 2 | 5 | 6 | 7 | 9 | **5.75** |

**Notes:** DroidPilot is a **device-control engine + MCP server**, **not** a standalone agent (A=3,C=2); needs an external MCP agent. Open-AutoGLM-Android/Ruto-GLM need a **cloud AutoGLM VLM endpoint** (no PC/ADB but **model API required**). **GPL-3.0/AGPL-3.0** (Open-AutoGLM-Android, PocketAgent) + **no-LICENSE** (Ruto-GLM) lower K for proprietary HMX. **Mika C=6** honestly (no verified explicit multi-agent supervisor); MobiAgent C=9 (research multi-agent [C]).

---

## Per-candidate detail

### 1. wangzan101/Mika — **8.55** · Apache-2.0 [V] · Kotlin/Compose
- **URL:** https://github.com/wangzan101/Mika · **APK:** `/releases/latest` · **Docs:** `docs/`,`README`. **~10k★ [C]; pushed 2026-11-28 [V].**
- **Native Android:** `app/`, `core/`, `plugins/`, `companions/`, Gradle, `gradlew`, **kotlin.compose**, **minSdk29/targetSdk35/compileSdk36** [V]; **no PC; no ADB**; **`MikaAccessibilityService`** [V]; **`NoticeListenerService`** [V]; **ForegroundService** [V]; **cloud AI direct** (`Anthropic`/`Gemini`/`OpenAiCompat`/`Responses` + `CircuitBreaker`+`KeyPool`+`KeyRotation`+`ModelRouter`+`Failover`) [V]. 
- **Autonomous:** `AgentLoop`,`AgentLoopBatch`,`TaskStages`,`StopRules`,`OutcomeJudge`,`AnswerReview`,`BeforeAccept`,`StuckAdvice`,`ContextCompressor`,`HistoryPruner`,`RetryPolicy`,`IntentGate`,`TaskState`,`RiskJudge` [V]. 
- **Device control:** `MikaAccessibilityService`,`ScreenAccessibility`,`core.screen.*`,`core.action.*`, hidden background screen [C/V], app launching, intents, tap/swipe/scroll/type/back/home **[C/V partial]**. 
- **Visual:** `core.screen.vision`,`visual`,`map`,`uistate`,`observation`,`ScreenElementTable` [V]. 
- **Memory:** `learn.memory.*`, `EncryptedMemoryFile`, `SensitiveFilter`, undo, `TaskMemory`,`ProfileStore`,`MemoryExtractor`,`MemoryIndex`, `learn.skills`,`learn.replay`,`learn.teach`,`learn.knowledge` [V]; **encrypted file, not Room**. 
- **Multi-agent (C=6):** `core.frontdesk`,`PersonalAgent`,`MCP`,`plugins`; `EvidenceExtractor`-like `OutcomeJudge`; **no explicit subagent supervisor verified [UV]**. 
- **Recovery/verify:** `RetryPolicy`,`StuckAdvice`,`ScreenRecoveryRequired`,`TargetAppRestoreFailed`,`safety.verify.*`,`EvidenceLedger`,`Grounding`,`safety.guard.*`, `ContextRecovery`, `StopSummary` [V]. 
- **Security:** `ConfirmationGate`,`Irreversible(Detector)`,`RiskJudge`,`Approval`,`ConfirmDecision`,`OperationGuards`,`OffScreenGuard`,`LinkPolicy`,`safety`,`EncryptedMemoryFile`,`SensitiveFilter`, **Keystore [docs UV]**, `RECEIVE_SMS` opt-in comment [V]; **`WRITE_SECURE_SETTINGS`/`CALL_COMPANION_APP` requested (ProtectedPermissions; need device/user grant)** [V]. 
- **Proactive:** `core.proactive`,`trigger`,`NoticeListenerService`,`ScheduleAdmin`,`CatchUp`,`LearnBuffer`, `SCHEDULE_EXACT_ALARM`,`RECEIVE_BOOT_COMPLETED` [V]; **Android restrictions [UV].** 
- **MCP:** `core.mcp` `McpServer`,`McpDeviceTools`,`McpTaskTools`,`McpUsb`,`McpRpc`,`McpCallTools` **on device** [V]; `companions/relay` optional. 
- **Voice:** `RECORD_AUDIO`, STT/TTS `core.model`,`core.calls`, app voice [V/C]. 
- **Hardware/H=8:** minSdk29; cloud; no local LLM; lightweight; **OPPO not tested [UV].** 
- **Maintenance/K=9:** Apache-2.0; huge; pushed today; `NOTICE`/`licenses`; CI/releases [C/V]; **no star reliance.** 

### 2. IPADS-SAI/MobiAgent (app) — **7.80** · Apache-2.0 [V] · Kotlin/Java + Python
- **URL:** https://github.com/IPADS-SAI/MobiAgent · `app/`,`phone_runner/`,`runner/`. **~1.9k★; pushed 2026-07-17.**
- **Native Android (N=8):** `app/` Gradle, `com.mobi.agent`, **minSdk26** [V], `MyAccessibilityService` BIND_ACCESSIBILITY [V]; **honest:** app + host runner; not pure standalone like Mika. 
- **Autonomous + Multi-agent (A8,C9 [C]):** **Planner/Decider/Grounder/Reflector**; `agent_rr`,`MobiFlow`,`multi_task`,`workflow`,`profile-mem`,`MobiMem` [V dir + C paper]; **MobiMind 2B W8A8/4B/Reasoning-4B on-device [C]; cloud-larger optional.** 
- **Visual (V8):** `Grounder`,`Reflector`, accessibility+screenshot [C/V], **MobiMind GUI VLM [C].** 
- **Memory (M8):** `MobiMem`,`profile-mem`,`AgentRR`,`MobiFlow`, app/profile; **not generic pluggable.** 
- **Recovery (R7):** `Reflector`, `multi_task`, custom workflows. 
- **Security (S5):** research; **no verified prod sandbox [UV].** 
- **Hardware (H7):** minSdk26; on-device 2B [C]; **OPPO A38 not proven [UV].** 
- **K8:** Apache-2.0; ~few tests; no CI [V]; papers arXiv 2509.00531/2512.15784 [V title]. 
- **Honest:** research; not sole production core. 

### 3. niki914/zafiro — **7.70** · MIT [V] · Kotlin
- **URL:** https://github.com/niki914/zafiro. **~401★; ~110k Kotlin LOC [C].** `app`,`accessibility`,`agent-runtime`,`remote-view`,`store`,`libs`,`skills`. 
- **N=9 APK; A8; D8; C6; M8; R7; S7; K9.** **BYOK cloud AI direct**; **Phone-Use cross-app**; **Skills + MCP + memory**; **native shell + Python 3 on-device**; **web search + file download**; **SSH to remote dev machine *optional*, not required**; `remote-view`. **No PC.** **Claims [C] need source verification; core checked partially.** **OPPO not tested.** 

### 4. ybblab/Droidance — **7.60** · Apache-2.0 [V] · Kotlin
- **URL:** https://github.com/ybblab/Droidance · README.en. **~209★; Android 11+; CI.** `app`,`core/{agent,device,knowledge,model,persistence}`,`skills`,`third_party`. 
- **"Pure visual · background · no root · no PC" [C].** `core.agent`: `CompletionGroundingGate`,`CompletionReviewGate`,`CompletionRejectionCycleGuard`,`AgentProcessRecoveryCoordinator`,`EvidenceExtractorAgent`,`AgentTurnLedger`,`CompletionCoverage`,`AgentLoopState`,`ActionControlProtocol`,`CompletionSubmissionProtocol`,`CompletionLinks`,`CompletionReviewImages` [V]. `core.device`. `core.knowledge`. `core.persistence`. **Visual-first.** **Multi-agent (C5):** `EvidenceExtractorAgent`, not full supervisor. **Security (S6):** [UV]. **Memory (M6):** `core.persistence`+`knowledge`. 

### 5. tokenarc/open-jarvis — **7.05** · MIT [V] · Kotlin 1.9
- **URL:** https://github.com/tokenarc/open-jarvis. **Android 8.0+; ~175★.** Compose. `app`. 
- **Self-reported "Feature Status: all ✅ Live" [C, mostly UV]:** Accessibility+app launcher; **Groq/Gemini/Anthropic/OpenRouter/Custom LLM**; **OCR+screen vision**; **STT/TTS**; **"Graphify Memory Graph"**; **pattern learning**; **Termux CLI Bridge (optional; not PC)**; app intelligence + chaining; **local model offline**; **Skills**; **MCP server**; **screen watch**; **scheduler**; conversation mode; notification intelligence; **risky action confirmation**; **self-healing executor**; multi-phase prompt; app builder. **No PC mandated.** **Honest:** **small; claims not deeply verified; no verified multi-agent; no verified prod security; memory-graph claim UV.** 

### 6. ManojDevarajulu/PocketAgent — **7.05** · AGPL-3.0 [V] · Kotlin
- **URL:** https://github.com/ManojDevarajulu/PocketAgent. **~5★; Android 11+; `app`,`docs`,`fastlane`,`SECURITY.md`,`ACCEPTABLE_USE`.** 
- **"on-device AI agent… zero PC, zero ADB, zero backend" [C].** **But** `LlmClient→AnthropicClient/OpenAiCompatClient→model API`, **OpenRouter/OpenAI/Gemini-compatible base URL**, **Keystore-encrypted key**, `zero backend`=no own server [V docs]; **model API external**. `AgentLoop`,`safety`,`audit`. **"on-device"≠offline model.** **AGPL-3.0** (proprietary caution). **Small; few verified features.** 

### 7. JMAN730/opendroid — **6.90** · Apache-2.0 file [V]; GH `NOASSERTION` · Kotlin
- **URL:** https://github.com/JMAN730/opendroid. **~1.3k★; releases; ROADMAP; multi-LLM.** `app`,`docs`,`website`. **"Open-Source Autonomous AI Agent for Android."** **Native APK.** **Honest:** **license file=Apache-2.0 but GitHub `NOASSERTION`**; **depth not fully traced; no verified multi-agent; no verified prod security; CI [UV].** `opendroid2` separate. 

### 8. xinzezhu/Open-AutoGLM-Android — **6.45** · GPL-3.0 [V] · Kotlin
- **URL:** https://github.com/xinzezhu/Open-AutoGLM-Android. **~396★; Android 11+; APK `app`.** **"No ADB; no PC; Accessibility; AutoGLM VLM; natural-language; multi-step + context; network + AutoGLM API required." [V README_EN].** **GPL-3.0.** **No persistent memory verified; no multi-agent; no verified security beyond original.** Reference + Android port. **Not no-cloud.** 

### 9. iamr0s/Ruto-GLM — **6.45** · Apache-2.0 badge; **no LICENSE file [UV]** · Kotlin
- **URL:** https://github.com/iamr0s/Ruto-GLM. **~737★; releases.** `app`,`ext`,`hidden-api`. **"AI-powered Android Automation + Multitasking Framework"; AutoGLM Real-World program [C].** **Native Android.** **No `LICENSE` file [UV]; no verified memory/multi-agent/security; stray `hs_err_*.log`.** 

### 10. youichi-uda/droidpilot — **5.75** · MIT [V] · Kotlin
- **URL:** https://github.com/youichi-uda/droidpilot. **Android 11+; `android`,`mcp-server`.** **"Stable Android device automation for AI agents via Accessibility + MCP; no ADB/USB; WiFi WebSocket; 18 tools; native UI tree; reliable gestures; low token cost." [V].** **Not a standalone agent (A3,C2); needs MCP-compatible agent; that agent could be on any device—strict PC question depends on where MCP client runs.** **No memory; no verified safety beyond OS; K9.** **Winner B device-control.** 

---

## Strict-exclusion check (NOT ranked as Android primary; reference-only)

| Project | Category | Why excluded as primary |
|---|---|---|
| **openclaw/openclaw** apps/android | **3 (separate backend)** | MIT native Kotlin/Compose Android **but mandatory `openclaw` Gateway (TS server); not standalone; not multi-tenant secure** [V]; **no separate PC-hosted Gateway allowed** under strict rule. Reference. |
| **droidrun/mobilerun** + **mobilerun-portal** | **3/4/5** | Python host + ADB + **AGPL portal**; portal not standalone agent. Reference. |
| **X-PLUG/MobileAgent** | **4/5** | Python + ADB + **served GUI-Owl VLM**; not native app. Reference. |
| **MadeAgents/mobile-use** | **4/5** | Python + ADB + served VLM. Reference. |
| **zai-org/Open-AutoGLM** (original) | **4/5** | Python + ADB + **AutoGLM-9B served**; research-only. Reference. (Distinct from native `xinzezhu/Open-AutoGLM-Android`.) |
| **open-jarvis/OpenJarvis** | **4** | Python+Rust+desktop; not Android-native. Reference. (Distinct from `tokenarc/open-jarvis`.) |
| **mobile-next/mobile-mcp** | **3** | MCP server; needs MCP agent. Reference. (DroidPilot similar.) |
| **OpenHands / SWE-agent** | **desktop/software-eng** | Not Android-native personal agent. Reference. |
| **microsoft/OmniParser** | **component** | Screen-parsing; not agent; CC-BY-4.0. Reference. |
| **microsoft/OmniParser / GUI-Owl-1.5 / AutoGLM-9B / MobiMind / ColorGUI / UI-TARS** | **model/component** | Vision model; not Android app. Reference. **Weights license UV.** |
| **research-only** | **6** | MobiAgent research claims etc. Not production-ready. Reference. |

**Only rows 1–10 are ranked.** 

---

## Android-native source facts (condensed; full in ANDROID_SOURCE_CODE_AUDIT)

- **Manifest/services:** Mika `MikaAccessibilityService`+`NoticeListenerService`+FGS; MobiAgent `MyAccessibilityService`; Droidance a11y; PocketAgent a11y+`BIND_ACCESSIBILITY_SERVICE`; DroidPilot a11y+MCP WS; `mobilerun-portal` a11y; OpenClaw-Android node + `BIND_ACCESSIBILITY_SERVICE`. **[V]**
- **minSdk:** Mika **29**, MobiAgent **26**, portal **26**, PocketAgent **30(11+)**, Open-AutoGLM-Android **30**, Droidance **30**, DroidPilot **30**, OpenClaw-Android **31**, Ruto-GLM/OJ **26/8+ [UV/V]**. **Must check OPPO A38 actual API.** 
- **Language:** all Kotlin/Java Android; no mandatory Python-on-device for native picks. 

## Honest limits
Not built/tested; no OPPO A38; **claims [C]**; **UV**; **no benchmark re-run**; **license model-weights UV**; **GitHub NOASSERTION**; **no implementation.**
