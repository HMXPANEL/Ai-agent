# Document 6 — Repository Integration Strategy

**Research date:** 2026-11-28. Combining repos **only where it buys clean boundaries**; prefer not over-combining (brief). All licenses verified; **model-weights licenses [UV]**. Not implementation. 

---

## 0. Verdict

**Fork ONE permissive base; add AT MOST ONE separate execution service; build the rest.**

- **FORK (primary):** **`openclaw/openclaw` (MIT)** → HMX GravityAgent shell + Gateway + native Kotlin/Compose Android + agent-core + MCP + memory + cron + security + provider routing. 
- **SERVICE (optional, separate, license-aware):** **`droidrun/mobilerun` (MIT core)** as an **Android/iOS execution service** *if* OpenClaw's own node isn't enough; **AGPL-3.0-or-later `mobilerun-portal`** → **replace with your own minimal Kotlin accessibility app OR use the MIT-core ADB path** to stay permissive. 
- **REFERENCE ONLY (do not fork as foundation):** Mobile-Agent v3.5 (GUI-Owl-1.5), Open-AutoGLM (AutoGLM-9B loop), MobiAgent (multi-agent+memory+on-device+AgentRR), mobile-use (hierarchical reflection), AppAgent (app-doc memory), UI-TARS (vision model harness), OmniParser (screen parsing), **mem0/Graphiti/Cognee/Letta** (memory), **LangGraph** (checkpointed brain pattern), **OpenJarvis** (research modules), **AgentScope**, **AutoGen/CrewAI/MetaGPT/Semantic Kernel/ADK/OpenAI-Agents/smolagents**, **OpenHands/SWE-agent**, **mobile-mcp**. 
- **BUILD FROM SCRATCH:** Gravity Guard policy + high-risk approval UX; **Gravity Android Runtime** (if not reusing OpenClaw apps/android); **Gravity Scheduler** Android-correct glue; **Gravity Memory** embedded + sync; **Gravity Vision** fusion; **Gravity Cloud Gateway** routing; **Gravity Learning**; **Gravity Protocol**; **Gravity Observability** redaction. 

**Not recommended:** combining a second agent brain *and* Mobilerun *and* OpenClaw *and* a memory service all as co-equal cores. Keep **one brain**; others are **services/components** behind contracts. 

---

## 1. Which repository to FORK

### Primary fork: `openclaw/openclaw` (MIT) [V]
**Why:** only candidate that **already is** the product shape HMX wants: complete agent + **native Kotlin/Compose Android** + **Gateway** + **198 extensions** + **MCP** + **memory** + **cron** + **subagents** + **multi-provider + routing** + **audit/approvals** + **secure self-host** + huge tests/CI + **MIT**. Forking preserves verified work; you add Gravity modules. **Winner A + Overall.** 
**What you keep:** `packages/agent-core`, `apps/android`, gateway, memory, cron, mcp, provider exts, security, UI. 
**What you replace/extend:** add **Gravity Guard**, **Gravity Android Runtime** depth, **Gravity Memory**, **Gravity Vision**, **Gravity Scheduler**, **Gravity Cloud Gateway**, **Gravity Learning**, **Gravity Multi-Agent** policies, **OPPO A38** tuning, **Kotlin** specifics, **high-risk approval**. 
**Caveats [V]:** TypeScript gateway; **not multi-tenant secure**; **not** standalone Android GUI auto-pilot; no on-device LLM; **rename** branding; huge. **MIT keeps proprietary HMX possible.**

### Secondary (separate service, not forked into core): `droidrun/mobilerun` (MIT) [V]
**Why:** best reusable **Android execution** library; recovery; accessibility+screenshot; multi-LLM; MCP. **Boundary:** run as an **isolated Android-execution microservice** behind Gravity Actions; **don't** entangle its Python agent-loop with OpenClaw's brain. **AGPL portal:** ship **own Kotlin accessibility app** or use **MIT-core + ADB**; document AGPL if you ship portal unmodified/linked. **Winner B.**

---

## 2. Which repositories are REFERENCE ONLY (patterns; do not fork as core)

