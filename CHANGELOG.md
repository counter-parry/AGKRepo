# CounterParry Fork Changelog

This log covers additions and fixes in the CounterParry fork after the GitHub `main` baseline at commit `e1f3d93` (2026-09-30). Linux Tier 2 graphics support and the initial Android passthrough support are already documented in that baseline and are not repeated here.

## Android OpenXR and Meta Quest

- Added `XR_EXT_hand_tracking` support with left and right hand trackers, joint pose polling, and hand gesture input mapping. Controller input remains the default; hand tracking can be enabled or disabled through the template API.
- Exposed `EnableHandTracking()`, `DisableHandTracking()`, `IsHandTrackingSupported()`, `GetHandTrackingActive()`, and `GetPassthroughActive()` in the template API.
- Declared Meta and Horizon OS hand tracking permissions and features in the Android manifest, including the high-frequency tracking hint. Declared the Meta passthrough feature for Quest.
- Hardened OpenXR lifecycle and error handling: partial initialization is cleaned up, session transitions are checked, frame and swapchain failures reach teardown safely, and acquired images are released on failure paths.
- Fixed the stereo eye-buffer aspect ratio calculation and changed grip getter declarations to match their floating-point implementations.
- Updated the Android OpenXR headers and loader to Khronos OpenXR 1.1.53 / Meta OpenXR SDK v85, and configured native builds for NDK 27 and both Android ABIs.

## Windows OpenXR

- Added `_WINDOWS_` to the standard Windows OpenXR project's Debug and Release preprocessor definitions and guarded the source-level definition in `agkopenxr.cpp`.

## README

- Added a fork introduction describing Tier 2 C++ and Meta Quest development, stating the AppGameKit Studio ownership requirement, and summarizing Linux, Android VR, and Windows VR support.

## Verification

- Android JNI compilation completed for `armeabi-v7a` and `arm64-v8a`; the debug APK was built, installed, and launched on Quest 2. Startup logs showed hand tracking availability and passthrough startup. The headset check did not fully validate hand gestures or all query commands.
- The Windows OpenXR template changes were inspected but not built.

## 2026-10-31 — Mixed hand/controller input and shared OpenXR implementation

- Updated `agkopenxr.cpp` and `agkopenxr.h` in the generic Android and Windows OpenXR templates from the development tree. The two templates now share the same source and header contents apart from `_ANDROID_` / `_WINDOWS_` platform selection.
- Android selects input independently per side: a tracked Touch controller retains its pose/buttons while the other side can use tracked hand joints and gestures. Tracking loss clears stale input, and joint-driven sides do not send controller haptics.
- Added `GetLeftHandTrackingActive()` and `GetRightHandTrackingActive()`, which identify direct hand-joint input separately from controller tracking. `GetHandTrackingActive()` returns whether either side uses direct hand tracking. Hand tracking remains opt-in through `EnableHandTracking()`.
- Added optional `XR_META_simultaneous_hands_and_controllers` support, including system capability checking and resume/pause calls when enabling/disabling hand tracking. Mixed input depends on runtime support.
- Synchronized Windows lifecycle/frame/error handling with the current implementation; adapted logging for shared stream expressions, exposed common input-clearing helpers, and guarded Android-only cleanup. Windows exposes the tracking queries but currently returns unsupported/inactive for direct hand tracking and passthrough.
- Includes the tracked-pose timing correction for eye-height compensation: update the head pose before saving the position used during rotation, retain pending movement while tracking is unavailable, and log the first tracked head height.
- Validation: copied files match the development versions byte-for-byte. C++17 syntax checks passed on this preparation tree for Android ARM64 and ARMv7 using NDK 27, and for Windows x64 using MinGW GCC 13. Android and Windows files match after normalizing only their platform selection.
- Limitations: no new APK rebuild/install, headset test, Visual Studio link/build, or Windows VR runtime test. Personal FFVR projects and their app configuration are not included in this GitHub preparation tree. No commit or push performed.

## 2026-10-31 — Generic example comments

- Replaced personal-project references in the Android and Windows OpenXR examples with generic descriptions of forward movement and yaw rotation. This changes comments only.

