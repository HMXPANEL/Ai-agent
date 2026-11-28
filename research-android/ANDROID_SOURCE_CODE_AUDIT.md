# ANDROID_SOURCE_CODE_AUDIT.md

**Research date:** 2026-11-28. **Top-10 Android-native candidates** (from ANDROID_REPOSITORY_COMPARISON). Actual source inspected in shallow clones. **Not built; no emulator; no OPPO A38; tests inspected not run.** [V]/[C]/[UV]/[A]. No fabrication. No repo modified.

---

## Per-candidate verification checklist (applied to every one)

**Real Android app? · AndroidManifest? · build.gradle(.kts)? · MainActivity? · AccessibilityService? · ForegroundService? · WorkManager? · MediaProjection? · NotificationListenerService? · permissions? · API level? · ARM64? · native deps? · build instructions? · APK gen? · runtime architecture? · agent loop? · device control? · screenshot? · AI integration? · memory? · multi-agent? · recovery? · background? · security? · tests? · CI? · license?** Each candidate below answers; **`UV` where not confirmable.**

---

### 1. wangzan101/Mika (Apache-2.0; Kotlin/Compose) — **deepest audit**
- **Real app [V]:** `app/`, `app/src/main/AndroidManifest.xml`, `app/src/main/java/com/wangzan101/mika/`, Compose, releases, `gradlew`, `settings.gradle.kts`. **`MainActivity`** in `app` [V]. 
- **Manifest [V]:** INTERNET, RECEIVE_SMS(opt-in, no READ_SMS), RECORD_AUDIO, CAMERA(opt), location(opt), REQUEST_INSTALL_PACKAGES, FGS `special_use`/`data_sync`/`microphone`, POST_NOTIFICATIONS, CALL_PHONE/READ_PHONE_STATE/READ_CONTACTS/CALL_COMPANION_APP/MANAGE_ONGOING_CALLS, WAKE_LOCK, SCHEDULE_EXACT_ALARM, calendar, alarm, RECEIVE_BOOT_COMPLETED, media read, `WRITE_SECURE_SETTINGS`(ProtectedPermissions), `MODIFY_AUDIO_SETTINGS`, `POST_PROMOTED_NOTIFICATIONS`; `BIND_ACCESSIBILITY_SERVICE` `MikaAccessibilityService` (`@xml/accessibility_service`); `BIND_NOTIFICATION_LISTENER_SERVICE` `NoticeListenerService` (disabled→enabled on feature); QS tile; camera feature optional. 
- **build.gradle.kts [V]:** `com.android.application`, `kotlin.android`, `kotlin.compose`, `kotlinx-serialization`, `ksp`, **compileSdk36/minSdk29/targetSdk35**, Compose BOM; `app/schemas`, `proguard`, `lint-baseline`. **`core`** pure Kotlin + `app` Android. **ARM64 [A]; no native LLM; no local GPU.** 
- **Architecture [V]:** `core/src/main/kotlin/com/wangzan101/mika/core/{action,agent,assembly,calls,cap,capability,device,eval,export,frontdesk,general,learn,mcp,model,net,personal,proactive,prompt,remote,run,safety,screen,search,self,selfcheck,tool,trigger,workspace}`; app `{a11y,cap,memory,proactive,frontdesk,settings,task,voice,...}`; `core` separate module. `apps` not; `plugins`,`companions`. 
- **Core execution flow [V]:** `app` → `core.frontdesk`/`PersonalAgent` → **`AgentLoop.kt`** (+`AgentLoopBatch`,`AgentLoopPrep`,`AgentLoopFinish`,`ContextBuilder`,`ContextCompressor`,`HistoryPruner`,`CompactionPolicy`,`ContextRecovery`,`ContextLimits`,`ModelCaller`,`ModelRouter`,`ModelPool`,`Failover`,`RetryPolicy`,`StopRules`,`TaskStages`,`TaskState`,`OutcomeJudge`,`AnswerReview`,`BeforeAccept`,`StuckAdvice`,`IntentGate`,`EachLoopDetector`,`LeakedToolCall`,`LearnGate`,`NoticeTurn`,`UserScreenTurns`,`ReplyCalls`,`StepSummary`,`StopSummary`,`TaskProgress`,`UsageMeter`,`DeskTurn`...) → `core.tool.ToolDispatcher/ToolRegistry` → `core.action.ActionExecutor` → **`MikaAccessibilityService`/`core.screen`** → observe → **`safety.verify.Verifier`** → memory → loop. 
- **Device control [V/C]:** `MikaAccessibilityService`, `cap.phone.a11y.ScreenAccessibility`, `core.screen.{map,observation,uistate,user,vision,visual}`, `core.action`, `core.device`, `core.capability`, `core.cap`; **tap/swipe/scroll/type/back/home/app-launch/intents/deep-links** **[C/V partial]; hidden background screen [C]; `VirtualDisplay`-style [UV exact].** 
- **Screenshot/visual [V]:** `core.screen.vision`,`visual`,`ScreenElementTable`,`screen.map`,`uistate`,`observation`. 
- **AI integration [V]:** `core.model.{AnthropicModel,GeminiModel,OpenAiCompatModel,ResponsesModel,GeminiImage/Tts,OpenAiImages/Speech,TtsModel,VideoModel,ImageModel,ChatModel,CircuitBreaker,KeyPoolManager,KeyRotation,ModelRouter,ModelPool,ModelCatalog,Capabilities,Failover,ModelError,...}`, `HttpSupport`,`SseFramer`,`oauth`,`usage`,`decision`; **direct phone→cloud; no PC; key in app (encrypted [UV])**. 
- **Memory [V]:** `core.learn.memory.*`, `MemoryPersistence`, `EncryptedMemoryFile`, `TaskMemory*`,`ProfileStore`,`SensitiveFilter`, undo; `core.learn.{knowledge,skills,replay,teach}`; **encrypted file, not Room**. 
- **Multi-agent [UV]:** no explicit subagent/multi-agent token found; `frontdesk`+`PersonalAgent`+`MCP`+`plugins`+`Evidence`; **C scored 6.** 
- **Recovery/verify [V]:** `RetryPolicy`,`StuckAdvice`,`StopRules`,`ScreenRecoveryRequired`,`TargetAppRestoreFailed`,`safety.verify.{Verifier,EvidenceLedger,Grounding,AnswerSources}`,`safety.guard.*`,`ContextRecovery`,`AgentLoopFinish`,`ActionRecorder`. 
- **Background [V]:** `core.proactive`,`core.trigger`,`NoticeListenerService`,`ScheduleAdmin`,`CatchUp`,`ConditionCheck`,`ExecutionWindow`,`Triggers`, FGS + SCHEDULE_EXACT_ALARM + RECEIVE_BOOT_COMPLETED + `core/proactive`; **Android restrictions + OPPO [UV].** 
- **MCP [V]:** `core.mcp.{McpServer,McpDeviceTools,McpTaskTools,McpUsb,McpRpc,McpCallTools}` **on device**; `companions/relay`,`mika-feishu`,`mika` optional. 
- **Voice [V/C]:** `RECORD_AUDIO`, STT/TTS models, `core.calls`, app voice, hold-to-talk. 
- **Security [V]:** `core.safety.{gate,guard,verify}`, `ConfirmationGate`,`Irreversible(Detector)`,`RiskJudge`,`Approval`,`ConfirmDecision`,`OperationGuards`,`OffScreenGuard`,`LinkPolicy`,`EncryptedMemoryFile`,`SensitiveFilter`,`JsSource`,`Fingerprints`,`GuardRules`,`NumericKeypadEditing`,`IrrevAction`, payment→takeover, `Mismatch`/`Declined`; opt-in SMS comments; `WRITE_SECURE_SETTINGS` requested; **ProtectedPermissions; no claim of sandbox; prompt-injection [partial].** 
- **Tests/CI [V approx]:** `core/src/test`,`testFixtures`,`app/src/{test,androidTest}`, `core.chatgptCheck`,`core.eval`, `app/src/androidTest*`; Gradle; `eval/`; `openspec`; **not run.** 
- **Build/APK [V/C]:** `gradlew assemble*`/`assembleDebug`, `app`, `releases` APK, `keystore`/`scripts`, **GitHub CI/release [C/V presence]**, `companions` not required. 
- **License [V]:** **Apache-2.0** + `NOTICE`+`licenses`. 

