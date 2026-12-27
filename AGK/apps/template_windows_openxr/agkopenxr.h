// Select the platform for this template. Keep the implementation below synchronized.
#define _WINDOWS_

#ifdef _ANDROID_
#include <unistd.h>
#include <jni.h>
#include <errno.h>
#include <android/sensor.h>
#include <android/log.h>
#include <android_native_app_glue.h>
#include <android/configuration.h>
#include <android/window.h>

#include <stdlib.h>
#include <string.h>

#define LOGI(...) ((void)__android_log_print(ANDROID_LOG_INFO,  "native-activity", __VA_ARGS__))
#define LOGW(...) ((void)__android_log_print(ANDROID_LOG_WARN,  "native-activity", __VA_ARGS__))
#define LOGE(...) ((void)__android_log_print(ANDROID_LOG_ERROR, "native-activity", __VA_ARGS__))

#ifdef __cplusplus
extern "C"
{
#endif

    struct engine
    {
        struct android_app* app;

        ASensorManager* sensorManager;
        const ASensor* accelerometerSensor;
        const ASensor* gyroSensor;
        const ASensor* proximitySensor;
        const ASensor* lightSensor;
        const ASensor* magneticSensor;
        const ASensor* rotVectorSensor;
        ASensorEventQueue* sensorEventQueue;

        int animating;
        int32_t width;
        int32_t height;

        // From OpenXR
        ANativeWindow *nativeWindow;
        bool resumed;
    };

#ifdef __cplusplus
}
#endif

struct initdata
{
    struct ANativeActivity* activity;
    ANativeWindow* window;
};
#endif

enum eAppStatus
{
    Stage_1_Not_Init_Status      = 0, // Must be run in order for OpenXR and AGK to work together...
    Stage_2_OpenXR_Init_Status   = 1,
    Stage_3_AGK_Active_Status    = 2,
    Stage_4_OpenXR_Active_Status = 3,
    Shutdown_Status              = 100,
    Failed_Status                = 101,
};

enum eAppMode
{
    Not_Active_Mode      = -2,
    Go_Mode              = -1,
    Paused_Mode          =  0,
    Lost_Focus_Mode      =  1,
};

enum eInitialised
{
    Not_Initialised            = 0,
    Window_Initialised         = 1,
};

#ifdef _ANDROID_

#ifdef __cplusplus
extern "C"
{
#endif

void setopenxrstatus(enum eAppStatus Status);
enum eAppStatus getopenxrstatus();
void setopenxrmode(enum eAppMode Mode);
enum eAppMode getopenxrmode();
void setwindowinitialised(enum eInitialised Initialised);
enum eInitialised getwindowinitialised();
void initopenxr_c(struct engine *engine);
void loopopenxr_c();
void endopenxr_c();
void engine_draw_frame(struct engine* engine);

#ifdef __cplusplus
}


#endif
#endif

#ifdef __cplusplus
namespace agkopenxr
{
    // True when the runtime supports hand tracking and at least one hand tracker was created.
    bool IsHandTrackingSupported();
    int EnableHandTracking();
    void DisableHandTracking();
    // True when direct hand tracking is enabled and at least one hand is tracked.
    bool GetHandTrackingActive();
    // True only when this side is using tracked hand joints, not a controller.
    bool GetLeftHandTrackingActive();
    bool GetRightHandTrackingActive();
#define AGK_OPENXR_BODY_POSE_COMMANDS 1
    bool IsBodyTrackingSupported();
    // Body joint positions are reported relative to the current tracking world offset.
    void GetBodyTrackingWorldOffset(float *x, float *y, float *z);
    bool GetLeftUpperArmPosition(float *x, float *y, float *z);
    bool GetLeftLowerArmPosition(float *x, float *y, float *z);
    bool GetRightUpperArmPosition(float *x, float *y, float *z);
    bool GetRightLowerArmPosition(float *x, float *y, float *z);
    // AGK world-space joint angles in degrees (X, Y, Z). Torso uses the chest joint.
    // Supply three outputs. An unavailable pose returns false and zeros all three.
    bool GetLeftUpperArmAngles(float *x, float *y, float *z);
    bool GetLeftLowerArmAngles(float *x, float *y, float *z);
    bool GetRightUpperArmAngles(float *x, float *y, float *z);
    bool GetRightLowerArmAngles(float *x, float *y, float *z);
    bool GetTorsoAngles(float *x, float *y, float *z);
    bool GetTorsoPosition(float *x, float *y, float *z);
    bool GetHipsPosition(float *x, float *y, float *z);
    bool GetHipsAngles(float *x, float *y, float *z);
    bool GetLeftShoulderPosition(float *x, float *y, float *z);
    bool GetLeftShoulderAngles(float *x, float *y, float *z);
    bool GetRightShoulderPosition(float *x, float *y, float *z);
    bool GetRightShoulderAngles(float *x, float *y, float *z);
    bool GetHeadPosition(float *x, float *y, float *z);
    bool GetHeadAngles(float *x, float *y, float *z);
    bool GetLeftUpperLegPosition(float *x, float *y, float *z);
    bool GetLeftUpperLegAngles(float *x, float *y, float *z);
    bool GetLeftLowerLegPosition(float *x, float *y, float *z);
    bool GetLeftLowerLegAngles(float *x, float *y, float *z);
    bool GetLeftFootPosition(float *x, float *y, float *z);
    bool GetLeftFootAngles(float *x, float *y, float *z);
    bool GetRightUpperLegPosition(float *x, float *y, float *z);
    bool GetRightUpperLegAngles(float *x, float *y, float *z);
    bool GetRightLowerLegPosition(float *x, float *y, float *z);
    bool GetRightLowerLegAngles(float *x, float *y, float *z);
    bool GetRightFootPosition(float *x, float *y, float *z);
    bool GetRightFootAngles(float *x, float *y, float *z);
    // True when passthrough objects have been created and started.
    bool GetPassthroughActive();
}
#endif
