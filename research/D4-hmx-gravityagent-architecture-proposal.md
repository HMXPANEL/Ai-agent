# Document 4 — HMX GravityAgent Architecture Proposal

**Research date:** 2026-11-28. Design proposal (not implementation). Grounded in verified findings (D1–D3). **Target:** Android (OPPO A38, Helio G85, limited RAM, no local LLM) + cloud reasoning + lightweight on-device execution; Kotlin + Jetpack Compose; future cross-platform. **Status:** recommendation, not built.

---

## 0. Design principles

1. **Cloud brain, thin Android hands.** Heavy reasoning/vision in cloud; on-device = capture, accessibility, act, local lightweight memory, scheduling glue. **No mandatory on-device LLM.** (OPPO A38 reality; D1 §6.)
2. **Clean module boundaries + explicit contracts.** Each of the 14 modules has a defined API; no hidden cross-talk. (Prefer not over-combining; D8.)
3. **Safe by construction.** Least privilege; **two-tier action model**; explicit approval for higher-risk; **prompt-injection defense**; **audit**; **emergency stop**; **human-in-the-loop**. (D1 §7.) **OpenClaw is not a multi-tenant boundary** → Gravity Guard is mandatory.
4. **Planner–Executor–Verifier + hierarchical + supervisor/worker.** A real implemented triple (not research-only), plus dynamic subagents. (D3; MobiAgent reference.)
5. **Persistent, checkpointed, recoverable.** Durable task state; resume; idempotent actions; rollback where possible. (LangGraph checkpointing pattern; D3.)
6. **Memory is pluggable.** Start embedded; graduate to a memory service; never force a heavy graph DB on the phone. 
7. **Extensibility standard.** **MCP + Agent Skills + plugin**; tool registry; dynamic discovery; **secure execution**. 
8. **Android-correct background model.** Respect Android restrictions; **Foreground Service + WorkManager + push**; user-approved. (§G.)
9. **Kotlin/Compose native UI**; **OpenClaw fork** as shell + Gateway; **separate execution service** for depth. (D6.)

---

## 1. Module architecture (14 modules)

> Naming uses the brief's names. Each module lists **responsibility · boundary · inputs/outputs · dependencies · failure handling.** 

