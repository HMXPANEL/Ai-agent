# Document 7 — Implementation Roadmap

**Research date:** 2026-11-28. Phased plan for HMX GravityAgent. **Not implementation**; this is the plan. Builds on **fork OpenClaw (MIT)** + **optional Mobilerun** + **cloud VLM** + **Gravity modules** (D4–D6). Android-first **OPPO A38**. Honest: phases are *sequenced suggestions*, not guarantees; verify on a real device.

**Cross-cutting (every phase):** no secrets in repo; **Gravity Guard** never weakened; **audit**; **tests**; **CI**; **OPPO A38 device testing**; **privacy**; **not** shipping high-risk autonomy without approval. **[A]**

---

## Phase 0 — Research and foundation selection  *(DONE as this research)*

**Objectives:** Choose foundation with evidence; define contracts; legal clarity. 
**Features:** repo discovery + source audit (this deliverable); scoring; license verify; **Gravity Protocol** draft; OPPO A38 baseline; **model-routing** policy; **security** baseline. 
**Dependencies:** none. 
**Deliverables:** D1–D8; chosen foundation (fork OpenClaw + optional Mobilerun + cloud VLM + Gravity Guard); **license matrix**; **OPPO A38 profile**; **threat model**. 
**Acceptance criteria:** ≥15 scored candidates; top-5 source audit; **no fabricated** facts; **UV/C/V** marked; **no repo modified / no commits**; **decision recorded**. 
**Testing strategy:** doc review; spot re-verify licenses + `pushed_at`; arXiv cross-check. 
**Risks:** `websearch` unavailable; **UV** items; **no device** test; model-license **UV**; **must legal-review** before shipping. 

---

## Phase 1 — Android application and agent core

**Objectives:** Runnable Kotlin/Compose app + **Gravity Core** + cloud **Gateway** link; basic goal→result. 
**Features:** fork OpenClaw apps/android (or new app); **Compose**; pairing; **Gateway** connect (TLS/pairing); **Gravity Core** event bus; session/task; **agent-core** wired; minimal **Brain**; **no** high-risk tools yet; **emergency stop** stub. 
**Dependencies:** Phase 0; OpenClaw fork; Gateway. 
**Deliverables:** app builds; **Gravity Protocol** v0; **Gravity Core**; **sample task** end-to-end; **observability** skeleton. 
**Acceptance criteria:** app on **OPPO A38 (minSdk ok)**; pair + chat; one **low-risk** task completes; **cancel**; no crash; **no secrets** logged. 
**Testing strategy:** unit (JUnit); instrumented (AndroidX); **emulator + real OPPO A38**; CI **Gradle**; **lint**. 
**Risks:** OPPO OEM; gateway reachability; **minSdk**; keeping fork manageable. 

---

## Phase 2 — Model router and tool execution

**Objectives:** **Gravity Cloud Gateway** + **Gravity Actions** + **function calling** + **recovery**. 
**Features:** **provider abstraction**; **OpenAI-compatible**; **Gemini/Claude/OpenAI/Qwen/DeepSeek/Mistral/Groq/OpenRouter/Ollama/custom**; **clawrouter** pattern; **routing/auto-select**; **fallback**; **retry/backoff**; **rate-limit**; **server-side keys**; **tool registry**; **schema validation**; **tool-call-repair**; **sandboxed** tool exec; **structured output**; **streaming**. 
**Dependencies:** Phase 1. 
**Deliverables:** **Gravity Cloud Gateway**; **Gravity Actions**; **tool registry**; **fallback chains**; **cost/usage**; **secret store**. 
**Acceptance criteria:** provider switch w/o code change; **fallback on failure**; **tool-call reliability** measured; **no key leakage**; **invalid tool** handled; **timeouts**; **no local GPU required**. 
**Testing strategy:** contract tests per provider; **fault injection**; secret-scan; **tool-calling evals**; CI. 
**Risks:** **provider changes/pricing [UV]**; **tool-calling variance**; **prompt-injection**; secret mgmt; **must not assume one model**. 

---

## Phase 3 — Memory and knowledge graph

**Objectives:** **Gravity Memory** persistent + retrieval + consolidation; pluggable. 
**Features:** on-device **SQLite/Room + FTS + small vector**; **episodic/semantic/procedural**; **user preferences**; **context retrieval**; **privacy**; **sync**; optional **mem0/Graphiti/Cognee/Letta** server; **knowledge graph** (start graph-lite; later Graphiti); **memory consolidation**; **app cards**; **encryption**. 
**Dependencies:** Phase 1–2. 
**Deliverables:** **Gravity Memory**; schema; recall; forget; **privacy filter**; **sync**; **optional service adapter**. 
**Acceptance criteria:** persists across restarts; **no secret storage in memory**; **scoped**; **recall quality**; **RAM-light**; **offline**; **user can inspect/delete**. 
**Testing strategy:** unit + instrumented; **recall evals**; **privacy tests**; **offline**; **RAM** profiling on A38. 
**Risks:** **graph DB not on phone**; **memory poisoning/injection**; **privacy**; **[UV] footprint**; **no fabrication**. 

