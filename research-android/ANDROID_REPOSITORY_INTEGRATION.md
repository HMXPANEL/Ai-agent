# ANDROID_REPOSITORY_INTEGRATION.md

**Research date:** 2026-11-28. Android-only integration strategy. [V]/[C]/[UV]/[A]. **Not implementation; no repo modified; no commits/branches. Not legal advice.**

---

## 0. Verdict

**Fork ONE Android-native permissive base; add reference components; build safety + multi-agent + memory + scheduling; NO PC Gateway; NO mandatory ADB.**

- **PRIMARY FORK:** **`wangzan101/Mika` (Apache-2.0, Kotlin/Compose, native Android APK, no PC, no ADB, cloud AI direct, accessibility, agent-loop, memory, safety, proactive, MCP, Skills, voice, minSdk29).** **Winner A + Overall.** 
- **REFERENCE-ONLY (not forked as core; not primary):** `IPADS-SAI/MobiAgent`, `ybblab/Droidance`, `niki914/zafiro`, `JMAN730/opendroid`, `tokenarc/open-jarvis`, `ManojDevarajulu/PocketAgent`, `xinzezhu/Open-AutoGLM-Android`, `iamr0s/Ruto-GLM`, `youichi-uda/droidpilot`, **excluded:** `openclaw/openclaw` (mandatory Gateway; not primary), `droidrun/mobilerun*`, `X-PLUG/MobileAgent`, `MadeAgents/mobile-use`, `zai-org/Open-AutoGLM`, `open-jarvis/OpenJarvis`, `microsoft/OmniParser`, model repos. 
- **NO** combining a second agent brain; **one** Android brain; **optional** device-control service pattern. 

---

## 1. What to FORK

**`wangzan101/Mika`** (Apache-2.0 [V]). Keep `app`, `core`, `plugins`, `apps`(no), `companions`(optional), `gradle`, `LICENSE`,`NOTICE`,`licenses`. **Rebrand HMX GravityAgent.** Keep verified `core.agent`, `core.model`, `core.screen`, `core.action`, `core.safety`, `core.learn`, `core.tool`, `core.mcp`, `core.proactive`, `core.trigger`, `MikaAccessibilityService`, `NoticeListenerService`, `EncryptedMemoryFile`. **Add Gravity modules** (below). **MIT/Apache proprietary-safe.** 

**Not** fork OpenClaw as primary (mandatory Gateway; not standalone; not multi-tenant). **Not** fork original Mobilerun/Open-AutoGLM/Mobile-Agent/mobile-use (Python+ADB+served model; reference). **Not** fork DroidPilot-only (not agent; needs MCP agent). 

---

## 2. REFERENCE-ONLY components (borrow patterns; do not fork as core)

| Component | License [V] | Borrow |
|---|---|---|
| **IPADS-SAI/MobiAgent** | Apache-2.0 | **multi-agent Planner/Decider/Grounder/Reflector [C]**; `MobiMem`; `AgentRR`; `MobiFlow`; on-device 2B W8A8 [C]; unified runner; native app pattern; honest model serving |
| **ybblab/Droidance** | Apache-2.0 | **pure-visual + `CompletionGroundingGate`,`CompletionReviewGate`,`CompletionRejectionCycleGuard`,`AgentProcessRecoveryCoordinator`,`EvidenceExtractorAgent`,`AgentTurnLedger`,`Grounding`,`CompletionCoverage`**; `core.device` |
| **niki914/zafiro** | MIT | **`agent-runtime`,`accessibility`, BYOK, Skills+MCP+memory, on-device shell/Python (not security-free), `remote-view`** |
| **youichi-uda/droidpilot** | MIT | **native UI tree + gestures + no-ADB + 18 tools + MCP device server**; **needs external agent**; reference Winner B engine |
| **ManojDevarajulu/PocketAgent** | AGPL-3.0 | **`AgentLoop`,`SECURITY_MODEL`,`ARCHITECTURE`, Keystore, `RiskyAction`, `zero backend` structure; model-API-external honesty**; AGPL caution |
| **JMAN730/opendroid** | Apache-2.0 file; GH `NOASSERTION` | native app + multi-LLM patterns; verify license |
| **tokenarc/open-jarvis** | MIT | patterns; claims UV |
| **xinzezhu/Open-AutoGLM-Android** | GPL-3.0 | native A11y + AutoGLM-VLM-API + no-ADB pattern; GPL |
| **original Open-AutoGLM** | Apache-2.0 | `PhoneAgent`, sensitive-op confirmation + `Take_over`, `ModelConfig` OpenAI-compatible; **not native; reference** |
| **MobiAgent `MobiMem`, `AgentRR`, `MobiFlow`, `MobiMind`** | Apache-2.0 + model UV | memory/acceleration/benchmark/model refs |
| **microsoft/OmniParser** | CC-BY-4.0; weights UV | screen-parsing; not core |
| **mem0 / Graphiti / Cognee / Letta** | Apache-2.0 | memory **server** reference; **not Android-native; not mandatory** |
| **OpenClaw** | MIT | security patterns (`safety`,`audit`,`approvals`,`turn-taint`,`net-policy`); **not primary**; **not multi-tenant** |
| **Mobilerun-portal** | AGPL-3.0-or-later | a11y pattern; **not shipped; own portal** |
| **mobile-next/mobile-mcp** | Apache-2.0 | MCP device server ref |

