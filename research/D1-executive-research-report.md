# Document 1 — Executive Research Report

**Product:** HMX GravityAgent — Next-Generation Autonomous Personal AI Operating Agent
**Target platform:** Android-first (OPPO A38, MediaTek Helio G85, limited RAM), future cross-platform
**Dev preference:** Kotlin, Jetpack Compose, native Android, cloud AI reasoning, lightweight on-device execution, GitHub CI/CD
**Research date:** 2026-11-28 (environment clock; "current as of research date")
**Mode:** Research only. No implementation started. No repository modified, no commits, no branches.

---

## 1. Research scope

This report answers one question: *what is the strongest practical open-source technological foundation for building HMX GravityAgent?* It covers, per the brief:

- **A. Autonomous agent frameworks** — goal-oriented, long-horizon, hierarchical planning, self-reflection/self-correction, tool use, workflow engines, persistent agents, memory-driven agents, multi-agent orchestration, dynamic agent creation, delegation, checkpointing, adaptive planning, failure recovery, autonomous workflow generation. (§A, §C)
- **B. Android autonomous agents** — Android GUI agents, smartphone agents, accessibility automation, ADB automation, screenshot/visual agents, computer-use, cross-app automation, native personal assistants, on-device agents, mobile-OS interaction frameworks; explicitly evaluating the named projects (MobiAgent, Mobile-Agent, Open-AutoGLM, MobileUse, Mobilerun, DroidRun, Open-Jarvis) and independently discovered ones. (§B)
- **C. Advanced agent architectures** — Planner–Executor–Verifier, hierarchical, supervisor/worker, collaboration, dynamic creation, persistent execution; separating *implemented* from *research-only*. (§C)
- **D. Advanced memory** — long-term persistent, episodic, semantic, procedural, personal knowledge graphs, vector DBs, consolidation, experience replay, preference learning, retrieval, workflow improvement; Android-feasible. (§D)
- **E. Computer use / visual intelligence** — screenshot understanding, GUI element detection, OCR, accessibility-tree extraction, visual grounding, coordinate interaction, UI-hierarchy analysis, multimodal reasoning, visual verification, dynamic UI adaptation; visual-only vs accessibility. (§E)
- **F. Agent skills & tool ecosystems** — MCP, Agent Skills, plugins, tool registries, function calling, browser automation, filesystem, shell, GitHub, APIs, dynamic discovery, secure execution. (§F)
- **G. Proactive & persistent intelligence** — background agents, event triggers, scheduling, notification understanding, context-aware assistance, proactive recommendations, goal monitoring, persistent state, user-approved autonomous execution; Android background-execution realities. (§G)
- **H. AI model infrastructure** — Gemini, OpenAI, Claude, DeepSeek, Qwen, NVIDIA Nemotron, Mistral, Groq, OpenRouter, Ollama, custom OpenAI-compatible; routing, auto-selection, vision, tool-calling reliability, reasoning, cost, cloud vs local, fallback, provider abstraction. (§H)
- **Security & autonomy** — permission isolation, tool access control, approval, prompt-injection defense, malicious-webpage defense, secrets, API-key protection, privacy, audit logs, execution limits, emergency stop, recovery; low- vs high-risk action taxonomy. (§7)
- **Android hardware compatibility** — OPPO A38 realities. (§6)
- **Benchmarks** — AndroidWorld, AndroidLab, OSWorld, BrowserGym, WebArena, GAIA, AppAgent, mobile-GUI, long-horizon; published vs independent vs repo-claimed vs my own source observations. (§9 in D3 / D8)
- **Final selection** — three winners + overall winner + integration strategy + roadmap + engineering verdict. (D1 §10, D2–D8)

---

## 2. Discovery methodology (what I actually did, and what I could not)

**Verification tiers used throughout.** Every claim is tagged implicitly:

