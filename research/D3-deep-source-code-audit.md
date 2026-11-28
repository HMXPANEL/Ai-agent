# Document 3 — Deep Source-Code Audit (Top 5 Candidates)

**Research date:** 2026-11-28. Method: shallow `git clone --depth 1` to `/tmp/opencode/work` (**unmodified**), source reading, license + `LICENSE`, build files, `.github/workflows`, test inventory. **Not built; tests not run** (stated honestly). `[V]`=read in source; `[C]`=repo/paper claim; `[UV]`=unverified.

**Top-5 selection basis:** strictly the highest **weighted scores in D2** for relevance to HMX, intersected with repos I **actually cloned and inspected**: **(1) openclaw/openclaw 8.35 · (2) IPADS-SAI/MobiAgent 7.35 · (3) droidrun/mobilerun 7.30 · (4) MadeAgents/mobile-use 6.95 · (5) X-PLUG/MobileAgent 6.90.** `langchain-ai/langgraph` (6.70) is **just outside** top-5 numerically but is audited lightly in **Appendix C** because it is Winner C (D8); `zai-org/Open-AutoGLM` (5.75) audited lightly in **Appendix D** because it's named in the brief and is a clean reference loop. No fabrication.

For each: **repository architecture · important source directories · core execution flow · memory design · agent orchestration · Android integration · security architecture · build & deployment requirements · missing capabilities · integration difficulty.** Plus §"implemented vs partial vs planned vs external vs hardware vs not-Android" and §"build health".

---

## 1. openclaw/openclaw

**Repo:** https://github.com/openclaw/openclaw · **License:** MIT [V] · **Primary lang:** TypeScript (+Rust `crates/`, Kotlin Android, Swift iOS) · **Docs:** in-repo `docs/`,`VISION.md`,`SECURITY.md`,`AGENTS.md`,`apps/android/README.md`; https://docs.openclaw.ai [UV external].

### Repository architecture [V]
- **Monorepo.** Root `src/` (core runtime), `packages/` (`agent-core`, `ai`, `llm-core`, `gateway-*`, `memory-host-sdk`, `memory-*`, `mcp`, `net-policy`, `plugin-sdk`, `tool-call-repair`, `retry`, `acp-core`, `terminal-core`, `normalization-core`, `model-catalog-core`, `worker-runtime`, `sdk`...), `apps/` (`android`,`ios`,`macos`,`linux`,`shared`,`wear`,...), `extensions/` (**198** plugins), `crates/` (Rust), `cli-*`, `gateway-*`. ~67,855 files in working tree (depth-1) [V]. 
- **Gateway** is the control plane; clients (CLI/Android/iOS/Wear/Control UI) connect over a gateway protocol (`packages/gateway-protocol`, `gateway-client`); **nodes** (Android/iOS/macOS) are companion executors.

### Important source directories [V]
- `packages/agent-core/src/`: `agent-loop.ts`, `agent-loop-run-tools.ts`, `agent-loop-tool-execution.ts`, `agent-loop-steering.ts`, `agent.ts`, `reasoning.ts`, `repetition-guard.ts`, `assistant-repetition-guard.ts`, `tool-repeat-guard.ts`, `tool-call-outcome.ts`, `tool-execution-context.ts`, `tool-interruption.ts`, `turn-interruption.ts`, `turn-taint.ts`, `pending-message-queue.ts`, `harness/`, `llm.ts`.
- `packages/tool-call-repair/`, `packages/net-policy/`, `packages/retry/`, `packages/plugin-sdk/`.
- `src/`: `agents`, `cron`, `mcp`, `memory`, `audit`, `gateway`, `node-host`, `pairing`, `hooks`, `flows`, `commands`, `channels`, `context-engine`, `decisions`, `llm`, `model-catalog`, `model-picker`, `media-understanding`, `sandbox`, `sessions`, `secrets`(see also), `infra`, `daemon`.
- `extensions/`: `memory-core`, `memory-lancedb`, `active-memory`, `memory-wiki`, `clawrouter`, `mcp-relay`, `mcp-events`, `cua-computer`, `a2a`, `browser`, `skill-workshop`, provider exts (`anthropic`,`openai`,`google*`,`deepseek`,`groq`,`mistral`,`nvidia`,`ollama`,`openrouter`,`qwen`,`azure*`,`bedrock`,...), channels (`discord`,`slack`,...). **[V sampled]**
- `apps/android/app/src/main/java/ai/openclaw/app/`: `node`, `systemagent`, `gateway`, `chat`, `voice`, `wear`, `ui`, `i18n`. **678 Kotlin files** [V]. `node/`: `CalendarHandler`,`CameraHandler`,`CameraCaptureManager`,`ContactsHandler`,`NotificationsHandler`,`DeviceNotificationListenerService`,`LocationHandler`,`LocationCaptureManager`,`MotionHandler`,`PhotosHandler`,`SmsHandler`,`SystemHandler`,`DeviceHandler`,`InvokeDispatcher`,`AndroidPermissionSnapshot`,`NodePresenceAliveBeacon`,`NodeHostStatsReporter`. `systemagent/SystemAgentChatController.kt`.

