# Document 8 — Final Engineering Verdict

**Research date:** 2026-11-28. Evidence-based. **No implementation started; no repo modified; no commits/branches.** Tags: **[V]** verified in source/docs/API · **[C]** repo/paper claim · **[UV]** unverified · **[A]** assumption. Full scoring in **D2**; source audit in **D3**; honest limits in **D1 §9**. 

**Bottom line up front:** *No single open-source repository is simultaneously the best agent brain, the best Android device-control, the best memory engine, the most secure, AND permissive-licensed AND runs on a Helio G85 with no local GPU.* The strongest **practical** foundation for HMX GravityAgent is a **clean combination with one primary fork**, not one repo. **Winner A ≠ Winner B ≠ Winner C; Overall = compose.**

---

## Q1. What is the best existing autonomous agent project?

**`openclaw/openclaw`** (MIT, TypeScript + native Kotlin/Compose Android; ~395k★ [C]; pushed 2026-11-28 [V]). 

**Why:** only candidate that is **already a complete autonomous personal-AI platform**: `agent-core` agent-loop + tool execution + repetition guards + turn-taint + `tool-call-repair`; **hierarchical/subagent + A2A multi-agent**; **cron scheduling**; **memory-***; **MCP**; **198 extensions**; **multi-provider + `clawrouter`**; **audit + approvals + pairing + sandbox + secure self-host**; **native Android/iOS/Wear app**; huge tests + CI; **MIT**. Verified structure (D3 §1). 
**Runner-up:** `open-jarvis/OpenJarvis` (Apache-2.0; research; memory+scheduler+mcp+security+sandbox+learning+a2a+evals; arXiv 2605.17172 [V title]; **not Android-native**). 
**Honest caveats [V]:** TypeScript gateway (not pure Kotlin lib); **not multi-tenant secure**; **not** standalone Android GUI auto-pilot; no on-device LLM; no guaranteed dynamic agent creation. **Winner A (D1 §10).**

---

## Q2. What is the most advanced Android agent?

**`IPADS-SAI/MobiAgent`** (Apache-2.0, Python + Android; arXiv 2509.00531 [V title]; ~1.9k★). 

**Why "most advanced" *architecture* on Android:** **MobiMind** model family; **multi-agent Planner/Decider/Grounder/Reflector [C]**; **MobiMem** memory; **AgentRR** acceleration; **MobiFlow** benchmark; **native Android app + `phone_runner` on-device**; **pure on-device inference claim [C]**; **MobiMind-1.5-2B W8A8 + 4B + Reasoning-4B on-device [C]**; **ClawMate proactive on-device [C]**; custom workflows; **unified multi-model runner [C]**; permissive. 
**BUT honest:** it's a **research system**, not production-hardened Kotlin; **no verified production security**; **~3 test files [V approx]; no CI [V]**; **on-device 2B on OPPO A38 not proven [UV]**; **claims [C] not independently re-run**. 
**Most advanced *production-ready Android native* alternative:** **`openclaw/openclaw` apps/android** (mature Kotlin/Compose, minSdk31, 678 Kotlin files, CI emulator e2e, security model; but companion-node not standalone GUI auto-pilot). **Best Android *device-control* (not brain): see Q5 / Winner B.** 

---

## Q3. What is the best multi-agent framework?

**`openclaw/openclaw`** (MIT) for a **complete** product **or `langchain-ai/langgraph`** (MIT) for the **orchestration engine**; **`agentscope-ai/agentscope`** (Apache-2.0) strongest pure multi-agent runtime **[V]**; reference **`IPADS-SAI/MobiAgent`** [C]. 

**Ranking (honest):**
1. **OpenClaw** — subagents + A2A + ACP + supervisor patterns + sessions + scheduling + memory + tools + security + Android; complete. **Winner C candidate.** 
2. **LangGraph** — **durable checkpointed stateful graphs** + HITL + subgraphs + sdk; cleanest **reliability primitives**; not a product; pairs with memory. 
3. **AgentScope** — dedicated **multi-agent** runtime + `agentscope-java`; not Android. 
4. **MobiAgent** — Android-specific multi-agent research. 
5. **AutoGen** (C=9 [V] but **CC-BY-4.0** license **[V]** + not Android) / **CrewAI** (MIT; not Android) / **MetaGPT** (MIT; not Android) / **Semantic Kernel** / **Google ADK** / **OpenAI Agents SDK**. 

**Dynamic agent creation / delegation / persistent execution:** implemented patterns in OpenClaw/LangGraph/AgentScope **[V]**; **dynamic creation not fully verified** in any single OSS **[UV]**; **Planner-Executor-Verifier is buildable, not always a hard-coded triple**; **verifier** present in MobiAgent [C] + LangGraph patterns. **No** magic autonomous-swarm guarantee. 

