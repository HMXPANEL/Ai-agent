# ANDROID_MEMORY_AND_VISION_ANALYSIS.md

**Research date:** 2026-11-28. Android-native memory + visual intelligence. [V]/[C]/[UV]/[A]. No build; no OPPO test. Not implementation.

---

## PART 1 — MEMORY (§E)

### 1.1 Required memory types vs verified Android-native implementations

| Memory type | Best verified Android-native | Notes |
|---|---|---|
| Persistent conversation | **Mika** `Conversation`,`TaskMemory`, encrypted `EncryptedMemoryFile`,`MemoryRuntime` [V]; MobiAgent; OpenClaw-Android (excluded) | local-first; **not** all apps ship full history sync |
| Long-term | **Mika** `MemoryStore`+`MemoryExtractor`+`MemoryIndex`+`ProfileStore` [V]; `learn.knowledge`; MobiAgent `MobiMem` [C] | persists across restarts |
| Episodic | **Mika** `TaskMemory`,`TaskMemoryRecorder`,`proactive.CatchUp`,`EvidenceLedger`,`ActionRecorder`; Droidance `AgentTurnLedger`,`EvidenceLedger`; MobiAgent `MobiFlow` [V/C] | events/results |
| Semantic | **Mika** `MemoryItem`,`MemoryIndex`,`learn.knowledge`,`ProfileStore`; MobiAgent `MobiMem` [C]; **mem0/Graphiti as service (not Android-native)** reference | facts |
| Procedural | **Mika** `learn.skills`,`learn.replay`,`learn.teach`,`trigger`,`workspace`, reusable workflows; `learn.replay`,`MobiAgent AgentRR` [C]; `app cards` reference | skills/workflows; reuse |
| User preferences | **Mika** `ProfileStore`,`PersonalAgent`,`core.learn`,`MemorySettings`, `learn.teach`; Open Jarvis pattern-learning [C]; PocketAgent [C] | **never store secrets in memory** |
| Experience memory | **Mika** `learn.replay`,`ActionRecorder`,`EvidenceLedger`,`TaskMemory`; MobiAgent `AgentRR`,`MobiFlow`,`MobiMem` [C]; Droidance `AgentTurnLedger`,`CompletionReviewImages` | replay |
| Knowledge graph | **MobiAgent `MobiMem`** [C]; Open Jarvis **"Graphify Memory Graph"** [C UV]; **Zep Graphiti (not Android-native)** reference; **Droidance `core.knowledge`**; Mika `learn.knowledge` | **no verified Android-native temporal graph DB**; **build/plug** |
| Memory consolidation | **Mika** `CompactionPolicy`,`ContextCompressor`,`HistoryPruner`,`MemoryExtractor`, `ContextLimits`,`SUMMARY_*`,`learn`; MobiAgent [C] | summarize/compact; `SUMMARY_INPUT_LIMIT=50_000`,`SUMMARY_LIMIT=7_000` [V Mika] |
| Local database storage | **Mika** encrypted **file** + SQLite use [V partial]; **Room/SQLite recommended**; `app/schemas`,`RemoteTaskReceipts`; MobiAgent `core.persistence`/`app.schemas`; Droidance `core.persistence`; PocketAgent `app.schemas` | **Mika core = encrypted file, not Room** [V]; **HMX add Room/SQLite** |

### 1.2 Mika memory — exact verified structure [V]
`core.learn.memory.{MemoryStore,MemoryPersistence,MemoryItem,MemoryIndex,MemoryExtractor,TaskMemory,TaskMemoryIndex,TaskMemoryStore,TaskMemoryPersistence,TaskMemoryRecorder,ProfileStore,SensitiveFilter,MemoryContext,UserUtterances,NumberText,MemoryRejected}`; `MemoryStore` single-writer lock; `SensitiveFilter` before write; undo tokens (`Change.Added/Updated/Forgot`,`UNDO_KEEP`); codes `sensitive|too_long|memory_full|not_found|duplicate_id|unavailable`. App `app.memory.{EncryptedMemoryFile,TaskMemoryFile,MemoryRuntime,AppDeskMemory}`, `memory.ui.*`, `MemorySettings`. **"加密落盘由 app 层实现"** encrypted persistence at app layer. **No `androidx.room` in Mika [V check].** `core.learn.{skills,replay,teach,knowledge}`. 

### 1.3 Android-native memory engine selection
- **On-device (required):** **Room/SQLite** + FTS + small vector + encrypted storage + **Keystore**; **SensitiveFilter**; **scoped**; **user-inspectable/deletable**; **offline**; **low-RAM**. **Mika encrypted file** as verified base. 
- **NOT mandatory on phone:** heavy graph DB (Neo4j/FalkorDB), **mem0/Graphiti/Cognee/Letta server** (reference, **not Android-native**); **no on-device embedding LLM** on OPPO A38. 
- **Optional sync:** self-host/cloud memory service; **privacy filter before cloud**; not required. 
- **Knowledge graph:** **graph-lite on device** + optional server; reference **Graphiti** [V repo but not Android]; honest. 