- **[V] Verified:** read in the repo's source at a cloned revision, read official docs/README/license, read CI workflows, or returned by the GitHub API / arXiv API. Direct links given.
- **[C] Repository claim:** stated in the project's own README/docs/paper-link but **not** independently reproduced (e.g., benchmark numbers, "SOTA", production-readiness). Not treated as fact.
- **[UV] Unverified:** could not confirm with available tools; explicitly flagged, not invented.

**Sources searched.** The brief lists 15 discovery sources. Honest status in *this* environment:

| Source | Status |
|---|---|
| GitHub repositories | **Used.** Unauthenticated GitHub REST API `search/repositories`, `api.github.com/repos/...`, `raw.githubusercontent.com`. (60 req/hr cap respected.) |
| GitHub trending/topic pages | **Partial.** Not scraped as HTML; recency surfaced via `sort=stars` + `pushed_at`. Trending not relied upon. |
| GitHub organizations | **Used** (e.g., `openclaw`, `droidrun`, `X-PLUG`, `zai-org`, `IPADS-SAI`, `MadeAgents`, `microsoft`, `google`, `openai`, `huggingface`, `mem0ai`, `getzep`, `letta-ai`, `langchain-ai`, `OpenHands`, `agentscope-ai`, `crewAIInc`, `FoundationAgents`, `TencentQQGYLab`, `bytedance`, `mobile-next`, `topoteretes`, `browser-use`, `google-research`, `open-jarvis`). |
| Research papers / arXiv | **Used.** arXiv export API verified titles/authors/abstracts (e.g., MobileUse 2507.16853, MobiAgent 2509.00531, MobiMem 2512.15784, GUI-Owl-1.5 2602.16855, OpenJarvis 2605.17172, Mobile-Agent-v3.5 2602.16855). Numbers inside papers are **paper claims**, not re-run. |
| Hugging Face | **Partial.** Model links captured from repo READMEs (GUI-Owl-1.5, AutoGLM-Phone-9B, MobiMind, ColorGUI-32B, UI-TARS). Weights/licenses on HF **not** independently downloaded/inspected. **[UV]** model card licenses. |
| Papers with Code | **Not reachable** in this environment. Benchmark tables cross-checked against repos + arXiv only. |
| Official project documentation | **Used** where in-repo (`docs/`, `README`, `SECURITY.md`, `VISION.md`, `AGENTS.md`) and linked external docs URLs. External doc sites not fully crawled. |
| Technical blogs from research labs | **Not systematically crawled.** Relied on primary repos + papers. |
| Open-source AI communities / Reddit / developer discussions | **Not accessible** here. Community sentiment **not** used as evidence. |
| Benchmark repositories | **Used.** `google-research/android_world`, `THUDM/Android-Lab`, `IPADS-SAI/MobiFlow` (in MobiAgent), plus repo-shipped eval harnesses. |
| Android automation projects | **Used** (see §B list). |
| Computer-use agent projects | **Used** (`browser-use`, `microsoft/OmniParser`, `cua-computer`, UI-TARS, `mobile-next/mobile-mcp`, Mobile-Agent). |

**The brief's `websearch` tool is non-functional here** (returns HTTP 402 in every call). Discovery therefore used the GitHub Search API + `curl` + arXiv API + reading cloned source. This is stated for honesty; it does not change conclusions, but it means I could not scrape Reddit/forum sentiment or Papers-with-Code leaderboards.

**Source-code audit method.** Shallow `git clone --depth 1` into `/tmp/opencode` (outside the workspace; **nothing in any repo is modified**; no commits/branches created). Inspected repo tree, languages, build files, license, `.github/workflows`, agent-loop source, planner/executor/verifier, memory, Android integration, security. **I did not build or run test suites** (no full toolchain/emulator guaranteed); test presence and CI configs are inspected, not executed. "Tests" counts in D3 are approximate file counts, not pass results. **[UV] build health** unless CI config clearly indicates it.