## 2026-11-01 — Android Vorbis security update

- Updated shared AGK/libogg Vorbis implementation from 1.3.5 to upstream stable 1.3.7, including source, internal/public headers and tables. Added upstream license, release notes and generic build/provenance notes. Existing Ogg implementation and platform typedefs are preserved.
- Applied NDK 27 compatibility fixes: android_common_native/main.c uses ALooper_pollOnce; CompilerNew/AndroidCompiler.cpp explicitly includes time.h.
- Refreshed both ARM shared engine archives, compiler dependency archives and 20 packaged player libraries across the ten generic Android player/template projects from validated development builds. Compiled binaries remain excluded by existing Git ignore rules. No personal application folders, APKs, signing files, local properties or unrelated configuration were copied.
- Validation: all 95 directly copied files match development originals byte-for-byte; VORBIS-UPDATE.md was tailored to this generic tree. Both shared engine archives and all 20 packaged players contain 1.3.7 and no 1.3.5 marker. Development validation passed 528 upstream encode/decode cases and Android native builds; this staging tree was not independently rebuilt or device-tested.
- Limitations: installed NDK 27 builds non-VR native apps for API 21+, OpenXR for API 24+; legacy Gradle minimum-SDK declarations are unchanged. Full engine rebuild still has an unrelated Vulkan/glslang compiler error. Existing APK/AAB files require rebuilding and signing. No commit or push performed.

## 2026-11-28 — Add Android OpenXR arm position commands

- Updated only the generic `template_android_openxr` template's `agkopenxr.cpp`, `agkopenxr.h`, and `AndroidManifest.xml`. It optionally enables `XR_FB_body_tracking`, manages and polls the body tracker, and exposes `IsBodyTrackingSupported()`, `GetLeftUpperArmPosition()`, `GetLeftLowerArmPosition()`, `GetRightUpperArmPosition()`, and `GetRightLowerArmPosition()`. Position getters return valid current-frame coordinates or `false` with zeroed outputs when data is unavailable.
- Added Meta's install-time body tracking permission and optional feature declaration. FFVR-specific project files were excluded from this GitHub preparation update.
- Validation: the staging files match the development copies byte-for-byte, the manifest parses with the body tracking permission/optional feature, and all API names are present. The staging template compiled and linked with NDK 27.0.11718014 for ARM64 and ARMv7. Existing `Core.cpp` joystick cast warnings and an NDK API 24/minimum-SDK warning remain. No APK or headset test was performed.


## 2026-11-28 — Arm angles and torso pose

- Added `GetLeftUpperArmAngles`, `GetLeftLowerArmAngles`, `GetRightUpperArmAngles`, `GetRightLowerArmAngles`, `GetTorsoAngles`, and `GetTorsoPosition` to the OpenXR template API. All take three float output pointers and return a validity flag. Android angles use AGK world-space X/Y/Z degrees. The torso commands use the chest joint, with position in meters in the same space as the arm positions. Position and orientation validity are independent.
- Synchronized the generic Android and Windows sources and headers. Windows returns unavailable for body poses. The generic Android native library built and linked for ARM64 and ARMv7 with NDK 27. Device behavior and the Windows build remain unverified.


## 2026-11-29 — Add extended body position and rotation commands

- Added position and angle functions for hips, left/right shoulders, head, left/right upper and lower legs, and left/right feet. The foot command uses the ankle joint. Each function takes three float output pointers and returns a validity flag.
- The Android templates now request the optional XR_META_body_tracking_full_body extension and query runtime support before creating the 84-joint skeleton. When that extension is unavailable, the existing 70-joint body tracking remains active and leg/foot getters report unavailable. Windows functions return unavailable.
- Updated the generic Android/Windows OpenXR headers and implementations, FFVR-new and BrazilFencingClub outside.h bridges, the generic GitHub preparation copies, and the development/GitHub changelogs.
- Validation: NDK 27 builds linked for the generic Android template, FFVR-new template, and generic GitHub staging template on ARM64 and ARMv7. Temporary callers compiled through FFVR-new and BrazilFencingClub outside.h and linked all new commands to their respective libraries for both ABIs. Hardware tracking and Windows compilation were not tested.


