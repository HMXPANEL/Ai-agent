# Document 5 — Technology Stack Recommendation

**Research date:** 2026-11-28. Recommendations grounded in verified repo evidence (D1–D3). **Provider facts that change (pricing, model names, context, rate limits, tool-calling quality) are `[UV]` — verify live at build time.** Not implementation. 

Legend: **[V]** verified in source/docs · **[C]** claim · **[UV]** unverified · **[A]** assumption.

---

## 1. Android framework

**Choice: Native Android.** `Kotlin` + **Jetpack Compose** + **Material 3**; **Gradle (Kotlin DSL)**; **Coroutines/Flow**; **Jetpack** (`ViewModel`, `Room`, `DataStore`, `WorkManager`, `Navigation`, `Lifecycle`, `Keystore`, `Hilt`/Koin); **ARM64**. 
- **Why:** brief preference; **OpenClaw Android already Kotlin/Compose** (`kotlin.compose`, minSdk31/compileSdk37/targetSdk36) [V]; best **AccessibilityService**, **screenshot**, **notifications**, **foreground service**, **Keystore**, **runtime permissions**, **native performance/RAM** on Helio G85; **no JS bridge weight**. 
- **minSdk:** choose for OPPO A38 (OpenClaw=31; Mobilerun-portal=26) [V]; **device OS can't be exceeded [A]**; **compile/target latest**. 
- **Not** Flutter/React Native for the core (RAM + accessibility control + Kotlin-native fork); **[A]** hybrids rejected. **Cross-platform future:** keep contracts (`Gravity Protocol`) platform-neutral; share cloud; **Kotlin Multiplatform** optional [UV].

## 2. Programming languages

- **Android app + Gravity modules:** **Kotlin**. 
- **Cloud Gateway / backend:** **TypeScript (Node)** (aligns OpenClaw; MCP ecosystem) **or** **Kotlin/JVM**; pick one. OpenClaw core is TS [V]. 
- **Android execution service (if separate):** **Kotlin** (own portal, permissive) **or** reuse Mobilerun portal (**AGPL**) [V]; **Python host** reference (Mobilerun/Open-AutoGLM) [V]. 
- **Tooling/CI:** **Shell**, **Docker**, **GitHub Actions**. 
- **Avoid mandatory Python-on-device.**

## 3. Agent framework (Gravity Brain / orchestration)

**Primary: fork `openclaw/openclaw` (MIT) agent-core + Gateway** [V] (Winner A; D6). **Engine choice inside Gravity:** 
- **Reuse OpenClaw agent-loop**; **or** run **`langchain-ai/langgraph` (MIT)** [V] in cloud for **durable checkpointed graphs + HITL** (Winner C; D3-C). 
- **Reference:** **MobiAgent** multi-agent [C]; **AgentScope** [V]; **AutoGen/CrewAI** patterns [V]; **Semantic Kernel / Google ADK / OpenAI Agents SDK** [V]. 
- **Implement Gravity Planner/Verifier + Gravity Guard + Android-correct scheduling ourselves.** 
- **Not** ship a bare "chatbot SDK."

## 4. Database

- **On-device:** **SQLite** via **Room**; **FTS**; **encrypted** (SQLCipher **[UV]**); small **vector index** (custom + `sqlite-vec` **[UV]**); **DataStore** for prefs; **Keystore** for secrets. **Room DB** pattern matches OpenClaw Android (`ClientStateDatabase`,`GatewayCacheDatabase`) [V]. 
- **Cloud/self-host:** **PostgreSQL** (+ **pgvector**); for graph memory **Neo4j/FalkorDB/Neptune** (Graphiti) [V] **server**, not on phone. 
- **Checkpoints (LangGraph):** **SQLite** dev / **Postgres** prod `checkpoint-sqlite`/`checkpoint-postgres` [V]. 
- **RAM discipline for A38.**

## 5. Memory engine (see D4 §4)

- **Start:** OpenClaw `memory-*` [V] + own **Gravity Memory** (SQLite/Room + FTS + small vector + graph-lite); **hybrid on-device + cloud sync**. 
- **Add later:** **mem0** (Apache-2.0; semantic+episodic+graph; self-host) [V] **or** **Zep Graphiti** (Apache-2.0; **temporal knowledge graph**) [V] **or** **Cognee** (Apache-2.0; graph+vector) [V] **or** **Letta** (Apache-2.0; self-editing blocks) [V]. 
- **Procedural memory** + **experience replay / AgentRR** [C] + **app cards** [V]. **Consolidation** + **preference learning** in Gravity Learning. 
- **Not** mandatory heavy graph DB on OPPO A38.

