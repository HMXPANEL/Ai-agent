# ANDROID_EXECUTIVE_REPORT.md

**HMX GravityAgent — Android Edition** · **Research date:** 2026-11-28 · **Mode:** research only; **no implementation; no repo modified; no commits/branches.**

---

## 1. Mission restated (and honored)

The target is **not** an AI agent on a PC remotely controlling a phone. The target is **HMX GravityAgent Android Edition**: an **actual Android-native APK app installed directly on the smartphone** that can **understand goals, plan, see the screen, interact with Android apps, remember, recover, coordinate specialized agents, verify results**, with **cloud inference allowed** but **no PC/laptop required**, **no separate PC-hosted Gateway mandatory**, **no mandatory ADB**, **no mandatory local LLM**. Optional cloud backend is OK **if the app remains independently installable + usable**.

**Strict exclusions applied:** primary foundation **must** be a native Android app (Kotlin/Java, Android lifecycle, permissions, ARM64, APK install w/o PC). **Excluded as primary:** desktop-only, browser-only, Python-CLI-requiring-PC, **ADB-only desktop automation**, **remote-control requiring a permanently connected computer**, **desktop Gateway + Android companion**, research-only w/o realistic Android path. **Desktop projects are reference-only.** (My earlier general report recommended OpenClaw; under *this* stricter Android-only rule, **OpenClaw is NOT a primary Android foundation** — see exclusion note.)

---

## 2. Research scope & methodology

**Verification tiers:** **[V]** read in cloned source / official `LICENSE` / `AndroidManifest.xml` / `build.gradle*` / CI / GitHub API · **[C]** repo or paper claim (not re-run) · **[UV]** unverified · **[A]** assumption.

**Method:** **GitHub Search API** (Kotlin/Android queries) + **shallow clones** (`git clone --depth 1`, **unmodified**, in `/tmp/opencode/work`, outside workspace) + **source reading**. **Not built; no emulator; no physical OPPO A38; tests inspected not run.** `websearch` tool = **HTTP 402** here; discovery via GitHub API + clones; no Reddit/Papers-with-Code. No fabrication. 

**Search terms (Android-first):** `android native AI agent accessibility kotlin`, `Android autonomous agent APK kotlin`, `Android accessibility AI agent kotlin apk`, `wangzan101/Mika`, `JMAN730/opendroid`, `ybblab/Droidance`, `niki914/zafiro`, `tokenarc/open-jarvis`, `Open-AutoGLM-Android`, `Ruto-GLM`, `DroidPilot`, `PocketAgent`, `IPADS-SAI/MobiAgent app`, `droidrun/mobilerun-portal`, `openclaw apps/android`, `xinzezhu`, `iamr0s`, `MobiClaw`, `ClawMate`, `PocketAgent`, `ApexAI`, `hermes-droid`, `zafiro`, `opendroid2`, `ManojDevarajulu`, `niki914`. **Named starting points** (MobiAgent, MobileAgent, mobile-use, Open-AutoGLM, mobilerun, OpenJarvis, mobile-mcp, OpenClaw Android) **investigated but NOT auto-selected.** 

---

## 3. Major discoveries (Android-specific)

1. **A real Android-native autonomous agent class now exists, and it's Kotlin.** The strongest is **Mika** (`wangzan101/Mika`, **Apache-2.0**, Kotlin/Compose, ~10k★ [C], pushed 2026-11-28 [V]): **actual APK** (`app/`, releases, Gradle, `gradlew`, `kotlin.compose`, **minSdk 29 / targetSdk 35 / compileSdk 36** [V]); **`MikaAccessibilityService`** (BIND_ACCESSIBILITY_SERVICE [V]); **`NoticeListenerService`** (NotificationListenerService [V]); **ForegroundService** incl. special_use/data_sync/microphone [V]; **no PC**; **cloud AI directly from phone** (`AnthropicModel`,`GeminiModel`,`OpenAiCompatModel`,`ResponsesModel` [V]); **`AgentLoop.kt`** + `ModelRouter`+`ModelPool`+`Failover`+`RetryPolicy`+`CircuitBreaker`+`KeyPoolManager`+`KeyRotation` [V]; **memory** (`MemoryStore`,`MemoryExtractor`,`MemoryIndex`,`TaskMemory`,`ProfileStore`,`SensitiveFilter`, encrypted `EncryptedMemoryFile`, undo) [V]; **safety** (`ConfirmationGate`,`Irreversible`,`IrreversibleDetector`,`RiskJudge`,`Approval`,`Verifier`,`EvidenceLedger`,`Grounding`,`OperationGuards`) [V]; **proactive** + **trigger scheduling** [V]; **MCP server on device** (`McpServer`,`McpDeviceTools`,`McpTaskTools`,`McpUsb`) [V]; **Skills + plugins** [V]; **voice** [V]; **hidden background screen** [C/V]; **`companions/` optional (not mandatory)** [V]. **Honest gaps:** **no explicit multi-agent supervisor verified**; memory **encrypted-file not Room**; **not OPPO-A38-tested**; many features to confirm; **[UV]**. 

