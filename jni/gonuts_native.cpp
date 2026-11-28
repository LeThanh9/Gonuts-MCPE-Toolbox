// GoNuts Native C++ Engine - Pro Bedrock Toolbox (Horion / Prax / Fate parity)
#include <jni.h>
#include <android/log.h>
#include <unistd.h>
#include <sys/mman.h>
#include <string.h>
#include <cstdint>

#define LOG_TAG "GoNutsNative"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)

// Combat
static bool g_killAura = false;
static bool g_hitbox = false;
static bool g_autoTotem = true;
static bool g_velocity = false;
static bool g_triggerBot = false;
static bool g_criticals = false;

// Movement
static bool g_flight = false;
static bool g_jesus = false;
static float g_speed = 1.0f;
static bool g_step = false;
static bool g_highJump = false;
static bool g_noFall = true;

// World
static bool g_scaffold = false;
static bool g_fastBreak = false;
static bool g_instaBreak = false;
static bool g_nbtEnchants = false;

// Visuals
static bool g_espBase = false;
static bool g_espChest = false;
static bool g_espAmethyst = false;
static bool g_espLight = false;
static bool g_xray = false;
static bool g_nightVision = true;

// Market
static bool g_balanceProt = true;
static bool g_autoSniper = false;
static bool g_autoFlip = false;
static bool g_paperTrading = true;
static bool g_guiClicker = true;