## 6. Vector search

- **On-device light:** `sqlite-vec` / custom cosine over small set / Room FTS **[UV availability]**; **no heavy local embedding model on A38**; **cloud embeddings**. 
- **Server:** **pgvector**; **LanceDB** (OpenClaw `memory-lancedb` [V]; mem0) ; **Qdrant/Chroma/Milvus/Weaviate** **[UV]**; **Graphiti** uses graph DB. **Retrieval = vector + keyword + graph + recency + scope.**

## 7. Model router (Gravity Cloud Gateway; see §10 + D4 §12)

- **OpenClaw `clawrouter` + `model-catalog-core` + provider extensions** [V]; or **LiteLLM**-style **[UV]**; **custom OpenAI-compatible**. 
- **Route** by: task type (reasoning vs vision vs tool-calling vs cheap), **stakes**, **latency**, **cost**, **context size**, **privacy**; **fallback chain**; **retry/backoff**; **rate-limit**; **streaming**; **secret management**. 
- **Default policy:** **cheap/local for trivial**, **strong reasoning for planning/verification**, **strong VLM for grounding**, **never send secrets**, **local-only mode** optional. **No verified OSS auto-router with measured benchmarks** [UV] (D1 §3.9). 
- **Do not** assume one model for everything. (Brief.)

## 8. Vision models (Gravity Vision; D4 §5)

- **Open GUI VLMs [C weights; license UV]:** **GUI-Owl-1.5** (Qwen3-VL; **2B/4B/8B/32B/235B**; Instruct/Thinking; served via Bailian/ModelScope/vLLM/OpenAI-compatible) [C]; **AutoGLM-Phone-9B / -Multilingual (9B)** [C]; **MobiMind** (2B W8A8 / 4B / Reasoning-4B) [C]; **ColorGUI-32B** + **ColorMobileAgent** [C]; **UI-TARS** [V repo]; **Qwen3-VL** [C]; **OmniParser** screen-parsing component (**CC-BY-4.0**; weights **[UV]**) [V]. 
- **Closed APIs [UV pricing/limits; verify tool-calling + vision]:** **Google Gemini** (multimodal; OpenClaw `google*`/`gemini` ext) ; **OpenAI** (GPT vision + computer-use [C]; OpenClaw `openai`) ; **Anthropic Claude** (vision + computer-use [C]; OpenClaw `anthropic`). 
- **On OPPO A38:** **cloud VLM**; accessibility-first; **screenshot downscale**; **screenshot-only fallback**; **optional** small on-device (MobiMind-2B W8A8 [C]) **not mandatory**. **Model weights licenses [UV].**

## 9. Tool protocol

- **Model Context Protocol (MCP)** as the **primary tool standard**; **client + server**; **dynamic discovery**; **Agent Skills**; **plugin SDK**; **tool registry**; **function calling**; **tool-call-repair**; **secure sandboxed execution**. [V OpenClaw `src/mcp`,`mcp-relay`,`mcp-events`,`plugin-sdk`,`skill-workshop`,`tool-call-repair`; Mobilerun `mcp`; `mobile-next/mobile-mcp`; `anthropics/skills`; OpenJarvis `mcp`,`skills`.] 
- **Android device control** exposed as **node tools / MCP** (OpenClaw node [V]; **mobile-mcp** [V]; Mobilerun `tool_registry`+`mcp` [V]). 
- **Gravity Skills** package = tools + prompts + (optional) policy; **least privilege**.

## 10. AI model infrastructure — provider comparison (honest)

**What's verified:** which providers each framework *supports* (extensions/config) and *API shape* (OpenAI-compatible). **What's NOT verified:** current price, exact model IDs, context windows, throughput, rate limits, **tool-calling reliability**, **reasoning quality**, **SLA**, **data policy**. **Those change; measure yourself.** No live calls made. **[UV]**