### Core execution flow [V]
1. Client sends task → **Gateway** routes to **agent** (`src/agents`, `packages/agent-core`).
2. **`agent-loop.ts`**: model turn → **tool calls** (`agent-loop-run-tools`, `agent-loop-tool-execution`, `tool-batch-completion`, `tool-call-repair`) → **append results** → **repetition guards** → **steering/pending messages** → **turn-taint** tracking → **interruption** → repeat until done/limits.
3. **Tools** = local + **MCP** + **node-invoke** (Gateway→Android node `InvokeDispatcher`→`*Handler`→`NodeInvokeResult`).
4. **Model provider** chosen per agent; **`clawrouter`** routing; **`model-catalog`**; streaming; reasoning; `tool-call-repair`.
5. **Checkpointing/session persistence** + **cron/automations** (`src/cron`) + **subagents**. **[V presence; exact durability semantics not exhaustively traced]**
6. **Audit** (`src/audit`, `agent-event-audit`, `audit-event-store`). 

### Memory design [V presence; depth partial]
- `src/memory`, `packages/memory-host-sdk`, `extensions/memory-core`, `memory-lancedb` (vector), `active-memory`, `memory-wiki`. **`memory` + knowledge**; recall + write; **not** verified bi-temporal graph like Graphiti. **Could** plug mem0/Graphiti via MCP. **Honest:** memory architecture read at module level, not every line. 

### Agent orchestration [V]
- **Subagents / multi-agent** (`VISION` "Reliable sessions, automations, and subagents"; `src/agents`; `a2a`; `acp-core`). **Supervisor/worker + delegation** patterns possible; **dynamic creation** **[UV]** not fully traced. Planner-Executor-Verifier not a single hard-coded triple; achievable via prompts/subagents + `flows`. 

### Android integration [V]
- **Native Kotlin/Compose app** (`apps/android`); `kotlin.compose`; **compileSdk 37 / minSdk 31 / targetSdk 36**; `app/src/{main,play,thirdParty}`, Wear OS (`wear`,`wear-shared`); `build.gradle.kts`.
- **Pairing** (QR/setup code/manual; encrypted credentials); **gateway over TLS** w/ cert pinning; **read-only vs writable**; **approvals**; **session permissions**; **admin scope** for `SystemAgent`; **permissions** (mic/camera/location/notifications/contacts/SMS/calendar/photos/accessibility/notification-listener/biometric); **SMS third-party-only on supported telephony**; **foreground presence**; **host stats**. 
- **Device control:** exposes **screen**, **notifications**, **SMS**, **calendar**, **contacts**, **location**, **camera/photos**, **motion**, **system notify**, **device info**. **Not** itself a full AccessibilityService-driven tap/swipe GUI auto-pilot in the Mobilerun sense; cross-app autonomy is **model + node tools + `cua-computer`**. **[honest inference; capability names V]**
- **CI Android:** `ci-android-focused-testbox`, `android-emulator-diagnostic`, `android-release-e2e`, `android-release`, `android-store-release`, `ci-android*` [V].

### Security architecture [V + honest]
- **Local-first**; **trusted operators** (`SECURITY.md`): *not* shared multi-tenant boundary; "Anyone who can operate an agent can make it do anything that agent can do"; session ownership/visibility "not security boundaries."
- **Trust model:** prompt-injection-only chains *usually not* treated as vulnerabilities; need demonstrated boundary bypass.
- **Audit logs**, **approvals**, **pairing**, **encrypted gateway creds**, **TLS pinning**, **`net-policy`**, **`turn-taint`**, **`tool-*-guard`**, **read-only/writable**, **admin scope**, **sandbox** (`src/sandbox`), **secrets**. **Emergency stop / cancel** via `turn-interruption`,`tool-interruption`. **[V presence]**
- **Gap for HMX:** must add **Gravity Guard** policy layer + explicit **high-risk approval** + **prompt-injection hardening** on top; OpenClaw does **not** guarantee those for arbitrary tools. **[honest]**