## 2026-12-04 — Use hand tracking after a Touch controller is set down

- Updated `PollHandTracking()` in the active Android and Windows `agkopenxr.cpp` implementations in both `AGKRepo-For_My_Development` and `AGKRepo-For_Updating_Github` (six files). It compares valid palm and controller poses in `m_WorldSpace`. Within 20 cm it preserves controller pose and input, including joystick movement; farther away it activates the hand and applies hand tracking. Missing or invalid joints leave valid controller state intact.
- Validation: the `PollHandTracking()` function bodies match across all six files. NDK 27 builds of the generic Android development template, FFVR-new Android template, and GitHub-staging Android template completed for ARM64 and ARMv7. No Windows build or headset runtime check was performed. The legacy `template_android_openxr_ffvr_OLD` source has no `PollHandTracking()` implementation and was not changed.
- No FFVR project files were added to GitHub staging. Changes are local; no commit or push was performed.


## 2026-12-04 — Propagate latest FFVR-new OpenXR update

- Synchronized `agkopenxr.cpp` from the active Android FFVR-new template to the active generic Android, generic Windows, FFVR Windows, and GitHub-staging Android/Windows OpenXR templates. Android/Windows platform selection remains specific to each file. The update tracks successful activation of META simultaneous hands/controllers tracking through `m_SimultaneousActive`, and exposes `GetBodyTrackingWorldOffset()` with a zero-valued Windows fallback.
- Declared `GetBodyTrackingWorldOffset()` in the six matching `agkopenxr.h` API headers so the command is available to template callers. The FFVR-new `outside.h` bridge already declared it.
- Validation: all six active `.cpp` files match the FFVR-new source after normalizing only the Android/Windows define. NDK 27 builds succeeded for the generic Android development template, FFVR-new Android template, and GitHub-staging Android template on ARM64 and ARMv7. Existing warnings include joystick integer-to-pointer casts and APP_PLATFORM android-24 exceeding manifest minSdkVersion. Windows compilation and headset/runtime behavior were not checked.
- The legacy FFVR_OLD template and untouched original repository copies were left unchanged because they lack the current body/simultaneous-tracking implementation. No FFVR application project files were changed. GitHub staging remains local; no commit or push was performed.


## 2026-12-11 — Keep Android OpenXR alive across headset window loss

- Updated `agkopenxr.cpp` and `main.c` in the development Android generic, Android FFVR-new, Android FFVR_OLD, and GitHub-staging Android generic templates. `APP_CMD_TERM_WINDOW` now clears the native window and stops drawing without setting `Shutdown_Status`; `APP_CMD_INIT_WINDOW` re-enables drawing when Android restores the window. The real `APP_CMD_DESTROY` shutdown handling remains intact.
- Validation: structural checks passed for all three active Android templates, confirming the temporary window-loss path no longer sets shutdown, window initialization reenables drawing, and the OpenXR `STOPPING`/`READY` session end/restart handling remains present. The FFVR_OLD window-loss path also passed the shutdown check. No Android NDK rebuild or headset removal/return test was run.
- The GitHub staging folder was updated locally; no commit or push was performed.

## 2026-12-17 — Add SaveObject OBJ export support

- Updated `AGK/common/Source/cObject3D.cpp` with static triangle-list, triangle-strip, and triangle-fan OBJ export. Positions and normals include the object's world transform; primary UVs include AGK stage transforms and atlas-subimage bounds. Meshes export as OBJ groups and receive MTL materials with diffuse/emissive colors, alpha, and copied diffuse texture sidecars, including atlas images.
- Added preflight validation for mesh data, attributes, primitive types, index lists, and index ranges. Errors identify affected meshes; malformed input is rejected before output files are opened. Unsafe group identifiers are sanitized, unsafe MTL/texture sidecar filename bytes are percent-encoded, and OBJ/MTL references use the generated safe names.
- Updated `AGK/common/Source/Wrapper.cpp` SaveObject API documentation. Existing unrelated Wrapper.cpp content was preserved.
- Validation: compiled the Linux engine source and ran a temporary AGK app under Xvfb/llvmpipe. A textured cube saved to a path containing spaces, `#`, and `%`; its encoded MTL and diffuse texture references resolved, the copied texture matched its source checksum, and the OBJ reloaded with one mesh. A mesh missing vertex data was rejected without creating OBJ/MTL files. Temporary test artifacts were removed. The build reports the existing unrelated matrix-copy warning in `AGKShader.h`.
- Limitations: SaveObject exports static geometry; hierarchy and animation are not preserved. Lightmaps and tangent-space normal maps are not exported. Windows/Android runtime behavior was not tested. AGK's `cFile` write methods do not expose status for detecting errors after output files open.