---

## Q4. What has the strongest long-term memory architecture?

**Component winner: `getzep/graphiti`** (Apache-2.0; **temporal knowledge graph**; **bi-temporal** edges; episodic + semantic + community; incremental; not tiny-Android; needs graph DB server [V]) — **or `mem0ai/mem0`** (Apache-2.0; semantic+episodic+**graph**; self-host; Python+TS+MCP; **not Android-embedded** [V]) for a simpler strong option. **`topoteretes/cognee`** (Apache-2.0; graph+vector; ECL) close. **`letta-ai/letta`** (Apache-2.0; **self-editing memory blocks**; persistent agent; `sleep-time-compute`) strongest agent-native memory. 

**Research benchmark for memory:** **MobiAgent `MobiMem`** + **`profile-mem`** + **`AgentRR`** + **`MobiFlow`** [V dir; **C paper** arXiv 2512.15784]. **App-knowledge memory:** AppAgent per-app docs **[V]** + Mobilerun `app_cards` **[V]**. 

**But for HMX on OPPO A38:** **no verified tiny-RAM offline graph engine.** Recommended **Gravity Memory**: **on-device SQLite/Room + FTS + small vector + graph-lite** + **sync to self-host mem0/Graphiti/Postgres-pgvector server** + **consolidation** + **preference learning** + **experience replay** + **procedural memory**; **privacy**. **OpenClaw ships `memory-*`** but **depth not fully verified [UV]**. **Honest:** strongest *server* memory = **Graphiti**; strongest *simple* memory = **mem0**; **neither mandatory on phone.** 

---

## Q5. What has the best visual device-control architecture?

**Android device-control foundation (Winner B): `droidrun/mobilerun` (+ `droidrun/mobilerun-portal`)** (**MIT core / AGPL-3.0-or-later portal** [V]; Python+Kotlin; ~10k★) **— or `IPADS-SAI/MobiAgent`, `X-PLUG/MobileAgent v3.5`, `MadeAgents/mobile-use`.** 

**Best visual architecture:** **fuse accessibility-tree + screenshot + visual grounding + verification**, not visual-only. Evidence:
- **Mobilerun:** "accessibility trees with screenshots" [V]; Manager+Executor; **screenshot-only fallback**; portal accessibility app; **`mobile-next/mobile-mcp`** parallel. 
- **Mobile-Agent v3.5:** **GUI-Owl-1.5** native GUI VLM [C]; grounding+KB. 
- **MobiAgent:** **Grounder** + **Reflector** + **MobiMind** [C]. 
- **mobile-use:** hierarchical reflection + proactive exploration; screenshot-only strong [C]. 
- **OmniParser:** screen-parsing component (CC-BY-4.0 [V]). 
- **Open-AutoGLM:** screenshot VLM + sensitive-op confirmation + **`Take_over`** [V]. 
- **OpenClaw Android:** accessibility + screen + screenshot node [V]; `cua-computer`. 

**Visual-only vs accessibility:** **visual-only can match/beat** (GUI-Owl-1.5 screenshot-only claims [C]; mobile-use screenshot-only ranking [C]) **but accessibility is cheaper + more reliable on Android + better for security; best = both.** **On OPPO A38:** accessibility-first + **cloud VLM** + screenshot downscale + **verification**. 

**Winner B explicitly = `droidrun/mobilerun`.** **License caveat:** **AGPL-3.0-or-later portal**; use **own Kotlin accessibility app** or **MIT-core ADB** for permissive HMX (D6). **Alternatives:** `X-PLUG/MobileAgent`, `IPADS-SAI/MobiAgent`, `MadeAgents/mobile-use`, `mobile-next/mobile-mcp`, `openclaw` node, `TencentQQGYLab/AppAgent`, `bytedance/UI-TARS`, `zai-org/Open-AutoGLM`. 

**Benchmarks (not equivalent; D3 §9):** AndroidWorld/AndroidLab claims; **Mobilerun ~91.4% [C]**, **MobileUse 75% screenshot-only [C]**, **GUI-Owl-1.5 SOTA [C]**, **MobiAgent [C]** — **not re-run; conditions differ.** 

---

## Q6. What is practical on an OPPO A38?

**Honest answer:** **cloud-brain + thin Android hands.** 

