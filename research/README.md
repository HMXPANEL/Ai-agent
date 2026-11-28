# HMX GravityAgent — Research Deliverables

**Research date:** 2026-11-28 · **Mode:** research only; **no implementation; no repository modified; no commits/branches.**
**Product:** HMX GravityAgent (Autonomous Personal AI Operating Agent), Android-first on **OPPO A38 (Helio G85, limited RAM, no local LLM)**, Kotlin + Jetpack Compose, cloud reasoning + lightweight on-device, GitHub CI/CD.

## Required documents (8)

| # | Document | File |
|---|---|---|
| 1 | Executive Research Report | [D1-executive-research-report.md](D1-executive-research-report.md) |
| 2 | Repository Comparison Matrix (26 candidates; weighted scoring) | [D2-repository-comparison-matrix.md](D2-repository-comparison-matrix.md) |
| 3 | Deep Source-Code Audit (top-5 + appendices; benchmarks §9) | [D3-deep-source-code-audit.md](D3-deep-source-code-audit.md) |
| 4 | HMX GravityAgent Architecture Proposal (14 modules) | [D4-hmx-gravityagent-architecture-proposal.md](D4-hmx-gravityagent-architecture-proposal.md) |
| 5 | Technology Stack | [D5-technology-stack.md](D5-technology-stack.md) |
| 6 | Repository Integration Strategy | [D6-repository-integration-strategy.md](D6-repository-integration-strategy.md) |
| 7 | Implementation Roadmap (Phases 0–10) | [D7-implementation-roadmap.md](D7-implementation-roadmap.md) |
| 8 | Final Engineering Verdict (10 direct answers) | [D8-final-engineering-verdict.md](D8-final-engineering-verdict.md) |

## Verdict (one paragraph)

No single repo is best at everything. **Winner A (best existing complete agent): `openclaw/openclaw` (MIT). Winner B (best Android device-control): `droidrun/mobilerun` MIT core + own Kotlin accessibility portal / ADB (NOT shipped AGPL portal); runner-ups `X-PLUG/MobileAgent`, `IPADS-SAI/MobiAgent`, `MadeAgents/mobile-use`, `mobile-next/mobile-mcp`. Winner C (best agent brain): OpenClaw agent-core OR `langchain-ai/langgraph` + mem0/Graphiti/Letta memory + AgentScope multi-agent; Android-brain reference `IPADS-SAI/MobiAgent`.** **Overall: fork OpenClaw (MIT) + add Mobilerun-style executor + cloud VLM via Gravity Cloud Gateway + pluggable memory + MCP/Skills + build Gravity Guard + Android-correct scheduler + verified Planner-Executor-Verifier + Gravity Memory; prove on OPPO A38; every high-risk action user-approved.** Details + honest [V]/[C]/[UV] in D8.

## Honesty key

**[V] verified** in cloned source / official docs / LICENSE / GitHub API / arXiv API · **[C] repository or paper claim** (not independently re-run) · **[UV] unverified** (not confirmable here; not invented) · **[A] assumption.**
**Corrections found:** `microsoft/autogen` = **CC-BY-4.0**; `microsoft/OmniParser` = **CC-BY-4.0**; `droidrun/mobilerun-portal` = **AGPL-3.0-or-later**; **model-weights licenses separate [UV]**.
**Not done:** build/run tests; emulator; physical OPPO A38; independent benchmark re-run; pull open-issue counts; scrape Reddit/Papers-with-Code; `websearch` (HTTP 402 here). Discovery used **GitHub Search API + raw + shallow clones + arXiv API**. 

## Research snapshots

Unmodified shallow clones for inspection only, in `/tmp/opencode/work` (outside workspace): `openclaw`, `mobilerun`, `mobilerun-portal`, `MobileAgent`, `Open-AutoGLM`, `MobiAgent`, `mobile-use`, `langgraph`, `mem0`, `OpenJarvis`. **No changes; nothing committed.**