**Search terms used** (combined, not single-query), spanning the brief's examples plus more: `autonomous android agent accessibility`, `mobile GUI agent visual grounding`, `android AI agent adb`, `personal AI assistant open source`, `Mobile-Agent`, `DroidRun`, `Mobilerun`, `Open-AutoGLM/AutoGLM`, `MobiAgent`, `MobileUse`, `Open-Jarvis`, `OpenClaw/clawdbot/moltbot`, `LangGraph`, `CrewAI`, `microsoft/autogen`, `microsoft/semantic-kernel`, `OpenHands`, `SWE-agent`, `AgentScope`, `MetaGPT`, `mem0`, `Graphiti Zep`, `letta`, `cognee`, `browser-use`, `OmniParser`, `AppAgent`, `UI-TARS`, `AndroidWorld`, `AndroidLab`, `google/adk-python`, `openai-agents-python`, `huggingface/smolagents`, `mobile-mcp`, `microsoft/CUAWright`, plus concepts: `persistent memory autonomous agent`, `multi-agent computer use`, `proactive personal AI assistant`, `agentic workflow recovery`, `self-improving multi-agent system`, `personal AI operating system`, `autonomous task execution framework`, `visual GUI grounding mobile agents`, `event-triggered background agent`. **[Note]** SWE-agent/SWE-bench and OpenHands are *software-engineering* agents; included for architecture, scored low on Android.

---

## 3. Major discoveries

1. **The landscape split into three real layers, not one.**
   - **Agent brains / orchestration** (not Android): LangGraph, AutoGen, CrewAI, MetaGPT, AgentScope, Semantic Kernel, Google ADK, OpenAI Agents SDK, smolagents, OpenHands, OpenClaw's `agent-core`.
   - **Android device-control** (not general reasoning): Mobilerun/DroidRun, Mobile-Agent, Open-AutoGLM, MobiAgent, mobile-use, AppAgent, UI-TARS, mobile-mcp, OpenClaw Android node.
   - **Memory engines** (not full agents): mem0, Letta, Zep/Graphiti, Cognee.
   The strongest *product* is a composition; no single repo is best at all three. (Drives OVERALL WINNER.)

2. **A complete "personal AI operating agent" now exists as open source: OpenClaw.** `openclaw/openclaw` (MIT, TypeScript, ~395k★ [C], pushed 2026-11-28 [V]). Self-hosted **Gateway** + **native Kotlin/Compose Android app** (`apps/android`, compileSdk 37 / minSdk 31 / targetSdk 36 [V]), 198 extensions [V], agent-loop with tool execution + repetition guard + turn-taint [V], `src/cron` scheduling [V], `src/mcp` [V], memory extensions `memory-core`/`memory-lancedb`/`active-memory`/`memory-wiki` [V], subagents/multi-agent [V per VISION], provider extensions incl. Anthropic/OpenAI/Google/DeepSeek/Groq/Mistral/NVIDIA/Ollama/OpenRouter/Qwen + `clawrouter` routing [V], `src/audit` [V], approvals + pairing [V per README]. **Honest caveat (§11):** it is a TypeScript *platform*, not a Kotlin library; its own `SECURITY.md` says it is **local-first infrastructure for trusted operators, not a shared multi-tenant boundary**, and prompt-injection-only chains are "usually not security vulnerabilities under this model" [V]; Android device-control is a **companion node**, not a proven standalone cross-app GUI auto-pilot equal to Mobilerun [V inspection + honest inference].

