# Bundled Vorbis

Updated from libVorbis 1.3.5 to upstream stable 1.3.7 on 2026-11-01.
Source: https://downloads.xiph.org/releases/vorbis/libvorbis-1.3.7.tar.xz
SHA-256: b33cc4934322bcbf6efcbacf49e3ca01aadbea4114ec9589d1b1e9d20f72954b
See VORBIS-CHANGES and VORBIS-COPYING. Ogg implementation and platform typedefs
are unchanged. Vorbis C sources live in src/, internal headers/tables in
include/, and public headers in include/vorbis/.

Android statically links Vorbis from platform/android/jni/<ABI>/libAGKAndroid.a.
The ARMv7 and ARM64 archives have all 22 Vorbis objects rebuilt with NDK
27.0.11718014; all 256 other archive members per ABI were verified unchanged
in the development tree. A full engine rebuild currently fails in existing
Vulkan/glslang TPoolAllocator assignment code; that code was not changed.

The generic Android player/template libraries and compiler dependency were
refreshed from the validated development builds. All 20 packaged players in
this tree were checked for the 1.3.7 marker. Upstream encode/decode tests passed
528 cases in the development tree. This staging tree has not been independently
built or tested on a device.

Rebuild native apps with ndk-build from <module>/src/main, setting
NDK_OUT=../../build/jniObjs NDK_LIBS_OUT=./jniLibs, before rebuilding APK/AAB
files with Gradle. Gradle alone does not compile native sources here. Existing
APKs/AABs remain unchanged and must be rebuilt and signed before upload.
NDK 27 builds non-VR libraries for API 21+ and OpenXR for API 24+; existing
legacy Gradle minimum-SDK settings were preserved. Binary libraries remain
excluded by this repository's existing Git ignore rules.