| Repo | License | What to borrow | What not to do |
|---|---|---|---|
| **X-PLUG/MobileAgent v3.5** | MIT [V] | **GUI-Owl-1.5** model choice; AndroidWorld/OSWorld harness; grounding+KB; MCP/tool calling | don't fork as agent core; needs served VLM; **weights license UV** |
| **zai-org/Open-AutoGLM** | Apache-2.0 [V] | **clean readable PhoneAgent loop**; **sensitive-op confirmation + `Take_over` + manual takeover**; **OpenAI-compatible `ModelConfig`**; remote ADB; `parse_action` | don't ship **AutoGLM-9B on A38**; no tests/sandbox; **research-only disclaimer**; no memory |
| **IPADS-SAI/MobiAgent** | Apache-2.0 [V] | **multi-agent Planner/Decider/Grounder/Reflector [C]**; **MobiMem**; **AgentRR**; **MobiMind-2B W8A8 on-device [C]**; **MobiFlow**; on-device patterns; custom workflows; unified multi-model runner | research; not polished Kotlin lib; **no proven prod security**; not sole core |
| **MadeAgents/mobile-use** | MIT [V] | **hierarchical reflection + proactive exploration**; AndroidWorld/AndroidLab harness; ColorAgent | no persistent memory; needs served VLM |
| **TencentQQGYLab/AppAgent** | MIT [V] | **exploration→deployment**; **per-app self-built doc/knowledge memory** ("app cards") | older; lighter recovery |
| **bytedance/UI-TARS** (+desktop) | Apache-2.0 [V] | **UI-TARS GUI VLM**; serve-and-point | vision component; lighter orchestration; **weights UV** |
| **microsoft/OmniParser** | **CC-BY-4.0** [V] | **screen parsing**→structured UI + OCR; visual fallback | component; **not permissive-for-code parity**; **weights UV** |
| **mobile-next/mobile-mcp** | Apache-2.0 [V] | **MCP server** for Android/iOS control; plug into OpenClaw | not an agent |
| **open-jarvis/OpenJarvis** | Apache-2.0 [V] | research **memory/scheduler/security/sandbox/learning/a2a/evals**; arXiv 2605.17172 | Python; not Android-native; not chosen over OpenClaw |
| **langchain-ai/langgraph** | MIT [V] | **checkpointed stateful graph**, HITL, `checkpoint-sqlite/postgres`, subgraphs | engine not product; no Android/memory |
| **mem0ai/mem0** | Apache-2.0 [V] | **memory layer**; semantic+episodic+graph; self-host; MCP | component; not Android-embedded |
| **getzep/graphiti** | Apache-2.0 [V] | **temporal knowledge graph**; episodic/semantic; incremental | needs graph DB server |
| **topoteretes/cognee** | Apache-2.0 [V] | **graph+vector memory**; ECL | component |
| **letta-ai/letta** (MemGPT) | Apache-2.0 [V] | **self-editing memory blocks**; persistent agent; `sleep-time-compute` | its own runtime; not Android |
| **agentscope-ai/agentscope** | Apache-2.0 [V] | multi-agent patterns; `agentscope-java` hint | not Android GUI |
| **OpenHands/OpenHands** | MIT [V] | **software-agent recovery/sandbox**; `software-agent-sdk` | software-eng, not personal Android |
| **SWE-agent/mini-swe-agent** | MIT [V] | minimal agent loop reference | software-eng |
| **browser-use/browser-use** | MIT [V] | **web** agent + vision; tool patterns | web not Android |
| **microsoft/autogen** | **CC-BY-4.0** [V] | multi-agent conversation patterns | **not permissive parity**; verify license |
| **crewAIInc/crewAI / MetaGPT / Semantic Kernel / Google ADK / OpenAI Agents SDK / smolagents** | MIT/Apache [V] | orchestration patterns | not Android; single-brain already chosen |

---

## 3. Which components to implement OURSELVES

- **Gravity Guard** — **safety/security policy**; two-tier risk; approvals; **prompt-injection defense**; secrets; sandbox; audit; execution limits; **emergency stop**. *(No OSS is sufficient; OpenClaw explicitly not multi-tenant.)* 
- **Gravity Android Runtime** — Kotlin AccessibilityService + screenshot + hierarchy + gestures + intents + notifications + FGS + permissions + Keystore + RAM discipline + OPPO tuning. *(Can reuse OpenClaw `apps/android` `node`.)* 
- **Gravity Scheduler** — Android-correct background model. 
- **Gravity Memory** — embedded SQLite/Room + FTS + small vector + graph-lite + sync + consolidation + privacy. *(Use mem0/Graphiti server optional.)* 
- **Gravity Vision** — accessibility+screenshot fusion + cloud VLM + verification + fallbacks. 
- **Gravity Cloud Gateway** — provider abstraction + routing + fallback + secrets + cost. *(Pattern from `clawrouter`.)* 
- **Gravity Planner** — Planner-Executor-Verifier + hierarchical + adaptive + checkpoints. 
- **Gravity Multi-Agent** — supervisor/worker + dynamic creation + delegation + isolation. 
- **Gravity Skills** — MCP+Skills packaging + registry + sandbox. *(Reuse SDK; own policy.)* 
- **Gravity Learning** — preferences + procedural + experience replay + feedback; **never weaken Guard.** 
- **Gravity Protocol** — event schema. 
- **Gravity Observability** — audit + trace + redaction. 
- **Gravity Core** — supervisor + lifecycle. 
- **OPPO A38** profile + testing.

---