3. **Android device-control matured into reusable libraries.** **Mobilerun/DroidRun** (formerly DroidRun; `droidrun/mobilerun`, MIT, Python, ~10k★ [V]) runs the agent on host/cloud and drives Android+iOS via ADB + **accessibility tree + screenshots**, **Manager+Executor** (+FastAgent), `tool_registry`, app-cards, credentials, MCP, multi-LLM, tracing; companion on-device app `droidrun/mobilerun-portal` (**AGPL-3.0-or-later** [V], Kotlin, minSdk 26 [V]); repo claims 91.4% benchmark [C, unverified]. **Mobile-Agent v3.5** (MIT, Python, `X-PLUG/MobileAgent`) ships **GUI-Owl-1.5** (2B/4B/8B/32B/235B, Qwen3-VL-based) + AndroidWorld/OSWorld harnesses; repo+paper claim SOTA [C]. **Open-AutoGLM** (Apache-2.0, Python, `zai-org/Open-AutoGLM`) = PhoneAgent on **AutoGLM-Phone-9B** (9B VLM, OpenAI-compatible endpoint, default localhost vLLM [V]), ADB, sensitive-op confirmation + manual takeover + `Take_over` [V]; **no tests** [V]; **"research/learning only"** disclaimer [V]. **MobiAgent** (Apache-2.0, `IPADS-SAI/MobiAgent`) = research system: **MobiMind** (incl. 2B W8A8 + 4B on-device [C]), **AgentRR** acceleration, **MobiFlow** benchmark, **MobiMem** memory [V], Android app + `phone_runner` on-device [V], pure on-device inference claim [C]. **mobile-use / MobileUse** (MIT, `MadeAgents/mobile-use`) = hierarchical-reflection + proactive-exploration multi-agent; AndroidWorld + AndroidLab; screenshot-only 75% AndroidWorld claim [C]; NeurIPS'25 [C]; **ColorGUI-32B** [C]. 

4. **Visual grounding models are separable from the agent loop.** GUI-Owl-1.5 (Qwen3-VL), AutoGLM-Phone-9B, MobiMind, ColorGUI-32B, UI-TARS, **OmniParser** (`microsoft/OmniParser`, **CC-BY-4.0** [V], screen-parsing → structured elements). Since HMX runs cloud reasoning + lightweight on-device, the right split is **host agent + cloud VLM + on-device screenshot/accessibility capture + action execution**, not on-device 9B/32B inference on a Helio G85.

5. **Accessibility-tree vs screenshot is not either/or; best systems fuse both.** Mobilerun ("accessibility trees with screenshots" [V]), Mobile-Agent (visual), OpenClaw (screen + node info), mobile-use (screenshot-only ranked, but hierarchical), OmniParser (parse screenshot). On Android, **AccessibilityService + screenshot + (where available) UI hierarchy** is the most robust; pure-visual is a fallback. On OPPO A38, accessibility is the cheapest reliable signal.

6. **Memory is a pluggable engine, and it's separable.** mem0 (Apache-2.0; semantic+episodic; vector + optional graph; Python+TS; server), Letta/MemGPT (Apache-2.0; self-editing memory blocks; agent runtime), **Zep Graphiti** (Apache-2.0; **temporal knowledge graph**, episodic + semantic + community, bi-temporal edges), Cognee (Apache-2.0; graph+vector "memory for AI"; ECL pipeline). OpenClaw ships its own `memory-*`. **No verified Android-embedded, offline, tiny-RAM memory engine**; realistic Android pattern = lightweight on-device SQLite/Room index + sync to a cloud/self-host memory service. **[UV]** exact on-device footprint.

7. **MCP + Skills + plugins are the dominant extensibility standard.** `modelcontextprotocol`, OpenClaw `src/mcp` + `mcp-relay` + `mcp-events`, `mobile-mcp`, `mem0` MCP, `mcp-memory-service`, "Agent Skills" (`anthropics/skills`, `openclaw skill-workshop`, `letta-ai/skills`, `custodian-skills`). Tool registries (`tool_registry`, `tool-call-repair`, `app_cards`) and **dynamic discovery** present. Secure execution varies; see §7.

8. **Proactive/persistent execution exists but Android restricts it.** OpenClaw `src/cron` + automations [V]; MobiAgent **ClawMate proactive on-device** [C]; "scheduled tasks, event triggers, notification understanding" claims. **Reality check (§G):** Android kills background work; robust proactive agents need **Foreground Service + WorkManager/JobScheduler + expedited work + push/FCM + exact-alarm permission (restricted) + battery-optimization exemption + user-approved scopes**. Verified support in OpenClaw (`DeviceNotificationListenerService`, `NotificationsHandler`, `MotionHandler`, cron) [V]; verified Android-policy compliance **not** provable from source alone. **[UV/assumption]**