**PRACTICAL (on OPPO A38; Helio G85; limited RAM; no local LLM; ARM64; Android ~12 baseline [A/UV verify]):**
- **Kotlin/Compose native app**; **minSdk ok** (OpenClaw=31; portal=26) **if OS not downgraded**. 
- **OpenClaw fork + self-hosted Gateway** (gateway can run off-phone; phone is node/app). 
- **Cloud reasoning + cloud vision**; **provider abstraction + fallback**; **no local GPU**. 
- **AccessibilityService + screenshot + hierarchy**; **low-RAM** capture; **SQLite/Room light memory**; **cloud memory sync**. 
- **Foreground Service + WorkManager + FCM + user-approved + battery exemption + OPPO OEM settings**; **not** unbounded always-on. 
- **Gravity Guard** two-tier approval. 
- **Optional on-device** MobiMind-2B W8A8 **[C; not proven on A38; not mandatory]**. 

**NOT PRACTICAL on A38:** **mandatory on-device 9B/32B VLM**; **large local LLM**; **local GPU**; **heavy graph DB**; **AGPL-licensed commercial shipping without review**; **always-on unbounded background**; **multi-tenant-secure claims from OSS**; **every-app automation guarantee**. **OPPO A38 not physically tested [UV]; OEM killing [A].** 

---

## Q7. Should we fork one repository or combine multiple projects?

**Combine, but cleanly: fork ONE permissive base + ONE optional separate service + build the safety/memory/scheduling ourselves.** 

- **Fork `openclaw/openclaw` (MIT)** as core + Android + Gateway. 
- **Add `droidrun/mobilerun` (MIT core)** as **separate Android-execution service** *if* OpenClaw node insufficient; **own Kotlin portal** or **ADB** to avoid **AGPL**. 
- **Do NOT** fork a second brain; **reference** Mobile-Agent/Open-AutoGLM/MobiAgent/mobile-use; **plug** mem0/Graphiti/Letta/Cognee; **use** LangGraph engine pattern; **component** OmniParser; **MCP** mobile-mcp. 
- **Avoid combining** everything; **one brain; services isolated** (D6). 

**Not** "fork Mobilerun alone" (no personal-agent OS/memory/security parity). **Not** "OpenClaw alone" (add Gravity Guard + Android GUI depth + memory + vision + scheduler). **Not** "scratch everything" (wasteful). 

---

## Q8. What should we build from scratch?

**Build (not found in any OSS to required quality):** **Gravity Guard** (security/permissions/approval/**prompt-injection**/secrets/audit/emergency-stop/rollback); **Gravity Android Runtime** depth (OPPO-correct accessibility+screenshot+scheduling+RAM); **Gravity Scheduler** Android-correct; **Gravity Memory** embedded+sync+consolidation+privacy; **Gravity Vision** fusion+verification; **Gravity Cloud Gateway** routing+fallback+secrets+cost; **Gravity Planner** verified Planner-Executor-Verifier+adaptive+checkpoints; **Gravity Multi-Agent** isolation+dynamic creation+delegation+verifier; **Gravity Learning** preferences+procedural+replay; **Gravity Protocol**; **Gravity Observability** redaction; **Gravity Core**; **OPPO A38** profile+testing; **proprietary product/UX**. 

**Reuse:** verified agent-loop, checkpointing, MCP, node tools, provider exts, memory patterns, Android shell, GUI-VLMs. 

---

## Q9. What should we avoid?

- **Treating any OSS as production-secure / multi-tenant** (OpenClaw explicitly not [V]). 
- **Mandatory on-device LLM / 9B / 32B VLM on OPPO A38.** 
- **Single model / single provider** (no fallback). 
- **Silent high-risk autonomy** (send/pay/delete/install/security/private) **without explicit approval.** 
- **Prompt-injection / malicious-screen** assumptions; **secret leakage**; **ADB** trust naivete. 
- **Visual-only when accessibility is cheaper**; **screenshot-everything** on a low-RAM phone. 
- **AGPL-3.0-or-later portal shipped** in proprietary product without review (or as silent core). 
- **CC-BY-4.0** (AutoGen/OmniParser) **as if MIT/Apache.** 
- **Confusing model-license with code-license** (GUI-Owl/AutoGLM/MobiMind/ColorGUI/UI-TARS weights **UV**). 
- **Trusting repo/paper claims** (SOTA, %, 91.4, 75, on-device) **as independently verified.** 
- **Comparing benchmark scores across different conditions.** 
- **Over-combining** repos; **second agent brain.** 
- **Unbounded always-on background** on Android; **ignoring OPPO OEM.** 
- **Research-paper architectures as if shipped** (MobiAgent ClawMate/ClawMate, MobiMem, AgentRR, OpenClaw "computer use" direction [C/UV]). 
- **Not implementing Gravity Guard.** **Not verifying on a real OPPO A38.** **Fabricating facts.** 

---

## Q10. What exact foundation should HMX GravityAgent use?

**OVERALL WINNER — exact foundation:**