| Provider | API shape | Verified integration evidence | Vision | Tool-calling | Reasoning | Cost / hardware | Local/cloud | Fallback |
|---|---|---|---|---|---|---|---|---|
| **Google Gemini** | own + **OpenAI-compat** [UV] | OpenClaw `google*`/`gemini` ext [V]; Mobilerun Gemini [C]; MobiAgent Gemini [C]; Mobile-Agent Bailian/ModelScope [C] | **strong** [C/UV reliability] | **strong** [C/UV] | strong [C/UV] | **[UV price]**; cloud | cloud (+ **Gemma** local [UV]) | chain member |
| **OpenAI** | OpenAI native | OpenClaw `openai` [V]; Mobilerun [C]; `openai-agents-python` [V]; **OpenAI-compatible** is the common denominator [V] | **strong** [C/UV] | **strong** [C/UV]; computer-use [C] | **strong** [C/UV] | **[UV price]**; cloud | cloud | chain member; base for `custom` |
| **Anthropic Claude** | own | OpenClaw `anthropic` [V]; Mobilerun Anthropic [C]; `claude` computer-use [C]; smolagents/others [V] | **strong** [C/UV] | **strong** [C/UV] | **strong** [C/UV]; long context [C] | **[UV price]**; cloud | cloud | chain member |
| **DeepSeek** | **OpenAI-compatible** | OpenClaw `deepseek` [V]; Mobilerun DeepSeek [C]; AutoGLM examples [C] | **[UV]** (text-strong; vision not assumed) | good [C/UV] | strong reasoning [C/UV]; cheap [C/UV] | **low cost [C/UV price]**; cloud | cloud | good cheap member |
| **Qwen** | OpenAI-compatible | OpenClaw `qwen` [V]; **Qwen3-VL** GUI-Owl base [C]; `Qwen`-VL [C]; Alibaba Bailian [C]; MobiAgent Qwen-VL [C] | **strong VLM** [C/UV] | good [C/UV] | good [C/UV] | cloud + **local/self-host** [C]; `agentscope-java` [V] | **both** | member; basis for GUI-Owl |
| **NVIDIA Nemotron** | OpenAI-compatible [UV] | OpenClaw `nvidia` [V]; NVIDIA-led security maintainers [V]; `NVIDIA` NIM [UV] | **[UV]** | **[UV]** | **[UV]**; Nemotron models [C/UV] | cloud **or self-host on GPU** [UV] | **both** | member; **not for A38** |
| **Mistral** | own + OpenAI-compat | OpenClaw `mistral` [V]; Mistral API [UV] | **[UV]** (some VLM [C/UV]) | good [UV] | good [UV]; **open weights** [C/UV] | cloud + **local** [C/UV]; small models [C/UV] | **both** | member; optional local |
| **Groq** | **OpenAI-compatible** | OpenClaw `groq` [V]; **Groq-hosted inference**; **very low latency [C/UV]** | **[UV]** (model-dependent) | **[UV]** | model-dependent [UV] | **[UV price]**; **fast inference [C]** | cloud | **low-latency member** |
| **OpenRouter** | **OpenAI-compatible aggregator** | OpenClaw `openrouter` [V]; Mobilerun OpenRouter [C]; MobiAgent OpenRouter [C] | model-dependent [UV] | model-dependent [UV] | model-dependent [UV] | **pay-per-model [UV]**; **routing/fallback [C/UV]** | cloud | **aggregator + fallback** |
| **Ollama** | **OpenAI-compatible local** | OpenClaw `ollama` [V]; Mobilerun Ollama [C]; `base_url` pattern [V]; **no API key** [V] | **model-dependent; small VLMs [C/UV]** | model-dependent [UV] | model-dependent [UV]; **small models weak [A]** | **local CPU/GPU; NOT on OPPO A38 [A]**; **no cloud cost [A]** | **local** (server) | **local fallback**; **not mandatory** |
| **Custom OpenAI-compatible endpoint** | **OpenAI-compatible** | **`base_url`+`api_key`+`model` everywhere** [V e.g. Open-AutoGLM `ModelConfig`]; OpenClaw custom; Mobilerun; **vLLM/llama.cpp/LocalAI** [UV] | depends on served model | depends | depends | depends (self-host GPU **not A38**) | **both** | **Gravity Cloud Gateway target** |

**Model routing / auto-selection:** **implemented partially** (OpenClaw `clawrouter`; OpenRouter; per-agent provider) [V]; **not** verified cost-optimal auto-router [UV]. **Vision + tool-calling reliability:** **must measure** per provider/model on HMX tasks; **not** assume. **Cost optimization:** route cheap↔strong; **cache**; **batch**; **local fallback**; **never compromise safety**. **Cloud vs local:** **cloud-first for A38**; **local optional via Ollama/vLLM on a separate host**; **never require local GPU on phone**. **Fallback:** ordered chain + retry + local + ask user. **Provider abstraction:** **Gravity Cloud Gateway** + OpenAI-compatible + MCP.

