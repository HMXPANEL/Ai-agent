# HMX GravityAgent — Android Edition Research

**Research date:** 2026-11-28 · **ANDROID-ONLY.** Research only; **no implementation; no repo modified; no commits/branches.**

**Critical requirement honored:** target is a **fully functional ANDROID APPLICATION installed directly on the phone**, with **device-interaction runtime on Android**; **no PC/laptop mandatory; no PC-hosted Gateway; no mandatory ADB; no mandatory local LLM; cloud inference allowed (phone→cloud directly); optional cloud backend if app independently installable.** **OPPO A38 (Helio G85, ARM64, limited RAM); Kotlin + Jetpack Compose native; Android AccessibilityService; Room/SQLite; GitHub Actions APK.** 

**Strict exclusions:** desktop-only / browser-only / Python-CLI-PC / **ADB-only-desktop** / remote-requires-PC / **desktop Gateway + Android companion** / research-only → **reference-only, not primary.** 

## 10 required documents

| # | Document | File |
|---|---|---|
| 1 | Android Executive Report | [ANDROID_EXECUTIVE_REPORT.md](ANDROID_EXECUTIVE_REPORT.md) |
| 2 | Android Repository Comparison (10 Android-native; Android-only scoring; exclusions) | [ANDROID_REPOSITORY_COMPARISON.md](ANDROID_REPOSITORY_COMPARISON.md) |
| 3 | Android Source-Code Audit (top-10; manifest/gradle/services/loop/memory/security/CI/license; extras OpenClaw/Mobilerun ref) | [ANDROID_SOURCE_CODE_AUDIT.md](ANDROID_SOURCE_CODE_AUDIT.md) |
| 4 | Android Device-Control Analysis | [ANDROID_DEVICE_CONTROL_ANALYSIS.md](ANDROID_DEVICE_CONTROL_ANALYSIS.md) |
| 5 | Android Agent Architecture (P/E/V; multi-agent; loop; 14 Gravity modules; no-PC) | [ANDROID_AGENT_ARCHITECTURE.md](ANDROID_AGENT_ARCHITECTURE.md) |
| 6 | Android Memory & Vision Analysis | [ANDROID_MEMORY_AND_VISION_ANALYSIS.md](ANDROID_MEMORY_AND_VISION_ANALYSIS.md) |
| 7 | Android Compatibility — OPPO A38 | [ANDROID_COMPATIBILITY_OPPO_A38.md](ANDROID_COMPATIBILITY_OPPO_A38.md) |
| 8 | Android Security Analysis | [ANDROID_SECURITY_ANALYSIS.md](ANDROID_SECURITY_ANALYSIS.md) |
| 9 | Android Repository Integration | [ANDROID_REPOSITORY_INTEGRATION.md](ANDROID_REPOSITORY_INTEGRATION.md) |
| 10 | Android Final Recommendation (12-point check + 5 winners) | [ANDROID_FINAL_RECOMMENDATION.md](ANDROID_FINAL_RECOMMENDATION.md) |

## Verdict

- **Winner A:** `wangzan101/Mika` (Apache-2.0; Kotlin/Compose; native Android; no PC; no ADB; cloud-direct; accessibility; agent-loop; memory; safety; proactive; MCP; Skills; voice; minSdk29). 
- **Winner B:** Mika accessibility/screen/action **or** `youichi-uda/droidpilot` (native device-control; not agent; needs MCP agent). 
- **Winner C:** `IPADS-SAI/MobiAgent` (+Mika `core.agent`; multi-agent research [C]). 
- **Winner D:** `ybblab/Droidance` (+Mika `core.screen`; cloud VLM). 
- **Winner E:** Mika encrypted memory (+Room/SQLite; optional Graphiti) / `MobiMem`. 
- **Overall:** **fork Mika + add Gravity Guard + multi-agent + Room-encrypted memory + hybrid cloud vision + Android-correct scheduler + no-PC cloud gateway + OPPO A38; no PC; no mandatory ADB; no local LLM.** 

## Honesty

**[V] verified in source/`LICENSE`/`AndroidManifest`/`build.gradle`/CI/GitHub API** · **[C] repo/paper claim** · **[UV] unverified** · **[A] assumption.** **No fabrication; no star-chasing; no demo-as-production; no build/test; no emulator; no OPPO A38; no benchmark re-run; licenses verified (Apache/MIT/GPL-3.0/AGPL-3.0-or-later/CC-BY-4.0/`NOASSERTION`/no-LICENSE-file); model-weights UV; not legal advice.** `websearch` (402) + Papers-with-Code + Reddit unavailable; GitHub API + shallow clones + arXiv used. 

## Note on my earlier general report
A previous `research/` (D1–D8) recommended **OpenClaw** as primary. **Under this stricter Android-only rule, OpenClaw is EXCLUDED as primary** (mandatory `openclaw` Gateway; not standalone Android; not no-PC). This `research-android/` supersedes it **for Android Edition**; `research/` kept as general reference. 
