# HMX GravityAgent — Test & Build Report (Phase 6)

**Project:** `/mnt/sdcard/AIProjects/HMXAI`. **Date:** 2026-11-28.
**Rule honored:** never claim a successful build/test unless it actually ran and passed. **No device → no device-test claims. No OPPO A38 → no OPPO A38 claim.**

---

## Summary

| Check | Result | Evidence |
|---|---|---|
| `python3 -m py_compile tools/termux-bridge/closepaw_bridge.py` | **PASS** | ran |
| Sandboxed Python functional test (SEC-001 token/origin/content-type) | **PASS** | ran (matrix below) |
| `:app:compileDebugKotlin` | **NOT RUN — build cannot start** | config-stage failure, env; see §3 |
| `:app:testDebugUnitTest` (JVM) | **NOT RUN** | same; ~2,057 tests exist, unexecuted |
| `:app:testReleaseUnitTest` | **NOT RUN** | same |
| `:app:compileReleaseKotlin` / `assembleRelease` | **NOT RUN** | same |
| `:app:assembleDebug` (APK) | **NOT RUN; no APK produced** | same |
| `:app:lint` | **NOT RUN** | same |
| `:app:connectedDebugAndroidTest` (instrumentation) | **NOT RUN** | no device/emulator |
| Gradle dependency check (`dependencyCheck`, `dependencies`) | **NOT RUN** offline; `dependencies` would need config | DEP-1 |
| `gradlew clean assembleDebug lint test` (CLAUDE full check) | **NOT RUN** | env |
| Kotlin compilation verification | **NOT performed**; edits source-inspected only | §4 |

**Nothing claimed green that didn't run.**

---

## 1. Python bridge verification (executed, PASS)

`python3 -m py_compile tools/termux-bridge/closepaw_bridge.py` → PASS.

Functional, sandboxed (no external network; temp `CLOSEPAW_WORKSPACE=/tmp/opencode/bridge-ws`; `127.0.0.1:18799`; `CLOSEPAW_BRIDGE_TOKEN=<64-hex>`; `--idle-timeout-sec 0`):

```
GET  /v1/health                                             -> 200
POST /v1/exec  application/json  no token                    -> 401 {"error":"unauthorized"}
POST /v1/exec  application/json  X-ClosePaw-Token: wrong     -> 401 {"error":"unauthorized"}
POST /v1/exec  text/plain        X-ClosePaw-Token: <valid>   -> 415 {"error":"unsupported_media_type"}
POST /v1/exec  application/json  Origin: https://evil...     -> 403 {"error":"origin_forbidden"}
POST /v1/exec  application/json  X-ClosePaw-Token: <valid>   -> 200 {"exit_code":0,"stdout":"hi\n",...}
```
**Before fix**, no-token / no-Origin / text-plain cases would have executed `bash -c`. 

No secret printed in this report.

---

## 2. Unit-test & instrumented inventory (existing; NOT executed here)

- **JVM:** `app/src/test/kotlin/**`, 210 files, ~2,057 `@Test`. Relevant to changes: `PolicyEngineTest`, `AppSettingsStoreTest`, `MainActivityIntentApplierSecurityTest`, `AuthStoreTest`, `OpenAIOAuthTest`, `TurnExecutionPhaseRunnerTest`, `TurnExecutionPhaseRunnerCancellation*`, `PostActionAnalysis*`, `AgentRunLoopTest`, `TurnErrorClassifierTest`, `TermuxShellToolTest`, `TermuxBridge*Test`, `SessionCheckpointConfigSnapshotTest`, `BrowserScript*`, `SessionToolingBootstrap*`. 
- **Instrumented:** `app/src/androidTest/**`, 27 files, ~111 `@Test`. 
- Project test config: `isReturnDefaultValues`, `isIncludeAndroidResources`, Robolectric, MockK, `mockwebserver`, `kotlinx-coroutines-test`, maxHeap 2g. 
- **No tests removed/silenced by my changes.** API additions are defaulted; no signatures removed. 

---

## 3. Build attempts & EXACT environment limitations

Attempted (no project modification; networked where possible; `sh gradlew` because `gradlew` is not `+x` in this checkout):

```
ANDROID_HOME=/tmp/opencode/sdk36 sh gradlew :app:compileDebugKotlin \
  -Pandroid.aapt2FromMavenOverride=/usr/lib/android-sdk/build-tools/debian/aapt2 \
  [-Pandroid.builder.sdkDownload=false] [-Pandroid.buildToolsVersion=...]
```

