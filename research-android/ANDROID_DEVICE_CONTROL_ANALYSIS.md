# ANDROID_DEVICE_CONTROL_ANALYSIS.md

**Research date:** 2026-11-28. Android-only device-control. [V]/[C]/[UV]/[A]. No build, no emulator, **no OPPO A38**. No implementation.

---

## 1. The Android device-control stack (what "control" actually means)

Android offers several legitimate, permissioned control surfaces. No project controls everything; combinations + honest fallbacks + user approval are required.

### 1.1 AccessibilityService (`android.accessibilityservice.AccessibilityService`)
- **Read:** `AccessibilityNodeInfo` tree, text, roles, bounds, `AccessibilityWindowInfo`, events; **`AccessibilityNodeInfo.ACTION_*`**; **screenshots** via `AccessibilityService.takeScreenshot` (API 30+) / `MediaProjection`. 
- **Act:** `performAction(ACTION_CLICK)`, `ACTION_LONG_CLICK`, `ACTION_SCROLL_*`, `ACTION_SET_TEXT`, `ACTION_FOCUS`, **`dispatchGesture(GestureDescription)`** (swipe/tap/path, API 24+), `performGlobalAction(GLOBAL_ACTION_BACK/HOME/RECENTS/NOTIFICATIONS/POWER_DIALOG...)`, `AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS`. 
- **Manifest:** `android:permission="android.permission.BIND_ACCESSIBILITY_SERVICE"`, `android.accessibilityservice.AccessibilityService` intent-filter, `@xml/accessibility_service` meta-data; **user must enable in Settings**; **not** install-time. **OPPO OEM reliability varies.** 
- **Not** a guarantee every app exposes a usable tree (custom canvas, games, FLAG_SECURE, secure keyboards, `importantForAccessibility=no`); **screenshot fallback**. **Some system screens block actions.** 

### 1.2 Screenshot + vision
- `AccessibilityService.takeScreenshot`, `MediaProjection` (user-consent each session; FGS type `mediaProjection`; not on OPPO-restricted apps/`FLAG_SECURE`), then **cloud VLM** grounding (Mika `core.screen.vision`, Droidance pure visual, MobiAgent `Grounder`, Open-AutoGLM-Android/AutoGLM, GUI-Owl-1.5, OmniParser-style). **`FLAG_SECURE` screens can't be captured.** **Downscale** for OPPO A38 RAM. 

### 1.3 Intents / Activities / deep links / app launching
- `PackageManager.getLaunchIntentForPackage`, `Intent(ACTION_VIEW, uri)`, explicit/implicit intents, `<queries>`, `QUERY_ALL_PACKAGES` (restricted; OPPO), `startActivity`, app chooser; `REQUEST_INSTALL_PACKAGES` (not auto-install; **high-risk approval**); `CALL_PHONE`, `SEND`, calendar `WRITE_CALENDAR`, etc. **Not** arbitrary other-app actions; many apps block. 

### 1.4 UI hierarchy fusion
- **accessibility tree + screenshot + (optional) OmniParser-style parse + OCR + UI ids + bounds + `ScreenElementTable`.** Mika `ScreenElementTable`,`uistate`,`map`; DroidPilot "native UI tree instead of OCR"; Droidance pure visual fallback. **Re-observe after action; verify.** 

### 1.5 Android system APIs (optional, permissioned)
calendar, contacts, SMS/RECEIVE_SMS(opt-in; **not** default SMS role; Mika comment [V]), notifications (`NotificationListenerService`, POST_NOTIFICATIONS, posting), location, camera/photos, `MODIFY_AUDIO_SETTINGS`, `WRITE_SECURE_SETTINGS`(**Protected; device/user grant; not assume**), `CALL_COMPANION_APP`, `REQUEST_INSTALL_PACKAGES`, `SCHEDULE_EXACT_ALARM`, `RECEIVE_BOOT_COMPLETED`, `BIND_NOTIFICATION_LISTENER_SERVICE`. **Least privilege; user-approved; OPPO gating.** 

### 1.6 ADB (NOT required for native picks; NOT PC requirement in recommendation)
Original Mobilerun/Open-AutoGLM/Mobile-Agent/mobile-use = **host + ADB** (excluded primary). **Native picks use Accessibility, NOT ADB.** **`xinzezhu/Open-AutoGLM-Android`, `DroidPilot`, `PocketAgent`, `Mika`, `Droidance`, `MobiAgent app` = no ADB.** **We do NOT require ADB; optional power-user backend only.** **Honest:** ADB is a **root-equivalent-ish trust boundary**; not used. 

---

## 2. Required capability matrix (from §B) — evidence per top picks

Score-ish; **[V]/[C]/[UV].** Keys = support. (Not numeric re-scoring; see D2.)