### 2. IPADS-SAI/MobiAgent `app/` (Apache-2.0; Kotlin/Java+Python)
- **Real app [V]:** `app/src/main/AndroidManifest.xml`, `app/build.gradle`, `gradlew`, `app/src`, `com.mobi.agent`, **minSdk26**. **A11y `MyAccessibilityService` BIND_ACCESSIBILITY [V].** 
- **Architecture [V/C]:** research repo + `app` + `phone_runner` + `runner/mobiagent`; **multi-agent Planner/Decider/Grounder/Reflector [C]; MobiMind [C]; MobiMem/profile-mem [V dir]; AgentRR; MobiFlow; on-device + host [C].** 
- **Honest:** app boundary vs runner; **not** purely standalone; **no verified prod security; few tests; no CI; OPPO UV.** 

### 3. niki914/zafiro (MIT; Kotlin)
- **Real app [V]:** `app/`,`accessibility/`,`agent-runtime/`,`gradlew`,`settings.gradle.kts`, `kotlin.compose`. `app/schemas`. **A11y module.** 
- **Claims [C]:** Phone-Use; Skills+MCP+memory; native shell+Python3; web; **SSH optional**; BYOK. **`agent-runtime` [V dir].** **No PC.** **Not fully traced; OPPO UV.** 