2. **Several other serious Android-native agents** (all Kotlin/Java APK, **no PC** in their core): **OpenDroid** (`JMAN730/opendroid`, Apache-2.0-file [V file; GitHub `NOASSERTION`], Kotlin, ~1.3k★, "Open-Source Autonomous AI Agent for Android", multi-LLM) ; **Droidance** (`ybblab/Droidance`, Apache-2.0, Kotlin, ~209★, **"pure visual · background · no root · no PC"** [C], `core.agent`+`core.device`+`core.knowledge`+`core.persistence`, `CompletionGroundingGate`,`CompletionReviewGate`,`AgentProcessRecoveryCoordinator`,`EvidenceExtractorAgent`, **CI** [V], Android 11+) ; **zafiro** (`niki914/zafiro`, **MIT**, Kotlin, ~401★, **BYOK**, **"Phone-Use"**, **Skills + MCP + memory**, **native shell + Python 3 on-device**, `accessibility`+`agent-runtime`, ~110k Kotlin LOC [C], **SSH to remote machine *optional*** not required) ; **PocketAgent** (`ManojDevarajulu/PocketAgent`, **AGPL-3.0**, Kotlin, ~5★, **"on-device AI agent… zero PC, zero ADB, zero backend"** [C], but `LlmClient→Anthropic/OpenAiCompat→model API`, **Keystore-encrypted key**, `zero backend`=no own server, **model API still external** [V docs], `ARCHITECTURE.md`,`SECURITY_MODEL.md`,`TESTING.md`) ; **Open-AutoGLM-Android** (`xinzezhu/Open-AutoGLM-Android`, **GPL-3.0**, Kotlin, ~396★, **no ADB, no PC**, Accessibility, **AutoGLM VLM via API**, Android 11+, multi-step + context; note cloud model) ; **Ruto-GLM** (`iamr0s/Ruto-GLM`, Kotlin, ~737★, Apache-2.0 badge **but no `LICENSE` file [UV]**, "Android Automation + Multitasking Framework", AutoGLM-based, **stray `hs_err_*.log`**) ; **Open Jarvis** (`tokenarc/open-jarvis`, **MIT**, Kotlin 1.9, Android 8.0+, ~175★, Accessibility+app launcher, multi-LLM, OCR+vision, STT/TTS, **claims** memory graph/skills/MCP/scheduler/self-healing/local-offline/**Termux CLI Bridge (optional)** **[C, mostly unverified UV]**). 

3. **MobiAgent has a real Android app AND research-grade multi-agent + memory + on-device inference.** `IPADS-SAI/MobiAgent` (`app/` Android Gradle, `com.mobi.agent`, **minSdk 26** [V], `MyAccessibilityService` BIND_ACCESSIBILITY_SERVICE [V], Apache-2.0 [V], ~1.9k★) **plus** `phone_runner` on-device **and** host `runner`. **MobiMind** (2B W8A8 + 4B + Reasoning-4B [C]); **Planner/Decider/Grounder/Reflector [C]**; **MobiMem**; **AgentRR**; **MobiFlow**; **MobiClaw/ClawMate [C separate repos]**. **Honest:** research system; **app vs runner boundary**; **on-device 2B on OPPO A38 not proven [UV]**; **no verified prod security**; few tests. It's **Winner C** + a strong alternative, **not** sole foundation. 

4. **Pure Android device-control engines exist (not full agents).** **DroidPilot** (`youichi-uda/droidpilot`, **MIT**, Kotlin, Android 11+, **native UI tree + gestures, no ADB/USB, WiFi WebSocket, 18 tools, MCP-native** [V]); but **it needs an MCP-compatible agent to drive it** (Claude/ChatGPT/etc.) → **not a standalone autonomous agent**; pair with Mika/an agent; "permanently connected computer" not inherent but **external MCP client needed**. **`droidrun/mobilerun-portal`** (AGPL-3.0-or-later, Kotlin, minSdk26) = companion accessibility app for **Python Mobilerun host** → **not standalone**. 

5. **The big "personal AI OS" projects are NOT Android-native-primary here.** **OpenClaw** has a **mature native Kotlin/Compose Android app** + Android node + security [V from prior inspection], **BUT it is a companion to a separate `openclaw` Gateway (TypeScript server); gateway is mandatory; app itself isn't a standalone offline agent** → **excluded as primary under strict rules; reference-only / optionally embed if you also ship a gateway on-device or remote (not PC-required? gateway can be remote; but strict says no separate PC-hosted Gateway mandatory)**. **Mobilerun / Mobile-Agent / mobile-use / Open-AutoGLM(original) / OpenJarvis / SWE-agent / OpenHands** are **Python host + ADB** or **desktop** → **reference-only, not primary**. 

6. **Memory + vision + multi-agent are separable but Android-native projects already include slices.** Mika (memory+safety+vision+tools+proactive+MCP, single-agent); MobiAgent (multi-agent+memory+on-device); Droidance (visual+completion gating); zafiro (memory+MCP+Skills); PocketAgent (Keystore+safety). **No verified Android-native Room+Graphiti-class graph memory + full multi-agent supervisor + GUI-VLM all-in-one**; HMX can add. 

7. **OPPO A38 reality unchanged.** Helio G85, ARM64, limited RAM, no local GPU; **Android ~12 baseline [A/UV]**; **minSdk** must be ≤ device API; **no mandatory on-device LLM**; **cloud AI direct**; **accessibility**; **Android background restrictions + OPPO OEM**; **no physical test [UV]**. **Android-native minSdk** choices vary (Mika 29, MobiAgent 26, PocketAgent/Open-AutoGLM-Android 30/11+, Droidance 11+, DroidPilot 11+, OpenClaw-Android 31, Ruto/OJ 26/8+). 

---

## 4. Android-only category assessment (the 6 categories; prefer first two)

1. **Fully native Android application** — Mika, OpenDroid, Droidance, zafiro, PocketAgent, Open-AutoGLM-Android, Ruto-GLM, Open Jarvis, MobiAgent(app), DroidPilot. **✅ preferred.**
2. **Android application with cloud inference** — Mika, OpenDroid, Droidance, zafiro, Open-AutoGLM-Android, PocketAgent, Open Jarvis, MobiAgent(larger models), Ruto-GLM. **✅ preferred.**
3. **Android application requiring a separate backend** — **OpenClaw** (mandatory Gateway); DroidPilot (mandatory external MCP agent); **optional** backends in others. **Conditional only if app independently installable + core device interaction works; NOT preferred; NOT a standalone-agent winner.**
4. **Python framework requiring a separate host** — **Mobilerun, Mobile-Agent, mobile-use, original Open-AutoGLM, OpenJarvis** (Python; though MobiAgent also has Android app; OpenJarvis Python+Rust+desktop). **Reference-only.**
5. **ADB automation requiring an external computer** — original Open-AutoGLM + Mobilerun core + Mobile-Agent + mobile-use (host + ADB). **Reference-only.** *(Distinguish: `xinzezhu/Open-AutoGLM-Android`, `DroidPilot`, `PocketAgent`, `Open-AutoGLM-Android` are native + **no ADB**; the ADB requirement is the *original* projects.)*
6. **Research-only implementation** — parts of MobiAgent research, claims. **Not primary.**

**Summary mapping to user's 6 categories:** primary = **1 + 2** (Mika; etc.); OpenClaw = **3**; Python/ADB = **4/5**; reference = research. **Only 1+2 (and 3-if-independent) are Android-primary.** 

---

## 5. Scoring result (Android-only; full matrix D2)

**New Android weights (sum 100):** Native Android 15 · Autonomous task execution 15 · Android device control 15 · Visual intelligence 10 · Memory 10 · Multi-agent 10 · Error recovery & verification 10 · Security & permissions 5 · **OPPO A38** compatibility 5 · Maintenance & licensing 5. **Unknown = `UV`, not invented; provisional.** **Desktop-only excluded from overall ranking.** 

**Ranking (evidence-based estimate; see ANDROID_REPOSITORY_COMPARISON):**
1. **wangzan101/Mika 8.55**
2. IPADS-SAI/MobiAgent(app) 7.80
3. niki914/zafiro 7.70
4. ybblab/Droidance 7.60
5. tokenarc/open-jarvis 7.05 · ManojDevarajulu/PocketAgent 7.05
6. JMAN730/opendroid 6.90
7. xinzezhu/Open-AutoGLM-Android 6.45 · iamr0s/Ruto-GLM 6.45
8. youichi-uda/droidpilot 5.75 (device-control, not agent)

---

## 6. Honesty statement

- ✅ Current as of 2026-11-28. Direct source links + file paths. **Verified** license/`AndroidManifest`/`build.gradle`/services/CI/source. 
- ✅ **[V]/[C]/[UV]/[A]** used. **No fabricated** features/scores/repo details. **No star-chasing.** **No demo-as-production.** 
- ✅ **Not built; not tested; no emulator; no OPPO A38; no benchmark re-run.** 
- ✅ **Licenses verified**; **GitHub `NOASSERTION`** noted where file says otherwise (e.g. OpenDroid file=Apache-2.0; Ruto-GLM no LICENSE file); **AGPL/CC-BY/GPL** flagged; **model-weights licenses [UV]**. 
- ✅ **No implementation; no repo modified; no commits/branches.** 
- ❌ `websearch` (402), Papers-with-Code, Reddit unreachable. **Android Play/OPPO OEM/version testing not done.** 

## 7. Winners (this Android-only report; details in ANDROID_FINAL_RECOMMENDATION)

- **WINNER A — Best complete Android autonomous AI assistant:** **`wangzan101/Mika` (Apache-2.0, Kotlin/Compose, native APK, no PC, no mandatory ADB, cloud AI direct, accessibility, agent loop, memory, safety, proactive, MCP, Skills, voice).** 
- **WINNER B — Best native Android device-control engine:** **Mika `MikaAccessibilityService`+`ScreenAccessibility`+`core.screen`+`core.action`** *(integrated)*; **standalone best: `youichi-uda/droidpilot`** (native UI tree + gestures + MCP, no ADB; needs external MCP agent) **or `ybblab/Droidance` `core.device`.** 
- **WINNER C — Best Android agent intelligence + multi-agent architecture:** **`IPADS-SAI/MobiAgent`** (Planner/Decider/Grounder/Reflector [C]+MobiMem+AgentRR+MobiMind+native app) **+ Mika `core.agent` + Droidance `core.agent`.** 
- **WINNER D — Best Android visual intelligence:** **`ybblab/Droidance`** (pure visual + grounding + completion gates + evidence) **+ Mika `core.screen.vision/visual` + Open-AutoGLM-Android/AutoGLM + MobiAgent Grounder.** *(no independent benchmark re-run)* 
- **WINNER E — Best Android memory:** **Mika** (`learn.memory` encrypted + profile + task + sensitive filter + undo + learn/skills) **or MobiAgent `MobiMem`.** 
- **OVERALL WINNER — Best practical foundation for HMX GravityAgent Android Edition:** **fork `wangzan101/Mika` (Apache-2.0, Kotlin/Compose, native Android, no PC, no mandatory ADB, cloud AI, accessibility, agent-loop, memory, safety, proactive, MCP, Skills)**; **smallest practical additions:** multi-agent patterns from **MobiAgent**, visual completion gating from **Droidance**, optional device-control **DroidPilot**-style tools, **Room/SQLite + Graphiti-class memory optional**, **cloud GUI-VLM**, **Gravity Guard**, **OPPO A38 tuning**; **no PC; no mandatory ADB; optional cloud backend only.** See ANDROID_FINAL_RECOMMENDATION + ANDROID_REPOSITORY_INTEGRATION.

*No single repo satisfies every requirement; a small permissive combination on a Mika fork is best.*