### Build & deployment requirements [V]
- **Node.js** supported version; **pnpm**; **Gradle** (Android Studio); **Rust** toolchain for `crates/`; **Docker** (`Dockerfile`,`docker-compose`); **fly.toml**; CI **GitHub Actions**. **Self-hosted Gateway** (local or remote). **No mandatory local GPU**; cloud model providers or **Ollama** local. 
- Android: `apps/android`, Gradle sync generates localization; `minSdk31`. **[V]**

### Missing capabilities / gaps for HMX
- Not a Kotlin **library**; product must embed/run **Gateway**. 
- **Android GUI grounding** not standalone (pair with Mobilerun or build Gravity Android Runtime). 
- **Not multi-tenant secure.** **Personal-data scope** depends on user permissions. 
- Memory not proven bi-temporal graph; **no built-in model-weights**; provider keys needed. **[UV] exact memory semantics.**

### Implemented / Partial / Planned / External / Hardware / Not-Android
- **Implemented:** agent loop, tools, MCP, multi-agent, cron, memory, audit, approvals, providers, native Android node, iOS/macOS/Wear, sandbox. 
- **Partial:** Android full GUI auto-pilot; memory depth; dynamic agent creation. 
- **Planned:** per `VISION.md` ("computer use", "memory", "subagents" direction). **[C]**
- **External-service-dependent:** cloud models (or Ollama); channels (Discord/etc.); ClawHub; hosted optional. 
- **Hardware:** no local GPU required; runs on phone + gateway; **minSdk31**; resource-light app. **OPPO A38 untested [UV].**
- **Not-Android-direct:** gateway itself is server/self-host (can be same device? **[UV]** offline Android-only not proven).

### Build health (not run) 
- Massive **test** presence (~many `*.test.ts`), **Jest/Vitest**-style; **CI** extensive; **not executed here**. 

### Integration difficulty for HMX
**Medium-High.** Forking gives the most; must run/secure **Gateway**, map Gravity modules to OpenClaw hooks/extensions, decide Android node vs separate executor, add Gravity Guard. Kotlin app exists → reuse. **License MIT → safe.**

---

## 2. IPADS-SAI/MobiAgent

**Repo:** https://github.com/IPADS-SAI/MobiAgent · **License:** Apache-2.0 [V] · **Primary lang:** Python + Android (`app/`, Java/Kotlin) · **Docs:** in-repo; arXiv **2509.00531** (MobiAgent) [V title], **2512.15784** (MobiMem) [V title]; HF `IPADS-SAI` MobiMind [C]; docs `docs/`. ~1.9k★.

### Repository architecture [V + C]
- Research monorepo: `runner/mobiagent/` (+`multi_task`,`workflow`,`UI-TARS-agent`,`mobiagent`), `app/` (Android Gradle app), `phone_runner/` (`mobiagent.py`,`local_server`), `agent_rr/` (**AgentRR**), `MobiFlow/`, `profile-mem/`, `collect/`, `deployment/`, `prompts/`, `utils/`, `mobile_mobi/`, `MobiClaw`-linked [C]. **MobiMind** model family. 
- **Unified runner** multi-model [C].

### Core execution flow [C from paper/arch + V structure]
- Natural-language task → **Planner** → step → **Decider** (action) → **Grounder** (element coords) → execute on device → **Reflector** (verify/correct) → repeat; **memory** (MobiMem/profile-mem) **[C + V dirs; exact internals not fully traced]**; **AgentRR** reuses/replays prior successful sub-trajectories to accelerate [C]; **MobiFlow** evaluates. **Not** verified line-by-line like OpenClaw. 

### Memory design [V dir + C]
- **MobiMem** (`profile-mem/`, paper) + **procedural/trajectory reuse via AgentRR** + app/profile memory **[C]**; not a generic pluggable engine; **on-device** variant. 

### Agent orchestration [C + V]
- **Multi-agent (Planner/Decider/Grounder/Reflector)**; **multi-task**; **custom workflows**; **ClawMate** proactive on-device [C]; supervisor/worker-ish. 