## 2026-12-27 — Update Google Play and Amazon Android templates for current store requirements

- `template_android_google` and `template_android_amazon` now build with Android Gradle Plugin 9.5.3 and a Gradle 9.9.4 wrapper. Both use compileSdk and targetSdk 37 and minSdk 24, with the namespace and version set in `build.gradle`. Google Play requires targetSdk 36 or newer from 31 August 2026.
- Native code is linked with 16 KB ELF alignment (`APP_SUPPORT_FLEXIBLE_PAGE_SIZES`, `-Wl,-z,max-page-size=16384`) and packaged uncompressed. ARCore was updated to 1.58.0. Google Play requires 16 KB page size support from 1 February 2027.
- Google libraries: Play Billing 9.2.1 (new product-details result and pending purchases parameters); `play:review` 2.0.2 replaces the old `play:core`, which Play rejects for targetSdk 34 and newer. Play Games now uses the v2 module. Also updated: Mobile Ads 25.6.0, UMP 4.0.0, Firebase BoM 35.3.0, Location 21.4.0, and Google API Client 2.9.4. Drive cloud data now uses the Identity `AuthorizationClient`, since Google Sign-In was removed from Play services auth 22. Snap Creative Kit is now 3.0.0.
- Chartboost moved to SDK 9.14.1 with the new `Interstitial`/`Rewarded` API; the public `ChartboostSDK` methods are unchanged. The Amazon template now uses Amazon Appstore SDK 3.0.9 in place of the standalone IAP 2.0 jar.
- Manifests: `appCategory="game"`, the predictive-back opt-out (so the back key still reaches AGK as Escape), `POST_NOTIFICATIONS` with a `PostNotifications` permission name, capped storage permissions, and receivers and services that are no longer exported.
- Validation: both templates built release APKs, and Google also built an AAB, from clean copies with `./gradlew`. `zipalign -c -P 16` passed, all arm64-v8a libraries have 16 KB alignment, and targetSdk is 37. No device runtime test was performed.

## 2026-12-27 — VR template completion and recovery of unpublished fixes (counter-parry/AGKRepo fork only)

- Pushed three commits to github.com/counter-parry/AGKRepo `main` (8de8cbb4, 2d4cbcd4, ec56f2ad). Nothing was sent to the original Dark-Basic-Software-Limited/AGKRepo (still at 97f851f2; no pull request). The local `cp` remote's push URL is disabled.
- VR (`template_android_openxr`): Meta OpenXR SDK v85 readmes; Gradle 7.5 wrapper jar/properties and matching gradlew scripts; `libandroid_player.so` (arm64-v8a, armeabi-v7a) rebuilt with NDK 27.0.11718014 from current sources, including body tracking. The rebuilt library was also copied into the development and staging trees.
- Recovered changes that had never been published: `libAGKAndroid.a` (Vorbis 1.3.7), the interpreter players (amazon/google/google_native/google_noads/ouya/google_compiler), the Ouya template player, the CompilerNew `libAGKCompiler.a` files, the `Wrapper.cpp` SaveObject documentation, `.gitignore` build/signing-key ignores, and a README section on the store templates (three-way merged with the upstream README).
- Excluded: FFVR/DireRPG content (including `delete_me`), `jniCompile_Desktop.bat` (personal path), `local.properties`, `*.user`, `Needed_Fixes.txt`.
- Validation: audited every file in staging and dev against the fork. Remaining differences are older snapshot copies, whitespace only, or excluded files. `ndk-build` succeeded (only the existing Core.cpp warnings). The fork is 24 ahead / 0 behind the original.
- Limitations: the OpenXR player is 4 KB aligned, which is fine for Quest sideload/Horizon Store but not for 16 KB-page devices. It has not been tested on a headset.