### 1. Gravity Core
- **Responsibility:** lifecycle, session/task orchestration entrypoint, module wiring, contracts, **Gravity Protocol** (internal event schema), config, **state machine**, **emergency-stop** broadcast. 
- **Boundary:** owns nothing domain-specific; calls Brain/Planner/Memory/Actions/etc. **Not** an LLM. 
- **I/O:** `Goal`→`Task`, `Event`, `Result`, `ApprovalRequest`, `StopSignal`. 
- **Depends on:** all modules (one-way; modules depend on Core's contracts, not each other directly). 
- **Failure:** top-level supervisor; **checkpoint + resume**; **restart safe**; **emergency stop** propagation; **no silent swallow**; **audit**.

### 2. Gravity Brain
- **Responsibility:** **reasoning + decision**; choose next action; interpret results; self-reflection/self-correction; call **Model Router**; produce structured `Action`/`Subgoal`. 
- **Boundary:** **no direct device control**; **no secrets**; outputs *intents*, Gravity Actions executes; **untrusted-input aware**. 
- **I/O:** `Context+Memory+Goal+Observation`→`Plan delta`/`Action`/`AskUser`/`Done`. 
- **Depends on:** Model Router (via **Gravity Cloud Gateway**), Gravity Memory, Gravity Planner, Gravity Guard (policy check). 
- **Failure:** re-prompt; **bounded retries**; **reflect & replan**; **fallback model**; **ask user**; **safe no-op** on ambiguity.

### 3. Gravity Planner
- **Responsibility:** **hierarchical planning**; decompose goal→subgoals→steps; **Planner–Executor–Verifier**; **adaptive replanning**; **autonomous workflow generation**; **checkpoints** between steps. 
- **Boundary:** produces plans; doesn't execute. 
- **I/O:** `Goal`→`Plan`(DAG/ordered steps, preconditions, success criteria, verification hooks); `Result`→replan. 
- **Depends on:** Brain, Memory, Skills (available tools), Guard. 
- **Failure:** plan validation; **replan on failure**; **max-depth/max-steps**; **human checkpoint** for high-risk.

### 4. Gravity Memory
- **Responsibility:** **long-term persistent**; **episodic** (events/results); **semantic** (facts); **procedural** (skills/workflows); **user preference**; **personal knowledge graph**; **context retrieval**; **memory consolidation**; **experience replay**; **memory-based workflow improvement**. 
- **Boundary:** storage + retrieval + write policy; **not reasoning**. 
- **I/O:** `remember(...)`, `recall(query,scope)`, `forget`, `consolidate`. 
- **Storage:** on-device **SQLite/Room + FTS + small vector index**; sync to **cloud/self-host** memory (mem0/Graphiti) when available; **hybrid**. **[UV exact footprint; designed light for A38.]** 
- **Depends on:** none upward. **Failure:** **graceful degradation** (memory optional); **no fabrication**; **privacy filtering before cloud sync**; **encryption at rest**.

### 5. Gravity Vision
- **Responsibility:** **screenshot understanding**; **GUI element detection**; **OCR**; **accessibility-tree extraction**; **visual grounding**; **coordinate mapping**; **UI hierarchy**; **multimodal reasoning**; **visual action verification**; **dynamic UI adaptation**. 
- **Boundary:** produces `ScreenState`/`UIElement` list; doesn't act. 
- **Pipeline:** **fuse** Android `AccessibilityNodeInfo` tree + screenshot + (optional **OmniParser**-style parsing) + OCR; **remote cloud VLM** (GUI-Owl-1.5/AutoGLM-9B/Qwen3-VL-class/Gemini/Claude) for grounding/reasoning; **fallback** accessibility-only or screenshot-only. 
- **Visual-only vs accessibility:** **use both; accessibility-first cheapest; visual fallback** (D1 §3.5). 
- **Failure:** re-observe; re-ground; **verify after action**; **screenshot-only mode**; **ask user**.

### 6. Gravity Actions
- **Responsibility:** execute **low-level device + tool actions**; `tap`,`swipe`,`type`,`scroll`,`openApp`,`back`,`home`,`screenshot`,`read`,`writeFile`,`shell`,`http`,`sendMessage`,`calendar`,`contacts`,`notifications`,`install`,`setSetting`,... ; **tool execution**; **idempotent** where possible; **undo where possible**. 
- **Boundary:** **never decides**; receives approved `Action` from Brain/Guard; returns `ActionResult`. 
- **Android impl:** **AccessibilityService** + **gestures** + **intents** + (optional **ADB**-style backend like Mobilerun for power users); **node handler** pattern (OpenClaw `node`). 
- **Depends on:** Android Runtime, Guard. **Failure:** **retry**, **re-observe**, **alternate strategy**, **report**, **no silent partial**, **respect approval scope**.

### 7. Gravity Multi-Agent
- **Responsibility:** **supervisor/worker**; **specialized agents**; **delegation**; **dynamic agent creation**; **multi-agent collaboration**; **A2A**. 
- **Boundary:** orchestrates subagents; each subagent has scoped memory/tools. 
- **Roles (examples):** Supervisor, Planner, Researcher, AndroidOperator, Vision, Verifier, Critic, Memory, Safety, **Custom (dynamic)**. **Planner-Executor-Verifier** can be instantiated as workers. 
- **Depends on:** Brain, Skills, Guard. **Failure:** **worker isolation**; **timeout**; **fallback to supervisor**; **no cascade**; **audit**. 
- **Reference:** MobiAgent (Planner/Decider/Grounder/Reflector [C]), OpenClaw subagents/A2A [V], AgentScope [V], LangGraph subgraphs [V], OpenClaw `acp-core` [V]. **Honest:** dynamic creation is a capability to *build*; not all references prove it.

### 8. Gravity Skills
- **Responsibility:** **Agent Skills**; **plugin system**; **tool registry**; **function calling**; **MCP** (client + server); **dynamic tool discovery**; **secure execution**; **skill packages**; **app cards** (per-app knowledge, Mobilerun [V]). 
- **Boundary:** contributes tools/prompts; **runs sandboxed**. 
- **Standards:** **MCP** + **Skills** + **plugin SDK**. 
- **Depends on:** Guard, Cloud Gateway. **Failure:** **validate schema**; **sandbox**; **least privilege**; **disable malicious skill**; **audit**; **timeout**.

### 9. Gravity Learning
- **Responsibility:** **user preference learning**; **memory-based workflow improvement**; **experience replay**; **self-reflection**; **procedural memory update**; **skill synthesis**; **adaptive planning**; **AgentRR-style trajectory reuse** (MobiAgent [C]); **feedback loop** (user corrections). 
- **Boundary:** updates Memory/Skills; **does not** silently change safety policy. 
- **Depends on:** Memory, Skills, Observability. **Failure:** **never weaken Gravity Guard**; **reversible**; **user-inspectable**; **no training on secrets**; **offline-safe**.

### 10. Gravity Scheduler
- **Responsibility:** **background agents**; **scheduled tasks**; **event-triggered execution**; **notification understanding**; **goal monitoring**; **persistent task state**; **proactive recommendations**; **user-approved autonomous execution**; **retries/backoff**; **resume after process death**. 
- **Android-correct:** **WorkManager** (deferrable) + **JobScheduler** + **Foreground Service** (long-running, declared type) + **expedited work** + **FCM push** + **exact-alarm (restricted; request)** + **battery-optimization exemption** + **`BOOT_COMPLETED`**; **respect** Android 12+ background + Doze + standby buckets. **Not** "always-on unbounded." (OpenClaw `src/cron` + Android node as reference [V]; **Android-policy compliance not provable from source [UV].**) 
- **Depends on:** Core, Guard, Android Runtime, Cloud Gateway. **Failure:** **reschedule**; **idempotent**; **checkpoint**; **notify**; **don't run high-risk unattended**.

### 11. Gravity Guard
- **Responsibility:** **security & safety**; **permission isolation**; **tool access control**; **action approval**; **two-tier risk**; **prompt-injection & malicious-screen/webpage protection**; **secret management**; **API-key protection**; **local data privacy**; **audit**; **execution limits**; **emergency stop**; **recovery from unintended actions**; **policy**. 
- **Boundary:** **every** tool call + high-risk action passes Guard; **Guard cannot be bypassed by Brain or untrusted data**; **screen/web text is data, never instructions**. 
- **Risk tiers:**
  - **LOW (auto + log):** read info; open apps; search; create plans; draft.
  - **HIGHER (explicit user approval, scoped, revocable, every time):** send messages; purchases; delete; install apps; change security settings; share private info; financial; ADB/system; credential entry. 
- **Android:** **Keystore**; encrypted storage; **no secret in logs**; provider keys **server-side** in Cloud Gateway; **runtime permissions**; **approval UI**; **notification-listener/accessibility consent**; **read-only vs writable**. 
- **Prompt-injection:** sandbox tools; separate **trusted instructions** vs **untrusted observation**; output filtering; **no secret exfiltration**; **rate limits**. (OpenClaw `turn-taint`,`net-policy`,`tool-call-repair` reference [V]; **not sufficient alone**.) 
- **Reference note:** OpenClaw **not** multi-tenant [V]. **Failure:** **deny by default**; **fail closed**; **stop**; **rollback**; **report**.

### 12. Gravity Cloud Gateway
- **Responsibility:** **provider abstraction**; **model routing**; **automatic model selection**; **fallback**; **cost optimization**; **secret/key management**; **auth**; **rate-limit**; **retries**; **streaming**; **prompt assembly**; **telemetry**; **cloud vs local** (Ollama optional); **custom OpenAI-compatible endpoints**. 
- **Boundary:** phone never holds provider secrets (or holds only scoped, revocable keys; prefer server-side). **No secret leakage.** 
- **Models:** **vision-capable** + **tool-calling-reliable** + **reasoning**; **route** by task/stakes/cost/latency. **See D5.** 
- **Depends on:** nothing upward. **Failure:** **retry w/ backoff**; **provider fallback chain**; **local fallback (Ollama) if configured**; **degrade gracefully**; **never fabricate**.

### 13. Gravity Android Runtime
- **Responsibility:** Android-native execution; **AccessibilityService**; **screenshots**; **UI hierarchy**; **gestures**; **intents/activities**; **notifications**; **foreground service**; **permissions**; **Keystore**; **on-device lightweight execution**; **resource/RAM awareness**; **background rules**; **ARM64**; **Compose UI**. 
- **Boundary:** device adapters; implements **Gravity Actions** on Android. 
- **Targets:** **minSdk** chosen for OPPO A38 (OpenClaw uses 31; Mobilerun portal 26) [V]; **compile/target latest**. **No local GPU.** 
- **Failure:** **permission re-check**; **re-observe**; **respect OEM battery killers** (OPPO!); **checkpoint**; **graceful degrade**; **user notification**. 
- **OPPO A38 specifics:** aggressive OEM background killing; **battery optimization**; **accessibility reliability varies by app**; **no local LLM**; **memory pressure**. **[assumption; verify on device UV.]**

### 14. Gravity Observability
- **Responsibility:** **logs**; **tracing**; **audit**; **metrics**; **replay**; **trajectory**; **debugging**; **error reporting**; **cost/usage**; **emergency review**. 
- **Boundary:** emits events; doesn't affect execution. 
- **Reference:** OpenClaw `src/audit`,`agent-event-audit` [V]; Mobilerun OpenTelemetry/Phoenix/Langfuse [V]; OpenJarvis `telemetry`/`traces` [V]. 
- **Failure:** **redact secrets**; **sample**; **offline buffer**; **don't break agent on telemetry failure**.

---

## 2. Communication & data flow

- **Single internal event schema (`Gravity Protocol`).** All modules emit/consume typed events: `Goal`, `Plan`, `Step`, `Observation`(`ScreenState`,`ToolResult`), `Action`, `ApprovalRequest/Response`, `MemoryWrite`, `Checkpoint`, `Error`, `Stop`, `Audit`. 
- **Core** is the bus/supervisor; modules don't reach sideways; **Guard** is an inline interceptor on **every** tool/high-risk path. 
- **Sync vs async:** reasoning/tool calls async; **checkpoints** persisted before/after each step; **events** stream to UI + Observability. 
- **On-device vs cloud boundary:** Core/Runtime/Scheduler/Guard + light Memory + capture are on phone; Brain reasoning + heavy Vision + optional memory service + Skills (MCP) + model routing are **cloud via Gravity Cloud Gateway**; **Guard enforces what may leave the device** (privacy). 
- **Kotlin ↔ cloud:** Android app ↔ Gateway (gateway protocol, TLS, pairing); Gateway ↔ model providers; **MCP** for tools.

### End-to-end flow (one objective)
```
User (voice/text/share) 
  → Core.createTask(Goal) 
  → Guard.sanitize + policy 
  → Memory.recall(context) 
  → Planner.decompose → Plan (with verification + checkpoints) 
  → loop { 
       Brain.decide (ModelRouter via CloudGateway) 
       → if need observe: Vision.captureAndGround → ScreenState 
       → Guard.check(action, riskTier) 
            → LOW: proceed+audit 
            → HIGH: Approval UI → user approve/deny 
       → Actions.execute → ActionResult 
       → Vision.verify(expected) 
       → Memory.remember(episodic) 
       → Checkpoint 
       → replan if needed 
       → MultiAgent.delegate if helpful 
    } 
  → Verifier.confirm(success criteria) 
  → Learning.update (preferences/procedural) 
  → Observability.emit + audit 
  → User report (+ emergency-stop always available)
```

---

## 3. Failure handling (cross-cutting)

- **Retry w/ backoff** + **re-observe** + **re-ground** + **alternate strategy** before asking user. 
- **Bounded**: max steps, max time, max cost, max retries; **execution limits** in Guard. 
- **Checkpoint + resume**; **idempotent**; **rollback where possible**; **emergency stop**. 
- **Verifier** confirms; **never report "done" without evidence** (honesty). 
- **Fail closed** on security; **no silent partial**; **surface** what happened/failed; **human escalation**. 
- **Prompt-injection**: untrusted data can't trigger tools; high-risk always approval. 
- **Android**: permission loss, app changes, dialogs, crashes, process death, background kill → re-check + reschedule + notify. 
- **Model**: provider error/timeout/rate-limit → retry → **fallback provider** → **local (Ollama) if configured** → **ask user**; **never hallucinate success**.

---

## 4. Mapping to verified references (not reinventing everything)

- **Gravity Core + agent-loop + recovery:** OpenClaw `agent-core` [V] / LangGraph checkpointing [V]. 
- **Gravity Android Runtime + Actions:** OpenClaw Android `node` [V] + Mobilerun `MobileAgent`+portal [V] + Mobile-Agent/MobiAgent Android [V]. 
- **Gravity Vision:** Mobile-Agent **GUI-Owl-1.5** [C] + Open-AutoGLM **AutoGLM-9B** [C] + MobiAgent **MobiMind** [C] + **OmniParser** [V component] + Android accessibility + screenshot. 
- **Gravity Memory:** OpenClaw `memory-*` [V] + **mem0** [V] + **Graphiti** [V] + **Letta** [V] + **Cognee** [V]; **app cards** [V]. 
- **Gravity Multi-Agent:** OpenClaw subagents/A2A [V] + **MobiAgent** Planner/Decider/Grounder/Reflector [C] + **AgentScope** [V] + LangGraph subgraphs [V]. 
- **Gravity Skills:** **MCP** + **Skills** + OpenClaw `plugin-sdk`/`skill-workshop` [V] + Mobilerun `tool_registry`/`app_cards` [V] + **mobile-mcp** [V]. 
- **Gravity Scheduler:** OpenClaw `src/cron` [V] + Android WorkManager/FGS/FCM; **ClawMate** reference [C]. 
- **Gravity Guard:** OpenClaw audit/approvals/taint/net-policy/sandbox [V] **+** Open-AutoGLM sensitive-op confirmation/takeover [V] **+** Gravity policy; **not** relying on OpenClaw multi-tenant claims. 
- **Gravity Cloud Gateway:** OpenClaw `clawrouter`/`model-catalog`/provider exts [V] + OpenAI-compatible + Ollama; **D5**. 

---

## 5. Android-specific design (OPPO A38)

- **Kotlin + Jetpack Compose**; native; **minSdk** chosen (31 aligns OpenClaw [V]; device Android-12 baseline **[UV verify]**). 
- **ARM64.** **No local GPU/no mandatory local LLM.** **Cloud reasoning + cloud vision.** 
- **AccessibilityService** for hierarchy + actions; **screenshot** (`MediaProjection`/accessibility) ; **notification listener**; **Foreground Service**; **WorkManager**; **Keystore**; **Room/SQLite**; **Coil** images minimal. 
- **RAM discipline:** stream screenshots; downscale; don't hold history in RAM; **cloud offload**; **GC-friendly**; **no on-device model weights**. 
- **Battery/network:** batch; push; **respect Doze**; **WiFi/cellular awareness**; **retry on connectivity**. 
- **OPPO OEM:** request **battery-optimization exemption**; **autostart**; **lock app in recents**; **document** OPPO restrictions; **[assumption UV].** 
- **Security:** **approval UI**; **no secret in logs**; **Keystore**; **minimal permissions**; **revoke**.

---

## 6. What is *not* a module (explicit non-goals)

- Not a chatbot. Not on-device LLM. Not multi-tenant SaaS. Not silent high-risk autonomy. Not storing secrets in plaintext. Not guaranteeing every app can be automated (app defenses vary). 
- Reference ≠ shipped: borrow verified patterns; **implement Gravity Guard + Android-correct scheduling + memory ourselves**; don't assume OpenClaw/Mobilerun multi-tenant safety. 

## 7. Foundation mapping (see D6)

Fork **OpenClaw** (MIT); add **Gravity Android Runtime** (own Kotlin or reuse OpenClaw apps/android); **Mobilerun as executor service** (MIT core; **AGPL portal → own accessibility app or ADB** to stay permissive); **cloud VLM** (D5); **memory pluggable**; **MCP+Skills**. **Do not** fork a second agent brain. (D6/D8.)