9. **Model-router layer is real.** OpenClaw `clawrouter` + `model-catalog-core` + provider extensions [V]; Mobilerun per-agent provider + OpenAI-compatible [V]; Open-AutoGLM OpenAI-compatible `base_url` [V]; mobile-use multi-VLM [V]; UI-TARS serve-and-point [V]. No repo ships a *cost/latency-optimizing auto-router with measured fallback benchmarks* that I could verify end-to-end. **[UV]**

10. **Security is uneven.** Strong in OpenClaw (audit, approvals, pairing, turn-taint, net-policy, `SECURITY.md`, `cua-computer` gating) [V] **but** explicitly **not a multi-tenant boundary** [V]. Mobilerun has `credential_manager` + `deviceauth` + trajectory; **portal AGPL**. Open-AutoGLM has sensitive-op confirmation + manual takeover **but no code-level sandbox** and **no tests**; ADB itself is a root-equivalent-ish trust boundary on a debuggable device. **Prompt-injection defense is partial everywhere**; malicious-webpage/screen injection is a *model-level* risk, not solved in OSS. **[honest assessment]**

---

## 4. Top candidates (shortlist after broad discovery; not yet final scoring — see D2)

**Tier 1 — complete agents / platforms:** OpenClaw; OpenJarvis; LangGraph(+Letta/mem0); AutoGen; CrewAI; MetaGPT; AgentScope; OpenHands; Semantic Kernel; Google ADK; OpenAI Agents SDK.
**Tier 1 — Android device control:** Mobilerun/DroidRun; Mobile-Agent v3.5; Open-AutoGLM; MobiAgent; mobile-use; AppAgent; UI-TARS; mobile-mcp; OpenClaw Android node.
**Tier 1 — memory:** mem0; Letta; Zep Graphiti; Cognee.
**Tier 2 — vision:** OmniParser; GUI-Owl-1.5; AutoGLM-Phone-9B; MobiMind; ColorGUI-32B; UI-TARS.
**Benchmarks (not products):** AndroidWorld; AndroidLab; MobiFlow; OSWorld; BrowserGym; WebArena; GAIA.

Full scored matrix with ≥15 serious candidates: **D2**. Evidence-backed top-5 deep audit: **D3**.

---

## 5. Recommended shape for HMX (forward reference; full proposal in D4)

**Fork `openclaw/openclaw` (MIT)** as the product shell + Gateway + native Kotlin/Compose Android app; **add a Mobilerun-style Android executor** *or* build the Gravity Android Runtime on OpenClaw's existing node API; **call cloud VLMs** (GUI-Owl-1.5 / AutoGLM-Phone-9B / Qwen3-VL-class / Gemini / Claude / OpenAI) through a **Gravity Cloud Gateway** with routing + fallback; **plug a memory engine** (start with OpenClaw `memory-*`, add Graphiti/mem0 later); **use MCP + Skills**; **do NOT** put a 9B/32B VLM on the OPPO A38. Detail + why-not-fork-Mobilerun-inside in **D6**.

---

## 6. Android hardware reality (OPPO A38)

- **Device:** OPPO A38, **MediaTek Helio G85**, **ARMv8.2-A 64-bit (ARM64)**, limited RAM, no practical local LLM, constrained storage/battery. Exact RAM/Android-version **not verified on a physical unit here [UV]**; public listings suggest Android 12 baseline + 4–6 GB RAM, but **confirm on device**. User states limited RAM; we honor "no practical local on-device LLM."
- **Implication:** heavy reasoning + vision in **cloud**; on-device = UI capture, accessibility read, action execution, lightweight SQLite memory, scheduling glue. On-device 2B/4B models (MobiAgent MobiMind-2B W8A8 [C]) are *possible on some devices* but **not recommended as mandatory runtime on OPPO A38**; keep as optional.
- **OpenClaw Android** requires **minSdk 31 (Android 12)** [V]; OPPO A38 Android 12 baseline can meet it **if not downgraded** [assumption]; device can't exceed its OS. **Mobilerun-portal** minSdk 26 [V]. **No local GPU.**
- **Android restrictions** (see §8): background execution, accessibility-service requirements, foreground-service types, notification listener, exact-alarm, battery optimization, ADB-over-WiFi trust, SMS/telephony gating. (D4 §G + D5.)

