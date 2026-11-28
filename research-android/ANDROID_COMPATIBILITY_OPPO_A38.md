# ANDROID_COMPATIBILITY_OPPO_A38.md

**Research date:** 2026-11-28. OPPO A38 compatibility. **No physical device tested.** [V]/[C]/[UV]/[A]. Not implementation.

---

## 1. Device baseline (honest)

**OPPO A38** — **MediaTek Helio G85**, **ARMv8.2-A 64-bit (ARM64)**, limited usable RAM, **no dedicated GPU for large AI**, constrained storage/battery. **User states limited RAM; no practical local LLM.** 

**NOT verified on a physical unit [UV]:** exact RAM size, exact Android version/SDK, OPPO ColorOS version, whether Android can be upgraded, accessibility reliability per app, OPPO background-killing behavior on this unit, exact `Build.MODEL`/`DEVICE`, whether `WRITE_SECURE_SETTINGS` can be granted. 

**Public-listing assumptions [A, verify on device]:** Android **12** baseline; ~**4–6 GB RAM**; ~64/128 GB storage; 90 Hz; 5000 mAh. **Do not claim physical compatibility.** 

**Android version reality:** apps must check `Build.VERSION.SDK_INT`; **device OS can't be exceeded**; **minSdk must be ≤ device API**. **Project minSdk varies; verify OPPO A38 API.** 

---

## 2. Hard constraints (must design for)

- **No mandatory local LLM / no local GPU.** **Cloud AI direct.** 
- **No mandatory PC / no PC Gateway / no mandatory ADB.** 
- **Lightweight on-device execution.** **No PC-hosted agent.** 
- **ARM64.** 

---

## 3. Per-candidate Android compatibility (top picks; not OPPO-tested)

| Project | Kotlin/Java | APK | minSdk | ARM64 | Native deps | Cloud/local | No PC | No ADB | **A38 fit** | Evidence |
|---|---|---|---|---|---|---|---|---|---|---|
| **Mika** | Kotlin/Compose | ✅ | **29** | [A] | no mandatory native LLM | cloud direct; no local req | ✅ | ✅ | **Best; minSdk29≤A38 API if Android≥10; A38 ~12; not tested** | [V] |
| **MobiAgent app** | Kotlin/Java + Py runner | ✅ | **26** | [A] | no mandatory; on-device 2B opt [C] | cloud + on-device opt | ✅ app; runner optional | app a11y; runner ADB optional | strong; on-device 2B **not proven on A38** | [V]+[C] |
| **zafiro** | Kotlin | ✅ | [UV] | [A] | native shell + **Python3 on-device** (app-provided; not LLM); no GPU req | **BYOK cloud**; local model opt [C] | ✅ | ✅ | strong; **on-device Python/RAM hit possible** | [V/C] |
| **Droidance** | Kotlin | ✅ | **30 (11+)** | [A] | no mandatory | cloud; visual | ✅ | ✅ ("no PC" [C]; uses a11y not ADB) | strong; **no root** | [V/C] |
| **PocketAgent** | Kotlin | ✅ | **30 (11+)** | [A] | no mandatory LLM | `LlmClient→model API`; `zero backend`; no own server | ✅ | ✅ | strong app; **model API external**; AGPL | [V docs] |
| **Open-AutoGLM-Android** | Kotlin | ✅ | **30 (11+)** | [A] | no mandatory | **AutoGLM API + network** | ✅ | ✅ no ADB | strong a11y; **cloud VLM req**; GPL-3.0 | [V] |
| **Open Jarvis** | Kotlin 1.9 | ✅ | **26 (8.0+)** | [A] | no mandatory | multi-LLM + **local offline opt** [C]; **Termux optional** | ✅ | not required | ok; **claims UV; small** | [V]+[C] |
| **Ruto-GLM** | Kotlin | ✅ | [UV] | [A] | `hidden-api`! | AutoGLM | ✅ | ✅ | **no LICENSE file; `hidden-api`; `hs_err`; unverified** | [V/UV] |
| **DroidPilot** | Kotlin | ✅ | **30 (11+)** | [A] | no mandatory | needs **MCP agent** (external; could be phone app; **not PC ADB**); no ADB | app native; **MCP client needed** | ✅ no ADB | device-control; **not standalone agent; strict no-PC depends on MCP client location** | [V] |
| **OpenDroid** | Kotlin | ✅ | [UV] | [A] | no mandatory | multi-LLM | ✅ | [UV] | ok; **not deeply traced; license file vs GH mismatch** | [V/UV] |

**Reference (excluded primary):** **OpenClaw-Android** Kotlin/Compose minSdk31 + **mandatory Gateway**; **Mobilerun-portal** Kotlin minSdk26 + **Python host + ADB**; original **Open-AutoGLM/Mobile-Agent/mobile-use** Python + ADB + served model. 