### Android integration [V + C]
- **Native Android `app/`** + **`phone_runner/` on-device**; **pure on-device inference** [C]; accessibility + screenshot **[C]**; **host-driven ADB** mode too; **MobiMind-1.5-2B W8A8** + **4B** + Reasoning-4B **on-device** [C]; **MobiInfer** on-device inference framework [C]; model serving for larger. **OPPO A38 not tested [UV].**

### Security architecture [UV + honest]
- **Not** as audited as OpenClaw; no verified sandbox/multi-tenant; on-device = data stays on device **[C/UV]**; approval **[UV]**; **no verified prompt-injection defense**. **Research system.**

### Build & deployment [V + UV]
- Python; `requirements*.txt`; Android Gradle (`app/`, `gradlew`); **no CI workflows** in clone [V]; **~3 test files** [V approx]; model downloads (HF/ModelScope) [C]; on-device needs quantized model + inference runtime. 

### Missing capabilities for HMX
- Not a polished production Kotlin library; research; **not** generic memory/MCP parity with OpenClaw; **no verified production security**; smaller community. 

### Implemented / Partial / Planned / External / Hardware / Not-Android
- **Implemented:** multi-agent loop, memory, on-device app, acceleration, benchmark, custom workflows. 
- **Partial:** production hardening, security, tests. 
- **Planned:** proactive ClawMate etc [C]. **External:** larger models via serving. **Hardware:** on-device 2B W8A8 *maybe* on capable phones; **not proven on OPPO A38 [UV]**; cloud-lightweight recommended. **Not-Android-direct:** host-driven mode needs Python host. 

### Build health · **Integration difficulty**
- Not run; no CI. **Medium-High**; best as **reference / research foundation** + optional on-device model, not sole production core. 

---

## 3. droidrun/mobilerun (+ droidrun/mobilerun-portal)  *(formerly DroidRun)*

**Repo:** https://github.com/droidrun/mobilerun · portal https://github.com/droidrun/mobilerun-portal · **License:** core **MIT** [V]; **portal AGPL-3.0-or-later** [V]; Cloud commercial [C] · **Primary lang:** Python + Kotlin · **Docs:** https://docs.mobilerun.ai [C], `SKILL.md`, `README`. ~10k★.

