# The ARMv7 is significanly faster due to the use of the hardware FPU
APP_ABI := armeabi-v7a arm64-v8a
# Must not be higher than minSdk in AGK2Template/build.gradle
APP_PLATFORM := android-24
APP_OPTIM := release
APP_MODULES := android_player
APP_STL := c++_static
# Google Play requires 16 KB page size support for native code (NDK r27+, default from r28)
APP_SUPPORT_FLEXIBLE_PAGE_SIZES := true