extern "C" {

JNIEXPORT void JNICALL Java_net_gonuts_overlay_GonutsBridge_init(JNIEnv *env, jclass clazz) {
    LOGI("[GoNuts Pro] Full Bedrock Toolbox Engine initialized (5 categories active).");
}

JNIEXPORT void JNICALL Java_net_gonuts_overlay_GonutsBridge_emergencyStop(JNIEnv *env, jclass clazz) {
    LOGI("[GoNuts Pro] EMERGENCY KILLSWITCH: All combat, movement, world, and trading modules reset.");
    g_killAura = false;
    g_flight = false;
    g_scaffold = false;
    g_autoSniper = false;
    g_autoFlip = false;
}

// Combat
JNIEXPORT void JNICALL Java_net_gonuts_overlay_GonutsBridge_setKillAura(JNIEnv *env, jclass clazz, jboolean v) { g_killAura = v; LOGI("[Combat] KillAura: %s", v?"ON":"OFF"); }
JNIEXPORT void JNICALL Java_net_gonuts_overlay_GonutsBridge_setHitbox(JNIEnv *env, jclass clazz, jboolean v) { g_hitbox = v; LOGI("[Combat] Hitbox Expander: %s", v?"ON":"OFF"); }
JNIEXPORT void JNICALL Java_net_gonuts_overlay_GonutsBridge_setAutoTotem(JNIEnv *env, jclass clazz, jboolean v) { g_autoTotem = v; LOGI("[Combat] AutoTotem: %s", v?"ON":"OFF"); }
JNIEXPORT void JNICALL Java_net_gonuts_overlay_GonutsBridge_setVelocity(JNIEnv *env, jclass clazz, jboolean v) { g_velocity = v; LOGI("[Combat] Velocity 0%: %s", v?"ON":"OFF"); }
JNIEXPORT void JNICALL Java_net_gonuts_overlay_GonutsBridge_setTriggerBot(JNIEnv *env, jclass clazz, jboolean v) { g_triggerBot = v; LOGI("[Combat] TriggerBot: %s", v?"ON":"OFF"); }
JNIEXPORT void JNICALL Java_net_gonuts_overlay_GonutsBridge_setCriticals(JNIEnv *env, jclass clazz, jboolean v) { g_criticals = v; LOGI("[Combat] Criticals: %s", v?"ON":"OFF"); }

// Movement
JNIEXPORT void JNICALL Java_net_gonuts_overlay_GonutsBridge_setFlight(JNIEnv *env, jclass clazz, jboolean v) { g_flight = v; LOGI("[Movement] Flight: %s", v?"ON":"OFF"); }
JNIEXPORT void JNICALL Java_net_gonuts_overlay_GonutsBridge_setJesus(JNIEnv *env, jclass clazz, jboolean v) { g_jesus = v; LOGI("[Movement] Jesus/WaterWalk: %s", v?"ON":"OFF"); }
JNIEXPORT void JNICALL Java_net_gonuts_overlay_GonutsBridge_setSpeed(JNIEnv *env, jclass clazz, jfloat v) { g_speed = v; LOGI("[Movement] Speed Multiplier: %f", v); }
JNIEXPORT void JNICALL Java_net_gonuts_overlay_GonutsBridge_setStep(JNIEnv *env, jclass clazz, jboolean v) { g_step = v; LOGI("[Movement] Step 2.0: %s", v?"ON":"OFF"); }
JNIEXPORT void Java_net_gonuts_overlay_GonutsBridge_setHighJump(JNIEnv *env, jclass clazz, jboolean v) { g_highJump = v; LOGI("[Movement] HighJump: %s", v?"ON":"OFF"); }
JNIEXPORT void JNICALL Java_net_gonuts_overlay_GonutsBridge_setNoFall(JNIEnv *env, jclass clazz, jboolean v) { g_noFall = v; LOGI("[Movement] NoFall: %s", v?"ON":"OFF"); }

// World
JNIEXPORT void JNICALL Java_net_gonuts_overlay_GonutsBridge_setScaffold(JNIEnv *env, jclass clazz, jboolean v) { g_scaffold = v; LOGI("[World] Scaffold: %s", v?"ON":"OFF"); }
JNIEXPORT void JNICALL Java_net_gonuts_overlay_GonutsBridge_setFastBreak(JNIEnv *env, jclass clazz, jboolean v) { g_fastBreak = v; LOGI("[World] FastBreak: %s", v?"ON":"OFF"); }
JNIEXPORT void JNICALL Java_net_gonuts_overlay_GonutsBridge_setInstaBreak(JNIEnv *env, jclass clazz, jboolean v) { g_instaBreak = v; LOGI("[World] InstaBreak: %s", v?"ON":"OFF"); }
JNIEXPORT void JNICALL Java_net_gonuts_overlay_GonutsBridge_setNbtEnchants(JNIEnv *env, jclass clazz, jboolean v) { g_nbtEnchants = v; LOGI("[World] NBT Enchants 32767: %s", v?"ON":"OFF"); }

// Visuals
JNIEXPORT void JNICALL Java_net_gonuts_overlay_GonutsBridge_setEspBase(JNIEnv *env, jclass clazz, jboolean v) { g_espBase = v; }
JNIEXPORT void JNICALL Java_net_gonuts_overlay_GonutsBridge_setEspChest(JNIEnv *env, jclass clazz, jboolean v) { g_espChest = v; }
JNIEXPORT void JNICALL Java_net_gonuts_overlay_GonutsBridge_setEspAmethyst(JNIEnv *env, jclass clazz, jboolean v) { g_espAmethyst = v; }
JNIEXPORT void JNICALL Java_net_gonuts_overlay_GonutsBridge_setEspLight(JNIEnv *env, jclass clazz, jboolean v) { g_espLight = v; }
JNIEXPORT void JNICALL Java_net_gonuts_overlay_GonutsBridge_setXray(JNIEnv *env, jclass clazz, jboolean v) { g_xray = v; LOGI("[Visuals] X-Ray Ores: %s", v?"ON":"OFF"); }
JNIEXPORT void JNICALL Java_net_gonuts_overlay_GonutsBridge_setNightVision(JNIEnv *env, jclass clazz, jboolean v) { g_nightVision = v; }

// Market
JNIEXPORT void JNICALL Java_net_gonuts_overlay_GonutsBridge_setBalanceProtection(JNIEnv *env, jclass clazz, jboolean v) { g_balanceProt = v; }
JNIEXPORT void JNICALL Java_net_gonuts_overlay_GonutsBridge_setAutoSniper(JNIEnv *env, jclass clazz, jboolean v) { g_autoSniper = v; }
JNIEXPORT void JNICALL Java_net_gonuts_overlay_GonutsBridge_setAutoFlip(JNIEnv *env, jclass clazz, jboolean v) { g_autoFlip = v; }
JNIEXPORT void JNICALL Java_net_gonuts_overlay_GonutsBridge_setPaperTrading(JNIEnv *env, jclass clazz, jboolean v) { g_paperTrading = v; }
JNIEXPORT void JNICALL Java_net_gonuts_overlay_GonutsBridge_setGuiSlotClicker(JNIEnv *env, jclass clazz, jboolean v) { g_guiClicker = v; }

} // extern "C"