| Capability | Mika | Droidance | MobiAgent app | DroidPilot | PocketAgent | Open-AutoGLM-Android | zafiro | Open Jarvis | OpenClaw-Android* |
|---|---|---|---|---|---|---|---|---|---|
| AccessibilityService | [V] | [V] | [V] | [V] | [V] | [V] | [V] | [V/C] | [V] |
| Screen reading | [V] | [V] | [V] | [V] | [V] | [V] | [V] | [V/C] | [V] |
| Accessibility tree extraction | [V] | [V] | [V] | [V] | [V] | [V] | [V] | [V/C] | [V] |
| Screenshot understanding | [V] | [V] | [V/C] | [V] | [V/C] | [V] | [V/C] | [V/C] | [V] |
| Tap | [C/V] | [V/C] | [V/C] | [V] | [V/C] | [V/C] | [V/C] | [C] | [V] |
| Long press | [C/V] | [V/C] | [UV] | [V] | [UV] | [UV] | [C] | [C] | [V] |
| Swipe | [C/V] | [V/C] | [V/C] | [V] | [V/C] | [V/C] | [C] | [C] | [V] |
| Scroll | [C/V] | [V/C] | [V/C] | [V] | [V/C] | [V/C] | [C] | [C] | [V] |
| Text input | [C/V] | [V/C] | [V/C] | [V] | [V/C] | [V/C] | [C] | [C] | [V] |
| Back navigation | [C/V] | [V/C] | [V/C] | [V] | [V/C] | [V/C] | [C] | [C] | [V] |
| Home (where permitted) | [C/V] | [V/C] | [UV] | [V] | [UV] | [UV] | [C] | [C] | [V] |
| App launching | [V/C] | [V/C] | [V/C] | [V] | [V/C] | [V] | [C] | [C] | [V] |
| Deep links | [V/C] | [UV] | [UV] | [UV] | [UV] | [UV] | [C] | [C] | [V] |
| Android intents | [V] | [V/C] | [UV] | [V] | [V/C] | [V] | [C] | [C] | [V] |
| UI element identification | [V] | [V] | [V] | [V] | [V] | [V] | [C] | [C] | [V] |
| Cross-app interaction | [C/V] | [C/V] | [C/V] | [V] (drives any; needs agent) | [C] | [C] | [C] | [C] | [V] |

`*OpenClaw-Android*` shown for reference; **excluded as primary (mandatory Gateway).** **Tap/swipe/etc. exact per-app reliability [UV]; not every app automatable.** 

---

## 3. Visual-only vs accessibility vs hybrid (evidence)

- **Accessibility-first** cheapest + reliable + low-token + secure (DroidPilot: "structured UI instead of expensive image analysis"; can avoid OCR). 
- **Pure visual** robust for canvas/games/`FLAG_SECURE`-less UIs lacking tree; Droidance **"pure visual"** [C/V]; Open-AutoGLM-Android screenshot VLM; Mobile-Agent/MobiAgent visual. But **more model cost + grounding risk + injection surface.** 
- **Best = HYBRID:** accessibility tree + screenshot + optional parse + OCR; **visual fallback**; **re-observe + verify**. Mika + MobiAgent + Droidance + OpenClaw all effectively hybrid-capable. 
- **On OPPO A38:** accessibility-first; screenshot downscale; cloud VLM; **screenshot-only fallback**. 

---

## 4. Action verification & recovery (device-control reliability)

- **Observe → act → re-observe → verify** (Mika `safety.verify`, `BeforeAccept`, `OutcomeJudge`; Droidance `CompletionGroundingGate`,`CompletionReviewGate`,`CompletionRejectionCycleGuard`; MobiAgent `Reflector`; DroidPilot returns result + screenshot [C]). 
- **Retry + alternate strategy + re-ground**; `StuckAdvice`,`StopRules`,`ContextRecovery`,`ScreenRecoveryRequired`,`TargetAppRestoreFailed`,`AgentProcessRecoveryCoordinator`. 
- **Bounded** max-steps; **no silent partial**; **no false "done"**; **human takeover** (`Take_over`, PocketAgent safety, Open-AutoGLM original). 
- **Permission re-check**; **app-change** handling; **dialogs**; **OPPO** restrictions; **process death** → checkpoint + reschedule. 

---

## 5. Permissions & consent (Android-correct)

- **Runtime permissions** + **special access** (Accessibility, Notification Listener, MediaProjection consent, exact-alarm, battery-exemption, autostart/OPPO). 
- **Least privilege**; opt-in SMS (Mika); **no `WRITE_SECURE_SETTINGS` assumption** (Protected); `QUERY_ALL_PACKAGES` restricted; **no silent install.** 
- **No PC; no ADB; no root.** 
- **Higher-risk actions** (send/pay/delete/install/security/private) → **explicit user approval** (Mika `ConfirmationGate`,`Irreversible`, PocketAgent `RiskyAction`, original Open-AutoGLM sensitive confirmation). 

---

## 6. Conclusion — best Android device-control

- **Best integrated:** **Mika** `MikaAccessibilityService` + `ScreenAccessibility` + `core.screen` + `core.action` + `core.safety`. 
- **Best standalone engine:** **DroidPilot** (native UI tree + gestures + no ADB + MCP, 18 tools) **but not an agent; needs an MCP agent** → combine. 
- **Best visual:** **Droidance `core.device` + pure visual + completion gates.** 
- **Best research multi-agent device control:** **MobiAgent `MyAccessibilityService` + `Grounder`.** 
- **HMX recommendation:** **build Gravity Android Runtime on Mika accessibility + hybrid vision + verification + approval; optional DroidPilot-style MCP device tools; no ADB; no PC; no root.** 

**Honest:** no project guarantees every app; no OPPO test; no build; **[UV].** 