---

## Phase 4 — Android device interaction

**Objectives:** **Gravity Android Runtime** + **Gravity Actions** on Android; reliable cross-app. 
**Features:** **AccessibilityService**; hierarchy; **gestures** (tap/swipe/scroll/type); **screenshot**; **intents/activities**; **notifications**; open app; back/home; **read**; **permissions**; **foreground**; **node/MCP**; optional **ADB/Mobilerun** backend; **re-observe + verify**; **retry**. 
**Dependencies:** Phase 1–2. 
**Deliverables:** **Gravity Android Runtime**; accessibility app; **screenshot capture**; **action executor**; **permission flows**; **device test app**. 
**Acceptance criteria:** tap/swipe/type correct; **re-observe**; **verify**; permission **denied** handled; **app change** handled; **OPPO A38**; **no silent partial**. 
**Testing strategy:** instrumented on **real OPPO A38**; **app-set regression**; **AndroidWorld-style** **[not run yet]**; fault injection; CI emulator. 
**Risks:** **app defenses**; OEM; dynamic UI; **accessibility reliability**; **ADB trust**; **[UV]**. 

---

## Phase 5 — Visual intelligence

**Objectives:** **Gravity Vision**; **multimodal** + grounding + verification. 
**Features:** **fuse accessibility + screenshot**; **OCR**; **GUI element detection**; **visual grounding**; **coordinate mapping**; **cloud VLM** (**GUI-Owl-1.5/AutoGLM-9B/Qwen3-VL/Gemini/Claude/OpenAI**); **OmniParser**-style parse; **visual action verification**; **dynamic adaptation**; **screenshot-only fallback**; **optional on-device MobiMind-2B** **[C/UV]**. 
**Dependencies:** Phase 4 + Phase 2. 
**Deliverables:** **Gravity Vision**; `ScreenState`; grounding; verification; **VLM routing**. 
**Acceptance criteria:** ground correctly on test screens; **verify after action**; **fallback**; **screenshot downscale**; **not on-device mandatory**; **A38 RAM ok**. 
**Testing strategy:** **grounding evals**; **AndroidWorld/AndroidLab harness** **[not run]**; **screenshot-only vs accessibility+screenshot** comparison **(don't compare across conditions blindly)**; real apps. 
**Risks:** **model licenses UV**; **VLM cost/latency**; **dynamic UI**; **injection via screen**; **accuracy**. 

---

## Phase 6 — Multi-agent orchestration

**Objectives:** **Gravity Multi-Agent**; supervisor/worker; delegation; verifier. 
**Features:** **Planner-Executor-Verifier** as workers; **supervisor**; **specialized agents**; **dynamic agent creation**; **delegation**; **A2A**; **isolation**; **subagents**; reference **MobiAgent**/**AgentScope**/**OpenClaw**. 
**Dependencies:** Phase 2 + Phase 3 + Phase 8(partial skills). 
**Deliverables:** **Gravity Multi-Agent**; roles; **delegation**; **isolation**; **Critic/Verifier**; **A2A**. 
**Acceptance criteria:** supervisor delegates; **worker isolation**; **no cascade failure**; **verifier**; **timeout**; **audit**. 
**Testing strategy:** multi-agent evals; **fault injection**; **isolation tests**; **MobiFlow-style** **[not run]**. 
**Risks:** complexity; cost; **coordination failures**; **security**; **over-combining**; **dynamic creation** unproven. 

---

## Phase 7 — Autonomous execution and recovery

**Objectives:** **long-horizon persistent**; **checkpoint + resume**; **failure recovery**; **emergency stop**. 
**Features:** **hierarchical plan**; **adaptive replanning**; **autonomous workflow generation**; **checkpoints** (LangGraph-style); **idempotent**; **retry + alternate**; **rollback where possible**; **verification**; **resume after process death**; **execution limits**; **emergency stop**; **human checkpoint**. 
**Dependencies:** Phase 1–6. 
**Deliverables:** **durable task store**; **checkpointing**; **recovery**; **verifier**; **emergency stop**; **replay**. 
**Acceptance criteria:** resume after kill; **no duplicate high-risk**; **recover**; **bounded**; **stop works**; **verify success**; **no false "done"**. 
**Testing strategy:** **kill/resume**; **fault injection**; **long-horizon evals**; **chaos**; **no-high-risk-unattended**. 
**Risks:** **idempotency**; **false completion**; **partial state**; **cost**; **approval fatigue**. 

---

## Phase 8 — Skills, MCP and extensibility

**Objectives:** **Gravity Skills**; **MCP**; **plugins**; **dynamic discovery**; **secure execution**. 
**Features:** **MCP client + server**; **Agent Skills**; **plugin SDK**; **tool registry**; **app cards**; **dynamic discovery**; **sandbox**; **least privilege**; **mobile-mcp**; **ClawHub-style** **[C]**; **skill packaging**. 
**Dependencies:** Phase 2 + Phase 7. 
**Deliverables:** **Gravity Skills**; **MCP integration**; **plugin SDK**; **sandbox**; **policy**; **registry**; example skills. 
**Acceptance criteria:** add tool w/o core change; **MCP** works; **sandbox**; **dynamic discovery**; **malicious skill** contained; **audit**. 
**Testing strategy:** **MCP conformance**; **sandbox escape tests**; **policy tests**; CI. 
**Risks:** **supply-chain**; **malicious skills**; **secret exposure**; **scope creep**. 

---

## Phase 9 — Proactive intelligence

**Objectives:** **Gravity Scheduler**; **background**; **events**; **notifications**; **proactive**; **goal monitoring**; **user-approved**. 
**Features:** **scheduled tasks**; **event-triggered**; **notification understanding**; **context-aware**; **proactive recommendations**; **goal monitoring**; **persistent state**; **user-approved autonomous execution**; **Android-correct** (**WorkManager/FGS/FCM/exact-alarm/battery/push**); reference **OpenClaw `src/cron`** + **ClawMate [C]**. 
**Dependencies:** Phase 7 + Phase 11(Guard) + Phase 4. 
**Deliverables:** **Gravity Scheduler**; **event sources**; **notification listener**; **approval**; **persistent**; **proactive**; **Android-policy**. 
**Acceptance criteria:** **respects Android background**; **not** unbounded always-on; **user-approved**; **survives restart**; **no high-risk unattended**; **OPPO OEM** handled. 
**Testing strategy:** **Doze/standby**; **process kill**; **scheduling accuracy**; **OPPO**; **approval**. 
**Risks:** **Android restrictions [V patterns; compliance UV]**; **OPPO killing [A]**; **notification access consent**; **exact-alarm restricted**; **battery**; **privacy**. 

---

## Phase 10 — Security hardening and testing

**Objectives:** **Gravity Guard** hardening; **safety**; **testing**; **audit**. 
**Features:** **two-tier approval**; **prompt-injection & malicious-screen/webpage defense**; **secret mgmt (Keystore)**; **API-key protection**; **privacy**; **audit**; **execution limits**; **emergency stop**; **rollback**; **sandbox**; **least privilege**; **no secret leakage**; **read-only vs writable**; **admin**; **red-team**. 
**Dependencies:** all. 
**Deliverables:** **Gravity Guard** hardened; **threat model**; **audit**; **security tests**; **red-team**; **docs**; **release**. 
**Acceptance criteria:** high-risk **always** approval; **injection** tests pass; **no secret** in logs/repo; **emergency stop**; **fail-closed**; **audit**; **rollback**; **Android permission** correct. 
**Testing strategy:** **injection evals**; **secret-scan**; **fuzz**; **pen-test**; **Android security**; **audit review**; **AndroidWorld/AndroidLab** **[not run]** + **OPPO**; CI security. 
**Risks:** **residual injection**; **OSS not multi-tenant**; **OPPO**; **app defenses**; **cost**; **model reliability UV**. 

---

## Phase ordering & dependencies (summary)

```
P0 research → P1 core → P2 model+tools → P3 memory → P4 android → P5 vision → P6 multi-agent → P7 autonomy+recovery → P8 skills+MCP → P9 proactive → P10 security
```
**P11 Guard** is built early (P1 stub) and hardened P10; referenced as "Phase 11" colloquially = P10; **P2 needs P1; P5 needs P4+P2; P6 needs P2+P3; P9 needs P7+P4+Guard; P10 last.** **Gravity Guard principle never regresses.** 

## OPPO A38 acceptance (every phase where relevant)

Build `minSdk`-ok; **RAM** profile; **no local LLM**; **battery**; **background**; **permissions**; **cloud**; **offline degrade**; **OPPO OEM**; **ARM64**. **[UV verify on device.]**
