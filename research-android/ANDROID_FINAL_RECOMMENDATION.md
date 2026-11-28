# ANDROID_FINAL_RECOMMENDATION.md

**Research date:** 2026-11-28. **HMX GravityAgent — Android Edition.** Evidence-based. **No implementation; no repo modified; no commits/branches.** [V]/[C]/[UV]/[A]. Full evidence: ANDROID_* docs. **No physical OPPO A38 test; no build; no benchmark re-run. Not legal advice.**

---

## 12-point requirement check (from §11/§12)

### The 10 questions, answered directly

**Q1. Which existing repository should we fork?**
**`wangzan101/Mika`** (`https://github.com/wangzan101/Mika`, **Apache-2.0 [V]**, **Kotlin + Jetpack Compose**, **native Android**, ~10k★ [C], pushed 2026-11-28 [V]). Strongest verified Android-native autonomous agent. **Fork it; rebrand HMX GravityAgent.** (Add references; don't combine a second brain.)

**Q2. Is it an actual Android application?**
**Yes [V].** Real `app/`, `AndroidManifest.xml`, Gradle + `gradlew`, `kotlin.compose`, **APK** (`releases`, `assemble*`), `MainActivity`, Android lifecycle, **`MikaAccessibilityService`**, **`NoticeListenerService`**, **ForegroundService**, native Android UI. **Not** a PC app + companion. (§A.)

**Q3. Can it be installed directly on OPPO A38?**
**Designed to [V structure]; not physically verified [UV].** **Kotlin/Compose APK**; **ARM64**; **minSdk 29** [V] **≤ OPPO A38 API if Android ≥10 / not downgraded**; **no PC; no ADB; no local GPU; no local LLM; cloud AI**; **Android permissions user-granted**; **OPPO OEM restrictions [A/UV]**; **check actual Android version/RAM on device.** **Do not claim physical compatibility.** (ANDROID_COMPATIBILITY_OPPO_A38.)

**Q4. Can it independently control Android applications?**
**Core is designed for it [V]; not every app guaranteed; not OPPO-tested.** `MikaAccessibilityService`, `ScreenAccessibility`, `core.screen`, `core.action`, `core.cap`, `core.capability`, `core.device`, `core.tool`, **tap/swipe/scroll/type/back/home/app-launch/intents/deep-links**, **hidden background screen**, cross-app [C/V]; **hybrid a11y + screenshot + cloud VLM**; **re-observe + verify + recover**; **human takeover/approval**. **Some apps block (`FLAG_SECURE`, custom, secure keyboards, system screens); accessibility user-enabled; high-risk approval; no every-app guarantee.** 

**Q5. Does it require a PC?**
**No.** Mika native app; **no PC to start/receive/understand/interact/execute-permitted/maintain-memory/display-status/stop**; **phone→cloud directly**; **optional `companions`/relay not required**; **no PC-hosted Gateway.** **Strict exclusion satisfied.** (Contrast excluded OpenClaw/mandatory-Gateway + Python-ADB projects.) 

**Q6. Does it require ADB?**
**No [V].** Mika uses **AccessibilityService**, not ADB; no PC/ADB; **no root**. (ADB-based original Mobilerun/Open-AutoGLM/Mobile-Agent/mobile-use are **reference-only, excluded primary**. `DroidPilot` no-ADB but needs external MCP agent; not our choice.) **Optional ADB-style backend not required.** 

**Q7. Does it require a separate server?**
**No mandatory server [V].** Mika app standalone; **cloud AI provider** (network + key) optional-mandatory for strong reasoning — **a cloud API is not a PC/server you host; app remains independently installable + usable**; **optional** self-hosted backend / memory / remote model endpoint / MCP / relay **not required.** **No PC Gateway.** (OpenClaw = **mandatory Gateway → excluded**.) 

**Q8. Can cloud AI replace local LLM inference?**
**Yes.** Mika calls **cloud directly** (`Anthropic`,`Gemini`,`OpenAiCompat`,`Responses`, **OpenAI-compatible base URL**, `ModelRouter`,`Failover`,`CircuitBreaker`,`KeyPool`,`KeyRotation`); **no local LLM; no local GPU; no on-device 9B/32B; OPPO A38 can't run big local models.** **Cloud vision** for screenshots; accessibility-first; downscale. **Optional local model NOT required.** **Privacy/secret caveats** (screen text → provider; key Keystore; no secret leak). 

**Q9. Does it support long-term memory?**
**Yes, Android-native [V].** `core.learn.memory.*`, `MemoryStore`, `MemoryExtractor`, `MemoryIndex`, `TaskMemory`, `ProfileStore`, `SensitiveFilter`, **encrypted `EncryptedMemoryFile`**, **undo**, `learn.skills`,`learn.replay`,`learn.teach`,`learn.knowledge`, **memory consolidation** (`CompactionPolicy`,`ContextCompressor`,`HistoryPruner`,`ContextLimits`), **user preferences**, **procedural**; **local persistence; offline; user-inspectable**. **Caveats [V]:** **core memory = encrypted file, not Room**; **no verified temporal knowledge graph in Mika**; **no on-device embedding LLM**; **add Room/SQLite + optional Graphiti/mem0 sync + graph-lite**; **no secret memory.** 

**Q10. Can we extend it into a multi-agent autonomous assistant?**
**Yes; partly verified, rest build.** Mika single-agent `AgentLoop` + `core.frontdesk`,`PersonalAgent`,**MCP server**,`plugins`,`Skills`,**`safety.verify.Verifier`**,`EvidenceLedger`,**`safety.gate.ConfirmationGate`**,`core.trigger`,`core.proactive`,`core.learn` → **foundation.** **No explicit multi-agent supervisor verified in Mika [UV].** **Add Gravity Multi-Agent** (supervisor/worker, P/E/V, dynamic creation, delegation, isolation, A2A, durable checkpoints); **borrow MobiAgent [C] + Droidance `EvidenceExtractorAgent` + MCP.** **Honest.** 

**Q11. What must be developed ourselves?**
- **Gravity Guard** uniform security/policy + **high-risk approval** + **prompt-injection/malicious-screen defense** + secrets + audit + limits + **emergency stop** + rollback. 
- **Gravity Multi-Agent** supervisor/worker + dynamic creation + delegation + isolation + verifier + durable per-worker checkpoint. 
- **Gravity Memory** **Room/SQLite + encrypted + Keystore + FTS + small vector + graph-lite + scope + consolidation + optional sync + Graphiti/mem0**; (Mika encrypted file base). 
- **Gravity Vision** hybrid a11y+screenshot+parse+OCR + **cloud GUI-VLM routing** + verification + fallback. 
- **Gravity Scheduler** **Android-correct** WorkManager + FGS + FCM + exact-alarm + push + **OPPO** + user-approved + resume; (don't assume policy). 
- **Gravity Cloud Gateway** hardened app-internal router + provider abstraction + secrets + measured tool-calling + cost + fallback (Mika `ModelRouter` base; **no PC**). 
- **Gravity Planner explicit P/E/V + adaptive + autonomous workflow generation.** 
- **Gravity Learning** preferences + procedural + replay; **never weaken Guard.** 
- **Gravity Android Runtime** OPPO A38 tuning + low-RAM + lifecycle + `minSdk`; **Gravity Protocol; Observability redaction; proprietary product; OPPO testing.** 
- **(License/process)** keep NOTICE/attribution; **legal review; model-weights license check.** 

**Q12. What is the exact Android implementation strategy?**
```
1) FORK wangzan101/Mika (Apache-2.0; Kotlin+Compose native Android) → rebrand HMX GravityAgent Android.
2) Keep NO-PC / NO-ADB / NO-local-LLM / cloud-direct core. Verify minSdk≤OPPO A38; ARM64; no native-LLM dep.
3) Rebrand app; keep MikaAccessibilityService + NoticeListenerService + FGS; verify permissions; minimal; low-RAM.
4) Wire cloud AI DIRECT (Anthropic/Gemini/OpenAI-compatible; ModelRouter+Failover; Keystore; no PC Gateway; no secret leak).  [Phase model+tools]
5) Add Gravity Guard FIRST: two-tier LOW/HIGHER; approval; injection; secrets; audit; limits; EMERGENCY STOP; rollback. 
6) Harden Gravity Android Runtime (a11y+screenshot+parse; hybrid; verify; recover; OPPO; battery; background-correct).
7) Memory: keep Mika encrypted; add Room/SQLite + encrypted + FTS + small-vector + graph-lite + scope + undo + consolidation; optional sync; no secrets. 
8) Vision: cloud GUI-VLM (GUI-Owl-1.5/AutoGLM/Qwen3-VL/Gemini/Claude/OpenAI-compatible) + a11y + screenshot + verify + fallback; optional OmniParser; optional MobiMind-2B not mandatory. 
9) Planner–Executor–Verifier explicit; durable checkpoint; resume; bounded; no false-done. 
10) Multi-agent: supervisor/worker + P/E/V + dynamic + delegation + isolation + verifier + A2A; ref MobiAgent/Droidance; MCP. 
11) Skills/MCP: core.mcp + ToolRegistry + plugins + skills + app-cards + sandbox + least-privilege. 
12) Proactive: core.proactive + trigger + NotificationListener + WorkManager + FGS + FCM + exact-alarm + push + OPPO + user-approved + resume. 
13) Scheduler-aware; no unbounded always-on; notify. 
14) GitHub Actions → assembleRelease + sign + test (emulator + real OPPO A38) → APK artifact. NO PC runtime. 
15) Security hardening + testing + OPPO A38 real-device + no-secret + audit + emergency-stop + injection. 
```

---

## Five Android winners (concise; full in ANDROID_EXECUTIVE_REPORT)

- **WINNER A — Best complete Android autonomous AI assistant:** **`wangzan101/Mika`.** 
- **WINNER B — Best native Android device-control engine:** **Mika `MikaAccessibilityService`+`ScreenAccessibility`+`core.screen`+`core.action`**; standalone **`youichi-uda/droidpilot`** (not agent; needs MCP agent); visual **`ybblab/Droidance.core.device`.** 
- **WINNER C — Best Android agent intelligence & multi-agent architecture:** **`IPADS-SAI/MobiAgent`** (+Mika `core.agent` + Droidance `core.agent`; **multi-agent in MobiAgent [C], not verified in Mika [UV]**). 
- **WINNER D — Best Android visual intelligence:** **`ybblab/Droidance`** (+Mika `core.screen` + MobiAgent `Grounder` + cloud VLM + OmniParser-style). 
- **WINNER E — Best Android memory:** **Mika** (encrypted `learn.memory` + profile + task + sensitive filter + undo + learn) **or MobiAgent `MobiMem`;** + **Room/SQLite + optional Graphiti.** 
- **OVERALL WINNER — Best practical foundation for HMX GravityAgent Android Edition:** **fork `wangzan101/Mika` (Apache-2.0, Kotlin/Compose, native Android, no PC, no mandatory ADB, no mandatory local LLM, cloud-direct, accessibility, agent-loop, memory, safety, proactive, MCP, Skills, voice) + smallest additions (Gravity Guard, Gravity Multi-Agent, Room+encrypted memory + optional Graphiti, hybrid cloud VLM, Android-correct scheduler, Android-native cloud gateway, OPPO A38 tuning); reference MobiAgent/Droidance/DroidPilot/zafiro/PocketAgent; exclude OpenClaw-as-primary + Python-ADB + desktop; no PC.** 

---

## Strict exclusion re-check (final)

**Primary NOT:** Windows/Linux/macOS-only · desktop-only · browser-only · **Python CLI requiring PC** · **ADB-only desktop automation** · **remote-control requiring permanently connected computer** · **desktop Gateway + Android companion (OpenClaw)** · **research-only w/o realistic Android path.** **Mika passes; reference-only listed.** **Cloud inference allowed; phone→cloud; no PC; no mandatory ADB; no mandatory local LLM; no mandatory backend; optional cloud backend if app independently installable.** 

---

## Honest final caveats

**Not built; no APK produced; no emulator; no physical OPPO A38; no test run; no benchmark independently reproduced; claims [C]; UV; no implementation; no repo modified; no commits/branches; no legal advice.** **No fabricated features/scores.** **Android-version/RAM/OPPO OEM unverified; accessibility reliability varies; no every-app guarantee; no multi-tenant claim; prompt-injection partial; model-weights licenses UV; GPL/AGPL caution.** **Verify on a real OPPO A38 + real apps before shipping.** 

---

## Appendix — verified clone snapshots (unmodified, in /tmp; not workspace)
`Mika`, `opendroid`, `Droidance`, `zafiro`, `open-jarvis`(tokenarc), `PocketAgent`, `Open-AutoGLM-Android`, `Ruto-GLM`, `droidpilot`, `MobiAgent`, `mobilerun`, `mobilerun-portal`, `MobileAgent`, `Open-AutoGLM`, `mobile-use`, `OpenJarvis`, `openclaw`, `langgraph`, `mem0`. **No changes; nothing committed.** 

**Bottom line:** **Build HMX GravityAgent Android Edition as a native Kotlin/Compose APK by forking `wangzan101/Mika`, keeping its no-PC + no-ADB + cloud-direct + AccessibilityService + agent-loop + memory + safety + MCP + Skills, and adding a strict Gravity Guard + multi-agent + Room-encrypted memory + hybrid cloud-vision + Android-correct proactive scheduler + OPPO-A38 tuning — no PC, no mandatory ADB, no local LLM, no mandatory backend.** 