---

## 3. BUILD FROM SCRATCH (for HMX GravityAgent Android)

**Required even with Mika:** 
- **Gravity Guard** uniform two-tier approval + **prompt-injection/malicious-screen defense** + secrets + audit + limits + **emergency stop** + rollback; **don't** rely on partial `ConfirmationGate` alone. 
- **Gravity Multi-Agent** supervisor/worker + **dynamic creation + delegation + isolated workers + durable per-worker checkpoints + A2A** (not verified in Mika). 
- **Gravity Memory** **Room/SQLite + FTS + small vector + encrypted + Keystore + scope + undo + consolidation + user-inspectable/delete + optional sync**; **knowledge-graph-lite + optional Graphiti**; **Mika uses encrypted file [V]; HMX add Room.** 
- **Gravity Vision** hybrid a11y+screenshot+parse+OCR + **cloud VLM** routing + verification + fallback. 
- **Gravity Scheduler** **Android-correct** WorkManager + FGS + FCM + exact-alarm + push + OPPO + user-approved + resume; **don't assume** Mika's exact policy. 
- **Gravity Cloud Gateway** **app-internal** model router + provider abstraction + OpenAI-compatible + Anthropic/Gemini + **direct phone→cloud** + **secrets Keystore + no logs + fallback**; **no PC Gateway; optional remote not required.** 
- **Gravity Planner P/E/V explicit.** **Gravity Android Runtime** OPPO. **Gravity Learning.** **Gravity Protocol.** **Gravity Observability redaction.** **Proprietary UX.** **OPPO A38 testing.** 

---

## 4. Independent components / services (NOT mandatory PC)

- **None required.** App is self-contained. **Cloud AI provider** (network + key) optional-mandatory for strong reasoning (not a PC). **Optional self-hosted memory**; **optional remote model endpoint (OpenAI-compatible; NOT PC-required; app independently usable)**; **optional MCP server**; **optional relay** (Mika `companions`, not required); **optional on-device model** not required. **No PC Gateway.** 

---

## 5. License compatibility (proprietary HMX)

**Goal MIT/Apache.** 
| Component | License [V] | Proprietary OK? | Notes |
|---|---|---|---|
| **Mika (base)** | Apache-2.0 | **Yes** | `NOTICE`,`licenses`, attribution; keep; **rebrand** |
| zafiro | MIT | Yes | |
| Droidance | Apache-2.0 | Yes | |
| MobiAgent | Apache-2.0 | Yes | **model-weights UV** |
| OpenDroid | Apache-2.0 file; GH `NOASSERTION` | verify | file vs GH mismatch; get clarification |
| DroidPilot | MIT | Yes | reference |
| Open Jarvis | MIT | Yes | reference |
| original Open-AutoGLM | Apache-2.0 | Yes **+ "research/learning only" disclaimer [V]** verify | reference |
| Mobilerun-core ref | MIT | Yes | reference; **portal AGPL** |
| **OpenClaw** | MIT | Yes **but** mandatory Gateway | reference |
| **Open-AutoGLM-Android** | **GPL-3.0** | **Caution** | copyleft; legal review |
| **PocketAgent** | **AGPL-3.0** | **Caution** | network copyleft; legal review |
| **mobilerun-portal** | **AGPL-3.0-or-later** | **Caution** | not shipped |
| **Ruto-GLM** | badge Apache-2.0; **no LICENSE file [UV]** | **verify** | no file |
| **OmniParser** | **CC-BY-4.0** | **not permissive parity** | attribution; weights UV |
| **AutoGen** | **CC-BY-4.0** | not chosen | reference |
| **Model weights** (GUI-Owl/AutoGLM/MobiMind/ColorGUI/UI-TARS/Qwen...) | **[UV separate]** | **verify!** | **distinct from code** |
| **MCP/AndroidX/Compose/etc.** | per-lib | typical permissive | check NOTICE |

**Keep `NOTICE`,`THIRD_PARTY`,`licenses`,`ACCEPTABLE_USE`,`SECURITY`. No trademark. No fabricated compliance. Legal review before shipping proprietary.** 

---

## 6. Replaced components (in fork)

- Stock security → **add Gravity Guard**; no multi-tenant claims. 
- **Encrypted-file memory → add Room/SQLite + vector + graph-lite + sync** (keep encrypted + `SensitiveFilter`). 
- Single-agent → **add Gravity Multi-Agent**. 
- Basic scheduling → **Gravity Scheduler Android-correct + OPPO.** 
- `ModelRouter` → **harden Gravity Cloud Gateway + measured tool-calling + secrets.** 
- No ADB/PC requirement **kept** (not added). 
- Stock logging → **redacted audit.** 

---

## 7. Integration complexity