---

## PART 2 — VISUAL INTELLIGENCE (§F)

### 2.1 Required visual capabilities vs verified Android-native

| Capability | Best verified | Notes |
|---|---|---|
| Screenshot interpretation | **Mika `core.screen.vision/visual`** + **cloud VLM**; **Droidance pure visual**; **Open-AutoGLM-Android/AutoGLM**; MobiAgent `Grounder`; **DroidPilot screenshot tool**; GUI-Owl-1.5/AutoGLM model (reference, not app) | **cloud VLM; not on-device 9B/32B on A38** |
| OCR | **Mika** `core.screen` + `core.model`; **DroidPilot** (native tree instead of OCR); `learn.teach`/`content-transcribe`; Open Jarvis OCR [C]; **OmniParser OCR component** reference | native a11y reduces OCR need |
| UI element detection | **Mika `ScreenElementTable`,`uistate`,`map`**; **DroidPilot native UI tree**; **Droidance**; **MobiAgent `Grounder`**; **OmniParser** reference; GUI-Owl grounding | hybrid |
| Visual grounding | **MobiAgent `Grounder`**; `ScreenElementTable`; **Droidance `CompletionGroundingGate`,`Grounding`**; **GUI-Owl-1.5 / AutoGLM / UI-TARS / OmniParser** reference models; cloud VLM | **measure; no invented accuracy** |
| Coordinate-based interaction | `dispatchGesture`, bounds→coords, `ScreenElementTable`, `Grounder`, DroidPilot; screenshot-only mode | re-ground; verify |
| Accessibility + screenshot fusion | **Mika** (a11y+screen+vision); **MobiAgent** (a11y+screenshot [C]); hybrid best | not either/or |
| Screen change detection | re-observe; `AgentLoop` re-capture; `OffScreenGuard`; `ScreenRecoveryRequired`; DroidPilot; `EncodedImageDigestCache` | re-observe + verify |
| Action verification | **Mika `safety.verify.Verifier`,`EvidenceLedger`,`Grounding`,`BeforeAccept`,`OutcomeJudge`,`AnswerReview`**; **Droidance `CompletionGroundingGate`,`CompletionReviewGate`,`CompletionRejectionCycleGuard`**; **MobiAgent `Reflector`**; `TargetAppRestoreFailed`,`ScreenRecoveryRequired` | **no false done** |

### 2.2 Vision models (reference; cloud; **not** Android apps; **license UV**)
**GUI-Owl-1.5** (Qwen3-VL; 2B/4B/8B/32B/235B [C], Mobile-Agent v3.5), **AutoGLM-Phone-9B** [C], **MobiMind** (2B W8A8/4B/Reasoning-4B [C]; MobiAgent), **ColorGUI-32B** [C], **UI-TARS** [V repo], **Qwen3-VL**, **OmniParser** (CC-BY-4.0 [V]; component; weights UV), **Gemini multimodal**, **Claude vision**, **OpenAI vision**. **On OPPO A38: cloud VLM; optional small on-device not mandatory.** **No independent accuracy claims.** 

### 2.3 Winner D — best Android visual intelligence
**`ybblab/Droidance`** (pure-visual + `CompletionGroundingGate`,`CompletionReviewGate`,`CompletionRejectionCycleGuard`,`EvidenceExtractorAgent`,`Grounding`,`AgentTurnLedger`,`core.device`, no PC/no root [V/C]) **+ Mika `core.screen.*` + MobiAgent `Grounder` + cloud VLM + OmniParser-style parse.** **No independent benchmark re-run; OPPO not tested.** 

---

## PART 3 — Android-native picks for memory + vision

- **Winner E memory:** **Mika** (encrypted + profile + task + sensitive filter + undo + learn/skills/replay/teach + proactive + consolidation) **or MobiAgent `MobiMem`.** **+ add Room/SQLite + optional Graphiti.** 
- **Winner D vision:** **Droidance + Mika `core.screen` + MobiAgent `Grounder` + cloud VLM.** 
- **Memory reference-only (not Android-native):** `mem0ai/mem0`, `getzep/graphiti`, `topoteretes/cognee`, `letta-ai/letta`, `microsoft/OmniParser`, GUI-Owl/AutoGLM/MobiMind/ColorGUI/UI-TARS. **Not mandatory; not PC-required; not primary.** 

---

## Honest limits
**Not built; no OPPO A38; no Room verification in Mika; no graph DB; no on-device embedding; claims [C]; UV; no benchmark; no implementation.** 
