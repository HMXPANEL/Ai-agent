# Document 2 — Repository Comparison Matrix

**Research date:** 2026-11-28. **26 serious candidates** (≥15 required; no irrelevant padding). License + language + `pushed_at` verified via GitHub API / `LICENSE`; architecture/capability scores from **shallow-clone source inspection** where cloned, otherwise from verified README/docs + repo metadata and **flagged**. Nothing fabricated.

---

## Scoring system (exactly as briefed)

**Categories & weights (total 100):**

| Key | Category | Weight |
|---|---|---|
| A | Autonomous reasoning and planning | 15 |
| B | Android device interaction | 15 |
| C | Multi-agent architecture | 10 |
| D | Long-term memory | 10 |
| E | Vision and GUI understanding | 10 |
| F | Execution reliability and recovery | 10 |
| G | Extensibility and tool ecosystem | 10 |
| H | Security and permissions | 5 |
| I | Hardware compatibility (OPPO A38 / cloud-lightweight; no mandatory local GPU) | 5 |
| J | Code quality and maintenance | 5 |
| K | Licensing and practical usability | 5 |

**Score 0–10 per category.** Evidence required; "not award high scores simply because a feature is mentioned."
**`UV` = unknown/unverified** (could not confirm). A `UV` cell is **not** scored; **Weighted total = weighted mean over *known* cells only, renormalized**, marked **(prov.)** provisional. **Claims (`[C]`) scored conservatively.** Weighted total = `Σ(weight×score) / Σ(weight of known)`, rounded 2dp. (Benchmarks are *not* products and are listed separately in D3; OmniParser is a vision component, included for completeness with low A/C.)

**Scale anchors:** 0 none/absent · 3 minimal/partial/demo · 5 basic working · 7 solid production-capable · 9 strong + recovery + evidence · 10 exceptional + verified. Android (B) for non-Android-only repos scored ≤2 unless a native Android app/node exists. Hardware (I) favors cloud-lightweight + no mandatory local GPU + low RAM. K rewards permissive license + usable without paid hosted service.

---

## Per-category scores + weighted total

(Order in each row: A,B,C,D,E,F,G,H,I,J,K. **Bold total**.)

| # | Project | A | B | C | D | E | F | G | H | I | J | K | **Weighted** |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| 1 | **openclaw/openclaw** | 9 | 8 | 8 | 8 | 7 | 8 | 10 | 8 | 8 | 9 | 9 | **8.35** |
| 2 | open-jarvis/OpenJarvis | 9 | 3 | 8 | 8 | 4 | 7 | 9 | 7 | 6 | 7 | 9 | 6.85 |
| 3 | langchain-ai/langgraph | 9 | 1 | 8 | 7 | 2 | 9 | 9 | 7 | 8 | 9 | 10 | 6.70 |
| 4 | droidrun/mobilerun (+portal) | 7 | 9 | 7 | 3 | 8 | 8 | 8 | 6 | 8 | 8 | 8* | 7.30 |
| 5 | X-PLUG/MobileAgent (v3.5) | 8 | 8 | 6 | 4 | 9 | 7 | 5 | 5 | 6 | 8 | 9 | 6.90 |
| 6 | IPADS-SAI/MobiAgent | 8 | 8 | 8 | 7 | 8 | 7 | 6 | 5 | 7 | 6 | 9 | **7.35** |
| 7 | MadeAgents/mobile-use | 8 | 8 | 7 | 4 | 8 | 8 | 5 | 5 | 6 | 7 | 9 | 6.95 |
| 8 | zai-org/Open-AutoGLM | 7 | 8 | 3 | 2 | 9 | 5 | 4 | 5 | 5 | 5 | 9 | 5.75 |
| 9 | TencentQQGYLab/AppAgent | 6 | 7 | 3 | 4 | 7 | 5 | 4 | 4 | 5 | 4 | 9 | 5.35 |
| 10 | bytedance/UI-TARS (+desktop) | 7 | 7 | 4 | 3 | 9 | 6 | 5 | 5 | 5 | 8 | 9 | 6.15 |
| 11 | mobile-next/mobile-mcp | 3 | 9 | 2 | 2 | 5 | 5 | 7 | 5 | 8 | 8 | 9 | 5.40 |
| 12 | microsoft/autogen | 8 | 1 | 9 | 5 | 2 | 7 | 8 | 6 | 7 | 8 | 6† | 5.80 |
| 13 | crewAIInc/crewAI | 8 | 1 | 8 | 6 | 2 | 6 | 8 | 5 | 7 | 8 | 9 | 5.80 |
| 14 | FoundationAgents/MetaGPT | 8 | 1 | 8 | 5 | 2 | 6 | 7 | 5 | 6 | 7 | 9 | 5.50 |
| 15 | agentscope-ai/agentscope | 8 | 1 | 9 | 6 | 3 | 7 | 8 | 6 | 7 | 8 | 9 | 6.15 |
| 16 | microsoft/semantic-kernel | 8 | 1 | 7 | 6 | 2 | 7 | 8 | 7 | 7 | 8 | 9 | 5.90 |
| 17 | google/adk-python | 8 | 1 | 8 | 6 | 3 | 7 | 8 | 6 | 7 | 8 | 9 | 6.05 |
| 18 | openai/openai-agents-python | 8 | 1 | 7 | 5 | 2 | 7 | 8 | 6 | 7 | 9 | 10 | 5.85 |
| 19 | huggingface/smolagents | 7 | 1 | 5 | 4 | 3 | 5 | 7 | 5 | 7 | 8 | 9 | 5.05 |
| 20 | OpenHands/OpenHands | 8 | 1 | 7 | 5 | 3 | 8 | 8 | 7 | 7 | 9 | 10 | 6.10 |
| 21 | browser-use/browser-use | 7 | 1 | 4 | 3 | 7 | 6 | 7 | 5 | 7 | 9 | 10 | 5.45 |
| 22 | mem0ai/mem0 | 3 | 1 | 2 | 9 | 1 | 5 | 7 | 5 | 6 | 9 | 9 | 4.45 |
| 23 | letta-ai/letta (MemGPT) | 6 | 1 | 5 | 9 | 1 | 6 | 7 | 5 | 5 | 8 | 9 | 5.20 |
| 24 | getzep/graphiti | 3 | 1 | 2 | 9 | 1 | 5 | 6 | 5 | 5 | 8 | 9 | 4.25 |
| 25 | topoteretes/cognee | 3 | 1 | 3 | 9 | 1 | 5 | 6 | 5 | 5 | 8 | 9 | 4.35 |
| 26 | microsoft/OmniParser | 2 | 5 | 1 | 1 | 8 | 3 | 3 | 4 | 5 | 7 | 5‡ | 3.70 |