```
PRIMARY FORK (permissive):        openclaw/openclaw                     [MIT, V]   ← Winner A; core+gateway+Android+MCP+memory+cron+security+providers
BRAIN ENGINE (inside cloud):      keep OpenClaw agent-core  OR  langchain-ai/langgraph  [MIT, V]  ← Winner C; durable checkpoints + HITL
ANDROID DEVICE-CONTROL (add):     droidrun/mobilerun (MIT core) + OWN Kotlin accessibility portal / ADB  [MIT, V; AGPL portal NOT shipped]  ← Winner B; separate executor service (optional if OpenClaw node insufficient)
VISION MODELS (cloud):            GUI-Owl-1.5 [C] / AutoGLM-Phone-9B [C] / Qwen3-VL-class / Gemini / Claude / OpenAI  +  Android accessibility + screenshot + OmniParser-style parse [component CC-BY V]; optional MobiMind-2B W8A8 [C, UV, not on A38 mandatory]
MEMORY (pluggable):               Gravity Memory (SQLite/Room+FTS+small-vector+graph-lite) + OpenClaw memory-* [V] + optional mem0 [Apache V] / getzep/graphiti [Apache V] / cognee [Apache V] / letta [Apache V]; Postgres+pgvector server
EXTENSIBILITY:                    MCP + Agent Skills + plugin SDK + tool registry + mobile-mcp [V]; app cards [V]
MODEL ROUTER:                     Gravity Cloud Gateway + clawrouter pattern [V] + OpenAI-compatible + Gemini/Claude/OpenAI/Qwen/DeepSeek/Mistral/Groq/NVIDIA/OpenRouter + Ollama local-optional + fallback [V support; reliability UV]
BACKEND/ANDROID:                  Kotlin + Jetpack Compose; native Android; ARM64; no local GPU; cloud; TypeScript gateway; Postgres; WorkManager+FGS+FCM; Keystore; MIT/Apache [V]
SAFETY:                           BUILD Gravity Guard (two-tier approval + prompt-injection + secrets + audit + limits + emergency stop + sandbox); NOT rely on OSS multi-tenant claims [V honesty]
MULTI-AGENT:                      OpenClaw subagents/A2A [V] + Planner-Executor-Verifier + supervisor/worker + dynamic creation + MobiAgent reference [C] + LangGraph subgraphs [V]
PROACTIVE:                        Gravity Scheduler + src/cron [V] + Android-correct background + user-approved [+ClawMate C reference]; respect Android restrictions
OBSERVABILITY:                    OpenTelemetry + audit + redaction + replay [V patterns]
```

**Sequence (D7):** **Phase 0 done → fork + core → model+tools → memory → Android → vision → multi-agent → autonomy+recovery → skills+MCP → proactive → security hardening.** 

**One-line verdict:** **HMX GravityAgent should be built by forking OpenClaw (MIT), adding a permissive Mobilerun-style Android executor (own Kotlin portal; no AGPL), calling cloud GUI-VLMs through a Gravity Cloud Gateway, plugging pluggable memory (mem0/Graphiti-class), using MCP+Skills, and — most importantly — implementing its own Gravity Guard + Android-correct scheduling + verified Planner-Executor-Verifier + memory, all proven on a real OPPO A38, with every high-risk action user-approved.** 

---

## Appendix — what is verified vs not (honest)

**Verified [V]:** repo existence; licenses (MIT/Apache/CC-BY-4.0/AGPL corrections); language; `pushed_at`; stars(approx); source structure; agent-loop; Manager/Executor; checkpointing; MCP; memory module presence; Android app + minSdk; security model incl. **OpenClaw not multi-tenant**; Open-AutoGLM confirmation+takeover + `ModelConfig`; `ModelConfig` OpenAI-compatible; CI presence; test-file counts(approx); arXiv titles/authors/abstracts; provider *support* lists; portal AGPL; portal minSdk26. 

**Not verified [UV]:** built/run test suites; emulator; **OPPO A38**; open-issue counts; latest releases; **model-weights licenses**; exact memory depth; dynamic agent creation; Android background-policy compliance on OPPO; **pricing/context/rate-limits/tool-calling quality** of any provider; benchmark **independent** reproduction; **websearch/Papers-with-Code/Reddit**; external docs beyond in-repo. 

**Repo/paper claims [C] (not fact):** all SOTA/%/91.4/75/on-device/"proactive"/"ClawMate"/"MobiMind-on-device"/"pure on-device"/"ClawHub"/"AutoGLM accuracy". 

**No fabrication. No implementation. No repo modification. No commits/branches.** See **D1** for full methodology + quality statement; **D2** scoring; **D3** source audit; **D4–D7** design + stack + integration + roadmap.