### 4. ybblab/Droidance (Apache-2.0; Kotlin)
- **Real app [V]:** `app/`,`build-logic`,`gradlew`,`build.gradle.kts`, `core`. **CI `ci.yml` badge [V].** Android 11+. 
- **core.agent [V]:** listed above; `core.device`,`core.knowledge`,`core.model`,`core.persistence`,`skills`. **"pure visual/no PC/no root" [C].** **`CompletionGroundingGate`,`CompletionReviewGate`,`AgentProcessRecoveryCoordinator`,`EvidenceExtractorAgent`,`AgentTurnLedger`.** **Multi-agent partial; memory `core.persistence`+`knowledge`.** 

### 5. tokenarc/open-jarvis (MIT; Kotlin 1.9; Android 8.0+)
- **Real app [V]:** `app/`,`build.gradle`,`gradlew`, Compose. **Accessibility Service + app launcher [V + C].** 
- **Claims [C UV]:** multi-LLM (Groq/Gemini/Anthropic/OpenRouter/Custom); OCR+vision; STT/TTS; **Graphify memory graph**; pattern learning; **Termux CLI Bridge (optional; not PC)**; app chaining; **local model offline**; Skills; **MCP server**; screen watch; scheduler; notification intelligence; **risky-action confirmation**; **self-healing executor**; multi-phase. **No PC mandated.** **Honest:** **small; claims not deeply verified; no prod security; no verified multi-agent.** 

### 6. ManojDevarajulu/PocketAgent (AGPL-3.0; Kotlin; Android 11+)
- **Real app [V]:** `app/`,`build.gradle.kts`,`gradlew`,`fastlane`, `app/schemas`. **`BIND_ACCESSIBILITY_SERVICE`, FGS [V].** 
- **Docs [V]:** `ARCHITECTURE.md`,`SECURITY_MODEL.md`,`TESTING.md`,`ACCEPTABLE_USE`,`SECURITY`,`THIRD_PARTY`. **`LlmClient→Anthropic/OpenAiCompat→model API`; OpenRouter/OpenAI/Gemini-compatible; Keystore key; no logging key; `zero backend`; `zero ADB`; `zero PC` [C]; model API external.** **`AgentLoop`,`safety`,`audit`.** **"on-device"≠offline.** **AGPL.** 