## 2026-12-27 — Android interpreter players updated for 2026 store rules

- Projects: `AGK/apps/interpreter_android_{google,google_noads,google_native,google_compiler,amazon,ouya}` (Gradle files, manifests, Gradle 9.9.4 wrappers, `jni/*.mk`, `jniLibs/*/libandroid_player.so`). Applied to the development and staging trees and pushed to github.com/counter-parry/AGKRepo `main` (60aa3fb8). Nothing was sent to the original AGKRepo.
- Purpose: same rules as the store templates. AGP 9.5.3; compileSdk/targetSdk 37, minSdk 24; 16 KB page size support with players rebuilt on NDK r30; Billing 9, Play Games v2, In-App Review 2 (play:core removed), Ads 25.6, UMP 4, Firebase BoM 35, Chartboost 9, Creative Kit 3, Drive API 2.x, AppsFlyer 6.18.3 (7.x changed its API), Amazon Appstore SDK 3.0.9. Manifest updates match the templates. The compiler and native players got namespaces `agk_pocket` and `agk_native` so their R classes resolve. versionCodes are unchanged and moved into Gradle.
- Validation: ndk-build succeeded for google/native/compiler (only the existing Core.cpp warnings); the Vorbis 1.3.7 marker is present. assembleRelease passed for all six and bundleRelease for google. All pass zipalign -P 16; libandroid_player.so is 0x4000 aligned; targetSdk 37; no play:core classes. Before overwriting, confirmed the dev/staging copies were unmodified originals.
- Limitations: not tested on devices. Ouya hardware (Android 4.1) cannot run any of these players; the project is kept only so it builds. The AGK Classic IDE exporter (`AgkIde/Export.cpp`) still writes targetSdk 26 and was not changed. Two staging compiler `libandroid_player.so` files remain owned by root (chown not permitted).

## 2026-12-29 — OpenGL vertex attribute arrays disabled when a shader stops using them

- `renderer/OpenGL2/OpenGL2.cpp` / `OpenGL2.h` and `renderer/OpenGLES2/OpenGL_ES2.cpp` / `OpenGL_ES2.h`: `DrawVertices()` enabled the vertex attribute arrays of each shader but never disabled any. After a shader with many attributes, a shader with fewer (for example a full screen quad) drew with stale arrays still pointing at buffers that could already be deleted; the NVIDIA Windows driver then read near address 0 (access violation in `nvoglv64.dll`). The renderer now keeps a mask of enabled locations (0–31) and disables those the current shader does not use.
- Verification: compiled for Linux (`libAGKLinux.a` member replaced). Windows not built here.

## 2026-12-31 — Heap overflow from the 2026-12-29 renderer fix removed

- The 2026-12-29 fix added a member (`m_iEnabledAttribMask`) to `OpenGL2Renderer` and `OpenGLES2Renderer`, but only the renderer objects were rebuilt in the prebuilt libraries. `LinuxCore.cpp` / `AndroidCore.cpp` (which create the renderer with `new`) still used the old class size, so the constructor and `BindPipeline()` wrote past the end of the allocation: random heap corruption (glibc "corrupted size vs. prev_size", "double free or corruption") in Linux and Android apps.
- Fix: the member is gone; `renderer/OpenGL2/OpenGL2.h` and `renderer/OpenGLES2/OpenGL_ES2.h` are back to the original files. The mask is a file static (`g_iDireEnabledAttribMask`) in `OpenGL2.cpp` and `OpenGL_ES2.cpp` (one renderer exists), so the 2026-12-29 behaviour is kept.
- Rebuilt: the renderer object in `platform/android/jni/arm64-v8a/libAGKAndroid.a` and `armeabi-v7a/libAGKAndroid.a` (NDK 27 clang, same flags as before), and in the development tree's Linux `libAGKLinux.a`.
- Verification: valgrind on the Linux app (see DireRPG CHANGELOG). Windows library not built here; any Windows library built with the 2026-12-29 header must be rebuilt as a whole.