## 4. Which components should remain INDEPENDENT SERVICES

- **Gravity Cloud Gateway** (model routing + secrets; **never on phone**). 
- **Mobilerun Android-execution service** (if used; isolated; own portal; AGPL boundary). 
- **Memory service** (mem0/Graphiti/Cognee server; Postgres/pgvector/graph DB). 
- **MCP tool servers** (per-tool isolated; sandboxed; least privilege). 
- **VLM serving** (vLLM/cloud; off-phone; optional Ollama on separate host). 
- **Gravity Scheduler worker** (cloud durable jobs) + Android local scheduler. 
- **Audit/observability backend** (OpenTelemetry collector). 
- **Self-hosted OpenClaw Gateway** (it *is* the service). 

**On-device (not services):** capture, accessibility, actions, light memory, scheduling glue, Guard enforcement, approval UI. 

---

## 5. Which components should be REPLACED

- **OpenClaw stock memory** → keep + add **Gravity Memory** / plug mem0/Graphiti if needed. 
- **OpenClaw stock security assumptions** → **add Gravity Guard**; **don't** rely on "trusted operator" for high-risk. 
- **OpenClaw Android node-only control** → **add Gravity Android Runtime** depth / **Mobilerun** for hard GUI. 
- **Any bundled weak model router** → **Gravity Cloud Gateway**. 
- **`mobilerun-portal` (AGPL)** → **own Kotlin accessibility app** or **MIT-core ADB** for permissive shipping. 
- **Stock logging** → **redacted OpenTelemetry + audit**. 
- **Single-provider** → **multi-provider + fallback**. 
- **Chat-UI-only** → **Gravity Core + autonomous loop + approvals + scheduler**. 

---

## 6. License compatibility

**Goal for proprietary HMX:** prefer **MIT / Apache-2.0**. 

| Component | License [V] | Compatible w/ proprietary fork? | Notes |
|---|---|---|---|
| **OpenClaw** | **MIT** | **Yes** | keep copyright; **chosen base** |
| **Mobilerun core** | **MIT** | **Yes** | core permissive |
| **mobilerun-portal** | **AGPL-3.0-or-later** (GitHub SPDX `NOASSERTION`; `LICENSE` text = AGPL-3.0-or-later) | **Caution** | network-copyleft; **ship own portal or ADB**; legal review; **not** silently relicensed |
| **Mobile-Agent** | **MIT** | **Yes** | reference |
| **Open-AutoGLM** | **Apache-2.0** | **Yes** | **"research/learning only" disclaimer [V]** + Terms; verify you may ship |
| **MobiAgent** | **Apache-2.0** | **Yes** | research; **model weights license UV** |
| **mobile-use** | **MIT** | **Yes** | reference |
| **AppAgent** | **MIT** | **Yes** | reference |
| **UI-TARS** | **Apache-2.0** | **Yes** | **weights UV** |
| **OmniParser** | **CC-BY-4.0** | **Not permissive parity** | attribution; **weights UV**; not chosen as core |
| **mobile-mcp** | **Apache-2.0** | **Yes** | |
| **OpenJarvis** | **Apache-2.0** | **Yes** | reference |
| **LangGraph** | **MIT** | **Yes** | |
| **mem0** | **Apache-2.0** | **Yes** | |
| **Graphiti** | **Apache-2.0** | **Yes** | graph DB server license separate |
| **Cognee** | **Apache-2.0** | **Yes** | |
| **Letta** | **Apache-2.0** | **Yes** | |
| **AutoGen** | **CC-BY-4.0** | **Not permissive parity** | **correction**; attribution; **not chosen** |
| **CrewAI / MetaGPT / OpenHands / SWE-agent / smolagents / browser-use / OpenAI-Agents / Semantic Kernel** | MIT | **Yes** | reference |
| **Microsoft Semantic Kernel** | MIT | Yes | |
| **Google ADK** | Apache-2.0 | Yes | |
| **AndroidWorld / AndroidLab / MobiFlow** | Apache-2.0 / **UV** / Apache-2.0 | test tooling | not shipped product |
| **Model weights (GUI-Owl-1.5, AutoGLM-9B, MobiMind, ColorGUI-32B, UI-TARS, Qwen, etc.)** | **[UV separate model license]** | **Verify!** | **distinct from code license** |

**Patent/trademark/NOTICE/THIRD_PARTY:** review `NOTICE`, `THIRD_PARTY_NOTICES`, keep attributions, no trademark misuse. **Not legal advice; run counsel before shipping proprietary.** **Not** relying on `NOASSERTION`. 

---

## 7. Integration complexity