### Repository architecture [V]
- Python package `mobilerun/`: `agent`, `tools`, `mcp`, `app_cards`, `credential_manager`, `config`, `config_manager`, `cli`, `macro`, `telemetry`, `log_handlers`. `pyproject.toml`, `uv.lock`, `Dockerfile`. `tests/`, `agent-test-flows/`. 
- `agent/droid/droid_agent.py`: **`MobileAgent(llama_index.Workflow)`**. `agent/{manager,executor,fast_agent,oneflows,external,providers,common,trajectory,tool_registry}`. `tools/{driver,ui,ios,filters,formatters,helpers}`. **`mobilerun-core-local`** driver pkg. **portal/** Android app (`app/`,`docs`,`gradlew`, `minSdk26/compileSdk34/targetSdk34`).

### Core execution flow [V]
- `MobileAgent`: **reasoning=False → `FastAgent`** directly; **reasoning=True → `Manager`(planning) + `Executor`(action)** loop; `start_handler` → (manager plan → executor → handle result → ...) → `finalize`; **`send_user_message`** steering; **structured output**; **`_finalize`**; **trajectory**; **OpenTelemetry** (`Arize Phoenix`/`Langfuse`); **deadline**; **`FinalizeEvent`**; **`QueuedUserMessage`**. 
- **Error handling:** `ManagerResponseValidationError`, `DeviceDisconnectedError`, `_reap_abandoned_finalize_task`, `handle_fast_agent_result`, retries **[V presence; exact retry policy partial]**; **screenshot-only fallback** (`_force_screenshot_only_vision`); **disabled tools**. 

### Memory design
- **No general long-term memory** in core [V]; `app_cards` (per-app knowledge) + `trajectory` + `credential_manager` + `macro`. **Plug memory externally** (OpenClaw/mem0). 

### Agent orchestration [V]
- **Manager + Executor** (+FastAgent); `tool_registry`; `mcp`; `app_cards`; **external agents** (`agent/external.load_agent`); **oneflows**. Not a full personal-agent OS. 

### Android integration [V]
- **ADB** (`async_adbutils`, `adb`); `mobilerun-core-local` `AndroidDriver`/`IOSPortalHttpDriver`/`StealthDriver`/`RecordingDriver`/`VisualRemoteDriver`; `ensure_portal_ready`; **`mobilerun-portal`** Android accessibility app; **accessibility tree + screenshots**; **control backend**; **screenshot-only** mode; **iOS** too. **Agent runs on host/cloud; not inside Android app.** 

### Security architecture [V + honest]
- `credential_manager`; `deviceauth` (`/device/token`, approval); `mcp/config`; **no verified sandbox**; **ADB trust boundary**; portal **AGPL**; **prompt-injection not solved**. `sensitive` **[partial]**. 

### Build & deployment [V]
- Python `uv`/pip; `Dockerfile`; CLI; `mobilerun-portal` Gradle; CI `black`,`docker`,`publish` [V]; **`tests/` ~68** [V approx]. **No mandatory local GPU; cloud LLM.** **AGPL portal** matters for proprietary shipping. 

### Missing capabilities for HMX
- No long-term memory; no personal-agent OS; no native Kotlin product; **portal AGPL**; agent not on-device; **recovery** **[partial]**; proactive **[UV]**. 

### Implemented / Partial / Planned / External / Hardware / Not-Android
- **Implemented:** Android+iOS control, accessibility+screenshot, Manager/Executor, FastAgent, tools, MCP, app-cards, credentials, tracing, multi-LLM, recovery bits. **Partial:** memory, recovery, security. **External:** LLMs; Mobilerun Cloud. **Hardware:** no local GPU; host+device; **OPPO A38 as *controlled* device plausible [UV]; agent not on phone.** **Not-Android-direct:** Python host. 

### Build health · **Integration difficulty**
- CI present; tests; not run. **Medium.** Best as **separate Android-execution service**; **watch AGPL portal** (use MIT-core ADB path or own accessibility app to stay permissive). 

---

## 4. MadeAgents/mobile-use  *(MobileUse / ColorAgent / ColorMobileAgent)*

**Repo:** https://github.com/MadeAgents/mobile-use · **License:** MIT [V] · **Primary lang:** Python · **Docs:** `docs/`, arXiv **2507.16853** (NeurIPS'25) [V], **2510.19386** (ColorAgent) [V]; `docs/color_mobile_agent.md` [C]. ~276★.

### Repository architecture [V]
- `mobile_use/`, `benchmark/` (`android_world`, AndroidLab [C],...), `configs/`, `docs/`, `tests/`, `third_party/`, `pyproject.toml`. WebUI + Python API. 

### Core execution flow [C + V]
- Multi-agent **hierarchical reflection** + **proactive exploration**; ADB; VLM perception; act; **reflect**; recover; **long-horizon**. **[paper-claimed; internals not fully traced]**. 

### Memory design
- **No persistent long-term memory in core** [V]; hierarchical reflection state; per-task. **[UV]**

### Agent orchestration [C + V]
- Multi-agent hierarchical; not personal OS. 

### Android integration [V + C]
- ADB; screenshot; multimodal; **AndroidWorld + AndroidLab** harnesses; host-side; **not on-device**; **ColorGUI-32B** + **ColorMobileAgent** lightweight [C]; **served VLM**. 

### Security architecture [UV]
- Not audited; no verified sandbox/approval; ADB trust. 

### Build & deployment
- Python; `pyproject`; **no CI** [V]; **~9 test files** [V approx]; served VLM; no local GPU for agent. 

### Missing capabilities for HMX
- No persistent memory; no MCP parity; not on-device; production hardening; **not a complete agent.** 

### Implemented / Partial / Planned / External / Hardware / Not-Android
- **Implemented:** hierarchical reflection, proactive exploration, multi-agent, benchmarks, WebUI, ColorAgent. **Partial:** memory, security. **External:** VLM serving. **Hardware:** no on-device mandatory. **Not-Android-direct:** Python host. 

### Build health · **Integration difficulty** · Medium. Research-grade; **reference + Android-executor patterns**; **not** sole foundation.

---

## 5. X-PLUG/MobileAgent (Mobile-Agent v1/v2/v3/v3.5, PC-Agent, UI-S1, GUI-Critic-R1)

**Repo:** https://github.com/X-PLUG/MobileAgent · **License:** MIT [V] · **Primary lang:** Python · **Docs:** in-repo, Alibaba Bailian/ModelScope [C]; arXiv **2602.16855** (GUI-Owl-1.5) [V title]. ~9.4k★.

### Repository architecture [V]
- Family dirs `Mobile-Agent-v1`,`v2`,`v3`,`v3.5`,`PC-Agent`,`UI-S1`,`GUI-Critic-R1`,`assets`. v3.5: `android_world_v3.5`,`os_world_v3` (v3: `os_world_v3`,`mobile_v3`),`mobile_use`,`browser_use`,`computer_use`,`grounding_and_kb`,`cookbook`. 

### Core execution flow [C + V]
- GUI agent loop: perceive screenshot/UI → **GUI-Owl-1.5** reason → action → execute → verify; **grounding_and_kb**; **MCP/tool calling**; **long-horizon memory** [C paper]; **AndroidWorld** harness. **[not line-traced]**. 

### Memory design [C + UV]
- Model-level + `grounding_and_kb` + per-task; not a generic memory engine; long-horizon memory **[C paper]**. 

### Agent orchestration [V + C]
- Single GUI agent + harness; multi-agent comparisons; **not** a full multi-agent OS. 

### Android integration [V + C]
- ADB + screenshot/visual; **GUI-Owl-1.5 2B/4B/8B/32B/235B** (Qwen3-VL; Instruct/Thinking); **model served separately** (Bailian/ModelScope/vLLM/OpenAI-compatible); **not on-device on A38**; AndroidWorld harness. 

### Security architecture [UV]
- No verified sandbox/approval; relies on model + user; ADB. **"demos/research"** vibe; **[UV]**. 

### Build & deployment
- Python; `cookbook`; **no CI** [V]; benchmark scripts ~many [V approx]; served VLM. 

### Missing capabilities for HMX
- Not a complete agent; no persistent memory; no production security; **needs served GUI-Owl**; no native Android product. 

### Implemented / Partial / Planned / External / Hardware / Not-Android
- **Implemented:** GUI-Owl models, GUI agent, grounding, KB, AndroidWorld/OSWorld harnesses, MCP/tool calling. **Partial:** memory, recovery, security. **External:** model serving. **Hardware:** 2B *maybe* on-device but not on Helio G85 mandatory. **Not-Android-direct:** Python host + served model. 

### Build health · **Integration difficulty** · Medium-High. **Best source for Gravity Vision + model choice (GUI-Owl-1.5); not a foundation.** Model-weights license **[UV]**.

---

## Appendix C — langchain-ai/langgraph (light audit; Winner C)

**Repo:** https://github.com/langchain-ai/langgraph · **MIT** [V] · Python+TS · **Arch:** stateful graph; `StateGraph`, nodes, edges, conditional routing, subgraphs, streaming, human-in-the-loop; **`libs/checkpoint`** `BaseCheckpointSaver`, **`checkpoint-sqlite`**, **`checkpoint-postgres`**; **`libs/prebuilt`** (e.g., `create_react_agent`); `sdk-py`,`sdk-js`. **Core execution:** `graph.invoke/stream`; **checkpoint after each super-step**; resume; `interrupt()`; `Command`; retries. **Memory:** *not* built-in long-term; checkpointer = short-term thread state; pair **mem0/Letta/Graphiti**. **Orchestration:** supervisor/worker/swarm patterns; not Android. **Android (B=1).** **Security:** HITL + checkpoint; **not** Android; secrets user-managed. **Build:** `uv`, `pytest`/`vitest`, `_test.yml`,`_lint.yml`,`ci.yml`,`bench.yml` [V]; not run. **Difficulty:** **Low-Medium** as brain; needs product shell. **Not claimed deeper than light read.**

## Appendix D — zai-org/Open-AutoGLM (light audit; named in brief)

**Repo:** https://github.com/zai-org/Open-AutoGLM · **Apache-2.0** [V] · Python · **Arch:** `PhoneAgent`; `phone_agent/{actions,adb,model,device_factory,hdc,xctest}`; `ModelConfig` (OpenAI-compatible `base_url`, default `http://localhost:8000/v1`, `model_name=autoglm-phone-9b`, `api_key=EMPTY`, `max_tokens=3000`, `temperature=0`,`top_p=0.85`,`frequency_penalty=0.2`,`extra_body`) [V]; `parse_action`,`do`,`finish`; `StepResult`,`max_steps=100`,`lang`. **ADB** screenshot+input+connection+device; **remote ADB**. **Model:** **AutoGLM-Phone-9B / -Multilingual (9B)** [C]; **no on-device on A38**. **Sensitive-op confirmation + manual takeover + `Take_over` + `my_takeover`** [V]. **Memory:** none. **Orchestration:** single agent. **Security:** confirmation+takeover; **no sandbox; no tests** [V]; **research/learning only** [V]. **Build:** `requirements.txt`,`setup.py`; no CI [V]. **Difficulty:** **Low** as reference loop; not production. **Cleanest readable loop in the set.**

---

## 9. Research benchmarks — what's actually known (no invented numbers)

**Sources.** `google-research/android_world` (Apache-2.0, ~1k★, pushed 2026-11-10) [V]; `THUDM/Android-Lab` [C/UV, not cloned]; `IPADS-SAI/MobiAgent/MobiFlow` [V]; `Mobile-Agent` AndroidWorld/OSWorld harnesses [V]; `mobile-use` AndroidWorld/AndroidLab [V]; `bytedance/UI-TARS` [V]; `browser-use` web benches [C]; `OpenHands` SWE-bench [C]; `OpenJarvis` `evals`/`bench` [V]; `SWE-agent` SWE-bench [C]. **OSWorld, BrowserGym, WebArena, GAIA** [UV repos; referenced]. 

**Reported results — CLEARLY LABELED, NOT COMPARABLE across conditions.** These are **repository claims [C]** or **paper claims [C]**; **I did not run any**. Conditions (model, screenshot-only vs accessibility+screenshot, seeds, emulator vs real device, app set, step budget, eval script version) differ. **Never treat as apples-to-apples.**

| Claim | Source | Type | Conditions note |
|---|---|---|---|
| ~91.4% benchmark | droidrun/mobilerun README badge | repo claim [C] | conditions unstated |
| SOTA on 20+ GUI benches; AndroidWorld SOTA (Mobile-Agent-v3.5 / GUI-Owl-1.5) | X-PLUG README + arXiv 2602.16855 | repo+paper claim [C] | model+harness-specific |
| 75% AndroidWorld screenshot-only, ranking-first (MobileUse, 2025/09) | MadeAgents README + arXiv 2507.16853 | repo+paper claim [C] | screenshot-only; version 2025 |
| AndroidWorld/AndroidLab improvements (MobileUse v0.3.0) | repo | claim [C] | version-specific |
| MobiFlow results; MobiMind on-device | IPADS-SAI + papers 2509.00531/2512.15784 | paper claim [C] | hardware/model-specific |
| AutoGLM-Phone-9B task success | zai-org + AutoGLM papers | claim [C] | model+apps-specific |
| AppAgent benchmark | TencentQQGYLab | claim [C] | not re-run |
| **AndroidWorld official baselines** | `google-research/android_world` | **official harness; numbers in repo/papers [C/UV]** | run-yourself |
| **OSWorld / BrowserGym / WebArena / GAIA** | external | **[UV]** | **not Android; not compared** |

**My own source-code observations** (separate from any score): architecture facts above tagged **[V]**; **no benchmark I produced.** **Published research vs independent vs repo-claim vs my-observation** kept distinct per brief. **Full honest scoring rules in D2.**

---

## Integration difficulty summary (for HMX)

| Repo | License | Not-Android-direct | Needs served model | Not multi-tenant secure | **Difficulty** |
|---|---|---|---|---|---|
| OpenClaw | MIT | gateway TS | optional (Ollama) | **yes [V]** | **Med-High** (fork base; **best**) |
| MobiAgent | Apache-2.0 | host mode | 2B on-device *maybe* / larger served | **yes [UV]** | Med-High (reference) |
| Mobilerun | MIT + **AGPL portal** | Python host | cloud VLM | partial | **Medium** (executor service) |
| mobile-use | MIT | Python host | served VLM | **yes [UV]** | Medium (reference) |
| Mobile-Agent v3.5 | MIT | Python host + served model | **GUI-Owl-1.5** | **yes [UV]** | Med-High (vision ref) |
| LangGraph | MIT | engine only | model separate | HITL only | **Low-Med** (brain) |
| Open-AutoGLM | Apache-2.0 | Python host + ADB | **AutoGLM-9B** | no sandbox | **Low** (reference) |