**Firm guidance for OPPO A38:** **do not** run 9B/32B VLM or any LLM on-device. **Cloud** Gemini/Claude/OpenAI/Qwen3-VL-class **or** self-hosted vLLM **off-phone** + **MobiMind-2B W8A8 optional**. 

---

## 11. Backend

- **Gateway:** **OpenClaw Gateway** (self-host; Docker; fly.toml) [V] **or** own **TypeScript/Kotlin service**. 
- **APIs:** **REST/JSON + streaming (SSE/WebSocket)**; **gateway protocol** [V]; **MCP**. 
- **Auth:** **pairing** + **scoped tokens** + **TLS** + **cert pinning** (OpenClaw) [V]; **OAuth/OIDC** for users; **Keystore** on device; **server-side provider keys**; **read-only vs writable**; **admin scope**. 
- **Jobs:** **WorkManager** device-side + **server job queue** (durable); **cron** (OpenClaw `src/cron` [V]); **retries**. 
- **Deployment:** **Docker**, **GitHub Actions CI/CD**, **staging**, **secrets**, **health checks**, **rate limits**, **observability**. 

## 12. Authentication

- **Device pairing** (QR/setup/manual; encrypted) [V]; **scoped credentials**; **revocation**; **TLS pinning** [V]; **Keystore**; **biometric lock** [V]; **OAuth/OIDC**; **no secrets in logs/repo**; **approval tokens**; **read-only vs writable**; **admin**. 

## 13. Background execution (Android-correct; D4 §10)

- **WorkManager** (deferrable, persistent) + **JobScheduler** + **Foreground Service** (long tasks; declared type; notification) + **expedited** + **FCM push** + **exact-alarm (restricted)** + **battery-optimization exemption** + **`BOOT_COMPLETED`**; **respect Android 12+/13+ background, Doze, standby buckets**; **resume after process death**; **OPPO OEM killers [A]**. **Not** unbounded always-on. **[V patterns; Android-policy compliance UV.]**

## 14. Monitoring (Gravity Observability)

- **OpenTelemetry**; **structured logs**; **traces** (OpenClaw `src/audit`,`agent-event-audit` [V]; Mobilerun Phoenix/Langfuse [V]; **OpenJarvis `telemetry`/`traces`** [V]); **audit log**; **replay/trajectory**; **metrics** (latency, cost, success, retries, **tool-call reliability**, **memory**); **secret redaction**; **crash reporting**; **user-visible action log + approvals + emergency stop**; **offline buffering**; **don't break agent on telemetry failure**.

---

## 15. Why every selection is appropriate (summary)

- **Native Android/Kotlin/Compose:** best OPPO A38 perf/RAM + accessibility + security + brief. 
- **OpenClaw fork (MIT):** most complete verified foundation + native Android + gateway + MCP + memory + cron + security + providers. 
- **Cloud-first models + Gravity Cloud Gateway + OpenAI-compatible + optional Ollama:** no local GPU on A38; provider abstraction + fallback + cost. 
- **Cloud VLM + accessibility + screenshot + OmniParser-style parse:** robust vision without on-device model; fallbacks. 
- **SQLite/Room + FTS + small vector + Postgres/pgvector server + optional mem0/Graphiti/Cognee/Letta:** efficient on phone; strong memory off-phone; pluggable. 
- **MCP + Skills + plugin SDK:** dominant open extensibility; secure. 
- **WorkManager/FGS/FCM + Android-correct scheduling:** proactive within Android limits. 
- **OpenTelemetry + audit:** safe, debuggable autonomy. 
- **Gravity Guard + two-tier approval + prompt-injection defense + Keystore:** security (OpenClaw not multi-tenant). 
- **LangGraph/OpenClaw agent-core + Planner-Executor-Verifier + checkpoints:** reliable long-horizon. 

**Not chosen / why:** bare CrewAI/AutoGen-only (no Android; AutoGen CC-BY); SWE-agent/OpenHands (software-eng, not personal Android); pure-UI-TARS (vision, light orchestration); OmniParser (component, CC-BY); **mandatory on-device LLM** (A38 can't); **AGPL portal as sole shipped component** (license; D6); **single provider** (no fallback). See **D8 Q9 what to avoid.**