| Component | Complexity | Why |
|---|---|---|
| **OpenClaw fork** | **Med-High** | big TS monorepo + gateway + Android; rewards forking whole; **run pnpm/Gradle**; not trivial to extract |
| **Gravity Android Runtime** (own/reuse) | **Med** | accessibility + screenshot + permissions + OEM; needs device testing |
| **Mobilerun service** | **Med** | Python service + ADB + portal + **AGPL** + model; separate boundary reduces risk |
| **Cloud VLM + Gateway** | **Med** | provider keys + routing + fallback + **tool-call reliability testing** + **secrets** |
| **Gravity Guard** | **Med** (do well!) | security-critical; approval UX; injection defense; audit |
| **Gravity Memory** | **Med** | embedded + sync + consolidation + privacy |
| **MCP + Skills** | **Low-Med** | standard; need sandbox + policy |
| **Scheduler Android-correct** | **Med** | Android restrictions + OPPO; not "just a timer" |
| **Multi-Agent** | **Med-High** | isolation + delegation + verification |
| **Vision fusion** | **Med-High** | accessibility+screenshot+cloud VLM+grounding+verify |
| **Model providers** | **Low-Med** | OpenAI-compatible + routing; **measure reliability** |
| **Native Compose UI** | **Low-Med** | standard |

---

## 8. Expected limitations

- **Not** multi-tenant safe by default; **Gravity Guard** required. 
- **No** guaranteed automation of every app (defenses, dynamic UI, OEM); **fallbacks + human takeover**. 
- **No** local LLM on OPPO A38; **cloud** required for strong reasoning/vision; **offline = degraded**. 
- **Android background restrictions** + **OPPO OEM killing**; can't promise always-on proactive; **user-approved + FGS + push**. 
- **Accessibility** reliability varies; **screenshot-only fallback**; **not** invisible/undetectable automation. 
- **Prompt-injection / malicious-screen** not solved by OSS; **defense-in-depth** required. 
- **Model-weights licenses [UV]** separate; **provider terms change**; **cost**. 
- **AGPL portal** license; **CC-BY** components. 
- **OpenClaw** not pure Kotlin; gateway must run/secure. 
- **Research projects** (MobiAgent, OpenJarvis, mobile-use, Mobile-Agent) not production-hardened like a mature product; **evaluate on OPPO A38**. 

---

## 9. Net combination (exact)

```
HMX GravityAgent (proprietary product)
└─ FORK openclaw/openclaw (MIT)                     [core + gateway + android + mcp + memory + cron + security + providers]
   ├─ Gravity Core/Brain/Planner/Verifier          [keep+extend OpenClaw agent-core; or cloud LangGraph engine]
   ├─ Gravity Android Runtime + Actions            [keep OpenClaw apps/android node + add Gravity Android Runtime; OR…]
   │   └─ optional service: droidrun/mobilerun (MIT core) [executor; own Kotlin portal / ADB; NOT AGPL portal shipped]
   ├─ Gravity Vision                               [cloud VLM: GUI-Owl-1.5 / AutoGLM-9B / Qwen3-VL-class / Gemini / Claude / OpenAI; + accessibility + screenshot + OmniParser-style parse; optional MobiMind-2B]
   ├─ Gravity Memory                               [OpenClaw memory-* + own embedded SQLite/Room + sync; optional mem0/Graphiti/Cognee/Letta server]
   ├─ Gravity Multi-Agent                          [OpenClaw subagents/A2A + MobiAgent pattern + LangGraph subgraphs; dynamic creation]
   ├─ Gravity Skills                               [MCP + Skills + plugin SDK + mobile-mcp + app-cards]
   ├─ Gravity Cloud Gateway                        [clawrouter pattern + OpenAI-compatible + Ollama + fallback + secrets]
   ├─ Gravity Scheduler                            [src/cron + Android WorkManager/FGS/FCM + persistent + approval]
   ├─ Gravity Guard                                [BUILD: two-tier approval + injection + secrets + audit + emergency stop + sandbox]
   ├─ Gravity Learning                             [BUILD: preferences + procedural + replay; reference AgentRR/MobiMem]
   └─ Gravity Observability                        [audit + OTel + redaction + replay]
REFERENCE-ONLY (not forked): Mobile-Agent, Open-AutoGLM, MobiAgent, mobile-use, AppAgent, UI-TARS, OmniParser, LangGraph, mem0, Graphiti, Cognee, Letta, OpenJarvis, AgentScope, AutoGen, CrewAI, MetaGPT, Semantic Kernel, ADK, OpenAI-Agents, smolagents, OpenHands, SWE-agent, browser-use, mobile-mcp.
BUILD-FROM-SCRATCH: Guard, Android Runtime depth, Scheduler glue, Memory, Vision fusion, Cloud Gateway, Learning, Protocol, Observability redaction, OPPO tuning.
```

**Why not single repo:** no OSS combines best brain + best Android + best memory + best security + OPPO-A38 + permissive license. **Why not combine everything:** clean boundaries; one brain; services isolated; honest about gaps. (D8.)