---

## 7. Security & autonomy verdict

**Two-tier action model is mandatory** (matches brief + OpenClaw/Mobilerun/Open-AutoGLM partial support):

- **LOW-RISK (auto w/ logging):** read info; open apps; search; plan; draft. (+ screenshot/accessibility read.)
- **HIGHER-RISK (explicit user approval, every time, scoped, revocable):** sending messages; purchases; deleting; installing apps; changing security settings; sharing private data; financial; ADB-level system actions; credential entry. 

**Guardrails to implement in Gravity Guard (D4):** permission isolation; least-privilege tool scopes; per-action approval; **prompt-injection & malicious-screen/webpage defense** (treat all screen/web text as untrusted data, never as instructions; sandboxed tools; no secret exfiltration); secret management (Keystore; never log keys; provider keys server-side); local privacy; **audit log**; execution limits (max steps/time/cost); **emergency stop**; checkpoint + rollback-where-possible; human-in-the-loop `Take_over`. **No OSS foundation makes you safe by itself**; OpenClaw is explicit that it's not a multi-tenant boundary. **[honest]**

---

## 8. Research-quality statement (strict compliance)

- ✅ Current as of 2026-11-28. Direct source links. Official docs + GitHub source files cited. Primary sources preferred.
- ✅ Actual implementations inspected in shallow clones; architecture/execution/memory/orchestration/Android/security/build/test/CI checked.
- ✅ Licenses verified from `LICENSE` + GitHub `license.spdx_id`. **Corrections found:** `microsoft/autogen` = **CC-BY-4.0** (not MIT); `microsoft/OmniParser` = **CC-BY-4.0**; `droidrun/mobilerun-portal` = **AGPL-3.0-or-later**; `firerpa/lamda`=MIT but separate; **model weights have separate licenses [UV]**.
- ✅ Maintenance verified via `pushed_at`, releases where seen, CI presence. Open issues count **[UV]** (not pulled; rate-limit honesty) unless stated.
- ✅ Facts separated from assumptions; **unverified marked UV**; **repo/paper claims marked C**; **not building/testing** stated.
- ❌ No fabricated features, scores, benchmarks, or repo details. No reliance on stars. No newest/oldest bias. No demo-as-production. No `websearch` (402) faked.
- ✅ **No implementation started; no repo modified; no commits/branches.**

---

## 9. Honest limitations of this research

- **Cannot execute.** I did not build apps, run emulators, run AndroidWorld/AndroidLab, or run test suites. Build health inferred from CI config + source hygiene, not green runs. **[UV]**
- **Benchmarks not re-run.** Numbers cited are **paper claims [C]** or **repo claims [C]**; conditions differ; **never compare across conditions** (D3 §9 / D8). **[UV independent]**
- **Model/provider facts time-sensitive.** Pricing, model names, context windows, tool-calling reliability, rate limits **change**; verify live. I mark provider comparison as **evidence-from-repos + labeled assumptions**, not live measurements. **[UV]**
- **Model weights not inspected.** HF model-card licenses, sizes, quantization footprints **[UV]**.
- **`websearch`, Papers-with-Code, Reddit, community forums unreachable** (402 / no access). 
- **OPPO A38 not physically tested.** Specs/behavior assumptions flagged. **[UV]**
- **Open issues counts, latest releases** not exhaustively pulled (rate limit). **[UV]**
- **OpenClaw scale** (~67k files, 198 extensions) makes full audit infeasible here; I audited agent-core + Android node + security + memory + cron + mcp surfaces and sampled extensions; **[partial]**.
- **Research-paper claims** (GUI-Owl-1.5 SOTA, MobiAgent, MobileUse, ColorAgent, OpenJarvis) are **[C]**; only abstracts/titles verified via arXiv, not results re-derived.

---

## 10. The three winners + overall (full reasoning in D8)