---

## 4. Android OS mechanics on OPPO A38

### 4.1 Background execution (Android-correct; OPPO harder)
- **Do not assume always-on.** Android **kills background**; **Doze**; **App Standby buckets**; **12+ restrictions on background starts/services**; **`POST_NOTIFICATIONS`**; **FGS types** (`special_use`,`data_sync`,`microphone`,`mediaProjection`,...); **exact-alarm** (`SCHEDULE_EXACT_ALARM`, restricted, request); `RECEIVE_BOOT_COMPLETED`. 
- **Use:** **WorkManager** (deferrable + persistent) + **JobScheduler** + **Foreground Service** (long-running + notification + declared type) + **expedited** + **FCM push** + **battery-optimization exemption** + **user-approved** + **checkpoint/resume**. 
- **Mika [V]:** `core.proactive`,`core.trigger`,`NoticeListenerService`,`ScheduleAdmin`, FGS `special_use`/`data_sync`/`microphone`, `SCHEDULE_EXACT_ALARM`,`RECEIVE_BOOT_COMPLETED`,`WAKE_LOCK`. (FGS used; **not** uniform WorkManager [V check]; **policy compliance UV.**) 
- **OPPO/ColorOS [A/UV]:** **kills background apps; autostart; lock-in-recents; battery optimization; notification permissions.** **User must enable.** **No guarantee.** 

### 4.2 Accessibility
- **User enables** AccessibilityService in Settings (not install-time). **OPPO reliability per app varies.** **Re-observe; verify; fallback.** 
- **`WRITE_SECURE_SETTINGS`** (Mika requests; ProtectedPermissions) **not** granted by normal user install; **do NOT assume.** 

### 4.3 MediaProjection / screenshots
- User **consent per session**; FGS type; **`FLAG_SECURE` screens can't be captured**; some apps block; downscale. **Accessibility screenshot (API30+) vs MediaProjection.** 

### 4.4 Notifications
- `POST_NOTIFICATIONS` (13+); `BIND_NOTIFICATION_LISTENER_SERVICE` (Mika `NoticeListenerService`, Open Jarvis); **user grants notification access**; **OPPO**. 

### 4.5 Storage / RAM / battery / network
- **low-RAM:** stream screenshots; downscale; not hold history; cloud offload; no on-device model. **Room/SQLite light.** **battery:** batch; push; respect Doze. **network:** cloud AI needs internet; **offline degrade**; WiFi/cellular; retry. 

---

## 5. Practicality on OPPO A38 — honest verdict

**PRACTICAL:** native Kotlin/Compose APK; **minSdk ≤ A38 API** (Mika 29 ok on Android 12; verify); ARM64; no local GPU; **cloud reasoning + cloud vision**; accessibility-first + screenshot; **lightweight on-device memory**; **Android-correct background**; **no PC; no ADB; no local LLM; optional cloud backend.** 

**NOT PRACTICAL / NOT GUARANTEED on A38:** mandatory on-device 9B/32B VLM; large local LLM; local GPU; heavy graph DB; unbounded always-on background; **mandatory PC Gateway (OpenClaw)**; **mandatory ADB host (original Mobilerun/Open-AutoGLM/Mobile-Agent/mobile-use)**; **mandatory external MCP agent (DroidPilot-as-only)**; **AGPL/GPL proprietary shipping without review**; **assuming OPPO grants WRITE_SECURE_SETTINGS/accessibility/scheduling**; **every-app automation**; **offline strong AI**. 

**Recommended OPPO tuning (to implement, not verified):** low-RAM mode; **no local model**; small screenshots; **cancelable**; **emergency stop**; **approval**; **notification**; **autostart + battery exemption prompt**; **OPPO-specific guide**; **`minSdk` check**; **test on physical OPPO A38 + real apps.** 

---

## 6. Build system (native Android; GitHub CI/CD)

- **Kotlin + Gradle (Kotlin DSL) + Compose; Android SDK; AGP; `gradlew`; `minSdk`≤A38; `compileSdk`/`targetSdk` latest; `applicationId`; signing keystore; `proguard`/R8.** 
- **GitHub Actions** build **APK** (`assembleDebug`/`assembleRelease`, signing secrets); **emulator tests** + **instrumented on real device**; **not** requiring PC for end-user. 
- **Mika** has Gradle + `kotlin.compose` + `ksp` + Compose BOM + `app/schemas` + `gradlew` + CI/release [V]. 
- **No PC for end user to *use* app; PC only for *developer* building (not runtime dependency).** 

---

## Honest limits
**No physical OPPO A38 test; no APK built; no emulator; Android-version/RAM/OPPO behavior UV; no guarantee; no implementation.** 