| Component | Complexity | Why |
|---|---|---|
| **Fork Mika** | **Med** | big Kotlin repo; rename; `app`+`core`; rebuild; no PC; Gradle; **not** trivial extract |
| **Gravity Android Runtime** | **Med** | a11y + screenshot + permissions + OEM + low-RAM; **real-device testing** |
| **Gravity Guard** | **Med-High (do well)** | security-critical; approval UX; injection |
| **Gravity Memory (Room+graph)** | **Med** | embedded + sync + privacy; `app/schemas` |
| **Gravity Multi-Agent** | **Med-High** | isolation + delegation + verification + not verified base |
| **Gravity Cloud Gateway** | **Med** | provider keys + routing + fallback + **measure tool-calling** + secrets |
| **Gravity Vision hybrid + cloud VLM** | **Med-High** | grounding + verify + fallback + low-RAM |
| **Scheduler Android-correct + OPPO** | **Med** | Android restrictions; not just timer |
| **MCP + Skills** | **Low-Med** | Mika already MCP; standard + sandbox + policy |
| **Native Compose UI** | **Low-Med** | exists in Mika |

---

## 8. Expected limitations

No guaranteed every-app automation; no offline strong AI; no local LLM on A38; no PC; **no mandatory ADB but no-ADB ≠ no permission prompts**; OPPO OEM; **not multi-tenant**; prompt-injection partial; no perfect rollback for high-risk; **licenses (GPL/AGPL/CC-BY/UV weights); provider changes/cost; OSS not production-secure by default; not tested on OPPO A38.** 

---

## 9. Exact Android implementation strategy

```
HMX GRAVITYAGENT ANDROID EDITION (native Kotlin/Compose APK)
└─ FORK wangzan101/Mika (Apache-2.0)                     [native Android app; core; no PC; no ADB; cloud AI direct]
   ├─ Gravity Core / Brain / Planner(P-E-V) / Verifier   [reuse + add; agent-loop; durable checkpoint]
   ├─ Gravity Android Runtime                            [MikaAccessibilityService + ScreenAccessibility + core.screen + core.action + core.device + FGS + WorkManager + Keystore + permissions + ARM64 + low-RAM + OPPO]
   ├─ Gravity Vision                                     [a11y + screenshot + parse + OCR + cloud VLM (GUI-Owl-1.5/AutoGLM/Qwen3-VL/Gemini/Claude/OpenAI-compatible) + verify + fallback; optional OmniParser; optional MobiMind-2B not mandatory]
   ├─ Gravity Actions                                    [core.action + core.tool + intents + app-launch + deep-links; NO ADB; NO PC; approved]
   ├─ Gravity Memory                                     [Mika learn.memory + encrypted → add Room/SQLite + FTS + small-vector + graph-lite + Keystore + scope + undo + consolidation + optional mem0/Graphiti sync; NOT on-device graph DB mandatory]
   ├─ Gravity Multi-Agent                                [BUILD supervisor/worker + dynamic + delegation + isolation + verifier; ref MobiAgent/Droidance; not verified in Mika]
   ├─ Gravity Skills                                     [core.mcp + ToolRegistry + plugins + skills + app-cards; MCP + Skills + sandbox; optional mobile-mcp]
   ├─ Gravity Scheduler                                  [core.proactive + core.trigger + NoticeListener + WorkManager + FGS + FCM + exact-alarm + push + OPPO + user-approved + resume]
   ├─ Gravity Guard                                      [BUILD two-tier + injection + secrets + Keystore + audit + limits + EMERGENCY STOP + rollback; safety.* + ConfirmationGate + Irreversible + RiskJudge + Approval base]
   ├─ Gravity Cloud Gateway                              [app-internal ModelRouter + provider abstraction + OpenAI-compatible + Anthropic/Gemini + fallback + secrets + cost; DIRECT phone→cloud; NO PC Gateway; optional remote not required]
   ├─ Gravity Learning · Gravity Observability           [learn.* + replay + ActionRecorder + EvidenceLedger + audit + redaction]
   └─ NO PC · NO mandatory ADB · NO mandatory local LLM · NO mandatory backend · cloud inference optional + direct
BUILD-FROM-SCRATCH: Guard, Multi-Agent, Room+graph memory, Scheduler glue, Vision fusion, Cloud Gateway hardening, P/E/V, Learning, OPPO tuning, proprietary product.
REFERENCE-ONLY: MobiAgent, Droidance, zafiro, DroidPilot, PocketAgent, Open-AutoGLM-*, MobiMind, GUI-Owl, AutoGLM, OmniParser, mem0, Graphiti, Cognee, Letta, OpenClaw(excluded primary), Mobilerun*, Mobile-Agent, mobile-use, original Open-AutoGLM.
```

**Sequence:** **Phase: fork + native core → direct cloud model + tools → Gravity Guard → Android runtime → vision → memory(Room+encrypted) → P/E/V → multi-agent → autonomy+recovery → MCP/Skills → proactive scheduler → security hardening + OPPO A38 test + GitHub APK CI.** **No PC; no mandatory ADB; no implementation started.** 