- **WINNER A — BEST EXISTING COMPLETE AGENT:** **`openclaw/openclaw`** (MIT, TypeScript + native Kotlin/Compose Android). Runner-up: `open-jarvis/OpenJarvis`. (D8 Q1)
- **WINNER B — BEST ANDROID DEVICE-CONTROL FOUNDATION:** **`droidrun/mobilerun` (+ `droidrun/mobilerun-portal`)**, **MIT core / AGPL-3.0-or-later portal**, Python; **license-aware**; runner-ups `X-PLUG/MobileAgent`, `IPADS-SAI/MobiAgent`, `MadeAgents/mobile-use`, `mobile-next/mobile-mcp`. (D8 Q5 + Q2)
- **WINNER C — BEST ADVANCED AGENT BRAIN:** **OpenClaw `agent-core`+Gateway *or* `langchain-ai/langgraph`** as orchestration engine + **memory plug-ins (`mem0`/`getzep/graphiti`/`letta`)** + **multi-agent patterns (`agentscope-ai/agentscope` reference)**; research-backed Android brain reference **`IPADS-SAI/MobiAgent`**. (D8 Q3/Q4)
- **OVERALL WINNER — BEST FOUNDATION FOR HMX GRAVITYAGENT:** **Combine, don't over-combine. Fork OpenClaw (MIT); add Mobilerun as a separate Android-execution service OR implement Gravity Android Runtime on OpenClaw's node API; cloud VLM via Gravity Cloud Gateway; pluggable memory; MCP+Skills.** Not a single repo. Clean module boundaries (D4). (D8 Q7–Q10)

---

## Appendix A — Verified clone revisions (research snapshots, unmodified)

Shallow clones in `/tmp/opencode/work` (not in workspace, not modified): `openclaw`, `mobilerun`, `mobilerun-portal`, `MobileAgent`, `Open-AutoGLM`, `MobiAgent`, `mobile-use`, `langgraph`, `mem0`, `OpenJarvis`. Source statements cite these; upstream may have moved. No files changed.

## Appendix B — Key verified source paths

- OpenClaw: `packages/agent-core/src/agent-loop*.ts`, `tool-*.ts`, `repetition-guard.ts`, `turn-taint.ts`, `tool-call-repair` (pkg), `src/{agents,cron,mcp,memory,audit,gateway,node-host,pairing,net-policy}`, `extensions/{memory-core,memory-lancedb,active-memory,memory-wiki,clawrouter,mcp-relay,mcp-events,cua-computer,a2a,skill-workshop}`, `apps/android/app/src/main/java/ai/openclaw/app/{node,systemagent,gateway,voice}`, `apps/android/build.gradle.kts`, `SECURITY.md`, `VISION.md`, `apps/android/README.md`.
- Mobilerun: `mobilerun/agent/droid/droid_agent.py`, `agent/{manager,executor,fast_agent}`, `agent/tool_registry.py`, `tools/`, `mcp/`, `app_cards/`, `credential_manager/`, `mobilerun-portal/app/...`.
- Mobile-Agent: `Mobile-Agent-v3.5/`, `Mobile-Agent-v3/`, `assets/`, `GUI-Owl-*`.
- Open-AutoGLM: `phone_agent/agent.py`, `phone_agent/{actions,adb,model}`, `ModelConfig`, `README_en.md`.
- MobiAgent: `runner/mobiagent/`, `app/`, `phone_runner/`, `profile-mem/`, `MobiFlow/`, `agent_rr/`.
- mobile-use: `mobile_use/`, `benchmark/{android_world,...}`, `docs/`.
- LangGraph: `libs/{langgraph,checkpoint,checkpoint-sqlite,checkpoint-postgres,prebuilt,sdk-py,sdk-js}`.
- mem0: `mem0/`, `mem0-ts/`, `server/`, `integrations/`.
- OpenJarvis: `src/openjarvis/{agents,memory,scheduler,mcp,skills,security,sandbox,learning,intelligence,evals,a2a,workflow,connectors}`, `rust/`.