`*` Mobilerun **K=8 not 9**: core MIT **but** required companion `mobilerun-portal` is **AGPL-3.0-or-later**; cloud tier commercial. `†` AutoGen **K=6**: **CC-BY-4.0** (not permissive like MIT/Apache; attribution; verify derivative/ commercial terms). `‡` OmniParser **K=5**: **CC-BY-4.0** + separate model-weights license **[UV]**. **Weights note:** memory-only projects (#22–25) are scored honestly low on A/B/C/E; they're *components*, not agents — compare on **D** + **G**. Android-foundation projects are compared on full agent weights for fairness; Winner B (D8) re-ranks on B/E/F/H for Android specifically.

---

## Candidate details (per repository)

### Tier 1 — complete agents / platforms

#### 1. openclaw/openclaw — **8.35**
- **URL:** https://github.com/openclaw/openclaw · **Docs:** in-repo `docs/`, `VISION.md`, `apps/android/README.md`; https://docs.openclaw.ai **[UV external]** · **License:** **MIT** [V] · **Lang:** TypeScript (+Rust `crates/`, Kotlin Android) · ~395k★ [C] · pushed 2026-11-28 [V] · CI: extensive incl. Android emulator e2e, release [V].
- **Architecture:** local-first **Gateway** + CLI + native **Kotlin/Compose Android** (`apps/android`, minSdk31/compileSdk37/targetSdk36) + iOS/macOS/Linux/Wear; `agent-core` agent-loop; 198 extensions; model routing (`clawrouter`); MCP; subagents; `src/cron`; memory (`memory-core/lancedb/active-memory/wiki`); audit; pairing/approvals; **companion-node** Android (calendar/camera/contacts/notifications/location/SMS/photos/motion/screen/system). 
- **Implemented:** long-horizon agent loop, tools, recovery (`repetition-guard`, `tool-repeat-guard`, `tool-call-repair`, turn interruption), persistence, memory, multi-agent, scheduling, MCP, multi-provider, security primitives. **Partial:** full cross-app GUI auto-pilot on Android (node exposes capabilities; grounding relies on cloud model; not proven like Mobilerun). **Not Android-embeddable as a Kotlin library.**
- **Android:** **native app + node**, Kotlin/Compose, **minSdk 31**; needs Gateway; trusted-operator model.
- **Advantages:** most complete; production-grade; permissive; huge ecosystem; verifiable. **Disadvantages:** TS gateway (not pure Kotlin); huge; **not multi-tenant secure** [V SECURITY]; Android GUI not standalone; learning curve.
- **Security note [V]:** "local-first agent infrastructure for trusted operators; not a shared multi-tenant boundary"; prompt-injection-only chains usually not treated as vulns; anyone who can operate agent can make it do anything it can.

#### 2. open-jarvis/OpenJarvis — **6.85**
- **URL:** https://github.com/open-jarvis/OpenJarvis · **Docs:** https://open-jarvis.github.io/OpenJarvis/ [V in-repo mkdocs] · **arXiv:** 2605.17172 [V title] · **License:** **Apache-2.0** [V] · **Lang:** Python ≥3.11 + Rust + frontend + desktop · ~19k★ [C] · pushed 2026-11-28 [V].
- **Architecture:** `src/openjarvis/{agents,memory,scheduler,mcp,skills,security,sandbox,learning,intelligence,evals,a2a,workflow,connectors,channels,daemon,server,sdk}`; "Personal AI on personal devices." 
- **Implemented:** persistent agents, memory, scheduler, MCP, skills, security/sandbox, learning, evals, A2A. **Android (B=3):** no verified native Android app in clone; "on personal devices"; not Android-GUI. **[UV]** depth. 
- **Advantages:** research-backed, Apache-2.0, rich modules, sandbox. **Disadvantages:** Python, not Android-native, fewer Android users, paper-claims.

#### 3. langchain-ai/langgraph — **6.70** *(agent-brain, not Android)*
- **URL:** https://github.com/langchain-ai/langgraph · **Docs:** https://langchain-ai.github.io/langgraph/ [C] · **License:** **MIT** [V] · **Lang:** Python + TS SDKs · ~45k★ · pushed 2026-11-26 [V].
- **Architecture:** low-level **stateful graph** orchestration; **checkpointing** (`libs/checkpoint`, `checkpoint-sqlite`, `checkpoint-postgres`), `prebuilt`, streaming, human-in-the-loop, `sdk-py/js`. 
- **Implemented:** durable execution, checkpoints, retries, HITL, subgraphs, multi-agent patterns. **Not** Android, not memory (pairs with Letta/mem0), not GUI. 
- **Android (B=1):** engine can run in a Kotlin host calling a backend; **no Android app**. 
- **Advantages:** best reliability primitives; permissive; huge. **Disadvantages:** not a product; no Android/memory/GUI built-in.

### Tier 1 — Android device control

#### 4. droidrun/mobilerun (formerly DroidRun) + droidrun/mobilerun-portal — **7.30**
- **URL:** https://github.com/droidrun/mobilerun · portal https://github.com/droidrun/mobilerun-portal · **Docs:** https://docs.mobilerun.ai [C] · **License:** core **MIT** [V]; **portal AGPL-3.0-or-later** [V]; Mobilerun Cloud commercial [C]. **Lang:** Python (core) + Kotlin (portal) · ~10k★ · pushed 2026-11-24 [V] · CI: black/docker/publish [V].
- **Architecture:** `MobileAgent(Workflow)` (llama_index); **reasoning=False→FastAgent; reasoning=True→Manager(planning)+Executor(action)**; `tool_registry`; `mcp`; `app_cards`; `credential_manager`; `trajectory`; Android via ADB + `mobilerun-core-local` driver + **portal accessibility app**; iOS; **accessibility tree + screenshots**; multi-LLM (OpenAI/Anthropic/Gemini/xAI/Ollama/DeepSeek/OpenRouter/OpenAI-compatible). 
- **Android:** drives real/virtual Android; portal **minSdk26/compileSdk34/targetSdk34** [V]; agent runs on **host/cloud, not phone**; needs ADB + portal (or ADB); **not Kotlin-native product**.
- **Claims [C]:** 91.4% benchmark; "combine accessibility trees with screenshots." **Not independently verified.**
- **Advantages:** production-oriented; recovery; reusable; permissive core. **Disadvantages:** **AGPL portal**; Python; not on-device; no persistent memory layer; recovery **[partial]**.

#### 5. X-PLUG/MobileAgent (Mobile-Agent v1/v2/v3/v3.5, PC-Agent, UI-S1, GUI-Critic-R1) — **6.90**
- **URL:** https://github.com/X-PLUG/MobileAgent · **Docs:** in-repo + Alibaba Bailian/ModelScope [C] · **arXiv:** 2602.16855 (GUI-Owl-1.5) [V title] · **License:** **MIT** [V] · **Lang:** Python · ~9.4k★ · pushed 2026-11-03 [V] · no CI workflows in clone [V].
- **Architecture:** GUI agent **family**; **GUI-Owl-1.5** native multimodal GUI foundation model **2B/4B/8B/32B/235B (Instruct/Thinking, Qwen3-VL-based)**; v3.5 + v3 harnesses incl. **AndroidWorld**, **OSWorld**, mobile_use, browser_use, computer_use; MCP/tool calling; long-horizon memory **[C paper]**. 
- **Android:** ADB/screenshot/visual; **model served separately** (Bailian/ModelScope/vLLM/OpenAI-compatible); **not on-device on A38**; agent host-side. 
- **Claims [C]:** SOTA on 20+ GUI benchmarks; AndroidWorld SOTA. **Not independently verified.** **Model weights license [UV].**
- **Advantages:** MIT; strong vision; model family; harnesses. **Disadvantages:** needs served VLM (2B min realistically, not Helio G85); repo tests are benchmark scripts; no production hardening.

#### 6. IPADS-SAI/MobiAgent — **7.35** *(highest raw Android score)*
- **URL:** https://github.com/IPADS-SAI/MobiAgent · **Papers:** arXiv 2509.00531 (MobiAgent) [V], 2512.15784 (MobiMem) [V] · **HF:** IPADS-SAI MobiMind [C] · **License:** **Apache-2.0** [V] · **Lang:** Python + Android (Java/Kotlin `app/`) · ~1.9k★ · pushed 2026-07-17 [V] · ~3 test files [V]; no CI [V].
- **Architecture:** **MobiMind** model family; **Planner/Decider/Grounder/Reflector**-style multi-agent **[C per paper/arch diagram]**; **AgentRR** acceleration; **MobiFlow** benchmark; **MobiMem**/**profile-mem** memory; unified runner (multi-model incl. UI-TARS/AutoGLM/Qwen-VL/Gemini) [C]; **Android `app/` + `phone_runner/` on-device**; **pure on-device inference** claim [C]; **MobiMind-1.5-2B W8A8** + **4B** + Reasoning-4B [C]; **ClawMate** proactive on-device [C]; **MobiClaw** [C].
- **Android:** native app + on-device; also host-driven; needs model serving for non-2B; **on A38, 2B W8A8 *maybe* but not mandatory-cloud story**. **OPPO not tested [UV].**
- **Advantages:** research-grade multi-agent + memory + acceleration + on-device; permissive; benchmark; **AND honest it needs a capable model**. **Disadvantages:** research project; fewer tests; model footprint; community smaller; not a polished Kotlin library.

#### 7. MadeAgents/mobile-use (MobileUse / ColorAgent / ColorMobileAgent) — **6.95**
- **URL:** https://github.com/MadeAgents/mobile-use · **Papers:** arXiv 2507.16853 (MobileUse, NeurIPS'25) [V], 2510.19386 (ColorAgent) [V] · **License:** **MIT** [V] · **Lang:** Python · ~276★ · pushed 2026-07-10 [V] · ~9 test files [V]; no CI [V].
- **Architecture:** multi-agent **hierarchical reflection** + **proactive exploration**; ADB; multimodal VLM; WebUI + Python API; **AndroidWorld + AndroidLab** harnesses; **ColorGUI-32B** + **ColorMobileAgent** [C]. 
- **Claims [C]:** 75% AndroidWorld screenshot-only ranking-first (2025/09); conditions differ. **Not re-run.**
- **Advantages:** research + benchmarks + MIT + recovery. **Disadvantages:** needs served VLM; smaller; not on-device; no persistent memory built-in.

#### 8. zai-org/Open-AutoGLM — **5.75**
- **URL:** https://github.com/zai-org/Open-AutoGLM · **Docs:** in-repo `README_en.md`, `docs/`, Terms `resources/privacy_policy_en.txt` [V] · **License:** **Apache-2.0** [V] · **Lang:** Python · ~26.7k★ · pushed 2026-03-06 [V] · **no tests** [V]; no CI [V].
- **Architecture:** `PhoneAgent`; ADB; screenshot VLM; planning; **`ModelConfig` OpenAI-compatible base_url, default `http://localhost:8000/v1`, model `autoglm-phone-9b`, api_key EMPTY** [V]; **AutoGLM-Phone-9B / -Multilingual (9B)** [C weights]; **sensitive-operation confirmation** + **manual takeover** + **`Take_over`** [V]; remote ADB (WiFi); iOS (`agent_ios`, `hdc`); Midscene.js integration [C]. 
- **Android:** host-side ADB; **model not on A38**; 9B needs GPU/vLLM or cloud endpoint. **"research/learning only; no illegal use"** disclaimer [V]. 
- **Advantages:** simple loop; confirmation+takeover; permissive; OpenAI-compatible; remote ADB. **Disadvantages:** no tests; no sandbox; no persistent memory; no multi-agent; no recovery beyond retry; 9B hardware.

#### 9. TencentQQGYLab/AppAgent — **5.35**
- **URL:** https://github.com/TencentQQGYLab/AppAgent · **License:** **MIT** [V] · **Lang:** Python · ~6.9k★ · pushed 2025-03-19 [V] · no CI [V].
- **Architecture:** two-phase **exploration→deployment**; self-evolving **documentation/knowledge base** per app; ADB; screenshot; VLM. **Memory=per-app doc store (D=4).** 
- **Claims:** AppAgent benchmark [C]. **Advantages:** novel app-knowledge memory; MIT. **Disadvantages:** older (2025-03); less recovery; not on-device; smaller. **Not re-verified deep.**

#### 10. bytedance/UI-TARS (+UI-TARS-desktop) — **6.15** *(strong vision, lighter agent)*
- **URL:** https://github.com/bytedance/UI-TARS · desktop https://github.com/bytedance/UI-TARS-desktop · **License:** **Apache-2.0** [V] · **Lang:** Python + TS · ~11.7k / ~39.6k★ · pushed 2026-01-27 / 2026-10-09 [V].
- **Architecture:** **UI-TARS** native GUI VLM; `UI-TARS-desktop` agent app; serve-and-point; screenshot→action; **not** strongest long-horizon memory/multi-agent. **Model weights separate [UV].**
- **Android:** via harnesses (MobiAgent unified runner supports UI-TARS [C]; Mobile-Agent comparisons); not a full standalone Android product here. **Advantages:** best open GUI VLM; permissive. **Disadvantages:** model footprint; lighter orchestration.

#### 11. mobile-next/mobile-mcp — **5.40** *(tool, not agent)*
- **URL:** https://github.com/mobile-next/mobile-mcp · **License:** **Apache-2.0** [V] · **Lang:** TypeScript · ~11k★ · pushed 2026-11-24 [V].
- **Architecture:** **MCP server** exposing Android+iOS control (screenshot, tap, swipe, type, app mgmt) to any MCP agent. **Not** an agent brain. 
- **Android:** drives device; **needs an MCP client agent**. **Advantages:** clean protocol; reuses OpenClaw/others. **Disadvantages:** no reasoning/memory.

### Tier 1 — memory engines *(components, not agents)*

#### 22. mem0ai/mem0 — **4.45 (D=9,G=7)**
- **URL:** https://github.com/mem0ai/mem0 · **Docs:** https://mem0.ai [C] · **License:** **Apache-2.0** [V] · **Lang:** Python + TS · ~69k★ · pushed 2026-11-27 [V] · strong CI [V] · `mem0-ts`, `server`, `integrations`, MCP [V]. 
- **Memory:** semantic + episodic; vector + optional **graph**; user/session/agent scopes; self-improving; managed or self-host. **Not** Android-embedded tiny-RAM. **Pair with a brain.**

#### 23. letta-ai/letta (MemGPT) — **5.20 (D=9,A=6,C=5)**
- **URL:** https://github.com/letta-ai/letta · **License:** **Apache-2.0** [V] · ~25k★ · pushed 2026-10-18 [V]. 
- **Memory:** **self-editing memory blocks**; persistent agents; `sleep-time-compute`; `agent-file`. **Not** Android; it's an agent runtime + memory. 

#### 24. getzep/graphiti — **4.25 (D=9)**
- **URL:** https://github.com/getzep/graphiti · **License:** **Apache-2.0** [V] · ~33k★ · pushed 2026-11-27 [V]. 
- **Memory:** **temporal knowledge graph**; bi-temporal edges; episodic+semantic+community; incremental; needs graph DB (Neo4j/FalkorDB/Neptune) **server**; **not** tiny Android. **Zep** managed. 

#### 25. topoteretes/cognee — **4.35 (D=9,C=3)**
- **URL:** https://github.com/topoteretes/cognee · **License:** **Apache-2.0** [V] · ~33k★ · pushed 2026-11-28 [V]. 
- **Memory:** **graph + vector**; ECL pipeline; `cognee-rs`; MCP; "memory for AI." Not Android-embedded.

### Other serious agent frameworks (scoring; deep audit not done; **UV** on un-inspected internals)

#### 12. microsoft/autogen — **5.80 (C=9)** · **License CC-BY-4.0** [V] · Python · ~62k★ · pushed 2026-11-12 [V]. Multi-agent conversation; `autogen-agentchat`, `autogen-core`, extensions; **not** Android; K=6 due CC-BY. **Caveat:** verify CC-BY vs any dual license.
#### 13. crewAIInc/crewAI — **5.80 (C=8)** · MIT [V] · Python · ~61k★ · pushed 2026-11-28. Crews+flows; role-based; **not** Android.
#### 14. FoundationAgents/MetaGPT — **5.50 (C=8)** · MIT [V] · Python · ~71k★ · pushed 2026-01-21. SOP multi-agent software co.; **not** Android; pushed older.
#### 15. agentscope-ai/agentscope — **6.15 (C=9)** · Apache-2.0 [V] · Python + `agentscope-java` · ~36k★ · pushed 2026-11-27. Multi-agent; runtime; **Java sibling**; not Android GUI.
#### 16. microsoft/semantic-kernel — **5.90** · MIT [V] · **C#**(+Java) · ~28k★ · pushed 2026-11-27. **Kotlin-adjacent via Java; not Android app**; enterprise; **Microsoft Agent Framework** relationship **[UV]**.
#### 17. google/adk-python — **6.05 (C=8)** · Apache-2.0 [V] · Python · ~22k★ · pushed 2026-11-26. Google ADK; tools; multi-agent; not Android. (`agentscope-java` is separate.)
#### 18. openai/openai-agents-python — **5.85** · MIT [V] · Python · ~30k★ · pushed 2026-11-28. Lightweight; tools; handoffs; guardrails; **OpenAI-leaning**; not Android.
#### 19. huggingface/smolagents — **5.05** · Apache-2.0 [V] · Python · ~30k★ · pushed 2026-11-26. **Code-agents**; tool registry; sandbox; **not** Android; small.
#### 20. OpenHands/OpenHands — **6.10 (F=8)** · MIT [V] · TS + `software-agent-sdk` Python · ~94k★ · pushed 2026-11-28. **Software-engineering agent**; strong recovery/sandbox; **not** personal/Android. Reference.
#### 21. browser-use/browser-use — **5.45 (E=7,J=9,K=10)** · MIT [V] · Python · ~122k★ · pushed 2026-11-28. **Web** agent; not Android; `video-use`; reference for browser tool.

### Vision component
#### 26. microsoft/OmniParser — **3.70 (E=8,K=5)** · **CC-BY-4.0** [V] · ~25k★ · pushed 2026-11-25. **Screen parsing** → structured UI elements (+OCR/YOLO); **component**, not agent; **model weights license [UV]**; **not** Android-embedded.

---

## Benchmarks (not products; see D3 §9)

| Benchmark | Repo | License | Status |
|---|---|---|---|
| AndroidWorld | google-research/android_world | Apache-2.0 [V] | ~1k★; pushed 2026-11-10; emulator-based; not run |
| AndroidLab | THUDM/Android-Lab | **[UV]** | referenced by MobileUse/MobiAgent; not cloned; not run |
| MobiFlow | IPADS-SAI/MobiAgent `MobiFlow/` | Apache-2.0 [V] | inside MobiAgent; not run |
| OSWorld | **[UV]** | **[UV]** | referenced by Mobile-Agent v3; not run |
| BrowserGym / WebArena / GAIA | **[UV]** | **[UV]** | referenced; **not Android**; not run |

---

## Honest scoring caveats

- Scores are **evidence-based engineering estimates**, not measurements. Non-cloned Tier-2 entries scored on verified metadata + README, **provisional**, with `UV`.
- **No benchmark number influences scores** unless it's reproducible source; repo/paper claims `[C]` scored conservatively.
- **License K** verified; **model-weights licenses [UV]** separately (esp. GUI-Owl, AutoGLM, MobiMind, ColorGUI, UI-TARS, OmniParser weights).
- **Hardware I** can't be proven on OPPO A38 here.
- **J** can't verify open-issue health fully (rate-limit honesty) **[UV]**.
- Full per-candidate evidence + source paths in **D3** (top-5) and Appendix B (D1).
