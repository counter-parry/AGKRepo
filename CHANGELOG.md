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

## 2026-11-01 — Android Vorbis 1.3.7 update

- Updated the shared AGK/libogg Vorbis source, headers, license and release documentation to 1.3.7. Applied Android NDK compatibility fixes to the native polling loop and Android compiler include.
- Packaged engine/compiler binaries and player libraries remain excluded from this source update; rebuild native libraries to consume the codec changes.

## 2026-11-28 and 2026-11-29 — OpenXR body tracking APIs

- Added optional Android body tracking support for arm joint positions and angles, torso, hips, shoulders, head, legs and feet. Position and angle getters report whether the current joint data is valid. Full body joints are used when the runtime supports the optional Meta extension; otherwise the base body tracker remains available and leg/foot getters report unavailable.
- Added the matching generic Windows API declarations with unavailable fallbacks. FFVR-specific project files are not included in this repository update.
- Validation: the generic Android template linked for ARM64 and ARMv7 with NDK 27.0.11718014. Runtime tracking and Windows build behavior were not tested.