### 7. JMAN730/opendroid (Kotlin; Apache-2.0 file; GH `NOASSERTION`)
- **Real app [V]:** `app/`,`app/src`,`build.gradle`,`gradlew`,`app/schemas`,`lint-baseline`, releases, ROADMAP. **Native APK.** **A11y [UV depth]; multi-LLM [C]; not deeply traced; license-file vs GH mismatch; CI UV; OPPO UV.** `opendroid2`. 

### 8. xinzezhu/Open-AutoGLM-Android (GPL-3.0; Kotlin; Android 11+)
- **Real app [V]:** `app/`,`build.gradle.kts`,`gradlew`,`keystore`. **No ADB/PC [V README]. A11y. AutoGLM VLM API + network [V]. multi-step+context [C].** **GPL-3.0.** **No memory/multi-agent/security verified; no tests.** 

### 9. iamr0s/Ruto-GLM (Kotlin; Apache-2.0 badge; no LICENSE file [UV])
- **Real app [V]:** `app/`,`ext`,`hidden-api`,`gradlew`,`build.gradle.kts`. **"Android Automation + Multitasking"; AutoGLM.** **No LICENSE file; stray `hs_err_*.log`; no memory/multi-agent/security verified; no tests/CI.** 

### 10. youichi-uda/droidpilot (MIT; Kotlin; Android 11+)
- **Real app [V]:** `android/`, `mcp-server/`. **A11y; no ADB/USB; WiFi WebSocket; 18 tools; MCP-native; native UI tree; reliable gestures [V].** **Not standalone agent; needs MCP-compatible agent; `mcp-server` separate component (on-device? WS over WiFi; not PC ADB; external MCP client needed).** **No memory; no verified safety; no tests shown.** 

---

## Cross-cutting Android source observations

- **All 10 are real Android apps** (Kotlin/Java + Gradle + manifest + APK/releases), **no PC mandatory in app itself.** 
- **AccessibilityService is the norm** (Mika, MobiAgent, Droidance, zafiro, PocketAgent, Open-AutoGLM-Android, Ruto-GLM, DroidPilot, Open Jarvis). 
- **Foreground Service + scheduling** in Mika/PocketAgent/MobiAgent-ish; **WorkManager [UV per repo; Mika uses FGS+alarm; not uniform];** MediaProjection **not uniform** (Mika accessibility screenshot; some visual pure) **[UV]; NotificationListener in Mika/Open Jarvis [V/C].** 
- **No mandatory local LLM; cloud AI direct** (Mika/OpenAI-compatible/Anthropic/Gemini; AutoGLM API; BYOK; PocketAgent model API; Open Jarvis local *optional*; MobiAgent on-device 2B *optional*). 
- **ADB not required in native picks** (DroidPilot no ADB; Open-AutoGLM-Android no ADB; PocketAgent zero ADB; Mika no ADB; MobiAgent app a11y) **but original Python Mobilerun/Open-AutoGLM need host+ADB.** 
- **Separate backend** only **OpenClaw (mandatory Gateway)** + **DroidPilot (external MCP agent)** + optional relays; **not** Mika. 
- **No on-device GPU; no large local model mandatory.** 
- **Tests/CI vary**; Mika/Droidance/OpenClaw strong; others few. **Not run.** 
- **Licenses vary**; proprietary needs MIT/Apache (Mika, zafiro, Droidance, OpenDroid-file, Ruto-badge-no-file-UV, DroidPilot, MobiAgent) vs GPL/AGPL (Open-AutoGLM-Android GPL, PocketAgent AGPL) vs OpenClaw MIT-but-gateway. **Model-weights UV.**

## Honest limits
**[V] from source read; not built; no APK produced; no emulator; no OPPO A38; no test run; claims [C]; UV; no implementation.** 