**Observed failures (all at Gradle configuration / SDK resolution, before compiling any `.kt`):**
1. First (offline `--offline`): `Plugin [id: 'com.android.application', version: '8.9.1'] was not found` (not in local cache). With network (not offline), AGP 8.9.1 downloads — then:
2. `Failed to install ... build-tools;35.0.0 ... licences have not been accepted` → attempted `licenses/android-sdk-license` + `android-sdk-preview-license` with standard hashes; no `sdkmanager` binary; 
3. `Warning: License for package Android SDK Build-Tools 35 not accepted.` / `Failed to find Build Tools revision 35.0.0`. 

**Root environment facts (verified):**
- `java` = OpenJDK **17.0.20.1**, host **aarch64** (`uname -m`, PRoot). 
- **No committed Android SDK; `ANDROID_HOME`/`ANDROID_SDK_ROOT` empty.** 
- `/usr/lib/android-sdk` has **only `build-tools/debian` (aapt, aapt2, apksigner, dexdump, zipalign)**; no platforms, no `sdkmanager`, no `d8`, no full `aidl`. `aapt2` here is **ARM aarch64**; Google ships **x86_64** build-tools. 
- **Android SDK Build-Tools 35.0.0 required by AGP** is absent; **compileSdk 36 platform** absent originally; `platform-36_r02.zip` downloaded locally to `/tmp/opencode/sdk36/platforms/android-36`. 
- **`aidl`** not installed; `apt-get install aidl` installed `1:10.0.0+r36-4` (arm64) in this sandbox (not project change). 
- Constructed local stub SDK `/tmp/opencode/sdk36` (**outside project**, not committed) insufficient for AGP. 
- **No `kotlinc`, no Android Gradle offline full cache for AGP 8.9.1 + all deps.** 
- **No connected Android device/emulator; no OPPO A38.** 
- `gradlew` not executable bit; `sh gradlew` used. 

**Conclusion:** in THIS sandbox, **Kotlin cannot be compiled and no test/build can run.** Not a code failure. **Not a claim about a properly provisioned machine.**

---

## 4. Kotlin correctness assurance (honest)

- No known compiler run. Edits are **small, localized, type-consistent**, verified by reading. 
- `kotlinx.coroutines.CancellationException` rethrow (typealias; `JobCancellationException` subtype) correct. `kotlinx.coroutines.delay`, `Dispatchers.IO`, `withContext`, `lifecycleScope.launch`, `LIFECYCLE` correct. 
- `Result.success/failure` `Result<ScreenSnapshot>` correct. 
- `TermuxShellTool`/`TermuxShellInvocation`/`TermuxBridgeManager` added params **defaulted**; named-arg call updated; `internal const TERMUX_BRIDGE_TOKEN_HEADER` same module. `TermuxBridgeTokenStore` app-private. 
- `ApprovalMode`, `ToolName` references correct. 
- No unused-import introduced that breaks build; `runBlocking` call removed from `MainActivity`; other `runBlocking` imports still used elsewhere in file. 
- **Recommend immediate `./gradlew compileDebugKotlin test` in provisioned CI.** 

---

## 5. Not tested because of environment limitations (vs. verified-fixed)

- **Not tested:** full Kotlin compile; JVM unit suite; instrumentation; lint; `assembleDebug`/`assembleRelease` APK; R8 output; real Android Keystore behavior; `EncryptedSharedPreferences` on-device; accessibility on a real device; **OPPO A38 / OEM**; Termux `RUN_COMMAND` + `allow-external-apps=true` + real bridge on-device; Shizuku; Wireless ADB; CDP in real Chrome; `leap-sdk` local model; `connectedAndroidTest`. 
- **Verified + fixed (source + targeted sandbox test):** the 8 findings in FIX_REPORT; Python hardening. 
- **No successful-build or successful-test claim is made.**

---

## 6. Regression tests to add in provisioned CI (recommended; not added here to avoid untested test code)

- `PolicyEngine`: `ALWAYS_ASK`+`shell`→`AskUser`; `SMART`+`shell`→`Allow`; `AUTO_APPROVE`+`shell`→`Allow`. 
- `AppSettingsStore`: `ALWAYS_ASK` round-trip. 
- `TurnExecutionPhaseRunner`/`PostActionAnalysis`: cancellation not swallowed. 
- `MainActivity`: no main-thread `runBlocking`. 
- `OpenAIOAuth`: loopback bind. 
- `TermuxShellTool`: sends `X-ClosePaw-Token`. 
- Python bridge tests (executed concept above). 

---

## 7. Environment artifacts created (outside project; not committed)

`/tmp/opencode/sdk36/...` local stub SDK; `/tmp/opencode/bridge-ws`; installed `aidl`. **No changes to project Gradle; no secrets added.**
